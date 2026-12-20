package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.ConversionVista;
import java.math.BigDecimal;

/**
 * Mashup de conversión de moneda: el servidor consulta Frankfurter y devuelve el importe convertido.
 *
 * @author Antonio Revilla
 */
public class ConversionControlador extends ControladorBase {

    private final ConversionVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public ConversionControlador(ConversionVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    public void cargarMonedas() {
        llamar(vista, clienteRest::listarMonedas, vista::mostrarMonedas);
    }

    public void convertir(String importe, String origen, String destino) {
        BigDecimal valor;
        try {
            valor = new BigDecimal(importe == null ? "" : importe.trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("Escribe un importe válido, por ejemplo 150.00.", true);
            return;
        }
        llamar(vista, () -> clienteRest.convertirMoneda(valor, origen, destino), vista::mostrarConversion);
    }
}
