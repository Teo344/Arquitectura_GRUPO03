package ec.edu.monster.vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Aspecto del cliente web (css/ticketpremium.css) llevado a Swing: mismos
 * colores, tarjetas redondeadas con degradado, botones oro/contorno/peligro,
 * títulos en mayúsculas con una palabra en oro y tablas con encabezado oro.
 *
 * @author Mateo Criollo
 */
public final class Tema {

    public static final Color FONDO = new Color(0x0a1630);
    public static final Color TARJETA = new Color(0x0f2247);
    public static final Color TARJETA2 = new Color(0x132b58);
    public static final Color BORDE = new Color(0x24406f);
    public static final Color ORO = new Color(0xc9a74d);
    public static final Color ORO_CLARO = new Color(0xe2c46f);
    public static final Color TEXTO = new Color(0xeef2fa);
    public static final Color TENUE = new Color(0x9fb0cc);
    public static final Color LIBRE = new Color(0x3f9e47);
    public static final Color RESERVADO = new Color(0x7a7f8c);
    public static final Color VENDIDO = new Color(0xb23b3b);
    public static final Color PROPIO = new Color(0x3a7bd5);
    public static final Color ELEGIDO = new Color(0xf2c230);
    public static final Color EXITO = new Color(0x2f7d4f);
    public static final Color ERROR = new Color(0xa33a3a);

    /** Oswald (la del web) no viene en Windows: Bahnschrift es la condensada más parecida. */
    private static final String TITULAR = fuente("Bahnschrift", "Impact");
    private static final String CUERPO = fuente("Segoe UI", Font.SANS_SERIF);
    public static final Font NORMAL = new Font(CUERPO, Font.PLAIN, 14);
    public static final Font CHICA = new Font(CUERPO, Font.PLAIN, 12);
    public static final Font MONO = new Font(fuente("Consolas", Font.MONOSPACED), Font.PLAIN, 13);
    public static final Font H1 = new Font(TITULAR, Font.BOLD, 30);
    public static final Font H2 = new Font(TITULAR, Font.BOLD, 18);
    public static final Font H3 = new Font(TITULAR, Font.BOLD, 17);
    public static final Font BOTON = new Font(TITULAR, Font.BOLD, 14);

    private Tema() {
    }

    private static String fuente(String preferida, String alterna) {
        for (String f : java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (f.equals(preferida)) {
                return preferida;
            }
        }
        return alterna;
    }

    private static String hex(Color c) {
        return String.format("#%06x", c.getRGB() & 0xffffff);
    }

