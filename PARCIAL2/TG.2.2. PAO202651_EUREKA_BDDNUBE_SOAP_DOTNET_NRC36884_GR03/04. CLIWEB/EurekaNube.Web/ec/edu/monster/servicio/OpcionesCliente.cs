namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Configuración que entrega cada aplicación (web o móvil) al registrar los servicios: la URL
    /// del servidor SOAP (Servidor:Url) y el nombre del equipo que el servidor guarda en logsession.
    /// </summary>
    public sealed class OpcionesCliente
    {
        /// <summary>URL base de WS_EUREKA_NUBE_DOTNET_SOAP, por ejemplo http://localhost:8196/</summary>
        public string UrlServidor { get; set; } = "http://localhost:8196/";

        /// <summary>Nombre del equipo que el servidor guarda en logsession (RF-01).</summary>
        public string? NombreEquipo { get; set; }

        /// <summary>Texto del pie de la pantalla de acceso: "Cliente web", "Cliente móvil"...</summary>
        public string NombreCliente { get; set; } = "Cliente web";
    }
}
