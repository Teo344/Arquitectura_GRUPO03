using System;
using System.Collections.Generic;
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
    /// Transacciones (RF-05 a RF-07) en tres pasos: formulario, confirmación y comprobante (PRG). El
    /// cajero registra depósitos, retiros y transferencias sobre cualquier cuenta; el cliente solo
    /// transfiere desde una de sus cuentas activas.
    /// </summary>
    [Authorize(Roles = SesionModelo.Cajero + "," + SesionModelo.Cliente)]
    public sealed class TransaccionControlador : ControladorBase
    {
        private static readonly IReadOnlyList<TipoTransaccion> TiposCajero =
            new[] { TipoTransaccion.Deposito, TipoTransaccion.Retiro, TipoTransaccion.Transferencia };
        private static readonly IReadOnlyList<TipoTransaccion> TiposCliente = new[] { TipoTransaccion.Transferencia };

        private readonly IServicioEureka servicio;

        public TransaccionControlador(IServicioEureka servicio)
        {
            this.servicio = servicio;
        }

        [HttpGet("Transacciones")]
        public Task<IActionResult> Index(string? tipo)
        {
            TransaccionPantalla modelo = Nueva(tipo);
            modelo.Comprobante = TomarComprobante();
            return Mostrar("transacciones", modelo, () => CargarCuentas(modelo));
        }

        /// <summary>Valida el formulario y abre la confirmación con el resumen.</summary>
        [HttpPost("Transacciones/Revisar")]
        public Task<IActionResult> Revisar(string? tipo, string? cuenta, string? cuentaDestino, string? importe)
        {
            TransaccionPantalla modelo = Formulario(tipo, cuenta, cuentaDestino, importe);
            return Mostrar("transacciones", modelo, async () =>
            {
                await CargarCuentas(modelo);
                modelo.Pendiente = Validar(modelo);
            });
        }

        /// <summary>Registra la operación confirmada y redirige al formulario con el comprobante.</summary>
        [HttpPost("Transacciones/Registrar")]
        public async Task<IActionResult> Registrar(string? tipo, string? cuenta, string? cuentaDestino, string? importe)
        {
            TransaccionPantalla modelo = Formulario(tipo, cuenta, cuentaDestino, importe);
            try
            {
                TransaccionModelo transaccion = Validar(modelo);
                ResultadoTransaccionModelo resultado = await RegistrarAsync(transaccion);
                GuardarComprobante(Comprobante(transaccion, resultado));
                return Ir("Transacciones?tipo=" + transaccion.Tipo.ToString().ToLowerInvariant());
            }
            catch (Exception ex) when (EsErrorMostrable(ex))
            {
                if (RequiereNuevoLogin(ex))
                {
                    return await VolverAlLogin("Tu sesión expiró. Inicia sesión nuevamente.", true);
                }
                modelo.MostrarMensaje(MensajeDe(ex), true);
            }
            return await Mostrar("transacciones", modelo, () => CargarCuentas(modelo));
        }

        // Cada tipo es un recurso REST distinto: POST /transacciones/depositos, /retiros o /transferencias
        private Task<ResultadoTransaccionModelo> RegistrarAsync(TransaccionModelo transaccion)
        {
            decimal importe = transaccion.Importe ?? 0;
            return transaccion.Tipo switch
            {
                TipoTransaccion.Deposito => servicio.DepositarAsync(Token, transaccion.Cuenta!, importe),
                TipoTransaccion.Retiro => servicio.RetirarAsync(Token, transaccion.Cuenta!, importe),
                _ => servicio.TransferirAsync(Token, transaccion.Cuenta!, transaccion.CuentaDestino!, importe)
            };
        }

        private TransaccionPantalla Nueva(string? tipo)
        {
            TransaccionPantalla modelo = Preparar(new TransaccionPantalla());
            modelo.Tipos = Sesion.EsCliente ? TiposCliente : TiposCajero;
            modelo.Tipo = modelo.Tipos.FirstOrDefault(t => string.Equals(t.ToString(), tipo, StringComparison.OrdinalIgnoreCase),
                modelo.Tipos[0]);
            return modelo;
        }

        private TransaccionPantalla Formulario(string? tipo, string? cuenta, string? cuentaDestino, string? importe)
        {
            TransaccionPantalla modelo = Nueva(tipo);
            modelo.Cuenta = cuenta?.Trim();
            modelo.CuentaDestino = cuentaDestino?.Trim();
            modelo.Importe = importe?.Trim();
            return modelo;
        }

        // El cliente elige la cuenta de origen entre sus cuentas activas
        private async Task CargarCuentas(TransaccionPantalla modelo)
        {
            if (Sesion.EsCliente)
            {
                modelo.CuentasPropias = (await servicio.ListarMisCuentasAsync(Token)).Cuentas.Where(c => c.Activa).ToList();
            }
        }

        private static TransaccionModelo Validar(TransaccionPantalla modelo)
        {
            bool transferencia = modelo.Tipo == TipoTransaccion.Transferencia;
            string origen = Validacion.Cuenta(modelo.Cuenta, transferencia ? "La cuenta de origen" : "La cuenta");
            string? destino = null;
            if (transferencia)
            {
                destino = Validacion.Cuenta(modelo.CuentaDestino, "La cuenta de destino");
                if (destino == origen)
                {
                    throw new ArgumentException("La cuenta de destino debe ser diferente de la cuenta de origen.");
                }
            }
            return new TransaccionModelo(modelo.Tipo, origen, destino, Validacion.Importe(modelo.Importe));
        }

        private static ComprobanteModelo Comprobante(TransaccionModelo t, ResultadoTransaccionModelo r)
        {
            bool transferencia = t.Tipo == TipoTransaccion.Transferencia;
            ComprobanteModelo comprobante = new()
            {
                Mensaje = string.IsNullOrWhiteSpace(r.Mensaje) ? t.Tipo.NombreVisible() + " registrado" : r.Mensaje!
            };
            comprobante.Filas.Add(new[] { transferencia ? "Nuevo saldo de la cuenta de origen" : "Nuevo saldo", Formato.Importe(r.NuevoSaldo) });
            comprobante.Filas.Add(new[] { "Operación", t.Tipo.NombreVisible() });
            comprobante.Filas.Add(new[] { transferencia ? "Cuenta de origen" : "Cuenta", Formato.ValorO(t.Cuenta) });
            if (transferencia)
            {
                comprobante.Filas.Add(new[] { "Cuenta de destino", Formato.ValorO(t.CuentaDestino) });
            }
            comprobante.Filas.Add(new[] { "Importe", Formato.Importe(t.Importe) });
            comprobante.Filas.Add(new[] { "N.º de movimiento", r.NumeroMovimiento?.ToString() ?? "-" });
            if (transferencia)
            {
                comprobante.Filas.Add(new[] { "N.º de movimiento en destino", r.NumeroMovimientoDestino?.ToString() ?? "-" });
            }
            return comprobante;
        }
    }
}
