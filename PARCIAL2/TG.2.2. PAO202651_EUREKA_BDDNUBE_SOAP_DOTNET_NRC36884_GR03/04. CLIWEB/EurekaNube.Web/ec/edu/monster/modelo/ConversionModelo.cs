using System.Collections.Generic;

namespace ec.edu.monster.modelo
{
    /// <summary>
    /// Conversión de un importe (RF-09). La tasa la obtiene el servidor (Frankfurter); si la API
    /// no respondió usa la última tasa guardada y lo indica en Advertencia.
    /// </summary>
    public sealed class ConversionModelo
    {
        public decimal? Importe { get; init; }
        public string? MonedaOrigen { get; init; }
        public string? MonedaDestino { get; init; }
        public decimal? Tasa { get; init; }
        public string? FechaTasa { get; init; }
        public decimal? ImporteConvertido { get; init; }
        public string? Proveedor { get; init; }
        public bool DesdeCache { get; init; }
        public string? Advertencia { get; init; }
    }

    /// <summary>Saldos del cliente expresados en otra moneda (RF-10).</summary>
    public sealed class SaldosConvertidosModelo
    {
        public string? MonedaDestino { get; init; }
        public IReadOnlyList<SaldoConvertidoModelo> Saldos { get; init; } = new List<SaldoConvertidoModelo>();
        public decimal? Total { get; init; }
        public string? Advertencia { get; init; }
    }

    /// <summary>Una cuenta con su saldo convertido; sin tasa, SaldoConvertido queda vacío.</summary>
    public sealed class SaldoConvertidoModelo
    {
        public string? Cuenta { get; init; }
        public string? Moneda { get; init; }
        public decimal? Saldo { get; init; }
        public string? MonedaDestino { get; init; }
        public decimal? SaldoConvertido { get; init; }
        public decimal? Tasa { get; init; }
    }
}
