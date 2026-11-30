package ec.edu.monster.model;

/**
 * DTO de /api/agencias: lo que ve el navegador de cada agencia. No es una entidad.
 * A propósito NO lleva id, estado ni fecha_registro (no se exponen datos internos).
 */
public record AgenciaJson(String codigo, String nombre, String direccion, String ciudad, String telefono,
        String correo, String horario, String servicios, double latitud, double longitud) {

    public static AgenciaJson de(Agencia a) {
        return new AgenciaJson(a.getCodigo(), a.getNombre(), a.getDireccion(), a.getCiudad(), a.getTelefono(),
                a.getCorreo(), a.getHorario(), a.getServicios(),
                a.getLatitud().doubleValue(), a.getLongitud().doubleValue());
    }
}
