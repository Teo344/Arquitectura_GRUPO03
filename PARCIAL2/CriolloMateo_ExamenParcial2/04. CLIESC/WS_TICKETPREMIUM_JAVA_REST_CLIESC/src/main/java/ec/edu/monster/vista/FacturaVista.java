package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Detalle de una factura como factura.jsp: boletos con su ocupante,
 * totales, código QR (de pago si está pendiente, con la cuenta de origen) y
 * la tabla de amortización si se pagó a crédito.
 *
 * @author Mateo Criollo
 */
public class FacturaVista extends JPanel {

    private final ClienteRESTTicketPremium rest;

    public FacturaVista(ClienteRESTTicketPremium rest, String numero) {
        super(new BorderLayout());
        this.rest = rest;
        setOpaque(false);
        cargar(numero);
    }

    private record Detalle(Factura factura, CreditoBanco credito, byte[] qr, List<CuentaBanco> cuentas) {
    }

    private void cargar(String numero) {
        Tarea.ejecutar(this, () -> {
            Factura f = rest.factura(numero);
            boolean pendiente = f.estado().equals("PENDIENTE") && !rest.getSesion().esAdmin();
            return new Detalle(f, f.creditoCodigo() == null ? null : rest.amortizacion(numero),
                    f.estado().equals("ANULADA") ? null : rest.qr(numero), pendiente ? rest.cuentas() : List.of());
        }, d -> {
            removeAll();
            add(Tema.pagina(contenido(d)));
            revalidate();
            repaint();
        });
    }

    private JPanel contenido(Detalle d) {
        Factura f = d.factura();
        JPanel encabezado = Tema.panel(new BorderLayout());
        encabezado.add(Tema.titulo("Factura", f.numero()), BorderLayout.WEST);
        encabezado.add(Tema.fila(FlowLayout.RIGHT, 0, Tema.etiquetaEstado(f.estado())), BorderLayout.EAST);

        // Tarjeta de la factura
        JPanel datos = Tema.tarjeta(null);
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        agregar(datos, new JLabel("<html><b>" + Tema.escapar(f.clienteNombre()) + "</b> · " + f.clienteCedula() + "</html>"));
        agregar(datos, Tema.tenue(Tema.mono(Formato.fecha(f.fecha()) + " · " + f.metodoPago()
                + (f.plazoMeses() == null ? "" : " a " + f.plazoMeses() + " meses"))));
        DefaultTableModel boletos = Tema.modelo("Partido", "Localidad", "Asiento", "Ocupante", "Precio");
        f.detalles().forEach(x -> boletos.addRow(new Object[]{x.partido(), x.localidad(), x.fila() + x.numero(),
            x.nombreOcupante(), Formato.dinero(x.precioUnitario())}));
        agregar(datos, Tema.tablaAjustada(new JTable(boletos), 1, 20));
        JPanel totales = Tema.panel(new GridLayout(0, 2));
        totales.setPreferredSize(new Dimension(380, 4 * 38));
        totales.setMaximumSize(new Dimension(380, 4 * 38));
        Tema.linea(totales, "Subtotal", Formato.dinero(f.subtotal()), false);
        Tema.linea(totales, "Descuento", "-" + Formato.dinero(f.descuento()), false);
        Tema.linea(totales, "IVA", Formato.dinero(f.iva()), false);
        Tema.linea(totales, "Total", Formato.dinero(f.total()), true);
        agregar(datos, Tema.fila(FlowLayout.RIGHT, 0, totales));

        JPanel columnas = Tema.panel(new BorderLayout(20, 0));
        columnas.add(datos, BorderLayout.CENTER);
        if (d.qr() != null) {
            JPanel derecha = Tema.panel(new BorderLayout());
            derecha.add(tarjetaQr(f, d), BorderLayout.NORTH);
            derecha.setPreferredSize(new Dimension(300, 10));
            columnas.add(derecha, BorderLayout.EAST);
        }

        if (d.credito() == null) {
            return Tema.columna(encabezado, columnas);
        }
        CreditoBanco c = d.credito();
        JPanel amortizacion = Tema.tarjeta(null);
        amortizacion.setLayout(new BoxLayout(amortizacion, BoxLayout.Y_AXIS));
        agregar(amortizacion, Tema.subtitulo("Tabla de amortización · crédito " + c.codigo()));
        agregar(amortizacion, Tema.tenue(Tema.texto("Monto " + Formato.dinero(c.monto()) + " · " + c.plazoMeses()
                + " meses · tasa " + c.tasaAnual() + " % anual · " + c.estado())));
        DefaultTableModel cuotas = Tema.modelo("# Cuota", "Valor cuota", "Interés pagado", "Capital pagado", "Saldo");
        c.cuotas().forEach(q -> cuotas.addRow(new Object[]{q.numero(), Formato.dinero(q.valorCuota()),
            Formato.dinero(q.interes()), Formato.dinero(q.capital()), Formato.dinero(q.saldo())}));
        agregar(amortizacion, Tema.tablaAjustada(new JTable(cuotas), 3, 18));
        return Tema.columna(encabezado, columnas, amortizacion);
    }

