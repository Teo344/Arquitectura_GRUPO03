package ec.edu.monster.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tasa de cambio que entrega un proveedor externo (no es una entidad: no se guarda en MySQL).
 *
 * @param origen    código ISO 4217 de la moneda de origen (USD)
 * @param destino   código ISO 4217 de la moneda de destino (PEN)
 * @param tasa      unidades de destino por 1 unidad de origen
 * @param fecha     fecha de referencia que publica el proveedor (INT04)
 * @param proveedor nombre del servicio que la entregó (Frankfurter)
 */
public record TasaCambio(String origen, String destino, BigDecimal tasa, LocalDate fecha, String proveedor) {
}
