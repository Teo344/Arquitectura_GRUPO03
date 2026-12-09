using System.Collections.Generic;

namespace ec.edu.monster.modelo
{
    /// <summary>Agencia activa con sus coordenadas (RF-11).</summary>
    public sealed class AgenciaModelo
    {
        public string? Codigo { get; init; }
        public string? Nombre { get; init; }
        public string? Direccion { get; init; }
        public string? Ciudad { get; init; }
        public string? Telefono { get; init; }
        public string? Correo { get; init; }
        public decimal? Latitud { get; init; }
        public decimal? Longitud { get; init; }
        public string? Horario { get; init; }
        public string? Servicios { get; init; }
    }

    /// <summary>
    /// Rutas hasta una agencia (RF-12) calculadas por el servidor con OSRM. Los índices de la más
    /// rápida y la más corta empiezan en 0.
    /// </summary>
    public sealed class RutaModelo
    {
        public AgenciaModelo? Agencia { get; init; }
        public decimal? LatitudOrigen { get; init; }
        public decimal? LongitudOrigen { get; init; }
        public string? Proveedor { get; init; }
        public int IndiceMasRapida { get; init; }
        public int IndiceMasCorta { get; init; }
        public IReadOnlyList<AlternativaModelo> Alternativas { get; init; } = new List<AlternativaModelo>();
    }

    /// <summary>Una ruta posible: distancia, duración, línea para el mapa e indicaciones.</summary>
    public sealed class AlternativaModelo
    {
        public double DistanciaMetros { get; init; }
        public double DuracionSegundos { get; init; }
        public IReadOnlyList<PuntoModelo> Puntos { get; init; } = new List<PuntoModelo>();
        public IReadOnlyList<PasoModelo> Pasos { get; init; } = new List<PasoModelo>();
    }

    public sealed class PuntoModelo
    {
        public double Latitud { get; init; }
        public double Longitud { get; init; }
    }

    public sealed class PasoModelo
    {
        public string? Instruccion { get; init; }
        public double DistanciaMetros { get; init; }
    }

    /// <summary>
    /// Agencia más conveniente desde una ubicación (RF-13). Metodo: OSRM (por duración en auto) o
    /// LINEA_RECTA (si OSRM no respondió; lo explica Advertencia). Comparacion va ordenada por duración.
    /// </summary>
    public sealed class RecomendacionModelo
    {
        public AgenciaModelo? Agencia { get; init; }
        public double DistanciaMetros { get; init; }
        public double DuracionSegundos { get; init; }
        public string? Metodo { get; init; }
        public IReadOnlyList<AgenciaDistanciaModelo> Comparacion { get; init; } = new List<AgenciaDistanciaModelo>();
        public string? Advertencia { get; init; }
    }

    public sealed class AgenciaDistanciaModelo
    {
        public string? Codigo { get; init; }
        public string? Nombre { get; init; }
        public double DistanciaMetros { get; init; }
        public double DuracionSegundos { get; init; }
    }

    /// <summary>Un punto conocido de Quito para el origen de la ruta cuando no hay GPS.</summary>
    public sealed record PuntoConocido(string Nombre, decimal Latitud, decimal Longitud);
}
