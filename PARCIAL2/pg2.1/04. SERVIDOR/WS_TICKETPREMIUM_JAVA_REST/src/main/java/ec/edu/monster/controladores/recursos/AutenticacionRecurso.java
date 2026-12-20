package ec.edu.monster.controladores.recursos;

import ec.edu.monster.seguridad.ManejadorAutenticacion;
import ec.edu.monster.seguridad.Protegido;
import ec.edu.monster.servicios.ServicioAutenticacion;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.SolicitudClienteDto;
import ec.edu.monster.vista.SolicitudLoginDto;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.HttpHeaders;

/**
 * Sesiones.
 * <pre>
 *   POST /api/autenticacion/login   {usuario, clave}: cédula o correo
 *   POST /api/autenticacion/registro {cedula, nombre, apellido, fechaNacimiento, genero, telefono, email, clave}
 *   POST /api/autenticacion/logout
 *   GET  /api/autenticacion/sesion
 * </pre>
 *
 * @author carlo
 */
@Path("autenticacion")
@RequestScoped
public class AutenticacionRecurso extends RecursoBase {

    @Inject
    private ServicioAutenticacion servicio;

    @POST
    @Path("login")
    public RespuestaDto login(SolicitudLoginDto solicitud) {
        return RespuestaDto.ok(servicio.iniciarSesion(cuerpo(solicitud)), "Sesión iniciada");
    }

    @POST
    @Path("registro")
    public RespuestaDto registrar(SolicitudClienteDto solicitud) {
        return RespuestaDto.ok(servicio.registrar(cuerpo(solicitud)), "Cliente registrado");
    }

    @POST
    @Path("logout")
    @Protegido
    public RespuestaDto logout(@HeaderParam(HttpHeaders.AUTHORIZATION) String autorizacion) {
        servicio.cerrarSesion(ManejadorAutenticacion.leerToken(autorizacion));
        return RespuestaDto.ok(null, "Sesión cerrada");
    }

    @GET
    @Path("sesion")
    @Protegido
    public RespuestaDto sesionActual() {
        return RespuestaDto.ok(Mapeador.sesion(sesion()));
    }
}
