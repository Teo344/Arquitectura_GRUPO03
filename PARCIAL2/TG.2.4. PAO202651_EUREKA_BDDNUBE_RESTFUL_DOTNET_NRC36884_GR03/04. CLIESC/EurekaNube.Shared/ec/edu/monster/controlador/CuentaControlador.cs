using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Consulta de cuenta (RF-03) y de movimientos (RF-04). El cliente solo puede ver las suyas: el servidor
/// responde CTA-001 para una ajena; la vista además le ofrece la lista de sus cuentas.
/// </summary>
public sealed class CuentaControlador : ControladorBase
{
    private readonly CuentaVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public CuentaControlador(CuentaVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public async Task CargarCuentasPropiasAsync()
    {
        if (sesion.EsCliente)
        {
            await EjecutarAsync(vista, () => servicio.ListarMisCuentasAsync(sesion.Token), r => vista.MostrarCuentasPropias(r.Cuentas));
        }
    }

    public async Task ConsultarCuentaAsync(string? cuenta)
    {
        string codigo = "";
        if (Validar(vista, () => codigo = Validaciones.Cuenta(cuenta)))
        {
            await EjecutarAsync(vista, () => servicio.ConsultarCuentaAsync(sesion.Token, codigo), vista.MostrarCuenta);
        }
    }

    public async Task ConsultarMovimientosAsync(string? cuenta)
    {
        string codigo = "";
        if (Validar(vista, () => codigo = Validaciones.Cuenta(cuenta)))
        {
            await EjecutarAsync(vista, () => servicio.ConsultarMovimientosAsync(sesion.Token, codigo),
                lista => vista.MostrarMovimientos(codigo, lista));
        }
    }
}
