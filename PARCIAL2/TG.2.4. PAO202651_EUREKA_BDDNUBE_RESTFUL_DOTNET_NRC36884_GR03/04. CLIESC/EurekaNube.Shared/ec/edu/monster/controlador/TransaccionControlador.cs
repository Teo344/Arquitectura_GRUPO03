using ec.edu.monster.modelo;
using ec.edu.monster.servicio;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>
/// Depósitos (RF-05) y retiros (RF-06), solo en ventanilla (Cajero), y transferencias (RF-07), del
/// Cajero o del Cliente desde una cuenta propia. Valida los datos antes de enviarlos para orientar al
/// usuario; el servidor vuelve a validar todas las reglas y el rol (AUTH-005).
/// </summary>
public sealed class TransaccionControlador : ControladorBase
{
    private readonly TransaccionVista vista;
    private readonly IServicioEureka servicio;
    private readonly SesionModelo sesion;

    public TransaccionControlador(TransaccionVista vista, IServicioEureka servicio, SesionModelo sesion)
    {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    /// <summary>El cliente elige la cuenta de origen de su lista.</summary>
    public async Task CargarCuentasPropiasAsync()
    {
        if (sesion.EsCliente)
        {
            await EjecutarAsync(vista, () => servicio.ListarMisCuentasAsync(sesion.Token), r => vista.MostrarCuentasPropias(r.Cuentas));
        }
    }

    /// <summary>Valida lo escrito y, si es correcto, pide la confirmación antes de registrar nada.</summary>
    public void Preparar(TipoTransaccion tipo, string? cuenta, string? cuentaDestino, string? textoImporte)
    {
        Validar(vista, () =>
        {
            if (sesion.EsCliente && tipo != TipoTransaccion.Transferencia)
            {
                throw new ArgumentException("Los depósitos y retiros se hacen en ventanilla.");
            }
            TransaccionModelo modelo = new(tipo, cuenta, tipo == TipoTransaccion.Transferencia ? cuentaDestino : null,
                Validaciones.Importe(textoImporte));
            ValidarModelo(modelo);
            vista.PedirConfirmacion(modelo);
        });
    }

    public async Task EjecutarAsync(TransaccionModelo modelo)
    {
        if (!Validar(vista, () => ValidarModelo(modelo)))
        {
            return;
        }
        string cuenta = modelo.Cuenta!.Trim();
        decimal importe = modelo.Importe!.Value;
        await EjecutarAsync(vista, () => modelo.Tipo switch
        {
            TipoTransaccion.Deposito => servicio.DepositarAsync(sesion.Token, cuenta, importe),
            TipoTransaccion.Retiro => servicio.RetirarAsync(sesion.Token, cuenta, importe),
            _ => servicio.TransferirAsync(sesion.Token, cuenta, modelo.CuentaDestino!.Trim(), importe)
        }, resultado => vista.MostrarResultado(modelo, resultado));
    }

    /// <summary>Mismos mensajes que los demás clientes (DATA-001, MOV-001, MOV-003).</summary>
    private static void ValidarModelo(TransaccionModelo modelo)
    {
        if (modelo.Tipo == TipoTransaccion.Transferencia)
        {
            string origen = Validaciones.Cuenta(modelo.Cuenta, "La cuenta de origen");
            string destino = Validaciones.Cuenta(modelo.CuentaDestino, "La cuenta de destino");
            if (origen == destino)
            {
                throw new ArgumentException("La cuenta de destino debe ser diferente de la cuenta de origen.");
            }
        }
        else
        {
            Validaciones.Cuenta(modelo.Cuenta);
        }
        Validaciones.Importe(modelo.Importe);
    }
}
