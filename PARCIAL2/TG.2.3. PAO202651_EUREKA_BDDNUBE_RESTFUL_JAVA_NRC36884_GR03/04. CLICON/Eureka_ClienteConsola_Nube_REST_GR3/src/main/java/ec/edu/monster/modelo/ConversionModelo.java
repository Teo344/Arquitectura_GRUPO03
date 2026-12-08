package ec.edu.monster.modelo;

import java.math.BigDecimal;

/** Resultado de una conversión de monedas (RF-09). advertencia: aviso si se usó una tasa anterior. */
public record ConversionModelo(BigDecimal importe, String monedaOrigen, String monedaDestino, BigDecimal tasa,
        String fechaTasa, BigDecimal importeConvertido, String proveedor, boolean desdeCache, String advertencia) {
}
