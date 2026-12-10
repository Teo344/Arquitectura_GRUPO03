using System.Runtime.Serialization;

namespace ec.edu.monster.modelo;

// Datos del contrato SOAP de WS_EUREKA_NUBE_DOTNET_SOAP, escritos igual que su WSDL: mismo namespace,
// mismos nombres de elementos y mismo orden. Son el modelo de datos de los clientes de escritorio y móvil (solo lectura en
// las vistas). Si el contrato cambia (sección 4 del README del grupo), se actualizan aquí.

/// <summary>Namespace XML del contrato.</summary>
public static class Contrato
{
    public const string Namespace = "http://wservicios.controladores.monster.edu.ec/";
}


[DataContract(Name = "cuenta", Namespace = Contrato.Namespace)]
public class CuentaDto
{
    [DataMember(Name = "codigo", Order = 1)] public string Codigo { get; set; } = "";
    [DataMember(Name = "titular", Order = 2)] public string Titular { get; set; } = "";
    [DataMember(Name = "moneda", Order = 3)] public string Moneda { get; set; } = "";
    [DataMember(Name = "saldo", Order = 4)] public decimal Saldo { get; set; }
    [DataMember(Name = "estado", Order = 5)] public string Estado { get; set; } = "";
    [DataMember(Name = "sucursal", Order = 6)] public string Sucursal { get; set; } = "";
    [DataMember(Name = "fechaCreacion", Order = 7)] public string FechaCreacion { get; set; } = "";
}

[DataContract(Name = "movimiento", Namespace = Contrato.Namespace)]
public class MovimientoDto
{
    [DataMember(Name = "numero", Order = 1)] public int Numero { get; set; }
    [DataMember(Name = "fecha", Order = 2)] public string Fecha { get; set; } = "";
    [DataMember(Name = "tipo", Order = 3)] public string Tipo { get; set; } = "";
    [DataMember(Name = "accion", Order = 4)] public string Accion { get; set; } = "";
    [DataMember(Name = "importe", Order = 5)] public decimal Importe { get; set; }
    [DataMember(Name = "cuentaReferencia", Order = 6, EmitDefaultValue = false)] public string? CuentaReferencia { get; set; }
}

[DataContract(Name = "totalMoneda", Namespace = Contrato.Namespace)]
public class TotalMonedaDto
{
    [DataMember(Name = "moneda", Order = 1)] public string Moneda { get; set; } = "";
    [DataMember(Name = "total", Order = 2)] public decimal Total { get; set; }
}

[DataContract(Name = "conversion", Namespace = Contrato.Namespace)]
public class ConversionDto
{
    [DataMember(Name = "importe", Order = 1)] public decimal Importe { get; set; }
    [DataMember(Name = "monedaOrigen", Order = 2)] public string MonedaOrigen { get; set; } = "";
    [DataMember(Name = "monedaDestino", Order = 3)] public string MonedaDestino { get; set; } = "";
    [DataMember(Name = "tasa", Order = 4)] public decimal Tasa { get; set; }
    [DataMember(Name = "fechaTasa", Order = 5)] public string FechaTasa { get; set; } = "";
    [DataMember(Name = "importeConvertido", Order = 6)] public decimal ImporteConvertido { get; set; }
    [DataMember(Name = "proveedor", Order = 7)] public string Proveedor { get; set; } = "";
    [DataMember(Name = "desdeCache", Order = 8)] public bool DesdeCache { get; set; }
    [DataMember(Name = "advertencia", Order = 9, EmitDefaultValue = false)] public string? Advertencia { get; set; }
}

[DataContract(Name = "cuentaConvertida", Namespace = Contrato.Namespace)]
public class SaldoConvertidoDto
{
    [DataMember(Name = "cuenta", Order = 1)] public string Cuenta { get; set; } = "";
    [DataMember(Name = "moneda", Order = 2)] public string Moneda { get; set; } = "";
    [DataMember(Name = "saldo", Order = 3)] public decimal Saldo { get; set; }
    [DataMember(Name = "monedaDestino", Order = 4)] public string MonedaDestino { get; set; } = "";
    [DataMember(Name = "saldoConvertido", Order = 5, EmitDefaultValue = false)] public decimal? SaldoConvertido { get; set; }
    [DataMember(Name = "tasa", Order = 6, EmitDefaultValue = false)] public decimal? Tasa { get; set; }
}

