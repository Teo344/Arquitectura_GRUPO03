package ec.edu.monster.servicio;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Contrato de los seis servicios SOAP publicados por WS_EUREKA_NUBE_JAVA_SOAP (AutenticacionWS,
 * CuentaWS, TransaccionWS, ConversionWS, AgenciaWS y PagoQRWS), escrito igual que su WSDL
 * (sección 4 de PARCIAL2/README_EUREKABANK_JAVA_BDDNUBE.md). El token viaja en la cabecera SOAP.
 */
public interface ContratoWSEureka {

    String ESPACIO_NOMBRES = "http://wservicios.controladores.monster.edu.ec/";

    @WebService(name = "AutenticacionWS", targetNamespace = ESPACIO_NOMBRES)
    @SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
    interface Autenticacion {

        /** tipo: CAJERO o CLIENTE. */
        @WebMethod(operationName = "iniciarSesion")
        @WebResult(name = "return")
        Respuesta iniciarSesion(
                @WebParam(name = "tipo") String tipo,
                @WebParam(name = "usuario") String usuario,
                @WebParam(name = "clave") String clave,
                @WebParam(name = "equipo") String equipo);

        @WebMethod(operationName = "cerrarSesion")
        @WebResult(name = "return")
        Respuesta cerrarSesion(
                @WebParam(name = "token", header = true) String token);
    }

    @WebService(name = "CuentaWS", targetNamespace = ESPACIO_NOMBRES)
    @SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
    interface Cuenta {

        @WebMethod(operationName = "consultarCuenta")
        @WebResult(name = "return")
        Respuesta consultarCuenta(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "cuenta") String cuenta);

