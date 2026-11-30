package ec.edu.monster.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Resultado de {@code ConversionService.convertir(...)}. Lo usan la vista de conversión y el
 * dashboard de la Persona A: no cambiar los nombres de los getters sin avisar al grupo.
 *
 * <p>Es una clase con getters (no un record) para que la EL de las JSP la lea sin depender de
 * la versión del motor de EL.
 */
public final class ResultadoConversion {

    private final BigDecimal importeOriginal;
    private final String origen;
    private final String destino;
    private final BigDecimal importeConvertido;
    private final BigDecimal tasa;
    private final LocalDate fecha;
    private final String proveedor;
    private final boolean desdeCache;
    private final String advertencia;

    public ResultadoConversion(BigDecimal importeOriginal, String origen, String destino,
            BigDecimal importeConvertido, BigDecimal tasa, LocalDate fecha, String proveedor,
            boolean desdeCache, String advertencia) {
        this.importeOriginal = importeOriginal;
        this.origen = origen;
        this.destino = destino;
        this.importeConvertido = importeConvertido;
        this.tasa = tasa;
        this.fecha = fecha;
        this.proveedor = proveedor;
        this.desdeCache = desdeCache;
        this.advertencia = advertencia;
    }

    /** Importe que se pidió convertir, con 2 decimales. */
    public BigDecimal getImporteOriginal() {
        return importeOriginal;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    /** importeOriginal × tasa, redondeado a 2 decimales (HALF_UP). */
    public BigDecimal getImporteConvertido() {
        return importeConvertido;
    }

    public BigDecimal getTasa() {
        return tasa;
    }

    /** Fecha de referencia de la tasa que publica el proveedor (INT04). */
    public LocalDate getFecha() {
        return fecha;
    }

    public String getProveedor() {
        return proveedor;
    }

    /** true si la tasa salió de la caché en memoria y no de una llamada nueva a la API. */
    public boolean isDesdeCache() {
        return desdeCache;
    }

    /** Aviso para el usuario (por ejemplo, tasa antigua porque la API no respondió) o null. */
    public String getAdvertencia() {
        return advertencia;
    }

    public boolean isConAdvertencia() {
        return advertencia != null && !advertencia.isBlank();
    }
}
