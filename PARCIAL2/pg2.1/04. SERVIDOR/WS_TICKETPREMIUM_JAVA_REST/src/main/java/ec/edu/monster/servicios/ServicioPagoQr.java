package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.ServicioValidacion.vacio;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.FacturaDao;
import ec.edu.monster.integracion.ClienteBancoRest;
import ec.edu.monster.integracion.ClienteFifaRest;
import ec.edu.monster.integracion.DatosBanco;
import ec.edu.monster.modelo.Asiento;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.DetalleFactura;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.vista.CobroQrDto;
import ec.edu.monster.vista.PagoQrDto;
import ec.edu.monster.vista.SolicitudPagoQrDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Pago con código QR de una factura y su conciliación con el Banco.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioPagoQr {

    private static final Logger LOG = Logger.getLogger(ServicioPagoQr.class.getName());

    private final AsientoDao asientoDao = new AsientoDao();
    private final FacturaDao facturaDao = new FacturaDao();
    private final ServicioValidacion validacion = new ServicioValidacion();

    @Inject
    private ClienteFifaRest fifa;

    @Inject
    private ClienteBancoRest banco;

    @Inject
    @ConfigProperty(name = "reserva.minutos", defaultValue = "10")
    int minutosReserva;

    /**
     * El cobro de una factura. Cualquier usuario con sesión que tenga el token (lo lee del QR) puede
     * verlo y pagarlo desde una cuenta suya del Banco.
     */
    public CobroQrDto cobro(String token) {
        Factura factura = porToken(token);
        if (factura.pendiente()) {
            conciliarSinFallar(factura.numero());
            factura = porToken(token);
        }
        DatosBanco.Cobro cobro = banco.cobro(factura.tokenQr());
        CobroQrDto dto = new CobroQrDto();
        dto.token = cobro.token;
        dto.factura = factura.numero();
        dto.estadoFactura = factura.estado();
        dto.cliente = factura.cliente();
        dto.beneficiario = cobro.beneficiario;
        dto.importe = cobro.importe;
        dto.concepto = cobro.concepto;
        dto.estado = cobro.estado;
        dto.fechaVencimiento = cobro.fechaVencimiento;
        dto.contenidoQr = cobro.contenidoQr;
        return dto;
    }

    public byte[] imagen(String token) {
        return banco.imagenCobro(porToken(token).tokenQr());
    }

    public PagoQrDto pagar(String token, Sesion sesion, SolicitudPagoQrDto solicitud) {
        Factura factura = porToken(token);
        String cuenta = validacion.validarCodigo(solicitud.cuentaOrigen, 20);
        String clave = vacio(solicitud.claveIdempotencia) ? UUID.randomUUID().toString()
                : validacion.validarCodigo(solicitud.claveIdempotencia, 64);
        DatosBanco.Pago pago = banco.pagarCobro(factura.tokenQr(), cuenta, sesion.cedula(), clave);
        confirmar(factura.numero());
        PagoQrDto dto = new PagoQrDto();
        dto.token = pago.token;
        dto.factura = factura.numero();
        dto.estadoFactura = porToken(token).estado();
        dto.cuentaOrigen = pago.cuentaOrigen;
        dto.importe = pago.importe;
        dto.saldoCuentaOrigen = pago.saldoCuentaOrigen;
        dto.fecha = pago.fecha;
        dto.repetido = pago.repetido;
        return dto;
    }

    private Factura porToken(String token) {
        String t = validacion.validarCodigo(token, 64);
        Factura factura = Transaccion.consultar(cn -> facturaDao.buscarPorToken(cn, t));
        if (factura == null) {
            throw new ExcepcionServicio(CodigoError.FAC_005);
        }
        return factura;
    }

    // ---------------- Conciliación ----------------

    /** Conciliación periódica: facturas PENDIENTE_QR y asientos de compras interrumpidas. */
    public void conciliarPendientes() {
        Transaccion.consultar(facturaDao::pendientesQr).forEach(this::conciliarSinFallar);
        Transaccion.consultar(cn -> asientoDao.huerfanos(cn, minutosReserva)).stream()
                .collect(Collectors.groupingBy(Asiento::reservadoPor)).forEach(this::liberarInterrumpida);
    }

    public void conciliarSinFallar(String numero) {
        try {
            conciliar(numero);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "No se pudo conciliar la factura {0}: {1}", new Object[]{numero, e.getMessage()});
        }
    }

    /**
     * Pone al día una factura PENDIENTE_QR con el estado de su cobro en el Banco: pagado la deja
     * PAGADA; vencido o anulado hace que el Banco anule el cobro, la Federación reintegre, la factura
     * pase a ANULADA y los asientos queden libres. Si un sistema no responde se intenta luego.
     */
    private void conciliar(String numero) {
        Factura factura = Transaccion.consultar(cn -> facturaDao.buscar(cn, numero));
        if (factura == null || !factura.pendiente()) {
            return;
        }
        switch (banco.cobro(factura.tokenQr()).estado) {
            case "PAGADO" -> confirmar(numero);
            case "ANULADO" -> anular(factura);
            case "VENCIDO" -> {
                if (anuladoEnBanco(factura)) {
                    anular(factura);
                } else {
                    confirmar(numero);
                }
            }
            default -> {
                // Sigue pendiente
            }
        }
    }

    /** false si se pagó justo antes de anularlo (QR-003). */
    private boolean anuladoEnBanco(Factura factura) {
        try {
            banco.anularCobro(factura.tokenQr());
            return true;
        } catch (ExcepcionServicio e) {
            if ("QR-003".equals(e.getCodigo())) {
                return false;
            }
            throw e;
        }
    }

    /** El cobro se pagó: la factura pasa a PAGADA y sus asientos a VENDIDO (una sola vez). */
    private void confirmar(String numero) {
        Transaccion.ejecutar(cn -> {
            if (facturaDao.resolver(cn, numero, Factura.PAGADA)) {
                asientoDao.vender(cn, numero);
            }
            return null;
        });
    }

    private void anular(Factura factura) {
        factura.detalles().stream().collect(Collectors.groupingBy(DetalleFactura::localidadFifa))
                .forEach((localidad, detalles) -> fifa.reintegrar(localidad, detalles.size(), factura.numero()));
        Transaccion.ejecutar(cn -> {
            if (facturaDao.resolver(cn, factura.numero(), Factura.ANULADA)) {
                asientoDao.liberarDe(cn, factura.numero());
            }
            return null;
        });
    }

    private void liberarInterrumpida(String factura, List<Asiento> asientos) {
        try {
            Map<String, List<Asiento>> porLocalidad = asientos.stream().collect(Collectors.groupingBy(Asiento::localidadFifa));
            porLocalidad.forEach((localidad, lista) -> fifa.reintegrar(localidad, lista.size(), factura));
            Transaccion.ejecutar(cn -> {
                asientoDao.liberarDe(cn, factura);
                return null;
            });
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "No se pudieron liberar los asientos de {0}: {1}", new Object[]{factura, e.getMessage()});
        }
    }
}
