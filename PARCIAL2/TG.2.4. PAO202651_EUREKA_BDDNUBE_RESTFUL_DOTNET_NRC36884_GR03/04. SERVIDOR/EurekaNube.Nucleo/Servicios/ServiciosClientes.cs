using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Datos.Entidades;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using Microsoft.EntityFrameworkCore;

namespace EurekaNube.Nucleo.Servicios;

/// <summary>
/// Registro y consulta de clientes (RF-14, RF-15), solo el ADMINISTRADOR. Un cliente nuevo se
/// registra sin cuentas, con su usuario de banca en línea (clave BCrypt, nunca vuelve).
/// </summary>
public class ServicioCliente
{
    public const int ClaveMinima = 8;

    public ClienteDto RegistrarCliente(Sesion? sesion, ClienteDto? cliente)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR);
        if (cliente == null)
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        string nombres = Validacion.Texto(cliente.Nombres, 30).ToUpperInvariant();
        string paterno = Validacion.Texto(cliente.ApellidoPaterno, 25).ToUpperInvariant();
        string materno = Validacion.Texto(cliente.ApellidoMaterno, 25).ToUpperInvariant();
        string ciudad = Validacion.Texto(cliente.Ciudad, 30);
        string direccion = Validacion.Texto(cliente.Direccion, 50);
        string cedula = cliente.Cedula?.Trim() ?? "";
        string? telefono = Validacion.TextoOpcional(cliente.Telefono, 20);
        string? correo = Validacion.TextoOpcional(cliente.Correo, 50);
        if (!Validacion.EsCedula(cedula) || (telefono != null && !Validacion.EsTelefono(telefono))
            || (correo != null && !Validacion.EsCorreo(correo)))
        {
            throw new ExcepcionServicio(CodigoError.Cli001);
        }
        string usuario = cliente.Usuario?.Trim() ?? "";
        if (!Validacion.EsUsuario(usuario) || cliente.Clave == null || cliente.Clave.Length < ClaveMinima)
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        string hash = UtilHash.BCryptHash(cliente.Clave);

        return Transacciones.EnTransaccion(ctx =>
        {
            if (ctx.Cliente.Any(c => c.ChrCliedni == cedula) || ctx.UsuarioCliente.Any(u => u.Username == usuario))
            {
                throw new ExcepcionServicio(CodigoError.Cli002);
            }
            // El último código se lee con UPDLOCK + HOLDLOCK: dos registros simultáneos no toman el mismo
            string? ultimo = ctx.Database
                .SqlQuery<string>($"SELECT MAX(chr_cliecodigo) AS Value FROM cliente WITH (UPDLOCK, HOLDLOCK)")
                .AsEnumerable().FirstOrDefault();
            string codigo = ((ultimo == null ? 0 : int.Parse(ultimo)) + 1).ToString("D5");
            var nuevo = new Cliente
            {
                ChrCliecodigo = codigo, VchClienombre = nombres, VchCliepaterno = paterno, VchCliematerno = materno,
                ChrCliedni = cedula, VchClieciudad = ciudad, VchCliedireccion = direccion,
                VchClietelefono = telefono, VchClieemail = correo
            };
            ctx.Cliente.Add(nuevo);
            ctx.UsuarioCliente.Add(new UsuarioCliente
            {
                CodigoCliente = codigo, Username = usuario, PasswordHash = hash, Activo = true, FechaRegistro = Reloj.Ahora
            });
            ClienteDto dto = ADto(nuevo, usuario, true);
            dto.Cuentas = new List<CuentaDto>();
            return dto;
        });
    }

    /// <summary>Lista de clientes sin cuentas; filtro opcional por código, cédula, nombre o apellido.</summary>
    public List<ClienteDto> ListarClientes(Sesion? sesion, string? filtro)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR);
        string texto = filtro?.Trim() ?? "";
        return Transacciones.Consultar(ctx =>
        {
            IQueryable<Cliente> consulta = ctx.Cliente.AsNoTracking();
            if (texto.Length > 0)
            {
                consulta = consulta.Where(c => c.ChrCliecodigo.Contains(texto) || c.ChrCliedni.Contains(texto)
                    || c.VchClienombre.Contains(texto) || c.VchCliepaterno.Contains(texto) || c.VchCliematerno.Contains(texto));
            }
            var filas = consulta.OrderBy(c => c.ChrCliecodigo)
                .Select(c => new { Cliente = c, Usuario = c.UsuarioCliente })
                .ToList();
            return filas.Select(f => ADto(f.Cliente, f.Usuario?.Username, f.Usuario?.Activo)).ToList();
        });
    }

    /// <summary>Detalle de un cliente con todas sus cuentas. Uno inexistente responde CTA-001.</summary>
    public ClienteDto ConsultarCliente(Sesion? sesion, string? codigo)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR);
        string clave = Validacion.CodigoCliente(codigo);
        return Transacciones.Consultar(ctx =>
        {
            Cliente c = ctx.Cliente.AsNoTracking().Include(x => x.UsuarioCliente).FirstOrDefault(x => x.ChrCliecodigo == clave)
                ?? throw new ExcepcionServicio(CodigoError.Cta001);
            ClienteDto dto = ADto(c, c.UsuarioCliente?.Username, c.UsuarioCliente?.Activo);
            dto.Cuentas = ctx.CuentasConDetalle().Where(x => x.ChrCliecodigo == clave).OrderBy(x => x.ChrCuencodigo)
                .AsEnumerable().Select(EurekaBankContext.ADto).ToList();
            return dto;
        });
    }

    private static ClienteDto ADto(Cliente c, string? usuario, bool? activo) => new()
    {
        Codigo = c.ChrCliecodigo, Cedula = c.ChrCliedni, Nombres = c.VchClienombre, ApellidoPaterno = c.VchCliepaterno,
        ApellidoMaterno = c.VchCliematerno, Ciudad = c.VchClieciudad, Direccion = c.VchCliedireccion,
        Telefono = c.VchClietelefono, Correo = c.VchClieemail, Usuario = usuario,
        Estado = activo == null ? "SIN_USUARIO" : activo.Value ? Estados.Activo : Estados.Inactivo
    };
}

