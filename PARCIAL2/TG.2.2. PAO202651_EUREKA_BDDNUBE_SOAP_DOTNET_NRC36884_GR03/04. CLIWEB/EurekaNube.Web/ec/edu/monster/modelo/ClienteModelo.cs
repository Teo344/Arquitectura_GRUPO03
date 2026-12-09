using System.Collections.Generic;

namespace ec.edu.monster.modelo
{
    /// <summary>
    /// Cliente del banco (RF-14, RF-15). Al registrar se envían además Usuario y Clave; la clave
    /// nunca vuelve del servidor. Estado: ACTIVO, INACTIVO o SIN_USUARIO.
    /// </summary>
    public sealed class ClienteModelo
    {
        public string? Codigo { get; init; }
        public string? Cedula { get; init; }
        public string? Nombres { get; init; }
        public string? ApellidoPaterno { get; init; }
        public string? ApellidoMaterno { get; init; }
        public string? Ciudad { get; init; }
        public string? Direccion { get; init; }
        public string? Telefono { get; init; }
        public string? Correo { get; init; }
        public string? Usuario { get; init; }
        public string? Clave { get; init; }
        public string? Estado { get; init; }
        public IReadOnlyList<CuentaModelo> Cuentas { get; init; } = new List<CuentaModelo>();

        public string NombreCompleto
        {
            get { return string.Join(" ", new[] { Nombres, ApellidoPaterno, ApellidoMaterno }).Trim(); }
        }
    }
}
