using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Agencias activas (RF-11), ruta a una agencia con alternativas, la más rápida y la más corta (RF-12) y
/// la agencia más conveniente (RF-13). OSRM lo consulta el servidor; el escritorio solo dibuja en Leaflet
/// lo que recibe. El origen se elige de una lista de puntos de Quito, se escribe o se marca en el mapa.
/// </summary>
public sealed class AgenciaControlador : ControladorBase
{
    private readonly AgenciasVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public AgenciaControlador(AgenciasVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public Task ListarAsync() => EjecutarAsync(vista, () => servicio.ListarAgenciasAsync(sesion.Token), vista.MostrarAgencias);

    public async Task CalcularRutaAsync(string? codigoAgencia, string? latitud, string? longitud)
    {
        (decimal Latitud, decimal Longitud) origen = default;
        if (Validar(vista, () =>
            {
                if (string.IsNullOrWhiteSpace(codigoAgencia))
                {
                    throw new ArgumentException("Elige la agencia de destino.");
                }
                origen = Validaciones.Coordenadas(latitud, longitud);
            }))
        {
            await EjecutarAsync(vista, () => servicio.CalcularRutaAsync(sesion.Token, codigoAgencia!, origen.Latitud, origen.Longitud),
                vista.MostrarRuta);
        }
    }

    public async Task AgenciaMasConvenienteAsync(string? latitud, string? longitud)
    {
        (decimal Latitud, decimal Longitud) origen = default;
        if (Validar(vista, () => origen = Validaciones.Coordenadas(latitud, longitud)))
        {
            await EjecutarAsync(vista, () => servicio.AgenciaMasConvenienteAsync(sesion.Token, origen.Latitud, origen.Longitud),
                vista.MostrarRecomendacion);
        }
    }
}
