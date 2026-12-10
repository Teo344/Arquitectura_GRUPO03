namespace ec.edu.monster.modelo;

// Datos del contrato REST de WS_EUREKA_NUBE_DOTNET_REST: los mismos nombres del JSON (en camelCase) y los
// mismos de la consola REST. Son el modelo de datos de los clientes de escritorio y móvil (solo lectura en
// las vistas). Si el contrato cambia (sección 4 del README del grupo), se actualizan aquí.

public class CuentaDto
{
    public string Codigo { get; set; } = "";
    public string Titular { get; set; } = "";
    public string Moneda { get; set; } = "";
    public decimal Saldo { get; set; }
    public string Estado { get; set; } = "";
    public string Sucursal { get; set; } = "";
    public string FechaCreacion { get; set; } = "";
}

public class MovimientoDto
{
    public int Numero { get; set; }
    public string Fecha { get; set; } = "";
    public string Tipo { get; set; } = "";
    public string Accion { get; set; } = "";
    public decimal Importe { get; set; }
    public string? CuentaReferencia { get; set; }
}

public class TotalMonedaDto
{
    public string Moneda { get; set; } = "";
    public decimal Total { get; set; }
}

public class ConversionDto
{
    public decimal Importe { get; set; }
    public string MonedaOrigen { get; set; } = "";
    public string MonedaDestino { get; set; } = "";
    public decimal Tasa { get; set; }
    public string FechaTasa { get; set; } = "";
    public decimal ImporteConvertido { get; set; }
    public string Proveedor { get; set; } = "";
    public bool DesdeCache { get; set; }
    public string? Advertencia { get; set; }
}

public class SaldoConvertidoDto
{
    public string Cuenta { get; set; } = "";
    public string Moneda { get; set; } = "";
    public decimal Saldo { get; set; }
    public string MonedaDestino { get; set; } = "";
    public decimal? SaldoConvertido { get; set; }
    public decimal? Tasa { get; set; }
}

public class AgenciaDto
{
    public string Codigo { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Direccion { get; set; } = "";
    public string Ciudad { get; set; } = "";
    public string? Telefono { get; set; }
    public string? Correo { get; set; }
    public decimal Latitud { get; set; }
    public decimal Longitud { get; set; }
    public string? Horario { get; set; }
    public string? Servicios { get; set; }
}

public class PuntoDto
{
    public double Latitud { get; set; }
    public double Longitud { get; set; }
}

public class PasoDto
{
    public string Instruccion { get; set; } = "";
    public double DistanciaMetros { get; set; }
}

public class AlternativaDto
{
    public double DistanciaMetros { get; set; }
    public double DuracionSegundos { get; set; }
    public List<PuntoDto> Puntos { get; set; } = new();
    public List<PasoDto> Pasos { get; set; } = new();
}

/// <summary>Rutas hasta una agencia (RF-12). Los índices empiezan en 0.</summary>
public class RutaDto
{
    public AgenciaDto Agencia { get; set; } = new();
    public decimal LatitudOrigen { get; set; }
    public decimal LongitudOrigen { get; set; }
    public string Proveedor { get; set; } = "";
    public int IndiceMasRapida { get; set; }
    public int IndiceMasCorta { get; set; }
    public List<AlternativaDto> Alternativas { get; set; } = new();
}

/// <summary>Agencia más conveniente (RF-13). metodo: OSRM o LINEA_RECTA.</summary>
public class RecomendacionDto
{
    public AgenciaDto Agencia { get; set; } = new();
    public double DistanciaMetros { get; set; }
    public double DuracionSegundos { get; set; }
    public string Metodo { get; set; } = "";
}

/// <summary>Una fila de la comparación de agencias (RF-13), ordenada por duración.</summary>
public class AgenciaDistanciaDto
{
    public string Codigo { get; set; } = "";
    public string Nombre { get; set; } = "";
    public double DistanciaMetros { get; set; }
    public double DuracionSegundos { get; set; }
}

/// <summary>
/// Cliente (RF-14, RF-15). Al registrar se envían además usuario y clave; la clave nunca vuelve.
/// cuentas solo viene en el detalle (consultarCliente) y al registrar (vacía).
/// </summary>
public class ClienteDto
{
    public string? Codigo { get; set; }
    public string Cedula { get; set; } = "";
    public string Nombres { get; set; } = "";
    public string ApellidoPaterno { get; set; } = "";
    public string ApellidoMaterno { get; set; } = "";
    public string Ciudad { get; set; } = "";
    public string Direccion { get; set; } = "";
    public string? Telefono { get; set; }
    public string? Correo { get; set; }
    public string? Usuario { get; set; }
    public string? Clave { get; set; }
    public string? Estado { get; set; }
    public List<CuentaDto>? Cuentas { get; set; }
}

public class EstablecimientoDto
{
    public long Id { get; set; }
    public string Nombre { get; set; } = "";
    public string Ruc { get; set; } = "";
    public string? Direccion { get; set; }
    public string? Telefono { get; set; }
    public string? Correo { get; set; }
    public string CodigoClienteDueno { get; set; } = "";
    public string CuentaReceptora { get; set; } = "";
    public string? Moneda { get; set; }
    public string? Estado { get; set; }
}

/// <summary>Cobro QR dinámico (RF-17, RF-18, RF-20). estado incluye EXPIRADO (calculado).</summary>
public class CobroDto
{
    public string TokenQR { get; set; } = "";
    public string Contenido { get; set; } = "";
    public long IdEstablecimiento { get; set; }
    public string NombreEstablecimiento { get; set; } = "";
    public decimal Importe { get; set; }
    public string Moneda { get; set; } = "";
    public string? Concepto { get; set; }
    public string FechaCreacion { get; set; } = "";
    public string FechaExpiracion { get; set; } = "";
    public string Estado { get; set; } = "";
}

/// <summary>Comprobante de un pago con QR (RF-19, RF-21, RF-22).</summary>
public class PagoDto
{
    public string Referencia { get; set; } = "";
    public string FechaPago { get; set; } = "";
    public string CodigoCliente { get; set; } = "";
    public string Cliente { get; set; } = "";
    public string CuentaOrigen { get; set; } = "";
    public long IdEstablecimiento { get; set; }
    public string NombreEstablecimiento { get; set; } = "";
    public string CuentaDestino { get; set; } = "";
    public string TokenQR { get; set; } = "";
    public decimal Importe { get; set; }
    public string Moneda { get; set; } = "";
    public string Estado { get; set; } = "";
    public int MovDebito { get; set; }
    public int MovCredito { get; set; }
}

/// <summary>Cobros de los comercios (RF-23): cantidad y total de los pagos, los cobros y los pagos.</summary>
public class ResumenCobrosDto
{
    public int Cantidad { get; set; }
    public decimal Total { get; set; }
    public List<CobroDto> Cobros { get; set; } = new();
    public List<PagoDto> Pagos { get; set; } = new();
}



/// <summary>
/// Respuesta exitosa de todas las operaciones (estado OK, código OK-000). Cada operación llena solo
/// sus campos; los demás quedan nulos y no se envían. Los errores no usan esta clase: salen como
/// ErrorServicio. Campos por operación: sección 4.4 de README_EUREKABANK_DOTNET_BDDNUBE.md.
/// </summary>
public class RespuestaDto
{
    public string? Estado { get; set; }
    public string? Codigo { get; set; }
    public string? Mensaje { get; set; }

