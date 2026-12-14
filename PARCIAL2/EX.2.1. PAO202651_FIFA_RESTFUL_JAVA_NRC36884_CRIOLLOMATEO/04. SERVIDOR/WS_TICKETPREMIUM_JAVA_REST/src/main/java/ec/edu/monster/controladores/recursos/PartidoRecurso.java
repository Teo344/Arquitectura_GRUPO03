package ec.edu.monster.controladores.recursos;

import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.modelo.LocalidadFifa;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.seguridad.Sesiones;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioPartidos;
import ec.edu.monster.servicios.ServicioCrud;
import ec.edu.monster.servicios.ValidadorCatalogo;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Context;
import java.util.List;

/**
 * CRUD de /partidos, y lo que se consulta a la Federación: partidos
 * disponibles, localidades con precio y la plantilla del estadio.
 *
 * @author Mateo Criollo
 */
@Path("partidos")
public class PartidoRecurso extends CrudRecurso<Partido> {

    @Inject
    private PartidoDao dao;

    @Inject
    private ServicioPartidos partidos;

    @Context
    private HttpServletRequest peticion;

    @GET
    @Path("disponibles")
    public List<PartidoDisponible> disponibles() throws ExcepcionServicio {
        return partidos.disponibles();
    }

    @GET
    @Path("{codigo}/localidades")
    public List<LocalidadFifa> localidades(@PathParam("codigo") String codigo) throws ExcepcionServicio {
        return partidos.localidades(codigo);
    }

    @GET
    @Path("{codigo}/mapa-estadio")
    @Protegido
    public MapaEstadio mapa(@PathParam("codigo") String codigo) throws ExcepcionServicio {
        return partidos.mapa(Sesiones.de(peticion), codigo);
    }

    @Override
    protected ServicioCrud<Partido> servicio() {
        return new ServicioCrud<>(dao, ValidadorCatalogo::partido);
    }

    @Override
    protected String clave(Partido entidad) {
        return dao.clave(entidad);
    }
}
