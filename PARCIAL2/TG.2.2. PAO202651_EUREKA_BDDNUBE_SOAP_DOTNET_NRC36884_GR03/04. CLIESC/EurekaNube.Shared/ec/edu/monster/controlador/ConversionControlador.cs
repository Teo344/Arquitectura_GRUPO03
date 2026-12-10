using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Conversión de un importe entre monedas (RF-09). La tasa la consulta el servidor en Frankfurter, con
/// caché de 30 minutos; si el servicio cae, usa la tasa anterior y lo avisa en "advertencia".
/// </summary>
public sealed class ConversionControlador : ControladorBase
{
    private readonly ConversionVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public ConversionControlador(ConversionVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public async Task ConvertirAsync(string? textoImporte, string? origen, string? destino)
    {
        decimal importe = 0;
        string monedaOrigen = "", monedaDestino = "";
        if (Validar(vista, () =>
            {
                importe = Validaciones.Importe(textoImporte);
                monedaOrigen = Validaciones.Moneda(origen, "La moneda de origen");
                monedaDestino = Validaciones.Moneda(destino, "La moneda de destino");
            }))
        {
            await EjecutarAsync(vista, () => servicio.ConvertirAsync(sesion.Token, importe, monedaOrigen, monedaDestino),
                vista.MostrarConversion);
        }
    }
}
