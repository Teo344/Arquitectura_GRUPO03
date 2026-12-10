using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Historial de pagos con QR del cliente (RF-22) y comprobante de un pago por su referencia (RF-21). El
/// comprobante solo lo ve el pagador, el dueño del comercio o el Administrador; uno ajeno responde CTA-001.
/// </summary>
public sealed class PagosControlador : ControladorBase
{
    private readonly PagosVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public PagosControlador(PagosVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public async Task HistorialAsync()
    {
        if (sesion.EsCliente)
        {
            await EjecutarAsync(vista, () => servicio.HistorialPagosAsync(sesion.Token), vista.MostrarHistorial);
        }
    }

    public async Task ComprobanteAsync(string? referencia)
    {
        string limpia = "";
        if (Validar(vista, () => limpia = Validaciones.Texto(referencia, 40, "la referencia del pago")))
        {
            await EjecutarAsync(vista, () => servicio.ConsultarComprobanteAsync(sesion.Token, limpia), vista.MostrarComprobante);
        }
    }
}
