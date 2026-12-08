package ec.edu.monster.integracion;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.Map;

/**
 * Genera la imagen PNG de un código QR con ZXing (300×300, margen 2) y la entrega en base64, que
 * viaja igual por SOAP y por REST. El contenido es {@code EUREKABANK|PAY|<token>}.
 *
 * @author carlo
 */
public class GeneradorQR {

    public static final int LADO = 300;

    public byte[] png(String contenido) {
        try {
            BitMatrix matriz = new MultiFormatWriter().encode(contenido, BarcodeFormat.QR_CODE, LADO, LADO,
                    Map.of(EncodeHintType.MARGIN, 2));
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return salida.toByteArray();
        } catch (WriterException e) {
            throw new IllegalStateException("No se pudo generar el código QR", e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String pngBase64(String contenido) {
        return Base64.getEncoder().encodeToString(png(contenido));
    }
}
