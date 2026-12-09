namespace ec.edu.monster.modelo
{
    /// <summary>Comprobante de un pago con QR (RF-19, RF-21, RF-22).</summary>
    public sealed class PagoModelo
    {
        public string? Referencia { get; init; }
        public string? FechaPago { get; init; }
        public string? CodigoCliente { get; init; }
        public string? Cliente { get; init; }
        public string? CuentaOrigen { get; init; }
        public long IdEstablecimiento { get; init; }
        public string? NombreEstablecimiento { get; init; }
        public string? CuentaDestino { get; init; }
        public string? TokenQR { get; init; }
        public decimal? Importe { get; init; }
        public string? Moneda { get; init; }
        public string? Estado { get; init; }
        public int? MovDebito { get; init; }
        public int? MovCredito { get; init; }

        public bool Completado
        {
            get { return Estado == "COMPLETADO"; }
        }
    }
}
