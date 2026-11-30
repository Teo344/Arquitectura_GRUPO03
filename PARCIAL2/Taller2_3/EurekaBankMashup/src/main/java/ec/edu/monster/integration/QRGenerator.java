package ec.edu.monster.integration;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Genera la imagen PNG de un código QR con ZXing. Dueña: Persona C.
 *
 * <p>No sabe nada de pagos: recibe el texto a codificar (EUREKABANK|PAY|&lt;token&gt;) y
 * devuelve los bytes del PNG.
 */
public class QRGenerator {

    public static final int TAMANO = 300;
    public static final int MARGEN = 2;

    public byte[] generarQR(String texto) {
        return generarQR(texto, TAMANO);
    }

    public byte[] generarQR(String texto, int tamano) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El contenido del QR está vacío.");
        }
        Map<EncodeHintType, Object> opciones = Map.of(
                EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name(),
                EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN, MARGEN);
        try {
            BitMatrix matriz = new QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, tamano, tamano, opciones);
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return salida.toByteArray();
        } catch (WriterException e) {
            throw new IllegalStateException("No se pudo generar el código QR.", e);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir la imagen del código QR.", e);
        }
    }
}
