using System;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>Comprobante de un pago con QR (RF-21): el pagador o el administrador; uno ajeno responde CTA-001.</summary>
    public sealed class ComprobanteControlador : ControladorBase
    {
        private readonly ComprobanteVista vista;
        private readonly PagoQRSoapService servicio;
        private readonly SesionModelo sesion;

        public ComprobanteControlador(ComprobanteVista vista, PagoQRSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        public async Task BuscarAsync(string? referencia)
        {
            string limpia;
            try
            {
                limpia = Validacion.Referencia(referencia);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                PagoModelo pago = await servicio.ConsultarComprobanteAsync(sesion.Token, limpia);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarPago(pago);
                }
            }
            catch (Exception ex)
            {
                if (!Activo)
                {
                    return;
                }
                vista.SetProcesando(false);
                if (RequiereNuevoLogin(ex))
                {
                    vista.VolverAlLogin(MensajeDe(ex));
                    return;
                }
                vista.MostrarMensaje(MensajeDe(ex), true);
            }
        }
    }
}
