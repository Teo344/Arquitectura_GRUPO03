package ec.edu.monster.service;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Validaciones de formato comunes del núcleo bancario (las mismas reglas del servidor TG.1.3). */
public final class Validacion {

    /** Mayor valor que admite la columna DECIMAL(12,2) de saldos e importes. */
    public static final BigDecimal MAXIMO = new BigDecimal("9999999999.99");

    private static final Pattern CUENTA = Pattern.compile("\\d{8}");
    private static final Pattern CLIENTE = Pattern.compile("\\d{5}");

    private Validacion() {
    }

    /** Código de cuenta de 8 dígitos, sin espacios. */
    public static String cuenta(String cuenta) {
        String codigo = cuenta == null ? "" : cuenta.trim();
        if (!CUENTA.matcher(codigo).matches()) {
            throw new OperacionRechazadaException(CodigoError.DATA_001);
        }
        return codigo;
    }

    /** Código de cliente de 5 dígitos. */
    public static String cliente(String cliente) {
        String codigo = cliente == null ? "" : cliente.trim();
        if (!CLIENTE.matcher(codigo).matches()) {
            throw new OperacionRechazadaException(CodigoError.DATA_001);
        }
        return codigo;
    }

    /** Importe mayor que cero, con máximo dos decimales y que quepa en la columna. */
    public static BigDecimal importe(BigDecimal importe) {
        if (importe == null || importe.signum() <= 0 || importe.stripTrailingZeros().scale() > 2
                || importe.compareTo(MAXIMO) > 0) {
            throw new OperacionRechazadaException(CodigoError.MOV_001);
        }
        return importe.setScale(2);
    }

    /** Convierte el texto del formulario ("150", "150.5", "1,500.00") en importe válido. */
    public static BigDecimal importe(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new OperacionRechazadaException(CodigoError.MOV_001);
        }
        try {
            return importe(new BigDecimal(texto.trim().replace(",", "")));
        } catch (NumberFormatException e) {
            throw new OperacionRechazadaException(CodigoError.MOV_001);
        }
    }
}
