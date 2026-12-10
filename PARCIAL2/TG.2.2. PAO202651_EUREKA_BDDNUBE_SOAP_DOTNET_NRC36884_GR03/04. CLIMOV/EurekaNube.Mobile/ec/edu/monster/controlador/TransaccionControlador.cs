using System;
using System.Linq;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Depósitos (RF-05), retiros (RF-06) y transferencias (RF-07). El cajero registra las tres; el
    /// cliente solo transfiere desde una de sus cuentas activas. Valida los datos antes de enviarlos
    /// para orientar al usuario; el servidor vuelve a validar todas las reglas de negocio.
    /// </summary>
    public sealed class TransaccionControlador : ControladorBase
    {
        private readonly TransaccionVista vista;
        private readonly TransaccionSoapService servicio;
        private readonly CuentaSoapService cuentas;
        private readonly SesionModelo sesion;

        public TransaccionControlador(TransaccionVista vista, TransaccionSoapService servicio, CuentaSoapService cuentas, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.cuentas = cuentas;
            this.sesion = sesion;
        }

        /// <summary>El cliente elige la cuenta de origen entre sus cuentas activas.</summary>
        public async Task CargarCuentasPropiasAsync()
        {
            if (!sesion.EsCliente)
            {
                return;
            }
            vista.SetProcesando(true);
            try
            {
                MisCuentasModelo mias = await cuentas.ListarMisCuentasAsync(sesion.Token);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarCuentasPropias(mias.Cuentas.Where(c => c.Activa).ToList());
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>
        /// Valida los datos escritos y, si son correctos, pide a la vista la confirmación del
        /// usuario antes de registrar nada.
        /// </summary>
        public void Preparar(TipoTransaccion tipo, string? cuenta, string? cuentaDestino, string? textoImporte)
        {
            try
            {
                vista.PedirConfirmacion(Validar(tipo, cuenta, cuentaDestino, textoImporte));
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
            }
        }

        public async Task EjecutarAsync(TransaccionModelo modelo)
        {
            vista.SetProcesando(true);
            try
            {
                ResultadoTransaccionModelo resultado = await servicio.RegistrarAsync(sesion.Token, modelo);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarResultado(modelo, resultado);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>RN-01 y RN-04, con los mismos mensajes que los demás clientes.</summary>
        private static TransaccionModelo Validar(TipoTransaccion tipo, string? cuenta, string? cuentaDestino, string? textoImporte)
        {
            bool transferencia = tipo == TipoTransaccion.Transferencia;
            string origen = Validacion.Cuenta(cuenta, transferencia ? "La cuenta de origen" : "La cuenta");
            string? destino = null;
            if (transferencia)
            {
                destino = Validacion.Cuenta(cuentaDestino, "La cuenta de destino");
                if (destino == origen)
                {
                    throw new ArgumentException("La cuenta de destino debe ser diferente de la cuenta de origen.");
                }
            }
            return new TransaccionModelo(tipo, origen, destino, Validacion.Importe(textoImporte));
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
