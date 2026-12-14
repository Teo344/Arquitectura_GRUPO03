package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Reporte "Resumen de Ventas de un Partido" (solo ADMIN).
 *
 * @author Mateo Criollo
 */
public class ReporteVista extends JPanel {

    public ReporteVista(ClienteRESTTicketPremium rest) {
        super(new BorderLayout());
        DefaultTableModel modelo = Tema.modelo("Localidad", "Boletos vendidos", "Total recaudado");
        JComboBox<String> partidos = new JComboBox<>();
        JLabel titulo = new JLabel(" ");
        titulo.setForeground(Tema.ORO);
        var ver = Tema.boton("Ver reporte", true);
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(partidos);
        arriba.add(ver);
        arriba.add(titulo);
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.add(arriba, BorderLayout.NORTH);
        centro.add(Tema.tabla(new JTable(modelo)), BorderLayout.CENTER);
        add(Tema.seccion("Resumen de ventas de un partido", centro));

        Tarea.ejecutar(this, rest::partidosDisponibles,
                lista -> lista.forEach(p -> partidos.addItem(p.codigo() + " · " + p.titulo())));
        ver.addActionListener(e -> {
            if (partidos.getSelectedItem() == null) {
                return;
            }
            String codigo = ((String) partidos.getSelectedItem()).split(" ")[0];
            Tarea.ejecutar(this, () -> rest.reporteVentas(codigo), r -> {
                titulo.setText(r.partido() + " · " + r.estadio() + " · " + Formato.fecha(r.fechaHora()));
                modelo.setRowCount(0);
                r.localidades().forEach(l -> modelo.addRow(new Object[]{l.localidad(), l.vendidos(),
                    Formato.dinero(l.totalRecaudado())}));
                modelo.addRow(new Object[]{"TOTAL", r.totalVendidos(), Formato.dinero(r.totalRecaudado())});
            });
        });
    }
}
