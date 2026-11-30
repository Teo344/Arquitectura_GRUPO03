package ec.edu.monster.service;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.integration.QRGenerator;
import ec.edu.monster.model.CodigoQR;
import ec.edu.monster.model.Establecimiento;
import ec.edu.monster.repository.CodigoQRRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Casos de uso de los códigos QR: generarlos para un comercio (ADMIN), activarlos o
 * desactivarlos, dibujar su imagen y validar el token que lee el cliente. Dueña: Persona C.
 *
 * <p>El QR solo contiene un token opaco (UUID aleatorio): no lleva importe, cuenta ni datos del
 * comercio, así que no se puede alterar para pagar a otro. Todo se valida aquí contra la base.
 */
public class QRService {

    private static final Logger LOG = Logger.getLogger(QRService.class.getName());
    private static final Pattern FORMATO_UUID =
            Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    private final CodigoQRRepository codigos = new CodigoQRRepository();
    private final QRGenerator generador = new QRGenerator();

    /** ¿El texto tiene formato UUID? (token del QR o clave de idempotencia). */
    public static boolean esUuid(String texto) {
        return texto != null && FORMATO_UUID.matcher(texto.trim().toLowerCase(Locale.ROOT)).matches();
    }

    /** Token en minúsculas y sin espacios; rechaza lo que no tiene formato UUID (QR02). */
    public static String normalizarToken(String token) {
        if (!esUuid(token)) {
            throw new PagoRechazadoException("El código QR no es válido.");
        }
        return token.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Comprueba que el QR se pueda usar para pagar: activo (QR03), no expirado (QR04) y de un
     * comercio activo (QR11). PagoService lo vuelve a comprobar dentro de la transacción.
     */
    public static void verificarVigente(CodigoQR qr) {
        if (!qr.isActivo()) {
            throw new PagoRechazadoException("El código QR está desactivado. Pide al comercio un código vigente.");
        }
        if (qr.isExpirado()) {
            throw new PagoRechazadoException("El código QR expiró. Pide al comercio un código vigente.");
        }
        if (!qr.getEstablecimiento().isActivo()) {
            throw new PagoRechazadoException("El comercio no está habilitado para recibir pagos.");
        }
    }

    /** QR listo para pagar, con su comercio y la cuenta receptora (QR01-04 y QR11). */
    public CodigoQR validarToken(String token) {
        String limpio = normalizarToken(token);
        CodigoQR qr = JpaUtil.consultar(em -> codigos.buscarPorToken(em, limpio))
                .orElseThrow(() -> new PagoRechazadoException("El código QR no está registrado en EurekaBank."));
        verificarVigente(qr);
        return qr;
    }

    /** Genera un QR nuevo (token UUID aleatorio, sin expiración) para un comercio ACTIVO. */
    public CodigoQR generarCodigo(Long idEstablecimiento) {
        CodigoQR nuevo = JpaUtil.enTransaccion(em -> {
            Establecimiento establecimiento = codigos.buscarEstablecimiento(em, idEstablecimiento)
                    .orElseThrow(() -> new PagoRechazadoException("El establecimiento no existe."));
            if (!establecimiento.isActivo()) {
                throw new PagoRechazadoException("Solo se generan códigos para establecimientos activos.");
            }
            String token;
            do {
                token = UUID.randomUUID().toString();
            } while (codigos.existeToken(em, token));
            CodigoQR qr = new CodigoQR(establecimiento, token, null);
            em.persist(qr);
            return qr;
        });
        LOG.info(() -> "Código QR " + nuevo.getId() + " generado para el establecimiento " + idEstablecimiento);
        return nuevo;
    }

    /** Activa un QR inactivo o desactiva uno activo; devuelve el estado nuevo. */
    public String cambiarEstado(Long idQr) {
        String estado = JpaUtil.enTransaccion(em -> {
            CodigoQR qr = codigos.buscar(em, idQr)
                    .orElseThrow(() -> new PagoRechazadoException("El código QR no existe."));
            qr.setEstado(qr.isActivo() ? CodigoQR.INACTIVO : CodigoQR.ACTIVO);
            return qr.getEstado();
        });
        LOG.info(() -> "Código QR " + idQr + " ahora está " + estado);
        return estado;
    }

    /** PNG del QR (300 x 300); vacío si no existe o está inactivo. */
    public Optional<byte[]> imagen(Long idQr) {
        return JpaUtil.consultar(em -> codigos.buscar(em, idQr))
                .filter(CodigoQR::isActivo)
                .map(qr -> generador.generarQR(qr.getContenido()));
    }

    public List<CodigoQR> listarCodigos() {
        return JpaUtil.consultar(codigos::listar);
    }

    public List<Establecimiento> listarEstablecimientos() {
        return JpaUtil.consultar(codigos::listarEstablecimientos);
    }
}