[DataContract(Name = "agencia", Namespace = Contrato.Namespace)]
public class AgenciaDto
{
    [DataMember(Name = "codigo", Order = 1)] public string Codigo { get; set; } = "";
    [DataMember(Name = "nombre", Order = 2)] public string Nombre { get; set; } = "";
    [DataMember(Name = "direccion", Order = 3)] public string Direccion { get; set; } = "";
    [DataMember(Name = "ciudad", Order = 4)] public string Ciudad { get; set; } = "";
    [DataMember(Name = "telefono", Order = 5, EmitDefaultValue = false)] public string? Telefono { get; set; }
    [DataMember(Name = "correo", Order = 6, EmitDefaultValue = false)] public string? Correo { get; set; }
    [DataMember(Name = "latitud", Order = 7)] public decimal Latitud { get; set; }
    [DataMember(Name = "longitud", Order = 8)] public decimal Longitud { get; set; }
    [DataMember(Name = "horario", Order = 9, EmitDefaultValue = false)] public string? Horario { get; set; }
    [DataMember(Name = "servicios", Order = 10, EmitDefaultValue = false)] public string? Servicios { get; set; }
}

[DataContract(Name = "punto", Namespace = Contrato.Namespace)]
public class PuntoDto
{
    [DataMember(Name = "latitud", Order = 1)] public double Latitud { get; set; }
    [DataMember(Name = "longitud", Order = 2)] public double Longitud { get; set; }
}

[DataContract(Name = "paso", Namespace = Contrato.Namespace)]
public class PasoDto
{
    [DataMember(Name = "instruccion", Order = 1)] public string Instruccion { get; set; } = "";
    [DataMember(Name = "distanciaMetros", Order = 2)] public double DistanciaMetros { get; set; }
}

[DataContract(Name = "alternativa", Namespace = Contrato.Namespace)]
public class AlternativaDto
{
    [DataMember(Name = "distanciaMetros", Order = 1)] public double DistanciaMetros { get; set; }
    [DataMember(Name = "duracionSegundos", Order = 2)] public double DuracionSegundos { get; set; }
    [DataMember(Name = "puntos", Order = 3)] public List<PuntoDto> Puntos { get; set; } = new();
    [DataMember(Name = "pasos", Order = 4)] public List<PasoDto> Pasos { get; set; } = new();
}

/// <summary>Rutas hasta una agencia (RF-12). Los índices empiezan en 0.</summary>
[DataContract(Name = "ruta", Namespace = Contrato.Namespace)]
public class RutaDto
{
    [DataMember(Name = "agencia", Order = 1)] public AgenciaDto Agencia { get; set; } = new();
    [DataMember(Name = "latitudOrigen", Order = 2)] public decimal LatitudOrigen { get; set; }
    [DataMember(Name = "longitudOrigen", Order = 3)] public decimal LongitudOrigen { get; set; }
    [DataMember(Name = "proveedor", Order = 4)] public string Proveedor { get; set; } = "";
    [DataMember(Name = "indiceMasRapida", Order = 5)] public int IndiceMasRapida { get; set; }
    [DataMember(Name = "indiceMasCorta", Order = 6)] public int IndiceMasCorta { get; set; }
    [DataMember(Name = "alternativas", Order = 7)] public List<AlternativaDto> Alternativas { get; set; } = new();
}

/// <summary>Agencia más conveniente (RF-13). metodo: OSRM o LINEA_RECTA.</summary>
[DataContract(Name = "recomendacion", Namespace = Contrato.Namespace)]
public class RecomendacionDto
{
    [DataMember(Name = "agencia", Order = 1)] public AgenciaDto Agencia { get; set; } = new();
    [DataMember(Name = "distanciaMetros", Order = 2)] public double DistanciaMetros { get; set; }
    [DataMember(Name = "duracionSegundos", Order = 3)] public double DuracionSegundos { get; set; }
    [DataMember(Name = "metodo", Order = 4)] public string Metodo { get; set; } = "";
}

