package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.CuotaModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.modelo.SectorModelo;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.event.HierarchyEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Componentes de TicketPremium, los mismos del cliente web: pasos de la compra, plano del estadio con la cancha al
 * centro, asientos de colores (libre, en mi carrito, reservado, vendido) y tablas.
 *
 * @author Antonio Revilla
 */
public final class ComponentesTicket {

    private static final Cursor MANO = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
    private static final Color VENDIDO = new Color(0xF6D2CD);
    private static final Color VENDIDO_BORDE = new Color(0xEFB3AB);
    private static final Color OCUPADO = new Color(0xE2E8E5);
    private static final Color OCUPADO_BORDE = new Color(0xCBD5D0);
    private static final List<String> ALREDEDOR = List.of("GENERAL_NORTE", "PALCO_NORTE", "TRIBUNA", "PALCO_SUR",
            "GENERAL_SUR");

    private ComponentesTicket() {
    }

    // ================================================================ Pasos de la compra

    /** 1 Partido · 2 Asientos · 3 Carrito · 4 Pago: el actual con número relleno y negrita. */
    public static Caja pasos(int actual) {
        Caja barra = new Caja(BLANCO, DIVISOR, 26, 0, 0, 6);
        JPanel fila = new JPanel(new java.awt.GridLayout(1, 4, XS, 0));
        fila.setOpaque(false);
        String[] nombres = {"Partido", "Asientos", "Carrito", "Pago"};
        for (int i = 1; i <= nombres.length; i++) {
            boolean esActual = i == actual;
            Caja paso = new Caja(esActual ? VERDE_PASTEL : null, null, 20, 0, 0, XS);
            JPanel contenido = new JPanel(new FlowLayout(FlowLayout.CENTER, XS, 0));
            contenido.setOpaque(false);
            contenido.add(new NumeroPaso(i < actual ? "✓" : String.valueOf(i), esActual, i < actual));
            contenido.add(Componentes.etiqueta(nombres[i - 1], esActual ? CUERPO_GRANDE_NEGRITA : CUERPO,
                    esActual ? BOSQUE : TEXTO_SECUNDARIO));
            paso.agregar(contenido);
            fila.add(paso);
        }
        barra.agregar(fila);
        return barra;
    }

    private static final class NumeroPaso extends JComponent {

        private final String texto;
        private final boolean actual;
        private final boolean hecho;

        NumeroPaso(String texto, boolean actual, boolean hecho) {
            this.texto = texto;
            this.actual = actual;
            this.hecho = hecho;
            setPreferredSize(new Dimension(26, 26));
            setFont(BOTON_NEGRITA.deriveFont(13f));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Componentes.suave(graphics);
            Ellipse2D circulo = new Ellipse2D.Float(1, 1, 24, 24);
            g.setColor(actual ? VERDE_ACCION : hecho ? EXITO_FONDO : BLANCO);
            g.fill(circulo);
            g.setColor(actual ? VERDE_ACCION : hecho ? VERDE_MARCA : BORDE_CAMPO);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(circulo);
            g.setColor(actual ? BLANCO : hecho ? EXITO_TEXTO : TEXTO_SECUNDARIO);
            int ancho = g.getFontMetrics().stringWidth(texto);
            g.drawString(texto, 13 - ancho / 2f, 18);
            g.dispose();
        }
    }

    // ================================================================ Plano del estadio

