namespace ec.edu.monster.modelo
{
    /// <summary>Tipo del selector de inicio de sesión: el servidor recibe EMPLEADO o CLIENTE.</summary>
    public enum TipoUsuario
    {
        Empleado,
        Cliente
    }

    public static class TipoUsuarioExtensiones
    {
        /// <summary>Valor del parámetro tipo de iniciarSesion.</summary>
        public static string ValorServidor(this TipoUsuario tipo)
        {
            return tipo == TipoUsuario.Cliente ? "CLIENTE" : "EMPLEADO";
        }
    }
}
