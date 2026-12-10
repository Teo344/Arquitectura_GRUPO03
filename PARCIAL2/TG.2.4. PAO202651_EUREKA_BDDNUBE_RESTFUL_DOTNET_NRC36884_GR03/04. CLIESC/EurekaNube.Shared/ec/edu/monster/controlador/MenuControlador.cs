using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Menú principal según el rol (sección 2 del README del grupo) y cierre de sesión (RF-02). Para el
/// cliente pregunta si es dueño de algún comercio, para mostrarle además los cobros QR.
/// </summary>
public sealed class MenuControlador : ControladorBase
{
    private readonly MenuVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public MenuControlador(MenuVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    /// <summary>Solo para el cliente: un error aquí no impide usar el menú, solo oculta los cobros.</summary>
    public async Task CargarComerciosAsync()
    {
        if (!sesion.EsCliente)
        {
            return;
        }
        try
        {
            IReadOnlyList<EstablecimientoDto> comercios = await servicio.ListarEstablecimientosAsync(sesion.Token);
            if (Activo)
            {
                vista.MostrarComercios(comercios);
            }
        }
        catch (ErrorServicioModelo ex) when (ex.RequiereNuevoLogin)
        {
            if (Activo)
            {
                vista.VolverAlLogin(MensajeDe(ex));
            }
        }
        catch (ErrorServicioModelo)
        {
        }
    }

    /// <summary>
    /// Invalida el token en el servidor. Aunque el servidor no responda o el token ya haya caducado,
    /// la sesión local termina y se vuelve al login.
    /// </summary>
    public async Task CerrarSesionAsync()
    {
        vista.SetProcesando(true);
        try
        {
            await servicio.CerrarSesionAsync(sesion.Token);
        }
        catch (Exception)
        {
            // La sesión local se descarta de todas formas (RF-02)
        }
        vista.Salir("Sesión cerrada correctamente.");
    }
}
