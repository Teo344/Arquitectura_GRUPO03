package ec.edu.monster.controladores.recursos;

import ec.edu.monster.datos.LocalidadDao;
import ec.edu.monster.modelo.Localidad;
import ec.edu.monster.servicios.ServicioCrud;
import ec.edu.monster.servicios.ValidadorCatalogo;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;

/**
 * CRUD de /localidades.
 *
 * @author Mateo Criollo
 */
@Path("localidades")
public class LocalidadRecurso extends CrudRecurso<Localidad> {

    @Inject
    private LocalidadDao dao;

    @Override
    protected ServicioCrud<Localidad> servicio() {
        return new ServicioCrud<>(dao, ValidadorCatalogo::localidad);
    }

    @Override
    protected String clave(Localidad entidad) {
        return dao.clave(entidad);
    }
}
