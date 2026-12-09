using ec.edu.monster.modelo;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>Menú principal: muestra las opciones según el rol de la sesión.</summary>
    public sealed class MenuControlador : ControladorBase
    {
        [Authorize]
        [HttpGet("Menu")]
        public IActionResult Index()
        {
            return View("menu", Preparar(new MenuPantalla()));
        }

        /// <summary>[Authorize(Roles = ...)] rechazó la página: se vuelve al menú con el aviso.</summary>
        [Authorize]
        [HttpGet("Menu/Denegado")]
        public IActionResult Denegado()
        {
            Avisar("Tu rol no permite abrir esa opción. (AUTH-005)", true);
            return Ir("Menu");
        }

        [AllowAnonymous]
        [HttpGet("Menu/Error")]
        public IActionResult Error()
        {
            // Se muestra aquí mismo: redirigir podría volver a fallar en un ciclo
            return View("error");
        }
    }
}
