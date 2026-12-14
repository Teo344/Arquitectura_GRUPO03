package ec.edu.monster.vista;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;
import javax.imageio.ImageIO;

/**
 * Entrada y salida de la consola: menús, mensajes, tablas y el código QR
 * dibujado con caracteres.
 *
 * @author Mateo Criollo
 */
public class ConsolaVista {

    private final Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);
    private final PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    public void titulo(String texto) {
        salida.println();
        salida.println("=== " + texto.toUpperCase() + " " + "=".repeat(Math.max(0, 60 - texto.length())));
    }

    public void linea(String formato, Object... valores) {
        salida.println(valores.length == 0 ? formato : String.format(Locale.forLanguageTag("es-EC"), formato, valores));
    }

    public void exito(String texto) {
        salida.println("[OK] " + texto);
    }

    public void error(String texto) {
        salida.println("[ERROR] " + texto);
    }

    /** Devuelve el texto escrito (sin espacios al borde); "" si se presiona Enter. */
    public String leer(String etiqueta) {
        salida.print(etiqueta + ": ");
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "0";
    }

    /** Entero entre min y max; repite hasta que sea válido. */
    public int leerEntero(String etiqueta, int min, int max) {
        while (true) {
            try {
                int valor = Integer.parseInt(leer(etiqueta));
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } catch (NumberFormatException ex) {
                // se vuelve a pedir
            }
            error("Escriba un número entre " + min + " y " + max + ".");
        }
    }

    public boolean confirmar(String pregunta) {
        return leer(pregunta + " (s/n)").equalsIgnoreCase("s");
    }

    public int menu(String titulo, String... opciones) {
        titulo(titulo);
        for (int i = 0; i < opciones.length; i++) {
            linea("  %d. %s", i + 1, opciones[i]);
        }
        linea("  0. Volver / salir");
        return leerEntero("Opción", 0, opciones.length);
    }

    /**
     * Dibuja el QR del PNG que generó el servidor: mide el tamaño de un módulo
     * con el patrón de la esquina (7 módulos de ancho) y pinta dos módulos
     * verticales por carácter.
     */
    public void qr(byte[] png) {
        BufferedImage img;
        try {
            img = ImageIO.read(new ByteArrayInputStream(png));
        } catch (IOException ex) {
            img = null;
        }
        if (img == null) {
            error("No se pudo leer la imagen del QR.");
            return;
        }
        int x0 = -1, y0 = -1;
        for (int y = 0; y < img.getHeight() && y0 < 0; y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (oscuro(img, x, y)) {
                    x0 = x;
                    y0 = y;
                    break;
                }
            }
        }
        if (x0 < 0) {
            return;
        }
        int ancho = 0;
        while (x0 + ancho < img.getWidth() && oscuro(img, x0 + ancho, y0)) {
            ancho++;
        }
        int modulo = Math.max(1, ancho / 7);
        int modulos = (img.getWidth() - 2 * x0) / modulo;
        for (int fila = -1; fila < modulos + 1; fila += 2) {
            StringBuilder sb = new StringBuilder("  ");
            for (int col = -1; col <= modulos; col++) {
                boolean arriba = modulo(img, x0, y0, modulo, col, fila);
                boolean abajo = modulo(img, x0, y0, modulo, col, fila + 1);
                // Fondo claro: un módulo oscuro se dibuja como espacio para que se pueda escanear en terminal oscura
                sb.append(arriba ? (abajo ? ' ' : '▄') : (abajo ? '▀' : '█'));
            }
            salida.println(sb);
        }
    }

    private static boolean modulo(BufferedImage img, int x0, int y0, int m, int col, int fila) {
        int x = x0 + col * m + m / 2;
        int y = y0 + fila * m + m / 2;
        return x >= 0 && y >= 0 && x < img.getWidth() && y < img.getHeight() && oscuro(img, x, y);
    }

    private static boolean oscuro(BufferedImage img, int x, int y) {
        int rgb = img.getRGB(x, y);
        return ((rgb >> 16 & 0xff) + (rgb >> 8 & 0xff) + (rgb & 0xff)) / 3 < 128;
    }
}
