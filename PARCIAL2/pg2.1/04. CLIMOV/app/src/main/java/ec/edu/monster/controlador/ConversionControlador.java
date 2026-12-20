package ec.edu.monster.controlador;

import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ConversionRestService;
import ec.edu.monster.vista.ConversionActivity;
import java.math.BigDecimal;

/**
 * Mashup de conversión de moneda: el servidor consulta Frankfurter y devuelve el importe convertido.
 *
 * @author Antonio Revilla
 */
public class ConversionControlador extends ControladorBase {

    private final ConversionActivity vista;
    private final ConversionRestService conversion;
    private final SesionModelo sesion;

    public ConversionControlador(ConversionActivity vista, ConversionRestService conversion, SesionModelo sesion) {
        this.vista = vista;
        this.conversion = conversion;
        this.sesion = sesion;
    }

    public void cargarMonedas() {
        llamar(vista, () -> conversion.listarMonedas(sesion.getToken()), vista::mostrarMonedas);
    }

    public void convertir(String importe, String origen, String destino) {
        BigDecimal valor;
        try {
            valor = new BigDecimal(importe == null ? "" : importe.trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("Escribe un importe válido, por ejemplo 150.00.", true);
            return;
        }
        llamar(vista, () -> conversion.convertirMoneda(sesion.getToken(), valor, origen, destino), vista::mostrarConversion);
    }
}
