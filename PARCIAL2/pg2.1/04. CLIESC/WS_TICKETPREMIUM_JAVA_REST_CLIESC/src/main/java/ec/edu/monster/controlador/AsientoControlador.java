package ec.edu.monster.controlador;

import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.AsientosVista;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Selección de Asientos: el plano del partido y las localidades con el precio oficial de la FIFA. Tocar un asiento
 * libre lo agrega al carrito; tocar uno propio lo quita.
 *
 * @author Antonio Revilla
 */
public class AsientoControlador extends ControladorBase {

    private final AsientosVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public AsientoControlador(AsientosVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    /** Plano y precios oficiales (por código FIFA de la localidad) de una sola vez. */
    private record Datos(PlanoModelo plano, Map<String, LocalidadModelo> precios) {
    }

    public void cargar(String partido) {
        llamar(vista, () -> {
            PlanoModelo plano = clienteRest.consultarPlano(partido);
            Map<String, LocalidadModelo> precios = new LinkedHashMap<>();
            for (LocalidadModelo localidad : clienteRest.listarLocalidades(partido)) {
                precios.put(localidad.getCodigoFifa(), localidad);
            }
            return new Datos(plano, precios);
        }, datos -> vista.mostrarPlano(datos.plano(), datos.precios()));
    }

    public void reservar(String partido, String asiento) {
        llamar(vista, () -> {
            clienteRest.reservarAsiento(asiento);
            return asiento;
        }, a -> cargar(partido));
    }

    public void liberar(String partido, String asiento) {
        llamar(vista, () -> {
            clienteRest.liberarAsiento(asiento);
            return asiento;
        }, a -> cargar(partido));
    }

    public void verFactura(String numero) {
        llamar(vista, () -> clienteRest.consultarFactura(numero, null), vista::abrirFactura);
    }
}
