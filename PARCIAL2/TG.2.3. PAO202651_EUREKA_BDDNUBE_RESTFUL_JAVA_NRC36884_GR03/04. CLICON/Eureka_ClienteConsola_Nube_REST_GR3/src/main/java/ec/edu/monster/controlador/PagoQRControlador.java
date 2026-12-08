package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CobrosModelo;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * Comercios y QR (cajero, RF-13/RF-14), pago con QR, comprobante e historial (cliente,
 * RF-15 a RF-18) y cobros recibidos (ambos, RF-19).
 */
public class PagoQRControlador {

    private final ClienteRESTEureka clienteWs;

    public PagoQRControlador(ClienteRESTEureka clienteWs) {
        this.clienteWs = clienteWs;
    }

    public List<EstablecimientoModelo> listarEstablecimientos() {
        return clienteWs.listarEstablecimientos();
    }

    public CodigoQRModelo generarQR(long idEstablecimiento) {
        return clienteWs.generarQR(positivo(idEstablecimiento, "El id del establecimiento"));
    }

    public CodigoQRModelo cambiarEstadoQR(long idQr, boolean activo) {
        return clienteWs.cambiarEstadoQR(positivo(idQr, "El id del QR"), activo ? "ACTIVO" : "INACTIVO");
    }

    /** Guarda la imagen PNG del QR en la carpeta indicada (o la actual) y devuelve la ruta absoluta. */
    public Path guardarImagenQR(long idQr, String carpeta) throws IOException {
        byte[] png = clienteWs.obtenerImagenQR(positivo(idQr, "El id del QR"));
        Path destino = Path.of(carpeta == null || carpeta.isBlank() ? "." : carpeta.trim())
                .resolve("qr_" + idQr + ".png").toAbsolutePath().normalize();
        Files.createDirectories(destino.getParent());
        Files.write(destino, png);
        return destino;
    }

    public QRValidadoModelo validarQR(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("Pegue el contenido del QR (EUREKABANK|PAY|...) o su token.");
        }
        return clienteWs.validarQR(contenido.trim());
    }

    /** Clave de idempotencia: se genera una vez por confirmación y se reutiliza en los reintentos. */
    public String nuevaClaveIdempotencia() {
        return UUID.randomUUID().toString();
    }

    public PagoModelo pagar(String tokenQR, String cuentaOrigen, BigDecimal importe, String claveIdempotencia) {
        TransaccionControlador.validarImporte(importe);
        return clienteWs.pagarQR(tokenQR, CuentaControlador.validarCuenta(cuentaOrigen, "La cuenta de origen"),
                importe, claveIdempotencia);
    }

    public PagoModelo consultarComprobante(String referencia) {
        if (referencia == null || referencia.isBlank()) {
            throw new IllegalArgumentException("Escriba la referencia del comprobante, por ejemplo PQR-20261130-ABC123.");
        }
        return clienteWs.consultarComprobante(referencia.trim().toUpperCase());
    }

    public List<PagoModelo> historialPagos() {
        return clienteWs.historialPagos();
    }

    public CobrosModelo cobrosRecibidos() {
        return clienteWs.cobrosRecibidos();
    }

    private static long positivo(long valor, String nombre) {
        if (valor <= 0) {
            throw new IllegalArgumentException(nombre + " debe ser un número positivo.");
        }
        return valor;
    }
}
