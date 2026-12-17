package ec.edu.monster.servicios;

import ec.edu.monster.modelo.CodigoError;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Validación de los datos de entrada del core bancario.
 *
 * @author carlo
 */
public class ServicioValidacion {

    private static final Pattern CEDULA = Pattern.compile("[0-9]{10,13}");
    private static final Pattern CODIGO = Pattern.compile("[A-Za-z0-9_-]+");
    private static final Pattern NUMERO = Pattern.compile("[0-9]+(\\.[0-9]{1,2})?");
    private static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("9999999.99");

    public String validarCedula(String valor) {
        String limpio = limpiar(valor);
        exigir(CEDULA.matcher(limpio).matches());
        return limpio;
    }

    /** Referencias y números de cuenta. */
    public String validarCodigo(String valor) {
        return validarCodigo(valor, 50);
    }

    /** Tokens y claves de idempotencia, con otro tamaño máximo. */
    public String validarCodigo(String valor, int maximo) {
        String limpio = limpiar(valor);
        exigir(limpio.length() <= maximo && CODIGO.matcher(limpio).matches());
        return limpio;
    }

    /** Importe mayor que cero, con máximo dos decimales y hasta 9 999 999.99. */
    public BigDecimal validarImporte(BigDecimal importe) {
        exigir(importe != null);
        if (importe.signum() <= 0 || importe.compareTo(IMPORTE_MAXIMO) > 0 || importe.stripTrailingZeros().scale() > 2) {
            throw new ExcepcionServicio(CodigoError.MOV_001);
        }
        return importe;
    }

    /** Importe recibido como texto en la query (punto decimal, sin separador de miles). */
    public BigDecimal validarImporteTexto(String texto) {
        String limpio = limpiar(texto);
        exigir(NUMERO.matcher(limpio).matches());
        return validarImporte(new BigDecimal(limpio));
    }

    public int validarEnteroTexto(String texto) {
        String limpio = limpiar(texto);
        exigir(limpio.matches("0*[0-9]{1,9}"));
        return Integer.parseInt(limpio);
    }

    public String validarTexto(String valor, int maximo) {
        String limpio = limpiar(valor);
        exigir(!limpio.isEmpty() && limpio.length() <= maximo);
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
