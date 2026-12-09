using System;
using System.Collections.Generic;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Clientes del banco (solo administrador): registrar un cliente con su usuario de banca en
    /// línea (RF-14) y consultarlos (RF-15, lista con filtro y detalle con sus cuentas).
    /// </summary>
    public sealed class ClienteControlador : ControladorBase
    {
        private readonly ClienteVista vista;
        private readonly ClienteSoapService servicio;
        private readonly SesionModelo sesion;

        public ClienteControlador(ClienteVista vista, ClienteSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        public async Task BuscarAsync(string? filtro)
        {
            vista.SetProcesando(true);
            try
            {
                IReadOnlyList<ClienteModelo> clientes = await servicio.ListarClientesAsync(sesion.Token,
                    string.IsNullOrWhiteSpace(filtro) ? null : filtro.Trim());
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarClientes(clientes);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task VerAsync(string? codigo)
        {
            string limpio;
            try
            {
                limpio = Validacion.CodigoCliente(codigo);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                ClienteModelo cliente = await servicio.ConsultarClienteAsync(sesion.Token, limpio);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarDetalle(cliente);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task RegistrarAsync(ClienteModelo datos)
        {
            ClienteModelo nuevo;
            try
            {
                nuevo = Validacion.ClienteNuevo(datos);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                ClienteModelo registrado = await servicio.RegistrarClienteAsync(sesion.Token, nuevo);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarRegistrado(registrado);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        private void MostrarError(Exception error)
        {
            if (!Activo)
            {
                return;
            }
            vista.SetProcesando(false);
            if (RequiereNuevoLogin(error))
            {
                vista.VolverAlLogin(MensajeDe(error));
                return;
            }
            vista.MostrarMensaje(MensajeDe(error), true);
        }
    }
}
