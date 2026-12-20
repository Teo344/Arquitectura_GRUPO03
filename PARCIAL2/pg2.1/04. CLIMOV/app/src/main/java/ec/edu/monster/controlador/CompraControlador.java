package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CompraRestService;
import ec.edu.monster.servicio.ConversionRestService;
import ec.edu.monster.vista.ComprasActivity;
import ec.edu.monster.vista.FacturaActivity;
import java.util.ArrayList;

/**
 * Mis compras y detalle de una factura (con la tabla de amortización si fue a crédito o el comprobante del QR).
 *
 * @author Antonio Revilla
 */
public class CompraControlador extends ControladorBase {

    private final CompraRestService compras;
    private final ConversionRestService conversion;
    private final SesionModelo sesion;

    public CompraControlador(CompraRestService compras, ConversionRestService conversion, SesionModelo sesion) {
        this.compras = compras;
        this.conversion = conversion;
        this.sesion = sesion;
    }

    public void cargar(ComprasActivity vista) {
        llamar(vista, () -> compras.misCompras(sesion.getToken(), sesion.getCedula()), vista::mostrarFacturas);
    }

    /** Monedas para ver el total; si no se pueden leer, la factura se muestra solo en dólares. */
    public void cargarMonedas(FacturaActivity vista) {
        llamar(vista, () -> conversion.listarMonedas(sesion.getToken()), vista::mostrarMonedas,
                error -> vista.mostrarMonedas(new ArrayList<>()));
    }

    /** moneda: en cuál se quiere ver también el total, o null. */
    public void ver(FacturaActivity vista, String numero, String moneda) {
        llamar(vista, () -> compras.consultarFactura(sesion.getToken(), numero, moneda), vista::mostrarFactura);
    }
}
