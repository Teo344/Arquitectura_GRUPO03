package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Mis compras (todas las facturas para un ADMIN) y el detalle de la elegida:
 * boletos con su ocupante, totales, código QR, tabla de amortización si es a
 * crédito y el pago con QR si está pendiente.
 *
 * @author Mateo Criollo
 */
public class ComprasVista extends JPanel {

    private final ClienteRESTTicketPremium rest;
    private final DefaultTableModel facturas = Tema.modelo("Número", "Fecha", "Cliente", "Pago", "Estado", "Total");
    private final DefaultTableModel detalles = Tema.modelo("Partido", "Localidad", "Asiento", "Ocupante", "Precio");
    private final DefaultTableModel cuotas = Tema.modelo("# Cuota", "Valor cuota", "Interés pagado", "Capital pagado",
            "Saldo");
    private final JTable tablaFacturas = new JTable(facturas);
    private final JLabel cabecera = new JLabel(" ");
    private final JLabel totales = new JLabel(" ");
    private final JLabel imagenQr = new JLabel("", SwingConstants.CENTER);
    private final JComboBox<String> cuentas = new JComboBox<>();
    private final JPanel pagoQr = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private String abierta;

    public ComprasVista(ClienteRESTTicketPremium rest) {
        super(new BorderLayout());
        this.rest = rest;
        var pagar = Tema.boton("Confirmar pago con QR", true);
        pagoQr.add(new JLabel("Cuenta de origen:"));
        pagoQr.add(cuentas);
        pagoQr.add(pagar);
        pagoQr.setVisible(false);

        JPanel textos = new JPanel(new GridLayout(0, 1));
        cabecera.setForeground(Tema.ORO);
        textos.add(cabecera);
        textos.add(totales);
        textos.add(pagoQr);
        JPanel tablas = new JPanel(new GridLayout(2, 1, 0, 8));
        tablas.add(Tema.tabla(new JTable(detalles)));
        tablas.add(Tema.tabla(new JTable(cuotas)));
        JPanel detalle = new JPanel(new BorderLayout(10, 8));
        detalle.add(textos, BorderLayout.NORTH);
        detalle.add(tablas, BorderLayout.CENTER);
        detalle.add(imagenQr, BorderLayout.EAST);

        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, Tema.tabla(tablaFacturas), detalle);
        division.setResizeWeight(0.35);
        add(Tema.seccion(rest.getSesion().esAdmin() ? "Facturas" : "Mis compras", division));

        tablaFacturas.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaFacturas.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                abrir((String) facturas.getValueAt(tablaFacturas.convertRowIndexToModel(fila), 0));
            }
        });
        pagar.addActionListener(e -> {
            String cuenta = (String) cuentas.getSelectedItem();
            String numero = abierta;
            if (cuenta != null) {
                Tarea.ejecutar(this, () -> rest.pagarFacturaQr(numero, cuenta.split(" ")[0]), f -> {
                    recargar();
                    abrir(numero);
                });
            }
        });
    }

    public void recargar() {
        Tarea.ejecutar(this, rest::facturas, lista -> {
            facturas.setRowCount(0);
            for (Factura f : lista) {
                facturas.addRow(new Object[]{f.numero(), Formato.fecha(f.fecha()), f.clienteNombre(), f.metodoPago(),
                    f.estado(), Formato.dinero(f.total())});
            }
        });
    }

    private record Detalle(Factura factura, CreditoBanco credito, byte[] qr, List<CuentaBanco> cuentas) {
    }

    public void abrir(String numero) {
        abierta = numero;
        Tarea.ejecutar(this, () -> {
            Factura f = rest.factura(numero);
            boolean pendiente = f.estado().equals("PENDIENTE") && !rest.getSesion().esAdmin();
            return new Detalle(f, f.creditoCodigo() == null ? null : rest.amortizacion(numero),
                    f.estado().equals("ANULADA") ? null : rest.qr(numero), pendiente ? rest.cuentas() : List.of());
        }, d -> mostrar(d));
    }

    private void mostrar(Detalle d) {
        Factura f = d.factura();
        cabecera.setText("Factura " + f.numero() + " · " + f.estado() + " · " + f.clienteNombre() + " · "
                + f.metodoPago() + (f.plazoMeses() == null ? "" : " a " + f.plazoMeses() + " meses"));
        totales.setText("Subtotal " + Formato.dinero(f.subtotal()) + "   Descuento -" + Formato.dinero(f.descuento())
                + "   IVA " + Formato.dinero(f.iva()) + "   TOTAL " + Formato.dinero(f.total()));
        detalles.setRowCount(0);
        f.detalles().forEach(x -> detalles.addRow(new Object[]{x.partido(), x.localidad(), x.fila() + x.numero(),
            x.nombreOcupante(), Formato.dinero(x.precioUnitario())}));
        cuotas.setRowCount(0);
        if (d.credito() != null) {
            d.credito().cuotas().forEach(q -> cuotas.addRow(new Object[]{q.numero(), Formato.dinero(q.valorCuota()),
                Formato.dinero(q.interes()), Formato.dinero(q.capital()), Formato.dinero(q.saldo())}));
        }
        imagenQr.setIcon(d.qr() == null ? null : new ImageIcon(new ImageIcon(d.qr()).getImage()
                .getScaledInstance(220, 220, java.awt.Image.SCALE_SMOOTH)));
        imagenQr.setText(d.qr() == null ? "" : null);
        imagenQr.setToolTipText(f.estado().equals("PENDIENTE") ? "QR de pago" : "QR del boleto");
        cuentas.removeAllItems();
        d.cuentas().forEach(c -> cuentas.addItem(c.numero() + " · " + c.tipo() + " · " + Formato.dinero(c.saldo())));
        pagoQr.setVisible(!d.cuentas().isEmpty());
    }
}
