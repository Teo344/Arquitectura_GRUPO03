using System.Text.RegularExpressions;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;

namespace ec.edu.monster.controlador;

// Controladores de la consola: validan el formato de lo que escribe el usuario (ArgumentException con
// un mensaje claro, antes de ir al servidor) y llaman a ClienteRESTEureka. Las reglas de negocio y los
// permisos los valida el servidor; aquí solo se evita enviar datos mal escritos.

/// <summary>Inicio y cierre de sesión (con tipo de usuario); comparte el cliente REST con los demás.</summary>
public class LoginControlador
{
    private readonly ClienteRESTEureka cliente;

    public LoginControlador(string? url = null)
    {
        cliente = new ClienteRESTEureka(url);
    }

    public string EndpointActivo => cliente.EndpointActivo;

    public SesionModelo? Sesion => cliente.Sesion;

    public SesionModelo Autenticar(TipoUsuario tipo, string usuario, string clave)
    {
        if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrEmpty(clave))
        {
            throw new ArgumentException("El usuario y la clave son obligatorios.");
        }
        return cliente.IniciarSesion(tipo, usuario.Trim(), clave);
    }

    public void CerrarSesion() => cliente.CerrarSesion();

    public CuentaControlador CrearControladorCuenta() => new(cliente);
    public TransaccionControlador CrearControladorTransaccion() => new(cliente);
    public ConversionControlador CrearControladorConversion() => new(cliente);
    public AgenciaControlador CrearControladorAgencia() => new(cliente);
    public ClienteControlador CrearControladorCliente() => new(cliente);
    public PagoQRControlador CrearControladorPagoQR() => new(cliente);
}

public partial class CuentaControlador(ClienteRESTEureka cliente)
{
    [GeneratedRegex("^[0-9]{8}$")]
    private static partial Regex FormatoCuenta();

    public static string ValidarCuenta(string? cuenta, string nombre = "La cuenta")
    {
        string codigo = cuenta?.Trim() ?? "";
        return FormatoCuenta().IsMatch(codigo) ? codigo : throw new ArgumentException(nombre + " debe tener 8 digitos.");
    }

    public CuentaDto ConsultarCuenta(string cuenta) => cliente.ConsultarCuenta(ValidarCuenta(cuenta));

    public List<MovimientoDto> ConsultarMovimientos(string cuenta) => cliente.ConsultarMovimientos(ValidarCuenta(cuenta));

    public RespuestaDto ListarMisCuentas() => cliente.ListarMisCuentas();
}

public class TransaccionControlador(ClienteRESTEureka cliente)
{
    // Mayor valor que admite DECIMAL(12,2) en el servidor
    private const decimal ImporteMaximo = 9999999999.99m;

    public static decimal ValidarImporte(decimal importe)
    {
        if (importe <= 0 || decimal.Round(importe, 2) != importe)
        {
            throw new ArgumentException("El importe debe ser mayor que cero y tener como maximo dos decimales.");
        }
        return importe <= ImporteMaximo ? importe : throw new ArgumentException("El importe no puede superar 9999999999.99.");
    }

    public RespuestaDto Depositar(string cuenta, decimal importe) =>
        cliente.Depositar(CuentaControlador.ValidarCuenta(cuenta), ValidarImporte(importe));

    public RespuestaDto Retirar(string cuenta, decimal importe) =>
        cliente.Retirar(CuentaControlador.ValidarCuenta(cuenta), ValidarImporte(importe));

    public RespuestaDto Transferir(string origen, string destino, decimal importe)
    {
        string o = CuentaControlador.ValidarCuenta(origen, "La cuenta de origen");
        string d = CuentaControlador.ValidarCuenta(destino, "La cuenta de destino");
        if (o == d)
        {
            throw new ArgumentException("La cuenta de destino debe ser diferente de la cuenta de origen.");
        }
        return cliente.Transferir(o, d, ValidarImporte(importe));
    }
}

public partial class ConversionControlador(ClienteRESTEureka cliente)
{
    [GeneratedRegex("^[A-Za-z]{3}$")]
    private static partial Regex FormatoMoneda();

    public static string ValidarMoneda(string moneda)
    {
        string codigo = moneda.Trim().ToUpperInvariant();
        return FormatoMoneda().IsMatch(codigo) ? codigo : throw new ArgumentException("La moneda debe ser un codigo ISO de 3 letras (USD, EUR, PEN).");
    }

    public ConversionDto Convertir(decimal importe, string origen, string destino)
    {
        if (importe < 0)
        {
            throw new ArgumentException("El importe no puede ser negativo.");
        }
        return cliente.Convertir(importe, ValidarMoneda(origen), ValidarMoneda(destino));
    }

    public RespuestaDto ConvertirSaldos(string destino) => cliente.ConvertirSaldos(ValidarMoneda(destino));
}

public class AgenciaControlador(ClienteRESTEureka cliente)
{
    /// <summary>Puntos de partida conocidos en Quito (la consola no tiene GPS).</summary>
    public static readonly IReadOnlyList<PuntoConocido> PuntosQuito =
    [
        new("Parque La Carolina", -0.1807m, -78.4844m),
        new("Plaza Grande (Centro Histórico)", -0.2201m, -78.5121m),
        new("Universidad de las Fuerzas Armadas ESPE (Sangolquí)", -0.3127m, -78.4452m),
        new("Terminal Quitumbe", -0.2950m, -78.5550m),
        new("Aeropuerto Mariscal Sucre (Tababela)", -0.1292m, -78.3575m)
    ];

