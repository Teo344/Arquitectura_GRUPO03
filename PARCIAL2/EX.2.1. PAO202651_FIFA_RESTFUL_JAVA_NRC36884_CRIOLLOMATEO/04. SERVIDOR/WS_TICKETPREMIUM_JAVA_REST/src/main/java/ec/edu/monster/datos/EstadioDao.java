package ec.edu.monster.datos;

import ec.edu.monster.modelo.Estadio;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Tabla Estadios.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class EstadioDao extends CrudDao<Estadio> {

    @Override
    protected String tabla() {
        return "Estadios";
    }

    @Override
    protected List<String> columnas() {
        return List.of("Codigo", "Nombre", "Ciudad", "CapacidadTotal", "PaisCodigo", "Latitud", "Longitud");
    }

    @Override
    protected Estadio mapear(ResultSet rs) throws SQLException {
        return new Estadio(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5),
                rs.getBigDecimal(6), rs.getBigDecimal(7));
    }

    @Override
    protected Object[] valores(Estadio e) {
        return new Object[]{e.codigo(), e.nombre(), e.ciudad(), e.capacidadTotal(), e.paisCodigo(), e.latitud(),
            e.longitud()};
    }
}
