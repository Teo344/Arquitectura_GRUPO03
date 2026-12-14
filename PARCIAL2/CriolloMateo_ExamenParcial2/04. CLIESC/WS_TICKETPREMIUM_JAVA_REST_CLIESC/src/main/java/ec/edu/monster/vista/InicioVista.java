package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Inicio como el web: portada del Mundial con cifras y el mapa de estadios
 * sede (OpenStreetMap).
 *
 * @author Mateo Criollo
 */
public class InicioVista extends JPanel {

    private final JLabel partidos = cifra("104");
    private final JLabel estadios = cifra("16");

    public InicioVista(ClienteRESTTicketPremium rest, Navegacion nav) {
        super(new BorderLayout());
        setOpaque(false);

        JLabel titulo = new JLabel("<html>MUNDIAL DE FÚTBOL<br><span style='color:#c9a74d'>2026</span></html>");
        titulo.setFont(Tema.H1.deriveFont(54f));
        titulo.setForeground(Tema.TEXTO);
        titulo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.ORO, 2),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)));
        var ver = Tema.boton("Ver partidos disponibles", Tema.Estilo.ORO);
        ver.addActionListener(e -> nav.ir("partidos"));

        JPanel cifras = Tema.panel(new FlowLayout(FlowLayout.LEFT, 40, 0));
        cifras.add(bloque(cifra("3"), "Países sede"));
        cifras.add(bloque(cifra("48"), "Selecciones"));
        cifras.add(bloque(partidos, "Partidos a la venta"));
        cifras.add(bloque(estadios, "Estadios"));
        ((FlowLayout) cifras.getLayout()).setHgap(40);

        JPanel portada = Tema.tarjeta(null);
        portada.setLayout(new BoxLayout(portada, BoxLayout.Y_AXIS));
        portada.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));
        portada.add(izquierda(titulo));
        portada.add(espacio(18));
        portada.add(izquierda(Tema.tenue(Tema.texto("Vive la emoción del torneo más grande del planeta. "
                + "Reserva tus boletos en los estadios más icónicos de Norteamérica."))));
        portada.add(espacio(26));
        portada.add(izquierda(cifras));
        portada.add(espacio(26));
        portada.add(izquierda(ver));

        MapaEstadiosVista mapa = new MapaEstadiosVista();
        JPanel sedes = Tema.tarjeta(new BorderLayout(0, 10));
        JPanel textos = Tema.panel(new BorderLayout(0, 4));
        textos.add(Tema.subtitulo("Estadios sede"), BorderLayout.NORTH);
        textos.add(Tema.tenue(Tema.texto("Mapa de OpenStreetMap con la ubicación de cada estadio. "
                + "Arrastre para moverlo y use la rueda para acercar.")), BorderLayout.CENTER);
        sedes.add(textos, BorderLayout.NORTH);
        sedes.add(mapa, BorderLayout.CENTER);

        add(Tema.pagina(Tema.columna(portada, sedes)));

        Tarea.ejecutar(this, () -> new Datos(rest.partidosDisponibles(), rest.estadios()), d -> {
            partidos.setText(String.valueOf(d.partidos().size()));
            estadios.setText(String.valueOf(d.estadios().size()));
            mapa.mostrar(d.estadios());
        });
    }

    private record Datos(List<PartidoDisponible> partidos, List<Estadio> estadios) {
    }

    private static JLabel cifra(String valor) {
        JLabel l = new JLabel(valor);
        l.setFont(Tema.H1.deriveFont(50f));
        l.setForeground(Tema.ORO);
        return l;
    }

    private static JPanel bloque(JLabel cifra, String texto) {
        JPanel p = Tema.panel(new BorderLayout());
        p.add(cifra, BorderLayout.CENTER);
        JLabel l = Tema.mono(texto.toUpperCase());
        l.setFont(Tema.MONO.deriveFont(11f));
        p.add(Tema.tenue(l), BorderLayout.SOUTH);
        return p;
    }

    private static JPanel izquierda(java.awt.Component c) {
        JPanel p = Tema.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.add(c);
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private static java.awt.Component espacio(int alto) {
        return javax.swing.Box.createVerticalStrut(alto);
    }
}