    public static void ValidarCoordenadas(decimal latitud, decimal longitud)
    {
        if (Math.Abs(latitud) > 90 || Math.Abs(longitud) > 180 || (latitud == 0 && longitud == 0))
        {
            throw new ArgumentException("Coordenadas invalidas: latitud entre -90 y 90, longitud entre -180 y 180.");
        }
    }

    public List<AgenciaDto> ListarAgencias() => cliente.ListarAgencias();

    public RutaDto CalcularRuta(string agencia, decimal latitud, decimal longitud)
    {
        ValidarCoordenadas(latitud, longitud);
        return cliente.CalcularRuta(agencia.Trim().ToUpperInvariant(), latitud, longitud);
    }

    public RespuestaDto AgenciaMasConveniente(decimal latitud, decimal longitud)
    {
        ValidarCoordenadas(latitud, longitud);
        return cliente.AgenciaMasConveniente(latitud, longitud);
    }
}

public class ClienteControlador(ClienteRESTEureka cliente)
{
    public ClienteDto Registrar(ClienteDto nuevo)
    {
        if (string.IsNullOrWhiteSpace(nuevo.Cedula) || nuevo.Cedula.Trim().Length != 10 || !nuevo.Cedula.Trim().All(char.IsAsciiDigit))
        {
            throw new ArgumentException("La cedula debe tener 10 digitos.");
        }
        if ((nuevo.Clave?.Length ?? 0) < 8)
        {
            throw new ArgumentException("La clave debe tener al menos 8 caracteres.");
        }
        return cliente.RegistrarCliente(nuevo);
    }

    public List<ClienteDto> Listar(string filtro) => cliente.ListarClientes(filtro);

    public ClienteDto Consultar(string codigo)
    {
        string limpio = codigo.Trim();
        return limpio.Length == 5 && limpio.All(char.IsAsciiDigit) ? cliente.ConsultarCliente(limpio)
            : throw new ArgumentException("El codigo de cliente tiene 5 digitos.");
    }
}

public class PagoQRControlador(ClienteRESTEureka cliente)
{
    public List<EstablecimientoDto> ListarEstablecimientos() => cliente.ListarEstablecimientos();

    public EstablecimientoDto RegistrarEstablecimiento(EstablecimientoDto datos)
    {
        CuentaControlador.ValidarCuenta(datos.CuentaReceptora, "La cuenta receptora");
        return cliente.RegistrarEstablecimiento(datos);
    }

    public EstablecimientoDto CambiarEstado(long id, bool activar) => cliente.CambiarEstadoEstablecimiento(id, activar ? "ACTIVO" : "INACTIVO");

    public CobroDto GenerarCobro(long idEstablecimiento, decimal importe, string? concepto, int minutos)
    {
        if (minutos < 1 || minutos > 60)
        {
            throw new ArgumentException("La vigencia es de 1 a 60 minutos.");
        }
        return cliente.GenerarCobro(idEstablecimiento, TransaccionControlador.ValidarImporte(importe), concepto, minutos);
    }

    /// <summary>Guarda el PNG del cobro en la carpeta indicada (o la actual) y devuelve la ruta completa.</summary>
    public string GuardarImagen(string tokenQR, string? carpeta)
    {
        byte[] png = cliente.ObtenerImagenCobro(tokenQR);
        string destino = string.IsNullOrWhiteSpace(carpeta) ? Directory.GetCurrentDirectory() : carpeta.Trim();
        Directory.CreateDirectory(destino);
        string archivo = Path.Combine(destino, "cobro_" + tokenQR[..Math.Min(8, tokenQR.Length)] + ".png");
        File.WriteAllBytes(archivo, png);
        return Path.GetFullPath(archivo);
    }

    public CobroDto ConsultarCobro(string contenido) => cliente.ConsultarCobro(contenido.Trim());

    /// <summary>
    /// La clave de idempotencia se genera al abrir la confirmación y se reutiliza en los reintentos:
    /// si el primer envío llegó al servidor, el reintento devuelve el mismo comprobante.
    /// </summary>
    public static string NuevaClaveIdempotencia() => Guid.NewGuid().ToString();

    public PagoDto Pagar(string tokenQR, string cuentaOrigen, string clave) =>
        cliente.PagarCobro(tokenQR, CuentaControlador.ValidarCuenta(cuentaOrigen, "La cuenta de origen"), clave);

    public CobroDto CancelarCobro(string tokenQR) => cliente.CancelarCobro(tokenQR.Trim());

    public PagoDto ConsultarComprobante(string referencia) => cliente.ConsultarComprobante(referencia.Trim());

    public List<PagoDto> Historial() => cliente.HistorialPagos();

    public ResumenCobrosDto Cobros(long? idEstablecimiento) => cliente.CobrosRecibidos(idEstablecimiento);

    public RespuestaDto MisCuentas() => cliente.ListarMisCuentas();
}
