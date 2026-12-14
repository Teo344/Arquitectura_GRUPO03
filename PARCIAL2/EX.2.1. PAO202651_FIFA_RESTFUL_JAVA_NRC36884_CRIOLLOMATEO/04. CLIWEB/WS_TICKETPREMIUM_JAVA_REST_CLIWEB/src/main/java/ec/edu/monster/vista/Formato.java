package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Formato de fechas y montos para las pantallas.
 *
 * @author Mateo Criollo
 */
public final class Formato {

    /** Instancia para las JSP: ${Formato.fecha(...)} (el import de la página no llega al EL en Payara). */
    public static final Formato INSTANCIA = new Formato();

    private Formato() {
    }

    /** "2026-06-11T18:00:00" → "11/06/2026 18:00". */
    public static String fecha(String iso) {
        if (iso == null || iso.length() < 10) {
            return iso == null ? "" : iso;
        }
        String dia = iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
        return iso.length() >= 16 ? dia + " " + iso.substring(11, 16) : dia;
    }

    public static String dinero(BigDecimal valor) {
        return valor == null ? "-" : "$" + valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /** 125 → "2:05". */
    public static String minutos(long segundos) {
        return segundos / 60 + ":" + String.format("%02d", segundos % 60);
    }
}
