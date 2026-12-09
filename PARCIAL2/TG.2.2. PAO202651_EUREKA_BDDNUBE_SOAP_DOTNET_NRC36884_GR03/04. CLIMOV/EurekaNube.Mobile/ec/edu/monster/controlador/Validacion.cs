using System;
using System.Collections.Generic;
using System.Globalization;
using System.Linq;
using System.Text.RegularExpressions;
using ec.edu.monster.modelo;

namespace ec.edu.monster.controlador
{
    /// <summary>
    /// Validaciones de formato que hacen los controladores antes de llamar al servidor, con los
    /// mismos mensajes en la web y en el móvil (los de la consola). Las reglas de negocio y los
    /// permisos los valida el servidor; aquí solo se evita enviar datos mal escritos.
    /// </summary>
    public static class Validacion
    {
        // Mayor valor que admite DECIMAL(12,2) en el servidor
        private const decimal ImporteMaximo = 9999999999.99m;

        private static readonly Regex FormatoCuenta = new("^[0-9]{8}$");
        private static readonly Regex FormatoMoneda = new("^[A-Z]{3}$");
        private static readonly Regex FormatoCorreo = new(@"^[^@\s]+@[^@\s]+\.[^@\s]+$");

        /// <summary>Monedas sugeridas en las pantallas de conversión.</summary>
        public static readonly IReadOnlyList<string> Monedas = new[] { "USD", "PEN", "EUR", "COP", "MXN", "BRL", "GBP", "JPY" };

        /// <summary>Puntos de partida conocidos de Quito (los mismos de la consola), para cuando no hay GPS.</summary>
        public static readonly IReadOnlyList<PuntoConocido> PuntosQuito = new[]
        {
            new PuntoConocido("Parque La Carolina", -0.1807m, -78.4844m),
            new PuntoConocido("Plaza Grande (Centro Histórico)", -0.2201m, -78.5121m),
            new PuntoConocido("Universidad de las Fuerzas Armadas ESPE (Sangolquí)", -0.3127m, -78.4452m),
            new PuntoConocido("Terminal Quitumbe", -0.2950m, -78.5550m),
            new PuntoConocido("Aeropuerto Mariscal Sucre (Tababela)", -0.1292m, -78.3575m)
        };

        public static string Cuenta(string? cuenta, string nombre = "La cuenta")
        {
            string codigo = cuenta?.Trim() ?? "";
            return FormatoCuenta.IsMatch(codigo) ? codigo : throw new ArgumentException(nombre + " debe tener 8 dígitos.");
        }

        /// <summary>Acepta punto o coma decimal; mayor que cero, con máximo dos decimales.</summary>
        public static decimal Importe(string? texto)
        {
            decimal importe = Numero(texto, "El importe debe ser mayor que cero y tener como máximo dos decimales.");
            if (importe <= 0 || decimal.Round(importe, 2) != importe)
            {
                throw new ArgumentException("El importe debe ser mayor que cero y tener como máximo dos decimales.");
            }
            return importe <= ImporteMaximo ? importe : throw new ArgumentException("El importe no puede superar 9999999999.99.");
        }

        /// <summary>Importe para convertir: cero o mayor.</summary>
        public static decimal ImporteConversion(string? texto)
        {
            decimal importe = Numero(texto, "Escribe un importe válido, por ejemplo 100.00.");
            return importe >= 0 ? importe : throw new ArgumentException("El importe no puede ser negativo.");
        }

        public static string Moneda(string? moneda)
        {
            string codigo = moneda?.Trim().ToUpperInvariant() ?? "";
            return FormatoMoneda.IsMatch(codigo) ? codigo
                : throw new ArgumentException("La moneda debe ser un código ISO de 3 letras (USD, EUR, PEN).");
        }

        public static (decimal Latitud, decimal Longitud) Coordenadas(string? latitud, string? longitud)
        {
            const string mensaje = "Indica el punto de partida: usa tu ubicación, elige un punto conocido o escribe latitud y longitud.";
            decimal lat = Numero(latitud, mensaje);
            decimal lon = Numero(longitud, mensaje);
            if (Math.Abs(lat) > 90 || Math.Abs(lon) > 180 || (lat == 0 && lon == 0))
            {
                throw new ArgumentException("Coordenadas inválidas: latitud entre -90 y 90, longitud entre -180 y 180.");
            }
            return (decimal.Round(lat, 6), decimal.Round(lon, 6));
        }

        public static int Vigencia(string? minutos)
        {
            if (!int.TryParse(minutos?.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int valor) || valor < 1 || valor > 60)
            {
                throw new ArgumentException("La vigencia es de 1 a 60 minutos.");
            }
            return valor;
        }

