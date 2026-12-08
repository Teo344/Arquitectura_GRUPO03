package ec.edu.monster.servicio;

import java.math.BigDecimal;
import java.util.List;

/**
 * Forma del JSON que devuelve la API REST de EurekaBank v2 (sección 4.4 del README del grupo).
 * Gson llena estas clases por nombre de campo: son el espejo de RespuestaDto del servidor, igual
 * que los Datos* de ContratoWSEureka en el escritorio SOAP. Los campos que una operación no usa
 * llegan nulos. Solo las usa ClienteRESTEureka.
 */
final class ContratoRESTEureka {

    private ContratoRESTEureka() {
    }

    /** Cuerpo de toda respuesta: estado OK y código OK-000, o estado ERROR con el código del error. */
    static class Respuesta {

        String estado;
        String codigo;
        String mensaje;
        String token;
        String expiraEn;
        String rol;
        String codigoCliente;
        String codigoEmpleado;
        String nombreEmpleado;
        String codigoSucursal;
        String sucursal;
        DatosCuenta cuenta;
        List<DatosMovimiento> movimientos;
        BigDecimal nuevoSaldo;
        Integer numeroMovimiento;
        Integer numeroMovimientoDestino;
        List<DatosCuenta> cuentas;
        List<DatosTotalMoneda> totales;
        DatosConversion conversion;
        List<DatosSaldoConvertido> saldosConvertidos;
        BigDecimal totalConvertido;
        String advertencia;
        List<DatosAgencia> agencias;
        DatosRuta ruta;
        List<DatosEstablecimiento> establecimientos;
        DatosEstablecimiento establecimiento;
        DatosCodigoQR qr;
        String imagenQR;
        DatosPago pago;
        List<DatosPago> pagos;
        DatosResumenCobros cobros;
    }

    static class DatosCuenta {

        String codigo;
        String titular;
        String moneda;
        BigDecimal saldo;
        String estado;
        String sucursal;
        String fechaCreacion;
    }

    static class DatosMovimiento {

        Integer numero;
        String fecha;
        String tipo;
        String accion;
        BigDecimal importe;
        String cuentaReferencia;
    }

    static class DatosTotalMoneda {

        String moneda;
        BigDecimal total;
    }

    static class DatosConversion {

        BigDecimal importe;
        String monedaOrigen;
        String monedaDestino;
        BigDecimal tasa;
        String fechaTasa;
        BigDecimal importeConvertido;
        String proveedor;
        Boolean desdeCache;
        String advertencia;
    }

    static class DatosSaldoConvertido {

        String cuenta;
        String moneda;
        BigDecimal saldo;
        String monedaDestino;
        BigDecimal saldoConvertido;
        BigDecimal tasa;
    }

    static class DatosAgencia {

        String codigo;
        String nombre;
        String direccion;
        String ciudad;
        String telefono;
        String correo;
        BigDecimal latitud;
        BigDecimal longitud;
        String horario;
        String servicios;
    }

    static class DatosRuta {

        DatosAgencia agencia;
        BigDecimal latitudOrigen;
        BigDecimal longitudOrigen;
        String proveedor;
        int indiceMasRapida;
        int indiceMasCorta;
        List<DatosAlternativa> alternativas;
    }

    static class DatosAlternativa {

        double distanciaMetros;
        double duracionSegundos;
        List<DatosPunto> puntos;
        List<DatosPaso> pasos;
    }

    static class DatosPunto {

        double latitud;
        double longitud;
    }

    static class DatosPaso {

        String instruccion;
        double distanciaMetros;
    }

    static class DatosCodigoQR {

        long id;
        long idEstablecimiento;
        String token;
        String contenido;
        String estado;
        String fechaCreacion;
        String fechaExpiracion;
        boolean expirado;
    }

    static class DatosEstablecimiento {

        long id;
        String nombre;
        String ruc;
        String direccion;
        String telefono;
        String correo;
        String cuentaReceptora;
        String moneda;
        String estado;
        List<DatosCodigoQR> codigos;
        Integer cobros;
        BigDecimal totalCobrado;
    }

    static class DatosPago {

        String referencia;
        String fechaPago;
        String codigoCliente;
        String cliente;
        String cuentaOrigen;
        long idEstablecimiento;
        String nombreEstablecimiento;
        String cuentaDestino;
        String token;
        BigDecimal importe;
        String moneda;
        String estado;
        Integer movDebito;
        Integer movCredito;
    }

    static class DatosResumenCobros {

        int cantidad;
        BigDecimal total;
        List<DatosEstablecimiento> establecimientos;
        List<DatosPago> pagos;
    }
}
