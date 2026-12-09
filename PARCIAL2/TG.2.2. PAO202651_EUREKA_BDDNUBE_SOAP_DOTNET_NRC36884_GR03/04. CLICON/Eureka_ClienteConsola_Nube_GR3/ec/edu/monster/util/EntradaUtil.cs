using System.Globalization;
using System.Text;

namespace ec.edu.monster.util;

/// <summary>Lectura de datos por consola con validación de formato y reintento (como en TG.1.2).</summary>
public static class EntradaUtil
{
    public static string LeerTextoNoVacio(string mensaje)
    {
        while (true)
        {
            Console.Write(mensaje);
            string texto = LeerLinea().Trim();
            if (texto.Length > 0)
            {
                return texto;
            }
            Console.Error.WriteLine("Entrada invalida. El valor no puede quedar vacio.");
        }
    }

    /// <summary>Texto que puede quedar vacío (Enter): devuelve "".</summary>
    public static string LeerTextoOpcional(string mensaje)
    {
        Console.Write(mensaje);
        return LeerLinea().Trim();
    }

    public static int LeerEntero(string mensaje)
    {
        while (true)
        {
            Console.Write(mensaje);
            if (int.TryParse(LeerLinea().Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out int valor))
            {
                return valor;
            }
            Console.Error.WriteLine("Entrada invalida. Debe ingresar un numero entero.");
        }
    }

    /// <summary>Entero opcional: Enter devuelve el valor por defecto.</summary>
    public static int LeerEnteroOpcional(string mensaje, int porDefecto)
    {
        while (true)
        {
            Console.Write(mensaje);
            string texto = LeerLinea().Trim();
            if (texto.Length == 0)
            {
                return porDefecto;
            }
            if (int.TryParse(texto, NumberStyles.Integer, CultureInfo.InvariantCulture, out int valor))
            {
                return valor;
            }
            Console.Error.WriteLine("Entrada invalida. Debe ingresar un numero entero.");
        }
    }

    /// <summary>Número decimal; acepta coma o punto: 150.50, -0,1807.</summary>
    public static decimal LeerImporte(string mensaje)
    {
        while (true)
        {
            Console.Write(mensaje);
            if (decimal.TryParse(LeerLinea().Trim().Replace(',', '.'), NumberStyles.Number, CultureInfo.InvariantCulture, out decimal valor))
            {
                return valor;
            }
            Console.Error.WriteLine("Entrada invalida. Debe ingresar un numero, por ejemplo 150.50");
        }
    }

    public static string LeerClave(string mensaje)
    {
        while (true)
        {
            Console.Write(mensaje);
            string clave = Console.IsInputRedirected ? LeerLinea() : LeerOculto();
            if (clave.Length > 0)
            {
                return clave;
            }
            Console.Error.WriteLine("Entrada invalida. La clave no puede quedar vacia.");
        }
    }

    public static bool LeerConfirmacion(string mensaje)
    {
        while (true)
        {
            Console.Write(mensaje + " (S/N): ");
            string valor = LeerLinea().Trim();
            if (valor.Equals("S", StringComparison.OrdinalIgnoreCase))
            {
                return true;
            }
            if (valor.Equals("N", StringComparison.OrdinalIgnoreCase))
            {
                return false;
            }
            Console.Error.WriteLine("Entrada invalida. Responda S o N.");
        }
    }

    private static string LeerOculto()
    {
        var clave = new StringBuilder();
        while (true)
        {
            ConsoleKeyInfo tecla = Console.ReadKey(true);
            if (tecla.Key == ConsoleKey.Enter)
            {
                Console.WriteLine();
                return clave.ToString();
            }
            if (tecla.Key == ConsoleKey.Backspace)
            {
                if (clave.Length > 0)
                {
                    clave.Length--;
                }
            }
            else if (!char.IsControl(tecla.KeyChar))
            {
                clave.Append(tecla.KeyChar);
            }
        }
    }

    // El fin de la entrada se propaga hasta Main para no seguir leyendo
    private static string LeerLinea() => Console.ReadLine() ?? throw new EndOfStreamException("Fin de la entrada.");
}
