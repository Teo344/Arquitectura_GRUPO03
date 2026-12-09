package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.PagoQRRestService;
import ec.edu.monster.vista.ComercioActivity;

/**
 * Comercios y sus códigos QR (RF-13) e imagen del QR (RF-14), solo del cajero: listar, generar un
 * QR nuevo, activarlo o desactivarlo y mostrar la imagen PNG que genera el servidor.
 */
public class ComercioControlador extends ControladorBase {

    private static final String ACTIVO = "ACTIVO";
    private static final String INACTIVO = "INACTIVO";

    private final ComercioActivity vista;
    private final PagoQRRestService servicio;
    private final SesionModelo sesion;

    public ComercioControlador(ComercioActivity vista, PagoQRRestService servicio, SesionModelo sesion) {
        this.vista = vista;
        this.servicio = servicio;
        this.sesion = sesion;
    }

    public void cargar() {
        llamar(vista, () -> servicio.listarEstablecimientos(sesion.getToken()), vista::mostrarComercios);
    }

    /** Vuelve a cargar los comercios y, al terminar, muestra el aviso (antes se borraría al cargar). */
    private void recargar(String aviso) {
        llamar(vista, () -> servicio.listarEstablecimientos(sesion.getToken()), lista -> {
            vista.mostrarComercios(lista);
            vista.mostrarMensaje(aviso, false);
        });
    }

    /** Genera el QR, muestra su imagen para cobrar y actualiza la lista. */
    public void generarQR(long idEstablecimiento) {
        llamar(vista, () -> servicio.generarQR(sesion.getToken(), idEstablecimiento), qr ->
                llamar(vista, () -> servicio.obtenerImagenQR(sesion.getToken(), qr.getId()), imagen -> {
                    vista.mostrarImagen(qr, imagen);
                    recargar("Código QR N.º " + qr.getId() + " generado. Ya se puede usar para cobrar.");
                }, error -> recargar("Código QR N.º " + qr.getId() + " generado. Pulsa Ver QR para mostrarlo.")));
    }

    /** Activa un QR inactivo o desactiva uno activo (un QR inactivo ya no acepta pagos). */
    public void cambiarEstado(CodigoQRModelo qr) {
        boolean activar = !ACTIVO.equals(qr.getEstado());
        llamar(vista, () -> servicio.cambiarEstadoQR(sesion.getToken(), qr.getId(), activar ? ACTIVO : INACTIVO),
                actualizado -> recargar(activar ? "Código QR N.º " + qr.getId() + " activado."
                        : "Código QR N.º " + qr.getId() + " desactivado: ya no acepta pagos."));
    }

    public void verImagen(CodigoQRModelo qr) {
        llamar(vista, () -> servicio.obtenerImagenQR(sesion.getToken(), qr.getId()),
                imagen -> vista.mostrarImagen(qr, imagen));
    }
}