        @WebMethod(operationName = "consultarMovimientos")
        @WebResult(name = "return")
        Respuesta consultarMovimientos(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "cuenta") String cuenta);

        @WebMethod(operationName = "listarMisCuentas")
        @WebResult(name = "return")
        Respuesta listarMisCuentas(
                @WebParam(name = "token", header = true) String token);
    }

    @WebService(name = "TransaccionWS", targetNamespace = ESPACIO_NOMBRES)
    @SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
    interface Transaccion {

        @WebMethod(operationName = "depositar")
        @WebResult(name = "return")
        Respuesta depositar(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "cuenta") String cuenta,
                @WebParam(name = "importe") BigDecimal importe);

        @WebMethod(operationName = "retirar")
        @WebResult(name = "return")
        Respuesta retirar(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "cuenta") String cuenta,
                @WebParam(name = "importe") BigDecimal importe);

        @WebMethod(operationName = "transferir")
        @WebResult(name = "return")
        Respuesta transferir(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "cuentaOrigen") String cuentaOrigen,
                @WebParam(name = "cuentaDestino") String cuentaDestino,
                @WebParam(name = "importe") BigDecimal importe);
    }

    @WebService(name = "ConversionWS", targetNamespace = ESPACIO_NOMBRES)
    @SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
    interface Conversion {

        @WebMethod(operationName = "convertir")
        @WebResult(name = "return")
        Respuesta convertir(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "importe") BigDecimal importe,
                @WebParam(name = "monedaOrigen") String monedaOrigen,
                @WebParam(name = "monedaDestino") String monedaDestino);

        @WebMethod(operationName = "convertirSaldos")
        @WebResult(name = "return")
        Respuesta convertirSaldos(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "monedaDestino") String monedaDestino);
    }

    @WebService(name = "AgenciaWS", targetNamespace = ESPACIO_NOMBRES)
    @SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
    interface Agencia {

        @WebMethod(operationName = "listarAgencias")
        @WebResult(name = "return")
        Respuesta listarAgencias(
                @WebParam(name = "token", header = true) String token);

        @WebMethod(operationName = "calcularRuta")
        @WebResult(name = "return")
        Respuesta calcularRuta(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "codigoAgencia") String codigoAgencia,
                @WebParam(name = "latitud") BigDecimal latitud,
                @WebParam(name = "longitud") BigDecimal longitud);
    }

    @WebService(name = "PagoQRWS", targetNamespace = ESPACIO_NOMBRES)
    @SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
    interface PagoQR {

        @WebMethod(operationName = "listarEstablecimientos")
        @WebResult(name = "return")
        Respuesta listarEstablecimientos(
                @WebParam(name = "token", header = true) String token);

        @WebMethod(operationName = "generarQR")
        @WebResult(name = "return")
        Respuesta generarQR(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "idEstablecimiento") Long idEstablecimiento);

        @WebMethod(operationName = "cambiarEstadoQR")
        @WebResult(name = "return")
        Respuesta cambiarEstadoQR(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "idQr") Long idQr,
                @WebParam(name = "estado") String estado);

        @WebMethod(operationName = "obtenerImagenQR")
        @WebResult(name = "return")
        Respuesta obtenerImagenQR(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "idQr") Long idQr);

        @WebMethod(operationName = "validarQR")
        @WebResult(name = "return")
        Respuesta validarQR(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "contenido") String contenido);

        @WebMethod(operationName = "pagarQR")
        @WebResult(name = "return")
        Respuesta pagarQR(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "tokenQR") String tokenQR,
                @WebParam(name = "cuentaOrigen") String cuentaOrigen,
                @WebParam(name = "importe") BigDecimal importe,
                @WebParam(name = "claveIdempotencia") String claveIdempotencia);

        @WebMethod(operationName = "consultarComprobante")
        @WebResult(name = "return")
        Respuesta consultarComprobante(
                @WebParam(name = "token", header = true) String token,
                @WebParam(name = "referencia") String referencia);

        @WebMethod(operationName = "historialPagos")
        @WebResult(name = "return")
        Respuesta historialPagos(
                @WebParam(name = "token", header = true) String token);

        @WebMethod(operationName = "cobrosRecibidos")
        @WebResult(name = "return")
        Respuesta cobrosRecibidos(
                @WebParam(name = "token", header = true) String token);
    }

    // Respuesta exitosa de todas las operaciones; los campos que no aplican llegan nulos
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "respuesta")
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
        @XmlElementWrapper(name = "movimientos")
        @XmlElement(name = "movimiento")
        public List<DatosMovimiento> movimientos;
        public BigDecimal nuevoSaldo;
        public Integer numeroMovimiento;
        public Integer numeroMovimientoDestino;
        @XmlElementWrapper(name = "cuentas")
        @XmlElement(name = "cuenta")
        public List<DatosCuenta> cuentas;
        @XmlElementWrapper(name = "totales")
        @XmlElement(name = "totalMoneda")
        public List<DatosTotalMoneda> totales;
        public DatosConversion conversion;
        @XmlElementWrapper(name = "saldosConvertidos")
        @XmlElement(name = "cuentaConvertida")
        public List<DatosSaldoConvertido> saldosConvertidos;
        public BigDecimal totalConvertido;
        public String advertencia;
        @XmlElementWrapper(name = "agencias")
        @XmlElement(name = "agencia")
        public List<DatosAgencia> agencias;
        public DatosRuta ruta;
        @XmlElementWrapper(name = "establecimientos")
        @XmlElement(name = "establecimiento")
        public List<DatosEstablecimiento> establecimientos;
        public DatosEstablecimiento establecimiento;
        public DatosCodigoQR qr;
        public String imagenQR;
        public DatosPago pago;
        @XmlElementWrapper(name = "pagos")
        @XmlElement(name = "pago")
        public List<DatosPago> pagos;
        public DatosResumenCobros cobros;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "cuenta")
    class DatosCuenta {

        public String codigo;
        public String titular;
        public String moneda;
        public BigDecimal saldo;
        public String estado;
        public String sucursal;
        public String fechaCreacion;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "movimiento")
    class DatosMovimiento {

        public Integer numero;
        public String fecha;
        public String tipo;
        public String accion;
        public BigDecimal importe;
        public String cuentaReferencia;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "totalMoneda")
    class DatosTotalMoneda {

        public String moneda;
        public BigDecimal total;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "conversion")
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

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "saldoConvertido")
    class DatosSaldoConvertido {

        public String cuenta;
        public String moneda;
        public BigDecimal saldo;
        public String monedaDestino;
        public BigDecimal saldoConvertido;
        public BigDecimal tasa;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "agencia")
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

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "ruta")
    class DatosRuta {

        public DatosAgencia agencia;
        public BigDecimal latitudOrigen;
        public BigDecimal longitudOrigen;
        public String proveedor;
        public int indiceMasRapida;
        public int indiceMasCorta;
        @XmlElementWrapper(name = "alternativas")
        @XmlElement(name = "alternativa")
        public List<DatosAlternativa> alternativas;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "alternativa")
    class DatosAlternativa {

        public double distanciaMetros;
        public double duracionSegundos;
        @XmlElementWrapper(name = "puntos")
        @XmlElement(name = "punto")
        public List<DatosPunto> puntos;
        @XmlElementWrapper(name = "pasos")
        @XmlElement(name = "paso")
        public List<DatosPaso> pasos;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "punto")
    class DatosPunto {

        public double latitud;
        public double longitud;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "paso")
    class DatosPaso {

        public String instruccion;
        public double distanciaMetros;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "codigoQR")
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

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "establecimiento")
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
        @XmlElementWrapper(name = "codigos")
        @XmlElement(name = "codigoQR")
        public List<DatosCodigoQR> codigos;
        public Integer cobros;
        public BigDecimal totalCobrado;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "pago")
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

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "resumenCobros")
    class DatosResumenCobros {

        public int cantidad;
        public BigDecimal total;
        @XmlElementWrapper(name = "establecimientos")
        @XmlElement(name = "establecimiento")
        public List<DatosEstablecimiento> establecimientos;
        @XmlElementWrapper(name = "pagos")
        @XmlElement(name = "pago")
        public List<DatosPago> pagos;
    }
}
