package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.modelo.ItemCompra;
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Carrito y pago como carrito.jsp: asientos reservados con su ocupante y la
 * cuenta atrás, forma de pago, plazo del crédito, moneda y el resumen con
 * IVA, la evaluación del banco y el total en otra moneda (mashup).
 *
 * @author Mateo Criollo
 */
public class CarritoVista extends JPanel {

    private static final int OCUPANTE = 4;
    private static final int VENCE = 5;
    private static final int QUITAR = 6;

    private final ClienteRESTTicketPremium rest;
    private final Navegacion nav;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Partido", "Localidad", "Asiento", "Ocupante", "Vence en", ""}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return columna == OCUPANTE;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final List<Long> segundos = new ArrayList<>();
    private final JRadioButton efectivo = radio("<html>Efectivo <span style='color:#9fb0cc'>(12 % de descuento)</span></html>");
    private final JRadioButton credito = radio("Crédito del banco");
    private final JRadioButton qr = radio("Código QR");
    private final JComboBox<String> plazo = new JComboBox<>();
    private final JComboBox<String> moneda = new JComboBox<>(new String[]{"Solo USD", "MXN", "CAD", "EUR"});
    private final JPanel resumen = Tema.tarjeta(new BorderLayout(0, 12));
    private final CardLayout cartas = new CardLayout();
    private final JPanel estados = Tema.panel(cartas);

