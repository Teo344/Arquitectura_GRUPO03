using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Coordina la vista de acceso y el servicio de autenticación (RF-01): un solo login con tipo.</summary>
public sealed class LoginControlador : ControladorBase
{
    private readonly LoginVista vista;
    private readonly IServicioEureka servicio;

    public LoginControlador(LoginVista vista, IServicioEureka servicio)
    {
        this.vista = vista;
        this.servicio = servicio;
    }

    public async Task IniciarSesionAsync(TipoUsuario tipo, string? usuario, string? clave)
    {
        string usuarioLimpio = usuario?.Trim() ?? "";
        if (usuarioLimpio.Length == 0 || string.IsNullOrEmpty(clave))
        {
            vista.MostrarMensaje("Ingresa tu usuario y contraseña.", true);
            return;
        }

        vista.SetProcesando(true);
        vista.MostrarMensaje("Conectando con el servidor...", false);
        try
        {
            SesionModelo sesion = await servicio.IniciarSesionAsync(tipo, usuarioLimpio, clave);
            if (!Activo)
            {
                return;
            }
            vista.SetProcesando(false);
            vista.AbrirMenu(sesion);
        }
        catch (Exception ex)
        {
            if (!Activo)
            {
                return;
            }
            vista.SetProcesando(false);
            vista.MostrarMensaje(MensajeDe(ex), true);
            vista.LimpiarClave();
        }
    }
}
