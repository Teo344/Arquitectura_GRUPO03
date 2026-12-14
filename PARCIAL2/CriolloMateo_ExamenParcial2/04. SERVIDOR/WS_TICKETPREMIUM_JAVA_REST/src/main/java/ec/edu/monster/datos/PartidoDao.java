package ec.edu.monster.datos;

import ec.edu.monster.modelo.Partido;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tabla Partidos.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class PartidoDao extends CrudDao<Partido> {

    @Override
    protected String tabla() {
        return "Partidos";
    }

    @Override
    protected List<String> columnas() {
        return List.of("Codigo", "EquipoLocal", "EquipoVisitante", "FechaHora", "EstadioCodigo");
    }

    @Override
    protected Partido mapear(ResultSet rs) throws SQLException {
        return new Partido(rs.getString(1), rs.getString(2), rs.getString(3), rs.getObject(4, LocalDateTime.class),
                rs.getString(5));
    }

    @Override
    protected Object[] valores(Partido p) {
        return new Object[]{p.codigo(), p.equipoLocal(), p.equipoVisitante(), p.fechaHora(), p.estadioCodigo()};
    }
}
