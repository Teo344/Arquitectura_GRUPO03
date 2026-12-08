package ec.edu.monster.vista;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Respuesta exitosa de todas las operaciones (estado OK, código OK-000). Los campos que no aplican
 * a la operación quedan nulos y no se serializan; los errores viajan como SOAPFault con
 * ErrorServicio {codigo, mensaje}. Los campos de cada operación están documentados en la sección
 * 4.4 de PARCIAL2/README_EUREKABANK_JAVA_BDDNUBE.md.
 *
 * @author carlo
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "respuesta", propOrder = {"estado", "codigo", "mensaje", "token", "expiraEn", "rol",
    "codigoCliente", "codigoEmpleado", "nombreEmpleado", "codigoSucursal", "sucursal", "cuenta", "movimientos",
    "nuevoSaldo", "numeroMovimiento", "numeroMovimientoDestino", "cuentas", "totales", "conversion",
    "saldosConvertidos", "totalConvertido", "advertencia", "agencias", "ruta", "establecimientos",
    "establecimiento", "qr", "imagenQR", "pago", "pagos", "cobros"})
public class RespuestaDto {

    public String estado;
    public String codigo;
    public String mensaje;

    // RF-01: sesión. nombreEmpleado es el nombre del usuario (empleado o cliente).
    public String token;
    public String expiraEn;
    public String rol;
    public String codigoCliente;
    public String codigoEmpleado;
    public String nombreEmpleado;
    public String codigoSucursal;
    public String sucursal;

    // RF-03 a RF-07
    public CuentaDto cuenta;
    @XmlElementWrapper(name = "movimientos")
    @XmlElement(name = "movimiento")
    public List<MovimientoDto> movimientos;
    public BigDecimal nuevoSaldo;
    public Integer numeroMovimiento;
    public Integer numeroMovimientoDestino;

    // RF-08: mis cuentas
    @XmlElementWrapper(name = "cuentas")
    @XmlElement(name = "cuenta")
    public List<CuentaDto> cuentas;
    @XmlElementWrapper(name = "totales")
    @XmlElement(name = "totalMoneda")
    public List<TotalMonedaDto> totales;

    // RF-09 y RF-10: conversión
    public ConversionDto conversion;
    @XmlElementWrapper(name = "saldosConvertidos")
    @XmlElement(name = "cuentaConvertida")
    public List<SaldoConvertidoDto> saldosConvertidos;
    public BigDecimal totalConvertido;
    public String advertencia;

    // RF-11 y RF-12: agencias y ruta
    @XmlElementWrapper(name = "agencias")
    @XmlElement(name = "agencia")
    public List<AgenciaDto> agencias;
    public RutaDto ruta;

    // RF-13 a RF-19: comercios, QR y pagos
    @XmlElementWrapper(name = "establecimientos")
    @XmlElement(name = "establecimiento")
    public List<EstablecimientoDto> establecimientos;
    public EstablecimientoDto establecimiento;
    public CodigoQRDto qr;
    public String imagenQR;
    public PagoDto pago;
    @XmlElementWrapper(name = "pagos")
    @XmlElement(name = "pago")
    public List<PagoDto> pagos;
    public ResumenCobrosDto cobros;
}
