namespace ec.edu.monster.modelo
{
    /// <summary>Un movimiento del historial de una cuenta (RF-04). Accion: INGRESO o SALIDA.</summary>
    public sealed class MovimientoModelo
    {
        public int Numero { get; init; }
        public string? Fecha { get; init; }
        public string? Tipo { get; init; }
        public string? Accion { get; init; }
        public decimal? Importe { get; init; }
        public string? CuentaReferencia { get; init; }

        public bool EsIngreso
        {
            get { return Accion == "INGRESO"; }
        }
    }
}
