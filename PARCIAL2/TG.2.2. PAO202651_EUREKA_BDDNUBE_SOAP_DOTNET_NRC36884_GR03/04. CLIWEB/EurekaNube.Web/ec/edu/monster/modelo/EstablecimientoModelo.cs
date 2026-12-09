namespace ec.edu.monster.modelo
{
    /// <summary>Comercio que cobra con QR (RF-16). Estado: ACTIVO o INACTIVO.</summary>
    public sealed class EstablecimientoModelo
    {
        public long Id { get; init; }
        public string? Nombre { get; init; }
        public string? Ruc { get; init; }
        public string? Direccion { get; init; }
        public string? Telefono { get; init; }
        public string? Correo { get; init; }
        public string? CodigoClienteDueno { get; init; }
        public string? CuentaReceptora { get; init; }
        public string? Moneda { get; init; }
        public string? Estado { get; init; }

        public bool Activo
        {
            get { return Estado == "ACTIVO"; }
        }
    }
}
