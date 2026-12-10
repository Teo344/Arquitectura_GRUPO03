using System;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Agencias (RF-11), ruta a una agencia (RF-12) y agencia más conveniente (RF-13). El mashup con
    /// OSRM lo hace el servidor; el navegador solo da la ubicación y dibuja el resultado con Leaflet.
    /// </summary>
    [Authorize]
    public sealed class AgenciaControlador : ControladorBase
    {
        private readonly IServicioEureka servicio;

        public AgenciaControlador(IServicioEureka servicio)
        {
            this.servicio = servicio;
        }

        /// <summary>accion: ruta (a la agencia elegida) o conveniente (la más cercana en tiempo).</summary>
        [HttpGet("Agencias")]
        public Task<IActionResult> Index(string? accion, string? agencia, string? lat, string? lon, int alternativa = 0)
        {
            AgenciaPantalla modelo = Preparar(new AgenciaPantalla
            {
                Agencia = agencia?.Trim().ToUpperInvariant(),
                Latitud = lat?.Trim(),
                Longitud = lon?.Trim(),
                Puntos = Validacion.PuntosQuito
            });
            return Mostrar("agencias", modelo, async () =>
            {
                modelo.Agencias = await servicio.ListarAgenciasAsync(Token);
                if (accion == "conveniente")
                {
                    (decimal la, decimal lo) = Validacion.Coordenadas(lat, lon);
                    modelo.Recomendacion = await servicio.AgenciaMasConvenienteAsync(Token, la, lo);
                    modelo.Agencia = modelo.Recomendacion.Agencia?.Codigo;
                }
                else if (accion == "ruta" || !string.IsNullOrWhiteSpace(agencia))
                {
                    if (string.IsNullOrWhiteSpace(agencia))
                    {
                        throw new ArgumentException("Elige la agencia de destino.");
                    }
                    (decimal la, decimal lo) = Validacion.Coordenadas(lat, lon);
                    modelo.Ruta = await servicio.CalcularRutaAsync(Token, modelo.Agencia!, la, lo);
                    modelo.Alternativa = alternativa >= 0 && alternativa < modelo.Ruta.Alternativas.Count
                        ? alternativa : modelo.Ruta.IndiceMasRapida;
                }
            });
        }
    }
}
