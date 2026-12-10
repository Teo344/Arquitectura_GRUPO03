using System.Collections.Generic;
using System.Threading.Tasks;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Operaciones del contrato congelado (sección 4.2 del README del grupo) tal como las usan los
    /// controladores web. Es el mismo patrón del escritorio (EurekaNube.Shared): los controladores solo
    /// conocen esta interfaz y la implementación registrada en Program.cs es ServicioEurekaRest.
    /// Todas lanzan ErrorServicioModelo con el código del servidor (AUTH-005, CTA-001, QR-004…).
    /// </summary>
    public interface IServicioEureka
    {
        /// <summary>URL de la API que se está usando (se muestra en el pie del login).</summary>
        string UrlServidor { get; }

        // RF-01, RF-02
        Task<SesionModelo> IniciarSesionAsync(TipoUsuario tipo, string usuario, string clave);
        Task CerrarSesionAsync(string token);

        // RF-03, RF-04, RF-08
        Task<CuentaModelo> ConsultarCuentaAsync(string token, string cuenta);
        Task<IReadOnlyList<MovimientoModelo>> ConsultarMovimientosAsync(string token, string cuenta);
        Task<MisCuentasModelo> ListarMisCuentasAsync(string token);

        // RF-05 a RF-07
        Task<ResultadoTransaccionModelo> DepositarAsync(string token, string cuenta, decimal importe);
        Task<ResultadoTransaccionModelo> RetirarAsync(string token, string cuenta, decimal importe);
        Task<ResultadoTransaccionModelo> TransferirAsync(string token, string cuentaOrigen, string cuentaDestino, decimal importe);

        // RF-09, RF-10 (Frankfurter, consultado por el servidor)
        Task<ConversionModelo> ConvertirAsync(string token, decimal importe, string monedaOrigen, string monedaDestino);
        Task<SaldosConvertidosModelo> ConvertirSaldosAsync(string token, string monedaDestino);

        // RF-11 a RF-13 (OSRM, consultado por el servidor)
        Task<IReadOnlyList<AgenciaModelo>> ListarAgenciasAsync(string token);
        Task<RutaModelo> CalcularRutaAsync(string token, string codigoAgencia, decimal latitud, decimal longitud);
        Task<RecomendacionModelo> AgenciaMasConvenienteAsync(string token, decimal latitud, decimal longitud);

        // RF-14, RF-15 (Administrador)
        Task<ClienteModelo> RegistrarClienteAsync(string token, ClienteModelo cliente);
        Task<IReadOnlyList<ClienteModelo>> ListarClientesAsync(string token, string? filtro);
        Task<ClienteModelo> ConsultarClienteAsync(string token, string codigo);

        // RF-16 a RF-23 (comercios, cobros y pagos con QR)
        Task<IReadOnlyList<EstablecimientoModelo>> ListarEstablecimientosAsync(string token);
        Task<EstablecimientoModelo> RegistrarEstablecimientoAsync(string token, EstablecimientoModelo establecimiento);
        Task<EstablecimientoModelo> CambiarEstadoEstablecimientoAsync(string token, long id, string estado);
        Task<CobroModelo> GenerarCobroAsync(string token, long idEstablecimiento, decimal importe, string? concepto, int minutosVigencia);
        /// <summary>PNG de 300×300 del cobro, en base64 (QRCoder en el servidor).</summary>
        Task<string> ObtenerImagenCobroAsync(string token, string tokenQR);
        Task<CobroModelo> ConsultarCobroAsync(string token, string contenido);
        /// <summary>Sin importe: se cobra el que guarda el servidor. La clave se reutiliza en los reintentos.</summary>
        Task<PagoModelo> PagarCobroAsync(string token, string tokenQR, string cuentaOrigen, string claveIdempotencia);
        Task<CobroModelo> CancelarCobroAsync(string token, string tokenQR);
        Task<PagoModelo> ConsultarComprobanteAsync(string token, string referencia);
        Task<IReadOnlyList<PagoModelo>> HistorialPagosAsync(string token);
        Task<CobrosModelo> CobrosRecibidosAsync(string token, long? idEstablecimiento);
    }
}
