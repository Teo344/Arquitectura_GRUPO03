namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Configuración que entrega la web al registrar el servicio: la URL del servidor REST (Servidor:Url
    /// de appsettings.json) y el nombre del equipo que el servidor guarda en logsession.
    /// </summary>
    public sealed class OpcionesCliente
    {
        /// <summary>URL base de WS_EUREKA_NUBE_DOTNET_REST: http://localhost:8197, http://IP:8197 o la de la EC2 (con o sin /api).</summary>
        public string UrlServidor { get; set; } = "http://localhost:8197";

        /// <summary>Nombre del equipo que el servidor guarda en logsession (RF-01).</summary>
        public string? NombreEquipo { get; set; }

        /// <summary>Texto del pie de la pantalla de acceso: "Cliente web".</summary>
        public string NombreCliente { get; set; } = "Cliente web";
    }
}
