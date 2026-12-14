package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Partidos disponibles (Federación) en tarjetas, con buscador; "Elegir
 * asientos" abre la página del estadio. Igual que partidos.jsp.
 *
 * @author Mateo Criollo
 */
public class PartidosVista extends JPanel {

    private final Navegacion nav;
    private final JPanel rejilla = Tema.panel(new GridLayout(0, 4, 18, 18));
    private List<PartidoDisponible> partidos = List.of();

    public PartidosVista(ClienteRESTTicketPremium rest, Navegacion nav) {
        super(new BorderLayout());
        this.nav = nav;
        setOpaque(false);
        JTextField buscar = new JTextField(22);
        buscar.putClientProperty("JTextField.placeholderText", "Equipo, estadio o ciudad");
        buscar.setToolTipText("Equipo, estadio o ciudad");
        buscar.getAccessibleContext().setAccessibleName("Buscar por equipo, estadio o ciudad");
        var botonBuscar = Tema.boton("Buscar", Tema.Estilo.CONTORNO);

        JPanel encabezado = Tema.panel(new BorderLayout());
        encabezado.add(Tema.titulo("Partidos", "disponibles"), BorderLayout.WEST);
        encabezado.add(Tema.fila(FlowLayout.RIGHT, 8, buscar, botonBuscar), BorderLayout.EAST);

        add(Tema.pagina(Tema.columna(encabezado, rejilla)));

        botonBuscar.addActionListener(e -> filtrar(buscar.getText()));
        buscar.addActionListener(e -> filtrar(buscar.getText()));
        Tarea.ejecutar(this, rest::partidosDisponibles, lista -> {
            partidos = lista;
            filtrar("");
        });
    }

    private void filtrar(String texto) {
        String f = texto.trim().toLowerCase(Locale.ROOT);
        rejilla.removeAll();
        partidos.stream()
                .filter(p -> (p.titulo() + " " + p.estadio() + " " + p.ciudad()).toLowerCase(Locale.ROOT).contains(f))
                .forEach(p -> rejilla.add(tarjeta(p)));
        if (rejilla.getComponentCount() == 0) {
            rejilla.add(Tema.tenue(Tema.texto("No hay partidos que coincidan.")));
        }
        rejilla.revalidate();
        rejilla.repaint();
    }

    /** article.tarjeta.partido */
    private JPanel tarjeta(PartidoDisponible p) {
        JPanel t = Tema.tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("<html><div style='width:210px'>" + Tema.escapar(p.equipoLocal())
                + " <span style='color:#c9a74d'>vs</span> " + Tema.escapar(p.equipoVisitante()) + "</div></html>");
        titulo.setFont(Tema.H3);
        JLabel lugar = new JLabel("<html><div style='width:210px'>" + Tema.escapar(p.estadio() + " · " + p.ciudad())
                + "</div></html>");
        var elegir = Tema.boton("Elegir asientos", Tema.Estilo.ORO);
        elegir.getAccessibleContext().setAccessibleName("Elegir asientos de " + p.titulo());
        elegir.addActionListener(e -> nav.asientos(p.codigo()));
        agregar(t, Tema.etiqueta(p.codigo()), 8);
        agregar(t, titulo, 8);
        agregar(t, Tema.tenue(lugar), 10);
        agregar(t, Tema.mono(Formato.fecha(p.fechaHora())), 14);
        agregar(t, elegir, 0);
        return t;
    }

    private static void agregar(JPanel t, Component c, int despues) {
        ((javax.swing.JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
        t.add(c);
        if (despues > 0) {
            t.add(javax.swing.Box.createVerticalStrut(despues));
        }
    }
}
