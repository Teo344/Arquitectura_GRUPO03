using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Consulta de cuenta (RF-03) y de movimientos (RF-04). El cliente solo consulta sus propias
    /// cuentas: se le ofrecen en una lista (RF-08) y el servidor responde CTA-001 si pide una ajena.
    /// </summary>
    public sealed class CuentaControlador : ControladorBase
    {
        private readonly CuentaVista vista;
        private readonly CuentaSoapService servicio;
        private readonly SesionModelo sesion;

        public CuentaControlador(CuentaVista vista, CuentaSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        /// <summary>Cuentas del cliente para elegir la que se consulta.</summary>
        public async Task CargarCuentasPropiasAsync()
        {
            if (!sesion.EsCliente)
            {
                return;
            }
            vista.SetProcesando(true);
            try
            {
                MisCuentasModelo mias = await servicio.ListarMisCuentasAsync(sesion.Token);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarCuentasPropias(mias.Cuentas);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task ConsultarCuentaAsync(string? cuenta)
        {
            string codigo;
            try
            {
                codigo = Validacion.Cuenta(cuenta);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                CuentaModelo resultado = await servicio.ConsultarCuentaAsync(sesion.Token, codigo);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarCuenta(resultado);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task ConsultarMovimientosAsync(string? cuenta)
        {
            string codigo;
            try
            {
                codigo = Validacion.Cuenta(cuenta);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                IReadOnlyList<MovimientoModelo> movimientos = await servicio.ConsultarMovimientosAsync(sesion.Token, codigo);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarMovimientos(codigo, movimientos);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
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