/// <summary>Una fila de la comparación de agencias (RF-13), ordenada por duración.</summary>
[DataContract(Name = "agenciaDistancia", Namespace = Contrato.Namespace)]
public class AgenciaDistanciaDto
{
    [DataMember(Name = "codigo", Order = 1)] public string Codigo { get; set; } = "";
    [DataMember(Name = "nombre", Order = 2)] public string Nombre { get; set; } = "";
    [DataMember(Name = "distanciaMetros", Order = 3)] public double DistanciaMetros { get; set; }
    [DataMember(Name = "duracionSegundos", Order = 4)] public double DuracionSegundos { get; set; }
}

/// <summary>
/// Cliente (RF-14, RF-15). Al registrar se envían además usuario y clave; la clave nunca vuelve.
/// cuentas solo viene en el detalle (consultarCliente) y al registrar (vacía).
/// </summary>
[DataContract(Name = "cliente", Namespace = Contrato.Namespace)]
public class ClienteDto
{
    [DataMember(Name = "codigo", Order = 1, EmitDefaultValue = false)] public string? Codigo { get; set; }
    [DataMember(Name = "cedula", Order = 2)] public string Cedula { get; set; } = "";
    [DataMember(Name = "nombres", Order = 3)] public string Nombres { get; set; } = "";
    [DataMember(Name = "apellidoPaterno", Order = 4)] public string ApellidoPaterno { get; set; } = "";
    [DataMember(Name = "apellidoMaterno", Order = 5)] public string ApellidoMaterno { get; set; } = "";
    [DataMember(Name = "ciudad", Order = 6)] public string Ciudad { get; set; } = "";
    [DataMember(Name = "direccion", Order = 7)] public string Direccion { get; set; } = "";
    [DataMember(Name = "telefono", Order = 8, EmitDefaultValue = false)] public string? Telefono { get; set; }
    [DataMember(Name = "correo", Order = 9, EmitDefaultValue = false)] public string? Correo { get; set; }
    [DataMember(Name = "usuario", Order = 10, EmitDefaultValue = false)] public string? Usuario { get; set; }
    [DataMember(Name = "clave", Order = 11, EmitDefaultValue = false)] public string? Clave { get; set; }
    [DataMember(Name = "estado", Order = 12, EmitDefaultValue = false)] public string? Estado { get; set; }
    [DataMember(Name = "cuentas", Order = 13, EmitDefaultValue = false)] public List<CuentaDto>? Cuentas { get; set; }
}

[DataContract(Name = "establecimiento", Namespace = Contrato.Namespace)]
public class EstablecimientoDto
{
    [DataMember(Name = "id", Order = 1)] public long Id { get; set; }
    [DataMember(Name = "nombre", Order = 2)] public string Nombre { get; set; } = "";
    [DataMember(Name = "ruc", Order = 3)] public string Ruc { get; set; } = "";
    [DataMember(Name = "direccion", Order = 4, EmitDefaultValue = false)] public string? Direccion { get; set; }
    [DataMember(Name = "telefono", Order = 5, EmitDefaultValue = false)] public string? Telefono { get; set; }
    [DataMember(Name = "correo", Order = 6, EmitDefaultValue = false)] public string? Correo { get; set; }
    [DataMember(Name = "codigoClienteDueno", Order = 7)] public string CodigoClienteDueno { get; set; } = "";
    [DataMember(Name = "cuentaReceptora", Order = 8)] public string CuentaReceptora { get; set; } = "";
    [DataMember(Name = "moneda", Order = 9, EmitDefaultValue = false)] public string? Moneda { get; set; }
    [DataMember(Name = "estado", Order = 10, EmitDefaultValue = false)] public string? Estado { get; set; }
}

