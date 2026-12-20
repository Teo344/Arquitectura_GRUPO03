package ec.edu.monster.servicios;

import ec.edu.monster.modelo.CodigoError;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validación de los datos de entrada. Todo dato inválido responde DATA-001 (400).
 *
 * @author carlo
 */
public class ServicioValidacion {

    private static final Pattern CEDULA = Pattern.compile("[0-9]{10,13}");
    private static final Pattern CODIGO = Pattern.compile("[A-Za-z0-9_-]+");
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Pattern TELEFONO = Pattern.compile("[0-9+ -]{7,20}");
    /** Nombre de una persona: letras con tildes o ñ, espacios, punto, guion y apóstrofo (Ma. José, O'Neill). */
    private static final Pattern NOMBRE = Pattern.compile("\\p{L}[\\p{L}\\p{M} .'’-]*");
    private static final Pattern NUMERO = Pattern.compile("[0-9]+(\\.[0-9]{1,2})?");
    private static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("9999999.99");

    public static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    public String validarCedula(String valor) {
        String limpio = limpiar(valor);
        exigir(CEDULA.matcher(limpio).matches());
        return limpio;
    }

    /** Códigos de catálogo, asientos, facturas y tokens: letras, números, guion y guion bajo. */
    public String validarCodigo(String valor, int maximo) {
        String limpio = limpiar(valor);
        exigir(limpio.length() <= maximo && CODIGO.matcher(limpio).matches());
        return limpio;
    }

    /** Código de un registro que se guarda: siempre en mayúsculas. */
    public String validarCodigoNuevo(String valor, int maximo) {
        return validarCodigo(valor, maximo).toUpperCase(Locale.ROOT);
    }

    public String validarTexto(String valor, int maximo) {
        String limpio = limpiar(valor);
        exigir(!limpio.isEmpty() && limpio.length() <= maximo);
        return limpio;
    }

    public String validarTextoOpcional(String valor, int maximo) {
        return vacio(valor) ? null : validarTexto(valor, maximo);
    }

    public static boolean esNombrePersona(String valor) {
        return NOMBRE.matcher(valor).matches();
    }

    public String validarEmail(String valor) {
        String limpio = validarTextoOpcional(valor, 200);
        exigir(limpio == null || EMAIL.matcher(limpio).matches());
        return limpio == null ? null : limpio.toLowerCase(Locale.ROOT);
    }

    public String validarTelefono(String valor) {
        String limpio = validarTextoOpcional(valor, 20);
        exigir(limpio == null || TELEFONO.matcher(limpio).matches());
        return limpio;
    }

    public int validarEntero(Integer valor, int minimo, int maximo) {
        exigir(valor != null && valor >= minimo && valor <= maximo);
        return valor;
    }

    /** Coordenada en grados entre -maximo y maximo, o null si no se indica. */
    public BigDecimal validarCoordenada(BigDecimal valor, int maximo) {
        exigir(valor == null || valor.abs().compareTo(BigDecimal.valueOf(maximo)) <= 0);
        return valor == null ? null : valor.setScale(6, RoundingMode.HALF_UP);
    }

    /** Importe mayor que cero, con dos decimales como máximo. */
    public BigDecimal validarImporte(BigDecimal valor) {
        exigir(valor != null && valor.signum() > 0 && valor.compareTo(IMPORTE_MAXIMO) <= 0 && valor.stripTrailingZeros().scale() <= 2);
        return valor;
    }

    /** Importe recibido como texto en la query (punto decimal, sin separador de miles). */
    public BigDecimal validarImporteTexto(String texto) {
        String limpio = limpiar(texto);
        exigir(NUMERO.matcher(limpio).matches());
        return validarImporte(new BigDecimal(limpio));
    }

    /** Fecha "yyyy-MM-dd". */
    public LocalDate validarFecha(String texto) {
        String limpio = limpiar(texto);
        exigir(limpio.length() == 10);
        try {
            return LocalDate.parse(limpio);
        } catch (DateTimeParseException e) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
    }

    /** Fecha y hora "yyyy-MM-ddTHH:mm" o "yyyy-MM-ddTHH:mm:ss". */
    public LocalDateTime validarFechaHora(String texto) {
        String limpio = limpiar(texto);
        exigir(limpio.length() == 16 || limpio.length() == 19);
        try {
            return LocalDateTime.parse(limpio);
        } catch (DateTimeParseException e) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
    }

    public String validarOpcion(String valor, String... opciones) {
        String limpio = limpiar(valor).toUpperCase(Locale.ROOT);
        exigir(List.of(opciones).contains(limpio));
        return limpio;
    }

    private static String limpiar(String valor) {
        return valor == null ? "" : valor.strip();
    }

    private static void exigir(boolean correcto) {
        if (!correcto) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
    }
}
