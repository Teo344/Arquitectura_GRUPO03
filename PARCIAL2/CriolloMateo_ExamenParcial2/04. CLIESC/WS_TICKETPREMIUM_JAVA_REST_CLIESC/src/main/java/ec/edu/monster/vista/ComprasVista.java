package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Mis compras (todas las facturas para un ADMIN) en tarjetas, como
 * compras.jsp; al hacer clic se abre el detalle de la factura.
 *
 * @author Mateo Criollo
 */
public class ComprasVista extends JPanel {

    private final ClienteRESTTicketPremium rest;
    private final Navegacion nav;
    private final JPanel rejilla = Tema.panel(new GridLayout(0, 4, 18, 18));

    public ComprasVista(ClienteRESTTicketPremium rest, Navegacion nav) {
        super(new BorderLayout());
        this.rest = rest;
        this.nav = nav;
        setOpaque(false);
        JLabel titulo = Tema.tituloOro(rest.getSesion().esAdmin() ? "Facturas" : "Mis compras");
        add(Tema.pagina(Tema.columna(titulo, rejilla)));
    }

    public void recargar() {
        boolean admin = rest.getSesion().esAdmin();
        Tarea.ejecutar(this, rest::facturas, lista -> {
            rejilla.removeAll();
            lista.forEach(f -> rejilla.add(tarjeta(f, admin)));
            if (lista.isEmpty()) {
                rejilla.add(Tema.tenue(Tema.texto("Aún no hay compras.")));
            }
            rejilla.revalidate();
            rejilla.repaint();
        });
    }

    /** a.tarjeta.compra: franja oro (roja si está anulada), número, fecha, forma de pago y total. */
    private JPanel tarjeta(Factura f, boolean admin) {
        boolean anulada = f.estado().equals("ANULADA");
        JPanel t = Tema.tarjeta(null, anulada ? Tema.ERROR : Tema.ORO);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        agregar(t, Tema.etiqueta("#" + f.numero()));
        if (admin) {
            JLabel cliente = new JLabel(f.clienteNombre());
            cliente.setFont(Tema.H3);
            agregar(t, cliente);
        }
        agregar(t, Tema.tenue(Tema.mono(Formato.fecha(f.fecha()))));
        JPanel pie = Tema.panel(new BorderLayout());
        JLabel estado = Tema.texto(f.metodoPago() + " · " + f.estado());
        JLabel total = new JLabel(Formato.dinero(f.total()));
        total.setFont(Tema.MONO.deriveFont(java.awt.Font.BOLD, 21f));
        total.setForeground(Tema.ORO);
        pie.add(estado, BorderLayout.WEST);
        pie.add(total, BorderLayout.EAST);
        agregar(t, pie);
        if (anulada) {
            for (Component c : t.getComponents()) {
                c.setForeground(Tema.TENUE);
            }
        }

        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        t.setFocusable(true);
        t.setToolTipText("Ver factura " + f.numero());
        t.getAccessibleContext().setAccessibleName("Factura " + f.numero() + ", " + f.estado() + ", "
                + Formato.dinero(f.total()));
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                nav.factura(f.numero());
            }
        });
        t.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "abrir");
        t.getActionMap().put("abrir", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                nav.factura(f.numero());
            }
        });
        return t;
    }

    private static void agregar(JPanel t, JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (t.getComponentCount() > 0) {
            t.add(javax.swing.Box.createVerticalStrut(10));
        }
        t.add(c);
    }
}
