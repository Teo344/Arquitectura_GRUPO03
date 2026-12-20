package ec.edu.monster.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.Icon;

/**
 * Iconos del cliente web (WEB-INF/tags/icono.tag): los mismos trazos vectoriales de 24 x 24 dibujados con Java2D,
 * así se ven nítidos a cualquier tamaño y en cualquier color.
 */
public final class Iconos {

    public enum Nombre {
        BANCO("M4,10h3v7H4zM10.5,10h3v7h-3zM2,19h20v3H2zM17,10h3v7h-3zM12,1L2,6v2h20V6z"),
        CUENTA("M21,18v1c0,1.1 -0.9,2 -2,2H5c-1.11,0 -2,-0.9 -2,-2V5c0,-1.1 0.89,-2 2,-2h14c1.1,0 2,0.9 2,2v1h-9"
                + "c-1.11,0 -2,0.9 -2,2v8c0,1.1 0.89,2 2,2h9zM12,16h10V8H12v8zM16,13.5c-0.83,0 -1.5,-0.67 -1.5,-1.5"
                + "s0.67,-1.5 1.5,-1.5 1.5,0.67 1.5,1.5 -0.67,1.5 -1.5,1.5z"),
        MOVIMIENTOS("M19.5,3.5L18,2l-1.5,1.5L15,2l-1.5,1.5L12,2l-1.5,1.5L9,2L7.5,3.5L6,2v14H3v3c0,1.66 1.34,3 3,3h12"
                + "c1.66,0 3,-1.34 3,-3V2L19.5,3.5zM19,19c0,0.55 -0.45,1 -1,1s-1,-0.45 -1,-1v-3H8V5h11V19zM9,7h6v2H9z"
                + "M16,7h2v2h-2zM9,10h6v2H9zM16,10h2v2h-2z"),
        DEPOSITO("M20,12l-1.41,-1.41L13,16.17V4h-2v12.17l-5.58,-5.59L4,12l8,8 8,-8z"),
        RETIRO("M4,12l1.41,1.41L11,7.83V20h2V7.83l5.58,5.59L20,12l-8,-8 -8,8z"),
        TRANSFERENCIA("M6.99,11L3,15l3.99,4v-3H14v-2H6.99v-3zM21,9l-3.99,-4v3H10v2h7.01v3L21,9z"),
        SALIR("M17,7l-1.41,1.41L18.17,11H8v2h10.17l-2.58,2.58L17,17l5,-5zM4,5h8V3H4c-1.1,0 -2,0.9 -2,2v14"
                + "c0,1.1 0.9,2 2,2h8v-2H4V5z"),
        VOLVER("M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z"),
        INFO("M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-6h2v6zM13,9h-2L11,7h2v2z"),
        ERROR("M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-2h2v2zM13,13h-2L11,7h2v6z"),
        EXITO("M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM10,17l-5,-5 1.41,-1.41L10,14.17"
                + "l7.59,-7.59L19,8l-9,9z"),
        ADVERTENCIA("M1,21h22L12,2 1,21zM13,18h-2v-2h2v2zM13,14h-2v-4h2v4z"),
        // TicketPremium
        INICIO("M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z"),
        SIGUIENTE("M12,4l-1.41,1.41L16.17,11H4v2h12.17l-5.58,5.59L12,20l8,-8z"),
        TICKET("M22,10V6c0,-1.11 -0.9,-2 -2,-2H4c-1.1,0 -1.99,0.89 -1.99,2v4c1.1,0 1.99,0.9 1.99,2s-0.89,2 -2,2v4c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2v-4c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2zM13,17.5h-2v-2h2v2zM13,13h-2v-2h2v2zM13,8.5h-2v-2h2v2z"),
        BALON("M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,5.3l1.35,-0.95c1.82,0.56 3.37,1.76 4.38,3.34l-0.39,1.34 -1.35,0.46L13,6.7V5.3zM9.65,4.35L11,5.3v1.4L7.01,9.49l-1.35,-0.46 -0.39,-1.34c1.01,-1.57 2.56,-2.77 4.38,-3.34zM7.08,17.11l-1.14,0.1C4.73,15.81 4,13.99 4,12c0,-0.12 0.01,-0.23 0.02,-0.35l1,-0.73 1.38,0.48 1.46,4.34 -0.78,1.37zM14.5,19.59c-0.79,0.26 -1.63,0.41 -2.5,0.41s-1.71,-0.15 -2.5,-0.41l-0.69,-1.49 0.64,-1.1h5.11l0.64,1.11 -0.7,1.48zM14.27,15H9.73l-1.35,-4.02L12,8.44l3.63,2.54L14.27,15zM18.06,17.21l-1.14,-0.1 -0.79,-1.37 1.46,-4.34 1.39,-0.47 1,0.73c0.01,0.11 0.02,0.22 0.02,0.34 0,1.99 -0.73,3.81 -1.94,5.21z"),
        CARRITO("M7,18c-1.1,0 -1.99,0.9 -1.99,2S5.9,22 7,22s2,-0.9 2,-2 -0.9,-2 -2,-2zM1,2v2h2l3.6,7.59 -1.35,2.45c-0.16,0.28 -0.25,0.61 -0.25,0.96 0,1.1 0.9,2 2,2h12v-2H7.42c-0.14,0 -0.25,-0.11 -0.25,-0.25l0.03,-0.12 0.9,-1.63h7.45c0.75,0 1.41,-0.41 1.75,-1.03l3.58,-6.49C21.25,4.16 20.78,3 20,3H5.21l-0.94,-2H1zM17,18c-1.1,0 -1.99,0.9 -1.99,2s0.89,2 1.99,2 2,-0.9 2,-2 -0.9,-2 -2,-2z"),
        AJUSTES("M3,17v2h6v-2H3zM3,5v2h10V5H3zM13,21v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zM21,13v-2H11v2h10zM15,9h2V7h4V5h-4V3h-2v6z"),
        ASIENTO("M4,18v3h3v-3h10v3h3v-6H4v3zM19,10h3v3h-3v-3zM2,10h3v3H2v-3zM17,13H7V5c0,-1.1 0.9,-2 2,-2h6c1.1,0 2,0.9 2,2v8z"),
        ESTADIO("M12,4C6.48,4 2,5.79 2,8v8c0,2.21 4.48,4 10,4s10,-1.79 10,-4V8c0,-2.21 -4.48,-4 -10,-4zM12,6c4.42,0 8,1.34 8,2s-3.58,2 -8,2 -8,-1.34 -8,-2 3.58,-2 8,-2zM20,16c0,0.66 -3.58,2 -8,2s-8,-1.34 -8,-2v-5.3c1.83,0.82 4.73,1.3 8,1.3s6.17,-0.48 8,-1.3V16z"),
        REPORTE("M5,9.2h3V19H5zM10.6,5h2.8v14h-2.8zM16.2,13H19v6h-2.8z"),
        CALENDARIO("M19,4h-1V2h-2v2H8V2H6v2H5c-1.11,0 -1.99,0.9 -1.99,2L3,20c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2zM19,20H5V10h14v10z"),
        BORRAR("M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z"),
        EDITAR("M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25zM20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z"),
        USUARIO("M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z"),
        EFECTIVO("M11.8,10.9c-2.27,-0.59 -3,-1.2 -3,-2.15 0,-1.09 1.01,-1.85 2.7,-1.85 1.78,0 2.44,0.85 2.5,2.1h2.21c-0.07,-1.72 -1.12,-3.3 -3.21,-3.81V3h-3v2.16c-1.94,0.42 -3.5,1.68 -3.5,3.61 0,2.31 1.91,3.46 4.7,4.13 2.5,0.6 3,1.48 3,2.41 0,0.69 -0.49,1.79 -2.7,1.79 -2.06,0 -2.87,-0.92 -2.98,-2.1h-2.2c0.12,2.19 1.76,3.42 3.68,3.83V21h3v-2.15c1.95,-0.37 3.5,-1.5 3.5,-3.55 0,-2.84 -2.43,-3.97 -4.7,-4.4z"),
        TARJETA("M20,4H4c-1.11,0 -1.99,0.89 -1.99,2L2,18c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V6c0,-1.11 -0.89,-2 -2,-2zM20,18H4v-6h16v6zM20,8H4V6h16v2z"),
        BANDERA("M14.4,6L14,4H5v17h2v-7h5.6l0.4,2h7V6z"),
        // EurekaBank v2: conversión, agencias, rutas, comercios y pagos con QR
        CONVERSION("M16,17.01V10h-2v7.01h-3L15,21l4,-3.99h-3zM9,3L5,6.99h3V14h2V6.99h3L9,3z"),
        AGENCIA("M12,2C8.13,2 5,5.13 5,9c0,5.25 7,13 7,13s7,-7.75 7,-13c0,-3.87 -3.13,-7 -7,-7zM12,11.5"
                + "c-1.38,0 -2.5,-1.12 -2.5,-2.5s1.12,-2.5 2.5,-2.5 2.5,1.12 2.5,2.5 -1.12,2.5 -2.5,2.5z"),
        RUTA("M21.71,11.29l-9,-9c-0.39,-0.39 -1.02,-0.39 -1.41,0l-9,9c-0.39,0.39 -0.39,1.02 0,1.41l9,9"
                + "c0.39,0.39 1.02,0.39 1.41,0l9,-9c0.39,-0.38 0.39,-1.01 0,-1.41zM14,14.5V12h-4v3H8v-4"
                + "c0,-0.55 0.45,-1 1,-1h5V7.5l3.5,3.5 -3.5,3.5z"),
        QR("M3,11h8V3H3V11zM5,5h4v4H5V5zM3,21h8v-8H3V21zM5,15h4v4H5V15zM13,3v8h8V3H13zM19,9h-4V5h4V9z"
                + "M19,19h2v2h-2zM13,13h2v2h-2zM15,15h2v2h-2zM13,17h2v2h-2zM15,19h2v2h-2zM17,17h2v2h-2z"
                + "M17,13h2v2h-2zM19,15h2v2h-2z"),
        COMPROBANTE("M18,17H6v-2h12v2zM18,13H6v-2h12v2zM18,9H6V7h12v2zM3,22l1.5,-1.5L6,22l1.5,-1.5L9,22"
                + "l1.5,-1.5L12,22l1.5,-1.5L15,22l1.5,-1.5L18,22l1.5,-1.5L21,22V2l-1.5,1.5L18,2l-1.5,1.5L15,2"
                + "l-1.5,1.5L12,2l-1.5,1.5L9,2L7.5,3.5L6,2L4.5,3.5L3,2v20z"),
        HISTORIAL("M13,3c-4.97,0 -9,4.03 -9,9L1,12l3.89,3.89 0.07,0.14L9,12L6,12c0,-3.87 3.13,-7 7,-7s7,3.13 7,7"
                + " -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21"
                + "c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9zM12,8v5l4.28,2.54 0.72,-1.21 -3.5,-2.08L13.5,8L12,8z"),
        COMERCIO("M20,4H4v2h16V4zM21,14v-2l-1,-5H4l-1,5v2h1v6h10v-6h4v6h2v-6h1zM12,18H6v-4h6v4z"),
        IMAGEN("M21,19V5c0,-1.1 -0.9,-2 -2,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2z"
                + "M8.5,13.5l2.5,3.01L14.5,12l4.5,6H5l3.5,-4.5z"),
        AGREGAR("M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"),
        ACTUALIZAR("M17.65,6.35C16.2,4.9 14.21,4 12,4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8"
                + "c3.73,0 6.84,-2.55 7.73,-6h-2.08c-0.82,2.33 -3.04,4 -5.65,4 -3.31,0 -6,-2.69 -6,-6"
                + "s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z"),
        BUSCAR("M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5"
                + " 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5z"
                + "M9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z"),
        VER("M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5z"
                + "M12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3"
                + "s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z"),
        OCULTAR("M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75"
                + " -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7z"
                + "M2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 1.55,0 3.03,-0.3 4.38,-0.84"
                + "l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27zM7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65"
                + " 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53"
                + " -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2zM11.84,9.02l3.15,3.15 0.02,-0.16"
                + "c0,-1.66 -1.34,-3 -3,-3l-0.17,0.01z");

