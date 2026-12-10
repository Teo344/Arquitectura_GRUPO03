using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Pago de un cobro QR por el Cliente: leer el QR (imagen o contenido pegado), consultar el cobro (RF-18),
/// confirmar con una cuenta propia y pagar (RF-19). El importe NO se envía: lo cobra el servidor del cobro
/// guardado. La clave de idempotencia se genera al abrir la confirmación y se reutiliza si hay que
/// reintentar, así un reintento devuelve el mismo comprobante y no cobra dos veces.
/// </summary>
public sealed class PagoQRControlador : ControladorBase
{
    private readonly PagarQRVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    // Clave del pago en curso: la misma mientras no cambien el cobro ni la cuenta y no se haya completado
    private (string TokenQR, string Cuenta, string Clave)? pendiente;

    public PagoQRControlador(PagarQRVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public Task CargarCuentasAsync() =>
        EjecutarAsync(vista, () => servicio.ListarMisCuentasAsync(sesion.Token), r => vista.MostrarCuentasPropias(r.Cuentas));

    /// <summary>Lee el QR con el lector de la plataforma (imagen en escritorio, cámara en el móvil).</summary>
    public async Task LeerQRAsync(ILectorQR lector)
    {
        string? contenido;
        try
        {
            contenido = await lector.LeerAsync();
        }
        catch (ArgumentException ex)
        {
            vista.MostrarMensaje(ex.Message, true);
            return;
        }
        if (contenido != null && Activo)
        {
            vista.MostrarContenido(contenido);
            await ConsultarAsync(contenido);
        }
    }

    public async Task ConsultarAsync(string? contenido)
    {
        string texto = contenido?.Trim() ?? "";
        if (texto.Length == 0)
        {
            vista.MostrarMensaje("Pega el contenido del QR (la URL) o el token del cobro.", true);
            return;
        }
        await EjecutarAsync(vista, () => servicio.ConsultarCobroAsync(sesion.Token, texto), vista.MostrarCobro);
    }

    /// <summary>Valida y abre la confirmación; aquí nace (o se reutiliza) la clave de idempotencia.</summary>
    public void PrepararPago(CobroDto cobro, string? cuentaOrigen)
    {
        Validar(vista, () =>
        {
            if (cobro.Estado != "PENDIENTE")
            {
                throw new ArgumentException($"Este cobro está {cobro.Estado.ToLowerInvariant()}: no se puede pagar.");
            }
            string cuenta = Validaciones.Cuenta(cuentaOrigen, "La cuenta de origen");
            if (pendiente is not { } p || p.TokenQR != cobro.TokenQR || p.Cuenta != cuenta)
            {
                pendiente = (cobro.TokenQR, cuenta, Guid.NewGuid().ToString());
            }
            vista.PedirConfirmacion(cobro, cuenta);
        });
    }

    public async Task PagarAsync()
    {
        if (pendiente is not { } p)
        {
            return;
        }
        vista.SetProcesando(true);
        try
        {
            PagoDto pago = await servicio.PagarCobroAsync(sesion.Token, p.TokenQR, p.Cuenta, p.Clave);
            pendiente = null;
            if (Activo)
            {
                vista.SetProcesando(false);
                vista.MostrarComprobante(pago);
            }
        }
        catch (ErrorServicioModelo ex) when (ex.EsComunicacion && Activo)
        {
            // No se sabe si el pago llegó: se conserva la clave para que el reintento no cobre dos veces
            vista.SetProcesando(false);
            vista.MostrarMensaje(ex.Message + " Puedes reintentar el pago: no se cobrará dos veces.", true);
        }
        catch (Exception ex)
        {
            MostrarError(vista, ex);
        }
    }
}
