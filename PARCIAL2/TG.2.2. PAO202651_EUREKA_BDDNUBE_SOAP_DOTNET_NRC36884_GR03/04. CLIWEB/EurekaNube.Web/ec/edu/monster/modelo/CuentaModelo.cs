namespace ec.edu.monster.modelo
{
    /// <summary>Datos de una cuenta (RF-03, RF-08). Moneda: código ISO (USD, PEN).</summary>
    public sealed class CuentaModelo
    {
        public string? Codigo { get; init; }
        public string? Titular { get; init; }
        public string? Moneda { get; init; }
        public decimal? Saldo { get; init; }
        public string? Estado { get; init; }
        public string? Sucursal { get; init; }
        public string? FechaCreacion { get; init; }

        public bool Activa
        {
            get { return Estado == "ACTIVO"; }
        }
    }
}
