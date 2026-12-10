using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Mis cuentas, saldos y totales por moneda (RF-08) y sus saldos en otra moneda (RF-10). Solo Cliente.</summary>
public sealed class MisCuentasControlador : ControladorBase
{
    private readonly MisCuentasVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public MisCuentasControlador(MisCuentasVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public Task CargarAsync() =>
        EjecutarAsync(vista, () => servicio.ListarMisCuentasAsync(sesion.Token), vista.MostrarCuentas);

    public async Task ConvertirSaldosAsync(string? monedaDestino)
    {
        string moneda = "";
        if (Validar(vista, () => moneda = Validaciones.Moneda(monedaDestino, "La moneda de destino")))
        {
            await EjecutarAsync(vista, () => servicio.ConvertirSaldosAsync(sesion.Token, moneda), vista.MostrarSaldosConvertidos);
        }
    }
}
