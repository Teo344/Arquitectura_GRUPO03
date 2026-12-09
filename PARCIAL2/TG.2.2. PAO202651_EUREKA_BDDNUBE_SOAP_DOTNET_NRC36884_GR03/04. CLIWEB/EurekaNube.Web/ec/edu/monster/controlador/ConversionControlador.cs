using System.Threading.Tasks;
using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Conversión de monedas (RF-09, todos los roles) y saldos en otra moneda (RF-10, cliente). La
    /// tasa la consulta el servidor a Frankfurter; si la API no respondió, el aviso se muestra aquí.
    /// </summary>
    [Authorize]
    public sealed class ConversionControlador : ControladorBase
    {
        private readonly ConversionSoapService conversion;

        public ConversionControlador(ConversionSoapService conversion)
        {
            this.conversion = conversion;
        }

        /// <summary>modo: importe o saldos (solo cliente). Se calcula cuando llegan los datos del formulario.</summary>
        [HttpGet("Conversion")]
        public Task<IActionResult> Index(string? modo, string? importe, string? origen, string? destino)
        {
            ConversionPantalla modelo = Preparar(new ConversionPantalla
            {
                Importe = importe?.Trim(),
                Origen = origen?.Trim().ToUpperInvariant(),
                Destino = destino?.Trim().ToUpperInvariant(),
                Monedas = Validacion.Monedas
            });
            modelo.EsImporte = !(modo == "saldos" && Sesion.EsCliente);
            return Mostrar("conversion", modelo, async () =>
            {
                if (modelo.EsImporte && importe != null)
                {
                    modelo.Conversion = await conversion.ConvertirAsync(Token, Validacion.ImporteConversion(importe),
                        Validacion.Moneda(origen), Validacion.Moneda(destino));
                }
                else if (!modelo.EsImporte && destino != null)
                {
                    modelo.Saldos = await conversion.ConvertirSaldosAsync(Token, Validacion.Moneda(destino));
                }
            });
        }
    }
}
