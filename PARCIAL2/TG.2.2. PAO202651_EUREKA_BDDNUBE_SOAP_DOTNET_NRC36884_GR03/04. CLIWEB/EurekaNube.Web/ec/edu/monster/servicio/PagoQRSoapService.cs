using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Acceso al servicio SOAP de comercios, cobros y pagos con QR dinámico (PagoQRWS): RF-16 a
    /// RF-23. Al pagar no se envía el importe: el servidor cobra el que guardó al generar el cobro.
    /// En SOAP el token del cobro se llama tokenQR para no chocar con la cabecera &lt;token&gt;.
    /// </summary>
    public sealed class PagoQRSoapService
    {
        private const string Servicio = "PagoQRWS";

        private readonly ClienteSoap cliente;

        public PagoQRSoapService(ClienteSoap cliente)
        {
            this.cliente = cliente;
        }

        // ---------------------------------------------------------------- Comercios (RF-16)

        /// <summary>El administrador ve todos; el cliente, solo los comercios de los que es dueño.</summary>
        public async Task<IReadOnlyList<EstablecimientoModelo>> ListarEstablecimientosAsync(string token)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "listarEstablecimientos", token);
            return ClienteSoap.Lista(respuesta, "establecimientos", "establecimiento").Select(AEstablecimiento).ToList();
        }

        public async Task<EstablecimientoModelo> RegistrarEstablecimientoAsync(string token, EstablecimientoModelo datos)
        {
            // Mismo orden de elementos que el DataContract establecimiento del servidor
            XElement elemento = ClienteSoap.Elemento("establecimiento", new object?[]
            {
                ClienteSoap.Elemento("id", "0"),
                ClienteSoap.Elemento("nombre", datos.Nombre ?? ""),
                ClienteSoap.Elemento("ruc", datos.Ruc ?? ""),
                Opcional("direccion", datos.Direccion),
                Opcional("telefono", datos.Telefono),
                Opcional("correo", datos.Correo),
                ClienteSoap.Elemento("codigoClienteDueno", datos.CodigoClienteDueno ?? ""),
                ClienteSoap.Elemento("cuentaReceptora", datos.CuentaReceptora ?? "")
            });
            XElement respuesta = await cliente.InvocarAsync(Servicio, "registrarEstablecimiento", token, new[] { elemento });
            return AEstablecimiento(ClienteSoap.Hijo(respuesta, "establecimiento")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió el comercio."));
        }

        /// <summary>estado: ACTIVO o INACTIVO.</summary>
        public async Task<EstablecimientoModelo> CambiarEstadoEstablecimientoAsync(string token, long id, string estado)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "cambiarEstadoEstablecimiento", token,
                ("id", ClienteSoap.Numero(id)), ("estado", estado));
            return AEstablecimiento(ClienteSoap.Hijo(respuesta, "establecimiento")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió el comercio."));
        }

        // ---------------------------------------------------------------- Cobros (RF-17, RF-18, RF-20)

        /// <summary>minutosVigencia de 1 a 60. La moneda es la de la cuenta receptora del comercio.</summary>
        public async Task<CobroModelo> GenerarCobroAsync(string token, long idEstablecimiento, decimal importe,
            string? concepto, int minutosVigencia)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "generarCobro", token,
                ("idEstablecimiento", ClienteSoap.Numero(idEstablecimiento)), ("importe", ClienteSoap.Importe(importe)),
                ("concepto", concepto ?? ""), ("minutosVigencia", ClienteSoap.Numero(minutosVigencia)));
            return ACobroDe(respuesta);
        }

        /// <summary>PNG de 300 x 300 en base64 con el contenido del cobro (lo genera QRCoder en el servidor).</summary>
        public async Task<string> ObtenerImagenCobroAsync(string token, string tokenQR)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "obtenerImagenCobro", token, ("tokenQR", tokenQR));
            string? imagen = ClienteSoap.Texto(respuesta, "imagenQR");
            if (string.IsNullOrWhiteSpace(imagen))
            {
                throw new ErrorServicioModelo(null, "El servidor no devolvió la imagen del cobro.");
            }
            return imagen;
        }

        /// <summary>contenido: la URL leída del QR o solo su token.</summary>
        public async Task<CobroModelo> ConsultarCobroAsync(string token, string contenido)
        {
            return ACobroDe(await cliente.InvocarAsync(Servicio, "consultarCobro", token, ("contenido", contenido)));
        }

        public async Task<CobroModelo> CancelarCobroAsync(string token, string tokenQR)
        {
            return ACobroDe(await cliente.InvocarAsync(Servicio, "cancelarCobro", token, ("tokenQR", tokenQR)));
        }

        // ---------------------------------------------------------------- Pagos (RF-19, RF-21 a RF-23)

        /// <summary>
        /// claveIdempotencia: la genera el cliente una vez por confirmación y la reutiliza si
        /// reintenta; con la misma clave el servidor devuelve el mismo comprobante y no cobra dos veces.
        /// </summary>
        public async Task<PagoModelo> PagarCobroAsync(string token, string tokenQR, string cuentaOrigen, string claveIdempotencia)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "pagarCobro", token,
                ("tokenQR", tokenQR), ("cuentaOrigen", cuentaOrigen), ("claveIdempotencia", claveIdempotencia));
            return APago(ClienteSoap.Hijo(respuesta, "pago")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió el comprobante."));
        }

        public async Task<PagoModelo> ConsultarComprobanteAsync(string token, string referencia)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "consultarComprobante", token, ("referencia", referencia));
            return APago(ClienteSoap.Hijo(respuesta, "pago")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió el comprobante."));
        }

        public async Task<IReadOnlyList<PagoModelo>> HistorialPagosAsync(string token)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "historialPagos", token);
            return ClienteSoap.Lista(respuesta, "pagos", "pago").Select(APago).ToList();
        }

        /// <summary>Sin comercio: todos los que ve la sesión (el administrador, todos; el dueño, los suyos).</summary>
        public async Task<CobrosModelo> CobrosRecibidosAsync(string token, long? idEstablecimiento)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "cobrosRecibidos", token,
                ("idEstablecimiento", ClienteSoap.Numero(idEstablecimiento)));
            XElement? resumen = ClienteSoap.Hijo(respuesta, "cobros");
            return new CobrosModelo
            {
                Cantidad = ClienteSoap.Entero(resumen, "cantidad") ?? 0,
                Total = ClienteSoap.Decimal(resumen, "total"),
                Cobros = ClienteSoap.Lista(resumen, "cobros", "cobro").Select(ACobro).ToList(),
                Pagos = ClienteSoap.Lista(resumen, "pagos", "pago").Select(APago).ToList()
            };
        }

        // ---------------------------------------------------------------- Lectura de la respuesta

        private static XElement? Opcional(string nombre, string? valor)
        {
            return string.IsNullOrWhiteSpace(valor) ? null : ClienteSoap.Elemento(nombre, valor.Trim());
        }

        private static CobroModelo ACobroDe(XElement respuesta)
        {
            return ACobro(ClienteSoap.Hijo(respuesta, "cobro")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió el cobro."));
        }

        private static EstablecimientoModelo AEstablecimiento(XElement e)
        {
            return new EstablecimientoModelo
            {
                Id = ClienteSoap.Largo(e, "id"),
                Nombre = ClienteSoap.Texto(e, "nombre"),
                Ruc = ClienteSoap.Texto(e, "ruc"),
                Direccion = ClienteSoap.Texto(e, "direccion"),
                Telefono = ClienteSoap.Texto(e, "telefono"),
                Correo = ClienteSoap.Texto(e, "correo"),
                CodigoClienteDueno = ClienteSoap.Texto(e, "codigoClienteDueno"),
                CuentaReceptora = ClienteSoap.Texto(e, "cuentaReceptora"),
                Moneda = ClienteSoap.Texto(e, "moneda"),
                Estado = ClienteSoap.Texto(e, "estado")
            };
        }

        private static CobroModelo ACobro(XElement e)
        {
            return new CobroModelo
            {
                TokenQR = ClienteSoap.Texto(e, "tokenQR"),
                Contenido = ClienteSoap.Texto(e, "contenido"),
                IdEstablecimiento = ClienteSoap.Largo(e, "idEstablecimiento"),
                NombreEstablecimiento = ClienteSoap.Texto(e, "nombreEstablecimiento"),
                Importe = ClienteSoap.Decimal(e, "importe"),
                Moneda = ClienteSoap.Texto(e, "moneda"),
                Concepto = ClienteSoap.Texto(e, "concepto"),
                FechaCreacion = ClienteSoap.Texto(e, "fechaCreacion"),
                FechaExpiracion = ClienteSoap.Texto(e, "fechaExpiracion"),
                Estado = ClienteSoap.Texto(e, "estado")
            };
        }

        private static PagoModelo APago(XElement e)
        {
            return new PagoModelo
            {
                Referencia = ClienteSoap.Texto(e, "referencia"),
                FechaPago = ClienteSoap.Texto(e, "fechaPago"),
                CodigoCliente = ClienteSoap.Texto(e, "codigoCliente"),
                Cliente = ClienteSoap.Texto(e, "cliente"),
                CuentaOrigen = ClienteSoap.Texto(e, "cuentaOrigen"),
                IdEstablecimiento = ClienteSoap.Largo(e, "idEstablecimiento"),
                NombreEstablecimiento = ClienteSoap.Texto(e, "nombreEstablecimiento"),
                CuentaDestino = ClienteSoap.Texto(e, "cuentaDestino"),
                TokenQR = ClienteSoap.Texto(e, "tokenQR"),
                Importe = ClienteSoap.Decimal(e, "importe"),
                Moneda = ClienteSoap.Texto(e, "moneda"),
                Estado = ClienteSoap.Texto(e, "estado"),
                MovDebito = ClienteSoap.Entero(e, "movDebito"),
                MovCredito = ClienteSoap.Entero(e, "movCredito")
            };
        }

        /// <summary>Clave de idempotencia nueva (un GUID) para una pantalla de confirmación de pago.</summary>
        public static string NuevaClaveIdempotencia()
        {
            return Guid.NewGuid().ToString();
        }
    }
}
