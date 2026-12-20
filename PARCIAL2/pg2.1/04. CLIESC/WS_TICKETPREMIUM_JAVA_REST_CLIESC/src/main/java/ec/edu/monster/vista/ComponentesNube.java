package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.IconoEnCaja;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;

/**
 * Componentes que agrega EurekaBank v2 al kit de TG.1.x (Tema, Componentes e Iconos), con la misma paleta "Azul":
 * lista desplegable con etiqueta, filas de lista seleccionables, encabezados de tarjeta y formatos de distancia y
 * duración.
 */
public final class ComponentesNube {

    private static final Cursor MANO = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);

    private ComponentesNube() {
    }

    // ================================================================ Lista desplegable

    /** Lista desplegable con etiqueta arriba y ayuda opcional, del mismo alto (48) y borde que CampoTexto. */
    public static class ListaDesplegable<T> extends Pila {

        private final JComboBox<T> combo = new JComboBox<>();
        private final JLabel etiqueta;
        private Function<T, String> texto = String::valueOf;
        private boolean cargando;

        public ListaDesplegable(String etiqueta, String ayuda) {
            this.etiqueta = Componentes.etiqueta(etiqueta, BOTON, TEXTO);
            combo.setFont(CUERPO_GRANDE);
            combo.setForeground(TEXTO);
            combo.setBackground(BLANCO);
            combo.setOpaque(false);
            combo.setBorder(new EmptyBorder(0, 0, 0, 0));
            combo.setUI(new BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    return new FlechaAbajo();
                }

                @Override
                public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle limites, boolean foco) {
                    // El fondo lo pinta la caja redondeada
                }
            });
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                @SuppressWarnings("unchecked")
                public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                        boolean elegido, boolean foco) {
                    JLabel celda = (JLabel) super.getListCellRendererComponent(lista, valor, indice, elegido, foco);
                    celda.setText(valor == null && (combo.getItemCount() == 0 || combo.getItemAt(0) != null)
                            ? "Sin opciones" : ListaDesplegable.this.texto.apply((T) valor));
                    celda.setFont(CUERPO_GRANDE);
                    celda.setBorder(new EmptyBorder(XS, 14, XS, 14));
                    celda.setOpaque(indice >= 0);
                    celda.setBackground(elegido ? VERDE_SUAVE : BLANCO);
                    celda.setForeground(combo.isEnabled() ? TEXTO : DESHABILITADO_TEXTO);
                    return celda;
                }
            });
            combo.getAccessibleContext().setAccessibleName(etiqueta);
            combo.setCursor(MANO);

            JPanel caja = new JPanel(new BorderLayout()) {
                @Override
                public Dimension getPreferredSize() {
                    Dimension tamano = super.getPreferredSize();
                    tamano.height = 48;
                    return tamano;
                }

                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = Componentes.suave(graphics);
                    boolean habilitado = combo.isEnabled();
                    boolean foco = combo.hasFocus() || combo.isPopupVisible();
                    float grosor = foco ? 2f : 1.5f;
                    float mitad = grosor / 2f;
                    g.setColor(habilitado ? BLANCO : FONDO_SECCION);
                    g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 2f * RADIO_CAMPO, 2f * RADIO_CAMPO));
                    g.setColor(!habilitado ? DIVISOR : foco ? VERDE_ACCION : BORDE_CAMPO);
                    g.setStroke(new BasicStroke(grosor));
                    g.draw(new RoundRectangle2D.Float(mitad, mitad, getWidth() - grosor, getHeight() - grosor,
                            2f * RADIO_CAMPO, 2f * RADIO_CAMPO));
                    g.dispose();
                }
            };
            caja.setOpaque(false);
            caja.setBorder(new EmptyBorder(2, 2, 2, XS));
            caja.add(combo, BorderLayout.CENTER);
            combo.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    caja.repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    caja.repaint();
                }
            });

            agregar(this.etiqueta);
            agregar(caja, 6);
            if (ayuda != null) {
                agregar(Componentes.etiqueta(ayuda, LEYENDA, TEXTO_SECUNDARIO), XXS);
            }
        }

        public ListaDesplegable<T> conTexto(Function<T, String> texto) {
            this.texto = texto;
            return this;
        }

        /** Reemplaza las opciones sin disparar el aviso de cambio; conserva la elegida si sigue en la lista. */
        public void setOpciones(List<T> opciones) {
            Object anterior = combo.getSelectedItem();
            cargando = true;
            combo.removeAllItems();
            for (T opcion : opciones) {
                combo.addItem(opcion);
            }
            if (anterior != null && opciones.contains(anterior)) {
                combo.setSelectedItem(anterior);
            }
            cargando = false;
        }

        @SuppressWarnings("unchecked")
        public T getSeleccion() {
            return (T) combo.getSelectedItem();
        }

        public void setSeleccion(T opcion) {
            combo.setSelectedItem(opcion);
        }

        public void setHabilitado(boolean habilitado) {
            combo.setEnabled(habilitado);
            repaint();
        }

        @SuppressWarnings("unchecked")
        public void alCambiar(Consumer<T> accion) {
            combo.addActionListener(e -> {
                if (!cargando) {
                    accion.accept((T) combo.getSelectedItem());
                }
            });
        }
    }

    /** Chevron #4A5A78 dibujado con líneas: el botón de flecha de Metal no sigue el tema. */
    private static final class FlechaAbajo extends JButton {

        FlechaAbajo() {
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setFocusable(false);
            setPreferredSize(new Dimension(28, 28));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Componentes.suave(graphics);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            Path2D.Float chevron = new Path2D.Float();
            chevron.moveTo(cx - 5, cy - 2);
            chevron.lineTo(cx, cy + 3);
            chevron.lineTo(cx + 5, cy - 2);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(isEnabled() ? TEXTO_SECUNDARIO : DESHABILITADO_TEXTO);
            g.draw(chevron);
            g.dispose();
        }
    }

    // ================================================================ Listas

    /**
     * Fila de una lista: icono en caja, título, detalle y un componente opcional a la derecha. Si recibe una acción,
     * la fila se puede pulsar y se resalta con borde azul cuando está elegida (no solo con color: también el borde
     * se engrosa).
     */
    public static class FilaLista extends Caja {

        private boolean elegida;
        private boolean encima;

        public FilaLista(Iconos.Nombre icono, boolean acento, String titulo, String detalle, JComponent derecha,
                Runnable accion) {
            super(BLANCO, DIVISOR, RADIO_CAMPO, 0, 0, S);
            JPanel contenido = new JPanel(new BorderLayout(S, 0));
            contenido.setOpaque(false);
            if (icono != null) {
                contenido.add(Componentes.enCentro(new IconoEnCaja(icono, acento ? DURAZNO : VERDE_SUAVE,
                        acento ? DURAZNO_TEXTO : VERDE_ACCION, 40)), BorderLayout.WEST);
            }
            Pila textos = new Pila().agregar(Componentes.etiqueta(titulo, CUERPO_GRANDE_SEMINEGRITA, TEXTO));
            if (detalle != null && !detalle.isBlank()) {
                textos.agregar(new Componentes.Texto(detalle, LEYENDA, TEXTO_SECUNDARIO), 2);
            }
            contenido.add(textos, BorderLayout.CENTER);
            if (derecha != null) {
                contenido.add(Componentes.enCentro(derecha), BorderLayout.EAST);
            }
            agregar(contenido);
            if (accion != null) {
                setCursor(MANO);
                setFocusable(true);
                getAccessibleContext().setAccessibleName(titulo);
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (isEnabled()) {
                            accion.run();
                        }
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        encima = true;
                        actualizar();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        encima = false;
                        actualizar();
                    }
                });
                addKeyListener(new java.awt.event.KeyAdapter() {
                    @Override
                    public void keyPressed(java.awt.event.KeyEvent e) {
                        if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER
                                || e.getKeyCode() == java.awt.event.KeyEvent.VK_SPACE) {
                            accion.run();
                        }
                    }
                });
                addFocusListener(new java.awt.event.FocusAdapter() {
                    @Override
                    public void focusGained(java.awt.event.FocusEvent e) {
                        actualizar();
                    }

                    @Override
                    public void focusLost(java.awt.event.FocusEvent e) {
                        actualizar();
                    }
                });
            }
        }

        public void setElegida(boolean elegida) {
            this.elegida = elegida;
            actualizar();
        }

        private void actualizar() {
            setColores(elegida ? VERDE_SUAVE : encima ? SUPERFICIE : BLANCO,
                    elegida || hasFocus() ? VERDE_ACCION : encima ? BORDE_SUAVE : DIVISOR);
            setGrosor(elegida || hasFocus() ? 2f : 1f);
        }
    }

    /** Encabezado de tarjeta: sobretítulo, título y un componente a la derecha (chip o botón). */
    public static JPanel encabezado(String sobretitulo, String titulo, JComponent derecha) {
        JPanel encabezado = new JPanel(new BorderLayout(S, 0));
        encabezado.setOpaque(false);
        encabezado.add(new Pila()
                .agregar(Componentes.sobretitulo(sobretitulo))
                .agregar(Componentes.etiqueta(titulo, TITULO, TEXTO), XXS), BorderLayout.CENTER);
        if (derecha != null) {
            encabezado.add(Componentes.enCentro(derecha), BorderLayout.EAST);
        }
        return encabezado;
    }

    /** Dato destacado (cifra grande con su etiqueta) para los totales. */
    public static Caja datoDestacado(String etiqueta, String valor, String detalle) {
        Caja caja = new Caja(SUPERFICIE, DIVISOR, RADIO_CAMPO, 0, 0, M);
        caja.agregar(Componentes.etiqueta(etiqueta, LEYENDA, TEXTO_SECUNDARIO));
        caja.agregar(Componentes.etiqueta(valor, TITULO, BOSQUE), XXS);
        if (detalle != null) {
            caja.agregar(Componentes.etiqueta(detalle, LEYENDA, DURAZNO_TEXTO), 2);
        }
        return caja;
    }

    /** Fila de cajas del mismo ancho. */
    public static JPanel filaIgual(int espacio, JComponent... hijos) {
        JPanel fila = new JPanel(new GridLayout(1, hijos.length, espacio, 0));
        fila.setOpaque(false);
        for (JComponent hijo : hijos) {
            fila.add(hijo);
        }
        return fila;
    }

    /** Aviso en ámbar con icono (por ejemplo, una tasa anterior porque Frankfurter no respondió). */
    public static Caja advertencia(String texto) {
        Caja caja = new Caja(ADVERTENCIA_FONDO, ADVERTENCIA_RELLENO, RADIO_CAMPO, 0, 0, S);
        JPanel contenido = new JPanel(new BorderLayout(XS, 0));
        contenido.setOpaque(false);
        JLabel icono = new JLabel(Iconos.icono(Iconos.Nombre.ADVERTENCIA, ADVERTENCIA_RELLENO, 20));
        icono.getAccessibleContext().setAccessibleName("Advertencia");
        icono.setVerticalAlignment(SwingConstants.TOP);
        contenido.add(icono, BorderLayout.WEST);
        contenido.add(new Componentes.Texto(texto, CUERPO, ADVERTENCIA_TEXTO), BorderLayout.CENTER);
        caja.agregar(contenido);
        return caja;
    }

    /** Chip con color de marca para etiquetar una opción (por ejemplo, "Más rápida"). */
    public static Caja chipMarca(String texto, Iconos.Nombre icono) {
        return Componentes.chip(texto, DURAZNO, DURAZNO_OSCURO, icono, DURAZNO_TEXTO);
    }

    // ================================================================ Formatos

    public static String formatoDistancia(double metros) {
        return metros >= 1000 ? String.format(java.util.Locale.US, "%.1f km", metros / 1000)
                : String.format(java.util.Locale.US, "%.0f m", metros);
    }

    public static String formatoDuracion(double segundos) {
        long minutos = Math.max(1, Math.round(segundos / 60));
        return minutos >= 60 ? (minutos / 60) + " h " + (minutos % 60) + " min" : minutos + " min";
    }

    /** "2026-12-07T21:05:00" → "2026-12-07 21:05". */
    public static String formatoFecha(String iso) {
        if (iso == null || iso.isBlank()) {
            return "-";
        }
        String texto = iso.replace('T', ' ');
        return texto.length() > 16 ? texto.substring(0, 16) : texto;
    }

    /** Elegir en qué moneda ver un total: la lista y, si ya se eligió, el valor con su tasa. */
    public static Pila campoMoneda(java.util.List<ec.edu.monster.modelo.MonedaModelo> monedas, String actual,
            ec.edu.monster.modelo.ConversionModelo conversion, Consumer<String> alElegir) {
        java.util.List<ec.edu.monster.modelo.MonedaModelo> opciones = new java.util.ArrayList<>();
        opciones.add(null);
        monedas.stream().filter(m -> !"USD".equals(m.getCodigo())).forEach(opciones::add);
        ListaDesplegable<ec.edu.monster.modelo.MonedaModelo> lista =
                new ListaDesplegable<ec.edu.monster.modelo.MonedaModelo>("Ver el total en otra moneda", null)
                .conTexto(m -> m == null ? "Solo dólares (USD)" : m.getCodigo() + " · " + m.getNombre());
        lista.setOpciones(opciones);
        opciones.stream().filter(m -> m != null && m.getCodigo().equals(actual)).findFirst()
                .ifPresent(lista::setSeleccion);
        lista.alCambiar(m -> alElegir.accept(m == null ? null : m.getCodigo()));
        Pila campo = new Pila().agregar(lista);
        if (conversion != null && conversion.getImporteConvertido() != null) {
            campo.agregar(Componentes.filaDato("Equivale a", importeConMoneda(conversion.getImporteConvertido(),
                    conversion.getMonedaDestino()), true), XS);
            campo.agregar(Componentes.etiqueta("Tasa de " + Componentes.valorO(conversion.getFechaTasa()) + " · "
                    + Componentes.valorO(conversion.getProveedor()), LEYENDA, TEXTO_SECUNDARIO));
        }
        if (conversion != null && conversion.getAdvertencia() != null && !conversion.getAdvertencia().isBlank()) {
            campo.agregar(advertencia(conversion.getAdvertencia()), XS);
        }
        return campo;
    }

    /** Importe con su moneda: "150.00 USD". */
    public static String importeConMoneda(java.math.BigDecimal importe, String moneda) {
        return Componentes.formatoImporte(importe) + (moneda == null || moneda.isBlank() ? "" : " " + moneda);
    }
}
