using System;
using System.Collections.Generic;
using System.Security.Claims;
using System.Text.Json;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Comportamiento común de los controladores web: la sesión sale de la cookie de autenticación
    /// (token del servidor y rol), los mensajes viajan entre redirecciones (PRG) y los errores del
    /// servidor se muestran con su código. AUTH-003 cierra la sesión local y vuelve al login.
    /// </summary>
    public abstract class ControladorBase : Controller
    {
        public const string ClaveToken = "token";
        public const string ClaveExpira = "expiraEn";
        public const string ClaveCodigoCliente = "codigoCliente";
        public const string ClaveCodigoEmpleado = "codigoEmpleado";
        public const string ClaveCodigoSucursal = "codigoSucursal";
        public const string ClaveSucursal = "sucursal";

        private const string ClaveMensaje = "Mensaje";
        private const string ClaveMensajeError = "MensajeError";
        private const string ClaveComprobante = "Comprobante";

        private SesionModelo? sesion;

        /// <summary>Sesión de la cookie; solo existe en acciones con [Authorize].</summary>
        protected SesionModelo Sesion
        {
            get { return sesion ??= LeerSesion(User) ?? throw new InvalidOperationException("No hay sesión activa."); }
        }

        protected string Token
        {
            get { return Sesion.Token; }
        }

        /// <summary>Lee la sesión guardada en los claims de la cookie.</summary>
        public static SesionModelo? LeerSesion(ClaimsPrincipal usuario)
        {
            string? token = usuario.FindFirstValue(ClaveToken);
            string? rol = usuario.FindFirstValue(ClaimTypes.Role);
            if (usuario.Identity?.IsAuthenticated != true || token == null || rol == null)
            {
                return null;
            }
            return new SesionModelo(token, usuario.FindFirstValue(ClaveExpira), rol,
                usuario.FindFirstValue(ClaveCodigoCliente), usuario.FindFirstValue(ClaveCodigoEmpleado),
                usuario.FindFirstValue(ClaimTypes.Name), usuario.FindFirstValue(ClaveCodigoSucursal),
                usuario.FindFirstValue(ClaveSucursal));
        }

        /// <summary>Completa la sesión y el mensaje pendiente (de una redirección) en el modelo de la vista.</summary>
        protected T Preparar<T>(T modelo) where T : PantallaModelo
        {
            modelo.Sesion = LeerSesion(User);
            if (TempData[ClaveMensaje] is string mensaje)
            {
                modelo.MostrarMensaje(mensaje, TempData[ClaveMensajeError] is bool error && error);
            }
            return modelo;
        }

        /// <summary>Deja un mensaje para la siguiente pantalla (después de una redirección).</summary>
        protected void Avisar(string mensaje, bool esError)
        {
            TempData[ClaveMensaje] = mensaje;
            TempData[ClaveMensajeError] = esError;
        }

        protected void GuardarComprobante(ComprobanteModelo comprobante)
        {
            TempData[ClaveComprobante] = JsonSerializer.Serialize(comprobante);
        }

        protected ComprobanteModelo? TomarComprobante()
        {
            return TempData[ClaveComprobante] is string json ? JsonSerializer.Deserialize<ComprobanteModelo>(json) : null;
        }

        /// <summary>AUTH-003: el token ya no es válido y hay que volver a iniciar sesión.</summary>
        protected static bool RequiereNuevoLogin(Exception error)
        {
            return error is ErrorServicioModelo servicio && servicio.RequiereNuevoLogin;
        }

        /// <summary>Mensaje para el usuario con el código del contrato cuando el servidor lo envía.</summary>
        protected static string MensajeDe(Exception error)
        {
            string mensaje = string.IsNullOrWhiteSpace(error.Message) ? "No se pudo completar la operación." : error.Message;
            if (error is ErrorServicioModelo servicio && servicio.Codigo != null)
            {
                return mensaje + " (" + servicio.Codigo + ")";
            }
            return mensaje;
        }

        /// <summary>Errores que se muestran en la pantalla: los del servidor y los de formato.</summary>
        protected static bool EsErrorMostrable(Exception error)
        {
            return error is ErrorServicioModelo || error is ArgumentException;
        }

        /// <summary>Descarta la cookie y vuelve al login con un mensaje (sesión vencida o cerrada).</summary>
        protected async Task<IActionResult> VolverAlLogin(string mensaje, bool esError)
        {
            await HttpContext.SignOutAsync(CookieAuthenticationDefaults.AuthenticationScheme);
            Avisar(mensaje, esError);
            return Ir("Login");
        }

        /// <summary>Redirige a una ruta de la aplicación (respeta la carpeta virtual de IIS).</summary>
        protected IActionResult Ir(string ruta)
        {
            return Redirect(Url.Content("~/" + ruta));
        }

        /// <summary>
        /// Ejecuta la acción y muestra la vista con el modelo. Si el servidor o la validación
        /// fallan, la vista se muestra con el mensaje de error; AUTH-003 vuelve al login.
        /// </summary>
        protected async Task<IActionResult> Mostrar<T>(string vista, T modelo, Func<Task> accion) where T : PantallaModelo
        {
            try
            {
                await accion();
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                modelo.MostrarMensaje(MensajeDe(ex), true);
            }
            return View(vista, modelo);
        }

        /// <summary>Ejecuta una acción que cambia datos y redirige (PRG) con el mensaje de éxito o de error.</summary>
        protected async Task<IActionResult> Aplicar(Func<Task<string>> accion, Func<IActionResult> destino)
        {
            try
            {
                Avisar(await accion(), false);
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                Avisar(MensajeDe(ex), true);
            }
            return destino();
        }

        /// <summary>Claims de la cookie a partir de la sesión que devolvió el servidor.</summary>
        public static ClaimsPrincipal CrearPrincipal(SesionModelo sesion)
        {
            List<Claim> claims = new()
            {
                new Claim(ClaveToken, sesion.Token),
                new Claim(ClaimTypes.Role, sesion.Rol),
                new Claim(ClaimTypes.Name, sesion.NombreEmpleado ?? sesion.CodigoCliente ?? "usuario")
            };
            Agregar(claims, ClaveExpira, sesion.ExpiraEn);
            Agregar(claims, ClaveCodigoCliente, sesion.CodigoCliente);
            Agregar(claims, ClaveCodigoEmpleado, sesion.CodigoEmpleado);
            Agregar(claims, ClaveCodigoSucursal, sesion.CodigoSucursal);
            Agregar(claims, ClaveSucursal, sesion.Sucursal);
            return new ClaimsPrincipal(new ClaimsIdentity(claims, CookieAuthenticationDefaults.AuthenticationScheme));
        }

        private static void Agregar(List<Claim> claims, string tipo, string? valor)
        {
            if (!string.IsNullOrWhiteSpace(valor))
            {
                claims.Add(new Claim(tipo, valor));
            }
        }
    }
}
