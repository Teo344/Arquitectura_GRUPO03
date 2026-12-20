package ec.edu.monster.datos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Ejecución de consultas con parámetros: el tipo de Java decide el de MySQL (String es
 * VARCHAR, LocalDateTime es DATETIME) y un null se envía como NULL.
 *
 * @author carlo
 */
public final class UtilSql {

    /** Convierte la fila actual del ResultSet en un objeto. */
    @FunctionalInterface
    public interface Lector<T> {

        T leer(ResultSet rs) throws SQLException;
    }

    private UtilSql() {
    }

    public static <T> List<T> lista(Connection cn, String sql, Lector<T> lector, Object... parametros) throws SQLException {
        try (PreparedStatement ps = preparar(cn, sql, parametros); ResultSet rs = ps.executeQuery()) {
            List<T> filas = new ArrayList<>();
            while (rs.next()) {
                filas.add(lector.leer(rs));
            }
            return filas;
        }
    }

    /** La primera fila, o null si no hay ninguna. */
    public static <T> T uno(Connection cn, String sql, Lector<T> lector, Object... parametros) throws SQLException {
        try (PreparedStatement ps = preparar(cn, sql, parametros); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? lector.leer(rs) : null;
        }
    }

    /** Un entero (COUNT, EXISTS...), o null si no hay filas. */
    public static Integer entero(Connection cn, String sql, Object... parametros) throws SQLException {
        return uno(cn, sql, rs -> rs.getInt(1), parametros);
    }

    /** Inserta una fila y devuelve su código AUTO_INCREMENT. */
    public static int insertar(Connection cn, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < parametros.length; i++) {
                asignar(ps, i + 1, parametros[i]);
            }
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    /** Filas afectadas por un INSERT, UPDATE o DELETE. */
    public static int ejecutar(Connection cn, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = preparar(cn, sql, parametros)) {
            return ps.executeUpdate();
        }
    }

    public static LocalDateTime fecha(ResultSet rs, int columna) throws SQLException {
        return rs.getObject(columna, LocalDateTime.class);
    }

    public static Integer enteroONull(ResultSet rs, int columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }

    /** Recorta al tamaño de la columna. */
    public static String recortar(String valor, int tamano) {
        return valor == null || valor.length() <= tamano ? valor : valor.substring(0, tamano);
    }

    /** 1062: clave primaria o índice único repetido. */
    public static boolean esDuplicado(SQLException e) {
        return e.getErrorCode() == 1062;
    }

    /** 1213: MySQL eligió esta transacción como víctima de un deadlock. */
    public static boolean esDeadlock(SQLException e) {
        return e.getErrorCode() == 1213;
    }

    private static PreparedStatement preparar(Connection cn, String sql, Object... parametros) throws SQLException {
        PreparedStatement ps = cn.prepareStatement(sql);
        try {
            for (int i = 0; i < parametros.length; i++) {
                asignar(ps, i + 1, parametros[i]);
            }
            return ps;
        } catch (SQLException | RuntimeException e) {
            ps.close();
            throw e;
        }
    }

    private static void asignar(PreparedStatement ps, int indice, Object valor) throws SQLException {
        switch (valor) {
            case null -> ps.setNull(indice, Types.VARCHAR);
            case String texto -> ps.setString(indice, texto);
            case Integer entero -> ps.setInt(indice, entero);
            case BigDecimal decimal -> ps.setBigDecimal(indice, decimal);
            case LocalDateTime fecha -> ps.setObject(indice, fecha);
            default -> throw new IllegalArgumentException("Tipo de parámetro no previsto: " + valor.getClass());
        }
    }
}
