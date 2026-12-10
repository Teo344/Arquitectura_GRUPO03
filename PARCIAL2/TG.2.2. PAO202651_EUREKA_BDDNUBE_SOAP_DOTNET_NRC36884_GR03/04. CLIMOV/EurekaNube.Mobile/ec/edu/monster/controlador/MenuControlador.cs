using System;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>Controlador del menú principal: abre cada opción del rol y cierra la sesión (RF-02).</summary>
    public sealed class MenuControlador : ControladorBase
    {
        private readonly MenuVista vista;
        private readonly AutenticacionSoapService autenticacion;
        private readonly SesionModelo sesion;

        public MenuControlador(MenuVista vista, AutenticacionSoapService autenticacion, SesionModelo sesion)
        {
            this.vista = vista;
            this.autenticacion = autenticacion;
            this.sesion = sesion;
        }

        /// <summary>Abre la pantalla de una opción del menú (ruta de la vista Blazor).</summary>
        public void Abrir(string ruta)
        {
            vista.MostrarPantalla(ruta);
        }

        /// <summary>
        /// Invalida el token en el servidor. Aunque el servidor no responda o el token ya haya
        /// caducado, la sesión local termina y se vuelve al login.
        /// </summary>
        public async Task CerrarSesionAsync()
        {
            vista.SetProcesando(true);
            try
            {
                await autenticacion.CerrarSesionAsync(sesion.Token);
            }
            catch (Exception)
            {
                // La sesión local se descarta de todas formas (RF-02)
            }
            vista.VolverAlLogin("Sesión cerrada correctamente.", false);
        }
    }
}
