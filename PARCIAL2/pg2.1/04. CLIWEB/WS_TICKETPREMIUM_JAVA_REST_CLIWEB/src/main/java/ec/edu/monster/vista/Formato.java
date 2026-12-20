package ec.edu.monster.vista;

import ec.edu.monster.modelo.AlternativaRutaModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.RutaModelo;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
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
import java.util.List;
import java.util.Locale;

/**
 * Formatos de pantalla: importes en dólares, fechas de los partidos en español y textos vacíos.
 * Las JSP los usan como funciones EL declaradas en WEB-INF/ticketpremium.tld: ${f:importe(total)}.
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
    public static String hora(Instant instante) {
        return instante == null ? "-" : FORMATO_HORA.format(instante);
    }

    public static String valorO(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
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
        if (equipo == null || equipo.isBlank()) {
            return "?";
        }
        String[] palabras = equipo.trim().split("\\s+");
        if (palabras.length == 1) {
            return palabras[0].substring(0, Math.min(2, palabras[0].length())).toUpperCase(ESPANOL);
        }
        return ("" + palabras[0].charAt(0) + palabras[palabras.length - 1].charAt(0)).toUpperCase(ESPANOL);
    }

    // ---------------------------------------------------------------- mashups

    /** Número con separador de miles y dos decimales, sin símbolo de moneda: 2,985.89. */
    public static String cantidad(BigDecimal valor) {
        return valor == null ? "-" : new DecimalFormat("#,##0.00", SIMBOLOS).format(valor);
    }

    /** 850 m o 21.2 km. */
    public static String distancia(double metros) {
        return metros < 1000 ? Math.round(metros) + " m"
                : new DecimalFormat("#,##0.0", SIMBOLOS).format(metros / 1000) + " km";
    }

    /** 24 min o 1 h 05 min. */
    public static String duracion(double segundos) {
        long minutos = Math.max(1, Math.round(segundos / 60));
        return minutos < 60 ? minutos + " min" : (minutos / 60) + " h " + String.format("%02d", minutos % 60) + " min";
    }

    /**
     * Datos del mapa en JSON para js/mapa.js: estadios con ubicación (y su punto de partida) y, si se
     * calculó, las alternativas de la ruta con la elegida.
     */
    public static String datosMapa(List<EstadioModelo> estadios, RutaModelo ruta, Integer elegida) {
        JsonArrayBuilder lista = Json.createArrayBuilder();
        if (estadios != null) {
            for (EstadioModelo e : estadios) {
                if (e.getLatitud() == null || e.getLongitud() == null) {
                    continue;
                }
                JsonObjectBuilder o = Json.createObjectBuilder().add("codigo", e.getCodigo())
                        .add("nombre", e.getNombre()).add("ciudad", e.getCiudad())
                        .add("lat", e.getLatitud()).add("lon", e.getLongitud());
                if (e.getPuntoPartida() != null) {
                    o.add("punto", e.getPuntoPartida()).add("latPunto", e.getLatitudPartida())
                            .add("lonPunto", e.getLongitudPartida());
                }
                lista.add(o);
            }
        }
        JsonObjectBuilder datos = Json.createObjectBuilder().add("estadios", lista);
        if (ruta != null) {
            JsonArrayBuilder alternativas = Json.createArrayBuilder();
            for (AlternativaRutaModelo a : ruta.getAlternativas()) {
                JsonArrayBuilder puntos = Json.createArrayBuilder();
                for (double[] p : a.getPuntos()) {
                    puntos.add(Json.createArrayBuilder().add(p[0]).add(p[1]));
                }
                alternativas.add(Json.createObjectBuilder().add("puntos", puntos));
            }
            datos.add("ruta", Json.createObjectBuilder().add("alternativas", alternativas)
                    .add("elegida", elegida == null ? ruta.getIndiceMasRapida() : elegida)
                    .add("destino", ruta.getEstadio().getCodigo()));
            datos.add("origen", Json.createObjectBuilder().add("lat", ruta.getLatitudOrigen())
                    .add("lon", ruta.getLongitudOrigen()));
        }
        // Dentro de <script>: "</" no debe cerrar la etiqueta
        return datos.build().toString().replace("</", "<\\/");
    }
}
