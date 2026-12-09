using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Linq;
using System.Net.Http;
using System.Text;
using System.Threading.Tasks;
using System.Xml;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Envía sobres SOAP 1.1 al servidor WS_EUREKA_NUBE_DOTNET_SOAP (CoreWCF) y lee sus respuestas.
    /// El XML se arma a mano, como en los clientes de TG.1.2, para que la misma clase funcione en la
    /// web y en Android. Es la única clase que conoce el protocolo; los servicios solo arman
    /// parámetros y leen los datos de la respuesta.
    /// </summary>
    public sealed class ClienteSoap
    {
        public static readonly XNamespace EspacioNombres = "http://wservicios.controladores.monster.edu.ec/";
        private static readonly XNamespace Sobre = "http://schemas.xmlsoap.org/soap/envelope/";

        private const string EstadoOk = "OK";

        private readonly HttpClient http;
        private readonly string urlBase;

        public ClienteSoap(HttpClient http, OpcionesCliente opciones)
        {
            this.http = http;
            urlBase = opciones.UrlServidor.TrimEnd('/');
        }

        /// <summary>
        /// Invoca una operación con parámetros simples (los nulos no se envían) y devuelve el
        /// elemento return de una respuesta correcta (estado OK).
        /// </summary>
        /// <param name="servicio">AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS, ClienteWS o PagoQRWS</param>
        /// <param name="operacion">nombre de la operación (iniciarSesion, pagarCobro, ...)</param>
        /// <param name="token">token de sesión para la cabecera SOAP, o null si no aplica</param>
        /// <param name="parametros">parámetros de la operación, en el orden del contrato</param>
        public Task<XElement> InvocarAsync(string servicio, string operacion, string? token,
            params (string Nombre, string? Valor)[] parametros)
        {
            return InvocarAsync(servicio, operacion, token, parametros
                .Where(p => p.Valor != null)
                .Select(p => Elemento(p.Nombre, p.Valor)));
        }

        /// <summary>Invoca una operación cuyo parámetro es un objeto (cliente, establecimiento).</summary>
        public async Task<XElement> InvocarAsync(string servicio, string operacion, string? token,
            IEnumerable<XElement> parametros)
        {
            XDocument documento;
            int codigoHttp;
            try
            {
                using HttpRequestMessage solicitud = new(HttpMethod.Post, urlBase + "/" + servicio + ".svc");
                // CoreWCF elige la operación por la SOAPAction: espacio de nombres + contrato + operación
                solicitud.Headers.Add("SOAPAction", $"\"{EspacioNombres}{servicio}/{operacion}\"");
                solicitud.Content = new StringContent(ConstruirSobre(operacion, token, parametros),
                    Encoding.UTF8, "text/xml");

                using HttpResponseMessage respuesta = await http.SendAsync(solicitud);
                codigoHttp = (int)respuesta.StatusCode;
                string contenido = await respuesta.Content.ReadAsStringAsync();
                documento = LeerXml(contenido);
            }
            catch (Exception ex) when (ex is HttpRequestException || ex is TaskCanceledException)
            {
                throw new ErrorServicioModelo(
                    $"No se pudo conectar con el servidor {urlBase}. Verifica que el servidor SOAP esté iniciado.", ex);
            }
            catch (XmlException ex)
            {
                throw new ErrorServicioModelo("No se pudo leer la respuesta del servidor.", ex);
            }

            XElement? fault = PrimerElemento(documento.Root, "Fault");
            if (fault != null)
            {
                throw DesdeFault(fault);
            }

            XElement? retorno = PrimerElemento(documento.Root, "return");
            if (retorno == null || Texto(retorno, "estado") != EstadoOk)
            {
                throw new ErrorServicioModelo(null, codigoHttp >= 400
                    ? $"El servidor respondió con el código HTTP {codigoHttp}."
                    : "El servidor devolvió una respuesta inesperada.");
            }
            return retorno;
        }

        /// <summary>Elemento calificado con el espacio de nombres del contrato.</summary>
        public static XElement Elemento(string nombre, object? contenido)
        {
            return new XElement(EspacioNombres + nombre, contenido);
        }

        // El contrato califica la operación y sus parámetros con el espacio de nombres del servicio
        private static string ConstruirSobre(string operacion, string? token, IEnumerable<XElement> parametros)
        {
            XElement sobre = new(Sobre + "Envelope",
                new XAttribute(XNamespace.Xmlns + "soapenv", Sobre),
                new XAttribute(XNamespace.Xmlns + "ws", EspacioNombres));
            if (token != null)
            {
                sobre.Add(new XElement(Sobre + "Header", new XElement(EspacioNombres + "token", token)));
            }
            sobre.Add(new XElement(Sobre + "Body", new XElement(EspacioNombres + operacion, parametros)));
            return sobre.ToString(SaveOptions.DisableFormatting);
        }

        // Sin DTD ni entidades externas: evita ataques XXE con respuestas manipuladas
        private static XDocument LeerXml(string contenido)
        {
            XmlReaderSettings ajustes = new() { DtdProcessing = DtdProcessing.Prohibit, XmlResolver = null };
            using XmlReader lector = XmlReader.Create(new StringReader(contenido), ajustes);
            return XDocument.Load(lector);
        }

        /// <summary>El servidor envía el detalle del error como ErrorServicio(codigo, mensaje).</summary>
        private static ErrorServicioModelo DesdeFault(XElement fault)
        {
            XElement? detalle = PrimerElemento(fault, "ErrorServicio");
            string? codigo = detalle == null ? null : Texto(detalle, "codigo");
            string? mensaje = detalle == null ? null : Texto(detalle, "mensaje");
            if (string.IsNullOrWhiteSpace(mensaje))
            {
                mensaje = PrimerElemento(fault, "faultstring")?.Value ?? PrimerElemento(fault, "Text")?.Value;
            }
            return new ErrorServicioModelo(codigo, string.IsNullOrWhiteSpace(mensaje)
                ? "El servidor rechazó la solicitud." : mensaje);
        }

        /// <summary>Importe en el formato que espera el servidor: punto decimal, sin separador de miles.</summary>
        public static string Importe(decimal importe)
        {
            return importe.ToString(CultureInfo.InvariantCulture);
        }

        /// <summary>Número (coordenada, id, minutos) en formato invariante.</summary>
        public static string? Numero(IFormattable? numero)
        {
            return numero?.ToString(null, CultureInfo.InvariantCulture);
        }

        /// <summary>Texto del hijo directo con ese nombre, o null si no existe.</summary>
        public static string? Texto(XElement? padre, string nombre)
        {
            return Hijo(padre, nombre)?.Value;
        }

        public static decimal? Decimal(XElement? padre, string nombre)
        {
            string? valor = Texto(padre, nombre);
            if (string.IsNullOrWhiteSpace(valor))
            {
                return null;
            }
            if (decimal.TryParse(valor.Trim(), NumberStyles.Number | NumberStyles.AllowExponent, CultureInfo.InvariantCulture, out decimal numero))
            {
                return numero;
            }
            throw new ErrorServicioModelo(null, $"El servidor devolvió un valor no numérico en {nombre}.");
        }

        public static double Doble(XElement? padre, string nombre)
        {
            string? valor = Texto(padre, nombre);
            if (string.IsNullOrWhiteSpace(valor))
            {
                return 0;
            }
            if (double.TryParse(valor.Trim(), NumberStyles.Float, CultureInfo.InvariantCulture, out double numero))
            {
                return numero;
            }
            throw new ErrorServicioModelo(null, $"El servidor devolvió un valor no numérico en {nombre}.");
        }

        public static int? Entero(XElement? padre, string nombre)
        {
            string? valor = Texto(padre, nombre);
            if (string.IsNullOrWhiteSpace(valor))
            {
                return null;
            }
            if (int.TryParse(valor.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int numero))
            {
                return numero;
            }
            throw new ErrorServicioModelo(null, $"El servidor devolvió un valor no numérico en {nombre}.");
        }

        public static long Largo(XElement? padre, string nombre)
        {
            string? valor = Texto(padre, nombre);
            return long.TryParse(valor?.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out long numero) ? numero : 0;
        }

        public static bool Logico(XElement? padre, string nombre)
        {
            return string.Equals(Texto(padre, nombre)?.Trim(), "true", StringComparison.OrdinalIgnoreCase);
        }

        /// <summary>Hijo directo con ese nombre local (sin importar el namespace).</summary>
        public static XElement? Hijo(XElement? padre, string nombre)
        {
            return Hijos(padre, nombre).FirstOrDefault();
        }

        /// <summary>Hijos directos con ese nombre local (sin importar el namespace).</summary>
        public static IEnumerable<XElement> Hijos(XElement? padre, string nombre)
        {
            return padre == null ? Enumerable.Empty<XElement>() : padre.Elements().Where(e => e.Name.LocalName == nombre);
        }

        /// <summary>Elementos de una lista del contrato: &lt;cuentas&gt;&lt;cuenta&gt;…&lt;/cuenta&gt;&lt;/cuentas&gt;.</summary>
        public static IEnumerable<XElement> Lista(XElement? padre, string lista, string elemento)
        {
            return Hijos(Hijo(padre, lista), elemento);
        }

        private static XElement? PrimerElemento(XElement? raiz, string nombre)
        {
            return raiz?.Descendants().FirstOrDefault(e => e.Name.LocalName == nombre);
        }
    }
}
