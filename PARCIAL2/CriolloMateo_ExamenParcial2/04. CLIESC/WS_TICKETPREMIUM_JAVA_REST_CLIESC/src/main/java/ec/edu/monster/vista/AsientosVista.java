package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.AsientoMapa;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.ZonaEstadio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/**
 * Selección de asientos como asientos.jsp: cabecera del partido, el estadio
 * con las zonas alrededor de la cancha y la tarjeta "Tus entradas". Al ADMIN,
 * el tooltip de un asiento vendido muestra la factura, el cliente y el ocupante.
 *
 * @author Mateo Criollo
 */
public class AsientosVista extends JPanel {

    private final ClienteRESTTicketPremium rest;
    private final Navegacion nav;
    private final List<Asiento> elegidos = new ArrayList<>();
    private final JLabel resumen = new JLabel();

    public AsientosVista(ClienteRESTTicketPremium rest, String partido, Navegacion nav) {
        super(new BorderLayout());
        this.rest = rest;
        this.nav = nav;
        setOpaque(false);
        JLabel cargando = Tema.tenue(Tema.texto("Cargando el estadio…"));
        cargando.setHorizontalAlignment(SwingConstants.CENTER);
        add(cargando);
        Tarea.ejecutar(this, () -> {
            MapaEstadio mapa = rest.mapaEstadio(partido);
            return new Datos(mapa, ZonaEstadio.agrupar(mapa, rest.localidades(partido)));
        }, d -> {
            removeAll();
            add(Tema.pagina(Tema.columna(cabecera(d.mapa()), cuerpo(d.mapa(), d.zonas()))));
            actualizarResumen();
            revalidate();
            repaint();
        });
    }

    private record Datos(MapaEstadio mapa, List<ZonaEstadio> zonas) {
    }

    /** .tarjeta.cabecera-partido */
    private JPanel cabecera(MapaEstadio mapa) {
        JPanel t = Tema.tarjeta(new BorderLayout());
        JLabel titulo = new JLabel(mapa.partido().toUpperCase());
        titulo.setFont(Tema.H1);
        JLabel estadio = new JLabel(mapa.estadio(), SwingConstants.RIGHT);
        estadio.setForeground(Tema.ORO);
        JLabel lugar = Tema.tenue(Tema.mono(mapa.ciudad() + " · " + Formato.fecha(mapa.fechaHora())));
        lugar.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel derecha = Tema.panel(new GridLayout(2, 1));
        derecha.add(estadio);
        derecha.add(lugar);
        t.add(titulo, BorderLayout.WEST);
        t.add(derecha, BorderLayout.EAST);
        return t;
    }

    /** .seleccion: el estadio y, a la derecha, el resumen. */
    private JPanel cuerpo(MapaEstadio mapa, List<ZonaEstadio> zonas) {
        boolean admin = rest.getSesion().esAdmin();
        JPanel estadio = Tema.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.BOTH;
        // Zonas 1 y 2 a los lados largos, 4 y 5 en las cabeceras, 3 abajo (igual que el web)
        ubicar(estadio, c, new Cancha(), 1, 1, 1, 1);
        for (ZonaEstadio z : zonas) {
            JPanel panel = zona(z, admin);
            switch (z.indice()) {
                case 1 -> ubicar(estadio, c, panel, 0, 0, 3, 0);
                case 4 -> ubicar(estadio, c, panel, 0, 1, 1, 0);
                case 5 -> ubicar(estadio, c, panel, 2, 1, 1, 0);
                case 2 -> ubicar(estadio, c, panel, 0, 2, 3, 0);
                default -> ubicar(estadio, c, panel, 0, 3, 3, 0);
            }
        }

        JPanel leyenda = Tema.panel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        leyenda.add(leyenda("Disponible (" + mapa.libres() + ")", Tema.LIBRE));
        leyenda.add(leyenda("Reservado (" + mapa.reservados() + ")", Tema.RESERVADO));
        leyenda.add(leyenda("Vendido (" + mapa.vendidos() + ")", Tema.VENDIDO));
        leyenda.add(leyenda("Míos", Tema.PROPIO));
        leyenda.add(leyenda("Seleccionado", Tema.ELEGIDO));

        JPanel izquierda = Tema.tarjeta(new BorderLayout(0, 12));
        izquierda.add(leyenda, BorderLayout.NORTH);
        izquierda.add(estadio, BorderLayout.CENTER);
        if (admin) {
            izquierda.add(Tema.tenue(Tema.texto("Como ADMIN, pase el cursor sobre un asiento vendido para ver "
                    + "la factura, el cliente y el ocupante.")), BorderLayout.SOUTH);
        }

        JPanel derecha = Tema.panel(new BorderLayout());
        derecha.add(entradas(), BorderLayout.NORTH);
        derecha.setPreferredSize(new Dimension(300, 10));

        JPanel cuerpo = Tema.panel(new BorderLayout(20, 0));
        cuerpo.add(izquierda, BorderLayout.CENTER);
        cuerpo.add(derecha, BorderLayout.EAST);
        return cuerpo;
    }

    /** Tarjeta "Tus entradas". */
    private JPanel entradas() {
        JPanel t = Tema.tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        JLabel titulo = Tema.subtitulo("Tus entradas");
        titulo.setIcon(new IconoCarrito());
        titulo.setIconTextGap(8);
        JLabel ayuda = Tema.tenue(new JLabel("<html><div style='width:230px'>Haga clic en los asientos libres. "
                + "La reserva dura 10 minutos.</div></html>"));
        var reservar = Tema.boton("Reservar y ver carrito", Tema.Estilo.ORO);
        reservar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        reservar.addActionListener(e -> reservar());
        for (Component comp : new Component[]{titulo, ayuda, resumen, reservar}) {
            ((javax.swing.JComponent) comp).setAlignmentX(LEFT_ALIGNMENT);
            t.add(comp);
            t.add(javax.swing.Box.createVerticalStrut(12));
        }
        return t;
    }

