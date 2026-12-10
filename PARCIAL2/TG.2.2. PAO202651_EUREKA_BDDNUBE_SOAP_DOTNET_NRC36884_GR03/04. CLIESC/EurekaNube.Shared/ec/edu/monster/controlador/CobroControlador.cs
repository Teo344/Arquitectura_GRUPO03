using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Cobros QR dinámicos del comercio: generar un cobro con importe y vigencia y mostrar su imagen (RF-17),
/// cancelarlo mientras está pendiente (RF-20) y ver los cobros y lo cobrado (RF-23). Los usa el cliente
/// dueño del comercio (solo sobre los suyos) y el Administrador (sobre todos).
/// </summary>
public sealed class CobroControlador : ControladorBase
{
    public const int VigenciaPorDefecto = 15;
    public const int VigenciaMaxima = 60;

    private readonly CobrosVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public CobroControlador(CobrosVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public async Task CargarAsync()
    {
        if (await EjecutarAsync(vista, () => servicio.ListarEstablecimientosAsync(sesion.Token), vista.MostrarComercios))
        {
            await CobrosRecibidosAsync(null);
        }
    }

    public Task CobrosRecibidosAsync(long? idComercio) =>
        EjecutarAsync(vista, () => servicio.CobrosRecibidosAsync(sesion.Token, idComercio), vista.MostrarResumen);

    public async Task GenerarAsync(long? idComercio, string? textoImporte, string? concepto, string? textoMinutos)
    {
        decimal importe = 0;
        int minutos = VigenciaPorDefecto;
        string? detalle = null;
        if (!Validar(vista, () =>
            {
                if (idComercio == null)
                {
                    throw new ArgumentException("Elige el comercio que cobra.");
                }
                importe = Validaciones.Importe(textoImporte);
                detalle = Validaciones.TextoOpcional(concepto, 150, "el concepto");
                if (!string.IsNullOrWhiteSpace(textoMinutos)
                    && (!int.TryParse(textoMinutos.Trim(), out minutos) || minutos < 1 || minutos > VigenciaMaxima))
                {
                    throw new ArgumentException($"La vigencia va de 1 a {VigenciaMaxima} minutos.");
                }
            }))
        {
            return;
        }
        CobroDto? cobro = null;
        if (await EjecutarAsync(vista, () => servicio.GenerarCobroAsync(sesion.Token, idComercio!.Value, importe, detalle, minutos),
                c => cobro = c) && cobro != null && Activo)
        {
            // Primero se refresca la lista: cada llamada limpia el mensaje anterior de la vista
            await CobrosRecibidosAsync(null);
            await MostrarConImagenAsync(cobro, "Cobro generado. Muestra el QR al cliente para que lo pague.");
        }
    }

    /// <summary>Vuelve a pedir la imagen de un cobro de la lista.</summary>
    public Task VerAsync(CobroDto cobro) => MostrarConImagenAsync(cobro, null);

    public async Task CancelarAsync(CobroDto cobro)
    {
        CobroDto? cancelado = null;
        if (await EjecutarAsync(vista, () => servicio.CancelarCobroAsync(sesion.Token, cobro.TokenQR), c => cancelado = c)
            && cancelado != null && Activo)
        {
            await CobrosRecibidosAsync(null);
            vista.MostrarCobro(cancelado, null, "Cobro cancelado: ya no se puede pagar.");
        }
    }

    private Task MostrarConImagenAsync(CobroDto cobro, string? mensaje) =>
        EjecutarAsync(vista, () => servicio.ObtenerImagenCobroAsync(sesion.Token, cobro.TokenQR),
            imagen => vista.MostrarCobro(cobro, imagen, mensaje));
}