        public static string CodigoCliente(string? codigo)
        {
            string limpio = codigo?.Trim() ?? "";
            return limpio.Length == 5 && limpio.All(char.IsAsciiDigit) ? limpio
                : throw new ArgumentException("El código de cliente tiene 5 dígitos.");
        }

        /// <summary>Datos de un cliente nuevo: obligatorios, cédula de 10 dígitos, correo y clave de 8 caracteres.</summary>
        public static ClienteModelo ClienteNuevo(ClienteModelo datos)
        {
            if (string.IsNullOrWhiteSpace(datos.Nombres) || string.IsNullOrWhiteSpace(datos.ApellidoPaterno)
                || string.IsNullOrWhiteSpace(datos.ApellidoMaterno) || string.IsNullOrWhiteSpace(datos.Ciudad)
                || string.IsNullOrWhiteSpace(datos.Direccion) || string.IsNullOrWhiteSpace(datos.Usuario))
            {
                throw new ArgumentException("Completa los nombres, apellidos, ciudad, dirección y usuario.");
            }
            string cedula = datos.Cedula?.Trim() ?? "";
            if (cedula.Length != 10 || !cedula.All(char.IsAsciiDigit))
            {
                throw new ArgumentException("La cédula debe tener 10 dígitos.");
            }
            if (!string.IsNullOrWhiteSpace(datos.Correo) && !FormatoCorreo.IsMatch(datos.Correo.Trim()))
            {
                throw new ArgumentException("El correo no tiene un formato válido.");
            }
            if (!string.IsNullOrWhiteSpace(datos.Telefono) && !datos.Telefono.Trim().All(c => char.IsAsciiDigit(c) || c == ' ' || c == '-'))
            {
                throw new ArgumentException("El teléfono solo puede tener números.");
            }
            if ((datos.Clave?.Length ?? 0) < 8)
            {
                throw new ArgumentException("La clave debe tener al menos 8 caracteres.");
            }
            return new ClienteModelo
            {
                Cedula = cedula,
                Nombres = datos.Nombres!.Trim(),
                ApellidoPaterno = datos.ApellidoPaterno!.Trim(),
                ApellidoMaterno = datos.ApellidoMaterno!.Trim(),
                Ciudad = datos.Ciudad!.Trim(),
                Direccion = datos.Direccion!.Trim(),
                Telefono = datos.Telefono?.Trim(),
                Correo = datos.Correo?.Trim(),
                Usuario = datos.Usuario!.Trim(),
                Clave = datos.Clave
            };
        }

        /// <summary>Datos de un comercio nuevo: nombre, RUC de 13 dígitos, dueño y cuenta receptora.</summary>
        public static EstablecimientoModelo ComercioNuevo(EstablecimientoModelo datos)
        {
            if (string.IsNullOrWhiteSpace(datos.Nombre))
            {
                throw new ArgumentException("Escribe el nombre del comercio.");
            }
            string ruc = datos.Ruc?.Trim() ?? "";
            if (ruc.Length != 13 || !ruc.All(char.IsAsciiDigit) || !ruc.EndsWith("001", StringComparison.Ordinal))
            {
                throw new ArgumentException("El RUC debe tener 13 dígitos y terminar en 001.");
            }
            if (!string.IsNullOrWhiteSpace(datos.Correo) && !FormatoCorreo.IsMatch(datos.Correo.Trim()))
            {
                throw new ArgumentException("El correo no tiene un formato válido.");
            }
            return new EstablecimientoModelo
            {
                Nombre = datos.Nombre.Trim(),
                Ruc = ruc,
                Direccion = datos.Direccion?.Trim(),
                Telefono = datos.Telefono?.Trim(),
                Correo = datos.Correo?.Trim(),
                CodigoClienteDueno = CodigoCliente(datos.CodigoClienteDueno),
                CuentaReceptora = Cuenta(datos.CuentaReceptora, "La cuenta receptora")
            };
        }

        /// <summary>Contenido leído del QR (URL de EurekaBank) o el token pegado a mano.</summary>
        public static string ContenidoQR(string? contenido)
        {
            string limpio = contenido?.Trim() ?? "";
            return limpio.Length is >= 8 and <= 500 ? limpio
                : throw new ArgumentException("Lee el código QR del comercio o pega su contenido (la URL o el token).");
        }

        public static string Referencia(string? referencia)
        {
            string limpio = referencia?.Trim() ?? "";
            return limpio.Length > 0 ? limpio : throw new ArgumentException("Escribe la referencia del pago.");
        }

        private static decimal Numero(string? texto, string mensaje)
        {
            string limpio = (texto ?? "").Trim().Replace(',', '.');
            return decimal.TryParse(limpio, NumberStyles.Number, CultureInfo.InvariantCulture, out decimal valor)
                ? valor : throw new ArgumentException(mensaje);
        }
    }
}
