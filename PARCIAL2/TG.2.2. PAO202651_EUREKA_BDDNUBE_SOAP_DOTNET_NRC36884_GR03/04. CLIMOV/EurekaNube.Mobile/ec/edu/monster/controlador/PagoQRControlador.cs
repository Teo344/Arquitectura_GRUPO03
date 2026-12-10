using System;
using System.Linq;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Pago con QR dinámico en tres pasos (RF-18, RF-19): 1) leer el QR con la cámara o pegar su
    /// contenido; 2) ver el cobro y elegir la cuenta; 3) confirmar. El importe lo fija el comercio.
    /// La clave de idempotencia se genera al pedir la confirmación y se reutiliza si se reintenta
    /// después de un error de comunicación: el servidor nunca cobra dos veces.
    /// </summary>
    public sealed class PagoQRControlador : ControladorBase
    {
        private readonly PagoQRVista vista;
        private readonly PagoQRSoapService servicio;
        private readonly CuentaSoapService cuentas;
        private readonly SesionModelo sesion;

        public PagoQRControlador(PagoQRVista vista, PagoQRSoapService servicio, CuentaSoapService cuentas, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.cuentas = cuentas;
            this.sesion = sesion;
        }

        /// <summary>Valida el contenido leído o pegado y muestra el cobro con las cuentas activas del cliente.</summary>
        public async Task ConsultarCobroAsync(string? contenido)
        {
            string limpio;
            try
            {
                limpio = Validacion.ContenidoQR(contenido);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                CobroModelo cobro = await servicio.ConsultarCobroAsync(sesion.Token, limpio);
                MisCuentasModelo mias = await cuentas.ListarMisCuentasAsync(sesion.Token);
                if (!Activo)
                {
                    return;
                }
                vista.SetProcesando(false);
                vista.MostrarCobro(cobro, mias.Cuentas.Where(c => c.Activa).OrderByDescending(c => c.Moneda == cobro.Moneda).ToList());
                if (!cobro.EsPendiente)
                {
                    vista.MostrarMensaje(cobro.Estado switch
                    {
                        "EXPIRADO" => "El cobro expiró. Pide al comercio que genere uno nuevo. (QR-002)",
                        "PAGADO" => "Este cobro ya fue pagado. (QR-004)",
                        "CANCELADO" => "El comercio canceló este cobro. (QR-004)",
                        _ => "Este cobro ya no se puede pagar."
                    }, true);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>Valida la cuenta y pide la confirmación con una clave de idempotencia nueva.</summary>
        public void Preparar(CobroModelo cobro, string? cuenta)
        {
            try
            {
                string origen = Validacion.Cuenta(cuenta, "La cuenta de origen");
                if (!cobro.EsPendiente)
                {
                    throw new ArgumentException("Este cobro está " + cobro.Estado + " y ya no se puede pagar.");
                }
                vista.PedirConfirmacion(origen, PagoQRSoapService.NuevaClaveIdempotencia());
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
            }
        }

        /// <summary>Paga el cobro (RF-19) y muestra el comprobante.</summary>
        public async Task PagarAsync(CobroModelo cobro, string cuenta, string claveIdempotencia)
        {
            vista.SetProcesando(true);
            try
            {
                PagoModelo pago = await servicio.PagarCobroAsync(sesion.Token, cobro.TokenQR ?? "", cuenta, claveIdempotencia);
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
                if (ex is ErrorServicioModelo servicioError && servicioError.Codigo == null)
                {
                    // No se sabe si el pago llegó: se reintenta con la MISMA clave
                    vista.PermitirReintento(MensajeDe(ex) + " Puedes reintentar: no se cobrará dos veces.");
                    return;
                }
                vista.MostrarMensaje(MensajeDe(ex), true);
            }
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