        private final String trazo;

        Nombre(String trazo) {
            this.trazo = trazo;
        }
    }

    private static final Pattern ELEMENTO = Pattern.compile("[MmLlHhVvCcSsZz]|-?(?:\\d+\\.?\\d*|\\.\\d+)");
    private static final Map<Nombre, Shape> FORMAS = new EnumMap<>(Nombre.class);

    private Iconos() {
    }

    public static Icon icono(Nombre nombre, Color color, int tamano) {
        return new IconoVectorial(forma(nombre), color, tamano);
    }

    /** Dibuja el icono dentro del cuadro (x, y, tamano). */
    public static void pintar(Graphics2D g, Nombre nombre, Color color, int x, int y, int tamano) {
        Graphics2D copia = (Graphics2D) g.create();
        copia.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        copia.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        copia.translate(x, y);
        copia.scale(tamano / 24.0, tamano / 24.0);
        copia.setColor(color);
        copia.fill(forma(nombre));
        copia.dispose();
    }

    private static synchronized Shape forma(Nombre nombre) {
        return FORMAS.computeIfAbsent(nombre, n -> leerTrazo(n.trazo));
    }

    /**
     * Convierte el pathData de Android (subconjunto SVG: M, L, H, V, C, S y Z,
     * absolutos y relativos) en una figura de Java2D.
     */
    private static Shape leerTrazo(String trazo) {
        List<String> elementos = new ArrayList<>();
        Matcher buscador = ELEMENTO.matcher(trazo);
        while (buscador.find()) {
            elementos.add(buscador.group());
        }

        Path2D.Double figura = new Path2D.Double(Path2D.WIND_NON_ZERO);
        double x = 0, y = 0, inicioX = 0, inicioY = 0, controlX = 0, controlY = 0;
        char comando = 'M';
        char anterior = ' ';
        int i = 0;
        while (i < elementos.size()) {
            String elemento = elementos.get(i);
            if (Character.isLetter(elemento.charAt(0))) {
                comando = elemento.charAt(0);
                i++;
                if (comando == 'Z' || comando == 'z') {
                    figura.closePath();
                    x = inicioX;
                    y = inicioY;
                    anterior = comando;
                    continue;
                }
            }
            boolean relativo = Character.isLowerCase(comando);
            double baseX = relativo ? x : 0;
            double baseY = relativo ? y : 0;
            switch (Character.toUpperCase(comando)) {
                case 'M' -> {
                    x = baseX + numero(elementos, i++);
                    y = baseY + numero(elementos, i++);
                    figura.moveTo(x, y);
                    inicioX = x;
                    inicioY = y;
                    // Los pares que siguen a un M son líneas
                    comando = relativo ? 'l' : 'L';
                }
                case 'L' -> {
                    x = baseX + numero(elementos, i++);
                    y = baseY + numero(elementos, i++);
                    figura.lineTo(x, y);
                }
                case 'H' -> {
                    x = baseX + numero(elementos, i++);
                    figura.lineTo(x, y);
                }
                case 'V' -> {
                    y = baseY + numero(elementos, i++);
                    figura.lineTo(x, y);
                }
                case 'C' -> {
                    double x1 = baseX + numero(elementos, i++);
                    double y1 = baseY + numero(elementos, i++);
                    controlX = baseX + numero(elementos, i++);
                    controlY = baseY + numero(elementos, i++);
                    x = baseX + numero(elementos, i++);
                    y = baseY + numero(elementos, i++);
                    figura.curveTo(x1, y1, controlX, controlY, x, y);
                }
                case 'S' -> {
                    // El primer punto de control es el reflejo del último de la curva anterior
                    boolean seguida = "CcSs".indexOf(anterior) >= 0;
                    double x1 = seguida ? 2 * x - controlX : x;
                    double y1 = seguida ? 2 * y - controlY : y;
                    controlX = baseX + numero(elementos, i++);
                    controlY = baseY + numero(elementos, i++);
                    x = baseX + numero(elementos, i++);
                    y = baseY + numero(elementos, i++);
                    figura.curveTo(x1, y1, controlX, controlY, x, y);
                }
                default -> throw new IllegalArgumentException("Comando de trazo no soportado: " + comando);
            }
            anterior = comando;
        }
        return figura;
    }

    private static double numero(List<String> elementos, int indice) {
        return Double.parseDouble(elementos.get(indice));
    }

    private record IconoVectorial(Shape forma, Color color, int tamano) implements Icon {

        @Override
        public void paintIcon(Component componente, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.translate(x, y);
            g.scale(tamano / 24.0, tamano / 24.0);
            g.setColor(componente != null && !componente.isEnabled() ? Tema.DESHABILITADO_TEXTO : color);
            g.fill(forma);
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return tamano;
        }

        @Override
        public int getIconHeight() {
            return tamano;
        }
    }
}
