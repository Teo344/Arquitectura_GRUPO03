using System;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Inicio y cierre de sesión (RF-01, RF-02). El login es uno solo con selector de tipo
    /// (EMPLEADO o CLIENTE); el rol lo devuelve el servidor y se guarda en la cookie con el token.
    /// </summary>
    public sealed class LoginControlador : ControladorBase
    {
        private readonly AutenticacionSoapService autenticacion;

        public LoginControlador(AutenticacionSoapService autenticacion)
        {
            this.autenticacion = autenticacion;
        }

        [HttpGet("")]
        public IActionResult Inicio()
        {
            return Ir(User.Identity?.IsAuthenticated == true ? "Menu" : "Login");
        }

        /// <summary>volver: página protegida que pidió el login (por ejemplo el cobro abierto desde el QR).</summary>
        [HttpGet("Login")]
        public IActionResult Index(string? tipo, string? volver)
        {
            if (LeerSesion(User) != null)
            {
                return Ir("Menu");
            }
            return View("login", Preparar(new LoginPantalla { Tipo = TipoDe(tipo, volver), Volver = volver }));
        }

        [HttpPost("Login")]
        public async Task<IActionResult> Ingresar(string? tipo, string? usuario, string? clave, string? volver)
        {
            LoginPantalla modelo = new() { Tipo = TipoDe(tipo, volver), Usuario = usuario?.Trim(), Volver = volver };
            if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrEmpty(clave))
            {
                modelo.MostrarMensaje("Ingresa tu usuario y contraseña.", true);
                return View("login", modelo);
            }
            try
            {
                SesionModelo sesion = await autenticacion.IniciarSesionAsync(modelo.Tipo, usuario.Trim(), clave);
                await HttpContext.SignInAsync(CookieAuthenticationDefaults.AuthenticationScheme, CrearPrincipal(sesion),
                    new AuthenticationProperties { IsPersistent = false });
                if (!string.IsNullOrEmpty(volver) && Url.IsLocalUrl(volver))
                {
                    return LocalRedirect(volver);
                }
                return Ir("Menu");
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                modelo.MostrarMensaje(MensajeDe(ex), true);
                return View("login", modelo);
            }
        }

        /// <summary>
        /// Invalida el token en el servidor. Aunque el servidor no responda o el token ya haya
        /// caducado, la sesión local termina y se vuelve al login.
        /// </summary>
        [Authorize]
        [HttpPost("Login/Salir")]
        public async Task<IActionResult> Salir()
        {
            try
            {
                await autenticacion.CerrarSesionAsync(Token);
            }
            catch (ErrorServicioModelo)
            {
                // La sesión local se descarta de todas formas
            }
            return await VolverAlLogin("Sesión cerrada correctamente.", false);
        }

        // Quien llega desde un QR de cobro es un cliente: el selector se abre en "Soy cliente"
        private static TipoUsuario TipoDe(string? tipo, string? volver)
        {
            if (string.Equals(tipo, "CLIENTE", StringComparison.OrdinalIgnoreCase))
            {
                return TipoUsuario.Cliente;
            }
            if (string.Equals(tipo, "EMPLEADO", StringComparison.OrdinalIgnoreCase))
            {
                return TipoUsuario.Empleado;
            }
            return volver != null && volver.Contains("/PagosQR/", StringComparison.OrdinalIgnoreCase)
                ? TipoUsuario.Cliente : TipoUsuario.Empleado;
        }
    }
}
