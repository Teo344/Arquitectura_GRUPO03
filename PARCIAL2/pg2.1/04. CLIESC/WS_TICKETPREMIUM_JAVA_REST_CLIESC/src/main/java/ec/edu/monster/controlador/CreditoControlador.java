package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.CreditosVista;
import java.util.List;

/**
 * Créditos del cliente en el banco: lista, tabla de amortización y pago de la siguiente cuota.
 *
 * @author Antonio Revilla
 */
public class CreditoControlador extends ControladorBase {

    private final CreditosVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public CreditoControlador(CreditosVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    /** El crédito con su tabla y, si sigue activo, las cuentas para pagar la cuota. */
    public record Detalle(CreditoModelo credito, List<CuentaBancoModelo> cuentas) {
    }

    public void cargar() {
        llamar(vista, clienteRest::listarCreditos, vista::mostrarCreditos);
    }

    public void ver(int codigo) {
        llamar(vista, () -> detalle(clienteRest.consultarCredito(codigo)), vista::mostrarCredito);
    }

    public void pagarCuota(int codigo, int numero, CuentaBancoModelo cuenta) {
        if (cuenta == null) {
            vista.mostrarMensaje("Elige la cuenta desde la que pagas la cuota.", true);
            return;
        }
        llamar(vista, () -> detalle(clienteRest.pagarCuota(codigo, numero, cuenta.getNumCuenta())), d -> {
            vista.mostrarCredito(d);
            vista.mostrarMensaje(d.credito().isActivo()
                    ? "Cuota " + numero + " pagada desde la cuenta " + cuenta.getNumCuenta() + "."
                    : "Pagaste la última cuota: tu crédito quedó cancelado. ¡Gracias!", false);
            cargar();
        });
    }

    private Detalle detalle(CreditoModelo credito) {
        return new Detalle(credito, credito.isActivo() ? clienteRest.listarCuentasBanco() : List.of());
    }
}
