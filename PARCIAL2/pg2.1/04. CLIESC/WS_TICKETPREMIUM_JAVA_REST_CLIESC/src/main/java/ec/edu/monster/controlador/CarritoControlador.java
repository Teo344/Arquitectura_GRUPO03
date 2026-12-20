package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.CarritoVista;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Carrito: quitar asientos, vaciarlo y continuar al pago con quién se sienta en cada uno.
 *
 * @author Antonio Revilla
 */
public class CarritoControlador extends ControladorBase {

    private final CarritoVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public CarritoControlador(CarritoVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargar() {
        llamar(vista, clienteRest::verCarrito, vista::mostrarItems);
    }

    public void quitar(String asiento) {
        llamar(vista, () -> {
            clienteRest.liberarAsiento(asiento);
            return asiento;
        }, a -> {
            vista.mostrarMensaje("Asiento quitado del carrito.", false);
            cargar();
        });
    }

    public void vaciar() {
        llamar(vista, () -> {
            clienteRest.vaciarCarrito();
            return true;
        }, ok -> {
            vista.mostrarMensaje("Carrito vacío: los asientos quedaron libres.", false);
            cargar();
        });
    }

    /** Continuar al pago exige el nombre y la cédula de quien se sienta en cada asiento. */
    public void continuar(List<ItemCarritoModelo> items, Map<String, AsistenteModelo> asistentes) {
        String falta = revisar(items, asistentes);
        if (falta != null) {
            vista.mostrarMensaje(falta, true);
            return;
        }
        vista.abrirPago(asistentes);
    }

    /** Qué falta para continuar, o null: cada asiento con una persona distinta por partido. */
    private static String revisar(List<ItemCarritoModelo> items, Map<String, AsistenteModelo> asistentes) {
        Set<String> presentes = new HashSet<>();
        for (ItemCarritoModelo item : items) {
            AsistenteModelo asistente = asistentes.get(item.getAsiento().getCodigo());
            String asiento = item.getAsiento().getEtiqueta() + " de " + item.getPartido();
            if (asistente == null || !asistente.isCompleto()) {
                return "Escribe el nombre y la cédula de quien se sentará en el asiento " + asiento + ".";
            }
            if (!asistente.isCedulaValida()) {
                return "La cédula de quien se sentará en el asiento " + asiento + " debe tener de 10 a 13 dígitos.";
            }
            if (!presentes.add(asistente.getCedula() + item.getFecha())) {
                return "La cédula " + asistente.getCedula() + " está en dos asientos de " + item.getPartido()
                        + ": cada asiento es para una persona distinta.";
            }
        }
        return null;
    }
}
