package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.servicio.ClienteWSEureka;
import ec.edu.monster.vista.ComercioVista;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Administración de comercios y códigos QR (cajero, RF-13) e imagen del QR (RF-14). El servidor genera la imagen con
 * ZXing y la envía como PNG en base64; aquí solo se muestra o se guarda.
 */
public class ComercioControlador extends ControladorBase {

    private final ComercioVista vista;
    private final ClienteWSEureka clienteWs;

    public ComercioControlador(ComercioVista vista, ClienteWSEureka clienteWs) {
        this.vista = vista;
        this.clienteWs = clienteWs;
    }

    public void listarEstablecimientos() {
        llamar(vista, () -> clienteWs.listarEstablecimientos(), vista::mostrarEstablecimientos);
    }

    public void generarQR(EstablecimientoModelo comercio) {
        if (comercio == null) {
            vista.mostrarMensaje("Elige un comercio para generar su código QR.", true);
            return;
        }
        llamar(vista, () -> clienteWs.generarQR(comercio.id()), qr -> vista.qrActualizado(qr, "Se generó el QR N.º "
                + qr.id() + " para " + comercio.nombre() + "."));
    }

    public void cambiarEstado(CodigoQRModelo qr) {
        String nuevo = "ACTIVO".equals(qr.estado()) ? "INACTIVO" : "ACTIVO";
        llamar(vista, () -> clienteWs.cambiarEstadoQR(qr.id(), nuevo), actualizado -> vista.qrActualizado(actualizado,
                "El QR N.º " + qr.id() + " quedó " + nuevo + "."));
    }

    public void verImagen(CodigoQRModelo qr) {
        llamar(vista, () -> clienteWs.obtenerImagenQR(qr.id()), png -> vista.mostrarImagen(qr, png));
    }

    /** Guarda el PNG en la ruta que eligió el cajero (no es una llamada al servidor). */
    public void guardarImagen(byte[] png, Path destino) {
        try {
            Files.write(destino, png);
            vista.mostrarMensaje("Imagen guardada en " + destino.toAbsolutePath() + ".", false);
        } catch (IOException ex) {
            vista.mostrarMensaje("No se pudo guardar la imagen: " + ex.getMessage(), true);
        }
    }
}
