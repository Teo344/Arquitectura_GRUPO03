package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.AdminQRControlador;
import ec.edu.monster.modelo.CobrosQRModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Pila;

/**
 * Administración · Pagos QR: dashboard de los cobros con código QR de TicketPremium. Al abrir uno pendiente se puede
 * cancelar.
 *
 * @author Antonio Revilla
 */
public class AdminQRVista extends PantallaBase {

    private final AdminQRControlador controlador;
    private final Pila cuerpo = new Pila();

    public AdminQRVista(MenuVista menu, ClienteRESTTicketPremium clienteRest) {
        super(menu, "admin");
        this.controlador = registrar(new AdminQRControlador(this, clienteRest));
        contenido(new Pila()
                .agregar(ComponentesTicket.cabecera("Administración", "Pagos con QR", "Los cobros con código QR de "
                        + "TicketPremium: recibidos, pendientes y anulados."))
                .agregar(menuAdmin("qr", null), M)
                .agregar(mensaje, M)
                .agregar(cuerpo, M));
        controlador.cargar();
    }

    public void mostrarCobros(CobrosQRModelo cobros) {
        cuerpo.vaciar();
        cuerpo.agregar(ComponentesNube.filaIgual(S,
                ComponentesNube.datoDestacado("Cobros recibidos", String.valueOf(cobros.getCantidad()), null),
                ComponentesNube.datoDestacado("Pendientes de pago", String.valueOf(cobros.getPendientes()), null),
                ComponentesNube.datoDestacado("Total cobrado", Formato.importe(cobros.getTotal()), null)));
        cuerpo.agregar(Componentes.etiqueta("Cobros", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO), L);
        if (cobros.getPagos().isEmpty()) {
            cuerpo.agregar(Componentes.estadoVacio(Iconos.Nombre.COMERCIO, "Aún no hay cobros",
                    "Las compras con QR de los clientes aparecerán aquí."), S);
        } else {
            cuerpo.agregar(PagosQRVista.tablaPagos(cobros.getPagos(), true,
                    p -> ir(new CobroQRVista(menu, menu.getClienteRest(), p.getReferencia()))), S);
        }
        refrescar(this);
    }
}
