package ec.edu.monster.servicios;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.FacturaDao;
import ec.edu.monster.datos.PasarelaBanco;
import ec.edu.monster.datos.PasarelaFifa;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.LocalidadFifa;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.vista.SolicitudFacturaDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Compra de boletos y factura. Los asientos tienen que estar reservados por el
 * comprador. El precio lo da la Federación.
 * <ul>
 * <li>EFECTIVO: 12 % de descuento; la factura se emite enseguida.</li>
 * <li>CREDITO: el Core decide si es sujeto de crédito y si el total no supera
 * el monto máximo; si aprueba, guarda la amortización y se emite.</li>
 * <li>QR: el Core crea un cobro; la factura queda PENDIENTE hasta que el
 * cliente lo paga con POST /facturas/{numero}/pago-qr.</li>
 * </ul>
 * Al emitir: decremento en la Federación, asientos VENDIDO y un detalle por
 * asiento, todo con los asientos bloqueados (no se puede vender dos veces).
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioFacturacion {

    private static final Logger LOG = Logger.getLogger(ServicioFacturacion.class.getName());
    private static final Set<String> METODOS = Set.of("EFECTIVO", "CREDITO", "QR");
    private static final DateTimeFormatter NUMERO = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ConexionBD bd = ConexionBD.getInstancia();

    @Inject
    private AsientoDao asientoDao;
    @Inject
    private FacturaDao facturaDao;
    @Inject
    private PasarelaFifa fifa;
    @Inject
    private PasarelaBanco banco;
    @Inject
    private ServicioReserva reservas;

    @Inject
    @ConfigProperty(name = "factura.iva")
    private BigDecimal porcentajeIva;
    @Inject
    @ConfigProperty(name = "factura.descuentoEfectivo")
    private BigDecimal porcentajeDescuento;

    /** Solicitud ya validada. */
    private record Pedido(String metodo, Integer plazo, List<String> asientos, Map<String, String> ocupantes) {
    }

    /**
     * Valores de la compra sin guardar nada (pantalla de pago).
     */
    public Cotizacion cotizar(Sesion sesion, SolicitudFacturaDto solicitud) throws ExcepcionServicio {
        Pedido pedido = validar(sesion, solicitud);
        return bd.transaccion(cn -> {
            verificarReservas(cn, sesion, pedido.asientos());
            return cotizacion(pedido);
        });
    }

    public Factura facturar(Sesion sesion, SolicitudFacturaDto solicitud) throws ExcepcionServicio {
        Pedido pedido = validar(sesion, solicitud);
        String numero = bd.transaccion(cn -> {
            verificarReservas(cn, sesion, pedido.asientos());
            Cotizacion c = cotizacion(pedido);
            String num = "FAC-" + LocalDateTime.now().format(NUMERO) + "-"
                    + ThreadLocalRandom.current().nextInt(100, 1000);
            Integer credito = null;
            String token = null;
            String estado = "EMITIDA";
            switch (pedido.metodo()) {
                case "CREDITO" -> credito = banco.otorgarCredito(sesion.cedula(), c.total(), pedido.plazo(), num)
                        .codigo();
                case "QR" -> {
                    token = banco.crearCobro(num, c.total()).token();
                    estado = "PENDIENTE";
                }
                default -> {
                }
            }
            List<FacturaDao.Linea> lineas = c.boletos().stream()
                    .map(b -> new FacturaDao.Linea(b.asiento(), b.precio(), b.ocupante())).toList();
            facturaDao.insertar(cn, new Factura(num, LocalDateTime.now(), c.subtotal(), c.descuento(), c.iva(),
                    c.total(), pedido.metodo(), estado, pedido.plazo(), credito, token, sesion.cedula(), null,
                    List.of()), lineas);
            if ("PENDIENTE".equals(estado)) {
                // La reserva se renueva para que dure lo mismo que el QR
                asientoDao.reservar(cn, pedido.asientos(), sesion.cedula());
            } else {
                vender(cn, pedido.asientos(), num, credito);
            }
            return num;
        });
        return factura(sesion, numero);
    }

    /**
     * Paga con QR una factura PENDIENTE desde una cuenta del cliente. El banco
     * debita al cliente y acredita a TicketPremium; luego se emite la factura.
     * Si el QR o la reserva vencieron, la factura queda ANULADA (FAC-004).
     */
    public Factura pagarQr(Sesion sesion, String numero, String cuenta) throws ExcepcionServicio {
        String num = ServicioValidacion.codigo(numero, "número de factura", 30);
        String cta = ServicioValidacion.texto(cuenta, "cuenta", 50);
        boolean anulada = bd.transaccion(cn -> {
            Factura f = propia(cn, sesion, num, true);
            if (!"PENDIENTE".equals(f.estado())) {
                throw new ExcepcionServicio(CodigoError.FAC_002);
            }
            List<String> asientos = facturaDao.detalles(cn, num).stream().map(d -> d.asientoCodigo()).toList();
            try {
                verificarReservas(cn, sesion, asientos);
                banco.pagarCobro(f.tokenQr(), sesion.cedula(), cta, num);
            } catch (ExcepcionServicio e) {
                if (e.getCodigoError() != CodigoError.ASI_003 && e.getCodigoError() != CodigoError.QR_003) {
                    throw e;
                }
                anular(cn, f, asientos);
                return true;
            }
            vender(cn, asientos, num, null);
            facturaDao.cambiarEstado(cn, num, "EMITIDA");
            return false;
        });
        if (anulada) {
            throw new ExcepcionServicio(CodigoError.FAC_004);
        }
        return factura(sesion, num);
    }

    /**
     * Mis compras (CLIENTE) o todas las facturas (ADMIN).
     */
    public List<Factura> listar(Sesion sesion) throws ExcepcionServicio {
        return bd.transaccion(cn -> facturaDao.listar(cn, sesion.esAdmin() ? null : sesion.cedula()));
    }

    /**
     * Factura con sus boletos. Si está PENDIENTE y el QR ya venció en el banco, se anula.
     */
    public Factura factura(Sesion sesion, String numero) throws ExcepcionServicio {
        String num = ServicioValidacion.codigo(numero, "número de factura", 30);
        Factura cabecera = bd.transaccion(cn -> propia(cn, sesion, num, false));
        if ("PENDIENTE".equals(cabecera.estado())
                && "EXPIRADO".equals(banco.consultarCobro(cabecera.tokenQr()).estado())) {
            bd.transaccion(cn -> {
                Factura f = propia(cn, sesion, num, true);
                if ("PENDIENTE".equals(f.estado())) {
                    anular(cn, f, facturaDao.detalles(cn, num).stream().map(d -> d.asientoCodigo()).toList());
                }
                return null;
            });
        }
        return bd.transaccion(cn -> {
            Factura f = propia(cn, sesion, num, false);
            return new Factura(f.numero(), f.fecha(), f.subtotal(), f.descuento(), f.iva(), f.total(),
                    f.metodoPago(), f.estado(), f.plazoMeses(), f.creditoCodigo(), f.tokenQr(), f.clienteCedula(),
                    f.clienteNombre(), facturaDao.detalles(cn, num));
        });
    }

    /**
     * Pregunta al Core si el usuario es sujeto de crédito y cuál es su monto máximo.
     */
    public EvaluacionBanco evaluarCredito(Sesion sesion) throws ExcepcionServicio {
        return banco.evaluar(sesion.cedula());
    }

    /**
     * Cuentas bancarias del usuario, para elegir desde cuál pagar con QR.
     */
    public List<CuentaBanco> cuentas(Sesion sesion) throws ExcepcionServicio {
        return banco.cuentas(sesion.cedula());
    }

    /**
     * Tabla de amortización del crédito de una factura, leída del Core.
     */
    public CreditoBanco amortizacion(Sesion sesion, String numero) throws ExcepcionServicio {
        Factura f = factura(sesion, numero);
        if (f.creditoCodigo() == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "La factura no se pagó a crédito");
        }
        return banco.credito(f.creditoCodigo());
    }

    /**
     * Texto del QR de la factura: si está pendiente, el cobro del banco; si
     * no, el boleto (número y total).
     */
    public String textoQr(Sesion sesion, String numero) throws ExcepcionServicio {
        Factura f = factura(sesion, numero);
        return "PENDIENTE".equals(f.estado()) ? "TICKETPREMIUM|PAY|" + f.tokenQr()
                : "TICKETPREMIUM|FACTURA|" + f.numero() + "|" + f.estado() + "|" + f.total();
    }

    private Pedido validar(Sesion sesion, SolicitudFacturaDto s) throws ExcepcionServicio {
        ServicioValidacion.requerido(s, "cuerpo");
        String metodo = s.metodoPago == null ? null : s.metodoPago.trim().toUpperCase();
        if (!METODOS.contains(metodo)) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "La forma de pago debe ser una de " + METODOS);
        }
        Integer plazo = null;
        if ("CREDITO".equals(metodo)) {
            if (s.plazoMeses == null || s.plazoMeses < 3 || s.plazoMeses > 18) {
                throw new ExcepcionServicio(CodigoError.FAC_003);
            }
            plazo = s.plazoMeses;
        }
        ServicioValidacion.requerido(s.items, "items");
        List<String> codigos = new ArrayList<>();
        Map<String, String> ocupantes = new HashMap<>();
        for (SolicitudFacturaDto.Item item : s.items) {
            ServicioValidacion.requerido(item, "item");
            codigos.add(item.asiento);
            String ocupante = ServicioValidacion.opcional(item.ocupante, "ocupante", 150);
            ocupantes.put(item.asiento == null ? "" : item.asiento.trim(), ocupante == null ? sesion.nombre() : ocupante);
        }
        return new Pedido(metodo, plazo, ServicioReserva.asientos(codigos), ocupantes);
    }

    /**
     * Bloquea los asientos y exige que sigan reservados por el comprador.
     */
    private void verificarReservas(Connection cn, Sesion sesion, List<String> asientos)
            throws SQLException, ExcepcionServicio {
        asientoDao.liberarVencidas(cn, reservas.minutos());
        List<AsientoDao.Bloqueado> bloqueados = asientoDao.bloquear(cn, asientos);
        if (bloqueados.size() != asientos.size()) {
            throw new ExcepcionServicio(CodigoError.ASI_001);
        }
        for (AsientoDao.Bloqueado a : bloqueados) {
            if ("VENDIDO".equals(a.estado())) {
                throw new ExcepcionServicio(CodigoError.ASI_002, "El asiento " + a.codigo() + " ya fue vendido");
            }
            if (!"RESERVADO".equals(a.estado()) || !sesion.cedula().equals(a.reservadoPor())) {
                throw new ExcepcionServicio(CodigoError.ASI_003, "Reserve otra vez el asiento " + a.codigo());
            }
        }
    }

    /**
     * Precio de cada asiento según la Federación (una consulta por partido).
     */
    private Cotizacion cotizacion(Pedido pedido) throws ExcepcionServicio {
        Map<String, Map<String, LocalidadFifa>> porPartido = new HashMap<>();
        List<Cotizacion.Linea> lineas = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (String asiento : pedido.asientos()) {
            String localidad = LocalidadFifa.deAsiento(asiento);
            String partido = localidad.substring(2, localidad.lastIndexOf('-'));
            Map<String, LocalidadFifa> localidades = porPartido.get(partido);
            if (localidades == null) {
                localidades = new HashMap<>();
                for (LocalidadFifa l : fifa.localidades(partido)) {
                    localidades.put(l.codigo(), l);
                }
                porPartido.put(partido, localidades);
            }
            LocalidadFifa l = localidades.get(localidad);
            if (l == null) {
                throw new ExcepcionServicio(CodigoError.LOC_002, "La localidad del asiento " + asiento
                        + " ya no tiene disponibilidad");
            }
            lineas.add(new Cotizacion.Linea(asiento, partido, l.descripcion(), l.precio(),
                    pedido.ocupantes().get(asiento)));
            subtotal = subtotal.add(l.precio());
        }
        CalculadoraFactura.Totales t = CalculadoraFactura.totales(subtotal, pedido.metodo(), porcentajeDescuento,
                porcentajeIva);
        return new Cotizacion(pedido.metodo(), lineas, t.subtotal(), t.descuento(), t.iva(), t.total());
    }

    /**
     * Decrementa en la Federación (una llamada por localidad) y marca VENDIDO.
     * shortcut: no hay transacción distribuida; si la Federación falla después
     * de que el banco aprobó un crédito o cobró un QR, se revierte lo local y
     * queda registrado en el log para conciliar a mano. Se mejoraría con un
     * servicio de reverso en la Federación y en el banco.
     */
    private void vender(Connection cn, List<String> asientos, String factura, Integer credito)
            throws SQLException, ExcepcionServicio {
        Map<String, List<String>> porLocalidad = new LinkedHashMap<>();
        for (String asiento : asientos) {
            porLocalidad.computeIfAbsent(LocalidadFifa.deAsiento(asiento), k -> new ArrayList<>()).add(asiento);
        }
        try {
            for (var entrada : porLocalidad.entrySet()) {
                fifa.decrementar(entrada.getKey(), entrada.getValue());
            }
        } catch (ExcepcionServicio e) {
            LOG.log(Level.SEVERE, "Venta {0} sin decremento completo en la Federación (crédito {1}): {2}",
                    new Object[]{factura, credito, e.getMessage()});
            throw e;
        }
        asientoDao.vender(cn, asientos);
    }

    private void anular(Connection cn, Factura f, List<String> asientos) throws SQLException {
        facturaDao.cambiarEstado(cn, f.numero(), "ANULADA");
        asientoDao.liberar(cn, asientos, f.clienteCedula());
    }

    /**
     * La factura si es del usuario (o si es ADMIN); si no, FAC-001, sin revelar que existe.
     */
    private Factura propia(Connection cn, Sesion sesion, String numero, boolean bloquear)
            throws SQLException, ExcepcionServicio {
        Factura f = facturaDao.cabecera(cn, numero, bloquear).orElseThrow(() -> new ExcepcionServicio(CodigoError.FAC_001));
        if (!sesion.esAdmin() && !sesion.cedula().equals(f.clienteCedula())) {
            throw new ExcepcionServicio(CodigoError.FAC_001);
        }
        return f;
    }
}
