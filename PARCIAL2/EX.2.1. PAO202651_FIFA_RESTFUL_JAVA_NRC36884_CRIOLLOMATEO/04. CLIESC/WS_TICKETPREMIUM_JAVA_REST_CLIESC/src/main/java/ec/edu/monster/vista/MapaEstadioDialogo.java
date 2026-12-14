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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;

/**
 * Mapa del estadio de un partido: las zonas alrededor de la cancha y un botón
 * por asiento. Los libres se marcan y se reservan; al ADMIN, el tooltip de un
 * asiento vendido muestra la factura, el cliente y el ocupante.
 *
 * @author Mateo Criollo
 */
public class MapaEstadioDialogo extends JDialog {

    private final ClienteRESTTicketPremium rest;
    private final String partido;
    private final Runnable alReservar;
    private final List<JToggleButton> elegidos = new ArrayList<>();
    private final JLabel resumen = new JLabel("0 asiento(s) · $0.00");

    public MapaEstadioDialogo(Component padre, ClienteRESTTicketPremium rest, String partido, Runnable alReservar) {
        super(SwingUtilities.getWindowAncestor(padre), "Selección de asientos · " + partido, ModalityType.APPLICATION_MODAL);
        this.rest = rest;
        this.partido = partido;
        this.alReservar = alReservar;
    }

    private record Datos(MapaEstadio mapa, List<ZonaEstadio> zonas) {
    }

    public void abrir() {
        Tarea.ejecutar(getOwner(), () -> {
            MapaEstadio mapa = rest.mapaEstadio(partido);
            return new Datos(mapa, ZonaEstadio.agrupar(mapa, rest.localidades(partido)));
        }, d -> {
            construir(d.mapa(), d.zonas());
            setSize(1150, 760);
            setLocationRelativeTo(getOwner());
            setVisible(true);
        });
    }

    private void construir(MapaEstadio mapa, List<ZonaEstadio> zonas) {
        JPanel estadio = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(4, 4, 4, 4);
        c.weightx = 1;
        c.weighty = 1;
        // Cancha al centro; zonas 1 y 2 a los lados largos, 4 y 5 en las cabeceras, 3 abajo (igual que el web)
        ubicar(estadio, c, new Cancha(), 1, 1, 1);
        boolean admin = rest.getSesion().esAdmin();
        for (ZonaEstadio z : zonas) {
            JPanel panel = zona(z, admin);
            switch (z.indice()) {
                case 1 -> ubicar(estadio, c, panel, 0, 0, 3);
                case 4 -> ubicar(estadio, c, panel, 0, 1, 1);
                case 5 -> ubicar(estadio, c, panel, 2, 1, 1);
                case 2 -> ubicar(estadio, c, panel, 0, 2, 3);
                default -> ubicar(estadio, c, panel, 0, 3, 3);
            }
        }

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setBorder(BorderFactory.createEmptyBorder(10, 14, 0, 14));
        arriba.add(Tema.titulo(mapa.partido()), BorderLayout.WEST);
        arriba.add(Tema.tenue(new JLabel(mapa.estadio() + " · " + mapa.ciudad() + " · " + Formato.fecha(mapa.fechaHora())
                + "   |   libres " + mapa.libres() + " · reservados " + mapa.reservados() + " · vendidos "
                + mapa.vendidos())), BorderLayout.EAST);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        abajo.add(leyenda("Libre", Tema.LIBRE));
        abajo.add(leyenda("Reservado", Tema.RESERVADO));
        abajo.add(leyenda("Vendido", Tema.VENDIDO));
        abajo.add(leyenda("Míos", Tema.PROPIO));
        abajo.add(leyenda("Seleccionado", Tema.ELEGIDO));
        resumen.setForeground(Tema.ORO);
        abajo.add(resumen);
        var reservar = Tema.boton("Reservar (10 min)", true);
        reservar.addActionListener(e -> reservar());
        abajo.add(reservar);

        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(estadio), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
    }

