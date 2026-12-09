using System.Collections.Generic;

namespace ec.edu.monster.modelo
{
    /// <summary>Cuentas del cliente y el total de las activas por moneda (RF-08).</summary>
    public sealed class MisCuentasModelo
    {
        public IReadOnlyList<CuentaModelo> Cuentas { get; init; } = new List<CuentaModelo>();
        public IReadOnlyList<TotalMonedaModelo> Totales { get; init; } = new List<TotalMonedaModelo>();
    }

    /// <summary>Total de las cuentas activas en una moneda.</summary>
    public sealed class TotalMonedaModelo
    {
        public string? Moneda { get; init; }
        public decimal? Total { get; init; }
    }
}
