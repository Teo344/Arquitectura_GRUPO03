package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.ServicioValidacion.vacio;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.datos.CompraEnCursoDao;
import ec.edu.monster.datos.FacturaDao;
import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.datos.ReporteDao;
import ec.edu.monster.integracion.ClienteBancoRest;
import ec.edu.monster.integracion.ClienteFifaRest;
import ec.edu.monster.integracion.DatosBanco;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.CompraEnCurso;
import ec.edu.monster.modelo.DetalleFactura;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.ItemCarrito;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.modelo.Totales;
import ec.edu.monster.modelo.VentaLocalidad;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.vista.EvaluacionCreditoDto;
import ec.edu.monster.vista.FacturaDto;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.OcupanteDto;
import ec.edu.monster.vista.ReporteVentasDto;
import ec.edu.monster.vista.SimulacionDto;
import ec.edu.monster.vista.SolicitudCompraDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Venta de boletos (el mashup): carrito de TicketPremium, precios de la Federación, crédito directo y
 * cobro QR del Banco, y conversión de moneda.
 * <p>
 * Una compra toca tres bases en tres sistemas, así que sigue una saga con compensación:
 * <ol>
 * <li>Los asientos del carrito pasan a la factura (ReservadoPor = FAC-...): no vencen ni se pueden
 * comprar dos veces. La compra queda anotada en ComprasEnCurso.</li>
 * <li>La Federación baja la disponibilidad de cada localidad (referencia = número de factura).</li>
 * <li>El Banco aprueba el crédito o genera el cobro QR (referencia = número de factura).</li>
 * <li>Una transacción de TicketPremium guarda la factura y vende los asientos.</li>
 * </ol>
 * Si un paso falla se deshacen los anteriores: el Banco anula, la Federación reintegra y los asientos
 * vuelven al carrito. Las llamadas son idempotentes por la referencia. Si el servidor se apaga a la
 * mitad, o un sistema no responde al deshacer, la conciliación periódica termina de deshacerla con lo
 * anotado en ComprasEnCurso.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioVenta {

    private static final Logger LOG = Logger.getLogger(ServicioVenta.class.getName());
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Lo que se sabe de una compra en curso; compensar lo usa para deshacer lo que se alcanzó a pedir. */
    private static final class Compra {

        private final String numero = nuevoNumero();
        private final String forma;
        private final Integer plazo;
        private final Cliente comprador;
        private final Sesion sesion;
        private List<ItemCarrito> items;
        private Map<String, OcupanteDto> ocupantes;
        private Totales totales;
        private boolean bancoLlamado;
        private int minutosQr;
        private DatosBanco.Credito credito;
        private DatosBanco.Cobro cobro;

        private Compra(String forma, Integer plazo, Cliente comprador, Sesion sesion) {
            this.forma = forma;
            this.plazo = plazo;
            this.comprador = comprador;
            this.sesion = sesion;
        }

        private Map<String, Long> porLocalidadFifa() {
            return items.stream().collect(Collectors.groupingBy(i -> i.asiento().localidadFifa(), Collectors.counting()));
        }
    }

    private final PartidoDao partidoDao = new PartidoDao();
    private final AsientoDao asientoDao = new AsientoDao();
    private final ClienteDao clienteDao = new ClienteDao();
    private final FacturaDao facturaDao = new FacturaDao();
    private final ReporteDao reporteDao = new ReporteDao();
    private final CompraEnCursoDao compraDao = new CompraEnCursoDao();
    private final ServicioValidacion validacion = new ServicioValidacion();
    private final ReglaOcupantes reglaOcupantes = new ReglaOcupantes();

    @Inject
    private ServicioCarrito carrito;

    @Inject
    private ServicioPagoQr pagoQr;

    @Inject
    private ServicioConversion conversion;

    @Inject
    private ClienteFifaRest fifa;

    @Inject
    private ClienteBancoRest banco;

    @Inject
    @ConfigProperty(name = "factura.iva", defaultValue = "15")
    BigDecimal iva;

    @Inject
    @ConfigProperty(name = "factura.descuento-efectivo", defaultValue = "12")
    BigDecimal descuento;

    @Inject
    @ConfigProperty(name = "banco.cuenta-empresa", defaultValue = "90000001")
    String cuentaEmpresa;

    @Inject
    @ConfigProperty(name = "qr.minutos-vigencia", defaultValue = "15")
    int minutosQr;

    // ---------------- Simulación y compra ----------------

    public SimulacionDto simular(Sesion sesion, SolicitudCompraDto solicitud) {
        String forma = formaPago(solicitud.formaPago);
        Cliente comprador = comprador(sesion, solicitud.clienteCedula);
        Integer plazo = Factura.CREDITO.equals(forma) && solicitud.plazoMeses != null ? plazo(solicitud.plazoMeses) : null;
        List<ItemCarrito> items = carrito.conPrecios(Transaccion.ejecutar(cn -> porFacturar(cn, sesion)));
        Totales totales = totales(items, forma);
        SimulacionDto dto = new SimulacionDto();
        dto.clienteCedula = comprador.cedula();
        dto.cliente = comprador.nombreCompleto();
        dto.formaPago = forma;
        dto.plazoMeses = plazo;
        dto.items = items.stream().map(Mapeador::item).toList();
        dto.totales = totales;
        if (Factura.CREDITO.equals(forma)) {
            dto.credito = evaluarCredito(comprador, totales.total(), plazo);
        }
        if (!vacio(solicitud.moneda)) {
            dto.conversion = Mapeador.conversion(conversion.convertir(totales.total(), solicitud.moneda), totales);
        }
        return dto;
    }

    private EvaluacionCreditoDto evaluarCredito(Cliente comprador, BigDecimal total, Integer plazo) {
        DatosBanco.Evaluacion evaluacion = banco.sujetoCredito(comprador.cedula());
        EvaluacionCreditoDto dto = new EvaluacionCreditoDto();
        dto.sujetoCredito = evaluacion.sujetoCredito;
        dto.motivos = evaluacion.motivos.stream().map(m -> m.descripcion).toList();
        dto.montoMaximo = evaluacion.montoMaximo;
        dto.alcanza = evaluacion.sujetoCredito && total.compareTo(evaluacion.montoMaximo) <= 0;
        if (plazo != null) {
            dto.simulacion = banco.simular(total, plazo);
        }
        return dto;
    }

    public FacturaDto comprar(Sesion sesion, SolicitudCompraDto solicitud) {
        String forma = formaPago(solicitud.formaPago);
        Integer plazo = Factura.CREDITO.equals(forma) ? plazo(solicitud.plazoMeses) : null;
        Compra compra = new Compra(forma, plazo, comprador(sesion, solicitud.clienteCedula), sesion);
        apartarAsientos(compra, ocupantes(solicitud.ocupantes));
        try {
            compra.items = carrito.conPrecios(compra.items);
            compra.totales = totales(compra.items, forma);
            compra.porLocalidadFifa().forEach((localidad, cantidad) -> fifa.decrementar(localidad, cantidad.intValue(), compra.numero));
            pedirAlBanco(compra);
            guardarFactura(compra);
        } catch (RuntimeException e) {
            compensar(compra, e);
            throw e;
        }
        return factura(compra.numero, sesion, null);
    }

    /** El carrito si se puede facturar: tiene asientos y ninguno es de un partido que ya empezó. */
    private List<ItemCarrito> porFacturar(Connection cn, Sesion sesion) throws SQLException {
        List<ItemCarrito> items = carrito.vigentes(cn, sesion);
        if (items.isEmpty()) {
            throw new ExcepcionServicio(CodigoError.CAR_001);
        }
        carrito.exigirPorJugar(cn, items.stream().map(ItemCarrito::partido).toList());
        return items;
    }

    /** Paso 1: cada asiento del carrito tiene su ocupante y pasa a la factura. */
    private void apartarAsientos(Compra compra, Map<String, OcupanteDto> indicados) {
        compra.items = Transaccion.ejecutar(cn -> {
            List<ItemCarrito> items = porFacturar(cn, compra.sesion);
            List<String> codigos = items.stream().map(i -> i.asiento().codigo()).toList();
            if (!codigos.containsAll(indicados.keySet())) {
                throw new ExcepcionServicio(CodigoError.FAC_003);
            }
            compra.ocupantes = ReglaOcupantes.completar(items, indicados, compra.comprador);
            reglaOcupantes.exigir(cn, items, compra.ocupantes);
            if (asientoDao.apartar(cn, codigos, compra.sesion.cedula(), compra.numero) != codigos.size()) {
                throw new ExcepcionServicio(CodigoError.CAR_003);
            }
            compra.items = items;
            for (Map.Entry<String, Long> e : compra.porLocalidadFifa().entrySet()) {
                compraDao.insertar(cn, new CompraEnCurso(compra.numero, e.getKey(), e.getValue().intValue()));
            }
            return items;
        });
    }

    /** Paso 3: crédito directo o cobro QR a la cuenta de TicketPremium. */
    private void pedirAlBanco(Compra compra) {
        if (Factura.QR.equals(compra.forma)) {
            compra.minutosQr = vigenciaQr(compra.items);
        }
        compra.bancoLlamado = !Factura.EFECTIVO.equals(compra.forma);
        if (Factura.CREDITO.equals(compra.forma)) {
            compra.credito = banco.crearCredito(compra.comprador.cedula(), compra.totales.total(), compra.plazo, compra.numero);
        } else if (Factura.QR.equals(compra.forma)) {
            compra.cobro = crearCobro(compra);
        }
    }

    /** qr.minutos-vigencia, o menos si el primer partido empieza antes: un QR no se paga con el partido empezado. */
    private int vigenciaQr(List<ItemCarrito> items) {
        LocalDateTime ahora = Transaccion.consultar(Transaccion::ahora);
        LocalDateTime inicio = items.stream().map(i -> i.partido().fechaHora()).min(LocalDateTime::compareTo).orElseThrow();
        int minutos = (int) Math.min(minutosQr, ChronoUnit.MINUTES.between(ahora, inicio));
        if (minutos < 1) {
            throw new ExcepcionServicio(CodigoError.PAR_002, List.of("El partido está por empezar: no alcanza el tiempo para pagar con QR"));
        }
        return minutos;
    }

    private DatosBanco.Cobro crearCobro(Compra compra) {
        return banco.crearCobro(cuentaEmpresa, compra.totales.total(), "TicketPremium FIFA 2026 - factura " + compra.numero,
                compra.numero, compra.minutosQr);
    }

    /** Paso 4: la factura y la venta de los asientos, en una transacción. */
    private void guardarFactura(Compra compra) {
        Cliente comprador = compra.comprador;
        DatosBanco.Cobro cobro = compra.cobro;
        Factura factura = new Factura(compra.numero, null, compra.totales, compra.forma, comprador.cedula(), comprador.nombreCompleto(),
                cobro == null ? Factura.PAGADA : Factura.PENDIENTE_QR, compra.credito == null ? null : compra.credito.codigo, compra.plazo,
                cobro == null ? null : cobro.token, cobro == null ? null : LocalDateTime.parse(cobro.fechaVencimiento),
                compra.sesion.esAdmin() ? compra.sesion.cedula() : null, List.of());
        Transaccion.ejecutar(cn -> {
            // Si la conciliación ya la dio por interrumpida, sus asientos quedaron libres
            if (!compraDao.eliminar(cn, compra.numero) || asientoDao.contarReservados(cn, compra.numero) != compra.items.size()) {
                throw new ExcepcionServicio(CodigoError.CAR_003);
            }
            reglaOcupantes.exigirBloqueando(cn, compra.items, compra.ocupantes);
            facturaDao.insertar(cn, factura);
            for (ItemCarrito item : compra.items) {
                OcupanteDto ocupante = compra.ocupantes.get(item.asiento().codigo());
                facturaDao.insertarDetalle(cn, compra.numero, new DetalleFactura(item.asiento().codigo(), null, null, 0, null, null, null,
                        null, null, item.precio(), ocupante.nombre, ocupante.cedula));
            }
            if (cobro == null && asientoDao.vender(cn, compra.numero) != compra.items.size()) {
                throw new ExcepcionServicio(CodigoError.CAR_003);
            }
            return null;
        });
    }

    /**
     * Deshace los pasos de una compra que falló. Cada paso se intenta aunque otro falle. Si algo no se
     * pudo deshacer, o un sistema no respondió y no se sabe qué alcanzó a hacer, la compra sigue en
     * ComprasEnCurso y la conciliación periódica la vuelve a deshacer.
     */
    private void compensar(Compra compra, RuntimeException causa) {
        String numero = compra.numero;
        boolean seguro = !(causa instanceof ExcepcionServicio e && (e.es(CodigoError.INT_001) || e.es(CodigoError.INT_002)));
        if (compra.bancoLlamado && Factura.CREDITO.equals(compra.forma)) {
            seguro &= intentar("anular el crédito de " + numero, () -> banco.anularCreditoDe(numero));
        } else if (compra.bancoLlamado) {
            // Sin respuesta del Banco no se sabe si creó el cobro: pedirlo otra vez con la misma referencia devuelve el mismo
            intentar("anular el cobro QR de " + numero,
                    () -> banco.anularCobro((compra.cobro == null ? crearCobro(compra) : compra.cobro).token));
        }
        for (Map.Entry<String, Long> l : compra.porLocalidadFifa().entrySet()) {
            seguro &= intentar("reintegrar " + l.getKey() + " de " + numero,
                    () -> fifa.reintegrar(l.getKey(), l.getValue().intValue(), numero));
        }
        boolean terminada = seguro;
        intentar("devolver al carrito los asientos de " + numero, () -> Transaccion.ejecutar(cn -> {
            asientoDao.devolverAlCarrito(cn, numero, compra.sesion.cedula());
            if (terminada) {
                compraDao.eliminar(cn, numero);
            }
            return null;
        }));
    }

    /** false si no se pudo. */
    private static boolean intentar(String que, Runnable accion) {
        try {
            accion.run();
            return true;
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Compensación: no se pudo {0}: {1}", new Object[]{que, e.getMessage()});
            return false;
        }
    }

    private Totales totales(List<ItemCarrito> items, String forma) {
        return CalculadoraFactura.calcular(ServicioCarrito.subtotal(items), forma, iva, descuento);
    }

    private static String formaPago(String valor) {
        String forma = valor == null ? "" : valor.strip().toUpperCase(Locale.ROOT);
        if (!List.of(Factura.EFECTIVO, Factura.CREDITO, Factura.QR).contains(forma)) {
            throw new ExcepcionServicio(CodigoError.FAC_002);
        }
        return forma;
    }

    private static Integer plazo(Integer plazo) {
        if (plazo == null || plazo < 3 || plazo > 18) {
            throw new ExcepcionServicio(CodigoError.FAC_006);
        }
        return plazo;
    }

    /** El cliente compra para sí mismo; el ADMIN puede facturar a otro cliente con su cédula. */
    private Cliente comprador(Sesion sesion, String clienteCedula) {
        String cedula = vacio(clienteCedula) ? sesion.cedula() : validacion.validarCedula(clienteCedula);
        if (!cedula.equals(sesion.cedula()) && !sesion.esAdmin()) {
            throw new ExcepcionServicio(CodigoError.AUTH_005);
        }
        Cliente cliente = Transaccion.consultar(cn -> clienteDao.buscar(cn, cedula));
        if (cliente == null) {
            throw new ExcepcionServicio(CodigoError.CLI_001);
        }
        return cliente;
    }

    /** Los ocupantes por código de asiento; uno inválido o repetido responde FAC-003. */
    private Map<String, OcupanteDto> ocupantes(List<OcupanteDto> solicitados) {
        Map<String, OcupanteDto> ocupantes = new HashMap<>();
        for (OcupanteDto o : solicitados == null ? List.<OcupanteDto>of() : solicitados) {
            try {
                OcupanteDto limpio = new OcupanteDto();
                limpio.asiento = validacion.validarCodigo(o == null ? null : o.asiento, 20);
                limpio.nombre = validacion.validarTexto(o.nombre, 200);
                limpio.cedula = validacion.validarCedula(o.cedula);
                if (ocupantes.put(limpio.asiento, limpio) != null) {
                    throw new ExcepcionServicio(CodigoError.FAC_003);
                }
            } catch (ExcepcionServicio e) {
                throw new ExcepcionServicio(CodigoError.FAC_003);
            }
            if (!ServicioValidacion.esNombrePersona(o.nombre.strip())) {
                throw new ExcepcionServicio(CodigoError.FAC_003,
                        List.of("El nombre \"" + o.nombre.strip() + "\" no es válido: use solo letras, espacios, punto, guion o apóstrofo"));
            }
        }
        return ocupantes;
    }

    private static String nuevoNumero() {
        byte[] bytes = new byte[4];
        ALEATORIO.nextBytes(bytes);
        return "FAC-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + HexFormat.of().withUpperCase().formatHex(bytes);
    }

    // ---------------- Facturas, créditos y cuentas ----------------

    public List<FacturaDto> facturas(Sesion sesion, String cedula) {
        String filtro;
        if (sesion.esAdmin()) {
            filtro = vacio(cedula) ? null : validacion.validarCedula(cedula);
        } else {
            filtro = sesion.cedula();
        }
        List<Factura> facturas = Transaccion.consultar(cn -> facturaDao.listar(cn, filtro));
        List<Factura> pendientes = facturas.stream().filter(Factura::pendiente).toList();
        if (!pendientes.isEmpty()) {
            pendientes.forEach(f -> pagoQr.conciliarSinFallar(f.numero()));
            facturas = Transaccion.consultar(cn -> facturaDao.listar(cn, filtro));
        }
        return facturas.stream().map(Mapeador::factura).toList();
    }

    /** Una factura con su detalle; la de otro cliente responde FAC-001 (no se revela que existe). */
    public FacturaDto factura(String numero, Sesion sesion, String moneda) {
        String n = validacion.validarCodigo(numero, 30);
        Factura factura = cargar(n, sesion);
        if (factura.pendiente()) {
            pagoQr.conciliarSinFallar(n);
            factura = cargar(n, sesion);
        }
        FacturaDto dto = Mapeador.factura(factura);
        dto.detalles = factura.detalles().stream().map(Mapeador::detalle).toList();
        dto.asientos = factura.detalles().size();
        if (factura.creditoCodigo() != null) {
            try {
                dto.credito = Mapeador.credito(banco.credito(factura.creditoCodigo()));
            } catch (ExcepcionServicio e) {
                dto.aviso = avisoSinBanco(e, "El Banco no respondió: no se muestra la tabla de amortización");
            }
        }
        if (factura.pendiente()) {
            agregarContenidoQr(dto, factura);
        }
        if (!vacio(moneda)) {
            dto.conversion = Mapeador.conversion(conversion.convertir(factura.totales().total(), moneda), factura.totales());
        }
        return dto;
    }

    private void agregarContenidoQr(FacturaDto dto, Factura factura) {
        try {
            dto.qr.contenidoQr = banco.cobro(factura.tokenQr()).contenidoQr;
        } catch (ExcepcionServicio e) {
            dto.aviso = avisoSinBanco(e, "El Banco no respondió: no se puede mostrar el código QR");
        }
    }

    private static String avisoSinBanco(ExcepcionServicio e, String aviso) {
        if (!e.es(CodigoError.INT_002)) {
            throw e;
        }
        return aviso;
    }

    public DatosBanco.Credito amortizacion(String numero, Sesion sesion) {
        Factura factura = cargar(validacion.validarCodigo(numero, 30), sesion);
        if (factura.creditoCodigo() == null) {
            throw new ExcepcionServicio(CodigoError.FAC_004);
        }
        return banco.credito(factura.creditoCodigo());
    }

    public List<DatosBanco.Credito> creditos(Sesion sesion, String cedula) {
        return banco.creditos(sesion.esAdmin() && !vacio(cedula) ? validacion.validarCedula(cedula) : sesion.cedula());
    }

    /** Un crédito con su tabla de amortización; el de otro cliente responde REC-001. */
    public DatosBanco.Credito credito(Sesion sesion, int codigo) {
        DatosBanco.Credito credito = banco.credito(codigo);
        if (!sesion.esAdmin() && !credito.cedula.equals(sesion.cedula())) {
            throw new ExcepcionServicio(CodigoError.REC_001);
        }
        return credito;
    }

    /** Paga la siguiente cuota de un crédito propio; el Banco valida el orden, la cuenta y el saldo. */
    public DatosBanco.Credito pagarCuota(Sesion sesion, int codigo, int numero, String cuentaOrigen) {
        return banco.pagarCuota(codigo, numero, sesion.cedula(), validacion.validarCodigo(cuentaOrigen, 20));
    }

    public List<DatosBanco.Cuenta> cuentasBancarias(Sesion sesion) {
        return banco.cuentas(sesion.cedula());
    }

    private Factura cargar(String numero, Sesion sesion) {
        Factura factura = Transaccion.consultar(cn -> facturaDao.buscar(cn, numero));
        if (factura == null || (!sesion.esAdmin() && !factura.clienteCedula().equals(sesion.cedula()))) {
            throw new ExcepcionServicio(CodigoError.FAC_001);
        }
        return factura;
    }

    // ---------------- Reporte ----------------

    /** Reporte "Resumen de ventas de un partido" (ADMIN). */
    public ReporteVentasDto reporte(String partido) {
        String c = validacion.validarCodigo(partido, 10);
        return Transaccion.consultar(cn -> {
            Partido p = partidoDao.buscar(cn, c);
            if (p == null) {
                throw new ExcepcionServicio(CodigoError.PAR_001);
            }
            ReporteVentasDto dto = new ReporteVentasDto();
            dto.partido = Mapeador.partido(p);
            dto.localidades = reporteDao.ventasPartido(cn, c);
            dto.totalAsientos = dto.localidades.stream().mapToInt(VentaLocalidad::asientos).sum();
            dto.totalVendidos = dto.localidades.stream().mapToInt(VentaLocalidad::vendidos).sum();
            dto.totalRecaudado = dto.localidades.stream().map(VentaLocalidad::recaudado).reduce(BigDecimal.ZERO, BigDecimal::add);
            return dto;
        });
    }
}
