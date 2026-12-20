package ec.edu.monster.servicio;

import com.google.gson.JsonElement;
import java.math.BigDecimal;
import java.util.List;

/**
 * Contrato de WS_TICKETPREMIUM_JAVA_REST (/api): el sobre de todas las respuestas y los datos JSON
 * que viajan en "datos". Los campos tienen el mismo nombre que en el servidor.
 *
 * @author Antonio Revilla
 */
interface ContratoRESTTicketPremium {

    /** {estado, codigo, mensaje, datos} o, si hay error, {estado, codigo, mensaje, detalles}. */
    class Respuesta {

        public String estado;
        public String codigo;
        public String mensaje;
        public JsonElement datos;
        public List<String> detalles;
    }

    class DatosSesion {

        public String token;
        public String expiraEn;
        public String cedula;
        public String nombre;
        public String email;
        public String rol;
    }

    /** Del catálogo de venta (con localidades) o del CRUD. */
    class DatosPartido {

        public String codigo;
        public String equipoLocal;
        public String equipoVisitante;
        public String fechaHora;
        public String estadioCodigo;
        public String estadio;
        public String ciudad;
        public List<DatosLocalidadVenta> localidades;
    }

    class DatosLocalidadVenta {

        public String codigo;
        public String codigoFifa;
        public String descripcion;
        public BigDecimal precio;
        public Integer disponibilidad;
        public int asientos;
        public int libres;
        public List<DatosAsiento> mapa;
    }

    class DatosAsiento {

        public String codigo;
        public String fila;
        public int numero;
        public String estado;
        public Boolean mio;
        public String factura;
        public String clienteCedula;
        public String cliente;
        public String ocupanteNombre;
        public String ocupanteCedula;
    }

    class DatosMapa {

        public DatosPartido partido;
        public List<DatosLocalidadVenta> localidades;
        public String aviso;
    }

    class DatosCarrito {

        public List<DatosItem> items;
        public int cantidad;
        public BigDecimal subtotal;
        public String venceEn;
    }

    class DatosItem {

        public String asiento;
        public String fila;
        public int numero;
        public String localidad;
        public String partidoCodigo;
        public String partido;
        public String fechaPartido;
        public String estadio;
        public BigDecimal precio;
        public String venceEn;
    }

    class DatosTotales {

        public BigDecimal subtotal;
        public BigDecimal descuento;
        public BigDecimal iva;
        public BigDecimal total;
    }

    class DatosSimulacion {

        public String clienteCedula;
        public String cliente;
        public String formaPago;
        public Integer plazoMeses;
        public List<DatosItem> items;
        public DatosTotales totales;
        public DatosEvaluacion credito;
        public DatosTotalConvertido conversion;
    }

    class DatosEvaluacion {

        public boolean sujetoCredito;
        public List<String> motivos;
        public BigDecimal montoMaximo;
        public boolean alcanza;
        public DatosCredito simulacion;
    }

    class DatosCredito {

        public int codigo;
        public String cedula;
        public String cliente;
        public BigDecimal monto;
        public int plazoMeses;
        public BigDecimal tasaAnual;
        public BigDecimal cuota;
        public String fechaAprobacion;
        public String estado;
        public String referencia;
        public BigDecimal totalIntereses;
        public BigDecimal totalPagar;
        public int cuotasPagadas;
        public BigDecimal saldoPendiente;
        public List<DatosCuota> cuotas;
    }

    class DatosCuota {

        public int numero;
        public BigDecimal valorCuota;
        public BigDecimal interesPagado;
        public BigDecimal capitalPagado;
        public BigDecimal saldo;
        public String fechaPago;
        public boolean pagada;
        public String fechaCancelacion;
    }

    class DatosCuenta {

        public String numero;
        public String tipo;
        public BigDecimal saldo;
    }

    class DatosFactura {

        public String numero;
        public String fecha;
        public String clienteCedula;
        public String cliente;
        public String formaPago;
        public String estado;
        public BigDecimal subtotal;
        public BigDecimal descuento;
        public BigDecimal iva;
        public BigDecimal total;
        public String vendedorCedula;
        public Integer plazoMeses;
        public List<DatosDetalle> detalles;
        public DatosCredito credito;
        public DatosQR qr;
        public DatosTotalConvertido conversion;
        public String aviso;
    }

    class DatosDetalle {

        public String asiento;
        public String fila;
        public int numero;
        public String partidoCodigo;
        public String partido;
        public String fechaPartido;
        public String estadio;
        public String localidad;
        public BigDecimal precioUnitario;
        public String ocupanteNombre;
        public String ocupanteCedula;
    }

    class DatosQR {

        public String token;
        public String venceEn;
        public String estado;
    }

    class DatosCobroQR {

        public String token;
        public String factura;
        public String estadoFactura;
        public String cliente;
        public String beneficiario;
        public BigDecimal importe;
        public String concepto;
        public String estado;
        public String fechaVencimiento;
        public String contenidoQr;
    }

    class DatosPagoQR {

        public String token;
        public String factura;
        public String estadoFactura;
        public String cuentaOrigen;
        public BigDecimal importe;
        public BigDecimal saldoCuentaOrigen;
        public String fecha;
    }

    /** Los totales de una simulación o factura en otra moneda. */
    class DatosTotalConvertido {

        public String moneda;
        public BigDecimal tasa;
        public String fecha;
        public String proveedor;
        public String aviso;
        public DatosTotales totales;
    }

    class DatosConversion {

        public String origen;
        public String destino;
        public BigDecimal tasa;
        public BigDecimal importe;
        public BigDecimal convertido;
        public String fecha;
        public String proveedor;
        public String aviso;
    }

    class DatosMonedas {

        public List<DatosMoneda> detalle;
    }

    class DatosMoneda {

        public String codigo;
        public String nombre;
        public String simbolo;
    }

    class DatosPais {

        public String codigo;
        public String nombre;
        public String continente;
    }

    class DatosEstadio {

        public String codigo;
        public String nombre;
        public String ciudad;
        public Integer capacidadTotal;
        public String paisCodigo;
        public String pais;
        public BigDecimal latitud;
        public BigDecimal longitud;
        public DatosPuntoPartida puntoPartida;
    }

    class DatosPuntoPartida {

        public String nombre;
        public BigDecimal latitud;
        public BigDecimal longitud;
    }

    class DatosLocalidad {

        public String codigo;
        public String descripcion;
        public Integer capacidad;
        public BigDecimal precioBase;
        public String estadioCodigo;
    }

    class DatosCliente {

        public String cedula;
        public String nombre;
        public String apellido;
        public String fechaNacimiento;
        public String genero;
        public String telefono;
        public String email;
        public String rol;
        public String estado;
    }

    class DatosReporte {

        public DatosPartido partido;
        public List<DatosVenta> localidades;
        public int totalAsientos;
        public int totalVendidos;
        public BigDecimal totalRecaudado;
    }

    class DatosVenta {

        public String localidad;
        public String descripcion;
        public int asientos;
        public int vendidos;
        public int reservados;
        public BigDecimal recaudado;
    }

    class DatosRuta {

        public DatosEstadio estadio;
        public BigDecimal origenLatitud;
        public BigDecimal origenLongitud;
        public List<DatosAlternativa> alternativas;
        public int indiceMasRapida;
        public int indiceMasCorta;
        public String proveedor;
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
}
