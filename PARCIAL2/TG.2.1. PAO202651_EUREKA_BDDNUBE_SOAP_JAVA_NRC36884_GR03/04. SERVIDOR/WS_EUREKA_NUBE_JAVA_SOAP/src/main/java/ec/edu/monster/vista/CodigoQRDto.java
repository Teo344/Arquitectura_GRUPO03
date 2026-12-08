package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Código QR de un comercio (RF-13). contenido es el texto del QR: EUREKABANK|PAY|<token>. Fechas en ISO.
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "codigoQR", propOrder = {"id", "idEstablecimiento", "token", "contenido", "estado", "fechaCreacion", "fechaExpiracion", "expirado"})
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
