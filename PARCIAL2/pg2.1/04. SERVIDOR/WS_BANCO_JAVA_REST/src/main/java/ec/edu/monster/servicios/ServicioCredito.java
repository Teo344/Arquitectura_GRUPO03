package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.CalculadoraAmortizacion.redondear;

import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.datos.CreditoDao;
import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Credito;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Cuota;
import ec.edu.monster.modelo.DatosReglas;
import ec.edu.monster.modelo.EvaluacionCredito;
import ec.edu.monster.modelo.MotivoRechazo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Módulo de crédito del PDF.
 * <p>
 * Sujeto de crédito: (1) es cliente (activo) del banco, (2) tiene al menos un depósito en el último
 * mes, (3) no es hombre menor de 25 años y (4) no tiene un crédito ACTIVO. Monto máximo: ((promedio
 * de depósitos - promedio de retiros de los últimos 3 meses) × 30 %) × 6. El texto del PDF dice 35 %,
 * pero su fórmula dice 30 %: se usa la fórmula, como en EX.1.1.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioCredito {

    private static final BigDecimal PORCENTAJE = new BigDecimal("0.30");
    private static final BigDecimal MULTIPLICADOR = BigDecimal.valueOf(6);
    private static final String ACTIVO = "ACTIVO";
    private static final String ANULADO = "ANULADO";
    private static final String CANCELADO = "CANCELADO";

    private final ClienteDao clienteDao = new ClienteDao();
    private final CuentaDao cuentaDao = new CuentaDao();
    private final CreditoDao creditoDao = new CreditoDao();
    private final ServicioValidacion validacion = new ServicioValidacion();

    @Inject
    @ConfigProperty(name = "credito.tasa-anual", defaultValue = "16.5")
    BigDecimal tasaAnual;

    @Inject
    @ConfigProperty(name = "credito.plazo-minimo", defaultValue = "3")
    int plazoMinimo;

    @Inject
    @ConfigProperty(name = "credito.plazo-maximo", defaultValue = "18")
    int plazoMaximo;

    public EvaluacionCredito evaluar(String cedula) {
        String c = validacion.validarCedula(cedula);
        return Transaccion.consultar(cn -> evaluar(cn, c, clienteDao.buscarPorCedula(cn, c)));
    }

    /** Monto máximo de un cliente del banco (CLI-001 si no lo es). */
    public EvaluacionCredito montoMaximo(String cedula) {
        String c = validacion.validarCedula(cedula);
        return Transaccion.consultar(cn -> evaluar(cn, c, existente(cn, c)));
    }

    public List<Cuenta> cuentas(String cedula) {
        String c = validacion.validarCedula(cedula);
        return Transaccion.consultar(cn -> cuentaDao.deCliente(cn, existente(cn, c)));
    }

    /** Cuota y tabla de amortización sin guardar nada (simulación antes de comprar). */
    public Credito simular(String monto, String plazo) {
        BigDecimal m = validacion.validarImporteTexto(monto);
        int p = validarPlazo(validacion.validarEnteroTexto(plazo));
        LocalDate hoy = LocalDate.now();
        return new Credito(null, null, null, m, p, tasaAnual, hoy.atStartOfDay(), "SIMULACION", null,
                CalculadoraAmortizacion.tabla(m, p, tasaAnual, hoy), false);
    }

    /**
     * Aprueba el crédito si el cliente es sujeto de crédito y el monto no supera el máximo, y guarda
     * la tabla de amortización. La fila del cliente se bloquea: dos compras simultáneas del mismo
     * cliente no obtienen dos créditos. Repetir la referencia devuelve el mismo crédito.
     */
    public Credito otorgar(String cedula, BigDecimal monto, Integer plazo, String referencia) {
        String c = validacion.validarCedula(cedula);
        BigDecimal m = validacion.validarImporte(monto);
        if (plazo == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        int p = validarPlazo(plazo);
        String r = validacion.validarCodigo(referencia);
        try {
            return Transaccion.ejecutar(cn -> {
                Cliente cliente = clienteDao.buscarBloqueando(cn, c);
                Credito previo = creditoDao.buscarPorReferencia(cn, r);
                return previo != null ? repetido(cn, previo, c, m, p) : aprobar(cn, cliente, c, m, p, r);
            });
        } catch (Transaccion.ExcepcionDuplicado e) {
            // Otra petición con la misma referencia ganó: se responde como repetida
            return Transaccion.ejecutar(cn -> repetido(cn, creditoDao.buscarPorReferencia(cn, r), c, m, p));
        }
    }

    public Credito consultar(int codigo) {
        return Transaccion.consultar(cn -> cargar(cn, codigo));
    }

    public List<Credito> deCliente(String cedula) {
        String c = validacion.validarCedula(cedula);
        return Transaccion.consultar(cn -> {
            List<Credito> creditos = new ArrayList<>();
            for (Credito credito : creditoDao.deCliente(cn, c)) {
                creditos.add(credito.conCuotas(creditoDao.cuotas(cn, credito.codigo())));
            }
            return creditos;
        });
    }

    /** Compensación: la venta que originó el crédito no se completó. */
    public Credito anular(int codigo) {
        return Transaccion.ejecutar(cn -> {
            Credito credito = creditoDao.buscarBloqueando(cn, codigo);
            if (credito == null) {
                throw new ExcepcionServicio(CodigoError.CRE_004);
            }
            if (ACTIVO.equals(credito.estado())) {
                creditoDao.cambiarEstado(cn, codigo, ANULADO);
            } else if (!ANULADO.equals(credito.estado())) {
                throw new ExcepcionServicio(CodigoError.CRE_006);
            }
            return cargar(cn, codigo);
        });
    }

    /** La misma compensación con la referencia de la venta; null si no se llegó a otorgar el crédito. */
    public Credito anularPorReferencia(String referencia) {
        String r = validacion.validarCodigo(referencia);
        Credito credito = Transaccion.consultar(cn -> creditoDao.buscarPorReferencia(cn, r));
        return credito == null ? null : anular(credito.codigo());
    }

    /**
     * Paga una cuota desde una cuenta del cliente del crédito. Las cuotas se pagan en orden y una sola
     * vez: un reintento responde CRE-007 sin cobrar de nuevo. Con la última, el crédito queda CANCELADO
     * y el cliente puede pedir otro.
     */
    public Credito pagarCuota(int codigo, int numero, String cedula, String cuentaOrigen) {
        String c = validacion.validarCedula(cedula);
        String cuenta = validacion.validarCodigo(cuentaOrigen);
        return Transaccion.ejecutar(cn -> {
            Credito credito = creditoDao.buscarBloqueando(cn, codigo);
            if (credito == null || !credito.cedula().equals(c)) {
                throw new ExcepcionServicio(CodigoError.CRE_004);
            }
            if (!ACTIVO.equals(credito.estado())) {
                throw new ExcepcionServicio(CodigoError.CRE_007);
            }
            List<Cuota> pendientes = creditoDao.cuotas(cn, codigo).stream().filter(q -> !q.pagada()).toList();
            Cuota cuota = pendientes.stream().filter(q -> q.numero() == numero).findFirst()
                    .orElseThrow(() -> new ExcepcionServicio(CodigoError.CRE_007));
            if (pendientes.get(0).numero() != numero) {
                throw new ExcepcionServicio(CodigoError.CRE_008, List.of("Primero pague la cuota " + pendientes.get(0).numero()));
            }
            Cuenta origen = cuentaDao.buscarBloqueando(cn, cuenta);
            if (origen == null || !origen.esDe(clienteDao.buscarPorCedula(cn, c))) {
                throw new ExcepcionServicio(CodigoError.CTA_001);
            }
            if (origen.saldo().compareTo(cuota.valorCuota()) < 0) {
                throw new ExcepcionServicio(CodigoError.CTA_002);
            }
            if (!creditoDao.pagarCuota(cn, codigo, numero, origen.numero())) {
                throw new ExcepcionServicio(CodigoError.CRE_007);
            }
            cuentaDao.registrarMovimiento(cn, origen.numero(), "PCU", cuota.valorCuota());
            cuentaDao.sumar(cn, origen.numero(), cuota.valorCuota().negate());
            if (pendientes.size() == 1) {
                creditoDao.cambiarEstado(cn, codigo, CANCELADO);
            }
            return cargar(cn, codigo);
        });
    }

    private Credito aprobar(Connection cn, Cliente cliente, String cedula, BigDecimal monto, int plazo, String referencia)
            throws SQLException {
        EvaluacionCredito evaluacion = evaluar(cn, cedula, cliente);
        if (!evaluacion.sujetoCredito()) {
            throw new ExcepcionServicio(CodigoError.CRE_001,
                    evaluacion.motivos().stream().map(MotivoRechazo::getDescripcion).toList());
        }
        if (monto.compareTo(evaluacion.montoMaximo()) > 0) {
            throw new ExcepcionServicio(CodigoError.CRE_002,
                    List.of("Crédito máximo aprobado: " + evaluacion.montoMaximo().toPlainString()));
        }
        LocalDate hoy = Transaccion.ahora(cn).toLocalDate();
        int codigo = creditoDao.insertar(cn, cliente, monto, plazo, tasaAnual, referencia);
        for (Cuota cuota : CalculadoraAmortizacion.tabla(monto, plazo, tasaAnual, hoy)) {
            creditoDao.insertarCuota(cn, codigo, cuota);
        }
        return cargar(cn, codigo);
    }

    private EvaluacionCredito evaluar(Connection cn, String cedula, Cliente cliente) throws SQLException {
        if (cliente == null) {
            return new EvaluacionCredito(cedula, null, List.of(MotivoRechazo.NO_CLIENTE), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
        DatosReglas reglas = clienteDao.reglas(cn, cliente);
        List<MotivoRechazo> motivos = new ArrayList<>();
        if (!ACTIVO.equals(cliente.estado())) {
            motivos.add(MotivoRechazo.CLIENTE_INACTIVO);
        }
        if (!reglas.depositoUltimoMes()) {
            motivos.add(MotivoRechazo.SIN_DEPOSITO_ULTIMO_MES);
        }
        if ("MASCULINO".equals(cliente.genero()) && reglas.edad() < 25) {
            motivos.add(MotivoRechazo.HOMBRE_MENOR_25);
        }
        if (reglas.creditoActivo()) {
            motivos.add(MotivoRechazo.CREDITO_ACTIVO);
        }
        BigDecimal depositos = redondear(reglas.promedioDepositos());
        BigDecimal retiros = redondear(reglas.promedioRetiros());
        BigDecimal maximo = redondear(depositos.subtract(retiros).multiply(PORCENTAJE).multiply(MULTIPLICADOR));
        return new EvaluacionCredito(cedula, cliente.nombreCompleto(), motivos, depositos, retiros, maximo.max(redondear(BigDecimal.ZERO)));
    }

    private Credito repetido(Connection cn, Credito previo, String cedula, BigDecimal monto, int plazo) throws SQLException {
        if (previo == null || !previo.cedula().equals(cedula) || previo.monto().compareTo(monto) != 0 || previo.plazoMeses() != plazo) {
            throw new ExcepcionServicio(CodigoError.CRE_005);
        }
        return cargar(cn, previo.codigo()).comoRepetido();
    }

    private Credito cargar(Connection cn, int codigo) throws SQLException {
        Credito credito = creditoDao.buscar(cn, codigo);
        if (credito == null) {
            throw new ExcepcionServicio(CodigoError.CRE_004);
        }
        return credito.conCuotas(creditoDao.cuotas(cn, codigo));
    }

    private Cliente existente(Connection cn, String cedula) throws SQLException {
        Cliente cliente = clienteDao.buscarPorCedula(cn, cedula);
        if (cliente == null) {
            throw new ExcepcionServicio(CodigoError.CLI_001);
        }
        return cliente;
    }

    private int validarPlazo(int plazo) {
        if (plazo < plazoMinimo || plazo > plazoMaximo) {
            throw new ExcepcionServicio(CodigoError.CRE_003);
        }
        return plazo;
    }
}