    /**
     * Plantilla del estadio: generales en los extremos, palcos junto a la cancha y la tribuna al costado. En compra
     * los libres y los míos responden al clic; en administración (admin) responden los vendidos.
     */
    public static JComponent plano(PlanoModelo plano, Map<String, LocalidadModelo> precios, boolean admin,
            String elegido, Consumer<AsientoModelo> alTocar) {
        Caja estadio = new Caja(VERDE_SUAVE, BORDE_SUAVE, 36, 0, 0, L);
        agregarSector(estadio, plano.sector("GENERAL_NORTE"), precios, admin, elegido, alTocar, 0);
        agregarSector(estadio, plano.sector("PALCO_NORTE"), precios, admin, elegido, alTocar, M);

        JPanel centro = new JPanel(new BorderLayout(M, 0));
        centro.setOpaque(false);
        centro.add(new Cancha(), BorderLayout.CENTER);
        SectorModelo tribuna = plano.sector("TRIBUNA");
        if (tribuna != null) {
            centro.add(Componentes.enCentro(sector(tribuna, precios, admin, elegido, alTocar)), BorderLayout.EAST);
        }
        estadio.agregar(centro, M);

        agregarSector(estadio, plano.sector("PALCO_SUR"), precios, admin, elegido, alTocar, M);
        agregarSector(estadio, plano.sector("GENERAL_SUR"), precios, admin, elegido, alTocar, M);
        for (SectorModelo otro : plano.getSectores()) {
            if (!ALREDEDOR.contains(otro.getCodigoFifa())) {
                agregarSector(estadio, otro, precios, admin, elegido, alTocar, M);
            }
        }

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.CENTER, M, 0));
        leyenda.setOpaque(false);
        leyenda.add(itemLeyenda(new BotonAsiento(null, Estado.LIBRE, false), "Libre"));
        if (!admin) {
            leyenda.add(itemLeyenda(new BotonAsiento(null, Estado.MIO, false), "En mi carrito"));
        }
        leyenda.add(itemLeyenda(new BotonAsiento(null, Estado.OCUPADO, false), "Reservado"));
        leyenda.add(itemLeyenda(new BotonAsiento(null, Estado.VENDIDO, false), "Vendido"));
        estadio.agregar(leyenda, M);
        return estadio;
    }

    private static void agregarSector(Caja estadio, SectorModelo sector, Map<String, LocalidadModelo> precios,
            boolean admin, String elegido, Consumer<AsientoModelo> alTocar, int espacio) {
        if (sector != null) {
            estadio.agregarCentrado(sector(sector, precios, admin, elegido, alTocar), espacio);
        }
    }

    private static Caja sector(SectorModelo sector, Map<String, LocalidadModelo> precios, boolean admin,
            String elegido, Consumer<AsientoModelo> alTocar) {
        Caja caja = new Caja(BLANCO, DIVISOR, 22, 0, 0, S);
        JPanel cabecera = new JPanel(new BorderLayout(S, 0));
        cabecera.setOpaque(false);
        cabecera.add(Componentes.etiqueta(sector.getNombre(), CUERPO_GRANDE_NEGRITA.deriveFont(14f), TEXTO),
                BorderLayout.WEST);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, XXS, 0));
        chips.setOpaque(false);
        LocalidadModelo oficial = precios == null ? null : precios.get(sector.getCodigoFifa());
        if (oficial != null) {
            chips.add(Componentes.chip(Formato.importe(oficial.getPrecio()), DURAZNO, DURAZNO_TEXTO));
        }
        chips.add(admin ? Componentes.chip(sector.getVendidos() + " vendidos", ERROR_FONDO, ERROR_TEXTO)
                : Componentes.chip(sector.getLibres() + " libres", VERDE_SUAVE, VERDE_HOVER));
        cabecera.add(chips, BorderLayout.EAST);
        caja.agregar(cabecera);

        for (List<AsientoModelo> fila : sector.getFilas()) {
            JPanel linea = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            linea.setOpaque(false);
            JLabel letra = Componentes.etiqueta(fila.get(0).getFila(), LEYENDA, PLACEHOLDER);
            letra.setPreferredSize(new Dimension(16, 26));
            letra.setHorizontalAlignment(SwingConstants.CENTER);
            linea.add(letra);
            for (AsientoModelo asiento : fila) {
                Estado estado = asiento.isVendido() ? Estado.VENDIDO
                        : asiento.isReservadoPorMi() ? Estado.MIO
                        : asiento.isLibre() ? Estado.LIBRE : Estado.OCUPADO;
                boolean activo = admin ? estado == Estado.VENDIDO : estado == Estado.LIBRE || estado == Estado.MIO;
                BotonAsiento boton = new BotonAsiento(asiento, estado, asiento.getCodigo().equals(elegido));
                StringBuilder tooltip = new StringBuilder("Fila ").append(asiento.getFila())
                        .append(", asiento ").append(asiento.getNumero())
                        .append(" · ").append(asiento.getLocalidad())
                        .append(" · ").append(estado.texto);
                if (oficial != null && estado == Estado.LIBRE) {
                    tooltip.append(" ").append(Formato.importe(oficial.getPrecio()));
                }
                if (estado == Estado.VENDIDO && asiento.getNumFactura() != null && !asiento.getNumFactura().isBlank()) {
                    tooltip.append(" · ").append(asiento.getNumFactura());
                    if (asiento.getCliente() != null && !asiento.getCliente().isBlank()) {
                        tooltip.append(" · ").append(asiento.getCliente());
                    }
                    if (asiento.getAsistente() != null && !asiento.getAsistente().isBlank()) {
                        tooltip.append(" · ocupa ").append(asiento.getAsistente());
                    }
                }
                boton.setToolTipText(tooltip.toString());
                boton.setEnabled(activo);
                if (activo) {
                    boton.addActionListener(e -> alTocar.accept(asiento));
                }
                linea.add(boton);
            }
            caja.agregar(linea, 5);
        }
        return caja;
    }

    /** Lista de ocupantes de los asientos vendidos de un partido (solo administrador). */
    public static Caja tablaOcupantes(PlanoModelo plano, Consumer<AsientoModelo> alElegir) {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.sobretitulo("Solo administrador"));
        tarjeta.agregar(Componentes.etiqueta("¿Quién está sentado en cada asiento vendido?", TITULO, TEXTO), XXS);
        List<AsientoModelo> vendidos = plano.getAsientosVendidos();
        if (vendidos.isEmpty()) {
            tarjeta.agregar(new Componentes.Texto("Todavía no hay asientos vendidos en este partido.", CUERPO,
                    TEXTO_SECUNDARIO), XS);
            return tarjeta;
        }
        List<Object[]> filas = new ArrayList<>();
        for (AsientoModelo a : vendidos) {
            filas.add(new Object[]{
                Componentes.valorO(a.getLocalidad()),
                a.getEtiqueta(),
                Componentes.valorO(a.getNumFactura()),
                persona(a.getCliente(), a.getCedulaCliente()),
                persona(a.getAsistente(), a.getCedulaAsistente())
            });
        }
        tarjeta.agregar(tabla(new String[]{"Localidad", "Asiento", "Factura", "Cliente", "Ocupante"}, filas, null,
                alElegir == null ? null : idx -> alElegir.accept(vendidos.get(idx))), M);
        if (alElegir != null) {
            tarjeta.agregar(new Componentes.Texto("Toca una fila para abrir su factura.", LEYENDA, TEXTO_SECUNDARIO),
                    XS);
        }
        return tarjeta;
    }

    private static String persona(String nombre, String cedula) {
        boolean tieneNombre = nombre != null && !nombre.isBlank();
        boolean tieneCedula = cedula != null && !cedula.isBlank();
        if (tieneNombre && tieneCedula) {
            return nombre + " · " + cedula;
        }
        if (tieneNombre) {
            return nombre;
        }
        return tieneCedula ? cedula : "-";
    }

    private static JPanel itemLeyenda(BotonAsiento muestra, String texto) {
        muestra.setPreferredSize(new Dimension(18, 18));
        muestra.setEnabled(false);
        return Componentes.fila(6, muestra, Componentes.etiqueta(texto, CUERPO, TEXTO_SECUNDARIO));
    }

    enum Estado {
        LIBRE("Libre"), MIO("En tu carrito (toca para quitarlo)"), OCUPADO("Reservado"), VENDIDO("Vendido");

        private final String texto;

        Estado(String texto) {
            this.texto = texto;
        }
    }

    /** Asiento de 26 x 26 con el número; el color dice su estado y el tooltip lo explica. */
    static final class BotonAsiento extends JButton {

        private final Estado estado;
        private final boolean elegido;

        BotonAsiento(AsientoModelo asiento, Estado estado, boolean elegido) {
            super(asiento == null ? "" : String.valueOf(asiento.getNumero()));
            this.estado = estado;
            this.elegido = elegido;
            setPreferredSize(new Dimension(26, 26));
            setFont(LEYENDA.deriveFont(10f));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setMargin(new java.awt.Insets(0, 0, 0, 0));
            setCursor(MANO);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Componentes.suave(graphics);
            Color fondo = switch (estado) {
                case LIBRE -> getModel().isRollover() ? VERDE_PASTEL : BLANCO;
                case MIO -> DURAZNO;
                case OCUPADO -> OCUPADO;
                case VENDIDO -> VENDIDO;
            };
            Color borde = switch (estado) {
                case LIBRE -> VERDE_MARCA;
                case MIO -> DURAZNO_BORDE;
                case OCUPADO -> OCUPADO_BORDE;
                case VENDIDO -> VENDIDO_BORDE;
            };
            Color texto = switch (estado) {
                case LIBRE -> VERDE_HOVER;
                case MIO -> DURAZNO_TEXTO;
                case OCUPADO -> new Color(0x9AABA3);
                case VENDIDO -> ERROR_TEXTO;
            };
            RoundRectangle2D forma = new RoundRectangle2D.Float(1, 1, getWidth() - 2f, getHeight() - 2f, 14, 12);
            g.setColor(fondo);
            g.fill(forma);
            g.setStroke(new BasicStroke(elegido ? 3f : 1.5f));
            g.setColor(elegido ? BOSQUE : borde);
            g.draw(forma);
            if (!getText().isEmpty()) {
                g.setFont(getFont());
                g.setColor(texto);
                int ancho = g.getFontMetrics().stringWidth(getText());
                g.drawString(getText(), (getWidth() - ancho) / 2f, getHeight() / 2f + 4);
            }
            g.dispose();
        }
    }

    /** Cancha a franjas verdes pastel con la línea media, el círculo central y las áreas. */
    private static final class Cancha extends JComponent {

        Cancha() {
            setPreferredSize(new Dimension(420, 220));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Componentes.suave(graphics);
            int ancho = getWidth();
            int alto = getHeight();
            RoundRectangle2D campo = new RoundRectangle2D.Float(2, 2, ancho - 4f, alto - 4f, 52, 52);
            g.setClip(campo);
            for (int x = 0; x < ancho; x += 36) {
                g.setColor((x / 36) % 2 == 0 ? new Color(0xA9DCC1) : new Color(0xB8E3CC));
                g.fillRect(x, 0, 36, alto);
            }
            g.setClip(null);
            g.setColor(BLANCO);
            g.setStroke(new BasicStroke(3f));
            g.draw(campo);
            g.setStroke(new BasicStroke(2f));
            g.drawLine(ancho / 2, 2, ancho / 2, alto - 2);
            g.drawOval(ancho / 2 - 37, alto / 2 - 37, 74, 74);
            int area = (int) (alto * 0.44);
            g.drawRoundRect(-10, (alto - area) / 2, 52, area, 20, 20);
            g.drawRoundRect(ancho - 42, (alto - area) / 2, 52, area, 20, 20);
            String texto = "CANCHA";
            g.setFont(SOBRETITULO);
            int anchoTexto = g.getFontMetrics().stringWidth(texto) + 28;
            g.setColor(new Color(255, 255, 255, 230));
            g.fillRoundRect((ancho - anchoTexto) / 2, alto / 2 - 14, anchoTexto, 28, 28, 28);
            g.setColor(VERDE_HOVER);
            g.drawString(texto, (ancho - anchoTexto) / 2f + 14, alto / 2f + 5);
            g.dispose();
        }
    }

    // ================================================================ Tablas

    /** Tabla de solo lectura con el encabezado verde suave del web; alElegir recibe la fila tocada. */
    public static JComponent tabla(String[] columnas, List<Object[]> filas, Set<Integer> derecha, IntConsumer alElegir) {
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        filas.forEach(modelo::addRow);
        JTable tabla = new JTable(modelo);
        tabla.setFont(CUERPO);
        tabla.setForeground(TEXTO);
        tabla.setRowHeight(40);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(DIVISOR);
        tabla.setSelectionBackground(VERDE_SUAVE);
        tabla.setSelectionForeground(TEXTO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(false);
        DefaultTableCellRenderer celdas = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean elegida, boolean foco,
                    int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, elegida, false, fila, columna);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setHorizontalAlignment(derecha != null && derecha.contains(columna) ? RIGHT : LEFT);
                return this;
            }
        };
        for (int i = 0; i < columnas.length; i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(celdas);
        }
        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean elegida, boolean foco,
                    int fila, int columna) {
                super.getTableCellRendererComponent(t, valor == null ? "" : valor.toString().toUpperCase(), false,
                        false, fila, columna);
                setFont(LEYENDA.deriveFont(java.awt.Font.BOLD));
                setForeground(TEXTO_SECUNDARIO);
                setBackground(VERDE_SUAVE);
                setOpaque(true);
                setBorder(new EmptyBorder(12, 14, 12, 14));
                setHorizontalAlignment(derecha != null && derecha.contains(columna) ? RIGHT : LEFT);
                return this;
            }
        });
        // Cada columna parte del ancho de su texto más largo: así no se cortan números de factura ni fechas
        for (int i = 0; i < columnas.length; i++) {
            int ancho = encabezado.getFontMetrics(LEYENDA.deriveFont(java.awt.Font.BOLD))
                    .stringWidth(columnas[i].toUpperCase());
            for (Object[] fila : filas) {
                ancho = Math.max(ancho, tabla.getFontMetrics(CUERPO).stringWidth(String.valueOf(fila[i])));
            }
            tabla.getColumnModel().getColumn(i).setPreferredWidth(ancho + 32);
        }
        if (alElegir != null) {
            tabla.setCursor(MANO);
            tabla.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                    alElegir.accept(tabla.getSelectedRow());
                }
            });
        }
        Caja caja = new Caja(BLANCO, DIVISOR, 18, 0, 0, 0);
        caja.setRelleno(1, 1, XS, 1);
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setOpaque(false);
        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(tabla, BorderLayout.CENTER);
        caja.agregar(contenido);
        return caja;
    }

    /** Tabla de amortización: # Cuota, Valor Cuota, Interés Pagado, Capital Pagado y Saldo. */
    public static JComponent tablaAmortizacion(List<CuotaModelo> cuotas) {
        List<Object[]> filas = new ArrayList<>();
        for (CuotaModelo q : cuotas) {
            filas.add(new Object[]{q.getNumero(), Formato.importe(q.getValorCuota()), Formato.importe(q.getInteres()),
                Formato.importe(q.getCapital()), Formato.importe(q.getSaldo())});
        }
        return tabla(new String[]{"# Cuota", "Valor Cuota", "Interés Pagado", "Capital Pagado", "Saldo"}, filas,
                Set.of(1, 2, 3, 4), null);
    }

    /** Tabla de amortización de un crédito ya otorgado: además, cuándo vence y si la cuota está pagada. */
    public static JComponent tablaCuotas(List<CuotaModelo> cuotas) {
        List<Object[]> filas = new ArrayList<>();
        for (CuotaModelo q : cuotas) {
            filas.add(new Object[]{q.getNumero(), Componentes.valorO(q.getFechaPago()), Formato.importe(q.getValorCuota()),
                Formato.importe(q.getInteres()), Formato.importe(q.getCapital()), Formato.importe(q.getSaldo()),
                q.isPagada() ? "Pagada" : "Pendiente"});
        }
        return tabla(new String[]{"N.º", "Vence", "Cuota", "Interés", "Capital", "Saldo", "Estado"}, filas,
                Set.of(2, 3, 4, 5), null);
    }

    /** Encabezado de página como el web: sobretítulo, titular y un texto secundario. */
    public static Pila cabecera(String sobretitulo, String titular, String texto) {
        Pila pila = new Pila().agregar(Componentes.sobretitulo(sobretitulo))
                .agregar(Componentes.etiqueta(titular, TITULAR_MEDIANO, TEXTO), XXS);
        if (texto != null) {
            pila.agregar(new Componentes.Texto(texto, CUERPO, TEXTO_SECUNDARIO), XXS);
        }
        return pila;
    }

    // ================================================================ Navegación

    /** Opción de la barra superior en píldora: la actual en verde pastel y negrita, como el web. */
    public static JButton enlace(String texto, Iconos.Nombre icono, boolean activo, Runnable accion) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = Componentes.suave(graphics);
                Color fondo = activo ? VERDE_PASTEL : getModel().isRollover() ? VERDE_SUAVE : null;
                if (fondo != null) {
                    g.setColor(fondo);
                    g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        boton.setFont(activo ? BOTON_NEGRITA.deriveFont(14f) : BOTON.deriveFont(14f));
        boton.setForeground(activo ? BOSQUE : TEXTO_SECUNDARIO);
        boton.setIcon(Iconos.icono(icono, activo ? BOSQUE : TEXTO_SECUNDARIO, 18));
        boton.setIconTextGap(6);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setRolloverEnabled(true);
        boton.setBorder(new EmptyBorder(9, 10, 9, 10));
        boton.setCursor(MANO);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    /** Círculo durazno con la inicial del usuario. */
    public static JComponent avatar(String nombre) {
        String inicial = nombre == null || nombre.isBlank() ? "?" : nombre.substring(0, 1).toUpperCase();
        JComponent avatar = new JComponent() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = Componentes.suave(graphics);
                g.setColor(DURAZNO);
                g.fill(new Ellipse2D.Float(0, 0, 38, 38));
                g.setColor(DURAZNO_TEXTO);
                g.setFont(BOTON_NEGRITA.deriveFont(14f));
                int ancho = g.getFontMetrics().stringWidth(inicial);
                g.drawString(inicial, 19 - ancho / 2f, 24);
                g.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(38, 38));
        return avatar;
    }

    /** Logo de la marca: boleto verde sobre el cuadro verde pastel, con TicketPremium y FIFA 2026. */
    public static JPanel marca(Color colorTexto) {
        Pila textos = new Pila()
                .agregar(Componentes.etiqueta("TicketPremium", CUERPO_GRANDE_NEGRITA.deriveFont(18f), colorTexto))
                .agregar(Componentes.etiqueta("FIFA 2026", LEYENDA, colorTexto == BLANCO ? VERDE_PASTEL
                        : TEXTO_SECUNDARIO));
        return Componentes.fila(XS, new Componentes.IconoEnCaja(Iconos.Nombre.TICKET, VERDE_PASTEL, VERDE_HOVER, 40, 22),
                textos);
    }

    // ================================================================ Partidos

    /** Tarjeta de un partido: fecha, equipos con su escudo, estadio y el botón para elegir asientos. */
    public static Caja tarjetaPartido(ec.edu.monster.modelo.PartidoModelo partido, Runnable elegir) {
        Caja tarjeta = new Caja(BLANCO, DIVISOR, RADIO_TARJETA, 2, Componentes.MARGEN_SOMBRA, L);
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(new FechaCaja(Formato.numeroDia(partido.getFecha()), Formato.mes(partido.getFecha())),
                BorderLayout.WEST);
        Pila derecha = new Pila();
        derecha.agregar(Componentes.chip(partido.getHora(), VERDE_SUAVE, VERDE_HOVER, Iconos.Nombre.CALENDARIO,
                VERDE_HOVER));
        JLabel codigo = Componentes.etiqueta(partido.getCodigo(), LEYENDA, TEXTO_SECUNDARIO);
        codigo.setHorizontalAlignment(SwingConstants.RIGHT);
        derecha.agregar(codigo, XXS);
        cabecera.add(derecha, BorderLayout.EAST);
        tarjeta.agregar(cabecera);

        JPanel equipos = new JPanel(new java.awt.GridLayout(1, 3, XS, 0));
        equipos.setOpaque(false);
        equipos.add(equipo(partido.getEquipoLocal(), false));
        equipos.add(Componentes.enCentro(Componentes.chip("VS", FONDO_SECCION, PLACEHOLDER)));
        equipos.add(equipo(partido.getEquipoVisita(), true));
        tarjeta.agregar(equipos, M);
        tarjeta.agregar(Componentes.fila(6, new JLabel(Iconos.icono(Iconos.Nombre.AGENCIA, TEXTO_SECUNDARIO, 16)),
                new Componentes.Texto(partido.getLugar(), CUERPO, TEXTO_SECUNDARIO)), M);
        Componentes.Boton boton = new Componentes.Boton("Elegir asientos", Componentes.EstiloBoton.PRIMARIO,
                Iconos.Nombre.ASIENTO);
        boton.addActionListener(e -> elegir.run());
        JPanel ancho = new JPanel(new BorderLayout());
        ancho.setOpaque(false);
        ancho.add(boton);
        tarjeta.agregar(ancho, M);
        return tarjeta;
    }

    private static Pila equipo(String nombre, boolean visita) {
        Pila pila = new Pila();
        pila.agregarCentrado(new Escudo(Formato.iniciales(nombre), visita), 0);
        JLabel texto = Componentes.etiqueta(nombre, CUERPO_GRANDE_NEGRITA.deriveFont(15f), TEXTO);
        texto.setHorizontalAlignment(SwingConstants.CENTER);
        pila.agregarCentrado(texto, 6);
        return pila;
    }

    private static final class Escudo extends JComponent {

        private final String iniciales;
        private final boolean visita;

        Escudo(String iniciales, boolean visita) {
            this.iniciales = iniciales;
            this.visita = visita;
            setPreferredSize(new Dimension(52, 52));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Componentes.suave(graphics);
            g.setColor(visita ? LAVANDA : VERDE_SUAVE);
            g.fill(new Ellipse2D.Float(1, 1, 50, 50));
            g.setColor(visita ? new Color(0xDAD3F6) : VERDE_PASTEL);
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Float(1, 1, 50, 50));
            g.setColor(visita ? LAVANDA_TEXTO : VERDE_HOVER);
            g.setFont(BOTON_NEGRITA.deriveFont(16f));
            int ancho = g.getFontMetrics().stringWidth(iniciales);
            g.drawString(iniciales, 26 - ancho / 2f, 32);
            g.dispose();
        }
    }

    /** Día y mes del partido en el cuadro durazno. */
    private static final class FechaCaja extends JComponent {

        private final String dia;
        private final String mes;

        FechaCaja(String dia, String mes) {
            this.dia = dia;
            this.mes = mes;
            setPreferredSize(new Dimension(52, 56));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Componentes.suave(graphics);
            g.setColor(DURAZNO);
            g.fill(new RoundRectangle2D.Float(0, 0, 52, 56, 32, 32));
            g.setColor(DURAZNO_TEXTO);
            g.setFont(BOTON_NEGRITA.deriveFont(20f));
            g.drawString(dia, 26 - g.getFontMetrics().stringWidth(dia) / 2f, 28);
            g.setFont(LEYENDA.deriveFont(java.awt.Font.BOLD, 11f));
            g.drawString(mes, 26 - g.getFontMetrics().stringWidth(mes) / 2f, 45);
            g.dispose();
        }
    }

    /** Boleto en el carrito o la factura: cuadro durazno con el asiento y la fila. */
    public static JComponent boletoAsiento(String etiqueta, String fila) {
        JComponent caja = new JComponent() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = Componentes.suave(graphics);
                g.setColor(DURAZNO);
                g.fill(new RoundRectangle2D.Float(0, 0, 58, 58, 32, 32));
                g.setColor(DURAZNO_TEXTO);
                g.setFont(BOTON_NEGRITA.deriveFont(18f));
                g.drawString(etiqueta, 29 - g.getFontMetrics().stringWidth(etiqueta) / 2f, 30);
                String texto = "FILA " + fila;
                g.setFont(LEYENDA.deriveFont(java.awt.Font.BOLD, 10f));
                g.drawString(texto, 29 - g.getFontMetrics().stringWidth(texto) / 2f, 46);
                g.dispose();
            }
        };
        caja.setPreferredSize(new Dimension(58, 58));
        return caja;
    }

    /**
     * Cuenta regresiva de una reserva o de un cobro con QR, como en el web: muestra el tiempo que falta y al terminar
     * ejecuta alTerminar. Se detiene sola cuando la fila sale de la pantalla.
     */
    static JPanel filaVence(String etiqueta, String vence, Runnable alTerminar) {
        JPanel fila = Componentes.filaDato(etiqueta, "hasta " + Formato.fecha(vence), false);
        LocalDateTime fin;
        try {
            fin = LocalDateTime.parse(vence);
        } catch (DateTimeParseException | NullPointerException ex) {
            return fila;
        }
        if (!fin.isAfter(LocalDateTime.now())) {
            return fila;
        }
        JLabel tiempo = (JLabel) ((BorderLayout) fila.getLayout()).getLayoutComponent(BorderLayout.EAST);
        Timer reloj = new Timer(1000, null);
        reloj.setInitialDelay(0);
        reloj.addActionListener(e -> {
            long faltan = Duration.between(LocalDateTime.now(), fin).toSeconds();
            if (faltan <= 0) {
                reloj.stop();
                alTerminar.run();
                return;
            }
            tiempo.setText(String.format("%d:%02d min", faltan / 60, faltan % 60));
        });
        fila.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.DISPLAYABILITY_CHANGED) != 0) {
                if (fila.isDisplayable()) {
                    reloj.start();
                } else {
                    reloj.stop();
                }
            }
        });
        return fila;
    }
}
