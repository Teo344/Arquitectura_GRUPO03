package ec.edu.monster.controlador;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validaciones de los datos escritos, con los mismos mensajes que la consola y el cliente web.
 * Orientan al usuario antes de llamar al servidor; el servidor vuelve a validar todas las reglas.
 */
public final class Validacion {

    private static final Pattern FORMATO_CUENTA = Pattern.compile("\\d{8}");
    private static final Pattern FORMATO_MONEDA = Pattern.compile("[A-Z]{3}");
    // Mayor valor que admite DECIMAL(12,2) en el servidor (RN-01)
    private static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("9999999999.99");

    private Validacion() {
    }

    /** Mismo formato que exige el servidor (DATA-001): 8 dígitos. Devuelve el código sin espacios. */
    public static String cuenta(String cuenta, String nombre) {
        String codigo = cuenta == null ? "" : cuenta.trim();
        if (!FORMATO_CUENTA.matcher(codigo).matches()) {
            throw new IllegalArgumentException(nombre + " debe tener exactamente 8 dígitos (por ejemplo 00100001).");
        }
        return codigo;
    }

    /** Acepta coma o punto decimal; el dinero se maneja siempre con BigDecimal. */
    public static BigDecimal leerImporte(String texto) {
        String valor = texto == null ? "" : texto.trim().replace(',', '.');
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Ingresa el importe de la operación.");
        }
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresa un importe numérico válido, por ejemplo 150.50");
        }
    }

    /** Importe mayor que cero, con máximo dos decimales y que quepa en DECIMAL(12,2). */
    public static void importe(BigDecimal importe) {
        if (importe == null || importe.signum() <= 0 || importe.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("El importe debe ser mayor que cero y tener como máximo dos decimales.");
        }
        if (importe.compareTo(IMPORTE_MAXIMO) > 0) {
            throw new IllegalArgumentException("El importe no puede superar 9999999999.99.");
        }
    }

    /** Código ISO de 3 letras en mayúsculas (USD, PEN, EUR...), como lo exige el servidor (CNV-001). */
    public static String moneda(String texto) {
        String codigo = texto == null ? "" : texto.trim().toUpperCase(Locale.ROOT);
        if (!FORMATO_MONEDA.matcher(codigo).matches()) {
            throw new IllegalArgumentException("La moneda debe ser un código de 3 letras, por ejemplo USD, PEN o EUR.");
        }
        return codigo;
    }

    /** Latitud o longitud escrita como número decimal (acepta coma). */
    public static BigDecimal coordenada(String texto, String nombre) {
        String valor = texto == null ? "" : texto.trim().replace(',', '.');
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Indica tu ubicación: usa el GPS, toca el mapa, elige un punto "
                    + "conocido o escribe la latitud y la longitud.");
        }
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Escribe " + nombre + " como número decimal, por ejemplo -0.1807.");
        }
    }

    /** Latitud entre -90 y 90 y longitud entre -180 y 180 (el servidor responde DATA-001 si no se cumple). */
    public static void rangoCoordenadas(BigDecimal latitud, BigDecimal longitud) {
        if (latitud.abs().compareTo(BigDecimal.valueOf(90)) > 0
                || longitud.abs().compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("La latitud debe estar entre -90 y 90, y la longitud entre -180 y 180.");
        }
    }
}
