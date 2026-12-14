package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.modelo.ItemCompra;
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Carrito y pago: ocupante por asiento (columna editable), forma de pago,
 * plazo del crédito, cotización con IVA, evaluación del banco y el total en
 * otra moneda (mashup).
 *
 * @author Mateo Criollo
 */
public class CarritoVista extends JPanel {

    private final ClienteRESTTicketPremium rest;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Asiento", "Partido", "Localidad", "Fila", "Vence en", "Ocupante (vacío = usted)"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return columna == 5;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JRadioButton efectivo = new JRadioButton("Efectivo (12 % de descuento)", true);
    private final JRadioButton credito = new JRadioButton("Crédito del banco");
    private final JRadioButton qr = new JRadioButton("Código QR");
    private final JSpinner plazo = new JSpinner(new SpinnerNumberModel(6, 3, 18, 1));
    private final JComboBox<String> moneda = new JComboBox<>(new String[]{"Solo USD", "MXN", "CAD", "EUR"});
    private final JTextArea resumen = new JTextArea(9, 40);
    private Consumer<String> alComprar = n -> {
    };

    public CarritoVista(ClienteRESTTicketPremium rest) {
        super(new BorderLayout());
        this.rest = rest;
        tabla.removeColumn(tabla.getColumnModel().getColumn(0)); // el código va oculto
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(efectivo);
        grupo.add(credito);
        grupo.add(qr);

        var quitar = Tema.boton("Quitar asiento", false);
        var calcular = Tema.boton("Calcular total", false);
        var pagar = Tema.boton("Pagar", true);
        JPanel formas = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        formas.add(efectivo);
        formas.add(credito);
        formas.add(qr);
        formas.add(new JLabel("Plazo (meses):"));
        formas.add(plazo);
        formas.add(new JLabel("Ver total en:"));
        formas.add(moneda);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        botones.add(quitar);
        botones.add(calcular);
        botones.add(pagar);
        resumen.setEditable(false);
        resumen.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 14));
        resumen.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JPanel pago = new JPanel(new BorderLayout(0, 6));
        pago.add(formas, BorderLayout.NORTH);
        pago.add(botones, BorderLayout.CENTER);
        pago.add(resumen, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.add(Tema.tabla(tabla), BorderLayout.CENTER);
        centro.add(pago, BorderLayout.SOUTH);
        add(Tema.seccion("Carrito", centro));

        quitar.addActionListener(e -> quitar());
        calcular.addActionListener(e -> calcular());
        pagar.addActionListener(e -> pagar());
    }

    public void alComprar(Consumer<String> accion) {
        alComprar = accion;
    }

    public void recargar() {
        Tarea.ejecutar(this, rest::reservas, lista -> {
            modelo.setRowCount(0);
            for (Reserva r : lista) {
                modelo.addRow(new Object[]{r.asientoCodigo(), r.partido(), r.localidad(), r.fila() + r.numero(),
                    Formato.minutos(r.segundosRestantes()), ""});
            }
            resumen.setText(lista.isEmpty() ? "Su carrito está vacío." : "");
        });
    }

    private void quitar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Elija un asiento del carrito.");
            return;
        }
        String codigo = (String) modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0);
        Tarea.ejecutar(this, () -> {
            rest.liberar(codigo);
            return null;
        }, r -> recargar());
    }

    private String metodo() {
        return efectivo.isSelected() ? "EFECTIVO" : credito.isSelected() ? "CREDITO" : "QR";
    }

    private Integer plazoMeses() {
        return credito.isSelected() ? (Integer) plazo.getValue() : null;
    }

    private List<ItemCompra> items() {
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing();
        }
        List<ItemCompra> items = new ArrayList<>();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            items.add(new ItemCompra((String) modelo.getValueAt(i, 0), String.valueOf(modelo.getValueAt(i, 5)).trim()));
        }
        return items;
    }

    private record Calculo(Cotizacion cotizacion, EvaluacionBanco evaluacion, Conversion conversion) {
    }

    private void calcular() {
        List<ItemCompra> items = items();
        if (items.isEmpty()) {
            return;
        }
        String metodo = metodo();
        Integer meses = plazoMeses();
        String a = moneda.getSelectedIndex() == 0 ? null : (String) moneda.getSelectedItem();
        Tarea.ejecutar(this, () -> {
            Cotizacion c = rest.cotizar(metodo, meses, items);
            return new Calculo(c, metodo.equals("CREDITO") ? rest.evaluacionCredito() : null,
                    a == null ? null : rest.convertir(c.total(), a));
        }, r -> {
            Cotizacion c = r.cotizacion();
            StringBuilder sb = new StringBuilder("Resumen (" + c.metodoPago() + ")\n");
            sb.append(String.format("  Subtotal   %12s%n  Descuento  %12s%n  IVA 15 %%   %12s%n  TOTAL      %12s%n",
                    Formato.dinero(c.subtotal()), "-" + Formato.dinero(c.descuento()), Formato.dinero(c.iva()),
                    Formato.dinero(c.total())));
            if (r.conversion() != null) {
                sb.append(String.format("  Equivale a %s %s (tasa %s del %s, Frankfurter)%n", r.conversion().convertido(),
                        r.conversion().a(), r.conversion().tasa(), r.conversion().fechaTasa()));
            }
            EvaluacionBanco ev = r.evaluacion();
            if (ev != null) {
                sb.append(ev.sujetoCredito() ? "  Es sujeto de crédito · monto máximo " + Formato.dinero(ev.montoMaximo())
                        : "  No es sujeto de crédito: " + String.join("; ", ev.motivos()));
            }
            resumen.setText(sb.toString());
        });
    }

    private void pagar() {
        List<ItemCompra> items = items();
        if (items.isEmpty()) {
            return;
        }
        String metodo = metodo();
        if (JOptionPane.showConfirmDialog(this, "¿Confirmar la compra de " + items.size() + " boleto(s) con " + metodo
                + "?", "Pagar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        Integer meses = plazoMeses();
        Tarea.ejecutar(this, () -> rest.facturar(metodo, meses, items), f -> {
            recargar();
            JOptionPane.showMessageDialog(this, "Factura " + f.numero() + " · " + f.estado() + " · "
                    + Formato.dinero(f.total()) + (f.estado().equals("PENDIENTE") ? "\nPague con el código QR." : ""));
            alComprar.accept(f.numero());
        });
    }
}
