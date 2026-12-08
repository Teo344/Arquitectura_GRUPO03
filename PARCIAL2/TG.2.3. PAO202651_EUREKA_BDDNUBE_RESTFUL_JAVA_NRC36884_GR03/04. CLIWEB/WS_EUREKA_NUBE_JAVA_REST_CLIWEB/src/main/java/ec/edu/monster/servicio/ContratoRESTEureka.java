package ec.edu.monster.servicio;
import java.math.BigDecimal;
import java.util.List;
/** Campos JSON del contrato congelado del servidor REST. */
public interface ContratoRESTEureka {
    class Respuesta {

        public String estado;
        public String codigo;
        public String mensaje;
        public String token;
        public String expiraEn;
        public String rol;
        public String codigoCliente;
        public String codigoEmpleado;
        public String nombreEmpleado;
        public String codigoSucursal;
        public String sucursal;
        public DatosCuenta cuenta;


        public List<DatosMovimiento> movimientos;
        public BigDecimal nuevoSaldo;
        public Integer numeroMovimiento;
        public Integer numeroMovimientoDestino;


        public List<DatosCuenta> cuentas;


        public List<DatosTotalMoneda> totales;
        public DatosConversion conversion;


        public List<DatosSaldoConvertido> saldosConvertidos;
        public BigDecimal totalConvertido;
        public String advertencia;


        public List<DatosAgencia> agencias;
        public DatosRuta ruta;


        public List<DatosEstablecimiento> establecimientos;
        public DatosEstablecimiento establecimiento;
        public DatosCodigoQR qr;
        public String imagenQR;
        public DatosPago pago;


        public List<DatosPago> pagos;
        public DatosResumenCobros cobros;
    }


    class DatosCuenta {

        public String codigo;
        public String titular;
        public String moneda;
        public BigDecimal saldo;
        public String estado;
        public String sucursal;
        public String fechaCreacion;
    }


    class DatosMovimiento {

        public Integer numero;
        public String fecha;
        public String tipo;
        public String accion;
        public BigDecimal importe;
        public String cuentaReferencia;
    }


    class DatosTotalMoneda {

        public String moneda;
        public BigDecimal total;
    }


    class DatosConversion {

        public BigDecimal importe;
        public String monedaOrigen;
        public String monedaDestino;
        public BigDecimal tasa;
        public String fechaTasa;
        public BigDecimal importeConvertido;
        public String proveedor;
        public Boolean desdeCache;
        public String advertencia;
    }


    class DatosSaldoConvertido {

        public String cuenta;
        public String moneda;
        public BigDecimal saldo;
        public String monedaDestino;
        public BigDecimal saldoConvertido;
        public BigDecimal tasa;
    }


    class DatosAgencia {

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


    class DatosRuta {

        public DatosAgencia agencia;
        public BigDecimal latitudOrigen;
        public BigDecimal longitudOrigen;
        public String proveedor;
        public int indiceMasRapida;
        public int indiceMasCorta;


        public List<DatosAlternativa> alternativas;
    }


    class DatosAlternativa {

        public double distanciaMetros;
        public double duracionSegundos;


        public List<DatosPunto> puntos;


        public List<DatosPaso> pasos;
    }


    class DatosPunto {

        public double latitud;
        public double longitud;
    }


    class DatosPaso {

        public String instruccion;
        public double distanciaMetros;
    }


    class DatosCodigoQR {

        public long id;
        public long idEstablecimiento;
        public String token;
        public String contenido;
        public String estado;
        public String fechaCreacion;
        public String fechaExpiracion;
        public boolean expirado;
    }


    class DatosEstablecimiento {

        public long id;
        public String nombre;
        public String ruc;
        public String direccion;
        public String telefono;
        public String correo;
        public String cuentaReceptora;
        public String moneda;
        public String estado;


        public List<DatosCodigoQR> codigos;
        public Integer cobros;
        public BigDecimal totalCobrado;
    }


    class DatosPago {

        public String referencia;
        public String fechaPago;
        public String codigoCliente;
        public String cliente;
        public String cuentaOrigen;
        public long idEstablecimiento;
        public String nombreEstablecimiento;
        public String cuentaDestino;
        public String token;
        public BigDecimal importe;
        public String moneda;
        public String estado;
        public Integer movDebito;
        public Integer movCredito;
    }


    class DatosResumenCobros {

        public int cantidad;
        public BigDecimal total;


        public List<DatosEstablecimiento> establecimientos;


        public List<DatosPago> pagos;
    }
}
