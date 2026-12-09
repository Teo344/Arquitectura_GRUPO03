using System.Collections.Generic;

namespace ec.edu.monster.modelo
{
    /// <summary>
    /// Cobro QR dinámico (RF-17, RF-18, RF-20): importe fijado por el comercio, vigencia y un solo
    /// uso. Contenido es la URL que va dentro del QR. Estado: PENDIENTE, PAGADO, CANCELADO o
    /// EXPIRADO (calculado por el servidor).
    /// </summary>
    public sealed class CobroModelo
    {
        public const string Pendiente = "PENDIENTE";

        public string? TokenQR { get; init; }
        public string? Contenido { get; init; }
        public long IdEstablecimiento { get; init; }
        public string? NombreEstablecimiento { get; init; }
        public decimal? Importe { get; init; }
        public string? Moneda { get; init; }
        public string? Concepto { get; init; }
        public string? FechaCreacion { get; init; }
        public string? FechaExpiracion { get; init; }
        public string? Estado { get; init; }

        /// <summary>Solo un cobro pendiente y vigente se puede pagar o cancelar.</summary>
        public bool EsPendiente
        {
            get { return Estado == Pendiente; }
        }
    }

    /// <summary>Cobros de los comercios (RF-23): cantidad y total de los pagos recibidos, cobros y pagos.</summary>
    public sealed class CobrosModelo
    {
        public int Cantidad { get; init; }
        public decimal? Total { get; init; }
        public IReadOnlyList<CobroModelo> Cobros { get; init; } = new List<CobroModelo>();
        public IReadOnlyList<PagoModelo> Pagos { get; init; } = new List<PagoModelo>();
    }
}
