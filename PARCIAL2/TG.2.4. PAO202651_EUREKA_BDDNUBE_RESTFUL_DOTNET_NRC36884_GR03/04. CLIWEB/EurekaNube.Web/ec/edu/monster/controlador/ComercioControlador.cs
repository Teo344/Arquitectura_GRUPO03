using System;
using System.Linq;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Comercios y cobros QR (RF-16, RF-17, RF-20). El administrador registra comercios, los activa
    /// o desactiva y cobra en cualquiera; el cliente dueño de un comercio genera y cancela sus
    /// cobros. El QR del cobro (PNG de QRCoder) lo genera el servidor; aquí solo se muestra.
    /// </summary>
    [Authorize(Roles = SesionModelo.Administrador + "," + SesionModelo.Cliente)]
    public sealed class ComercioControlador : ControladorBase
    {
        private readonly IServicioEureka servicio;

        public ComercioControlador(IServicioEureka servicio)
        {
            this.servicio = servicio;
        }

        /// <summary>id: comercio elegido; cobro: token del cobro cuyo QR se muestra; nuevo=1: formulario de comercio.</summary>
        [HttpGet("Comercios")]
        public Task<IActionResult> Index(long? id, string? cobro, int nuevo = 0)
        {
            ComerciosPantalla modelo = Preparar(new ComerciosPantalla());
            modelo.Registrando = nuevo == 1 && Sesion.EsAdministrador;
            return Mostrar("comercios", modelo, () => Cargar(modelo, id, cobro));
        }

        /// <summary>RF-17: genera el cobro con su importe y vigencia, y muestra su QR para que el cliente lo escanee.</summary>
        [HttpPost("Comercios/GenerarCobro")]
        public async Task<IActionResult> GenerarCobro(long id, string? importe, string? concepto, string? minutos)
        {
            try
            {
                CobroModelo nuevo = await servicio.GenerarCobroAsync(Token, id, Validacion.Importe(importe),
                    string.IsNullOrWhiteSpace(concepto) ? null : concepto.Trim(), Validacion.Vigencia(minutos));
                Avisar($"Cobro de {Formato.Importe(nuevo.Importe, nuevo.Moneda)} generado. Vence a las {Formato.HoraLocal(nuevo.FechaExpiracion)}.", false);
                return Ir($"Comercios?id={id}&cobro={Uri.EscapeDataString(nuevo.TokenQR ?? "")}");
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                ComerciosPantalla modelo = Preparar(new ComerciosPantalla { Importe = importe, Concepto = concepto, Minutos = minutos });
                string mensaje = MensajeDe(ex);
                return await Mostrar("comercios", modelo, async () =>
                {
                    await Cargar(modelo, id, null);
                    modelo.MostrarMensaje(mensaje, true);
                });
            }
        }

        /// <summary>RF-20: un cobro pendiente se cancela (nunca se borra).</summary>
        [HttpPost("Comercios/CancelarCobro")]
        public Task<IActionResult> CancelarCobro(long id, string? tokenQR)
        {
            return Aplicar(async () =>
            {
                CobroModelo cancelado = await servicio.CancelarCobroAsync(Token, tokenQR ?? "");
                return $"Cobro de {Formato.Importe(cancelado.Importe, cancelado.Moneda)} cancelado. Su QR ya no se puede pagar.";
            }, () => Ir("Comercios?id=" + id));
        }

        [Authorize(Roles = SesionModelo.Administrador)]
        [HttpPost("Comercios/Estado")]
        public Task<IActionResult> Estado(long id, string? estado)
        {
            return Aplicar(async () =>
            {
                EstablecimientoModelo comercio = await servicio.CambiarEstadoEstablecimientoAsync(Token, id,
                    estado == "ACTIVO" ? "ACTIVO" : "INACTIVO");
                return $"El comercio {comercio.Nombre} ahora está {comercio.Estado}.";
            }, () => Ir("Comercios?id=" + id));
        }

        [Authorize(Roles = SesionModelo.Administrador)]
        [HttpPost("Comercios/Registrar")]
        public async Task<IActionResult> Registrar(string? nombre, string? ruc, string? direccion, string? telefono,
            string? correo, string? codigoClienteDueno, string? cuentaReceptora)
        {
            EstablecimientoModelo datos = new()
            {
                Nombre = nombre, Ruc = ruc, Direccion = direccion, Telefono = telefono, Correo = correo,
                CodigoClienteDueno = codigoClienteDueno, CuentaReceptora = cuentaReceptora
            };
            try
            {
                EstablecimientoModelo registrado = await servicio.RegistrarEstablecimientoAsync(Token, Validacion.ComercioNuevo(datos));
                Avisar($"Comercio {registrado.Nombre} registrado. Cobra en la cuenta {registrado.CuentaReceptora}.", false);
                return Ir("Comercios?id=" + registrado.Id);
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                ComerciosPantalla modelo = Preparar(new ComerciosPantalla { Registrando = true, Nuevo = datos });
                string mensaje = MensajeDe(ex);
                return await Mostrar("comercios", modelo, async () =>
                {
                    await Cargar(modelo, null, null);
                    modelo.MostrarMensaje(mensaje, true);
                });
            }
        }

        // Comercios que ve la sesión, los cobros del elegido y, si se pidió, el QR de un cobro pendiente
        private async Task Cargar(ComerciosPantalla modelo, long? id, string? cobro)
        {
            modelo.Establecimientos = await servicio.ListarEstablecimientosAsync(Token);
            modelo.Elegido = modelo.Establecimientos.FirstOrDefault(e => e.Id == id) ?? modelo.Establecimientos.FirstOrDefault();
            if (modelo.Elegido == null)
            {
                return;
            }
            modelo.Cobros = (await servicio.CobrosRecibidosAsync(Token, modelo.Elegido.Id)).Cobros;
            if (!string.IsNullOrWhiteSpace(cobro))
            {
                modelo.CobroVisible = modelo.Cobros.FirstOrDefault(c => c.TokenQR == cobro);
                if (modelo.CobroVisible != null && modelo.CobroVisible.EsPendiente)
                {
                    modelo.ImagenQR = await servicio.ObtenerImagenCobroAsync(Token, cobro);
                }
            }
        }
    }
}
