package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CompraRestService;
import ec.edu.monster.vista.CarritoActivity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Carrito: asientos reservados, quién se sienta en cada uno y paso al pago.
 *
 * @author Antonio Revilla
 */
public class CarritoControlador extends ControladorBase {

    private final CarritoActivity vista;
    private final CompraRestService compras;
    private final SesionModelo sesion;

    public CarritoControlador(CarritoActivity vista, CompraRestService compras, SesionModelo sesion) {
        this.vista = vista;
        this.compras = compras;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> compras.verCarrito(sesion.getToken()), vista::mostrarCarrito);
    }

    public void quitar(String codigoAsiento, String etiqueta) {
        llamar(vista, () -> {
            compras.liberarAsiento(sesion.getToken(), codigoAsiento);
            return compras.verCarrito(sesion.getToken());
        }, items -> {
            vista.mostrarCarrito(items);
            vista.mostrarMensaje("Asiento " + etiqueta + " quitado del carrito.", false);
        });
    }

    public void vaciar() {
        llamar(vista, () -> {
            compras.vaciarCarrito(sesion.getToken());
            return compras.verCarrito(sesion.getToken());
        }, items -> {
            vista.mostrarCarrito(items);
            vista.mostrarMensaje("Carrito vacío: los asientos quedaron libres.", false);
        });
    }

    /** Continuar al pago exige el nombre y la cédula de quien se sienta en cada asiento. */
    public void continuar(List<ItemCarritoModelo> items, Map<String, AsistenteModelo> asistentes) {
        HashMap<String, AsistenteModelo> limpios = new HashMap<>();
        Set<String> presentes = new HashSet<>();
        for (ItemCarritoModelo item : items) {
            String codigo = item.getAsiento().getCodigo();
            String asiento = item.getAsiento().getEtiqueta();
            AsistenteModelo a = asistentes.get(codigo);
            AsistenteModelo asistente = a == null ? null
                    : new AsistenteModelo(a.getNombre().trim(), a.getCedula().trim());
            if (asistente == null || !asistente.isCompleto()) {
                vista.mostrarMensaje("Escribe el nombre y la cédula de quien se sienta en " + asiento + ".", true);
                return;
            }
            if (!asistente.isCedulaValida()) {
                vista.mostrarMensaje("La cédula de quien se sienta en " + asiento + " debe tener de 10 a 13 dígitos.",
                        true);
                return;
            }
            if (!presentes.add(asistente.getCedula() + item.getFecha())) {
                vista.mostrarMensaje("La cédula " + asistente.getCedula() + " está en dos asientos de "
                        + item.getPartido() + ": cada asiento es para una persona distinta.", true);
                return;
            }
            limpios.put(codigo, asistente);
        }
        vista.abrirPago(limpios);
    }
}
