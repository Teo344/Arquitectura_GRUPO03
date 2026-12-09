using System;
using System.Collections.Generic;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Agencias (RF-11), ruta a una agencia (RF-12) y agencia más conveniente (RF-13). El mashup con
    /// OSRM lo hace el servidor; el teléfono solo da la ubicación y dibuja el resultado.
    /// </summary>
    public sealed class AgenciaControlador : ControladorBase
    {
        private readonly AgenciaVista vista;
        private readonly AgenciaSoapService servicio;
        private readonly SesionModelo sesion;

        public AgenciaControlador(AgenciaVista vista, AgenciaSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        public async Task CargarAgenciasAsync()
        {
            vista.SetProcesando(true);
            try
            {
                IReadOnlyList<AgenciaModelo> agencias = await servicio.ListarAgenciasAsync(sesion.Token);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarAgencias(agencias);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task CalcularRutaAsync(string? agencia, string? latitud, string? longitud)
        {
            decimal lat;
            decimal lon;
            try
            {
                if (string.IsNullOrWhiteSpace(agencia))
                {
                    throw new ArgumentException("Elige la agencia de destino.");
                }
                (lat, lon) = Validacion.Coordenadas(latitud, longitud);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                RutaModelo ruta = await servicio.CalcularRutaAsync(sesion.Token, agencia, lat, lon);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarRuta(ruta);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task BuscarMasConvenienteAsync(string? latitud, string? longitud)
        {
            decimal lat;
            decimal lon;
            try
            {
                (lat, lon) = Validacion.Coordenadas(latitud, longitud);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                RecomendacionModelo recomendacion = await servicio.AgenciaMasConvenienteAsync(sesion.Token, lat, lon);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarRecomendacion(recomendacion);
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