    // RF-01: sesión
    public string? Token { get; set; }
    public string? ExpiraEn { get; set; }
    public string? Rol { get; set; }
    public string? CodigoCliente { get; set; }
    public string? CodigoEmpleado { get; set; }
    public string? NombreEmpleado { get; set; }
    public string? CodigoSucursal { get; set; }
    public string? Sucursal { get; set; }

    // RF-03 a RF-08: cuentas y transacciones
    public CuentaDto? Cuenta { get; set; }
    public List<MovimientoDto>? Movimientos { get; set; }
    public decimal? NuevoSaldo { get; set; }
    public int? NumeroMovimiento { get; set; }
    public int? NumeroMovimientoDestino { get; set; }
    public List<CuentaDto>? Cuentas { get; set; }
    public List<TotalMonedaDto>? Totales { get; set; }

    // RF-09, RF-10: conversión
    public ConversionDto? Conversion { get; set; }
    public List<SaldoConvertidoDto>? SaldosConvertidos { get; set; }
    public decimal? TotalConvertido { get; set; }
    public string? Advertencia { get; set; }

    // RF-11 a RF-13: agencias
    public List<AgenciaDto>? Agencias { get; set; }
    public RutaDto? Ruta { get; set; }
    public RecomendacionDto? Recomendacion { get; set; }
    public List<AgenciaDistanciaDto>? Comparacion { get; set; }

    // RF-14, RF-15: clientes
    public List<ClienteDto>? Clientes { get; set; }
    public ClienteDto? Cliente { get; set; }

    // RF-16 a RF-23: comercios, cobros y pagos con QR
    public List<EstablecimientoDto>? Establecimientos { get; set; }
    public EstablecimientoDto? Establecimiento { get; set; }
    public CobroDto? Cobro { get; set; }
    public string? ImagenQR { get; set; }
    public PagoDto? Pago { get; set; }
    public List<PagoDto>? Pagos { get; set; }
    public ResumenCobrosDto? Cobros { get; set; }
}
