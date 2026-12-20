package ec.edu.monster.datos;

import ec.edu.monster.modelo.CompraEnCurso;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Tabla ComprasEnCurso: lo que hay que deshacer si una compra se interrumpe antes de guardar su factura.
 *
 * @author carlo
 */
public class CompraEnCursoDao {

    public void insertar(Connection cn, CompraEnCurso c) throws SQLException {
        UtilSql.ejecutar(cn, "INSERT INTO ComprasEnCurso (Numero, LocalidadFifa, Cantidad, Fecha) VALUES (?, ?, ?, NOW(6))",
                c.numero(), c.localidadFifa(), c.cantidad());
    }

    /** Números de las compras que llevan más de esos minutos sin terminar. */
    public List<String> interrumpidas(Connection cn, int minutos) throws SQLException {
        return UtilSql.lista(cn, "SELECT DISTINCT Numero FROM ComprasEnCurso WHERE Fecha < NOW(6) - INTERVAL ? MINUTE",
                rs -> rs.getString(1), minutos);
    }

    /** Las localidades de una compra, bloqueadas hasta el fin de la transacción; vacía si ya terminó. */
    public List<CompraEnCurso> buscarBloqueando(Connection cn, String numero) throws SQLException {
        return UtilSql.lista(cn, "SELECT Numero, LocalidadFifa, Cantidad FROM ComprasEnCurso WHERE Numero = ? FOR UPDATE",
                rs -> new CompraEnCurso(rs.getString(1), rs.getString(2), rs.getInt(3)), numero);
    }

    /** false si la compra ya no estaba en curso. */
    public boolean eliminar(Connection cn, String numero) throws SQLException {
        return UtilSql.ejecutar(cn, "DELETE FROM ComprasEnCurso WHERE Numero = ?", numero) > 0;
    }
}