    private static void ubicar(JPanel p, GridBagConstraints c, Component comp, int x, int y, int ancho) {
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = ancho;
        p.add(comp, c.clone());
    }

    private JPanel zona(ZonaEstadio z, boolean admin) {
        int columnas = z.indice() == 4 || z.indice() == 5 ? 10 : 35;
        JPanel panel = new JPanel(new GridLayout(0, columnas, 3, 3));
        TitledBorder borde = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Tema.BORDE),
                z.descripcion() + " · " + (z.precio() == null ? "agotada" : Formato.dinero(z.precio())));
        borde.setTitleColor(Tema.ORO);
        panel.setBorder(borde);
        for (AsientoMapa a : z.asientos()) {
            JToggleButton b = new JToggleButton();
            b.setPreferredSize(new Dimension(20, 20));
            b.setBorderPainted(false);
            // Metal pinta su propio color al seleccionar: así se ve siempre el color del estado
            b.setContentAreaFilled(false);
            b.setOpaque(true);
            b.setFocusPainted(true);
            Color color = a.propio() ? Tema.PROPIO : switch (a.estado()) {
                case "LIBRE" -> Tema.LIBRE;
                case "RESERVADO" -> Tema.RESERVADO;
                default -> Tema.VENDIDO;
            };
            b.setBackground(color);
            String texto = a.fila() + a.numero() + " · " + a.estado();
            if (admin && a.factura() != null) {
                texto += " · " + a.factura() + " · " + a.cliente() + " · ocupante: " + a.ocupante();
            }
            b.setToolTipText(texto);
            b.getAccessibleContext().setAccessibleName(z.descripcion() + " " + texto);
            b.setEnabled(a.libre());
            b.putClientProperty("codigo", a.codigo());
            b.putClientProperty("precio", z.precio());
            b.addActionListener(e -> {
                b.setBackground(b.isSelected() ? Tema.ELEGIDO : color);
                if (b.isSelected()) {
                    elegidos.add(b);
                } else {
                    elegidos.remove(b);
                }
                BigDecimal total = elegidos.stream().map(x -> (BigDecimal) x.getClientProperty("precio"))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                resumen.setText(elegidos.size() + " asiento(s) · " + Formato.dinero(total));
            });
            panel.add(b);
        }
        return panel;
    }

    private void reservar() {
        if (elegidos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Elija al menos un asiento libre.");
            return;
        }
        List<String> codigos = elegidos.stream().map(b -> (String) b.getClientProperty("codigo")).toList();
        Tarea.ejecutar(this, () -> rest.reservar(codigos), carrito -> {
            JOptionPane.showMessageDialog(this, codigos.size() + " asiento(s) reservados por 10 minutos.\n"
                    + "Vaya a la pestaña Carrito para pagar.");
            alReservar.run();
            dispose();
        });
    }

    private static JLabel leyenda(String texto, Color color) {
        JLabel l = new JLabel(texto);
        l.setIcon(new javax.swing.Icon() {
            public void paintIcon(Component cmp, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRect(x, y, 12, 12);
            }

            public int getIconWidth() {
                return 12;
            }

            public int getIconHeight() {
                return 12;
            }
        });
        return l;
    }

    /** La cancha dibujada: franjas, línea central y círculo. */
    private static final class Cancha extends JPanel {

        Cancha() {
            setPreferredSize(new Dimension(420, 260));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            for (int x = 0; x < w; x += 40) {
                g2.setColor((x / 40) % 2 == 0 ? new Color(0x1f6b2a) : new Color(0x237a30));
                g2.fillRect(x, 0, 40, h);
            }
            g2.setColor(new Color(0xe8efe8));
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(6, 6, w - 12, h - 12);
            g2.drawLine(w / 2, 6, w / 2, h - 6);
            g2.drawOval(w / 2 - 40, h / 2 - 40, 80, 80);
            g2.drawRect(6, h / 2 - 50, 50, 100);
            g2.drawRect(w - 56, h / 2 - 50, 50, 100);
            g2.dispose();
        }
    }
}
