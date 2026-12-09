using System.Diagnostics;
using CoreWCF;
using CoreWCF.Channels;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using EurekaNube.Nucleo.Servicios;
using WS_EUREKA_NUBE_DOTNET_SOAP.Seguridad;

namespace WS_EUREKA_NUBE_DOTNET_SOAP.Controladores;

/// <summary>
/// Apoyo de las fachadas: toman la sesión que dejó ManejadorAutenticacion y convierten la
/// ExcepcionServicio del núcleo en FaultException&lt;ErrorServicio&gt;. Ninguna fachada tiene lógica de
/// negocio: solo llaman al núcleo y a Respuestas.
/// </summary>
public static class Fachada
{
    public static RespuestaDto Ejecutar(Func<RespuestaDto> operacion)
    {
        try
        {
            return operacion();
        }
        catch (ExcepcionServicio e)
        {
            throw Fault(e.Error);
        }
        catch (FaultException)
        {
            throw;
        }
        catch (Exception e)
        {
            Trace.TraceError("Error no controlado: {0}", e);
            throw Fault(CodigoError.Sys001);
        }
    }

    public static FaultException<ErrorServicio> Fault(CodigoError error) =>
        new(new ErrorServicio(error), new FaultReason(error.Mensaje), new FaultCode("Server"), null);

    public static Sesion? Sesion() =>
        OperationContext.Current?.IncomingMessageProperties.TryGetValue(ManejadorAutenticacion.PropiedadSesion, out object? valor) == true
            ? valor as Sesion
            : null;

    public static string? Ip() =>
        OperationContext.Current?.IncomingMessageProperties.TryGetValue(RemoteEndpointMessageProperty.Name, out object? valor) == true
            && valor is RemoteEndpointMessageProperty remoto ? remoto.Address : null;
}

/// <summary>Servicio público: el inicio de sesión no lleva token; el cierre lo lee de la cabecera.</summary>
public class AutenticacionWS : IAutenticacionWS
{
    private readonly ServicioAutenticacion servicio = new();

    public RespuestaDto IniciarSesion(string tipo, string usuario, string clave, string equipo) =>
        Fachada.Ejecutar(() => Respuestas.DeSesion(servicio.IniciarSesion(tipo, usuario, clave, Fachada.Ip(), equipo)));

    public RespuestaDto CerrarSesion() => Fachada.Ejecutar(() =>
    {
        servicio.CerrarSesion(ManejadorAutenticacion.LeerToken(OperationContext.Current.IncomingMessageHeaders));
        return Respuestas.DeCierreSesion();
    });
}

[Protegido]
public class CuentaWS : ICuentaWS
{
    private readonly ServicioCuenta servicio = new();

    public RespuestaDto ConsultarCuenta(string cuenta) =>
        Fachada.Ejecutar(() => Respuestas.DeCuenta(servicio.ConsultarCuenta(Fachada.Sesion(), cuenta)));

    public RespuestaDto ConsultarMovimientos(string cuenta) =>
        Fachada.Ejecutar(() => Respuestas.DeMovimientos(servicio.ConsultarMovimientos(Fachada.Sesion(), cuenta)));

    public RespuestaDto ListarMisCuentas() =>
        Fachada.Ejecutar(() => Respuestas.DeMisCuentas(servicio.ListarMisCuentas(Fachada.Sesion())));
}

[Protegido]
public class TransaccionWS : ITransaccionWS
{
    private readonly ServicioTransaccion servicio = new();

    public RespuestaDto Depositar(string cuenta, decimal? importe) => Fachada.Ejecutar(() =>
        Respuestas.DeTransaccion("Depósito registrado", servicio.Depositar(Fachada.Sesion(), cuenta, importe)));

    public RespuestaDto Retirar(string cuenta, decimal? importe) => Fachada.Ejecutar(() =>
        Respuestas.DeTransaccion("Retiro registrado", servicio.Retirar(Fachada.Sesion(), cuenta, importe)));

    public RespuestaDto Transferir(string cuentaOrigen, string cuentaDestino, decimal? importe) => Fachada.Ejecutar(() =>
        Respuestas.DeTransaccion("Transferencia registrada",
            servicio.Transferir(Fachada.Sesion(), cuentaOrigen, cuentaDestino, importe)));
}

[Protegido]
public class ConversionWS : IConversionWS
{
    private static readonly ServicioConversion Servicio = new();

    public RespuestaDto Convertir(decimal? importe, string monedaOrigen, string monedaDestino) =>
        Fachada.Ejecutar(() => Respuestas.DeConversion(Servicio.Convertir(Fachada.Sesion(), importe, monedaOrigen, monedaDestino)));

