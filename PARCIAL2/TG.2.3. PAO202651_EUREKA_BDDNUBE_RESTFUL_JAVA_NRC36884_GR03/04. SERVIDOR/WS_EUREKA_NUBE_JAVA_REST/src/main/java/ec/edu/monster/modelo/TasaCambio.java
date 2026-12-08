package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Tasa de cambio de una fuente externa, con su fecha de referencia (RF-09). */
public record TasaCambio(String origen, String destino, BigDecimal tasa, LocalDate fecha, String proveedor) {
}
