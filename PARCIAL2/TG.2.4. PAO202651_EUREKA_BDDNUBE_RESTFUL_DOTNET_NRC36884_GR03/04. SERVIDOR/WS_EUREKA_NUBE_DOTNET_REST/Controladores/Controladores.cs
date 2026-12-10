using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using EurekaNube.Nucleo.Servicios;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.ModelBinding;
using WS_EUREKA_NUBE_DOTNET_REST.Seguridad;

namespace WS_EUREKA_NUBE_DOTNET_REST.Controladores;

/// <summary>
/// Base de los controladores: la sesión que dejó ManejadorAutenticacion. Ninguno tiene lógica de
/// negocio: leen la petición, llaman al núcleo y arman la respuesta con Respuestas, igual que las
/// fachadas SOAP. Los errores los convierte ManejadorErrores.
/// </summary>
[ApiController]
[Produces("application/json")]
public abstract class ControladorEureka : ControllerBase
{
    protected Sesion? SesionActual => HttpContext.Items[ManejadorAutenticacion.PropiedadSesion] as Sesion;
}

/// <summary>Cuerpo opcional: un cuerpo vacío llega como null y el núcleo responde DATA-001.</summary>
public sealed class CuerpoAttribute : FromBodyAttribute
{
    public CuerpoAttribute()
    {
        EmptyBodyBehavior = EmptyBodyBehavior.Allow;
    }
}

[Route("api/autenticacion")]
public class AutenticacionControlador : ControladorEureka
{
    private readonly ServicioAutenticacion servicio = new();

    /// <summary>RF-01. Inicia sesión: {tipo: EMPLEADO o CLIENTE, usuario, clave, equipo}. Devuelve el token y el rol.</summary>
    [HttpPost("login")]
    public RespuestaDto Login([Cuerpo] SolicitudLogin? s) => Respuestas.DeSesion(
        servicio.IniciarSesion(s?.Tipo, s?.Usuario, s?.Clave, HttpContext.Connection.RemoteIpAddress?.ToString(), s?.Equipo));

    /// <summary>RF-02. Cierra la sesión del token de la cabecera Authorization.</summary>
    [HttpPost("cerrar-sesion")]
    public RespuestaDto CerrarSesion()
    {
        servicio.CerrarSesion(ManejadorAutenticacion.LeerToken(Request.Headers.Authorization));
        return Respuestas.DeCierreSesion();
    }
}

[Route("api/cuentas"), Protegido]
public class CuentaControlador : ControladorEureka
{
    private readonly ServicioCuenta servicio = new();

    /// <summary>RF-08 (cliente). Sus cuentas y el total por moneda.</summary>
    [HttpGet("mias")]
    public RespuestaDto ListarMisCuentas() => Respuestas.DeMisCuentas(servicio.ListarMisCuentas(SesionActual));

    /// <summary>RF-03. Un cliente solo ve las suyas: una ajena responde 404 CTA-001.</summary>
    [HttpGet("{cuenta}")]
    public RespuestaDto ConsultarCuenta(string cuenta) => Respuestas.DeCuenta(servicio.ConsultarCuenta(SesionActual, cuenta));

    /// <summary>RF-04. Movimientos de la cuenta.</summary>
    [HttpGet("{cuenta}/movimientos")]
    public RespuestaDto ConsultarMovimientos(string cuenta) =>
        Respuestas.DeMovimientos(servicio.ConsultarMovimientos(SesionActual, cuenta));
}

[Route("api/transacciones"), Protegido]
public class TransaccionControlador : ControladorEureka
{
    private readonly ServicioTransaccion servicio = new();

    /// <summary>RF-05 (cajero). {cuenta, importe}</summary>
    [HttpPost("depositos")]
    public RespuestaDto Depositar([Cuerpo] SolicitudTransaccion? s) =>
        Respuestas.DeTransaccion("Depósito registrado", servicio.Depositar(SesionActual, s?.Cuenta, s?.Importe));

    /// <summary>RF-06 (cajero). {cuenta, importe}</summary>
    [HttpPost("retiros")]
    public RespuestaDto Retirar([Cuerpo] SolicitudTransaccion? s) =>
        Respuestas.DeTransaccion("Retiro registrado", servicio.Retirar(SesionActual, s?.Cuenta, s?.Importe));

