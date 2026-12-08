package ec.edu.monster.pruebas;

import ec.edu.monster.modelo.CobrosModelo;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.MisCuentasModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Recorre los flujos de los dos roles con la capa de servicio de la consola (ClienteRESTEureka)
 * contra el servidor WS_EUREKA_NUBE_JAVA_REST desplegado: comprueba que las rutas, los cuerpos JSON
 * y los modelos coinciden con el servidor y que los errores llegan con su código. Necesita internet (Frankfurter y
 * OSRM). Deja un pago y un QR nuevos (no hay DELETE).
 */
public class PruebaConsolaREST {

    private static int fallidas;

    public static void main(String[] args) {
        System.out.println("=== PruebaConsolaREST ===");
        ClienteRESTEureka cajero = new ClienteRESTEureka();
        cajero.iniciarSesion("CAJERO", "MONSTER", "MONSTER9");
        comprobar("cajero MONSTER inicia sesion con rol CAJERO", cajero.getSesion().esCajero());
        comprobar("consulta la cuenta 00100001", "00100001".equals(cajero.consultarCuenta("00100001").getCodigo()));
        List<EstablecimientoModelo> comercios = cajero.listarEstablecimientos();
        comprobar("lista 3 comercios con sus QR", comercios.size() == 3 && !comercios.get(0).codigos().isEmpty());
        long idQr = cajero.generarQR(1).id();
        byte[] png = cajero.obtenerImagenQR(idQr);
        comprobar("genera un QR y obtiene su PNG (" + png.length + " bytes)", png.length > 100 && png[1] == 'P');
        comprobar("cobros de todos los comercios", cajero.cobrosRecibidos().establecimientos().size() == 3);
        comprobar("el cajero no puede listar 'mis cuentas' (AUTH-005)", codigo(() -> cajero.listarMisCuentas()).equals("AUTH-005"));
        cajero.cerrarSesion();

        ClienteRESTEureka cliente = new ClienteRESTEureka();
        cliente.iniciarSesion("CLIENTE", "alan", "MONSTER9");
        comprobar("cliente alan inicia sesion como 00005", cliente.getSesion().esCliente()
                && "00005".equals(cliente.getSesion().getCodigoCliente()));
        MisCuentasModelo mias = cliente.listarMisCuentas();
        comprobar("mis cuentas: 2 cuentas y totales en PEN y USD", mias.cuentas().size() == 2
                && mias.totales().containsKey("PEN") && mias.totales().containsKey("USD"));
        comprobar("el cliente no deposita (AUTH-005)",
                codigo(() -> cliente.depositar("00100002", BigDecimal.TEN)).equals("AUTH-005"));
        ConversionModelo usdPen = cliente.convertir(new BigDecimal("100"), "USD", "PEN");
        comprobar("convierte 100 USD a PEN (tasa " + usdPen.tasa() + " del " + usdPen.fechaTasa() + ")",
                usdPen.importeConvertido().signum() > 0 && usdPen.fechaTasa() != null);
        SaldosConvertidosModelo enEur = cliente.convertirSaldos("EUR");
        comprobar("sus saldos en EUR", enEur.saldos().size() == 2 && enEur.total().signum() > 0);
        comprobar("lista 6 agencias", cliente.listarAgencias().size() == 6);
        RutaModelo ruta = cliente.calcularRuta("AGE001", new BigDecimal("-0.1807"), new BigDecimal("-78.4844"));
        comprobar("ruta a AGE001 con " + ruta.alternativas().size() + " alternativa(s) y pasos",
                !ruta.alternativas().isEmpty() && !ruta.alternativas().get(ruta.indiceMasRapida()).pasos().isEmpty());
        QRValidadoModelo qr = cliente.validarQR("EUREKABANK|PAY|11111111-1111-4111-8111-111111111111");
        comprobar("valida el QR de Supermercado Los Andes", qr.comercio().nombre().contains("Los Andes"));
        String clave = UUID.randomUUID().toString();
        PagoModelo pago = cliente.pagarQR(qr.qr().token(), "00100002", new BigDecimal("1.25"), clave);
        PagoModelo reintento = cliente.pagarQR(qr.qr().token(), "00100002", new BigDecimal("1.25"), clave);
        comprobar("paga 1.25 y el reintento con la misma clave da el mismo comprobante " + pago.referencia(),
                pago.referencia().equals(reintento.referencia()));
        comprobar("el comprobante se consulta", cliente.consultarComprobante(pago.referencia()).importe()
                .compareTo(new BigDecimal("1.25")) == 0);
        comprobar("el historial lo contiene", cliente.historialPagos().stream()
                .anyMatch(p -> p.referencia().equals(pago.referencia())));
        comprobar("QR inactivo: QR-002", codigo(() -> cliente.validarQR("22222222-2222-4222-8222-222222222222")).equals("QR-002"));
        CobrosModelo sinComercio = cliente.cobrosRecibidos();
        comprobar("alan no tiene comercios: sin cobros", sinComercio.establecimientos().isEmpty());
        cliente.cerrarSesion();

        System.out.println(fallidas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallidas + " fallas)");
        System.exit(fallidas == 0 ? 0 : 1);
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