    public static void aplicar() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ex) {
            // se queda con el aspecto por defecto
        }
        Object[][] colores = {
            {"Panel.background", FONDO}, {"OptionPane.background", FONDO}, {"OptionPane.messageForeground", TEXTO},
            {"Label.foreground", TEXTO}, {"Label.disabledForeground", TENUE},
            {"Table.background", TARJETA}, {"Table.foreground", TEXTO}, {"Table.gridColor", BORDE},
            {"Table.selectionBackground", TARJETA2}, {"Table.selectionForeground", ORO_CLARO},
            {"TableHeader.background", TARJETA}, {"TableHeader.foreground", ORO},
            {"ScrollPane.background", FONDO}, {"Viewport.background", FONDO},
            {"ScrollBar.background", FONDO}, {"ScrollBar.thumb", BORDE}, {"ScrollBar.track", FONDO},
            {"ScrollBar.thumbHighlight", BORDE}, {"ScrollBar.thumbShadow", BORDE}, {"ScrollBar.thumbDarkShadow", BORDE},
            {"TextField.background", FONDO}, {"TextField.foreground", TEXTO}, {"TextField.caretForeground", TEXTO},
            {"TextField.inactiveBackground", FONDO},
            {"PasswordField.background", FONDO}, {"PasswordField.foreground", TEXTO}, {"PasswordField.caretForeground", TEXTO},
            {"ComboBox.background", FONDO}, {"ComboBox.foreground", TEXTO}, {"ComboBox.selectionBackground", TARJETA2},
            {"ComboBox.selectionForeground", ORO_CLARO}, {"ComboBox.buttonBackground", FONDO},
            {"ComboBox.buttonDarkShadow", TENUE}, {"ComboBox.buttonShadow", FONDO}, {"ComboBox.buttonHighlight", FONDO},
            {"List.background", FONDO}, {"List.foreground", TEXTO},
            {"RadioButton.background", TARJETA}, {"RadioButton.foreground", TEXTO}, {"CheckBox.background", TARJETA},
            {"TextArea.background", TARJETA}, {"TextArea.foreground", TEXTO},
            {"ToolTip.background", TARJETA2}, {"ToolTip.foreground", TEXTO},
            {"Button.background", TARJETA2}, {"Button.foreground", TEXTO}, {"Button.select", TARJETA2},
            {"control", FONDO}, {"SplitPane.background", FONDO}
        };
        for (Object[] c : colores) {
            UIManager.put(c[0], new ColorUIResource((Color) c[1]));
        }
        for (String clave : new String[]{"Label.font", "Button.font", "Table.font", "TextField.font", "PasswordField.font",
            "ComboBox.font", "RadioButton.font", "TextArea.font", "List.font", "OptionPane.messageFont",
            "OptionPane.buttonFont", "ToolTip.font"}) {
            UIManager.put(clave, NORMAL);
        }
        UIManager.put("TableHeader.font", BOTON.deriveFont(13f));
        UIManager.put("Table.rowHeight", 34);
        Border campo = new BorderUIResource(BorderFactory.createCompoundBorder(new Redondeado(BORDE, 1, 8),
                BorderFactory.createEmptyBorder(7, 11, 7, 11)));
        UIManager.put("TextField.border", campo);
        UIManager.put("PasswordField.border", campo);
        UIManager.put("ComboBox.border", new BorderUIResource(new Redondeado(BORDE, 1, 8)));
        UIManager.put("ToolTip.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(6, 8, 6, 8))));
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createEmptyBorder()));
    }

    // ---------- textos ----------

    /** Título h1: "Partidos" + " disponibles" en oro, en mayúsculas. */
    public static JLabel titulo(String texto, String enOro) {
        JLabel l = new JLabel("<html>" + escapar(texto.toUpperCase())
                + (enOro == null ? "" : " <span style='color:" + hex(ORO) + "'>" + escapar(enOro.toUpperCase()) + "</span>")
                + "</html>");
        l.setFont(H1);
        l.setForeground(TEXTO);
        return l;
    }

    /** Título h1 entero en oro (Carrito, Mis compras, Administración). */
    public static JLabel tituloOro(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(H1);
        l.setForeground(ORO);
        return l;
    }

    /** Título h2 de una tarjeta. */
    public static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(H2);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel texto(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(NORMAL);
        return l;
    }

    public static <T extends JComponent> T tenue(T c) {
        c.setForeground(TENUE);
        return c;
    }

    public static JLabel mono(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(MONO);
        return l;
    }

    /** Píldora dorada (código del partido, número de factura, estado). */
    public static JLabel etiqueta(String texto) {
        return new Pildora(texto, new Color(201, 167, 77, 38), ORO);
    }

    public static JLabel etiquetaEstado(String estado) {
        return switch (estado) {
            case "ANULADA" -> new Pildora(estado, new Color(163, 58, 58, 77), new Color(0xf3b4b4));
            case "PENDIENTE" -> new Pildora(estado, new Color(242, 194, 48, 51), ORO);
            default -> new Pildora(estado, new Color(201, 167, 77, 38), ORO);
        };
    }

    static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ---------- botones ----------

    public enum Estilo { ORO, CONTORNO, PELIGRO, TENUE }

    public static JButton boton(String texto, Estilo estilo) {
        return new Boton(texto, estilo, false);
    }

    public static JButton botonChico(String texto, Estilo estilo) {
        return new Boton(texto, estilo, true);
    }

    /** Compatibilidad: principal = oro, si no contorno. */
    public static JButton boton(String texto, boolean principal) {
        return boton(texto, principal ? Estilo.ORO : Estilo.CONTORNO);
    }

    private static final class Boton extends JButton {

        private final Estilo estilo;

        Boton(String texto, Estilo estilo, boolean chico) {
            super(texto.toUpperCase());
            this.estilo = estilo;
            setFont(chico ? BOTON.deriveFont(12f) : BOTON);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(chico ? BorderFactory.createEmptyBorder(4, 10, 4, 10) : BorderFactory.createEmptyBorder(9, 20, 9, 20));
            setForeground(switch (estilo) {
                case ORO, TENUE -> FONDO;
                case CONTORNO -> ORO;
                case PELIGRO -> Color.WHITE;
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            boolean encima = getModel().isRollover() && isEnabled();
            switch (estilo) {
                case ORO -> {
                    g2.setColor(encima ? ORO_CLARO : ORO);
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                }
                case PELIGRO -> {
                    g2.setColor(encima ? VENDIDO : Tema.ERROR);
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                }
                case TENUE -> {
                    g2.setColor(TENUE);
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                }
                case CONTORNO -> {
                    if (encima) {
                        g2.setColor(new Color(201, 167, 77, 30));
                        g2.fillRoundRect(1, 1, w - 2, h - 2, 10, 10);
                    }
                    g2.setColor(ORO);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);
                }
            }
            if (isFocusOwner()) {
                g2.setColor(ORO_CLARO);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);
            }
            if (!isEnabled()) {
                g2.setColor(new Color(10, 22, 48, 120));
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- contenedores ----------

    /** Panel transparente (deja ver la tarjeta o el fondo). */
    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JPanel fila(int alineacion, int separacion, Component... hijos) {
        JPanel p = panel(new FlowLayout(alineacion, separacion, 0));
        for (Component c : hijos) {
            p.add(c);
        }
        return p;
    }

    /** .tarjeta: degradado azul, borde y esquinas de 18 px. */
    public static JPanel tarjeta(LayoutManager layout) {
        return new Tarjeta(layout, 22, null);
    }

    /** Tarjeta con una franja de color a la izquierda (las compras). */
    public static JPanel tarjeta(LayoutManager layout, Color franja) {
        return new Tarjeta(layout, 18, franja);
    }

    private static final class Tarjeta extends JPanel {

        private final Color franja;

        Tarjeta(LayoutManager layout, int relleno, Color franja) {
            super(layout);
            this.franja = franja;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(relleno, relleno + (franja == null ? 0 : 5), relleno, relleno));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, TARJETA2, w * 0.35f, h, TARJETA));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 36, 36);
            if (franja != null) {
                g2.setClip(0, 0, 5, h);
                g2.setColor(franja);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 36, 36);
                g2.setClip(null);
            }
            g2.setColor(BORDE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 36, 36);
            g2.dispose();
        }
    }

    /** Página: margen como .contenido y desplazamiento vertical. */
    public static JScrollPane pagina(JComponent contenido) {
        JPanel envoltura = panel(new BorderLayout());
        envoltura.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        envoltura.add(contenido, BorderLayout.NORTH);
        JScrollPane s = new JScrollPane(envoltura, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.getVerticalScrollBar().setUnitIncrement(24);
        s.getViewport().setBackground(FONDO);
        return s;
    }

    /** Apila componentes de arriba abajo con separación de 20 px (como el margin de .tarjeta). */
    public static JPanel columna(Component... hijos) {
        JPanel p = panel(null);
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        for (int i = 0; i < hijos.length; i++) {
            if (hijos[i] instanceof JComponent j) {
                j.setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            p.add(hijos[i]);
            if (i < hijos.length - 1) {
                p.add(javax.swing.Box.createVerticalStrut(20));
            }
        }
        return p;
    }

    /** Fila de table.totales: nombre y valor a la derecha; la del total, en oro y más grande. */
    public static void linea(JPanel p, String nombre, String valor, boolean total) {
        JLabel n = texto(nombre);
        JLabel v = texto(valor);
        v.setHorizontalAlignment(JLabel.RIGHT);
        if (total) {
            n.setFont(NORMAL.deriveFont(Font.BOLD, 17f));
            v.setFont(n.getFont());
            n.setForeground(ORO);
            v.setForeground(ORO);
        }
        for (JLabel l : new JLabel[]{n, v}) {
            l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            p.add(l);
        }
    }

    // ---------- tablas ----------

    /** Tabla como el web: sin rejilla vertical, línea entre filas, encabezado oro en mayúsculas. */
    public static JScrollPane tabla(JTable tabla) {
        tabla.setFillsViewportHeight(true);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setOpaque(false);
        tabla.setBackground(TARJETA);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                super.getTableCellRendererComponent(t, v, sel, false, f, c);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(sel ? TARJETA2 : TARJETA);
                setForeground(sel ? ORO_CLARO : TEXTO);
                return this;
            }
        });
        var encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), false, false, f, c);
                setFont(BOTON.deriveFont(13f));
                setForeground(ORO);
                setBackground(TARJETA);
                setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                return this;
            }
        });
        JScrollPane s = new JScrollPane(tabla);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.getViewport().setBackground(TARJETA);
        s.setOpaque(false);
        return s;
    }

    /** Alto de la tabla según sus filas (las tablas del web crecen con su contenido). */
    public static JScrollPane tablaAjustada(JTable tabla, int filasMinimas, int filasMaximas) {
        JScrollPane s = tabla(tabla);
        Runnable ajustar = () -> {
            int filas = Math.max(filasMinimas, Math.min(filasMaximas, tabla.getRowCount()));
            int alto = filas * tabla.getRowHeight() + 40;
            s.setPreferredSize(new Dimension(100, alto));
            s.revalidate();
        };
        tabla.getModel().addTableModelListener(e -> ajustar.run());
        tabla.addPropertyChangeListener("model", e -> {
            tabla.getModel().addTableModelListener(x -> ajustar.run());
            ajustar.run();
        });
        ajustar.run();
        return s;
    }

    /** Modelo de tabla de solo lectura. */
    public static javax.swing.table.DefaultTableModel modelo(String... columnas) {
        return new javax.swing.table.DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    // ---------- bordes ----------

    /** Borde de línea con esquinas redondeadas (campos, zonas del estadio). */
    public static final class Redondeado extends AbstractBorder {

        private final Color color;
        private final int grosor;
        private final int radio;

        public Redondeado(Color color, int grosor, int radio) {
            this.color = color;
            this.grosor = grosor;
            this.radio = radio;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isFocusOwner() && c instanceof javax.swing.text.JTextComponent ? ORO_CLARO : color);
            g2.setStroke(new BasicStroke(c.isFocusOwner() && c instanceof javax.swing.text.JTextComponent ? 2 : grosor));
            g2.drawRoundRect(x, y, w - 1, h - 1, radio * 2, radio * 2);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(grosor + 1, grosor + 1, grosor + 1, grosor + 1);
        }
    }

    /** Píldora de texto con fondo semitransparente. */
    private static final class Pildora extends JLabel {

        private final Color fondo;

        Pildora(String texto, Color fondo, Color letra) {
            super(texto);
            this.fondo = fondo;
            setForeground(letra);
            setFont(new Font(CUERPO, Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            setOpaque(false);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
