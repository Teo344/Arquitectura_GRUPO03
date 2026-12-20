package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CompraRestService;
import ec.edu.monster.servicio.ConversionRestService;
import ec.edu.monster.vista.PagoActivity;
import java.util.ArrayList;
import java.util.Map;

/**
 * Funcionalidad 3: totales por forma de pago, evaluación del crédito y compra. Con QR la factura queda pendiente y
 * se pasa al código para pagarla.
 *
 * @author Antonio Revilla
 */
public class PagoControlador extends ControladorBase {

    public static final String EFECTIVO = "EFECTIVO";
    public static final String CREDITO = "CREDITO";
    public static final String QR = "QR";

    private final PagoActivity vista;
    private final CompraRestService compras;
    private final ConversionRestService conversion;
    private final SesionModelo sesion;

    public PagoControlador(PagoActivity vista, CompraRestService compras, ConversionRestService conversion,
            SesionModelo sesion) {
        this.vista = vista;
        this.compras = compras;
        this.conversion = conversion;
        this.sesion = sesion;
    }

    /** Monedas para ver el total; si no se pueden leer, la compra sigue solo en dólares. */
    public void cargarMonedas() {
        llamar(vista, () -> conversion.listarMonedas(sesion.getToken()), vista::mostrarMonedas,
                error -> vista.mostrarMonedas(new ArrayList<>()));
    }

    /** comprador: cédula del cliente al que vende el administrador, o vacío; moneda: para ver el total, o null. */
    public void cotizar(String formaPago, int numCuotas, String comprador, String moneda) {
        Integer cuotas = CREDITO.equals(formaPago) ? numCuotas : null;
        llamar(vista, () -> compras.cotizarCompra(sesion.getToken(), formaPago, cuotas, comprador, moneda),
                vista::mostrarCotizacion);
    }

    public void comprar(String formaPago, int numCuotas, Map<String, AsistenteModelo> asistentes, String comprador) {
        Integer cuotas = CREDITO.equals(formaPago) ? numCuotas : null;
        llamar(vista, () -> compras.comprar(sesion.getToken(), formaPago, cuotas, asistentes, comprador), this::abrir);
    }

    private void abrir(FacturaModelo factura) {
        if (factura.isPendiente() && factura.getTokenQR() != null) {
            vista.abrirCobroQR(factura.getTokenQR());
        } else {
            vista.abrirFactura(factura);
        }
    }
}
