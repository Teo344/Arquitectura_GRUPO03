package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

/**
 * Resultado de convertir un importe (RF-09). fechaTasa: fecha de referencia ISO de la tasa; advertencia: aviso si se usó una tasa anterior.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"importe", "monedaOrigen", "monedaDestino", "tasa", "fechaTasa", "importeConvertido", "proveedor", "desdeCache", "advertencia"})
public class ConversionDto {

    public BigDecimal importe;
    public String monedaOrigen;
    public String monedaDestino;
    public BigDecimal tasa;
    public String fechaTasa;
    public BigDecimal importeConvertido;
    public String proveedor;
    public Boolean desdeCache;
    public String advertencia;
}