    public CarritoVista(ClienteRESTTicketPremium rest, Navegacion nav) {
        super(new BorderLayout());
        this.rest = rest;
        this.nav = nav;
        setOpaque(false);
        for (int m = 3; m <= 18; m++) {
            plazo.addItem(m + " meses");
        }
        efectivo.setSelected(true);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(efectivo);
        grupo.add(credito);
        grupo.add(qr);

        JLabel titulo = Tema.tituloOro("Carrito");
        titulo.setIcon(new AsientosVista.IconoCarrito());
        titulo.setIconTextGap(12);

        // Vacío
        JPanel vacio = Tema.tarjeta(new GridLayout(2, 1, 0, 10));
        JLabel textoVacio = Tema.tenue(Tema.texto("Su carrito está vacío."));
        textoVacio.setHorizontalAlignment(SwingConstants.CENTER);
        var verPartidos = Tema.boton("Ver partidos", Tema.Estilo.ORO);
        verPartidos.addActionListener(e -> nav.ir("partidos"));
        vacio.add(textoVacio);
        vacio.add(Tema.fila(FlowLayout.CENTER, 0, verPartidos));

        // Asientos reservados
        tabla.removeColumn(tabla.getColumnModel().getColumn(0)); // el código va oculto
        JPanel reservados = Tema.tarjeta(new BorderLayout(0, 10));
        reservados.add(Tema.subtitulo("Asientos reservados"), BorderLayout.NORTH);
        reservados.add(Tema.tablaAjustada(tabla, 1, 12), BorderLayout.CENTER);
        configurarTabla();

        // Forma de pago
        JPanel metodos = Tema.panel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        metodos.add(efectivo);
        metodos.add(credito);
        metodos.add(qr);
        JPanel campos = Tema.panel(new GridLayout(1, 2, 16, 0));
        campos.add(campo("Plazo (solo crédito)", plazo));
        campos.add(campo("Ver total en", moneda));
        var calcular = Tema.boton("Calcular total", Tema.Estilo.CONTORNO);
        var pagar = Tema.boton("Pagar", Tema.Estilo.ORO);
        calcular.addActionListener(e -> calcular());
        pagar.addActionListener(e -> pagar());
        JPanel pago = Tema.tarjeta(null);
        pago.setLayout(new BoxLayout(pago, BoxLayout.Y_AXIS));
        for (Component c : new Component[]{Tema.subtitulo("Forma de pago"), metodos,
            Tema.fila(FlowLayout.LEFT, 0, campos), Tema.fila(FlowLayout.LEFT, 10, calcular, pagar)}) {
            ((javax.swing.JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
            pago.add(c);
            pago.add(javax.swing.Box.createVerticalStrut(12));
        }

        resumen.setVisible(false);
        estados.add(vacio, "vacio");
        estados.add(Tema.columna(reservados, pago, resumen), "lleno");
        add(Tema.pagina(Tema.columna(titulo, estados)));

        // Cuenta atrás de las reservas, como el JS del web
        new Timer(1000, e -> {
            for (int i = 0; i < segundos.size(); i++) {
                long s = Math.max(0, segundos.get(i) - 1);
                segundos.set(i, s);
                modelo.setValueAt(Formato.minutos(s), i, VENCE);
            }
        }).start();
    }

    private void configurarTabla() {
        var columnas = tabla.getColumnModel();
        JTextField editor = new JTextField();
        editor.setBorder(BorderFactory.createCompoundBorder(new Tema.Redondeado(Tema.ORO_CLARO, 2, 6),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        columnas.getColumn(OCUPANTE - 1).setCellEditor(new javax.swing.DefaultCellEditor(editor));
        columnas.getColumn(OCUPANTE - 1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                boolean vacio = v == null || v.toString().isBlank();
                super.getTableCellRendererComponent(t, vacio ? "El comprador" : v, sel, false, f, c);
                setForeground(vacio ? Tema.TENUE : Tema.TEXTO);
                setBackground(Tema.FONDO);
                setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(4, 4, 4, 4, Tema.TARJETA),
                        BorderFactory.createCompoundBorder(new Tema.Redondeado(Tema.BORDE, 1, 6),
                                BorderFactory.createEmptyBorder(0, 8, 0, 8))));
                return this;
            }
        });
        columnas.getColumn(VENCE - 1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                super.getTableCellRendererComponent(t, v, false, false, f, c);
                setFont(Tema.MONO);
                setForeground(Tema.TEXTO);
                setBackground(Tema.TARJETA);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        columnas.getColumn(QUITAR - 1).setCellRenderer((t, v, sel, foco, f, c) -> new BotonQuitar());
        columnas.getColumn(QUITAR - 1).setMaxWidth(100);
        columnas.getColumn(QUITAR - 1).setMinWidth(100);
        columnas.getColumn(VENCE - 1).setMaxWidth(110);
        columnas.getColumn(OCUPANTE - 1).setPreferredWidth(220);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                if (fila >= 0 && tabla.columnAtPoint(e.getPoint()) == QUITAR - 1) {
                    quitar((String) modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0));
                }
            }
        });
        tabla.getAccessibleContext().setAccessibleDescription(
                "Escriba el ocupante en su columna; haga clic en Quitar para liberar un asiento.");
    }

    /** .boton.peligro.chico dentro de la tabla. */
    private static final class BotonQuitar extends JLabel {

        BotonQuitar() {
            super("QUITAR", SwingConstants.CENTER);
            setFont(Tema.BOTON.deriveFont(12f));
            setForeground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.TARJETA);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Tema.ERROR);
            g2.fillRoundRect(8, 6, getWidth() - 16, getHeight() - 12, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static JRadioButton radio(String texto) {
        JRadioButton r = new JRadioButton(texto);
        r.setOpaque(false);
        r.setForeground(Tema.TEXTO);
        return r;
    }

    /** label del web: texto tenue chico arriba y el control debajo. */
    private static JPanel campo(String texto, JComboBox<String> combo) {
        JPanel p = Tema.panel(new BorderLayout(0, 4));
        JLabel l = Tema.tenue(new JLabel(texto));
        l.setFont(Tema.CHICA.deriveFont(13f));
        l.setLabelFor(combo);
        combo.setPreferredSize(new java.awt.Dimension(240, 36));
        p.add(l, BorderLayout.NORTH);
        p.add(combo, BorderLayout.CENTER);
        return p;
    }

    public void recargar() {
        Tarea.ejecutar(this, rest::reservas, lista -> {
            modelo.setRowCount(0);
            segundos.clear();
            for (Reserva r : lista) {
                modelo.addRow(new Object[]{r.asientoCodigo(), r.partido(), r.localidad(), r.fila() + r.numero(), "",
                    Formato.minutos(r.segundosRestantes()), ""});
                segundos.add(r.segundosRestantes());
            }
            resumen.setVisible(false);
            cartas.show(estados, lista.isEmpty() ? "vacio" : "lleno");
        });
    }

    private void quitar(String codigo) {
        Tarea.ejecutar(this, () -> {
            rest.liberar(codigo);
            return null;
        }, r -> recargar());
    }

    private String metodo() {
        return efectivo.isSelected() ? "EFECTIVO" : credito.isSelected() ? "CREDITO" : "QR";
    }

    private Integer plazoMeses() {
        return credito.isSelected() ? plazo.getSelectedIndex() + 3 : null;
    }

    private List<ItemCompra> items() {
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing();
        }
        List<ItemCompra> items = new ArrayList<>();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            items.add(new ItemCompra((String) modelo.getValueAt(i, 0), String.valueOf(modelo.getValueAt(i, OCUPANTE)).trim()));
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
        }, this::mostrarResumen);
    }

    /** Tarjeta "Resumen": tabla .totales a la derecha y la evaluación del banco. */
    private void mostrarResumen(Calculo r) {
        Cotizacion c = r.cotizacion();
        resumen.removeAll();
        resumen.add(Tema.subtitulo("Resumen (" + c.metodoPago() + ")"), BorderLayout.NORTH);
        JPanel totales = Tema.panel(new GridLayout(0, 2, 0, 0));
        totales.setPreferredSize(new java.awt.Dimension(380, (r.conversion() == null ? 4 : 5) * 38));
        Tema.linea(totales, "Subtotal", Formato.dinero(c.subtotal()), false);
        Tema.linea(totales, "Descuento", "-" + Formato.dinero(c.descuento()), false);
        Tema.linea(totales, "IVA 15 %", Formato.dinero(c.iva()), false);
        Tema.linea(totales, "Total", Formato.dinero(c.total()), true);
        if (r.conversion() != null) {
            Conversion cv = r.conversion();
            Tema.linea(totales, "Equivale a", "<html><div style='text-align:right'>" + cv.convertido() + " " + cv.a()
                    + "<br><span style='color:#9fb0cc;font-size:9px'>tasa " + cv.tasa() + " del " + cv.fechaTasa()
                    + " (Frankfurter)</span></div></html>", false);
        }
        resumen.add(Tema.fila(FlowLayout.RIGHT, 0, totales), BorderLayout.CENTER);
        EvaluacionBanco ev = r.evaluacion();
        if (ev != null) {
            StringBuilder html = new StringBuilder("<html><b>").append(ev.sujetoCredito() ? "Es sujeto de crédito"
                    : "No es sujeto de crédito").append("</b>");
            if (ev.sujetoCredito()) {
                html.append(" · monto máximo ").append(Formato.dinero(ev.montoMaximo()));
            }
            html.append("<ul style='margin-left:14px'>");
            ev.motivos().forEach(m -> html.append("<li>").append(Tema.escapar(m)).append("</li>"));
            html.append("</ul></html>");
            resumen.add(new Aviso(html.toString(), ev.sujetoCredito()), BorderLayout.SOUTH);
        }
        resumen.setVisible(true);
        resumen.revalidate();
        resumen.repaint();
    }

    /** .evaluacion.exito / .evaluacion.error */
    static final class Aviso extends JLabel {

        private final boolean exito;

        Aviso(String html, boolean exito) {
            super(html);
            this.exito = exito;
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = exito ? Tema.EXITO : Tema.ERROR;
            g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 64));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.setColor(base);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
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
            nav.factura(f.numero());
        });
    }
}
