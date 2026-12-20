package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.ServicioValidacion.vacio;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.CompraEnCursoDao;
import ec.edu.monster.datos.FacturaDao;
import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.integracion.ClienteBancoRest;
import ec.edu.monster.integracion.ClienteFifaRest;
import ec.edu.monster.integracion.DatosBanco;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.CompraEnCurso;
import ec.edu.monster.modelo.DetalleFactura;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.vista.CobroQrDto;
import ec.edu.monster.vista.PagoQrDto;
import ec.edu.monster.vista.SolicitudPagoQrDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;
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
    private final PartidoDao partidoDao = new PartidoDao();
    private final CompraEnCursoDao compraDao = new CompraEnCursoDao();
    private final ServicioValidacion validacion = new ServicioValidacion();

    @Inject
    private ServicioCarrito carrito;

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
        if (factura.pendiente()) {
            exigirPorJugar(factura.numero());
        }
        DatosBanco.Pago pago = banco.pagarCobro(factura.tokenQr(), cuenta, sesion.cedula(), clave);
        // El dinero ya se movió: si la factura no se puede actualizar ahora, lo hace la conciliación
        conciliarSinFallar(factura.numero());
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

    /** No se cobra una factura con un partido que ya empezó (por si el ADMIN adelantó el horario). */
    private void exigirPorJugar(String numero) {
        Transaccion.consultar(cn -> {
            List<Partido> partidos = new ArrayList<>();
            for (String codigo : facturaDao.buscar(cn, numero).detalles().stream().map(DetalleFactura::partidoCodigo).distinct().toList()) {
                partidos.add(partidoDao.buscar(cn, codigo));
            }
            carrito.exigirPorJugar(cn, partidos);
            return null;
        });
    }

    /** El pago de un cobro ya pagado (comprobante), sin el saldo de la cuenta; QR-001 si todavía no se paga. */
    public PagoQrDto comprobante(String token) {
        Factura factura = porToken(token);
        DatosBanco.Pago pago = banco.pagoDeCobro(factura.tokenQr());
        PagoQrDto dto = new PagoQrDto();
        dto.token = pago.token;
        dto.factura = factura.numero();
        dto.estadoFactura = factura.estado();
        dto.cuentaOrigen = pago.cuentaOrigen;
        dto.importe = pago.importe;
        dto.fecha = pago.fecha;
        return dto;
    }

    /**
     * El comprador (o el ADMIN) desiste de una factura pendiente: el Banco anula el cobro, la Federación
     * reintegra y los asientos quedan libres. Si justo se pagó, la factura queda PAGADA y responde FAC-008.
     */
    public CobroQrDto cancelar(String token, Sesion sesion) {
        Factura factura = porToken(token);
        if (!sesion.esAdmin() && !factura.clienteCedula().equals(sesion.cedula())) {
            throw new ExcepcionServicio(CodigoError.AUTH_005);
        }
        if (factura.pendiente() && anuladoEnBanco(factura)) {
            conciliar(factura.numero());
            return cobro(token);
        }
        conciliarSinFallar(factura.numero());
        throw new ExcepcionServicio(CodigoError.FAC_008);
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

    /** Conciliación periódica: facturas PENDIENTE_QR y compras interrumpidas. */
    public void conciliarPendientes() {
        Transaccion.consultar(facturaDao::pendientesQr).forEach(this::conciliarSinFallar);
        Transaccion.consultar(cn -> compraDao.interrumpidas(cn, minutosReserva)).forEach(this::deshacerInterrumpida);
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

    /**
     * El cobro se pagó: la factura pasa a PAGADA y todos sus asientos a VENDIDO (una sola vez). Si falta
     * alguno no se guarda nada y la factura sigue pendiente de conciliar.
     */
    private void confirmar(String numero) {
        Transaccion.ejecutar(cn -> {
            if (facturaDao.resolver(cn, numero, Factura.PAGADA)) {
                int esperados = facturaDao.buscar(cn, numero).detalles().size();
                int vendidos = asientoDao.vender(cn, numero);
                if (vendidos != esperados) {
                    throw new IllegalStateException("tiene " + esperados + " asientos y solo se podían vender " + vendidos);
                }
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

    /**
     * Una compra que no llegó a guardar su factura (el servidor se apagó o un sistema no respondió):
     * libera sus asientos, anula el crédito en el Banco y reintegra en la Federación. Solo sale de
     * ComprasEnCurso cuando todo se deshizo; si no, se intenta en la siguiente vuelta.
     */
    private void deshacerInterrumpida(String numero) {
        try {
            List<CompraEnCurso> localidades = Transaccion.ejecutar(cn -> {
                List<CompraEnCurso> lista = compraDao.buscarBloqueando(cn, numero);
                if (!lista.isEmpty()) {
                    asientoDao.liberarDe(cn, numero);
                }
                return lista;
            });
            if (localidades.isEmpty()) {
                return; // La compra terminó mientras tanto
            }
            banco.anularCreditoDe(numero);
            localidades.forEach(l -> fifa.reintegrar(l.localidadFifa(), l.cantidad(), numero));
            Transaccion.ejecutar(cn -> compraDao.eliminar(cn, numero));
            LOG.log(Level.INFO, "Se deshizo la compra interrumpida {0}", numero);
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "No se pudo deshacer la compra {0}: {1}", new Object[]{numero, e.getMessage()});
        }
    }
}
