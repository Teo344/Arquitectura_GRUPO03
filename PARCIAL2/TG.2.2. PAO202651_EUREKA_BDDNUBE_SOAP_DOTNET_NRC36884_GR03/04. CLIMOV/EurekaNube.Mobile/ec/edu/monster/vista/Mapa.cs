using System.Collections.Generic;
using System.Linq;
using System.Text.Json;
using ec.edu.monster.modelo;

namespace ec.edu.monster.vista
{
    /// <summary>
    /// Datos del mapa de agencias (RF-11 a RF-13) en JSON para js/mapa.js (eurekaMapa.dibujar): las agencias, la ruta que
    /// devolvió el servidor (las líneas de cada alternativa y la elegida), el origen y la agencia
    /// recomendada. El teléfono solo dibuja estos datos sobre OpenStreetMap; no llama a OSRM.
    /// </summary>
    public static class Mapa
    {
        public static string Datos(IReadOnlyList<AgenciaModelo> agencias, RutaModelo? ruta, int elegida,
            RecomendacionModelo? recomendacion, string? latitud, string? longitud)
        {
            Dictionary<string, object?> datos = new()
            {
                ["agencias"] = agencias.Where(a => a.Latitud != null && a.Longitud != null)
                    .Select(a => new { codigo = a.Codigo, nombre = a.Nombre, direccion = a.Direccion, lat = a.Latitud, lon = a.Longitud })
                    .ToList()
            };
            if (ruta != null)
            {
                datos["ruta"] = new
                {
                    agencia = ruta.Agencia?.Codigo,
                    elegida,
                    alternativas = ruta.Alternativas.Select((a, i) => new
                    {
                        puntos = a.Puntos.Select(p => new[] { p.Latitud, p.Longitud }).ToList(),
                        rapida = i == ruta.IndiceMasRapida,
                        corta = i == ruta.IndiceMasCorta
                    }).ToList()
                };
                if (ruta.LatitudOrigen != null && ruta.LongitudOrigen != null)
                {
                    datos["origen"] = new { lat = ruta.LatitudOrigen, lon = ruta.LongitudOrigen };
                }
            }
            if (recomendacion?.Agencia != null)
            {
                datos["recomendada"] = recomendacion.Agencia.Codigo;
            }
            // En el móvil el punto de partida se ve en cuanto se elige (GPS, toque o punto conocido)
            if (!datos.ContainsKey("origen"))
            {
                if (decimal.TryParse(latitud, System.Globalization.NumberStyles.Number, System.Globalization.CultureInfo.InvariantCulture, out decimal la)
                    && decimal.TryParse(longitud, System.Globalization.NumberStyles.Number, System.Globalization.CultureInfo.InvariantCulture, out decimal lo))
                {
                    datos["origen"] = new { lat = la, lon = lo };
                }
            }
            // Va dentro de un <script type="application/json">: "</" no puede cerrar la etiqueta
            return JsonSerializer.Serialize(datos).Replace("</", "<\\/");
        }
    }
}
