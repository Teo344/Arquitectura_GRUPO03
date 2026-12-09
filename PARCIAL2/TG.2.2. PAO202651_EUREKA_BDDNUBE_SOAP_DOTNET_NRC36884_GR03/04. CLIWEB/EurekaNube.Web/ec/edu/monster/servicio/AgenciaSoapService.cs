using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>
    /// Acceso al servicio SOAP de agencias (AgenciaWS): RF-11 a RF-13. Las rutas y la agencia más
    /// conveniente las calcula el servidor con OSRM; el cliente solo dibuja el resultado.
    /// </summary>
    public sealed class AgenciaSoapService
    {
        private const string Servicio = "AgenciaWS";

        private readonly ClienteSoap cliente;

        public AgenciaSoapService(ClienteSoap cliente)
        {
            this.cliente = cliente;
        }

        public async Task<IReadOnlyList<AgenciaModelo>> ListarAgenciasAsync(string token)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "listarAgencias", token);
            return ClienteSoap.Lista(respuesta, "agencias", "agencia").Select(AAgencia).ToList();
        }

        public async Task<RutaModelo> CalcularRutaAsync(string token, string codigoAgencia, decimal latitud, decimal longitud)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "calcularRuta", token,
                ("codigoAgencia", codigoAgencia), ("latitud", ClienteSoap.Numero(latitud)), ("longitud", ClienteSoap.Numero(longitud)));
            XElement? r = ClienteSoap.Hijo(respuesta, "ruta")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió la ruta.");
            XElement? agencia = ClienteSoap.Hijo(r, "agencia");
            return new RutaModelo
            {
                Agencia = agencia == null ? null : AAgencia(agencia),
                LatitudOrigen = ClienteSoap.Decimal(r, "latitudOrigen"),
                LongitudOrigen = ClienteSoap.Decimal(r, "longitudOrigen"),
                Proveedor = ClienteSoap.Texto(r, "proveedor"),
                IndiceMasRapida = ClienteSoap.Entero(r, "indiceMasRapida") ?? 0,
                IndiceMasCorta = ClienteSoap.Entero(r, "indiceMasCorta") ?? 0,
                Alternativas = ClienteSoap.Lista(r, "alternativas", "alternativa")
                    .Select(a => new AlternativaModelo
                    {
                        DistanciaMetros = ClienteSoap.Doble(a, "distanciaMetros"),
                        DuracionSegundos = ClienteSoap.Doble(a, "duracionSegundos"),
                        Puntos = ClienteSoap.Lista(a, "puntos", "punto")
                            .Select(p => new PuntoModelo
                            {
                                Latitud = ClienteSoap.Doble(p, "latitud"),
                                Longitud = ClienteSoap.Doble(p, "longitud")
                            })
                            .ToList(),
                        Pasos = ClienteSoap.Lista(a, "pasos", "paso")
                            .Select(p => new PasoModelo
                            {
                                Instruccion = ClienteSoap.Texto(p, "instruccion"),
                                DistanciaMetros = ClienteSoap.Doble(p, "distanciaMetros")
                            })
                            .ToList()
                    })
                    .ToList()
            };
        }

        /// <summary>RF-13: la agencia de menor duración en auto (OSRM table) y la comparación con las demás.</summary>
        public async Task<RecomendacionModelo> AgenciaMasConvenienteAsync(string token, decimal latitud, decimal longitud)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "agenciaMasConveniente", token,
                ("latitud", ClienteSoap.Numero(latitud)), ("longitud", ClienteSoap.Numero(longitud)));
            XElement? r = ClienteSoap.Hijo(respuesta, "recomendacion")
                ?? throw new ErrorServicioModelo(null, "El servidor no devolvió la recomendación.");
            XElement? agencia = ClienteSoap.Hijo(r, "agencia");
            return new RecomendacionModelo
            {
                Agencia = agencia == null ? null : AAgencia(agencia),
                DistanciaMetros = ClienteSoap.Doble(r, "distanciaMetros"),
                DuracionSegundos = ClienteSoap.Doble(r, "duracionSegundos"),
                Metodo = ClienteSoap.Texto(r, "metodo"),
                Advertencia = ClienteSoap.Texto(respuesta, "advertencia"),
                Comparacion = ClienteSoap.Lista(respuesta, "comparacion", "agenciaDistancia")
                    .Select(e => new AgenciaDistanciaModelo
                    {
                        Codigo = ClienteSoap.Texto(e, "codigo"),
                        Nombre = ClienteSoap.Texto(e, "nombre"),
                        DistanciaMetros = ClienteSoap.Doble(e, "distanciaMetros"),
                        DuracionSegundos = ClienteSoap.Doble(e, "duracionSegundos")
                    })
                    .ToList()
            };
        }

        private static AgenciaModelo AAgencia(XElement e)
        {
            return new AgenciaModelo
            {
                Codigo = ClienteSoap.Texto(e, "codigo"),
                Nombre = ClienteSoap.Texto(e, "nombre"),
                Direccion = ClienteSoap.Texto(e, "direccion"),
                Ciudad = ClienteSoap.Texto(e, "ciudad"),
                Telefono = ClienteSoap.Texto(e, "telefono"),
                Correo = ClienteSoap.Texto(e, "correo"),
                Latitud = ClienteSoap.Decimal(e, "latitud"),
                Longitud = ClienteSoap.Decimal(e, "longitud"),
                Horario = ClienteSoap.Texto(e, "horario"),
                Servicios = ClienteSoap.Texto(e, "servicios")
            };
        }
    }
}
