package ec.edu.monster.vista;

import ec.edu.monster.controlador.AppControlador;
import ec.edu.monster.modelo.Sesion;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Ventana principal con la misma barra superior que el web (marca, enlaces
 * según el rol, usuario y "Cerrar sesión") y una página a la vez debajo.
 *
 * @author Mateo Criollo
 */
public class PrincipalVista extends JFrame implements Navegacion {

    private final AppControlador app;
    private final CardLayout cartas = new CardLayout();
    private final JPanel paginas = new JPanel(cartas);
    private final Map<String, Enlace> enlaces = new LinkedHashMap<>();
    private final CarritoVista carrito;
    private final ComprasVista compras;
    private Component asientos;
    private Component factura;

    public PrincipalVista(AppControlador app) {
        super("TicketPremium · Mundial 2026");
        this.app = app;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Sesion s = app.rest().getSesion();

        carrito = new CarritoVista(app.rest(), this);
        compras = new ComprasVista(app.rest(), this);
        paginas.setBackground(Tema.FONDO);
        paginas.add(new InicioVista(app.rest(), this), "inicio");
        paginas.add(new PartidosVista(app.rest(), this), "partidos");
        paginas.add(compras, "compras");
        paginas.add(carrito, "carrito");
        if (s.esAdmin()) {
            paginas.add(new AdminVista(app.rest()), "admin");
            paginas.add(new ReporteVista(app.rest(), this), "reporte");
        }

        add(barra(s), BorderLayout.NORTH);
        add(paginas, BorderLayout.CENTER);
        setMinimumSize(new Dimension(1180, 760));
        setSize(1400, 860);
        setLocationRelativeTo(null);
        ir("inicio");
    }

    /** header.barra del web. */
    private JPanel barra(Sesion s) {
        JPanel barra = new JPanel(new BorderLayout(24, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Tema.BORDE);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        barra.setBackground(Tema.FONDO);
        barra.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));

        JLabel marca = new JLabel("TICKET PREMIUM MONSTER", new IconoBoleto(), JLabel.LEFT);
        marca.setFont(Tema.H2.deriveFont(21f));
        marca.setForeground(Tema.ORO);
        marca.setIconTextGap(10);
        marca.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        marca.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                ir("inicio");
            }
        });

        JPanel nav = Tema.panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        agregar(nav, "inicio", "Inicio", false);
        agregar(nav, "partidos", "Partidos", false);
        agregar(nav, "compras", s.esAdmin() ? "Facturas" : "Mis compras", false);
        agregar(nav, "carrito", "Carrito", false);
        if (s.esAdmin()) {
            agregar(nav, "admin", "Administración", true);
            agregar(nav, "reporte", "Reporte", true);
        }

        JLabel usuario = Tema.mono(s.nombre() + " (" + s.rol() + ")");
        usuario.setForeground(Tema.ORO);
        JButton salir = Tema.boton("Cerrar sesión", Tema.Estilo.CONTORNO);
        salir.addActionListener(e -> app.cerrarSesion());

        barra.add(marca, BorderLayout.WEST);
        barra.add(nav, BorderLayout.CENTER);
        barra.add(Tema.fila(FlowLayout.RIGHT, 14, usuario, salir), BorderLayout.EAST);
        return barra;
    }

    private void agregar(JPanel nav, String seccion, String texto, boolean admin) {
        Enlace e = new Enlace(texto, admin);
        e.addActionListener(x -> ir(seccion));
        enlaces.put(seccion, e);
        nav.add(e);
    }

    @Override
    public void ir(String seccion) {
        if (seccion.equals("carrito")) {
            carrito.recargar();
        } else if (seccion.equals("compras")) {
            compras.recargar();
        }
        mostrar(seccion, seccion);
    }

    @Override
    public void asientos(String partido) {
        if (asientos != null) {
            paginas.remove(asientos);
        }
        asientos = new AsientosVista(app.rest(), partido, this);
        paginas.add(asientos, "asientos");
        mostrar("asientos", "partidos");
    }

    @Override
    public void factura(String numero) {
        if (factura != null) {
            paginas.remove(factura);
        }
        factura = new FacturaVista(app.rest(), numero);
        paginas.add(factura, "factura");
        mostrar("factura", "compras");
    }

    private void mostrar(String carta, String enlaceActivo) {
        cartas.show(paginas, carta);
        enlaces.forEach((k, e) -> e.activo = k.equals(enlaceActivo));
        enlaces.values().forEach(Component::repaint);
    }

    /** Enlace de la barra: texto plano; activo o con el cursor encima, fondo azul y borde. */
    private static final class Enlace extends JButton {

        boolean activo;

        Enlace(String texto, boolean admin) {
            super(admin ? texto.toUpperCase() : texto);
            setFont(admin ? Tema.BOTON : Tema.NORMAL);
            setForeground(admin ? Tema.TENUE : Tema.TEXTO);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (activo || getModel().isRollover() || isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.TARJETA2);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(isFocusOwner() ? Tema.ORO_CLARO : Tema.BORDE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** El boleto dorado del logo (🎫 en el web). */
    static final class IconoBoleto implements javax.swing.Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xf2c230));
            g2.fillRoundRect(x, y + 3, 20, 13, 4, 4);
            g2.setColor(Tema.FONDO);
            g2.fillOval(x - 3, y + 7, 6, 6);
            g2.fillOval(x + 17, y + 7, 6, 6);
            g2.setColor(new Color(0xb8860b));
            for (int i = 0; i < 3; i++) {
                g2.fillRect(x + 7, y + 5 + i * 4, 6, 2);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 22;
        }

        @Override
        public int getIconHeight() {
            return 20;
        }
    }
}
