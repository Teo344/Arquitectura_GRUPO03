package ec.edu.monster.servicio;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Lee el texto de un código QR desde una imagen con ZXing, en la propia PC. No es una API: la librería decodifica la
 * imagen localmente y el contenido leído (EUREKABANK|PAY|uuid) se envía al servidor para validarlo (RF-15).
 */
public final class LectorQR {

    private LectorQR() {
    }

    public static String leer(File archivo) {
        BufferedImage imagen;
        try {
            imagen = ImageIO.read(archivo);
        } catch (IOException ex) {
            throw new IllegalArgumentException("No se pudo abrir la imagen " + archivo.getName() + ".");
        }
        if (imagen == null) {
            throw new IllegalArgumentException("El archivo elegido no es una imagen PNG, JPG, GIF o BMP.");
        }
        return leer(imagen);
    }

    public static String leer(BufferedImage imagen) {
        BinaryBitmap mapa = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagen)));
        try {
            return new MultiFormatReader().decode(mapa, Map.of(DecodeHintType.TRY_HARDER, Boolean.TRUE)).getText();
        } catch (NotFoundException ex) {
            throw new IllegalArgumentException("No se encontró un código QR en la imagen. Prueba con una imagen más "
                    + "nítida o pega el contenido del QR.");
        }
    }
}