    private static void ubicar(JPanel p, GridBagConstraints c, Component comp, int x, int y, int ancho, double pesoX) {
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = ancho;
        c.weightx = ancho == 3 ? 1 : pesoX;
        c.weighty = 0;
        p.add(comp, c.clone());
    }

    /** fieldset.zona: borde redondeado, título "Localidad · precio" en oro y los asientos. */
    private JPanel zona(ZonaEstadio z, boolean admin) {
        int columnas = z.indice() == 4 || z.indice() == 5 ? 8 : 36;
        JPanel asientos = Tema.panel(new GridLayout(0, columnas, 3, 3));
        for (AsientoMapa a : z.asientos()) {
            asientos.add(new Asiento(a, z, admin));
        }
        JLabel titulo = new JLabel(z.descripcion() + " · " + (z.precio() == null ? "agotada" : Formato.dinero(z.precio())));
        titulo.setFont(Tema.BOTON.deriveFont(12.5f));
        titulo.setForeground(Tema.ORO);
        JPanel panel = Tema.panel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(new Tema.Redondeado(Tema.BORDE, 1, 10),
                BorderFactory.createEmptyBorder(6, 8, 8, 8)));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(Tema.fila(FlowLayout.LEFT, 0, asientos), BorderLayout.CENTER);
        return panel;
    }

    /** Asiento: cuadro de color redondeado; los libres se marcan (amarillo) y se desmarcan. */
    private final class Asiento extends JToggleButton {

        private final AsientoMapa asiento;
        private final BigDecimal precio;
        private final Color color;

        Asiento(AsientoMapa a, ZonaEstadio z, boolean admin) {
            this.asiento = a;
            this.precio = z.precio();
            this.color = a.propio() ? Tema.PROPIO : switch (a.estado()) {
                case "LIBRE" -> Tema.LIBRE;
                case "RESERVADO" -> Tema.RESERVADO;
                default -> Tema.VENDIDO;
            };
            setPreferredSize(new Dimension(18, 18));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            String texto = a.fila() + a.numero() + " · " + a.estado();
            if (admin && a.factura() != null) {
                texto += " · " + a.factura() + " · " + a.cliente() + " · ocupante: " + a.ocupante();
            }
            setToolTipText(texto);
            getAccessibleContext().setAccessibleName(z.descripcion() + " " + texto);
            setEnabled(a.libre());
            // Los deshabilitados igual muestran su tooltip (vendido: factura, cliente, ocupante)
            setCursor(Cursor.getPredefinedCursor(a.libre() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            addActionListener(e -> {
                if (isSelected()) {
                    elegidos.add(this);
                } else {
                    elegidos.remove(this);
                }
                actualizarResumen();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? Tema.ELEGIDO : color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            if (isFocusOwner()) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 6, 6);
            }
            g2.dispose();
        }
    }

    private void actualizarResumen() {
        BigDecimal total = elegidos.stream().map(a -> a.precio == null ? BigDecimal.ZERO : a.precio)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        resumen.setText("<html>" + elegidos.size() + " asiento(s) · <b style='color:#c9a74d'>"
                + Formato.dinero(total) + "</b></html>");
    }

    private void reservar() {
        if (elegidos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Elija al menos un asiento libre.");
            return;
        }
        List<String> codigos = elegidos.stream().map(a -> a.asiento.codigo()).toList();
        Tarea.ejecutar(this, () -> rest.reservar(codigos), carrito -> nav.ir("carrito"));
    }

    private static JLabel leyenda(String texto, Color color) {
        JLabel l = Tema.texto(texto);
        l.setFont(Tema.NORMAL.deriveFont(java.awt.Font.BOLD, 13f));
        l.setIcon(new javax.swing.Icon() {
            @Override
            public void paintIcon(Component cmp, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(x, y, 11, 11, 4, 4);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 11;
            }

            @Override
            public int getIconHeight() {
                return 11;
            }
        });
        return l;
    }

    /** La cancha: franjas, borde y línea central con el círculo, como en el CSS. */
    private static final class Cancha extends JPanel {

        Cancha() {
            setOpaque(false);
            setPreferredSize(new Dimension(320, 240));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 20, 20));
            for (int x = 0; x < w; x += 40) {
                g2.setColor((x / 40) % 2 == 0 ? new Color(0x1f6b2a) : new Color(0x237a30));
                g2.fillRect(x, 0, 40, h);
            }
            g2.setClip(null);
            g2.setColor(new Color(0xe8efe8));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 20, 20);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(w / 2, 2, w / 2, h - 2);
            g2.drawOval(w / 2 - 35, h / 2 - 35, 70, 70);
            g2.dispose();
        }
    }

    /** 🛒 del web. */
    static final class IconoCarrito implements javax.swing.Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.TENUE);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(x, y + 3, x + 4, y + 3);
            g2.drawLine(x + 4, y + 3, x + 7, y + 13);
            g2.drawLine(x + 7, y + 13, x + 17, y + 13);
            g2.drawLine(x + 17, y + 13, x + 19, y + 6);
            g2.drawLine(x + 19, y + 6, x + 5, y + 6);
            g2.fillOval(x + 7, y + 15, 4, 4);
            g2.fillOval(x + 14, y + 15, 4, 4);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 21;
        }

        @Override
        public int getIconHeight() {
            return 20;
        }
    }
}
