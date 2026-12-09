using System;
using System.Collections.Generic;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Cobros de los comercios (RF-23): cantidad y total de los pagos recibidos, los cobros generados
    /// y el detalle de pagos. El administrador ve todos los comercios; el cliente dueño, los suyos.
    /// </summary>
    public sealed class CobrosControlador : ControladorBase
    {
        private readonly CobrosVista vista;
        private readonly PagoQRSoapService servicio;
        private readonly SesionModelo sesion;

        public CobrosControlador(CobrosVista vista, PagoQRSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        public async Task CargarComerciosAsync()
        {
            try
            {
                IReadOnlyList<EstablecimientoModelo> comercios = await servicio.ListarEstablecimientosAsync(sesion.Token);
                if (Activo)
                {
                    vista.MostrarComercios(comercios);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>comercio: filtra por un comercio; null son todos los que ve la sesión.</summary>
        public async Task ConsultarAsync(long? comercio)
        {
            vista.SetProcesando(true);
            try
            {
                CobrosModelo cobros = await servicio.CobrosRecibidosAsync(sesion.Token, comercio);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarCobros(cobros);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public void VerComprobante(PagoModelo pago)
        {
            vista.AbrirComprobante(pago.Referencia ?? "");
        }

        private void MostrarError(Exception error)
        {
            if (!Activo)
            {
                return;
            }
            vista.SetProcesando(false);
            if (RequiereNuevoLogin(error))
            {
                vista.VolverAlLogin(MensajeDe(error));
                return;
            }
            vista.MostrarMensaje(MensajeDe(error), true);
        }
    }
}
