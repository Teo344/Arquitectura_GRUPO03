package ec.edu.monster.vista;

import ec.edu.monster.modelo.CobroQr;
import ec.edu.monster.modelo.Credito;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Cuota;
import ec.edu.monster.modelo.EvaluacionCredito;
import ec.edu.monster.modelo.MotivoRechazo;
import ec.edu.monster.modelo.PagoQr;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/**
 * Del modelo a los DTO del JSON. Fechas en ISO 8601 (hora de Ecuador, la del servidor de base).
 *
 * @author carlo
 */
public final class Mapeador {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private Mapeador() {
    }

    public static EvaluacionDto evaluacion(EvaluacionCredito e) {
        EvaluacionDto dto = new EvaluacionDto();
        dto.cedula = e.cedula();
        dto.cliente = e.cliente();
        dto.sujetoCredito = e.sujetoCredito();
        dto.motivos = e.motivos().stream().map(Mapeador::motivo).toList();
        dto.promedioDepositos = e.promedioDepositos();
        dto.promedioRetiros = e.promedioRetiros();
        dto.montoMaximo = e.montoMaximo();
        return dto;
    }

    public static MontoMaximoDto montoMaximo(EvaluacionCredito e) {
        MontoMaximoDto dto = new MontoMaximoDto();
        dto.cedula = e.cedula();
        dto.promedioDepositos = e.promedioDepositos();
        dto.promedioRetiros = e.promedioRetiros();
        dto.montoMaximo = e.montoMaximo();
        return dto;
    }

    public static CuentaDto cuenta(Cuenta c) {
        CuentaDto dto = new CuentaDto();
        dto.numero = c.numero();
        dto.tipo = c.tipo();
        dto.saldo = c.saldo();
        return dto;
    }

    public static CreditoDto credito(Credito c) {
        CreditoDto dto = creditoSinCuotas(c);
        dto.cuotas = c.cuotas().stream().map(Mapeador::cuota).toList();
        return dto;
    }

    public static CreditoDto creditoSinCuotas(Credito c) {
        CreditoDto dto = new CreditoDto();
        dto.codigo = c.codigo();
        dto.cedula = c.cedula();
        dto.cliente = c.cliente();
        dto.monto = c.monto();
        dto.plazoMeses = c.plazoMeses();
        dto.tasaAnual = c.tasaAnual();
        dto.cuota = c.cuotas().isEmpty() ? BigDecimal.ZERO : c.cuotas().get(0).valorCuota();
        dto.fechaAprobacion = fecha(c.fechaAprobacion());
        dto.estado = c.estado();
        dto.referencia = c.referencia();
        dto.totalIntereses = suma(c, Cuota::interesPagado);
        dto.totalPagar = suma(c, Cuota::valorCuota);
        dto.cuotasPagadas = (int) c.cuotas().stream().filter(Cuota::pagada).count();
        dto.saldoPendiente = suma(c, q -> q.pagada() ? BigDecimal.ZERO : q.valorCuota());
        dto.repetido = c.repetido();
        return dto;
    }

    public static CobroQrDto cobro(CobroQr c, String contenido) {
        CobroQrDto dto = new CobroQrDto();
        dto.token = c.token();
        dto.cuentaDestino = c.cuentaDestino();
        dto.beneficiario = c.beneficiario();
        dto.importe = c.importe();
        dto.concepto = c.concepto();
        dto.referencia = c.referencia();
        dto.estado = c.estadoVisible();
        dto.fechaCreacion = fecha(c.fechaCreacion());
        dto.fechaVencimiento = fecha(c.fechaVencimiento());
        dto.fechaPago = fecha(c.fechaPago());
        dto.contenidoQr = contenido;
        dto.repetido = c.repetido();
        return dto;
    }

    public static PagoQrDto pago(PagoQr p) {
        PagoQrDto dto = new PagoQrDto();
        dto.token = p.token();
        dto.cuentaOrigen = p.cuentaOrigen();
        dto.importe = p.importe();
        dto.fecha = fecha(p.fecha());
        dto.movimientoDebito = p.movimientoDebito();
        dto.movimientoCredito = p.movimientoCredito();
        dto.saldoCuentaOrigen = p.saldoOrigen();
        dto.repetido = p.repetido();
        return dto;
    }

    private static CuotaDto cuota(Cuota c) {
        CuotaDto dto = new CuotaDto();
        dto.numero = c.numero();
        dto.valorCuota = c.valorCuota();
        dto.interesPagado = c.interesPagado();
        dto.capitalPagado = c.capitalPagado();
        dto.saldo = c.saldo();
        dto.fechaPago = c.fechaPago().toString();
        dto.pagada = c.pagada();
        dto.fechaCancelacion = fecha(c.fechaCancelacion());
        return dto;
    }

    private static MotivoDto motivo(MotivoRechazo m) {
        MotivoDto dto = new MotivoDto();
        dto.codigo = m.name();
        dto.descripcion = m.getDescripcion();
        return dto;
    }

    private static BigDecimal suma(Credito credito, Function<Cuota, BigDecimal> valor) {
        return credito.cuotas().stream().map(valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String fecha(LocalDateTime fecha) {
        return fecha == null ? null : fecha.format(FECHA_HORA);
    }
}
