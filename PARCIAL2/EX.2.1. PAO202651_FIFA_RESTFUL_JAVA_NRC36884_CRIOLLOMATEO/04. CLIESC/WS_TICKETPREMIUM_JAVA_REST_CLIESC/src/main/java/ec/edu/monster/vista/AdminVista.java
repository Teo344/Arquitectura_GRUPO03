package ec.edu.monster.vista;

import ec.edu.monster.controlador.CatalogosAdmin;
import ec.edu.monster.controlador.CatalogosAdmin.Campo;
import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Administración (solo ADMIN): CRUD de países, estadios, localidades,
 * partidos y clientes con una sola pantalla. Al elegir una fila se carga en
 * el formulario; "Nuevo" lo limpia.
 *
 * @author Mateo Criollo
 */
public class AdminVista extends JPanel {

    private final ClienteRESTTicketPremium rest;
    private final JComboBox<String> catalogo = new JComboBox<>(CatalogosAdmin.CATALOGOS.keySet().toArray(String[]::new));
    private final JTable tabla = new JTable();
    private final JPanel formulario = new JPanel(new GridLayout(0, 4, 8, 6));
    private final Map<String, JTextField> campos = new LinkedHashMap<>();
    private List<Map<String, String>> filas = List.of();
    private String original = "";

    public AdminVista(ClienteRESTTicketPremium rest) {
        super(new BorderLayout());
        this.rest = rest;
        var nuevo = Tema.boton("Nuevo", false);
        var guardar = Tema.boton("Guardar", true);
        var eliminar = Tema.boton("Eliminar", false);
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Catálogo:"));
        arriba.add(catalogo);
        arriba.add(nuevo);
        arriba.add(guardar);
        arriba.add(eliminar);
        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.add(arriba, BorderLayout.NORTH);
        norte.add(formulario, BorderLayout.CENTER);
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.add(norte, BorderLayout.NORTH);
        centro.add(Tema.tabla(tabla), BorderLayout.CENTER);
        add(Tema.seccion("Administración", centro));

        catalogo.addActionListener(e -> cargar());
        nuevo.addActionListener(e -> limpiar());
        guardar.addActionListener(e -> guardar());
        eliminar.addActionListener(e -> eliminar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                Map<String, String> datos = filas.get(tabla.convertRowIndexToModel(fila));
                campos.forEach((nombre, campo) -> campo.setText(campo instanceof JPasswordField ? ""
                        : datos.getOrDefault(nombre, "")));
                original = datos.get(definicion().get(0).nombre());
            }
        });
        cargar();
    }

    private List<Campo> definicion() {
        return CatalogosAdmin.CATALOGOS.get((String) catalogo.getSelectedItem());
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
            JLabel etiqueta = new JLabel(c.etiqueta() + ayuda, JLabel.RIGHT);
            etiqueta.setLabelFor(campo);
            formulario.add(etiqueta);
            formulario.add(campo);
            campos.put(c.nombre(), campo);
        }
        formulario.revalidate();
        original = "";
        String recurso = (String) catalogo.getSelectedItem();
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
    }

    private void guardar() {
        Map<String, String> valores = new HashMap<>();
        campos.forEach((n, c) -> valores.put(n, c.getText()));
        String recurso = (String) catalogo.getSelectedItem();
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
            JOptionPane.showMessageDialog(this, "Elija un registro de la tabla.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + codigo + "?", "Eliminar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        String recurso = (String) catalogo.getSelectedItem();
        Tarea.ejecutar(this, () -> {
            rest.eliminar(recurso, codigo);
            return null;
        }, r -> cargar());
    }
}
