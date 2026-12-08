package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;
import java.util.List;

/**
 * Comercio que cobra con QR (RF-13, RF-15, RF-19). codigos: sus QR (solo en listarEstablecimientos); cobros y totalCobrado: solo en cobrosRecibidos.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"id", "nombre", "ruc", "direccion", "telefono", "correo", "cuentaReceptora", "moneda", "estado", "codigos", "cobros", "totalCobrado"})
public class EstablecimientoDto {

    public long id;
    public String nombre;
    public String ruc;
    public String direccion;
    public String telefono;
    public String correo;
    public String cuentaReceptora;
    public String moneda;
    public String estado;
    public List<CodigoQRDto> codigos;
    public Integer cobros;
    public BigDecimal totalCobrado;
}
