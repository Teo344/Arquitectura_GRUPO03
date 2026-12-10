using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Datos.Entidades;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Nucleo.Servicios;

public sealed record SesionIniciada(TokenEmitido Token, Sesion Sesion);

/// <summary>
/// Inicio y cierre de sesión (RF-01, RF-02) de los tres roles con un solo login que recibe el tipo:
/// <list type="bullet">
///   <item>EMPLEADO: tabla usuario, clave SHA-256, rol ADMINISTRADOR o CAJERO de usuario.rol,
///         sucursal vigente y registro en logsession.</item>
///   <item>CLIENTE: tabla usuario_cliente, BCrypt; 5 claves incorrectas bloquean 5 minutos
///         (AUTH-004) y se actualiza ultimo_acceso.</item>
/// </list>
/// Un usuario inexistente responde AUTH-001 con el mismo trabajo de BCrypt, para no revelar cuáles existen.
/// </summary>
public class ServicioAutenticacion
{
    public const int IntentosMaximos = 5;
    public static readonly TimeSpan Bloqueo = TimeSpan.FromMinutes(5);

    public SesionIniciada IniciarSesion(string? tipo, string? usuario, string? clave, string? ip, string? equipo)
    {
        if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrEmpty(clave))
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        Sesion sesion = (tipo?.Trim().ToUpperInvariant()) switch
        {
            "EMPLEADO" or "CAJERO" or "ADMINISTRADOR" => Empleado(usuario.Trim(), clave, ip, equipo),
            "CLIENTE" => Cliente(usuario.Trim(), clave),
            _ => throw new ExcepcionServicio(CodigoError.Data001)
        };
        return new SesionIniciada(GestorToken.Instancia.Generar(sesion), sesion);
    }

    public void CerrarSesion(string? token)
    {
        Sesion sesion = GestorToken.Instancia.Invalidar(token);
        if (sesion.LogId > 0)
        {
            RegistroSesion.RegistrarSalida(sesion.LogId, Reloj.Ahora);
        }
    }

    private static Sesion Empleado(string usuario, string clave, string? ip, string? equipo)
    {
        return Transacciones.Consultar(ctx =>
        {
            string hash = UtilHash.Sha256(clave);
            Usuario? cuenta = ctx.Usuario.AsNoTracking().Include(u => u.ChrEmplcodigoNavigation)
                .FirstOrDefault(u => u.VchEmplusuario == usuario && u.VchEmplclave == hash)
                ?? throw new ExcepcionServicio(CodigoError.Auth001);
            var asignacion = ctx.Asignado.AsNoTracking()
                .Where(a => a.ChrEmplcodigo == cuenta.ChrEmplcodigo && a.DttAsigfechabaja == null)
                .OrderByDescending(a => a.DttAsigfechaalta)
                .Select(a => new { a.ChrSucucodigo, a.ChrSucucodigoNavigation.VchSucunombre })
                .FirstOrDefault();
            if (cuenta.VchEmplestado != Estados.Activo || asignacion == null)
            {
                throw new ExcepcionServicio(CodigoError.Auth002);
            }
            Empleado e = cuenta.ChrEmplcodigoNavigation;
            int logId = RegistroSesion.RegistrarIngreso(ctx, cuenta.ChrEmplcodigo, ip, equipo);
            Rol rol = cuenta.Rol == nameof(Rol.ADMINISTRADOR) ? Rol.ADMINISTRADOR : Rol.CAJERO;
            return new Sesion(cuenta.ChrEmplcodigo, cuenta.VchEmplusuario,
                $"{e.VchEmplnombre} {e.VchEmplpaterno} {e.VchEmplmaterno}", asignacion.ChrSucucodigo,
                asignacion.VchSucunombre, logId, rol, null);
        });
    }

    private static Sesion Cliente(string usuario, string clave)
    {
        return Transacciones.Consultar(ctx =>
        {
            UsuarioCliente? cuenta = ctx.UsuarioCliente.Include(u => u.CodigoClienteNavigation)
                .FirstOrDefault(u => u.Username == usuario);
            DateTime ahora = Reloj.Ahora;
            if (cuenta != null && cuenta.BloqueadoHasta > ahora)
            {
                throw new ExcepcionServicio(CodigoError.Auth004);
            }
            if (!UtilHash.BCryptVerificar(clave, cuenta?.PasswordHash))
            {
                if (cuenta != null)
                {
                    cuenta.IntentosFallidos++;
                    if (cuenta.IntentosFallidos >= IntentosMaximos)
                    {
                        cuenta.IntentosFallidos = 0;
                        cuenta.BloqueadoHasta = ahora.Add(Bloqueo);
                    }
                    ctx.SaveChanges();
                }
                throw new ExcepcionServicio(CodigoError.Auth001);
            }
            if (!cuenta!.Activo)
            {
                throw new ExcepcionServicio(CodigoError.Auth002);
            }
            cuenta.IntentosFallidos = 0;
            cuenta.BloqueadoHasta = null;
            cuenta.UltimoAcceso = ahora;
            ctx.SaveChanges();
            return new Sesion(Sesion.EmpleadoInternet, cuenta.Username,
                EurekaBankContext.NombreCompleto(cuenta.CodigoClienteNavigation), null, null, 0, Rol.CLIENTE,
                cuenta.CodigoCliente);
        });
    }
}

