using System.Linq;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Consultas (RF-03, RF-04) para los tres roles y mis cuentas (RF-08) para el cliente. Una
    /// cuenta ajena responde CTA-001 en el servidor, igual que una inexistente.
    /// </summary>
    [Authorize]
    public sealed class CuentaControlador : ControladorBase
    {
        private readonly IServicioEureka servicio;

        public CuentaControlador(IServicioEureka servicio)
        {
            this.servicio = servicio;
        }

        /// <summary>modo: cuenta (datos y saldo) o movimientos.</summary>
        [HttpGet("Consultas")]
        public Task<IActionResult> Index(string? modo, string? cuenta)
        {
            ConsultaPantalla modelo = Preparar(new ConsultaPantalla { EsCuenta = modo != "movimientos", Cuenta = cuenta?.Trim() });
            return Mostrar("consultas", modelo, async () =>
            {
                if (Sesion.EsCliente)
                {
                    modelo.CuentasPropias = (await servicio.ListarMisCuentasAsync(Token)).Cuentas;
                }
                if (string.IsNullOrWhiteSpace(cuenta))
                {
                    return;
                }
                string codigo = Validacion.Cuenta(cuenta);
                if (modelo.EsCuenta)
                {
                    modelo.DatosCuenta = await servicio.ConsultarCuentaAsync(Token, codigo);
                }
                else
                {
                    modelo.Movimientos = await servicio.ConsultarMovimientosAsync(Token, codigo);
                    if (modelo.Movimientos.Count == 0)
                    {
                        modelo.MostrarMensaje("La cuenta " + codigo + " no registra movimientos.", false);
                    }
                }
            });
        }

        [Authorize(Roles = SesionModelo.Cliente)]
        [HttpGet("MisCuentas")]
        public Task<IActionResult> MisCuentas()
        {
            MisCuentasPantalla modelo = Preparar(new MisCuentasPantalla());
            return Mostrar("miscuentas", modelo, async () =>
            {
                modelo.MisCuentas = await servicio.ListarMisCuentasAsync(Token);
                if (!modelo.MisCuentas.Cuentas.Any())
                {
                    modelo.MostrarMensaje("No tienes cuentas registradas. Acércate a una agencia para abrir una.", false);
                }
            });
        }
    }
}