/// <summary>
/// Comercios (RF-16): el ADMINISTRADOR los registra, activa o desactiva y ve todos; un CLIENTE ve
/// solo los comercios de los que es dueño.
/// </summary>
public class ServicioComercio
{
    public List<EstablecimientoDto> ListarEstablecimientos(Sesion? sesion)
    {
        Sesion s = ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR, Rol.CLIENTE);
        return Transacciones.Consultar(ctx =>
        {
            IQueryable<Establecimientos> consulta = ctx.Establecimientos.AsNoTracking().Include(e => e.CuentaReceptoraNavigation);
            if (s.Rol == Rol.CLIENTE)
            {
                consulta = consulta.Where(e => e.CodigoClienteDueno == s.CodigoCliente);
            }
            return consulta.OrderBy(e => e.IdEstablecimiento).AsEnumerable().Select(ADto).ToList();
        });
    }

    /// <summary>
    /// La cuenta receptora debe existir, estar activa, ser del dueño y no estar usada por otro
    /// comercio. El RUC (13 dígitos, termina en 001) no se puede repetir.
    /// </summary>
    public EstablecimientoDto RegistrarEstablecimiento(Sesion? sesion, EstablecimientoDto? datos)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR);
        if (datos == null)
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        string nombre = Validacion.Texto(datos.Nombre, 120);
        string ruc = datos.Ruc?.Trim() ?? "";
        string dueno = Validacion.CodigoCliente(datos.CodigoClienteDueno);
        string cuenta = Validacion.Cuenta(datos.CuentaReceptora);
        string? correo = Validacion.TextoOpcional(datos.Correo, 120);
        if (!Validacion.EsRuc(ruc) || (correo != null && !Validacion.EsCorreo(correo)))
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        return Transacciones.EnTransaccion(ctx =>
        {
            Cuenta receptora = ctx.Cuenta.FirstOrDefault(c => c.ChrCuencodigo == cuenta && c.ChrCliecodigo == dueno)
                ?? throw new ExcepcionServicio(CodigoError.Cta001);
            ServicioTransaccion.Activa(receptora);
            if (ctx.Establecimientos.Any(e => e.Ruc == ruc || e.CuentaReceptora == cuenta))
            {
                throw new ExcepcionServicio(CodigoError.Data001);
            }
            var nuevo = new Establecimientos
            {
                Nombre = nombre, Ruc = ruc, Direccion = Validacion.TextoOpcional(datos.Direccion, 200),
                Telefono = Validacion.TextoOpcional(datos.Telefono, 20), Correo = correo, CodigoClienteDueno = dueno,
                CuentaReceptora = cuenta, Estado = Estados.Activo, FechaRegistro = Reloj.Ahora
            };
            ctx.Establecimientos.Add(nuevo);
            ctx.SaveChanges();
            nuevo.CuentaReceptoraNavigation = receptora;
            return ADto(nuevo);
        });
    }

    /// <summary>estado: ACTIVO o INACTIVO. Un comercio inexistente responde CTA-001.</summary>
    public EstablecimientoDto CambiarEstadoEstablecimiento(Sesion? sesion, long? id, string? estado)
    {
        ServicioAutorizacion.Exigir(sesion, Rol.ADMINISTRADOR);
        string nuevoEstado = estado?.Trim().ToUpperInvariant() ?? "";
        if (id == null || (nuevoEstado != Estados.Activo && nuevoEstado != Estados.Inactivo))
        {
            throw new ExcepcionServicio(CodigoError.Data001);
        }
        return Transacciones.EnTransaccion(ctx =>
        {
            Establecimientos e = ctx.Establecimientos.Include(x => x.CuentaReceptoraNavigation)
                .FirstOrDefault(x => x.IdEstablecimiento == id) ?? throw new ExcepcionServicio(CodigoError.Cta001);
            e.Estado = nuevoEstado;
            return ADto(e);
        });
    }

    internal static EstablecimientoDto ADto(Establecimientos e) => new()
    {
        Id = e.IdEstablecimiento, Nombre = e.Nombre, Ruc = e.Ruc, Direccion = e.Direccion, Telefono = e.Telefono,
        Correo = e.Correo, CodigoClienteDueno = e.CodigoClienteDueno, CuentaReceptora = e.CuentaReceptora,
        Moneda = e.CuentaReceptoraNavigation == null ? null : Monedas.Iso(e.CuentaReceptoraNavigation.ChrMonecodigo),
        Estado = e.Estado
    };
}
