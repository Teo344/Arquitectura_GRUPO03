package ec.edu.monster.controladores.recursos;

import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioCrud;
import ec.edu.monster.servicios.ValidadorCatalogo;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;

/**
 * CRUD de /clientes.
 * Toda la gestión de clientes, incluida la consulta, es solo para ADMIN.
 *
 * @author Mateo Criollo
 */
@Path("clientes")
@Protegido(admin = true)
public class ClienteRecurso extends CrudRecurso<Cliente> {

    @Inject
    private ClienteDao dao;

    @Override
    protected ServicioCrud<Cliente> servicio() {
        return new ServicioCrud<>(dao, ValidadorCatalogo::cliente);
    }

    @Override
    protected String clave(Cliente entidad) {
        return dao.clave(entidad);
    }
}
