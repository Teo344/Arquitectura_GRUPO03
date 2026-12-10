namespace ec.edu.monster.modelo
{
    /// <summary>
    /// Sesión activa (RF-01). El token solo lo usa la capa de servicio para Authorization: Bearer; la
    /// vista nunca lo muestra. Rol: ADMINISTRADOR, CAJERO o CLIENTE; el menú depende de él, pero
    /// el permiso real lo valida el servidor en cada operación (AUTH-005).
    /// </summary>
    public sealed class SesionModelo
    {
        public const string Administrador = "ADMINISTRADOR";
        public const string Cajero = "CAJERO";
        public const string Cliente = "CLIENTE";

        public string Token { get; }
        public string? ExpiraEn { get; }
        public string Rol { get; }
        public string? CodigoCliente { get; }
        public string? CodigoEmpleado { get; }
        public string? NombreEmpleado { get; }
        public string? CodigoSucursal { get; }
        public string? Sucursal { get; }

        public SesionModelo(string token, string? expiraEn, string rol, string? codigoCliente, string? codigoEmpleado,
            string? nombreEmpleado, string? codigoSucursal, string? sucursal)
        {
            Token = token;
            ExpiraEn = expiraEn;
            Rol = rol;
            CodigoCliente = codigoCliente;
            CodigoEmpleado = codigoEmpleado;
            NombreEmpleado = nombreEmpleado;
            CodigoSucursal = codigoSucursal;
            Sucursal = sucursal;
        }

        public bool EsAdministrador
        {
            get { return Rol == Administrador; }
        }

        public bool EsCajero
        {
            get { return Rol == Cajero; }
        }

        public bool EsCliente
        {
            get { return Rol == Cliente; }
        }

        /// <summary>Texto del rol para mostrar: Administrador, Cajero o Cliente.</summary>
        public string RolVisible
        {
            get { return EsAdministrador ? "Administrador" : EsCajero ? "Cajero" : "Cliente"; }
        }
    }
}