    /** section.tarjeta.qr */
    private JPanel tarjetaQr(Factura f, Detalle d) {
        JPanel t = Tema.tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("<html><div style='text-align:center;width:230px'>"
                + (f.estado().equals("PENDIENTE") ? "PAGUE CON ESTE CÓDIGO QR" : "CÓDIGO QR DEL BOLETO") + "</div></html>");
        titulo.setFont(Tema.H2);
        JLabel imagen = new FondoBlanco(new ImageIcon(new ImageIcon(d.qr()).getImage()
                .getScaledInstance(220, 220, Image.SCALE_SMOOTH)));
        imagen.getAccessibleContext().setAccessibleName("Código QR de la factura " + f.numero());
        centrar(t, titulo);
        t.add(javax.swing.Box.createVerticalStrut(12));
        centrar(t, imagen);
        if (!d.cuentas().isEmpty()) {
            JComboBox<String> cuentas = new JComboBox<>();
            d.cuentas().forEach(c -> cuentas.addItem(c.numero() + " · " + c.tipo() + " · " + Formato.dinero(c.saldo())));
            cuentas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            JLabel etiqueta = Tema.tenue(new JLabel("Cuenta de origen"));
            etiqueta.setFont(Tema.CHICA.deriveFont(13f));
            etiqueta.setLabelFor(cuentas);
            var pagar = Tema.boton("Confirmar pago", Tema.Estilo.ORO);
            pagar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            pagar.addActionListener(e -> {
                String cuenta = ((String) cuentas.getSelectedItem()).split(" ")[0];
                Tarea.ejecutar(this, () -> rest.pagarFacturaQr(f.numero(), cuenta), x -> cargar(f.numero()));
            });
            t.add(javax.swing.Box.createVerticalStrut(14));
            for (javax.swing.JComponent c : new javax.swing.JComponent[]{etiqueta, cuentas, pagar}) {
                c.setAlignmentX(CENTER_ALIGNMENT);
                t.add(c);
                t.add(javax.swing.Box.createVerticalStrut(8));
            }
        }
        return t;
    }

    private static void centrar(JPanel p, javax.swing.JComponent c) {
        c.setAlignmentX(CENTER_ALIGNMENT);
        if (c instanceof JLabel l) {
            l.setHorizontalAlignment(SwingConstants.CENTER);
        }
        p.add(c);
    }

    private static void agregar(JPanel p, javax.swing.JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (p.getComponentCount() > 0) {
            p.add(javax.swing.Box.createVerticalStrut(10));
        }
        p.add(c);
    }

    /** .qr img: fondo blanco redondeado alrededor del código. */
    private static final class FondoBlanco extends JLabel {

        FondoBlanco(ImageIcon icono) {
            super(icono);
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