    public RespuestaDto ConvertirSaldos(string monedaDestino) =>
        Fachada.Ejecutar(() => Respuestas.DeSaldosConvertidos(Servicio.ConvertirSaldos(Fachada.Sesion(), monedaDestino)));
}

[Protegido]
public class AgenciaWS : IAgenciaWS
{
    private static readonly ServicioAgencia Servicio = new();

    public RespuestaDto ListarAgencias() =>
        Fachada.Ejecutar(() => Respuestas.DeAgencias(Servicio.ListarAgencias(Fachada.Sesion())));

    public RespuestaDto CalcularRuta(string codigoAgencia, decimal? latitud, decimal? longitud) =>
        Fachada.Ejecutar(() => Respuestas.DeRuta(Servicio.CalcularRuta(Fachada.Sesion(), codigoAgencia, latitud, longitud)));

    public RespuestaDto AgenciaMasConveniente(decimal? latitud, decimal? longitud) =>
        Fachada.Ejecutar(() => Respuestas.DeMasConveniente(Servicio.MasConveniente(Fachada.Sesion(), latitud, longitud)));
}

[Protegido]
public class ClienteWS : IClienteWS
{
    private readonly ServicioCliente servicio = new();

    public RespuestaDto RegistrarCliente(ClienteDto cliente) =>
        Fachada.Ejecutar(() => Respuestas.DeCliente("Cliente registrado", servicio.RegistrarCliente(Fachada.Sesion(), cliente)));

    public RespuestaDto ListarClientes(string filtro) =>
        Fachada.Ejecutar(() => Respuestas.DeClientes(servicio.ListarClientes(Fachada.Sesion(), filtro)));

    public RespuestaDto ConsultarCliente(string codigo) =>
        Fachada.Ejecutar(() => Respuestas.DeCliente("Cliente consultado", servicio.ConsultarCliente(Fachada.Sesion(), codigo)));
}

[Protegido]
public class PagoQRWS : IPagoQRWS
{
    private readonly ServicioComercio comercios = new();
    private readonly ServicioPagoQR pagos = new();

    public RespuestaDto ListarEstablecimientos() =>
        Fachada.Ejecutar(() => Respuestas.DeEstablecimientos(comercios.ListarEstablecimientos(Fachada.Sesion())));

    public RespuestaDto RegistrarEstablecimiento(EstablecimientoDto establecimiento) => Fachada.Ejecutar(() =>
        Respuestas.DeEstablecimiento("Comercio registrado", comercios.RegistrarEstablecimiento(Fachada.Sesion(), establecimiento)));

    public RespuestaDto CambiarEstadoEstablecimiento(long? id, string estado) => Fachada.Ejecutar(() =>
        Respuestas.DeEstablecimiento("Estado del comercio actualizado",
            comercios.CambiarEstadoEstablecimiento(Fachada.Sesion(), id, estado)));

    public RespuestaDto GenerarCobro(long? idEstablecimiento, decimal? importe, string concepto, int? minutosVigencia) =>
        Fachada.Ejecutar(() => Respuestas.DeCobro("Cobro QR generado",
            pagos.GenerarCobro(Fachada.Sesion(), idEstablecimiento, importe, concepto, minutosVigencia)));

    public RespuestaDto ObtenerImagenCobro(string tokenQR) =>
        Fachada.Ejecutar(() => Respuestas.DeImagenCobro(pagos.ObtenerImagenCobro(Fachada.Sesion(), tokenQR)));

    public RespuestaDto ConsultarCobro(string contenido) =>
        Fachada.Ejecutar(() => Respuestas.DeCobro("Cobro consultado", pagos.ConsultarCobro(Fachada.Sesion(), contenido)));

    public RespuestaDto PagarCobro(string tokenQR, string cuentaOrigen, string claveIdempotencia) => Fachada.Ejecutar(() =>
        Respuestas.DePago("Pago realizado", pagos.PagarCobro(Fachada.Sesion(), tokenQR, cuentaOrigen, claveIdempotencia)));

    public RespuestaDto CancelarCobro(string tokenQR) =>
        Fachada.Ejecutar(() => Respuestas.DeCobro("Cobro cancelado", pagos.CancelarCobro(Fachada.Sesion(), tokenQR)));

    public RespuestaDto ConsultarComprobante(string referencia) =>
        Fachada.Ejecutar(() => Respuestas.DePago("Comprobante de pago", pagos.ConsultarComprobante(Fachada.Sesion(), referencia)));

    public RespuestaDto HistorialPagos() =>
        Fachada.Ejecutar(() => Respuestas.DeHistorial(pagos.HistorialPagos(Fachada.Sesion())));

    public RespuestaDto CobrosRecibidos(long? idEstablecimiento) =>
        Fachada.Ejecutar(() => Respuestas.DeCobros(pagos.CobrosRecibidos(Fachada.Sesion(), idEstablecimiento)));
}
