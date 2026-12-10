namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Configuración que entrega cada aplicación (escritorio o móvil) al registrar los servicios: la URL
    /// del servidor (Servidor:Url de su appsettings.json) y el nombre del equipo para logsession.
    /// </summary>
    public sealed class OpcionesCliente
    {
        /// <summary>URL base de WS_EUREKA_NUBE_DOTNET_REST: http://localhost:8197, http://IP:8197 o la de la EC2.</summary>
        public string UrlServidor { get; set; } = "http://localhost:8197";

        /// <summary>Nombre del equipo que el servidor guarda en logsession (RF-01).</summary>
        public string? NombreEquipo { get; set; }

        /// <summary>Texto del pie de la pantalla de acceso: "Cliente de escritorio", "Cliente móvil"...</summary>
        public string NombreCliente { get; set; } = "Cliente de escritorio";
    }
}
