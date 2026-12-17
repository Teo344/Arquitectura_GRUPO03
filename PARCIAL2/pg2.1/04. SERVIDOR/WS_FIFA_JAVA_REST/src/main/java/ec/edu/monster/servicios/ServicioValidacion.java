package ec.edu.monster.servicios;

import ec.edu.monster.modelo.CodigoError;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Validación de los datos de entrada: todo lo inválido responde DATA-001.
 *
 * @author carlo
 */
public class ServicioValidacion {

    private static final Pattern CODIGO = Pattern.compile("[A-Za-z0-9_-]{1,50}");

    public String validarCodigo(String valor) {
        String limpio = valor == null ? "" : valor.strip();
        if (!CODIGO.matcher(limpio).matches()) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return limpio;
    }

    public int validarCantidad(Integer cantidad) {
        if (cantidad == null || cantidad < 1 || cantidad > 100_000) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return cantidad;
    }

    public String validarTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return valor.strip();
    }

    /** "yyyy-MM-ddTHH:mm[:ss]" (también con espacio en lugar de T) o solo "yyyy-MM-dd". */
    public LocalDateTime validarFechaHora(String valor) {
        String limpio = validarTexto(valor).replace(' ', 'T');
        try {
            return limpio.length() == 10 ? LocalDate.parse(limpio).atStartOfDay() : LocalDateTime.parse(limpio);
        } catch (DateTimeParseException e) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
    }
}
