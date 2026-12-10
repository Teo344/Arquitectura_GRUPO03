using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Registrar un cliente y su usuario de banca en línea (RF-14) y consultar clientes (RF-15). Solo
/// Administrador. La clave viaja una sola vez al registrar; el servidor la guarda con BCrypt y nunca la devuelve.
/// </summary>
public sealed class ClienteControlador : ControladorBase
{
    private readonly ClientesVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public ClienteControlador(ClientesVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public Task ListarAsync(string? filtro) =>
        EjecutarAsync(vista, () => servicio.ListarClientesAsync(sesion.Token, filtro?.Trim() ?? ""), vista.MostrarClientes);

    public async Task ConsultarAsync(string? codigo)
    {
        string limpio = "";
        if (Validar(vista, () => limpio = Validaciones.CodigoCliente(codigo)))
        {
            await EjecutarAsync(vista, () => servicio.ConsultarClienteAsync(sesion.Token, limpio), vista.MostrarDetalle);
        }
    }

    /// <summary>Valida el formulario (mismas reglas que CLI-001) y pide la confirmación.</summary>
    public void Preparar(ClienteDto datos, string? confirmacionClave)
    {
        Validar(vista, () =>
        {
            ClienteDto limpio = Limpiar(datos);
            if (limpio.Clave != confirmacionClave)
            {
                throw new ArgumentException("Las contraseñas no coinciden.");
            }
            vista.PedirConfirmacion(limpio);
        });
    }

    public Task RegistrarAsync(ClienteDto datos) =>
        EjecutarAsync(vista, () => servicio.RegistrarClienteAsync(sesion.Token, datos), vista.MostrarRegistrado);

    private static ClienteDto Limpiar(ClienteDto d)
    {
        ClienteDto c = new()
        {
            Cedula = d.Cedula?.Trim() ?? "",
            Nombres = Validaciones.Texto(d.Nombres, 30, "los nombres"),
            ApellidoPaterno = Validaciones.Texto(d.ApellidoPaterno, 25, "el apellido paterno"),
            ApellidoMaterno = Validaciones.Texto(d.ApellidoMaterno, 25, "el apellido materno"),
            Ciudad = Validaciones.Texto(d.Ciudad, 30, "la ciudad"),
            Direccion = Validaciones.Texto(d.Direccion, 50, "la dirección"),
            Telefono = d.Telefono?.Trim() is { Length: > 0 } t ? t : null,
            Correo = d.Correo?.Trim() is { Length: > 0 } m ? m : null,
            Usuario = d.Usuario?.Trim() ?? "",
            Clave = d.Clave ?? ""
        };
        if (!Validaciones.EsCedula(c.Cedula))
        {
            throw new ArgumentException("La cédula no es válida: 10 dígitos con dígito verificador (módulo 10).");
        }
        if (c.Telefono != null && !Validaciones.EsTelefono(c.Telefono))
        {
            throw new ArgumentException("El teléfono debe empezar con 0: fijo de 7 a 9 dígitos o celular de 10 (09…).");
        }
        if (c.Correo != null && !Validaciones.EsCorreo(c.Correo))
        {
            throw new ArgumentException("El correo no tiene un formato válido.");
        }
        if (!Validaciones.EsUsuario(c.Usuario))
        {
            throw new ArgumentException("El usuario debe tener de 4 a 30 caracteres: letras, números, punto o guion bajo.");
        }
        if (c.Clave.Length < 8 || c.Clave.Length > 72)
        {
            throw new ArgumentException("La contraseña debe tener de 8 a 72 caracteres.");
        }
        return c;
    }
}
