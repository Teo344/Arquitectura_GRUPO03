using ec.edu.monster.modelo;

namespace ec.edu.monster.controlador;

/// <summary>Lo que todas las vistas ofrecen a su controlador.</summary>
public interface IVistaOperacion
{
    void SetProcesando(bool procesando);

    void MostrarMensaje(string texto, bool esError);

    /// <summary>AUTH-003: la sesión caducó; la vista vuelve al login con el mensaje.</summary>
    void VolverAlLogin(string texto);
}

/// <summary>
/// Comportamiento común de los controladores: las llamadas al servidor son asíncronas y no bloquean la
/// interfaz; si la vista ya se cerró, las respuestas que lleguen después se descartan. Un AUTH-003 lleva
/// al login y cualquier otro error se muestra con su código (por ejemplo "… (AUTH-005)").
/// </summary>
public abstract class ControladorBase
{
    private volatile bool activo = true;

    protected bool Activo => activo;

    /// <summary>La vista se cerró: las respuestas que lleguen después se descartan.</summary>
    public void Detener()
    {
        activo = false;
    }

    /// <summary>
    /// Ejecuta una llamada al servidor con el indicador de carga, y entrega el resultado a la vista solo si
    /// sigue abierta. Devuelve false si falló (el error ya se mostró).
    /// </summary>
    protected async Task<bool> EjecutarAsync<T>(IVistaOperacion vista, Func<Task<T>> llamada, Action<T> alTerminar)
    {
        vista.SetProcesando(true);
        try
        {
            T resultado = await llamada();
            if (Activo)
            {
                vista.SetProcesando(false);
                alTerminar(resultado);
            }
            return true;
        }
        catch (Exception ex)
        {
            MostrarError(vista, ex);
            return false;
        }
    }

    protected void MostrarError(IVistaOperacion vista, Exception error)
    {
        if (!Activo)
        {
            return;
        }
        vista.SetProcesando(false);
        if (error is ErrorServicioModelo servicio && servicio.RequiereNuevoLogin)
        {
            vista.VolverAlLogin(MensajeDe(error));
            return;
        }
        vista.MostrarMensaje(MensajeDe(error), true);
    }

    /// <summary>Mensaje para el usuario con el código del contrato cuando el servidor lo envía.</summary>
    protected static string MensajeDe(Exception error)
    {
        string mensaje = string.IsNullOrWhiteSpace(error.Message) ? "No se pudo completar la operación." : error.Message;
        if (error is ErrorServicioModelo servicio && servicio.Codigo != null)
        {
            return mensaje + " (" + servicio.Codigo + ")";
        }
        return mensaje;
    }

    /// <summary>Valida en el cliente; si falla, muestra el mensaje y devuelve false.</summary>
    protected static bool Validar(IVistaOperacion vista, Action validacion)
    {
        try
        {
            validacion();
            return true;
        }
        catch (ArgumentException ex)
        {
            vista.MostrarMensaje(ex.Message, true);
            return false;
        }
    }
}
