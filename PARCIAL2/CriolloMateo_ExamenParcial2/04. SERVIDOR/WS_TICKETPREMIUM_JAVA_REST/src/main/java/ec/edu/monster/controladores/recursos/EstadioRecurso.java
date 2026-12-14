package ec.edu.monster.controladores.recursos;

import ec.edu.monster.datos.EstadioDao;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.servicios.ServicioCrud;
import ec.edu.monster.servicios.ValidadorCatalogo;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;

/**
 * CRUD de /estadios.
 *
 * @author Mateo Criollo
 */
@Path("estadios")
public class EstadioRecurso extends CrudRecurso<Estadio> {

    @Inject
    private EstadioDao dao;

    @Override
    protected ServicioCrud<Estadio> servicio() {
        return new ServicioCrud<>(dao, ValidadorCatalogo::estadio);
    }

    @Override
    protected String clave(Estadio entidad) {
        return dao.clave(entidad);
    }
}
