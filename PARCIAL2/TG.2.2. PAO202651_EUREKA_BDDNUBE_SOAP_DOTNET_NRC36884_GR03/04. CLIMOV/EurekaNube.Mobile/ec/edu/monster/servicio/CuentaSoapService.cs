using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using System.Xml.Linq;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicio
{
    /// <summary>Acceso al servicio SOAP de consultas (CuentaWS): RF-03, RF-04 y RF-08.</summary>
    public sealed class CuentaSoapService
    {
        private const string Servicio = "CuentaWS";

        private readonly ClienteSoap cliente;

        public CuentaSoapService(ClienteSoap cliente)
        {
            this.cliente = cliente;
        }

        /// <summary>El cliente solo puede consultar sus cuentas; una ajena responde CTA-001.</summary>
        public async Task<CuentaModelo> ConsultarCuentaAsync(string token, string cuenta)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "consultarCuenta", token, ("cuenta", cuenta));
            XElement? datos = ClienteSoap.Hijo(respuesta, "cuenta");
            if (datos == null)
            {
                throw new ErrorServicioModelo(null, "El servidor no devolvió los datos de la cuenta.");
            }
            return ACuenta(datos);
        }

        /// <summary>Una cuenta sin movimientos devuelve una lista vacía.</summary>
        public async Task<IReadOnlyList<MovimientoModelo>> ConsultarMovimientosAsync(string token, string cuenta)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "consultarMovimientos", token, ("cuenta", cuenta));
            return ClienteSoap.Lista(respuesta, "movimientos", "movimiento")
                .Select(e => new MovimientoModelo
                {
                    Numero = ClienteSoap.Entero(e, "numero") ?? 0,
                    Fecha = ClienteSoap.Texto(e, "fecha"),
                    Tipo = ClienteSoap.Texto(e, "tipo"),
                    Accion = ClienteSoap.Texto(e, "accion"),
                    Importe = ClienteSoap.Decimal(e, "importe"),
                    CuentaReferencia = ClienteSoap.Texto(e, "cuentaReferencia")
                })
                .ToList();
        }

        /// <summary>RF-08 (solo cliente): sus cuentas y el total de las activas por moneda.</summary>
        public async Task<MisCuentasModelo> ListarMisCuentasAsync(string token)
        {
            XElement respuesta = await cliente.InvocarAsync(Servicio, "listarMisCuentas", token);
            return new MisCuentasModelo
            {
                Cuentas = ClienteSoap.Lista(respuesta, "cuentas", "cuenta").Select(ACuenta).ToList(),
                Totales = ClienteSoap.Lista(respuesta, "totales", "totalMoneda")
                    .Select(e => new TotalMonedaModelo
                    {
                        Moneda = ClienteSoap.Texto(e, "moneda"),
                        Total = ClienteSoap.Decimal(e, "total")
                    })
                    .ToList()
            };
        }

        /// <summary>Lee un elemento cuenta del contrato (también lo usan clientes y pagos).</summary>
        public static CuentaModelo ACuenta(XElement datos)
        {
            return new CuentaModelo
            {
                Codigo = ClienteSoap.Texto(datos, "codigo"),
                Titular = ClienteSoap.Texto(datos, "titular"),
                Moneda = ClienteSoap.Texto(datos, "moneda"),
                Saldo = ClienteSoap.Decimal(datos, "saldo"),
                Estado = ClienteSoap.Texto(datos, "estado"),
                Sucursal = ClienteSoap.Texto(datos, "sucursal"),
                FechaCreacion = ClienteSoap.Texto(datos, "fechaCreacion")
            };
        }
    }
}
