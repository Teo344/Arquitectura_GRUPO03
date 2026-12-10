using System.Threading.Tasks;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>Acceso al servicio SOAP público de autenticación (AutenticacionWS): RF-01 y RF-02.</summary>
    public sealed class AutenticacionSoapService
    {
        private const string Servicio = "AutenticacionWS";

        private readonly ClienteSoap cliente;
        private readonly OpcionesCliente opciones;

        public AutenticacionSoapService(ClienteSoap cliente, OpcionesCliente opciones)
        {
            this.cliente = cliente;
            this.opciones = opciones;
        }

        /// <summary>El tipo (EMPLEADO o CLIENTE) sale del selector; el nombre del equipo se guarda en logsession.</summary>
        public async Task<SesionModelo> IniciarSesionAsync(TipoUsuario tipo, string usuario, string clave)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "iniciarSesion", null,
                ("tipo", tipo.ValorServidor()), ("usuario", usuario), ("clave", clave),
                ("equipo", opciones.NombreEquipo ?? opciones.NombreCliente));

            string? token = ClienteSoap.Texto(respuesta, "token");
            string? rol = ClienteSoap.Texto(respuesta, "rol");
            if (string.IsNullOrWhiteSpace(token) || string.IsNullOrWhiteSpace(rol))
            {
                throw new ErrorServicioModelo(null, "El servidor no devolvió el token de sesión.");
            }
            return new SesionModelo(token, ClienteSoap.Texto(respuesta, "expiraEn"), rol,
                ClienteSoap.Texto(respuesta, "codigoCliente"), ClienteSoap.Texto(respuesta, "codigoEmpleado"),
                ClienteSoap.Texto(respuesta, "nombreEmpleado"), ClienteSoap.Texto(respuesta, "codigoSucursal"),
                ClienteSoap.Texto(respuesta, "sucursal"));
        }

        /// <summary>Invalida el token en el servidor y registra la salida en logsession.</summary>
        public async Task CerrarSesionAsync(string token)
        {
            await cliente.InvocarAsync(Servicio, "cerrarSesion", token);
        }
    }
}
