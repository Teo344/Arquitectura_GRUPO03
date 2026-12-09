using System.Collections.Generic;

namespace ec.edu.monster.modelo
{
    // Modelos de las vistas del cliente web (el "Modelo" de MVC): lo que cada controlador entrega a
    // su vista .cshtml. Solo llevan datos del servidor (modelo de dominio) y lo que escribió el
    // usuario para volver a mostrarlo; la vista no llama a servicios.

    /// <summary>Datos comunes de todas las pantallas: la sesión y el mensaje para el usuario.</summary>
    public abstract class PantallaModelo
    {
        public SesionModelo? Sesion { get; set; }
        public string? Mensaje { get; set; }
        public bool MensajeError { get; set; }

        public void MostrarMensaje(string? texto, bool esError)
        {
            Mensaje = texto;
            MensajeError = esError;
        }
    }

    public sealed class LoginPantalla : PantallaModelo
    {
        public TipoUsuario Tipo { get; set; } = TipoUsuario.Empleado;
        public string? Usuario { get; set; }
        /// <summary>Página a la que se vuelve después de ingresar (por ejemplo el cobro leído del QR).</summary>
        public string? Volver { get; set; }
    }

    public sealed class MenuPantalla : PantallaModelo
    {
    }

    public sealed class ConsultaPantalla : PantallaModelo
    {
        public bool EsCuenta { get; set; } = true;
        public string? Cuenta { get; set; }
        public CuentaModelo? DatosCuenta { get; set; }
        public IReadOnlyList<MovimientoModelo>? Movimientos { get; set; }
        /// <summary>Cuentas del cliente para elegir sin escribir el número (solo rol CLIENTE).</summary>
        public IReadOnlyList<CuentaModelo> CuentasPropias { get; set; } = new List<CuentaModelo>();
    }

    public sealed class MisCuentasPantalla : PantallaModelo
    {
        public MisCuentasModelo? MisCuentas { get; set; }
    }

    public sealed class TransaccionPantalla : PantallaModelo
    {
        public TipoTransaccion Tipo { get; set; } = TipoTransaccion.Deposito;
        public IReadOnlyList<TipoTransaccion> Tipos { get; set; } = new List<TipoTransaccion>();
        public string? Cuenta { get; set; }
        public string? CuentaDestino { get; set; }
        public string? Importe { get; set; }
        public IReadOnlyList<CuentaModelo> CuentasPropias { get; set; } = new List<CuentaModelo>();
        /// <summary>Transacción validada que espera la confirmación del usuario.</summary>
        public TransaccionModelo? Pendiente { get; set; }
        /// <summary>Comprobante de la última operación registrada (llega por PRG).</summary>
        public ComprobanteModelo? Comprobante { get; set; }
    }

    public sealed class ConversionPantalla : PantallaModelo
    {
        public bool EsImporte { get; set; } = true;
        public string? Importe { get; set; }
        public string? Origen { get; set; }
        public string? Destino { get; set; }
        public IReadOnlyList<string> Monedas { get; set; } = new List<string>();
        public ConversionModelo? Conversion { get; set; }
        public SaldosConvertidosModelo? Saldos { get; set; }
    }

    public sealed class AgenciaPantalla : PantallaModelo
    {
        public IReadOnlyList<AgenciaModelo> Agencias { get; set; } = new List<AgenciaModelo>();
        public IReadOnlyList<PuntoConocido> Puntos { get; set; } = new List<PuntoConocido>();
        public string? Agencia { get; set; }
        public string? Latitud { get; set; }
        public string? Longitud { get; set; }
        public int Alternativa { get; set; }
        public RutaModelo? Ruta { get; set; }
        public RecomendacionModelo? Recomendacion { get; set; }
    }

    public sealed class ClientesPantalla : PantallaModelo
    {
        public string? Filtro { get; set; }
        public IReadOnlyList<ClienteModelo>? Clientes { get; set; }
        public ClienteModelo? Detalle { get; set; }
        /// <summary>Formulario de registro abierto, con lo que ya escribió el administrador.</summary>
        public bool Registrando { get; set; }
        public ClienteModelo Nuevo { get; set; } = new();
    }

    public sealed class ComerciosPantalla : PantallaModelo
    {
        public IReadOnlyList<EstablecimientoModelo> Establecimientos { get; set; } = new List<EstablecimientoModelo>();
        public EstablecimientoModelo? Elegido { get; set; }
        /// <summary>Cobros generados por el comercio elegido, del más reciente al más antiguo.</summary>
        public IReadOnlyList<CobroModelo> Cobros { get; set; } = new List<CobroModelo>();
        /// <summary>Cobro cuyo QR se muestra, con su imagen PNG en base64.</summary>
        public CobroModelo? CobroVisible { get; set; }
        public string? ImagenQR { get; set; }
        public string? Importe { get; set; }
        public string? Concepto { get; set; }
        public string? Minutos { get; set; } = "15";
        /// <summary>Formulario de registro de comercio (solo administrador).</summary>
        public bool Registrando { get; set; }
        public EstablecimientoModelo Nuevo { get; set; } = new();
    }

    public sealed class CobrosPantalla : PantallaModelo
    {
        public IReadOnlyList<EstablecimientoModelo> Establecimientos { get; set; } = new List<EstablecimientoModelo>();
        public long? Comercio { get; set; }
        public CobrosModelo? Cobros { get; set; }
    }

    public sealed class PagoQRPantalla : PantallaModelo
    {
        public string? Contenido { get; set; }
        /// <summary>Cobro leído del QR (paso 2); con Confirmando se muestra el diálogo (paso 3).</summary>
        public CobroModelo? Cobro { get; set; }
        public IReadOnlyList<CuentaModelo> CuentasPropias { get; set; } = new List<CuentaModelo>();
        public string? Cuenta { get; set; }
        public bool Confirmando { get; set; }
        /// <summary>Se genera al abrir la confirmación y se reutiliza si el pago se reintenta.</summary>
        public string? ClaveIdempotencia { get; set; }

        public int Paso
        {
            get { return Cobro == null ? 1 : Confirmando ? 3 : 2; }
        }
    }

    public sealed class ComprobantePantalla : PantallaModelo
    {
        public string? Referencia { get; set; }
        public PagoModelo? Pago { get; set; }
    }

    public sealed class HistorialPantalla : PantallaModelo
    {
        public IReadOnlyList<PagoModelo> Pagos { get; set; } = new List<PagoModelo>();
    }

    /// <summary>Comprobante de una operación: mensaje y filas etiqueta/valor (la primera, destacada).</summary>
    public sealed class ComprobanteModelo
    {
        public string Mensaje { get; set; } = "";
        public List<string[]> Filas { get; set; } = new();
    }
}