    /// <summary>RF-07 (cajero, o cliente desde una cuenta propia). {cuentaOrigen, cuentaDestino, importe}</summary>
    [HttpPost("transferencias")]
    public RespuestaDto Transferir([Cuerpo] SolicitudTransferencia? s) => Respuestas.DeTransaccion("Transferencia registrada",
        servicio.Transferir(SesionActual, s?.CuentaOrigen, s?.CuentaDestino, s?.Importe));
}

[Route("api/conversion"), Protegido]
public class ConversionControlador : ControladorEureka
{
    private static readonly ServicioConversion Servicio = new();

    /// <summary>RF-09. ?importe=100&amp;origen=USD&amp;destino=PEN (decimales con punto).</summary>
    [HttpGet]
    public RespuestaDto Convertir(string? importe, string? origen, string? destino) =>
        Respuestas.DeConversion(Servicio.Convertir(SesionActual, Parametros.Decimal(importe), origen, destino));

    /// <summary>RF-10 (cliente). Sus saldos en otra moneda: ?destino=EUR</summary>
    [HttpGet("saldos")]
    public RespuestaDto ConvertirSaldos(string? destino) =>
        Respuestas.DeSaldosConvertidos(Servicio.ConvertirSaldos(SesionActual, destino));
}

[Route("api/agencias"), Protegido]
public class AgenciaControlador : ControladorEureka
{
    private static readonly ServicioAgencia Servicio = new();

    /// <summary>RF-11. Agencias activas.</summary>
    [HttpGet]
    public RespuestaDto ListarAgencias() => Respuestas.DeAgencias(Servicio.ListarAgencias(SesionActual));

    /// <summary>RF-13. Agencia a la que se llega en menos tiempo: ?lat=-0.1807&amp;lon=-78.4844</summary>
    [HttpGet("mas-conveniente")]
    public RespuestaDto AgenciaMasConveniente(string? lat, string? lon) => Respuestas.DeMasConveniente(
        Servicio.MasConveniente(SesionActual, Parametros.Decimal(lat), Parametros.Decimal(lon)));

    /// <summary>RF-12. Ruta con alternativas y pasos: ?lat=-0.1807&amp;lon=-78.4844</summary>
    [HttpGet("{codigo}/ruta")]
    public RespuestaDto CalcularRuta(string codigo, string? lat, string? lon) => Respuestas.DeRuta(
        Servicio.CalcularRuta(SesionActual, codigo, Parametros.Decimal(lat), Parametros.Decimal(lon)));
}

[Route("api/clientes"), Protegido]
public class ClienteControlador : ControladorEureka
{
    private readonly ServicioCliente servicio = new();

    /// <summary>RF-14 (administrador). Registra un cliente con su usuario y clave de banca en línea.</summary>
    [HttpPost]
    public RespuestaDto RegistrarCliente([Cuerpo] ClienteDto? cliente) =>
        Respuestas.DeCliente("Cliente registrado", servicio.RegistrarCliente(SesionActual, cliente));

    /// <summary>RF-15 (administrador). ?filtro= código, cédula o nombre.</summary>
    [HttpGet]
    public RespuestaDto ListarClientes(string? filtro) => Respuestas.DeClientes(servicio.ListarClientes(SesionActual, filtro));

    /// <summary>RF-15 (administrador). Detalle con sus cuentas.</summary>
    [HttpGet("{codigo}")]
    public RespuestaDto ConsultarCliente(string codigo) =>
        Respuestas.DeCliente("Cliente consultado", servicio.ConsultarCliente(SesionActual, codigo));
}

[Route("api/comercios"), Protegido]
public class ComercioControlador : ControladorEureka
{
    private readonly ServicioComercio comercios = new();
    private readonly ServicioPagoQR pagos = new();

    /// <summary>RF-16. El administrador ve todos; un cliente, los suyos.</summary>
    [HttpGet]
    public RespuestaDto ListarEstablecimientos() => Respuestas.DeEstablecimientos(comercios.ListarEstablecimientos(SesionActual));

