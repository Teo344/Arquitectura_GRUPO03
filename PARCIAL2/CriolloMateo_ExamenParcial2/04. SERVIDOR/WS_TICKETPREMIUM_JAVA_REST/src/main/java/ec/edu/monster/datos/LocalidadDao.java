package ec.edu.monster.datos;

import ec.edu.monster.modelo.Localidad;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Tabla Localidades (localidades de cada estadio).
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class LocalidadDao extends CrudDao<Localidad> {

    @Override
    protected String tabla() {
        return "Localidades";
    }

    @Override
    protected List<String> columnas() {
        return List.of("Codigo", "Descripcion", "Capacidad", "PrecioBase", "EstadioCodigo");
    }

    @Override
    protected Localidad mapear(ResultSet rs) throws SQLException {
        return new Localidad(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4), rs.getString(5));
    }

    @Override
    protected Object[] valores(Localidad l) {
        return new Object[]{l.codigo(), l.descripcion(), l.capacidad(), l.precioBase(), l.estadioCodigo()};
    }
}