public sealed record MisCuentas(List<CuentaDto> Cuentas, List<TotalMonedaDto> Totales);

/// <summary>
/// Consultas de cuentas (RF-03, RF-04, RF-08). Todos los roles consultan; un cliente solo sus
/// cuentas (una ajena responde CTA-001, igual que una inexistente).
/// </summary>
public class ServicioCuenta
{
    public CuentaDto ConsultarCuenta(Sesion? sesion, string? cuenta)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CAJERO, Rol.CLIENTE);
        string codigo = Validacion.Cuenta(cuenta);
        return Transacciones.Consultar(ctx =>
        {
            Cuenta c = ctx.CuentasConDetalle().FirstOrDefault(x => x.ChrCuencodigo == codigo)
                ?? throw new ExcepcionServicio(CodigoError.Cta001);
            ServicioAutorizacion.ExigirPropio(s, c.ChrCliecodigo);
            return EurekaBankContext.ADto(c);
        });
    }

    /// <summary>Una cuenta sin movimientos devuelve una lista vacía.</summary>
    public List<MovimientoDto> ConsultarMovimientos(Sesion? sesion, string? cuenta)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CAJERO, Rol.CLIENTE);
        string codigo = Validacion.Cuenta(cuenta);
        return Transacciones.Consultar(ctx =>
        {
            string dueno = ctx.Cuenta.Where(c => c.ChrCuencodigo == codigo).Select(c => c.ChrCliecodigo).FirstOrDefault()
                ?? throw new ExcepcionServicio(CodigoError.Cta001);
            ServicioAutorizacion.ExigirPropio(s, dueno);
            return ctx.Movimiento.AsNoTracking()
                .Where(m => m.ChrCuencodigo == codigo)
                .OrderBy(m => m.IntMovinumero)
                .Select(m => new MovimientoDto
                {
                    Numero = m.IntMovinumero,
                    Fecha = m.DttMovifecha.ToString("yyyy-MM-dd"),
                    Tipo = m.ChrTipocodigoNavigation.VchTipodescripcion,
                    Accion = m.ChrTipocodigoNavigation.VchTipoaccion,
                    Importe = m.DecMoviimporte,
                    CuentaReferencia = m.ChrCuenreferencia
                })
                .ToList();
        });
    }

    /// <summary>RF-08 (cliente): todas sus cuentas y el total por moneda ISO de las activas.</summary>
    public MisCuentas ListarMisCuentas(Sesion? sesion)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.CLIENTE);
        return Transacciones.Consultar(ctx =>
        {
            List<Cuenta> cuentas = ctx.CuentasConDetalle().Where(c => c.ChrCliecodigo == s.CodigoCliente)
                .OrderBy(c => c.ChrCuencodigo).ToList();
            List<TotalMonedaDto> totales = cuentas.Where(c => c.VchCuenestado == Estados.Activo)
                .GroupBy(c => Monedas.Iso(c.ChrMonecodigo))
                .OrderBy(g => g.Key)
                .Select(g => new TotalMonedaDto { Moneda = g.Key, Total = g.Sum(c => c.DecCuensaldo) })
                .ToList();
            return new MisCuentas(cuentas.Select(EurekaBankContext.ADto).ToList(), totales);
        });
    }
}

