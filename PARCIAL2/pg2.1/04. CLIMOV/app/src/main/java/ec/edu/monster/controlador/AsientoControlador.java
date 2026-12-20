package ec.edu.monster.controlador;

import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.CompraRestService;
import ec.edu.monster.servicio.PartidoRestService;
import ec.edu.monster.vista.AsientosActivity;
import java.util.List;

/**
 * Funcionalidad 2 y plano: localidades con precio y asientos del partido; tocar un asiento lo reserva o lo libera.
 *
 * @author Antonio Revilla
 */
public class AsientoControlador extends ControladorBase {

    private final AsientosActivity vista;
    private final PartidoRestService partidos;
    private final CompraRestService compras;
    private final SesionModelo sesion;

    public AsientoControlador(AsientosActivity vista, PartidoRestService partidos, CompraRestService compras,
            SesionModelo sesion) {
        this.vista = vista;
        this.partidos = partidos;
        this.compras = compras;
        this.sesion = sesion;
    }

    /** Plano del partido con sus localidades y precios. */
    private static final class Datos {
        final PlanoModelo plano;
        final List<LocalidadModelo> localidades;

        Datos(PlanoModelo plano, List<LocalidadModelo> localidades) {
            this.plano = plano;
            this.localidades = localidades;
        }
    }

    public void cargar(String codigoPartido) {
        llamar(vista, () -> new Datos(partidos.consultarPlano(sesion.getToken(), codigoPartido),
                partidos.listarLocalidades(sesion.getToken(), codigoPartido)), d -> vista.mostrarPlano(d.plano, d.localidades));
    }

    /** Reserva el asiento y vuelve a leer el plano en la misma llamada. */
    public void reservar(String codigoPartido, String codigoAsiento, String etiqueta) {
        llamar(vista, () -> {
            compras.reservarAsiento(sesion.getToken(), codigoAsiento);
            return partidos.consultarPlano(sesion.getToken(), codigoPartido);
        }, plano -> {
            vista.actualizarPlano(plano);
            vista.mostrarMensaje("Asiento " + etiqueta + " agregado a tu carrito.", false);
        });
    }

    public void liberar(String codigoPartido, String codigoAsiento, String etiqueta) {
        llamar(vista, () -> {
            compras.liberarAsiento(sesion.getToken(), codigoAsiento);
            return partidos.consultarPlano(sesion.getToken(), codigoPartido);
        }, plano -> {
            vista.actualizarPlano(plano);
            vista.mostrarMensaje("Asiento " + etiqueta + " liberado.", false);
        });
    }
}
