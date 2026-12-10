using System;
using System.Collections.Generic;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Comercios y cobros QR (RF-16, RF-17, RF-20). El administrador registra comercios, los activa
    /// o desactiva y cobra en cualquiera; el cliente dueño genera y cancela los cobros de los suyos.
    /// El QR del cobro (PNG) lo genera el servidor; aquí solo se muestra.
    /// </summary>
    public sealed class ComercioControlador : ControladorBase
    {
        private readonly ComercioVista vista;
        private readonly PagoQRSoapService servicio;
        private readonly SesionModelo sesion;

        public ComercioControlador(ComercioVista vista, PagoQRSoapService servicio, SesionModelo sesion)
        {
            this.vista = vista;
            this.servicio = servicio;
            this.sesion = sesion;
        }

        /// <summary>Comercios que ve la sesión; se abre el elegido (o el primero) con sus cobros.</summary>
        public async Task CargarAsync(long? elegido)
        {
            vista.SetProcesando(true);
            try
            {
                IReadOnlyList<EstablecimientoModelo> comercios = await servicio.ListarEstablecimientosAsync(sesion.Token);
                if (!Activo)
                {
                    return;
                }
                vista.SetProcesando(false);
                vista.MostrarComercios(comercios);
                EstablecimientoModelo? abrir = null;
                foreach (EstablecimientoModelo e in comercios)
                {
                    if (abrir == null || e.Id == elegido)
                    {
                        abrir = e;
                    }
                }
                if (abrir != null)
                {
                    await ElegirAsync(abrir);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        public async Task ElegirAsync(EstablecimientoModelo comercio)
        {
            vista.SetProcesando(true);
            try
            {
                CobrosModelo cobros = await servicio.CobrosRecibidosAsync(sesion.Token, comercio.Id);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarComercio(comercio, cobros.Cobros);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>RF-17: genera el cobro con su importe y vigencia, y muestra su QR.</summary>
        public async Task GenerarCobroAsync(EstablecimientoModelo comercio, string? importe, string? concepto, string? minutos)
        {
            decimal valor;
            int vigencia;
            try
            {
                valor = Validacion.Importe(importe);
                vigencia = Validacion.Vigencia(minutos);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                CobroModelo cobro = await servicio.GenerarCobroAsync(sesion.Token, comercio.Id, valor,
                    string.IsNullOrWhiteSpace(concepto) ? null : concepto.Trim(), vigencia);
                string imagen = await servicio.ObtenerImagenCobroAsync(sesion.Token, cobro.TokenQR ?? "");
                CobrosModelo cobros = await servicio.CobrosRecibidosAsync(sesion.Token, comercio.Id);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarComercio(comercio, cobros.Cobros);
                    vista.MostrarQR(cobro, imagen);
                    vista.MostrarMensaje($"Cobro de {Formato.Importe(cobro.Importe, cobro.Moneda)} generado. Vence a las {Formato.HoraLocal(cobro.FechaExpiracion)}.", false);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>RF-17: la imagen solo existe mientras el cobro está pendiente.</summary>
        public async Task VerQRAsync(CobroModelo cobro)
        {
            vista.SetProcesando(true);
            try
            {
                string imagen = await servicio.ObtenerImagenCobroAsync(sesion.Token, cobro.TokenQR ?? "");
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarQR(cobro, imagen);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>RF-20: un cobro pendiente se cancela (nunca se borra).</summary>
        public async Task CancelarCobroAsync(EstablecimientoModelo comercio, CobroModelo cobro)
        {
            vista.SetProcesando(true);
            try
            {
                CobroModelo cancelado = await servicio.CancelarCobroAsync(sesion.Token, cobro.TokenQR ?? "");
                CobrosModelo cobros = await servicio.CobrosRecibidosAsync(sesion.Token, comercio.Id);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.MostrarComercio(comercio, cobros.Cobros);
                    vista.MostrarMensaje($"Cobro de {Formato.Importe(cancelado.Importe, cancelado.Moneda)} cancelado. Su QR ya no se puede pagar.", false);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>Solo el administrador activa o desactiva un comercio.</summary>
        public async Task CambiarEstadoAsync(EstablecimientoModelo comercio)
        {
            vista.SetProcesando(true);
            try
            {
                EstablecimientoModelo actualizado = await servicio.CambiarEstadoEstablecimientoAsync(sesion.Token, comercio.Id,
                    comercio.Activo ? "INACTIVO" : "ACTIVO");
                if (Activo)
                {
                    vista.SetProcesando(false);
                    await CargarAsync(actualizado.Id);
                    vista.MostrarMensaje($"El comercio {actualizado.Nombre} ahora está {actualizado.Estado}.", false);
                }
            }
            catch (Exception ex)
            {
                MostrarError(ex);
            }
        }

        /// <summary>RF-16: solo el administrador registra comercios.</summary>
        public async Task RegistrarAsync(EstablecimientoModelo datos)
        {
            EstablecimientoModelo nuevo;
            try
            {
                nuevo = Validacion.ComercioNuevo(datos);
            }
            catch (ArgumentException ex)
            {
                vista.MostrarMensaje(ex.Message, true);
                return;
            }
            vista.SetProcesando(true);
            try
            {
                EstablecimientoModelo registrado = await servicio.RegistrarEstablecimientoAsync(sesion.Token, nuevo);
                if (Activo)
                {
                    vista.SetProcesando(false);
                    vista.TerminarRegistro();
                    await CargarAsync(registrado.Id);
                    vista.MostrarMensaje($"Comercio {registrado.Nombre} registrado. Cobra en la cuenta {registrado.CuentaReceptora}.", false);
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