public sealed record ResultadoTransaccion(decimal NuevoSaldo, int NumeroMovimiento, int? NumeroMovimientoDestino);

/// <summary>
/// Depósito (RF-05) y retiro (RF-06), solo el CAJERO; transferencia (RF-07), el CAJERO o el
/// CLIENTE desde una cuenta propia. Cada una es una transacción con las cuentas bloqueadas.
/// </summary>
public class ServicioTransaccion
{
    public ResultadoTransaccion Depositar(Sesion? sesion, string? cuenta, decimal? importe)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.CAJERO);
        string codigo = Validacion.Cuenta(cuenta);
        decimal monto = Validacion.Importe(importe);
        return Transacciones.EnTransaccion(ctx =>
        {
            Cuenta actual = Activa(ctx.BloquearCuenta(codigo));
            decimal nuevoSaldo = actual.DecCuensaldo + monto;
            Validacion.SaldoMaximo(nuevoSaldo);
            int numero = ctx.RegistrarMovimiento(actual, nuevoSaldo, s, TipoMovimiento.Deposito, monto, null);
            return new ResultadoTransaccion(nuevoSaldo, numero, null);
        });
    }

    public ResultadoTransaccion Retirar(Sesion? sesion, string? cuenta, decimal? importe)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.CAJERO);
        string codigo = Validacion.Cuenta(cuenta);
        decimal monto = Validacion.Importe(importe);
        return Transacciones.EnTransaccion(ctx =>
        {
            Cuenta actual = Activa(ctx.BloquearCuenta(codigo));
            decimal nuevoSaldo = Restar(actual.DecCuensaldo, monto);
            int numero = ctx.RegistrarMovimiento(actual, nuevoSaldo, s, TipoMovimiento.Retiro, monto, null);
            return new ResultadoTransaccion(nuevoSaldo, numero, null);
        });
    }

    public ResultadoTransaccion Transferir(Sesion? sesion, string? cuentaOrigen, string? cuentaDestino, decimal? importe)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        string origen = Validacion.Cuenta(cuentaOrigen);
        string destino = Validacion.Cuenta(cuentaDestino);
        if (origen == destino)
        {
            throw new ExcepcionServicio(CodigoError.Mov003);
        }
        decimal monto = Validacion.Importe(importe);
        return Transacciones.EnTransaccion(ctx =>
        {
            (Cuenta cuentaO, Cuenta cuentaD) = ctx.BloquearEnOrden(origen, destino);
            ServicioAutorizacion.ExigirPropio(s, cuentaO.ChrCliecodigo);
            Activa(cuentaO);
            Activa(cuentaD);
            if (cuentaO.ChrMonecodigo != cuentaD.ChrMonecodigo)
            {
                throw new ExcepcionServicio(CodigoError.Mov004);
            }
            decimal saldoOrigen = Restar(cuentaO.DecCuensaldo, monto);
            decimal saldoDestino = cuentaD.DecCuensaldo + monto;
            Validacion.SaldoMaximo(saldoDestino);
            int numeroOrigen = ctx.RegistrarMovimiento(cuentaO, saldoOrigen, s, TipoMovimiento.TransferenciaSalida, monto, destino);
            int numeroDestino = ctx.RegistrarMovimiento(cuentaD, saldoDestino, s, TipoMovimiento.TransferenciaIngreso, monto, origen);
            return new ResultadoTransaccion(saldoOrigen, numeroOrigen, numeroDestino);
        });
    }

    internal static Cuenta Activa(Cuenta cuenta) =>
        cuenta.VchCuenestado == Estados.Activo ? cuenta : throw new ExcepcionServicio(CodigoError.Cta002);

    internal static decimal Restar(decimal saldo, decimal importe) =>
        saldo < importe ? throw new ExcepcionServicio(CodigoError.Mov002) : saldo - importe;
}
