package ec.edu.monster.datos;

import ec.edu.monster.modelo.Pais;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Tabla Paises.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class PaisDao extends CrudDao<Pais> {

    @Override
    protected String tabla() {
        return "Paises";
    }

    @Override
    protected List<String> columnas() {
        return List.of("Codigo", "Nombre", "Continente");
    }

    @Override
    protected Pais mapear(ResultSet rs) throws SQLException {
        return new Pais(rs.getString(1), rs.getString(2), rs.getString(3));
    }

    @Override
    protected Object[] valores(Pais p) {
        return new Object[]{p.codigo(), p.nombre(), p.continente()};
    }
}
