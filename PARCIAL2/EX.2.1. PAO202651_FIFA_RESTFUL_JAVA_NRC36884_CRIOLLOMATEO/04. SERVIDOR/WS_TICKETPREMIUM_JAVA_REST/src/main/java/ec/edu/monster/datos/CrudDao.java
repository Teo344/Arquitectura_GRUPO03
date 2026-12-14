package ec.edu.monster.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DAO base del CRUD de catálogos: arma el SQL a partir del nombre de la tabla
 * y sus columnas (la primera es la clave). Cada tabla solo dice cómo leer y
 * cómo escribir una fila.
 *
 * @param <T> la entidad de la tabla
 * @author Mateo Criollo
 */
public abstract class CrudDao<T> {

    protected abstract String tabla();

    /** Columnas en el orden de {@link #valores}; la primera es la clave primaria. */
    protected abstract List<String> columnas();

    protected abstract T mapear(ResultSet rs) throws SQLException;

    protected abstract Object[] valores(T entidad);

    public String clave(T entidad) {
        return (String) valores(entidad)[0];
    }

    private String select() {
        return "SELECT " + String.join(", ", columnas()) + " FROM " + tabla();
    }

    public List<T> listar(Connection cn) throws SQLException {
        List<T> lista = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(select() + " ORDER BY " + columnas().get(0));
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Optional<T> buscar(Connection cn, String clave) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(select() + " WHERE " + columnas().get(0) + " = ?")) {
            ps.setString(1, clave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void crear(Connection cn, T entidad) throws SQLException {
        String sql = "INSERT INTO " + tabla() + " (" + String.join(", ", columnas()) + ") VALUES ("
                + String.join(", ", Collections.nCopies(columnas().size(), "?")) + ")";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            asignar(ps, valores(entidad), 0);
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza todas las columnas menos la clave; false si no existe.
     */
    public boolean actualizar(Connection cn, T entidad) throws SQLException {
        List<String> resto = columnas().subList(1, columnas().size());
        String sql = "UPDATE " + tabla() + " SET " + resto.stream().map(c -> c + " = ?")
                .collect(Collectors.joining(", ")) + " WHERE " + columnas().get(0) + " = ?";
        Object[] valores = valores(entidad);
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            asignar(ps, valores, 1);
            ps.setObject(valores.length, valores[0]);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminar(Connection cn, String clave) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "DELETE FROM " + tabla() + " WHERE " + columnas().get(0) + " = ?")) {
            ps.setString(1, clave);
            return ps.executeUpdate() == 1;
        }
    }

    private static void asignar(PreparedStatement ps, Object[] valores, int desde) throws SQLException {
        for (int i = desde; i < valores.length; i++) {
            ps.setObject(i - desde + 1, valores[i]);
        }
    }
}
