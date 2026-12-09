using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Acceso al servicio SOAP de clientes del banco (ClienteWS): RF-14 y RF-15, solo del
    /// administrador. La cédula, el correo y el usuario repetido los valida el servidor (CLI-001, CLI-002).
    /// </summary>
    public sealed class ClienteSoapService
    {
        private const string Servicio = "ClienteWS";

        private readonly ClienteSoap cliente;

        public ClienteSoapService(ClienteSoap cliente)
        {
            this.cliente = cliente;
        }

        /// <summary>Registra el cliente y su usuario de banca en línea (la clave se guarda con BCrypt en el servidor).</summary>
        public async Task<ClienteModelo> RegistrarClienteAsync(string token, ClienteModelo datos)
        {
            // Mismo orden de elementos que el DataContract cliente del servidor
            XElement elemento = ClienteSoap.Elemento("cliente", new object?[]
            {
                ClienteSoap.Elemento("cedula", datos.Cedula ?? ""),
                ClienteSoap.Elemento("nombres", datos.Nombres ?? ""),
                ClienteSoap.Elemento("apellidoPaterno", datos.ApellidoPaterno ?? ""),
                ClienteSoap.Elemento("apellidoMaterno", datos.ApellidoMaterno ?? ""),
                ClienteSoap.Elemento("ciudad", datos.Ciudad ?? ""),
                ClienteSoap.Elemento("direccion", datos.Direccion ?? ""),
                Opcional("telefono", datos.Telefono),
                Opcional("correo", datos.Correo),
                Opcional("usuario", datos.Usuario),
                Opcional("clave", datos.Clave)
            });
            XElement respuesta = await cliente.InvocarAsync(Servicio, "registrarCliente", token, new[] { elemento });
            return ACliente(ClienteSoap.Hijo(respuesta, "cliente")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió el cliente registrado."));
        }

        /// <summary>filtro: parte de la cédula, del nombre o del apellido; vacío lista todos.</summary>
        public async Task<IReadOnlyList<ClienteModelo>> ListarClientesAsync(string token, string? filtro)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "listarClientes", token, ("filtro", filtro ?? ""));
            return ClienteSoap.Lista(respuesta, "clientes", "cliente").Select(ACliente).ToList();
        }

        /// <summary>Detalle del cliente con sus cuentas.</summary>
        public async Task<ClienteModelo> ConsultarClienteAsync(string token, string codigo)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "consultarCliente", token, ("codigo", codigo));
            return ACliente(ClienteSoap.Hijo(respuesta, "cliente")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió el cliente."));
        }

        private static XElement? Opcional(string nombre, string? valor)
        {
            return string.IsNullOrWhiteSpace(valor) ? null : ClienteSoap.Elemento(nombre, valor.Trim());
        }

        private static ClienteModelo ACliente(XElement e)
        {
            return new ClienteModelo
            {
                Codigo = ClienteSoap.Texto(e, "codigo"),
                Cedula = ClienteSoap.Texto(e, "cedula"),
                Nombres = ClienteSoap.Texto(e, "nombres"),
                ApellidoPaterno = ClienteSoap.Texto(e, "apellidoPaterno"),
                ApellidoMaterno = ClienteSoap.Texto(e, "apellidoMaterno"),
                Ciudad = ClienteSoap.Texto(e, "ciudad"),
                Direccion = ClienteSoap.Texto(e, "direccion"),
                Telefono = ClienteSoap.Texto(e, "telefono"),
                Correo = ClienteSoap.Texto(e, "correo"),
                Usuario = ClienteSoap.Texto(e, "usuario"),
                Estado = ClienteSoap.Texto(e, "estado"),
                Cuentas = ClienteSoap.Lista(e, "cuentas", "cuenta").Select(CuentaSoapService.ACuenta).ToList()
            };
        }
    }
}
