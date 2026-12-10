using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Cobros de los comercios (RF-23): cantidad y total de los pagos recibidos, los cobros generados
    /// y el detalle de pagos. El administrador ve todos los comercios; el cliente dueño, los suyos.
    /// </summary>
    [Authorize(Roles = SesionModelo.Administrador + "," + SesionModelo.Cliente)]
    public sealed class CobrosControlador : ControladorBase
    {
        private readonly IServicioEureka servicio;

        public CobrosControlador(IServicioEureka servicio)
        {
            this.servicio = servicio;
        }

        /// <summary>comercio: filtra por un comercio; sin él, todos los que ve la sesión.</summary>
        [HttpGet("Cobros")]
        public Task<IActionResult> Index(long? comercio)
        {
            CobrosPantalla modelo = Preparar(new CobrosPantalla { Comercio = comercio });
            return Mostrar("cobros", modelo, async () =>
            {
                modelo.Establecimientos = await servicio.ListarEstablecimientosAsync(Token);
                modelo.Cobros = await servicio.CobrosRecibidosAsync(Token, comercio);
            });
        }
    }
}
