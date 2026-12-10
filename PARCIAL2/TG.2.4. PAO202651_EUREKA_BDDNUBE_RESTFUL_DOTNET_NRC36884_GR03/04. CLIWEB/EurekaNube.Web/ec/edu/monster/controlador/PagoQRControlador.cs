using System;
using System.Linq;
using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Pago con QR dinámico en tres pasos (RF-18, RF-19): 1) leer el QR con la cámara (html5-qrcode)
    /// o pegar su contenido; 2) ver el cobro (comercio, importe, vencimiento) y elegir la cuenta;
    /// 3) confirmar. El importe no viaja desde el navegador: lo cobra el servidor. La clave de
    /// idempotencia se genera al abrir la confirmación y se reutiliza si se reintenta. Después de
    /// pagar se redirige al comprobante (PRG). También el comprobante (RF-21) y el historial (RF-22).
    /// </summary>
    [Route("PagosQR")]
    public sealed class PagoQRControlador : ControladorBase
    {
        private readonly IServicioEureka servicio;

        public PagoQRControlador(IServicioEureka servicio)
        {
            this.servicio = servicio;
        }

        /// <summary>Paso 1: lector de QR.</summary>
        [Authorize(Roles = SesionModelo.Cliente)]
        [HttpGet("")]
        public IActionResult Index()
        {
            return View("pagoqr", Preparar(new PagoQRPantalla()));
        }

        /// <summary>Valida el contenido leído o pegado y abre el cobro.</summary>
        [Authorize(Roles = SesionModelo.Cliente)]
        [HttpPost("Consultar")]
        public async Task<IActionResult> Consultar(string? contenido)
        {
            PagoQRPantalla modelo = Preparar(new PagoQRPantalla { Contenido = contenido?.Trim() });
            try
            {
                CobroModelo cobro = await servicio.ConsultarCobroAsync(Token, Validacion.ContenidoQR(contenido));
                return Ir("PagosQR/Resolver/" + Uri.EscapeDataString(cobro.TokenQR ?? ""));
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                modelo.MostrarMensaje(MensajeDe(ex), true);
                return View("pagoqr", modelo);
            }
        }

        /// <summary>
        /// Paso 2: la URL que va dentro del QR. Si no hay sesión, [Authorize] lleva al login (abierto
        /// en "Soy cliente") y luego vuelve aquí. Un empleado no puede pagar cobros.
        /// </summary>
        [Authorize]
        [HttpGet("Resolver/{tokenQR}")]
        public Task<IActionResult> Resolver(string tokenQR)
        {
            if (!Sesion.EsCliente)
            {
                Avisar("Para pagar un cobro QR ingresa con tu usuario de banca en línea (Soy cliente).", true);
                return Task.FromResult(Ir("Menu"));
            }
            PagoQRPantalla modelo = Preparar(new PagoQRPantalla { Contenido = tokenQR });
            return Mostrar("pagoqr", modelo, () => CargarCobro(modelo, tokenQR, null));
        }

        /// <summary>Paso 3: valida la cuenta y abre la confirmación con una clave de idempotencia nueva.</summary>
        [Authorize(Roles = SesionModelo.Cliente)]
        [HttpPost("Revisar")]
        public Task<IActionResult> Revisar(string? tokenQR, string? cuenta)
        {
            PagoQRPantalla modelo = Preparar(new PagoQRPantalla { Contenido = tokenQR, Cuenta = cuenta });
            return Mostrar("pagoqr", modelo, async () =>
            {
                await CargarCobro(modelo, tokenQR ?? "", cuenta);
                modelo.Cuenta = Validacion.Cuenta(cuenta, "La cuenta de origen");
                if (!modelo.Cobro!.EsPendiente)
                {
                    throw new ArgumentException("Este cobro está " + modelo.Cobro.Estado + " y ya no se puede pagar.");
                }
                // Un GUID por confirmación: si se reintenta con la misma clave, el servidor no cobra dos veces
                modelo.ClaveIdempotencia = Guid.NewGuid().ToString();
                modelo.Confirmando = true;
            });
        }

        /// <summary>Paga el cobro (RF-19) y redirige al comprobante.</summary>
        [Authorize(Roles = SesionModelo.Cliente)]
        [HttpPost("Pagar")]
        public async Task<IActionResult> Pagar(string? tokenQR, string? cuenta, string? claveIdempotencia)
        {
            PagoQRPantalla modelo = Preparar(new PagoQRPantalla { Contenido = tokenQR, Cuenta = cuenta, ClaveIdempotencia = claveIdempotencia });
            try
            {
                if (string.IsNullOrWhiteSpace(claveIdempotencia))
                {
                    throw new ArgumentException("Vuelve a revisar el pago antes de confirmarlo.");
                }
                PagoModelo pago = await servicio.PagarCobroAsync(Token, tokenQR ?? "",
                    Validacion.Cuenta(cuenta, "La cuenta de origen"), claveIdempotencia);
                Avisar("Pago realizado. Este es tu comprobante.", false);
                return Ir("PagosQR/Comprobante?referencia=" + Uri.EscapeDataString(pago.Referencia ?? ""));
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                string mensaje = MensajeDe(ex);
                bool sinRespuesta = ex is ErrorServicioModelo errorServicio && errorServicio.Codigo == null;
                return await Mostrar("pagoqr", modelo, async () =>
                {
                    await CargarCobro(modelo, tokenQR ?? "", cuenta);
                    if (sinRespuesta && modelo.Cobro!.EsPendiente)
                    {
                        // No se sabe si el pago llegó: se reintenta con la MISMA clave y el servidor no cobra dos veces
                        modelo.Confirmando = true;
                        modelo.MostrarMensaje(mensaje + " Puedes reintentar: no se cobrará dos veces.", true);
                    }
                    else
                    {
                        modelo.MostrarMensaje(mensaje, true);
                    }
                });
            }
        }

        /// <summary>RF-21: el pagador o el administrador; un comprobante ajeno responde CTA-001.</summary>
        [Authorize(Roles = SesionModelo.Cliente + "," + SesionModelo.Administrador)]
        [HttpGet("Comprobante")]
        public Task<IActionResult> Comprobante(string? referencia)
        {
            ComprobantePantalla modelo = Preparar(new ComprobantePantalla { Referencia = referencia?.Trim() });
            return Mostrar("comprobante", modelo, async () =>
            {
                if (referencia != null)
                {
                    modelo.Pago = await servicio.ConsultarComprobanteAsync(Token, Validacion.Referencia(referencia));
                }
            });
        }

        /// <summary>RF-22: pagos del cliente, del más reciente al más antiguo.</summary>
        [Authorize(Roles = SesionModelo.Cliente)]
        [HttpGet("Historial")]
        public Task<IActionResult> Historial()
        {
            HistorialPantalla modelo = Preparar(new HistorialPantalla());
            return Mostrar("historial", modelo, async () => modelo.Pagos = await servicio.HistorialPagosAsync(Token));
        }

        // Cobro actualizado del servidor y cuentas activas del cliente (primero las de la moneda del cobro)
        private async Task CargarCobro(PagoQRPantalla modelo, string tokenQR, string? cuenta)
        {
            modelo.Cobro = await servicio.ConsultarCobroAsync(Token, Validacion.ContenidoQR(tokenQR));
            modelo.Contenido = modelo.Cobro.TokenQR;
            modelo.CuentasPropias = (await servicio.ListarMisCuentasAsync(Token)).Cuentas
                .Where(c => c.Activa)
                .OrderByDescending(c => c.Moneda == modelo.Cobro.Moneda)
                .ToList();
            modelo.Cuenta = cuenta ?? modelo.CuentasPropias.FirstOrDefault(c => c.Moneda == modelo.Cobro.Moneda)?.Codigo;
            if (!modelo.Cobro.EsPendiente)
            {
                modelo.MostrarMensaje(modelo.Cobro.Estado switch
                {
                    "EXPIRADO" => "El cobro expiró. Pide al comercio que genere uno nuevo. (QR-002)",
                    "PAGADO" => "Este cobro ya fue pagado. (QR-004)",
                    "CANCELADO" => "El comercio canceló este cobro. (QR-004)",
                    _ => "Este cobro ya no se puede pagar."
                }, true);
            }
        }
    }
}
