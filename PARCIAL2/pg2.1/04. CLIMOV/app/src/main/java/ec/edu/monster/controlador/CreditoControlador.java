package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CompraRestService;
import ec.edu.monster.vista.CreditosActivity;
import java.util.ArrayList;
import java.util.List;

/**
 * Créditos del cliente en el banco: lista, tabla de amortización y pago de la siguiente cuota.
 *
 * @author Antonio Revilla
 */
public class CreditoControlador extends ControladorBase {

    private final CreditosActivity vista;
    private final CompraRestService compras;
    private final SesionModelo sesion;

    public CreditoControlador(CreditosActivity vista, CompraRestService compras, SesionModelo sesion) {
        this.vista = vista;
        this.compras = compras;
        this.sesion = sesion;
    }

    /** El crédito con su tabla y, si sigue activo, las cuentas para pagar la cuota. */
    public static class Detalle {

        public final CreditoModelo credito;
        public final List<CuentaBancoModelo> cuentas;

        Detalle(CreditoModelo credito, List<CuentaBancoModelo> cuentas) {
            this.credito = credito;
            this.cuentas = cuentas;
        }
    }

    public void cargar() {
        llamar(vista, () -> compras.listarCreditos(sesion.getToken()), vista::mostrarCreditos);
    }

    public void ver(int codigo) {
        llamar(vista, () -> detalle(compras.consultarCredito(sesion.getToken(), codigo)), vista::mostrarCredito);
    }

    public void pagarCuota(int codigo, int numero, CuentaBancoModelo cuenta) {
        if (cuenta == null) {
            vista.mostrarMensaje("Elige la cuenta desde la que pagas la cuota.", true);
            return;
        }
        llamar(vista, () -> detalle(compras.pagarCuota(sesion.getToken(), codigo, numero, cuenta.getNumCuenta())),
                d -> {
                    vista.mostrarCredito(d);
                    vista.mostrarMensaje(d.credito.isActivo()
                            ? "Cuota " + numero + " pagada desde la cuenta " + cuenta.getNumCuenta() + "."
                            : "Pagaste la última cuota: tu crédito quedó cancelado.", false);
                });
    }

    private Detalle detalle(CreditoModelo credito) {
        return new Detalle(credito, credito.isActivo() ? compras.listarCuentasBanco(sesion.getToken())
                : new ArrayList<>());
    }
}
