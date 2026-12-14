package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.ReporteVentas;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Reporte "Resumen de Ventas de un Partido" (solo ADMIN), como reporte.jsp.
 *
 * @author Mateo Criollo
 */
public class ReporteVista extends JPanel {

    private final Navegacion nav;
    private final JPanel resultado = Tema.tarjeta(null);

    public ReporteVista(ClienteRESTTicketPremium rest, Navegacion nav) {
        super(new java.awt.BorderLayout());
        this.nav = nav;
        setOpaque(false);
        JLabel titulo = new JLabel("<html>RESUMEN DE <span style='color:#c9a74d'>VENTAS</span> DE UN PARTIDO</html>");
        titulo.setFont(Tema.H1);
        JComboBox<String> partidos = new JComboBox<>();
        partidos.setPreferredSize(new Dimension(380, 38));
        partidos.getAccessibleContext().setAccessibleName("Partido");
        var ver = Tema.boton("Ver reporte", Tema.Estilo.ORO);
        resultado.setLayout(new BoxLayout(resultado, BoxLayout.Y_AXIS));
        resultado.setVisible(false);
        add(Tema.pagina(Tema.columna(titulo, Tema.fila(FlowLayout.LEFT, 8, partidos, ver), resultado)));

        Tarea.ejecutar(this, rest::partidosDisponibles,
                lista -> lista.forEach(p -> partidos.addItem(p.codigo() + " · " + p.titulo())));
        ver.addActionListener(e -> {
            if (partidos.getSelectedItem() != null) {
                String codigo = ((String) partidos.getSelectedItem()).split(" ")[0];
                Tarea.ejecutar(this, () -> rest.reporteVentas(codigo), this::mostrar);
            }
        });
    }

    private void mostrar(ReporteVentas r) {
        DefaultTableModel modelo = Tema.modelo("Localidad", "Boletos vendidos", "Total recaudado");
        r.localidades().forEach(l -> modelo.addRow(new Object[]{l.localidad(), l.vendidos(),
            Formato.dinero(l.totalRecaudado())}));
        modelo.addRow(new Object[]{"Total", r.totalVendidos(), Formato.dinero(r.totalRecaudado())});
        JTable tabla = new JTable(modelo);
        var tablaVisual = Tema.tablaAjustada(tabla, 2, 12);
        // tr.total: última fila en oro y negrita
        var normal = tabla.getDefaultRenderer(Object.class);
        tabla.setDefaultRenderer(Object.class, (t, v, sel, foco, f, c) -> {
            Component comp = normal.getTableCellRendererComponent(t, v, sel, foco, f, c);
            if (f == t.getRowCount() - 1) {
                comp.setForeground(Tema.ORO);
                comp.setFont(Tema.NORMAL.deriveFont(Font.BOLD, 16f));
            } else {
                comp.setFont(Tema.NORMAL);
            }
            return comp;
        });

        JLabel partido = Tema.subtitulo(r.partido());
        JLabel lugar = Tema.tenue(Tema.mono(r.estadio() + " · " + Formato.fecha(r.fechaHora())));
        var mapa = Tema.boton("Ver mapa del estadio", Tema.Estilo.CONTORNO);
        mapa.addActionListener(e -> nav.asientos(r.partidoCodigo()));

        resultado.removeAll();
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{partido, lugar, tablaVisual,
            Tema.fila(FlowLayout.LEFT, 0, mapa)}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            resultado.add(c);
            resultado.add(javax.swing.Box.createVerticalStrut(10));
        }
        resultado.setVisible(true);
        resultado.revalidate();
        resultado.repaint();
    }
}
