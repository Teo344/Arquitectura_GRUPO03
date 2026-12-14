package ec.edu.monster.controladores.recursos;

import ec.edu.monster.datos.PaisDao;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.servicios.ServicioCrud;
import ec.edu.monster.servicios.ValidadorCatalogo;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;

/**
 * CRUD de /paises.
 *
 * @author Mateo Criollo
 */
@Path("paises")
public class PaisRecurso extends CrudRecurso<Pais> {

    @Inject
    private PaisDao dao;

    @Override
    protected ServicioCrud<Pais> servicio() {
        return new ServicioCrud<>(dao, ValidadorCatalogo::pais);
    }

    @Override
    protected String clave(Pais entidad) {
        return dao.clave(entidad);
    }
}
