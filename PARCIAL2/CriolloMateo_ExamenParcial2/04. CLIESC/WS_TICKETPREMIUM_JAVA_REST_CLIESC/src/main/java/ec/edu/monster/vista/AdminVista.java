package ec.edu.monster.vista;

import ec.edu.monster.controlador.CatalogosAdmin;
import ec.edu.monster.controlador.CatalogosAdmin.Campo;
import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.table.DefaultTableModel;

/**
 * Administración (solo ADMIN) como admin.jsp: pestañas por catálogo
 * (países, estadios, localidades, partidos, clientes), formulario de
 * nuevo/editar y la tabla. Al elegir una fila se edita.
 *
 * @author Mateo Criollo
 */
public class AdminVista extends JPanel {

    private final ClienteRESTTicketPremium rest;
    private final JTable tabla = new JTable();
    private final JPanel formulario = Tema.panel(new GridLayout(0, 4, 16, 10));
    private final Map<String, JTextField> campos = new LinkedHashMap<>();
    private final JLabel tituloFormulario = Tema.subtitulo("Nuevo registro");
    private final JButton guardar = Tema.boton("Crear", Tema.Estilo.ORO);
    private final JButton cancelar = Tema.boton("Cancelar", Tema.Estilo.CONTORNO);
    private final JButton eliminar = Tema.boton("Eliminar", Tema.Estilo.PELIGRO);
    private String catalogo = CatalogosAdmin.CATALOGOS.keySet().iterator().next();
    private List<Map<String, String>> filas = List.of();
    private String original = "";

    public AdminVista(ClienteRESTTicketPremium rest) {
        super(new BorderLayout());
        this.rest = rest;
        setOpaque(false);

        JPanel pestanas = Tema.panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        ButtonGroup grupo = new ButtonGroup();
        for (String c : CatalogosAdmin.CATALOGOS.keySet()) {
            Pestana p = new Pestana(c);
            p.setSelected(c.equals(catalogo));
            p.addActionListener(e -> {
                catalogo = c;
                cargar();
            });
            grupo.add(p);
            pestanas.add(p);
        }

        JPanel editor = Tema.tarjeta(new BorderLayout(0, 14));
        editor.add(tituloFormulario, BorderLayout.NORTH);
        editor.add(formulario, BorderLayout.CENTER);
        editor.add(Tema.fila(FlowLayout.LEFT, 10, guardar, cancelar, eliminar), BorderLayout.SOUTH);

        JPanel lista = Tema.tarjeta(new BorderLayout());
        lista.add(Tema.tablaAjustada(tabla, 3, 14), BorderLayout.CENTER);

        add(Tema.pagina(Tema.columna(Tema.tituloOro("Administración"), pestanas, editor, lista)));

        cancelar.addActionListener(e -> limpiar());
        guardar.addActionListener(e -> guardar());
        eliminar.addActionListener(e -> eliminar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                Map<String, String> datos = filas.get(tabla.convertRowIndexToModel(fila));
                campos.forEach((nombre, campo) -> campo.setText(campo instanceof JPasswordField ? ""
                        : datos.getOrDefault(nombre, "")));
                original = datos.get(definicion().get(0).nombre());
                modoEdicion(true);
            }
        });
        cargar();
    }

    private List<Campo> definicion() {
        return CatalogosAdmin.CATALOGOS.get(catalogo);
    }

    private void modoEdicion(boolean editando) {
        tituloFormulario.setText(editando ? "EDITAR " + original.toUpperCase() : "NUEVO REGISTRO");
        guardar.setText(editando ? "GUARDAR CAMBIOS" : "CREAR");
        cancelar.setVisible(editando);
        eliminar.setVisible(editando);
    }

    private void cargar() {
        List<Campo> def = definicion();
        formulario.removeAll();
        campos.clear();
        for (Campo c : def) {
            JTextField campo = c.tipo().equals("clave") ? new JPasswordField() : new JTextField();
            String ayuda = switch (c.tipo()) {
                case "fecha" -> " (aaaa-mm-dd)";
                case "fechaHora" -> " (aaaa-mm-ddThh:mm)";
                case "clave" -> " (solo si se cambia)";
                default -> "";
            };
            JLabel etiqueta = Tema.tenue(new JLabel(c.etiqueta() + ayuda));
            etiqueta.setFont(Tema.CHICA.deriveFont(13f));
            etiqueta.setLabelFor(campo);
            JPanel celda = Tema.panel(new BorderLayout(0, 4));
            celda.add(etiqueta, BorderLayout.NORTH);
            celda.add(campo, BorderLayout.CENTER);
            formulario.add(celda);
            campos.put(c.nombre(), campo);
        }
        formulario.revalidate();
        formulario.repaint();
        original = "";
        modoEdicion(false);
        String recurso = catalogo;
        Tarea.ejecutar(this, () -> rest.catalogo(recurso), lista -> {
            filas = lista;
            List<Campo> visibles = def.stream().filter(c -> !c.tipo().equals("clave")).toList();
            DefaultTableModel modelo = Tema.modelo(visibles.stream().map(Campo::etiqueta).toArray(String[]::new));
            lista.forEach(f -> modelo.addRow(visibles.stream().map(c -> f.getOrDefault(c.nombre(), "")).toArray()));
            tabla.setModel(modelo);
        });
    }

    private void limpiar() {
        campos.values().forEach(c -> c.setText(""));
        original = "";
        tabla.clearSelection();
        modoEdicion(false);
    }

    private void guardar() {
        Map<String, String> valores = new HashMap<>();
        campos.forEach((n, c) -> valores.put(n, c.getText()));
        String recurso = catalogo;
        String codigo = original;
        try {
            var datos = CatalogosAdmin.datos(definicion(), valores);
            Tarea.ejecutar(this, () -> {
                if (codigo.isEmpty()) {
                    rest.crear(recurso, datos);
                } else {
                    rest.actualizar(recurso, codigo, datos);
                }
                return null;
            }, r -> {
                JOptionPane.showMessageDialog(this, codigo.isEmpty() ? "Registro creado." : "Registro actualizado.");
                cargar();
            });
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Revise los campos numéricos.");
        }
    }

    private void eliminar() {
        String codigo = original;
        if (codigo.isEmpty()) {
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + codigo + "?", "Eliminar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        String recurso = catalogo;
        Tarea.ejecutar(this, () -> {
            rest.eliminar(recurso, codigo);
            return null;
        }, r -> cargar());
    }

    /** .pestanas a: borde azul; la activa, fondo oro. */
    private static final class Pestana extends JToggleButton {

        Pestana(String catalogo) {
            super(Character.toUpperCase(catalogo.charAt(0)) + catalogo.substring(1));
            setFont(Tema.NORMAL);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(Tema.ORO);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            }
            g2.setColor(isFocusOwner() ? Tema.ORO_CLARO : Tema.BORDE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            setForeground(isSelected() ? Tema.FONDO : Tema.TEXTO);
            super.paintComponent(g);
        }
    }
}
