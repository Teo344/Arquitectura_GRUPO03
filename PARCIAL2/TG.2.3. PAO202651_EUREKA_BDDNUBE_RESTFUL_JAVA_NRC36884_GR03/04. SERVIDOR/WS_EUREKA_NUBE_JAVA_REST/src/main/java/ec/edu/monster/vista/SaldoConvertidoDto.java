package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

/**
 * Saldo de una cuenta y su equivalente en otra moneda (RF-10). saldoConvertido y tasa son nulos si no se obtuvo la tasa.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"cuenta", "moneda", "saldo", "monedaDestino", "saldoConvertido", "tasa"})
public class SaldoConvertidoDto {

    public String cuenta;
    public String moneda;
    public BigDecimal saldo;
    public String monedaDestino;
    public BigDecimal saldoConvertido;
    public BigDecimal tasa;
}
