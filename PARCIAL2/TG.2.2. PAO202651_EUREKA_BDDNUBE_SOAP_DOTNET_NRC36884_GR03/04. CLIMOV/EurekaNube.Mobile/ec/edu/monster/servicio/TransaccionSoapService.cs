using System.Threading.Tasks;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Acceso al servicio SOAP de transacciones (TransaccionWS): RF-05 a RF-07. Depósito y retiro
    /// son solo del cajero; la transferencia también del cliente, desde una cuenta propia. El
    /// empleado del movimiento lo toma el servidor del token, nunca de un parámetro.
    /// </summary>
    public sealed class TransaccionSoapService
    {
        private const string Servicio = "TransaccionWS";

        private readonly ClienteSoap cliente;

        public TransaccionSoapService(ClienteSoap cliente)
        {
            this.cliente = cliente;
        }

        public async Task<ResultadoTransaccionModelo> DepositarAsync(string token, string cuenta, decimal importe)
        {
            return AResultado(await cliente.InvocarAsync(Servicio, "depositar", token,
                ("cuenta", cuenta), ("importe", ClienteSoap.Importe(importe))));
        }

        public async Task<ResultadoTransaccionModelo> RetirarAsync(string token, string cuenta, decimal importe)
        {
            return AResultado(await cliente.InvocarAsync(Servicio, "retirar", token,
                ("cuenta", cuenta), ("importe", ClienteSoap.Importe(importe))));
        }

        public async Task<ResultadoTransaccionModelo> TransferirAsync(string token, string cuentaOrigen,
            string cuentaDestino, decimal importe)
        {
            return AResultado(await cliente.InvocarAsync(Servicio, "transferir", token,
                ("cuentaOrigen", cuentaOrigen), ("cuentaDestino", cuentaDestino),
                ("importe", ClienteSoap.Importe(importe))));
        }

        /// <summary>Registra la transacción ya validada según su tipo.</summary>
        public Task<ResultadoTransaccionModelo> RegistrarAsync(string token, TransaccionModelo transaccion)
        {
            decimal importe = transaccion.Importe ?? 0;
            return transaccion.Tipo switch
            {
                TipoTransaccion.Deposito => DepositarAsync(token, transaccion.Cuenta!, importe),
                TipoTransaccion.Retiro => RetirarAsync(token, transaccion.Cuenta!, importe),
                _ => TransferirAsync(token, transaccion.Cuenta!, transaccion.CuentaDestino!, importe)
            };
        }

        private static ResultadoTransaccionModelo AResultado(XElement respuesta)
        {
            return new ResultadoTransaccionModelo(ClienteSoap.Texto(respuesta, "mensaje"),
                ClienteSoap.Decimal(respuesta, "nuevoSaldo"), ClienteSoap.Entero(respuesta, "numeroMovimiento"),
                ClienteSoap.Entero(respuesta, "numeroMovimientoDestino"));
        }
    }
}
