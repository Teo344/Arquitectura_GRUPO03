using System.Linq;
using System.Threading.Tasks;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Acceso al servicio SOAP de conversión (ConversionWS): RF-09 y RF-10. El mashup con
    /// Frankfurter se hace en el servidor; el cliente solo envía el importe y las monedas.
    /// </summary>
    public sealed class ConversionSoapService
    {
        private const string Servicio = "ConversionWS";

        private readonly ClienteSoap cliente;

        public ConversionSoapService(ClienteSoap cliente)
        {
            this.cliente = cliente;
        }

        public async Task<ConversionModelo> ConvertirAsync(string token, decimal importe, string monedaOrigen, string monedaDestino)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "convertir", token,
                ("importe", ClienteSoap.Importe(importe)), ("monedaOrigen", monedaOrigen), ("monedaDestino", monedaDestino));
            XElement? c = ClienteSoap.Hijo(respuesta, "conversion")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió la conversión.");
            return new ConversionModelo
            {
                Importe = ClienteSoap.Decimal(c, "importe"),
                MonedaOrigen = ClienteSoap.Texto(c, "monedaOrigen"),
                MonedaDestino = ClienteSoap.Texto(c, "monedaDestino"),
                Tasa = ClienteSoap.Decimal(c, "tasa"),
                FechaTasa = ClienteSoap.Texto(c, "fechaTasa"),
                ImporteConvertido = ClienteSoap.Decimal(c, "importeConvertido"),
                Proveedor = ClienteSoap.Texto(c, "proveedor"),
                DesdeCache = ClienteSoap.Logico(c, "desdeCache"),
                Advertencia = ClienteSoap.Texto(c, "advertencia") ?? ClienteSoap.Texto(respuesta, "advertencia")
            };
        }

        /// <summary>RF-10 (solo cliente): el saldo de cada cuenta suya en la moneda elegida.</summary>
        public async Task<SaldosConvertidosModelo> ConvertirSaldosAsync(string token, string monedaDestino)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "convertirSaldos", token, ("monedaDestino", monedaDestino));
            return new SaldosConvertidosModelo
            {
                MonedaDestino = monedaDestino,
                Total = ClienteSoap.Decimal(respuesta, "totalConvertido"),
                Advertencia = ClienteSoap.Texto(respuesta, "advertencia"),
                Saldos = ClienteSoap.Lista(respuesta, "saldosConvertidos", "cuentaConvertida")
                    .Select(e => new SaldoConvertidoModelo
                    {
                        Cuenta = ClienteSoap.Texto(e, "cuenta"),
                        Moneda = ClienteSoap.Texto(e, "moneda"),
                        Saldo = ClienteSoap.Decimal(e, "saldo"),
                        MonedaDestino = ClienteSoap.Texto(e, "monedaDestino"),
                        SaldoConvertido = ClienteSoap.Decimal(e, "saldoConvertido"),
                        Tasa = ClienteSoap.Decimal(e, "tasa")
                    })
                    .ToList()
            };
        }
    }
}
