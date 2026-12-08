package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;

/**
 * Agencia activa con coordenadas válidas (RF-11). Latitud y longitud en grados decimales (WGS84).
 *
 * @author carlo
 */
@JsonbPropertyOrder({"codigo", "nombre", "direccion", "ciudad", "telefono", "correo", "latitud", "longitud", "horario", "servicios"})
public class AgenciaDto {

    public String codigo;
    public String nombre;
    public String direccion;
    public String ciudad;
    public String telefono;
    public String correo;
    public BigDecimal latitud;
    public BigDecimal longitud;
    public String horario;
    public String servicios;
}
