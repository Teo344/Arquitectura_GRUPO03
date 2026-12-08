package ec.edu.monster.vista;

/**
 * Cuerpo JSON de POST /api/autenticacion/login. tipo: CAJERO (empleado) o CLIENTE (banca en
 * línea). equipo es opcional: el nombre del equipo del cliente para logsession.
 *
 * @author carlo
 */
public class CredencialesDto {

    public String tipo;
    public String usuario;
    public String clave;
    public String equipo;
}
