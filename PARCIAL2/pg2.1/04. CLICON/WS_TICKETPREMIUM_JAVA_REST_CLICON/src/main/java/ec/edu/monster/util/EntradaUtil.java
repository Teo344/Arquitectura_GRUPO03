package ec.edu.monster.util;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/** Entrada de consola reutilizable. La validación de negocio corresponde al servidor. */
public final class EntradaUtil {

    private final BufferedReader entrada;
    private final PrintWriter salida;
    private final Console consola;

    public EntradaUtil() {
        this(System.console() == null
                ? new InputStreamReader(System.in, StandardCharsets.UTF_8)
                : System.console().reader(),
                new PrintWriter(System.out, true, StandardCharsets.UTF_8), System.console());
    }

    public EntradaUtil(Reader entrada, PrintWriter salida) {
        this(entrada, salida, null);
    }

    private EntradaUtil(Reader entrada, PrintWriter salida, Console consola) {
        this.entrada = new BufferedReader(Objects.requireNonNull(entrada));
        this.salida = Objects.requireNonNull(salida);
        this.consola = consola;
    }

    public String texto(String etiqueta) {
        return linea(etiqueta).trim();
    }

    public String obligatorio(String etiqueta) {
        while (true) {
            String valor = texto(etiqueta);
            if (!valor.isEmpty()) {
                return valor;
            }
            mensaje("Este dato es obligatorio.");
        }
    }

    public String clave(String etiqueta) {
        if (consola == null) {
            return linea(etiqueta);
        }
        salida.print(etiqueta + ": ");
        salida.flush();
        char[] caracteres = consola.readPassword();
        if (caracteres == null) {
            throw new FinEntrada();
        }
        try {
            return new String(caracteres);
        } finally {
            Arrays.fill(caracteres, '\0');
        }
    }

    /** Con un valor actual, Enter lo conserva; sin él, el dato es obligatorio. */
    public String obligatorio(String etiqueta, String actual) {
        if (actual == null || actual.isBlank()) {
            return obligatorio(etiqueta);
        }
        String valor = texto(conActual(etiqueta, actual));
        return valor.isEmpty() ? actual : valor;
    }

    public int entero(String etiqueta, int minimo, int maximo) {
        return entero(etiqueta, minimo, maximo, null);
    }

    public int entero(String etiqueta, int minimo, int maximo, Integer actual) {
        if (minimo > maximo) {
            throw new IllegalArgumentException("Rango de entrada inválido.");
        }
        while (true) {
            try {
                String texto = texto(conActual(etiqueta, actual));
                if (texto.isEmpty() && actual != null) {
                    return actual;
                }
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException ex) {
                // Se vuelve a pedir la entrada, sin abandonar el menú.
            }
            mensaje("Ingrese un número entero entre " + minimo + " y " + maximo + ".");
        }
    }

    public BigDecimal decimal(String etiqueta) {
        return decimal(etiqueta, null);
    }

    public BigDecimal decimal(String etiqueta, BigDecimal actual) {
        while (true) {
            String texto = texto(conActual(etiqueta, actual)).replace(',', '.');
            if (texto.isEmpty() && actual != null) {
                return actual;
            }
            if (texto.matches("[0-9]+(?:\\.[0-9]{1,2})?")) {
                BigDecimal valor = new BigDecimal(texto);
                if (valor.signum() > 0) {
                    return valor;
                }
            }
            mensaje("Ingrese un valor mayor que cero, con un máximo de dos decimales.");
        }
    }

    /**
     * Coordenada geográfica (latitud o longitud) con hasta 6 decimales y dentro de ±limite. Si opcional es true, una
     * entrada vacía devuelve el valor actual (null si no lo había).
     */
    public BigDecimal coordenada(String etiqueta, int limite, boolean opcional, BigDecimal actual) {
        while (true) {
            String texto = texto(conActual(etiqueta, actual)).replace(',', '.');
            if (texto.isEmpty() && (opcional || actual != null)) {
                return actual;
            }
            if (texto.matches("-?[0-9]{1,3}(?:\\.[0-9]{1,6})?")) {
                BigDecimal valor = new BigDecimal(texto);
                if (valor.abs().compareTo(BigDecimal.valueOf(limite)) <= 0) {
                    return valor;
                }
            }
            mensaje("Ingrese un número entre -" + limite + " y " + limite + ", con un máximo de seis decimales.");
        }
    }

    /** Cualquier respuesta distinta de s, si o sí cancela la acción. */
    public boolean confirmar(String etiqueta) {
        String respuesta = texto(etiqueta + " [s/N]").toLowerCase(Locale.ROOT);
        return respuesta.equals("s") || respuesta.equals("si") || respuesta.equals("sí");
    }

    public void mensaje(String mensaje) {
        salida.println(mensaje == null ? "" : mensaje);
        salida.flush();
    }

    private static String conActual(String etiqueta, Object actual) {
        return actual == null ? etiqueta : etiqueta + " [" + actual + "]";
    }

    private String linea(String etiqueta) {
        salida.print(etiqueta + ": ");
        salida.flush();
        try {
            String linea = entrada.readLine();
            if (linea == null) {
                throw new FinEntrada();
            }
            return linea;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer la entrada de consola.", ex);
        }
    }

    /** Permite al controlador finalizar limpiamente ante Ctrl+D, Ctrl+Z o fin del archivo. */
    public static final class FinEntrada extends RuntimeException {

        public FinEntrada() {
            super("Fin de la entrada de consola.");
        }
    }
}
