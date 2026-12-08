package ec.edu.monster.pruebas;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import ec.edu.monster.controlador.AgenciaControlador;
import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.controlador.PagoQRControlador;
import ec.edu.monster.controlador.TransaccionControlador;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.MisCuentasModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.servicio.LectorQR;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import javax.imageio.ImageIO;

/**
 * Prueba del cliente de escritorio. Primero, sin servidor: validaciones de los controladores y lectura de un QR con
 * ZXing. Después, contra WS_EUREKA_NUBE_JAVA_REST desplegado (necesita internet para Frankfurter y OSRM): los errores
 * HTTP llegan como JSON con su código, y lo que el escritorio agrega a la consola: la imagen del QR que envía el
 * servidor se lee con ZXing en la PC y se valida, la ruta trae los puntos para dibujar en el mapa y el pago se
 * reintenta con la misma clave de idempotencia.
 * <p>
 * Escribe en la base: un pago de 1.25 USD de alan a Supermercado Los Andes (el usuario eureka no tiene DELETE). Con
 * el argumento "sin-servidor" solo corre la primera parte.
 */
public class PruebaEscritorioREST {

    private static final String QR_LOS_ANDES = "EUREKABANK|PAY|11111111-1111-4111-8111-111111111111";
    private static int fallidas;

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaEscritorioREST ===");
        sinServidor();
        if (args.length == 0 || !"sin-servidor".equals(args[0])) {
            conServidor();
        }
        System.out.println(fallidas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallidas + " fallas)");
        System.exit(fallidas == 0 ? 0 : 1);
    }

    private static void sinServidor() throws WriterException {
        System.out.println("-- Sin servidor");
        comprobar("cuenta de 8 dígitos válida", "00100001".equals(CuentaControlador.validarCuenta(" 00100001 ", "La cuenta")));
        comprobar("cuenta con letras rechazada", lanza(() -> CuentaControlador.validarCuenta("0010A001", "La cuenta")));
        comprobar("importe con coma decimal", TransaccionControlador.leerImporte("150,50").compareTo(new BigDecimal("150.50")) == 0);
        comprobar("importe con 3 decimales rechazado",
                lanza(() -> TransaccionControlador.validarImporte(new BigDecimal("1.005"))));
        comprobar("importe cero rechazado", lanza(() -> TransaccionControlador.validarImporte(BigDecimal.ZERO)));
        comprobar("monedas: Dolares = USD y Soles = PEN", PagoQRControlador.mismaMoneda("Dolares", "USD")
                && PagoQRControlador.mismaMoneda("Soles", "PEN") && !PagoQRControlador.mismaMoneda("Soles", "USD"));
        comprobar("6 orígenes de ruta (5 de Quito y el manual)", AgenciaControlador.PUNTOS_QUITO.size() == 6
                && AgenciaControlador.PUNTOS_QUITO.get(5).esManual());
        BufferedImage imagen = MatrixToImageWriter.toBufferedImage(
                new QRCodeWriter().encode(QR_LOS_ANDES, BarcodeFormat.QR_CODE, 300, 300));
        comprobar("ZXing lee localmente un QR generado", QR_LOS_ANDES.equals(LectorQR.leer(imagen)));
        comprobar("una imagen sin QR da un mensaje claro",
                lanza(() -> LectorQR.leer(new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB))));
    }

    private static void conServidor() throws IOException {
        System.out.println("-- Con el servidor desplegado");
        ClienteRESTEureka cajero = new ClienteRESTEureka();
        System.out.println("   servidor: " + cajero.getEndpointActivo());
        // usuario inexistente: el 401 llega como JSON {estado, codigo, mensaje} y no bloquea a nadie
        comprobar("un 401 llega como ErrorServicioModelo con su código (AUTH-001)",
                "AUTH-001".equals(codigo(() -> cajero.iniciarSesion("CAJERO", "NOEXISTE", "x"))));
        cajero.iniciarSesion("CAJERO", "MONSTER", "MONSTER9");
        comprobar("cajero MONSTER entra con rol CAJERO", cajero.getSesion().esCajero());
        List<EstablecimientoModelo> comercios = cajero.listarEstablecimientos();
        CodigoQRModelo activo = comercios.stream().flatMap(c -> c.codigos().stream())
                .filter(q -> "ACTIVO".equals(q.estado()) && !q.expirado()).findFirst().orElse(null);
        comprobar("hay un QR activo para mostrar", activo != null);
        if (activo != null) {
            byte[] png = cajero.obtenerImagenQR(activo.id());
            BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(png));
            comprobar("el PNG del servidor se muestra (" + imagen.getWidth() + "x" + imagen.getHeight() + ")",
                    imagen.getWidth() == 300);
            comprobar("ZXing lee en la PC el QR del servidor", activo.contenido().equals(LectorQR.leer(imagen)));
        }
        comprobar("cajero sin 'mis cuentas' (AUTH-005)", "AUTH-005".equals(codigo(cajero::listarMisCuentas)));
        cajero.cerrarSesion();

        ClienteRESTEureka cliente = new ClienteRESTEureka();
        cliente.iniciarSesion("CLIENTE", "alan", "MONSTER9");
        comprobar("cliente alan entra con rol CLIENTE", cliente.getSesion().esCliente());
        MisCuentasModelo mias = cliente.listarMisCuentas();
        comprobar("mis cuentas con totales por moneda", !mias.cuentas().isEmpty() && !mias.totales().isEmpty());
        comprobar("el cliente no deposita (AUTH-005)",
                "AUTH-005".equals(codigo(() -> cliente.depositar("00100002", BigDecimal.TEN))));
        RutaModelo ruta = cliente.calcularRuta("AGE001", new BigDecimal("-0.1807"), new BigDecimal("-78.4844"));
        RutaModelo.Alternativa rapida = ruta.alternativas().get(ruta.indiceMasRapida());
        comprobar("la ruta trae " + rapida.puntos().size() + " puntos para el mapa y el origen",
                rapida.puntos().size() > 1 && ruta.latitudOrigen() != null);
        QRValidadoModelo qr = cliente.validarQR(QR_LOS_ANDES);
        String cuentaUsd = mias.cuentas().stream()
                .filter(c -> PagoQRControlador.mismaMoneda(c.getMoneda(), qr.comercio().moneda()))
                .map(c -> c.getCodigo()).findFirst().orElse(null);
        comprobar("se propone una cuenta en " + qr.comercio().moneda() + " (" + cuentaUsd + ")", cuentaUsd != null);
        String clave = UUID.randomUUID().toString();
        PagoModelo pago = cliente.pagarQR(qr.qr().token(), cuentaUsd, new BigDecimal("1.25"), clave);
        PagoModelo reintento = cliente.pagarQR(qr.qr().token(), cuentaUsd, new BigDecimal("1.25"), clave);
        comprobar("el reintento con la misma clave devuelve el mismo comprobante " + pago.referencia(),
                pago.referencia().equals(reintento.referencia()));
        comprobar("el comprobante se consulta por su referencia",
                pago.referencia().equals(cliente.consultarComprobante(pago.referencia()).referencia()));
        cliente.cerrarSesion();
    }

    private static boolean lanza(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static String codigo(Runnable accion) {
        try {
            accion.run();
            return "sin error";
        } catch (ErrorServicioModelo e) {
            return String.valueOf(e.getCodigo());
        }
    }

    private static void comprobar(String descripcion, boolean correcto) {
        if (!correcto) {
            fallidas++;
        }
        System.out.println((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }
}
