package ec.edu.monster.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * Colores y componentes comunes: azul oscuro y dorado, como el cliente web.
 *
 * @author Mateo Criollo
 */
public final class Tema {

    public static final Color FONDO = new Color(0x0a1630);
    public static final Color TARJETA = new Color(0x132b58);
    public static final Color BORDE = new Color(0x24406f);
    public static final Color ORO = new Color(0xc9a74d);
    public static final Color TEXTO = new Color(0xeef2fa);
    public static final Color TENUE = new Color(0x9fb0cc);
    public static final Color LIBRE = new Color(0x3f9e47);
    public static final Color RESERVADO = new Color(0x7a7f8c);
    public static final Color VENDIDO = new Color(0xb23b3b);
    public static final Color PROPIO = new Color(0x3a7bd5);
    public static final Color ELEGIDO = new Color(0xf2c230);
    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 22);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 14);

    private Tema() {
    }

    public static void aplicar() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ex) {
            // se queda con el aspecto por defecto
        }
        Object[][] colores = {
            {"Panel.background", FONDO}, {"OptionPane.background", FONDO}, {"OptionPane.messageForeground", TEXTO},
            {"Label.foreground", TEXTO}, {"TabbedPane.background", TARJETA}, {"TabbedPane.foreground", TEXTO},
            {"TabbedPane.selected", ORO}, {"TabbedPane.contentAreaColor", FONDO},
            {"Table.background", TARJETA}, {"Table.foreground", TEXTO}, {"Table.gridColor", BORDE},
            {"Table.selectionBackground", ORO}, {"Table.selectionForeground", FONDO},
            {"TableHeader.background", FONDO}, {"TableHeader.foreground", ORO},
            {"ScrollPane.background", FONDO}, {"Viewport.background", TARJETA},
            {"TextField.background", FONDO}, {"TextField.foreground", TEXTO}, {"TextField.caretForeground", TEXTO},
            {"PasswordField.background", FONDO}, {"PasswordField.foreground", TEXTO}, {"PasswordField.caretForeground", TEXTO},
            {"ComboBox.background", FONDO}, {"ComboBox.foreground", TEXTO}, {"ComboBox.selectionBackground", ORO},
            {"Spinner.background", FONDO}, {"FormattedTextField.background", FONDO}, {"FormattedTextField.foreground", TEXTO},
            {"RadioButton.background", FONDO}, {"RadioButton.foreground", TEXTO}, {"CheckBox.background", FONDO},
            {"TextArea.background", TARJETA}, {"TextArea.foreground", TEXTO}, {"ToolTip.background", TARJETA},
            {"ToolTip.foreground", TEXTO}, {"Button.background", TARJETA}, {"Button.foreground", TEXTO}
        };
        for (Object[] c : colores) {
            UIManager.put(c[0], new ColorUIResource((Color) c[1]));
        }
        for (String clave : new String[]{"Label.font", "Button.font", "Table.font", "TextField.font", "ComboBox.font",
            "TabbedPane.font", "RadioButton.font", "TableHeader.font", "TextArea.font"}) {
            UIManager.put(clave, NORMAL);
        }
        UIManager.put("Table.rowHeight", 26);
    }

    public static JButton boton(String texto, boolean principal) {
        JButton b = new JButton(texto);
        b.setBackground(principal ? ORO : TARJETA);
        b.setForeground(principal ? FONDO : ORO);
        b.setFont(NORMAL.deriveFont(Font.BOLD));
        b.setFocusPainted(true);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ORO, 1),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        return b;
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(TITULO);
        l.setForeground(ORO);
        return l;
    }

    /** Panel con margen, título arriba y el contenido al centro. */
    public static JPanel seccion(String titulo, Component centro) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        p.add(titulo(titulo), BorderLayout.NORTH);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    public static JScrollPane tabla(JTable tabla) {
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true);
        JScrollPane s = new JScrollPane(tabla);
        s.setBorder(BorderFactory.createLineBorder(BORDE));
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

    public static <T extends JComponent> T tenue(T c) {
        c.setForeground(TENUE);
        return c;
    }
}
