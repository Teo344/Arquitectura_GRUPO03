package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatos de pantalla para las JSP, declarados como funciones EL en WEB-INF/eureka.tld:
 * {@code ${e:importe(cuenta.saldo)}}, {@code ${e:fecha(mov.fecha)}}. En las JSP de Payara NO
 * funcionan las llamadas estáticas en EL: para un formato nuevo, agregar el método aquí y su
 * entrada en eureka.tld (avisar al grupo, el archivo es compartido).
 */
public final class Formato {

    private static final DecimalFormatSymbols SIMBOLOS = DecimalFormatSymbols.getInstance(Locale.US);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formato() {
    }

    /** Importe con separador de miles y dos decimales: 6,900.00 */
    public static String importe(BigDecimal importe) {
        return importe == null ? "-" : new DecimalFormat("#,##0.00", SIMBOLOS)
                .format(importe.setScale(2, RoundingMode.HALF_UP));
    }

    /** Tasa de cambio con 4 decimales: 3.7125 */
    public static String tasa(BigDecimal tasa) {
        return tasa == null ? "-" : tasa.setScale(4, RoundingMode.HALF_UP).toPlainString();
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "-" : FECHA.format(fecha);
    }

    public static String fechaHora(LocalDateTime fechaHora) {
        return fechaHora == null ? "-" : FECHA_HORA.format(fechaHora);
    }

    public static String valorO(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }
}
