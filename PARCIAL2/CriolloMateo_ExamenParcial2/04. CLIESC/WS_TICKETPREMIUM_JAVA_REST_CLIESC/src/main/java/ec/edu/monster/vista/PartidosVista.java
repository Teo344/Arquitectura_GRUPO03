package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Partidos disponibles (Federación) con búsqueda; "Elegir asientos" abre el
 * mapa del estadio.
 *
 * @author Mateo Criollo
 */
public class PartidosVista extends JPanel {

    private final ClienteRESTTicketPremium rest;
    private final DefaultTableModel modelo = Tema.modelo("Código", "Fecha", "Local", "Visitante", "Estadio", "Ciudad");
    private List<PartidoDisponible> partidos = List.of();

    public PartidosVista(ClienteRESTTicketPremium rest, Runnable alReservar) {
        super(new BorderLayout());
        this.rest = rest;
        JTable tabla = new JTable(modelo);
        JTextField buscar = new JTextField(24);
        var botonBuscar = Tema.boton("Buscar", false);
        var asientos = Tema.boton("Elegir asientos", true);

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel etiqueta = new JLabel("Equipo, estadio o ciudad:");
        etiqueta.setLabelFor(buscar);
        arriba.add(etiqueta);
        arriba.add(buscar);
        arriba.add(botonBuscar);
        arriba.add(asientos);
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.add(arriba, BorderLayout.NORTH);
        centro.add(Tema.tabla(tabla), BorderLayout.CENTER);
        add(Tema.seccion("Partidos disponibles", centro));

        botonBuscar.addActionListener(e -> filtrar(buscar.getText()));
        buscar.addActionListener(e -> filtrar(buscar.getText()));
        asientos.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Elija un partido de la tabla.");
                return;
            }
            String codigo = (String) modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0);
            new MapaEstadioDialogo(this, rest, codigo, alReservar).abrir();
        });
        Tarea.ejecutar(this, rest::partidosDisponibles, lista -> {
            partidos = lista;
            filtrar("");
        });
    }

    private void filtrar(String texto) {
        String f = texto.trim().toLowerCase(Locale.ROOT);
        modelo.setRowCount(0);
        partidos.stream()
                .filter(p -> (p.titulo() + " " + p.estadio() + " " + p.ciudad()).toLowerCase(Locale.ROOT).contains(f))
                .forEach(p -> modelo.addRow(new Object[]{p.codigo(), Formato.fecha(p.fechaHora()), p.equipoLocal(),
            p.equipoVisitante(), p.estadio(), p.ciudad()}));
    }
}
