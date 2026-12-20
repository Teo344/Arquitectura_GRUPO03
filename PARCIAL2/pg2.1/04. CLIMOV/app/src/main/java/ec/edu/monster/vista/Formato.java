package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Formatos de pantalla: importes en dólares, fechas de los partidos en español y textos vacíos.
 * Los mismos formatos del cliente web.
 *
 * @author Antonio Revilla
 */
public final class Formato {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-EC");
    private static final DecimalFormatSymbols SIMBOLOS = DecimalFormatSymbols.getInstance(Locale.US);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")
            .withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter FECHA_PARTIDO = DateTimeFormatter.ofPattern("EEE d MMM yyyy · HH:mm",
            ESPANOL);
    private static final DateTimeFormatter DIA_LARGO = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy",
            ESPANOL);

    private Formato() {
    }

    /** Importe en dólares con separador de miles: $ 1,234.50 */
    public static String importe(BigDecimal importe) {
        return importe == null ? "-" : "$ " + new DecimalFormat("#,##0.00", SIMBOLOS)
                .format(importe.setScale(2, RoundingMode.HALF_UP));
    }

    /** Hora local (HH:mm) del instante en que caduca la sesión. */
    /** Cantidad con dos decimales y separador de miles, sin símbolo de moneda (conversor). */
    public static String cantidad(BigDecimal valor) {
        return valor == null ? "—" : String.format(Locale.US, "%,.2f", valor);
    }

    public static String hora(Instant instante) {
        return instante == null ? "-" : FORMATO_HORA.format(instante);
    }

    public static String valorO(String valor) {
        return valor == null || valor.trim().isEmpty() ? "-" : valor;
    }

    /** 2027-06-11T13:00 → vie 11 jun 2027 · 13:00 */
    public static String fecha(String iso) {
        try {
            return FECHA_PARTIDO.format(LocalDateTime.parse(iso));
        } catch (DateTimeParseException | NullPointerException ex) {
            return valorO(iso);
        }
    }

    /** 2027-06-11 → Viernes 11 de junio de 2027 */
    public static String diaLargo(String iso) {
        try {
            String texto = DIA_LARGO.format(LocalDate.parse(iso));
            return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
        } catch (DateTimeParseException | NullPointerException ex) {
            return valorO(iso);
        }
    }

    /** Día del mes de una fecha ISO: 11 */
    public static String numeroDia(String iso) {
        return iso == null || iso.length() < 10 ? "" : String.valueOf(Integer.parseInt(iso.substring(8, 10)));
    }

    /** Mes abreviado en mayúsculas de una fecha ISO: JUN */
    public static String mes(String iso) {
        try {
            return LocalDate.parse(iso.substring(0, 10)).getMonth()
                    .getDisplayName(java.time.format.TextStyle.SHORT, ESPANOL).replace(".", "").toUpperCase(ESPANOL);
        } catch (DateTimeParseException | NullPointerException | StringIndexOutOfBoundsException ex) {
            return "";
        }
    }

    /** Iniciales para el escudo del equipo: Corea del Sur → CS, Brasil → BR */
    public static String iniciales(String equipo) {
        if (equipo == null || equipo.trim().isEmpty()) {
            return "?";
        }
        String[] palabras = equipo.trim().split("\\s+");
        if (palabras.length == 1) {
            return palabras[0].substring(0, Math.min(2, palabras[0].length())).toUpperCase(ESPANOL);
        }
        return ("" + palabras[0].charAt(0) + palabras[palabras.length - 1].charAt(0)).toUpperCase(ESPANOL);
    }
}
