package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;

/**
 * Código QR de un comercio (RF-13). contenido es el texto del QR: EUREKABANK|PAY|<token>. Fechas en ISO.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"id", "idEstablecimiento", "token", "contenido", "estado", "fechaCreacion", "fechaExpiracion", "expirado"})
public class CodigoQRDto {

    public long id;
    public long idEstablecimiento;
    public String token;
    public String contenido;
    public String estado;
    public String fechaCreacion;
    public String fechaExpiracion;
    public boolean expirado;
}
