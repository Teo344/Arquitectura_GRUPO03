using System.ServiceModel;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio;

// Copia (la misma de la consola) del contrato SOAP congelado (sección 4.2 de README_EUREKABANK_DOTNET_BDDNUBE.md). Mismo namespace y
// mismos nombres de operaciones y parámetros que los servidores Java. Todas responden RespuestaDto
// con el elemento <return>; los errores son SOAP Fault con detalle ErrorServicio {codigo, mensaje}.
// El token de sesión va en la cabecera SOAP <token> (salvo en iniciarSesion).

[ServiceContract(Name = "AutenticacionWS", Namespace = Contrato.Namespace)]
public interface IAutenticacionWS
{
    /// <summary>RF-01. tipo: EMPLEADO (rol ADMINISTRADOR o CAJERO) o CLIENTE.</summary>
    [OperationContract(Name = "iniciarSesion")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto IniciarSesion(string tipo, string usuario, string clave, string equipo);

    /// <summary>RF-02. Lee el token de la cabecera.</summary>
    [OperationContract(Name = "cerrarSesion")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto CerrarSesion();
}

[ServiceContract(Name = "CuentaWS", Namespace = Contrato.Namespace)]
public interface ICuentaWS
{
    [OperationContract(Name = "consultarCuenta")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ConsultarCuenta(string cuenta);

    [OperationContract(Name = "consultarMovimientos")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ConsultarMovimientos(string cuenta);

    [OperationContract(Name = "listarMisCuentas")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ListarMisCuentas();
}

[ServiceContract(Name = "TransaccionWS", Namespace = Contrato.Namespace)]
public interface ITransaccionWS
{
    [OperationContract(Name = "depositar")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto Depositar(string cuenta, decimal? importe);

    [OperationContract(Name = "retirar")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto Retirar(string cuenta, decimal? importe);

    [OperationContract(Name = "transferir")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto Transferir(string cuentaOrigen, string cuentaDestino, decimal? importe);
}

[ServiceContract(Name = "ConversionWS", Namespace = Contrato.Namespace)]
public interface IConversionWS
{
    [OperationContract(Name = "convertir")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto Convertir(decimal? importe, string monedaOrigen, string monedaDestino);

    [OperationContract(Name = "convertirSaldos")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ConvertirSaldos(string monedaDestino);
}

[ServiceContract(Name = "AgenciaWS", Namespace = Contrato.Namespace)]
public interface IAgenciaWS
{
    [OperationContract(Name = "listarAgencias")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ListarAgencias();

    [OperationContract(Name = "calcularRuta")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto CalcularRuta(string codigoAgencia, decimal? latitud, decimal? longitud);

    [OperationContract(Name = "agenciaMasConveniente")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto AgenciaMasConveniente(decimal? latitud, decimal? longitud);
}

[ServiceContract(Name = "ClienteWS", Namespace = Contrato.Namespace)]
public interface IClienteWS
{
    /// <summary>RF-14. El elemento cliente lleva además usuario y clave.</summary>
    [OperationContract(Name = "registrarCliente")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto RegistrarCliente(ClienteDto cliente);

    [OperationContract(Name = "listarClientes")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ListarClientes(string filtro);

    [OperationContract(Name = "consultarCliente")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ConsultarCliente(string codigo);
}

[ServiceContract(Name = "PagoQRWS", Namespace = Contrato.Namespace)]
public interface IPagoQRWS
{
    [OperationContract(Name = "listarEstablecimientos")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ListarEstablecimientos();

    [OperationContract(Name = "registrarEstablecimiento")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto RegistrarEstablecimiento(EstablecimientoDto establecimiento);

    /// <summary>estado: ACTIVO o INACTIVO.</summary>
    [OperationContract(Name = "cambiarEstadoEstablecimiento")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto CambiarEstadoEstablecimiento(long? id, string estado);

    /// <summary>RF-17. minutosVigencia de 1 a 60 (por defecto 15).</summary>
    [OperationContract(Name = "generarCobro")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto GenerarCobro(long? idEstablecimiento, decimal? importe, string concepto, int? minutosVigencia);

    [OperationContract(Name = "obtenerImagenCobro")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ObtenerImagenCobro(string tokenQR);

    /// <summary>RF-18. contenido: la URL leída del QR o solo el token.</summary>
    [OperationContract(Name = "consultarCobro")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ConsultarCobro(string contenido);

    /// <summary>RF-19. Sin importe: se cobra el que guarda el servidor.</summary>
    [OperationContract(Name = "pagarCobro")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto PagarCobro(string tokenQR, string cuentaOrigen, string claveIdempotencia);

    [OperationContract(Name = "cancelarCobro")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto CancelarCobro(string tokenQR);

    [OperationContract(Name = "consultarComprobante")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto ConsultarComprobante(string referencia);

    [OperationContract(Name = "historialPagos")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto HistorialPagos();

    /// <summary>RF-23. idEstablecimiento opcional: sin él, todos los comercios que ve la sesión.</summary>
    [OperationContract(Name = "cobrosRecibidos")]
    [FaultContract(typeof(ErrorServicio))]
    [return: MessageParameter(Name = "return")]
    RespuestaDto CobrosRecibidos(long? idEstablecimiento);
}
