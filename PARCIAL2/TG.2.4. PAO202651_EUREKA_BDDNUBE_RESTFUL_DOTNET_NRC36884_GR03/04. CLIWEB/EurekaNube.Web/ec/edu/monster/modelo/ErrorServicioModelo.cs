using System;

namespace ec.edu.monster.modelo
{
    /// <summary>
    /// Error que devuelve el servidor en el JSON de error {estado, codigo, mensaje} (codigo y
    /// mensaje), o un error de comunicación (sin codigo).
    /// </summary>
    public sealed class ErrorServicioModelo : Exception
    {
        private const string SesionInvalida = "AUTH-003";
        private const string RolNoPermitido = "AUTH-005";

        public string? Codigo { get; }

        public ErrorServicioModelo(string? codigo, string mensaje) : base(mensaje)
        {
            Codigo = codigo;
        }

        public ErrorServicioModelo(string mensaje, Exception causa) : base(mensaje, causa)
        {
        }

        /// <summary>El token ya no es válido: el cliente debe volver al inicio de sesión.</summary>
        public bool RequiereNuevoLogin
        {
            get { return Codigo == SesionInvalida; }
        }

        /// <summary>El rol de la sesión no permite la operación (el servidor la rechazó).</summary>
        public bool RolNoAutorizado
        {
            get { return Codigo == RolNoPermitido; }
        }
    }
}
