package ec.edu.monster.vista;

/**
 * Respuesta exitosa de todas las operaciones: {estado, codigo, mensaje, datos}.
 *
 * @author carlo
 */
public class RespuestaDto {

    public String estado = "OK";
    public String codigo = "OK-000";
    public String mensaje;
    public Object datos;

    public static RespuestaDto ok(Object datos) {
        return ok(datos, "Operación realizada correctamente");
    }

    public static RespuestaDto ok(Object datos, String mensaje) {
        RespuestaDto respuesta = new RespuestaDto();
        respuesta.mensaje = mensaje;
        respuesta.datos = datos;
        return respuesta;
    }
}
