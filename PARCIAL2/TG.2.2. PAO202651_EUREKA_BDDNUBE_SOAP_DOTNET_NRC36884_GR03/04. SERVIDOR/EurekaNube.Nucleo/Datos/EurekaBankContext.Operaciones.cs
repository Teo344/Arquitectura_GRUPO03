using EurekaNube.Nucleo.Datos.Entidades;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Nucleo.Datos;

/// <summary>
/// Operaciones de datos que usan varios servicios. Va en un archivo aparte (clase partial) para que
/// Scaffold-DbContext pueda volver a generar EurekaBankContext.cs sin perder nada.
/// </summary>
public partial class EurekaBankContext
{
    /// <summary>
    /// Bloquea la fila de la cuenta hasta el fin de la transacción (UPDLOCK + ROWLOCK, el
    /// equivalente de SELECT … FOR UPDATE). CTA-001 si no existe.
    /// </summary>
    public Cuenta BloquearCuenta(string codigo)
    {
        return Cuenta.FromSqlInterpolated($"SELECT * FROM cuenta WITH (UPDLOCK, ROWLOCK) WHERE chr_cuencodigo = {codigo}")
            .AsTracking()
            .SingleOrDefault() ?? throw new ExcepcionServicio(CodigoError.Cta001);
    }

    /// <summary>Bloquea dos cuentas siempre en el mismo orden (por código) para evitar interbloqueos.</summary>
    public (Cuenta primera, Cuenta segunda) BloquearEnOrden(string codigoA, string codigoB)
    {
        bool aPrimero = string.CompareOrdinal(codigoA, codigoB) < 0;
        Cuenta uno = BloquearCuenta(aPrimero ? codigoA : codigoB);
        Cuenta dos = BloquearCuenta(aPrimero ? codigoB : codigoA);
        return aPrimero ? (uno, dos) : (dos, uno);
    }

    /// <summary>
    /// Registra un movimiento: sube el contador de la cuenta, fija el nuevo saldo e inserta la fila
    /// en movimiento con el empleado de la sesión. Devuelve el número del movimiento.
    /// </summary>
    public int RegistrarMovimiento(Cuenta cuenta, decimal nuevoSaldo, Sesion sesion, string tipo, decimal importe,
        string? cuentaReferencia)
    {
        int numero = cuenta.IntCuencontmov + 1;
        cuenta.IntCuencontmov = numero;
        cuenta.DecCuensaldo = nuevoSaldo;
        Movimiento.Add(new Movimiento
        {
            ChrCuencodigo = cuenta.ChrCuencodigo,
            IntMovinumero = numero,
            DttMovifecha = DateOnly.FromDateTime(Reloj.Ahora),
            ChrEmplcodigo = sesion.CodigoEmpleado,
            ChrTipocodigo = tipo,
            DecMoviimporte = importe,
            ChrCuenreferencia = cuentaReferencia
        });
        return numero;
    }

    /// <summary>Cuentas con su titular, moneda y sucursal, listas para convertirlas en DTO.</summary>
    public IQueryable<Cuenta> CuentasConDetalle() => Cuenta.AsNoTracking()
        .Include(c => c.ChrCliecodigoNavigation)
        .Include(c => c.ChrMonecodigoNavigation)
        .Include(c => c.ChrSucucodigoNavigation);

    public static CuentaDto ADto(Cuenta c) => new()
    {
        Codigo = c.ChrCuencodigo,
        Titular = NombreCompleto(c.ChrCliecodigoNavigation),
        Moneda = c.ChrMonecodigoNavigation?.VchMonedescripcion ?? Monedas.Iso(c.ChrMonecodigo),
        Saldo = c.DecCuensaldo,
        Estado = c.VchCuenestado,
        Sucursal = c.ChrSucucodigoNavigation?.VchSucunombre ?? c.ChrSucucodigo,
        FechaCreacion = Formato.Fecha(c.DttCuenfechacreacion)
    };

    public static string NombreCompleto(Cliente? cliente) => cliente == null
        ? ""
        : $"{cliente.VchClienombre} {cliente.VchCliepaterno} {cliente.VchCliematerno}".Trim();
}
