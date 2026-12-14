package ec.edu.monster.servicios;

import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.CreditoDao;
import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.datos.MovimientoDao;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Credito;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Cuota;
import ec.edu.monster.modelo.EvaluacionCredito;
import ec.edu.monster.modelo.MontoMaximo;
import ec.edu.monster.modelo.ReglasCredito;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Módulo de crédito del enunciado: sujeto de crédito, monto máximo y
 * otorgamiento con tabla de amortización.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioCredito {

    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final int MESES_PROMEDIO = 3;

    @Inject
    private ClienteDao clienteDao;
    @Inject
    private MovimientoDao movimientoDao;
    @Inject
    private CreditoDao creditoDao;
    @Inject
    private CuentaDao cuentaDao;

    @Inject
    @ConfigProperty(name = "credito.tasaAnual")
    private BigDecimal tasaAnual;
    @Inject
    @ConfigProperty(name = "credito.porcentajeMonto")
    private BigDecimal porcentajeMonto;
    @Inject
    @ConfigProperty(name = "credito.multiplicador")
    private int multiplicador;
    @Inject
    @ConfigProperty(name = "credito.plazoMinimo")
    private int plazoMinimo;
    @Inject
    @ConfigProperty(name = "credito.plazoMaximo")
    private int plazoMaximo;

    private final ConexionBD bd = ConexionBD.getInstancia();

    /**
     * Reglas 1 a 4. Quien no es cliente activo recibe sujetoCredito=false con
     * el motivo, no un 404: TicketPremium solo necesita la respuesta.
     */
    public EvaluacionCredito evaluar(String cedulaEntrada) throws ExcepcionServicio {
        String cedula = ServicioValidacion.cedula(cedulaEntrada);
        return bd.transaccion(cn -> evaluar(cn, cedula, clienteDao.buscar(cn, cedula)));
    }

    public MontoMaximo montoMaximo(String cedulaEntrada) throws ExcepcionServicio {
        String cedula = ServicioValidacion.cedula(cedulaEntrada);
        return bd.transaccion(cn -> {
            Cliente cliente = clienteActivo(clienteDao.buscar(cn, cedula));
            return montoMaximo(cn, cliente);
        });
    }

    public List<Cuenta> cuentas(String cedulaEntrada) throws ExcepcionServicio {
        String cedula = ServicioValidacion.cedula(cedulaEntrada);
        return bd.transaccion(cn -> {
            clienteActivo(clienteDao.buscar(cn, cedula));
            return cuentaDao.deCliente(cn, cedula);
        });
    }

    public List<Cuota> simular(BigDecimal montoEntrada, int plazo) throws ExcepcionServicio {
        BigDecimal monto = ServicioValidacion.monto(montoEntrada);
        validarPlazo(plazo);
        return CalculadoraAmortizacion.tabla(monto, plazo, tasaAnual, LocalDate.now());
    }

    /**
     * Otorga el crédito: bloquea al cliente (FOR UPDATE) para que dos
     * solicitudes simultáneas no aprueben dos créditos, vuelve a evaluar las
     * reglas dentro de la transacción y guarda crédito y amortización juntos.
     */
    public Credito otorgar(String cedulaEntrada, BigDecimal montoEntrada, int plazo, String referenciaEntrada)
            throws ExcepcionServicio {
        String cedula = ServicioValidacion.cedula(cedulaEntrada);
        BigDecimal monto = ServicioValidacion.monto(montoEntrada);
        validarPlazo(plazo);
        String referencia = referenciaEntrada == null ? null : ServicioValidacion.texto(referenciaEntrada, "referencia", 50);
        return bd.transaccion(cn -> {
            Optional<Cliente> cliente = clienteDao.bloquear(cn, cedula);
            EvaluacionCredito evaluacion = evaluar(cn, cedula, cliente);
            if (!evaluacion.sujetoCredito()) {
                throw new ExcepcionServicio(CodigoError.CRE_001,
                        "El cliente no es sujeto de crédito: " + String.join("; ", evaluacion.motivos()));
            }
            if (monto.compareTo(evaluacion.montoMaximo()) > 0) {
                throw new ExcepcionServicio(CodigoError.CRE_002, "El monto " + monto
                        + " supera el monto máximo aprobado de " + evaluacion.montoMaximo());
            }
            LocalDateTime ahora = LocalDateTime.now();
            List<Cuota> cuotas = CalculadoraAmortizacion.tabla(monto, plazo, tasaAnual, ahora.toLocalDate());
            int codigo = creditoDao.insertar(cn, cliente.get().id(), monto, plazo, tasaAnual, ahora, referencia, cuotas);
            return creditoDao.buscar(cn, codigo).orElseThrow();
        });
    }

    public Credito credito(int codigo) throws ExcepcionServicio {
        return bd.transaccion(cn -> creditoDao.buscar(cn, codigo)
                .orElseThrow(() -> new ExcepcionServicio(CodigoError.CRE_004)));
    }

    private EvaluacionCredito evaluar(Connection cn, String cedula, Optional<Cliente> encontrado) throws SQLException {
        if (encontrado.isEmpty() || !encontrado.get().activo()) {
            return new EvaluacionCredito(cedula, encontrado.map(Cliente::nombreCompleto).orElse(null), false,
                    List.of("No es cliente activo del banco"), BigDecimal.ZERO.setScale(2));
        }
        Cliente cliente = encontrado.get();
        ReglasCredito reglas = clienteDao.reglas(cn, cliente.id());
        List<String> motivos = new ArrayList<>();
        if (!reglas.depositoUltimoMes()) {
            motivos.add("No tiene depósitos en el último mes");
        }
        if ("MASCULINO".equals(cliente.genero()) && cliente.edad(LocalDate.now()) < 25) {
            motivos.add("Es de género masculino y menor de 25 años");
        }
        if (reglas.creditoActivo()) {
            motivos.add("Tiene un crédito activo en el banco");
        }
        BigDecimal maximo = motivos.isEmpty() ? montoMaximo(cn, cliente).montoMaximo() : BigDecimal.ZERO.setScale(2);
        return new EvaluacionCredito(cedula, cliente.nombreCompleto(), motivos.isEmpty(), motivos, maximo);
    }

    /**
     * ((promedio depósitos 3 meses - promedio retiros 3 meses) * 30%) * 6; si
     * los retiros superan a los depósitos el monto es 0, nunca negativo.
     */
    private MontoMaximo montoMaximo(Connection cn, Cliente cliente) throws SQLException {
        MovimientoDao.Promedios p = movimientoDao.promedios(cn, cliente.id(), MESES_PROMEDIO);
        BigDecimal maximo = p.depositos().subtract(p.retiros()).max(BigDecimal.ZERO)
                .multiply(porcentajeMonto).divide(CIEN).multiply(BigDecimal.valueOf(multiplicador))
                .setScale(2, RoundingMode.HALF_UP);
        return new MontoMaximo(cliente.cedula(), p.depositos().setScale(2, RoundingMode.HALF_UP),
                p.retiros().setScale(2, RoundingMode.HALF_UP), maximo);
    }

    private static Cliente clienteActivo(Optional<Cliente> cliente) throws ExcepcionServicio {
        return cliente.filter(Cliente::activo).orElseThrow(() -> new ExcepcionServicio(CodigoError.CLI_001));
    }

    private void validarPlazo(int plazo) throws ExcepcionServicio {
        if (plazo < plazoMinimo || plazo > plazoMaximo) {
            throw new ExcepcionServicio(CodigoError.CRE_003);
        }
    }
}
