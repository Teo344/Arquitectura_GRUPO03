package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Conversión de moneda con la tasa de Frankfurter (mashup). advertencia: tasa anterior porque la API no respondió.
 *
 * @author Antonio Revilla
 */
public class ConversionModelo {

    private final BigDecimal importe;
    private final String monedaOrigen;
    private final String monedaDestino;
    private final BigDecimal tasa;
    private final String fechaTasa;
    private final BigDecimal importeConvertido;
    private final String proveedor;
    private final String advertencia;

    public ConversionModelo(BigDecimal importe, String monedaOrigen, String monedaDestino, BigDecimal tasa,
            String fechaTasa, BigDecimal importeConvertido, String proveedor, String advertencia) {
        this.importe = importe;
        this.monedaOrigen = monedaOrigen;
        this.monedaDestino = monedaDestino;
        this.tasa = tasa;
        this.fechaTasa = fechaTasa;
        this.importeConvertido = importeConvertido;
        this.proveedor = proveedor;
        this.advertencia = advertencia;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public String getMonedaOrigen() {
        return monedaOrigen;
    }

    public String getMonedaDestino() {
        return monedaDestino;
    }

    public BigDecimal getTasa() {
        return tasa;
    }

    public String getFechaTasa() {
        return fechaTasa;
    }

    public BigDecimal getImporteConvertido() {
        return importeConvertido;
    }

    public String getProveedor() {
        return proveedor;
    }

    public String getAdvertencia() {
        return advertencia;
    }
}
