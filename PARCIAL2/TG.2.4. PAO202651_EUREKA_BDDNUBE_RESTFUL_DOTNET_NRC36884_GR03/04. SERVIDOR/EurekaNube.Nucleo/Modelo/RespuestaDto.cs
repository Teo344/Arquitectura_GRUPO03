using System.Globalization;
using System.Runtime.Serialization;

namespace EurekaNube.Nucleo.Modelo;

/// <summary>
/// Respuesta exitosa de todas las operaciones (estado OK, código OK-000). Cada operación llena solo
/// sus campos; los demás quedan nulos y no se envían. Los errores no usan esta clase: salen como
/// ErrorServicio. Campos por operación: sección 4.4 de README_EUREKABANK_DOTNET_BDDNUBE.md.
/// </summary>
[DataContract(Name = "respuesta", Namespace = Contrato.Namespace)]
public class RespuestaDto
{
    [DataMember(Name = "estado", Order = 1, EmitDefaultValue = false)] public string? Estado { get; set; }
    [DataMember(Name = "codigo", Order = 2, EmitDefaultValue = false)] public string? Codigo { get; set; }
    [DataMember(Name = "mensaje", Order = 3, EmitDefaultValue = false)] public string? Mensaje { get; set; }

    // RF-01: sesión
    [DataMember(Name = "token", Order = 4, EmitDefaultValue = false)] public string? Token { get; set; }
    [DataMember(Name = "expiraEn", Order = 5, EmitDefaultValue = false)] public string? ExpiraEn { get; set; }
    [DataMember(Name = "rol", Order = 6, EmitDefaultValue = false)] public string? Rol { get; set; }
    [DataMember(Name = "codigoCliente", Order = 7, EmitDefaultValue = false)] public string? CodigoCliente { get; set; }
    [DataMember(Name = "codigoEmpleado", Order = 8, EmitDefaultValue = false)] public string? CodigoEmpleado { get; set; }
    [DataMember(Name = "nombreEmpleado", Order = 9, EmitDefaultValue = false)] public string? NombreEmpleado { get; set; }
    [DataMember(Name = "codigoSucursal", Order = 10, EmitDefaultValue = false)] public string? CodigoSucursal { get; set; }
    [DataMember(Name = "sucursal", Order = 11, EmitDefaultValue = false)] public string? Sucursal { get; set; }

    // RF-03 a RF-08: cuentas y transacciones
    [DataMember(Name = "cuenta", Order = 12, EmitDefaultValue = false)] public CuentaDto? Cuenta { get; set; }
    [DataMember(Name = "movimientos", Order = 13, EmitDefaultValue = false)] public List<MovimientoDto>? Movimientos { get; set; }
    [DataMember(Name = "nuevoSaldo", Order = 14, EmitDefaultValue = false)] public decimal? NuevoSaldo { get; set; }
    [DataMember(Name = "numeroMovimiento", Order = 15, EmitDefaultValue = false)] public int? NumeroMovimiento { get; set; }
    [DataMember(Name = "numeroMovimientoDestino", Order = 16, EmitDefaultValue = false)] public int? NumeroMovimientoDestino { get; set; }
    [DataMember(Name = "cuentas", Order = 17, EmitDefaultValue = false)] public List<CuentaDto>? Cuentas { get; set; }
    [DataMember(Name = "totales", Order = 18, EmitDefaultValue = false)] public List<TotalMonedaDto>? Totales { get; set; }

    // RF-09, RF-10: conversión
    [DataMember(Name = "conversion", Order = 19, EmitDefaultValue = false)] public ConversionDto? Conversion { get; set; }
    [DataMember(Name = "saldosConvertidos", Order = 20, EmitDefaultValue = false)] public List<SaldoConvertidoDto>? SaldosConvertidos { get; set; }
    [DataMember(Name = "totalConvertido", Order = 21, EmitDefaultValue = false)] public decimal? TotalConvertido { get; set; }
    [DataMember(Name = "advertencia", Order = 22, EmitDefaultValue = false)] public string? Advertencia { get; set; }

    // RF-11 a RF-13: agencias
    [DataMember(Name = "agencias", Order = 23, EmitDefaultValue = false)] public List<AgenciaDto>? Agencias { get; set; }
    [DataMember(Name = "ruta", Order = 24, EmitDefaultValue = false)] public RutaDto? Ruta { get; set; }
    [DataMember(Name = "recomendacion", Order = 25, EmitDefaultValue = false)] public RecomendacionDto? Recomendacion { get; set; }
    [DataMember(Name = "comparacion", Order = 26, EmitDefaultValue = false)] public List<AgenciaDistanciaDto>? Comparacion { get; set; }

    // RF-14, RF-15: clientes
    [DataMember(Name = "clientes", Order = 27, EmitDefaultValue = false)] public List<ClienteDto>? Clientes { get; set; }
    [DataMember(Name = "cliente", Order = 28, EmitDefaultValue = false)] public ClienteDto? Cliente { get; set; }

    // RF-16 a RF-23: comercios, cobros y pagos con QR
    [DataMember(Name = "establecimientos", Order = 29, EmitDefaultValue = false)] public List<EstablecimientoDto>? Establecimientos { get; set; }
    [DataMember(Name = "establecimiento", Order = 30, EmitDefaultValue = false)] public EstablecimientoDto? Establecimiento { get; set; }
    [DataMember(Name = "cobro", Order = 31, EmitDefaultValue = false)] public CobroDto? Cobro { get; set; }
    [DataMember(Name = "imagenQR", Order = 32, EmitDefaultValue = false)] public string? ImagenQR { get; set; }
    [DataMember(Name = "pago", Order = 33, EmitDefaultValue = false)] public PagoDto? Pago { get; set; }
    [DataMember(Name = "pagos", Order = 34, EmitDefaultValue = false)] public List<PagoDto>? Pagos { get; set; }
    [DataMember(Name = "cobros", Order = 35, EmitDefaultValue = false)] public ResumenCobrosDto? Cobros { get; set; }

    public const string EstadoOk = "OK";
    public const string CodigoOk = "OK-000";

    /// <summary>Respuesta exitosa con su mensaje; la operación completa el resto de campos.</summary>
    public static RespuestaDto Ok(string mensaje) => new() { Estado = EstadoOk, Codigo = CodigoOk, Mensaje = mensaje };
}

/// <summary>Formatos de fecha del contrato.</summary>
public static class Formato
{
    public static string Fecha(DateOnly fecha) => fecha.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture);

    public static string FechaHora(DateTime fecha) => fecha.ToString("yyyy-MM-dd'T'HH:mm:ss", CultureInfo.InvariantCulture);

    /// <summary>Redondea a 2 decimales y fija la escala: 250 sale como 250.00 en el XML y el JSON.</summary>
    public static decimal Importe(decimal valor) => Math.Round(valor, 2, MidpointRounding.AwayFromZero) + 0.00m;
}