/// <summary>Cobro QR dinámico (RF-17, RF-18, RF-20). estado incluye EXPIRADO (calculado).</summary>
[DataContract(Name = "cobro", Namespace = Contrato.Namespace)]
public class CobroDto
{
    [DataMember(Name = "tokenQR", Order = 1)] public string TokenQR { get; set; } = "";
    [DataMember(Name = "contenido", Order = 2)] public string Contenido { get; set; } = "";
    [DataMember(Name = "idEstablecimiento", Order = 3)] public long IdEstablecimiento { get; set; }
    [DataMember(Name = "nombreEstablecimiento", Order = 4)] public string NombreEstablecimiento { get; set; } = "";
    [DataMember(Name = "importe", Order = 5)] public decimal Importe { get; set; }
    [DataMember(Name = "moneda", Order = 6)] public string Moneda { get; set; } = "";
    [DataMember(Name = "concepto", Order = 7, EmitDefaultValue = false)] public string? Concepto { get; set; }
    [DataMember(Name = "fechaCreacion", Order = 8)] public string FechaCreacion { get; set; } = "";
    [DataMember(Name = "fechaExpiracion", Order = 9)] public string FechaExpiracion { get; set; } = "";
    [DataMember(Name = "estado", Order = 10)] public string Estado { get; set; } = "";
}

/// <summary>Comprobante de un pago con QR (RF-19, RF-21, RF-22).</summary>
[DataContract(Name = "pago", Namespace = Contrato.Namespace)]
public class PagoDto
{
    [DataMember(Name = "referencia", Order = 1)] public string Referencia { get; set; } = "";
    [DataMember(Name = "fechaPago", Order = 2)] public string FechaPago { get; set; } = "";
    [DataMember(Name = "codigoCliente", Order = 3)] public string CodigoCliente { get; set; } = "";
    [DataMember(Name = "cliente", Order = 4)] public string Cliente { get; set; } = "";
    [DataMember(Name = "cuentaOrigen", Order = 5)] public string CuentaOrigen { get; set; } = "";
    [DataMember(Name = "idEstablecimiento", Order = 6)] public long IdEstablecimiento { get; set; }
    [DataMember(Name = "nombreEstablecimiento", Order = 7)] public string NombreEstablecimiento { get; set; } = "";
    [DataMember(Name = "cuentaDestino", Order = 8)] public string CuentaDestino { get; set; } = "";
    [DataMember(Name = "tokenQR", Order = 9)] public string TokenQR { get; set; } = "";
    [DataMember(Name = "importe", Order = 10)] public decimal Importe { get; set; }
    [DataMember(Name = "moneda", Order = 11)] public string Moneda { get; set; } = "";
    [DataMember(Name = "estado", Order = 12)] public string Estado { get; set; } = "";
    [DataMember(Name = "movDebito", Order = 13)] public int MovDebito { get; set; }
    [DataMember(Name = "movCredito", Order = 14)] public int MovCredito { get; set; }
}

/// <summary>Cobros de los comercios (RF-23): cantidad y total de los pagos, los cobros y los pagos.</summary>
[DataContract(Name = "resumenCobros", Namespace = Contrato.Namespace)]
public class ResumenCobrosDto
{
    [DataMember(Name = "cantidad", Order = 1)] public int Cantidad { get; set; }
    [DataMember(Name = "total", Order = 2)] public decimal Total { get; set; }
    [DataMember(Name = "cobros", Order = 3)] public List<CobroDto> Cobros { get; set; } = new();
    [DataMember(Name = "pagos", Order = 4)] public List<PagoDto> Pagos { get; set; } = new();
}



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
}

/// <summary>Detalle estructurado de un error (RNF-009) que llega en el SOAP Fault.</summary>
[DataContract(Name = "ErrorServicio", Namespace = Contrato.Namespace)]
public class ErrorServicio
{
    [DataMember(Name = "codigo", Order = 1)] public string Codigo { get; set; } = "";
    [DataMember(Name = "mensaje", Order = 2)] public string Mensaje { get; set; } = "";
}
