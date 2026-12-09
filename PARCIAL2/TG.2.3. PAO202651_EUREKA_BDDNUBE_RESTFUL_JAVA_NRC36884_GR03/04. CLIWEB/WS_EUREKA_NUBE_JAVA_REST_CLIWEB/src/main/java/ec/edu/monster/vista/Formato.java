package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatos de pantalla del cliente de escritorio (Componentes.formatoImporte,
 * horaLocal y valorO), y los de fechas, rutas y tasas de EurekaBank v2. Las JSP los usan como funciones EL declaradas en
 * WEB-INF/eureka.tld: ${e:importe(saldo)}.
 */
public final class Formato {

    private static final DecimalFormatSymbols SIMBOLOS = DecimalFormatSymbols.getInstance(Locale.US);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")
            .withZone(ZoneId.systemDefault());

    private Formato() {
    }

    /** Importe con separador de miles y dos decimales: 6,900.00 */
    public static String importe(BigDecimal importe) {
        return importe == null ? "-" : new DecimalFormat("#,##0.00", SIMBOLOS)
                .format(importe.setScale(2, RoundingMode.HALF_UP));
    }

    /** Hora local (HH:mm) del instante en que caduca la sesión. */
    public static String hora(Instant instante) {
        return instante == null ? "-" : FORMATO_HORA.format(instante);
    }

    public static String valorO(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }

    /** Fecha ISO del servidor (2026-11-30T10:15:00) para leer: 2026-11-30 10:15:00 */
    public static String fecha(String iso) {
        return iso == null || iso.isBlank() ? "-" : iso.replace('T', ' ');
    }

    /** Distancia de una ruta: 850 m o 3.4 km */
    public static String distancia(double metros) {
        if (metros < 1000) {
            return Math.round(metros) + " m";
        }
        return new DecimalFormat("#,##0.0", SIMBOLOS).format(metros / 1000) + " km";
    }

    /** Duración de una ruta: 12 min o 1 h 05 min */
    public static String duracion(double segundos) {
        long minutos = Math.max(1, Math.round(segundos / 60));
        if (minutos < 60) {
            return minutos + " min";
        }
        return (minutos / 60) + " h " + String.format("%02d", minutos % 60) + " min";
    }

    /** Tasa de cambio con hasta seis decimales: 3.712345 */
    public static String tasa(BigDecimal tasa) {
        return tasa == null ? "-" : new DecimalFormat("#,##0.######", SIMBOLOS).format(tasa);
    }
}
