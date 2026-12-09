using System;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Clientes del banco (solo administrador): registrar un cliente con su usuario de banca en
    /// línea (RF-14) y consultarlos (RF-15, lista con filtro y detalle con sus cuentas).
    /// </summary>
    [Authorize(Roles = SesionModelo.Administrador)]
    public sealed class ClienteControlador : ControladorBase
    {
        private readonly ClienteSoapService clientes;

        public ClienteControlador(ClienteSoapService clientes)
        {
            this.clientes = clientes;
        }

        /// <summary>codigo: abre el detalle; nuevo=1 abre el formulario de registro.</summary>
        [HttpGet("Clientes")]
        public Task<IActionResult> Index(string? filtro, string? codigo, int nuevo = 0)
        {
            ClientesPantalla modelo = Preparar(new ClientesPantalla { Filtro = filtro?.Trim(), Registrando = nuevo == 1 });
            return Mostrar("clientes", modelo, async () =>
            {
                modelo.Clientes = await clientes.ListarClientesAsync(Token, modelo.Filtro);
                if (!string.IsNullOrWhiteSpace(codigo))
                {
                    modelo.Detalle = await clientes.ConsultarClienteAsync(Token, Validacion.CodigoCliente(codigo));
                }
            });
        }

        [HttpPost("Clientes/Registrar")]
        public async Task<IActionResult> Registrar(string? cedula, string? nombres, string? apellidoPaterno,
            string? apellidoMaterno, string? ciudad, string? direccion, string? telefono, string? correo,
            string? usuario, string? clave)
        {
            ClienteModelo datos = new()
            {
                Cedula = cedula, Nombres = nombres, ApellidoPaterno = apellidoPaterno, ApellidoMaterno = apellidoMaterno,
                Ciudad = ciudad, Direccion = direccion, Telefono = telefono, Correo = correo, Usuario = usuario, Clave = clave
            };
            try
            {
                ClienteModelo registrado = await clientes.RegistrarClienteAsync(Token, Validacion.ClienteNuevo(datos));
                Avisar($"Cliente {registrado.NombreCompleto} registrado con el código {registrado.Codigo}. "
                    + $"Ya puede ingresar a la banca en línea con el usuario {registrado.Usuario}.", false);
                return Ir("Clientes?codigo=" + Uri.EscapeDataString(registrado.Codigo ?? ""));
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                // Se vuelve al formulario con lo escrito (sin la clave)
                ClientesPantalla modelo = Preparar(new ClientesPantalla
                {
                    Registrando = true,
                    Nuevo = new ClienteModelo
                    {
                        Cedula = cedula, Nombres = nombres, ApellidoPaterno = apellidoPaterno, ApellidoMaterno = apellidoMaterno,
                        Ciudad = ciudad, Direccion = direccion, Telefono = telefono, Correo = correo, Usuario = usuario
                    }
                });
                string mensaje = MensajeDe(ex);
                return await Mostrar("clientes", modelo, async () =>
                {
                    modelo.Clientes = await clientes.ListarClientesAsync(Token, null);
                    modelo.MostrarMensaje(mensaje, true);
                });
            }
        }
    }
}
