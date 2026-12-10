using System;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>Cuentas del cliente con el total por moneda de las cuentas activas (RF-08).</summary>
    public sealed class MisCuentasControlador : ControladorBase
    {
        private readonly MisCuentasVista vista;
        private readonly CuentaSoapService servicio;
        private readonly SesionModelo sesion;

        public MisCuentasControlador(MisCuentasVista vista, CuentaSoapService servicio, SesionModelo sesion)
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
                MisCuentasModelo mias = await servicio.ListarMisCuentasAsync(sesion.Token);
                if (!Activo)
                {
                    return;
                }
                vista.SetProcesando(false);
                vista.MostrarCuentas(mias);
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

        public void VerMovimientos(string? cuenta)
        {
            vista.AbrirMovimientos(cuenta ?? "");
        }
    }
}
