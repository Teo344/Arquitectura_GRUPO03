using System;
using System.Collections.Generic;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>Historial de pagos con QR del cliente (RF-22), del más reciente al más antiguo.</summary>
    public sealed class HistorialControlador : ControladorBase
    {
        private readonly HistorialVista vista;
        private readonly PagoQRSoapService servicio;
        private readonly SesionModelo sesion;

        public HistorialControlador(HistorialVista vista, PagoQRSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        public async Task CargarAsync()
        {
            vista.SetProcesando(true);
            try
            {
                IReadOnlyList<PagoModelo> pagos = await servicio.HistorialPagosAsync(sesion.Token);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarPagos(pagos);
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

        public void VerComprobante(PagoModelo pago)
        {
            vista.AbrirComprobante(pago.Referencia ?? "");
        }
    }
}
