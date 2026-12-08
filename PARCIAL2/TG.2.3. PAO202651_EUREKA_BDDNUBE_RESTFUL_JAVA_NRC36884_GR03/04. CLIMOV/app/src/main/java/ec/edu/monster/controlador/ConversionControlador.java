package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ConversionRestService;
import ec.edu.monster.vista.ConversionActivity;
import java.math.BigDecimal;

/**
 * Conversión de un importe entre monedas (RF-09, ambos roles) y saldos del cliente en otra
 * moneda (RF-10, solo cliente). La tasa la obtiene el servidor; si la API externa falla, el
 * servidor usa la última tasa conocida y envía un aviso que la vista muestra.
 */
public class ConversionControlador extends ControladorBase {

    private final ConversionActivity vista;
    private final ConversionRestService servicio;
    private final SesionModelo sesion;

    public ConversionControlador(ConversionActivity vista, ConversionRestService servicio, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public boolean puedeConvertirSaldos() {
        return sesion.isCliente();
    }

    public void convertir(String textoImporte, String origen, String destino) {
        final BigDecimal importe;
        final String monedaOrigen;
        final String monedaDestino;
        try {
            importe = Validacion.leerImporte(textoImporte);
            if (importe.signum() < 0) {
                throw new IllegalArgumentException("El importe no puede ser negativo.");
            }
            monedaOrigen = Validacion.moneda(origen);
            monedaDestino = Validacion.moneda(destino);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
            return;
        }
        llamar(vista, () -> servicio.convertir(sesion.getToken(), importe, monedaOrigen, monedaDestino),
                vista::mostrarConversion);
    }

    public void convertirSaldos(String destino) {
        if (!puedeConvertirSaldos()) {
            vista.mostrarMensaje("Solo un cliente puede ver sus saldos en otra moneda.", true);
            return;
        }
        final String monedaDestino;
        try {
            monedaDestino = Validacion.moneda(destino);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), true);
            return;
        }
        llamar(vista, () -> servicio.convertirSaldos(sesion.getToken(), monedaDestino), vista::mostrarSaldos);
    }
}