    /// <summary>RF-16 (administrador). {nombre, ruc, direccion, telefono, correo, codigoClienteDueno, cuentaReceptora}</summary>
    [HttpPost]
    public RespuestaDto RegistrarEstablecimiento([Cuerpo] EstablecimientoDto? establecimiento) =>
        Respuestas.DeEstablecimiento("Comercio registrado", comercios.RegistrarEstablecimiento(SesionActual, establecimiento));

    /// <summary>RF-16 (administrador). {estado: ACTIVO o INACTIVO}</summary>
    [HttpPut("{id}/estado")]
    public RespuestaDto CambiarEstado(string id, [Cuerpo] SolicitudEstado? s) =>
        Respuestas.DeEstablecimiento("Estado del comercio actualizado",
            comercios.CambiarEstadoEstablecimiento(SesionActual, Parametros.Entero(id), s?.Estado));

    /// <summary>RF-17 (dueño o administrador). Genera un cobro QR: {importe, concepto, minutosVigencia}</summary>
    [HttpPost("{id}/cobros")]
    public RespuestaDto GenerarCobro(string id, [Cuerpo] SolicitudCobro? s) => Respuestas.DeCobro("Cobro QR generado",
        pagos.GenerarCobro(SesionActual, Parametros.Entero(id), s?.Importe, s?.Concepto, s?.MinutosVigencia));
}

[Route("api/cobros"), Protegido]
public class CobroControlador : ControladorEureka
{
    private readonly ServicioPagoQR servicio = new();

    /// <summary>RF-23 (dueño o administrador). Cobros y pagos recibidos; ?comercio= para uno solo.</summary>
    [HttpGet]
    public RespuestaDto CobrosRecibidos(string? comercio) =>
        Respuestas.DeCobros(servicio.CobrosRecibidos(SesionActual, Parametros.Entero(comercio)));

    /// <summary>RF-18 (cliente). Cobro leído del QR: {contenido} con la URL o solo el token.</summary>
    [HttpPost("consultar")]
    public RespuestaDto ConsultarCobro([Cuerpo] SolicitudConsultaCobro? s) =>
        Respuestas.DeCobro("Cobro consultado", servicio.ConsultarCobro(SesionActual, s?.Contenido));

    /// <summary>RF-17 (dueño o administrador). imagenQR: PNG en base64 de un cobro pendiente.</summary>
    [HttpGet("{tokenQR}/imagen")]
    public RespuestaDto ObtenerImagenCobro(string tokenQR) =>
        Respuestas.DeImagenCobro(servicio.ObtenerImagenCobro(SesionActual, tokenQR));

    /// <summary>RF-20 (dueño o administrador). Cancela un cobro pendiente.</summary>
    [HttpPut("{tokenQR}/cancelar")]
    public RespuestaDto CancelarCobro(string tokenQR) =>
        Respuestas.DeCobro("Cobro cancelado", servicio.CancelarCobro(SesionActual, tokenQR));
}

[Route("api/pagos"), Protegido]
public class PagoControlador : ControladorEureka
{
    private readonly ServicioPagoQR servicio = new();

    /// <summary>
    /// RF-19 (cliente). Paga un cobro: {tokenQR, cuentaOrigen, claveIdempotencia}. Sin importe; repetir la misma
    /// clave devuelve el mismo comprobante.
    /// </summary>
    [HttpPost]
    public RespuestaDto PagarCobro([Cuerpo] SolicitudPago? s) => Respuestas.DePago("Pago realizado",
        servicio.PagarCobro(SesionActual, s?.TokenQR, s?.CuentaOrigen, s?.ClaveIdempotencia));

    /// <summary>RF-22 (cliente). Pagos hechos, el más reciente primero.</summary>
    [HttpGet]
    public RespuestaDto HistorialPagos() => Respuestas.DeHistorial(servicio.HistorialPagos(SesionActual));

    /// <summary>RF-21. Comprobante: solo el pagador, el dueño del comercio o el administrador.</summary>
    [HttpGet("{referencia}")]
    public RespuestaDto ConsultarComprobante(string referencia) =>
        Respuestas.DePago("Comprobante de pago", servicio.ConsultarComprobante(SesionActual, referencia));
}
