using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio;

/// <summary>
/// Operaciones del contrato congelado (sección 4.2 del README del grupo) tal como las usan las pantallas.
/// En TG.2.2 la implementa ServicioEurekaSoap (CoreWCF); en TG.2.4 la misma interfaz se implementa con
/// HttpClient (REST). Solo cambia la clase registrada en MauiProgram.cs; vistas y controladores no cambian.
/// Todas lanzan ErrorServicioModelo con el código del servidor (AUTH-005, CTA-001, QR-004…).
/// </summary>
public interface IServicioEureka
{
    /// <summary>URL del servidor que se está usando (se muestra en el pie del login).</summary>
    string UrlServidor { get; }

    // RF-01, RF-02
    Task<SesionModelo> IniciarSesionAsync(TipoUsuario tipo, string usuario, string clave);
    Task CerrarSesionAsync(string token);

    // RF-03, RF-04, RF-08
    Task<CuentaDto> ConsultarCuentaAsync(string token, string cuenta);
    Task<IReadOnlyList<MovimientoDto>> ConsultarMovimientosAsync(string token, string cuenta);
    Task<MisCuentasModelo> ListarMisCuentasAsync(string token);

    // RF-05 a RF-07
    Task<ResultadoTransaccionModelo> DepositarAsync(string token, string cuenta, decimal importe);
    Task<ResultadoTransaccionModelo> RetirarAsync(string token, string cuenta, decimal importe);
    Task<ResultadoTransaccionModelo> TransferirAsync(string token, string cuentaOrigen, string cuentaDestino, decimal importe);

    // RF-09, RF-10 (Frankfurter, consultado por el servidor)
    Task<ConversionDto> ConvertirAsync(string token, decimal importe, string monedaOrigen, string monedaDestino);
    Task<SaldosConvertidosModelo> ConvertirSaldosAsync(string token, string monedaDestino);

    // RF-11 a RF-13 (OSRM, consultado por el servidor)
    Task<IReadOnlyList<AgenciaDto>> ListarAgenciasAsync(string token);
    Task<RutaDto> CalcularRutaAsync(string token, string codigoAgencia, decimal latitud, decimal longitud);
    Task<AgenciaConvenienteModelo> AgenciaMasConvenienteAsync(string token, decimal latitud, decimal longitud);

    // RF-14, RF-15 (Administrador)
    Task<ClienteDto> RegistrarClienteAsync(string token, ClienteDto cliente);
    Task<IReadOnlyList<ClienteDto>> ListarClientesAsync(string token, string filtro);
    Task<ClienteDto> ConsultarClienteAsync(string token, string codigo);

    // RF-16 a RF-23 (comercios, cobros y pagos con QR)
    Task<IReadOnlyList<EstablecimientoDto>> ListarEstablecimientosAsync(string token);
    Task<EstablecimientoDto> RegistrarEstablecimientoAsync(string token, EstablecimientoDto establecimiento);
    Task<EstablecimientoDto> CambiarEstadoEstablecimientoAsync(string token, long id, string estado);
    Task<CobroDto> GenerarCobroAsync(string token, long idEstablecimiento, decimal importe, string? concepto, int minutosVigencia);
    /// <summary>PNG de 300×300 del cobro, en base64 (QRCoder en el servidor).</summary>
    Task<string> ObtenerImagenCobroAsync(string token, string tokenQR);
    Task<CobroDto> ConsultarCobroAsync(string token, string contenido);
    /// <summary>Sin importe: se cobra el que guarda el servidor. La clave se reutiliza en los reintentos.</summary>
    Task<PagoDto> PagarCobroAsync(string token, string tokenQR, string cuentaOrigen, string claveIdempotencia);
    Task<CobroDto> CancelarCobroAsync(string token, string tokenQR);
    Task<PagoDto> ConsultarComprobanteAsync(string token, string referencia);
    Task<IReadOnlyList<PagoDto>> HistorialPagosAsync(string token);
    Task<ResumenCobrosDto> CobrosRecibidosAsync(string token, long? idEstablecimiento);
}
