using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Administrar comercios (RF-16): listar, registrar y activar o desactivar. Registrar y cambiar el estado
/// son del Administrador; el cliente dueño solo ve los suyos (el servidor filtra la lista).
/// </summary>
public sealed class ComercioControlador : ControladorBase
{
    private readonly ComerciosVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public ComercioControlador(ComerciosVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public Task ListarAsync() =>
        EjecutarAsync(vista, () => servicio.ListarEstablecimientosAsync(sesion.Token), vista.MostrarComercios);

    public void Preparar(EstablecimientoDto datos)
    {
        Validar(vista, () =>
        {
            EstablecimientoDto e = new()
            {
                Nombre = Validaciones.Texto(datos.Nombre, 120, "el nombre del comercio"),
                Ruc = datos.Ruc?.Trim() ?? "",
                Direccion = Validaciones.TextoOpcional(datos.Direccion, 200, "la dirección"),
                Telefono = datos.Telefono?.Trim() is { Length: > 0 } t ? t : null,
                Correo = datos.Correo?.Trim() is { Length: > 0 } m ? m : null,
                CodigoClienteDueno = Validaciones.CodigoCliente(datos.CodigoClienteDueno),
                CuentaReceptora = Validaciones.Cuenta(datos.CuentaReceptora, "La cuenta receptora")
            };
            if (!Validaciones.EsRuc(e.Ruc))
            {
                throw new ArgumentException("El RUC debe tener 13 dígitos y terminar en 001.");
            }
            if (e.Telefono != null && !Validaciones.EsTelefono(e.Telefono))
            {
                throw new ArgumentException("El teléfono debe empezar con 0: fijo de 7 a 9 dígitos o celular de 10 (09…).");
            }
            if (e.Correo != null && !Validaciones.EsCorreo(e.Correo))
            {
                throw new ArgumentException("El correo no tiene un formato válido.");
            }
            vista.PedirConfirmacion(e);
        });
    }

    public Task RegistrarAsync(EstablecimientoDto datos) =>
        EjecutarAsync(vista, () => servicio.RegistrarEstablecimientoAsync(sesion.Token, datos), vista.MostrarRegistrado);

    public Task CambiarEstadoAsync(EstablecimientoDto comercio)
    {
        string nuevo = comercio.Estado == "ACTIVO" ? "INACTIVO" : "ACTIVO";
        return EjecutarAsync(vista, () => servicio.CambiarEstadoEstablecimientoAsync(sesion.Token, comercio.Id, nuevo),
            vista.MostrarActualizado);
    }
}
