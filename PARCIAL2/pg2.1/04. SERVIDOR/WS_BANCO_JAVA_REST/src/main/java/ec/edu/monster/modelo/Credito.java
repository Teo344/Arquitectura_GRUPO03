package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Crédito directo con su tabla de amortización. El código es null en una simulación; "repetido"
 * indica que la referencia ya tenía este crédito.
 *
 * @author carlo
 */
public record Credito(Integer codigo, String cedula, String cliente, BigDecimal monto, int plazoMeses, BigDecimal tasaAnual,
        LocalDateTime fechaAprobacion, String estado, String referencia, List<Cuota> cuotas, boolean repetido) {

    public Credito conCuotas(List<Cuota> tabla) {
        return new Credito(codigo, cedula, cliente, monto, plazoMeses, tasaAnual, fechaAprobacion, estado, referencia, tabla, repetido);
    }

    public Credito comoRepetido() {
        return new Credito(codigo, cedula, cliente, monto, plazoMeses, tasaAnual, fechaAprobacion, estado, referencia, cuotas, true);
    }
}
