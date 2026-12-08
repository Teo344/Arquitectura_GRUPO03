package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteRestPrueba.contarFilas;
import static ec.edu.monster.pruebas.ClienteRestPrueba.cuentasDescuadradas;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.json;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.put;
import static ec.edu.monster.pruebas.ClienteRestPrueba.saldo;
import static ec.edu.monster.pruebas.ClienteRestPrueba.token;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ServicioPagoQR;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pagos con QR: casos QR01 a QR16 del taller, administración de QR (cajero) y cobros recibidos,
 * contra el servidor REST desplegado (con el código HTTP de cada error); QR14 (falla después del
 * débito) con el servicio directo. Datos del script 06: cliente alan (00005) paga desde 00100002
 * (USD) a Supermercado Los Andes (00200004). Deja pagos y movimientos (no hay DELETE): en RDS
 * correrla una sola vez.
 *
 * @author carlo
 */
public class PruebaPagoQR {

    private static final String QR_VALIDO = "11111111-1111-4111-8111-111111111111";
    private static final String QR_INACTIVO = "22222222-2222-4222-8222-222222222222";
    private static final String QR_EXPIRADO = "33333333-3333-4333-8333-333333333333";
    private static final String QR_COMERCIO_INACTIVO = "44444444-4444-4444-8444-444444444444";
    private static final String CUENTA_USD = "00100002";
    private static final String CUENTA_PEN = "00100001";
    private static final String CUENTA_COMERCIO = "00200004";

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaPagoQR ===");
        ClienteRestPrueba p = new ClienteRestPrueba();
        String alan = token("CLIENTE", "alan", CLAVE);
        String eric = token("CLIENTE", "eric", CLAVE);
        String cajero = token("CAJERO", "MONSTER", CLAVE);

        System.out.println("-- Validar el QR (RF-15) --");
        Respuesta valido = validar(alan, QR_VALIDO);
        p.esperar("QR01 QR válido", "OK-000", valido);
        p.comprobar("identifica al comercio", "Supermercado Los Andes".equals(valido.texto("establecimiento.nombre")));
        p.esperar("QR01 con el contenido completo EUREKABANK|PAY|<uuid>", "OK-000",
                validar(alan, "EUREKABANK|PAY|" + QR_VALIDO));
        p.esperar("QR02 QR inexistente", "QR-001", validar(alan, nueva()));
        p.esperar("QR02 texto que no es un QR de EurekaBank", "QR-001", validar(alan, "hola"));
        p.esperar("QR03 QR inactivo", "QR-002", validar(alan, QR_INACTIVO));
        p.esperar("QR04 QR expirado", "QR-002", validar(alan, QR_EXPIRADO));
        p.esperar("QR11 comercio inactivo", "QR-003", validar(alan, QR_COMERCIO_INACTIVO));

        System.out.println("-- Pagar (RF-16) --");
        BigDecimal origenAntes = saldo(CUENTA_USD);
        BigDecimal comercioAntes = saldo(CUENTA_COMERCIO);
        int pagosAntes = contarFilas("SELECT COUNT(*) FROM pagos");
        Respuesta pago = pagar(alan, QR_VALIDO, CUENTA_USD, "45.50", nueva());
        p.esperar("QR05/QR07/QR09 pago de 45.50 desde la cuenta propia en USD", "OK-000", pago);
        String referencia = pago.texto("pago.referencia");
        p.comprobar("comprobante " + referencia + " COMPLETADO", referencia != null
                && "COMPLETADO".equals(pago.texto("pago.estado")));
        p.comprobar("saldo del cliente -45.50", saldo(CUENTA_USD).compareTo(origenAntes.subtract(new BigDecimal("45.50"))) == 0);
        p.comprobar("saldo del comercio +45.50", saldo(CUENTA_COMERCIO).compareTo(comercioAntes.add(new BigDecimal("45.50"))) == 0);
        p.comprobar("un pago nuevo", contarFilas("SELECT COUNT(*) FROM pagos") == pagosAntes + 1);
        p.comprobar("movimientos 011 (débito) y 012 (crédito)", contarFilas(
                "SELECT COUNT(*) FROM movimiento WHERE chr_tipocodigo IN ('011','012') AND chr_cuenreferencia IN ('"
                + CUENTA_USD + "','" + CUENTA_COMERCIO + "') AND dtt_movifecha = CURRENT_DATE") >= 2);
        p.esperar("QR06 importe negativo", "MOV-001", pagar(alan, QR_VALIDO, CUENTA_USD, "-1", nueva()));
        p.esperar("QR06 importe cero", "MOV-001", pagar(alan, QR_VALIDO, CUENTA_USD, "0", nueva()));
        p.esperar("QR08 cuenta de otro cliente (00200003)", "CTA-001", pagar(alan, QR_VALIDO, "00200003", "1", nueva()));
        BigDecimal antesDeRechazo = saldo(CUENTA_USD);
        p.esperar("QR10 saldo insuficiente", "MOV-002", pagar(alan, QR_VALIDO, CUENTA_USD,
                antesDeRechazo.add(BigDecimal.ONE).toPlainString(), nueva()));
        p.comprobar("QR10 el saldo no cambió", saldo(CUENTA_USD).compareTo(antesDeRechazo) == 0);
        p.esperar("QR11 pagar a un comercio inactivo", "QR-003", pagar(alan, QR_COMERCIO_INACTIVO, CUENTA_USD, "1", nueva()));
        p.esperar("QR12 monedas diferentes (cuenta PEN a comercio USD)", "MOV-004",
                pagar(alan, QR_VALIDO, CUENTA_PEN, "1", nueva()));
        p.esperar("cuerpo que no es JSON", "DATA-001", ClienteRestPrueba.enviar("POST", alan, "pagos", "{malo"));

        String clave = nueva();
        BigDecimal antesDoble = saldo(CUENTA_USD);
        Respuesta primero = pagar(alan, QR_VALIDO, CUENTA_USD, "2.00", clave);
        Respuesta segundo = pagar(alan, QR_VALIDO, CUENTA_USD, "2.00", clave);
        p.comprobar("QR13 la misma clave devuelve el mismo comprobante", primero.texto("pago.referencia") != null
                && primero.texto("pago.referencia").equals(segundo.texto("pago.referencia")));
        p.comprobar("QR13 un solo débito", saldo(CUENTA_USD).compareTo(antesDoble.subtract(new BigDecimal("2.00"))) == 0);

        Sesion sesionAlan = new Sesion("9999", "alan", "ALAN", null, null, 0, Rol.CLIENTE, "00005");
        BigDecimal origenFalla = saldo(CUENTA_USD);
        BigDecimal comercioFalla = saldo(CUENTA_COMERCIO);
        int pagosFalla = contarFilas("SELECT COUNT(*) FROM pagos");
        ServicioPagoQR conFalla = new ServicioPagoQR(() -> {
            throw new IllegalStateException("falla simulada después del débito");
        });
        p.comprobar("QR14 la falla en el crédito interrumpe el pago (SYS-001)", PruebaConversionREST.lanza(
                CodigoError.SYS_001, () -> conFalla.pagarQR(sesionAlan, QR_VALIDO, CUENTA_USD, new BigDecimal("3.00"), nueva())));
        p.comprobar("QR14 rollback: el débito también se revirtió", saldo(CUENTA_USD).compareTo(origenFalla) == 0
                && saldo(CUENTA_COMERCIO).compareTo(comercioFalla) == 0
                && contarFilas("SELECT COUNT(*) FROM pagos") == pagosFalla);

        System.out.println("-- Comprobante e historial (RF-17, RF-18) --");
        Respuesta historial = get(alan, "pagos");
        p.comprobar("QR15 el historial contiene el pago " + referencia, historial.contiene(referencia));
        p.esperar("QR16 el dueño ve su comprobante", "OK-000", get(alan, "pagos/" + referencia));
        p.esperar("QR16 otro cliente (eric) no lo ve", "CTA-001", get(eric, "pagos/" + referencia));

        System.out.println("-- Administración y cobros (RF-13, RF-14, RF-19) --");
        Respuesta generado = post(cajero, "comercios/1/qr", null);
        p.esperar("el cajero genera un QR para Los Andes", "OK-000", generado);
        String idNuevo = generado.texto("qr.id");
        p.esperar("no se genera QR para un comercio inactivo", "QR-003", post(cajero, "comercios/2/qr", null));
        p.esperar("id de comercio que no es número", "DATA-001", post(cajero, "comercios/uno/qr", null));
        Respuesta imagen = get(cajero, "qr/" + idNuevo + "/imagen");
        p.comprobar("imagen PNG en base64 del QR nuevo", imagen.texto("imagenQR") != null
                && imagen.texto("imagenQR").startsWith("iVBOR"));
        p.esperar("desactivar el QR nuevo (PUT)", "OK-000", put(cajero, "qr/" + idNuevo + "/estado", json("estado", "INACTIVO")));
        p.esperar("la imagen de un QR inactivo no se entrega", "QR-002", get(cajero, "qr/" + idNuevo + "/imagen"));
        Respuesta cobrosCajero = get(cajero, "cobros");
        p.comprobar("el cajero ve los cobros de los 3 comercios", cobrosCajero.tamano("cobros.establecimientos") == 3
                && cobrosCajero.contiene(referencia));
        String laronda = token("CLIENTE", "laronda", CLAVE);
        Respuesta cobrosRonda = get(laronda, "cobros");
        p.comprobar("laronda solo ve Cafetería La Ronda y sus 4 cobros",
                cobrosRonda.tamano("cobros.establecimientos") == 1 && cobrosRonda.contiene("PQR-20261124-RONDA1")
                && !cobrosRonda.contiene(referencia));
        p.comprobar("alan no tiene comercios: lista vacía", get(alan, "cobros").tamano("cobros.establecimientos") == 0);
        p.comprobar("Cuadre: saldo y contador OK en todas las cuentas", cuentasDescuadradas() == 0);
        p.terminar();
    }

    private static Respuesta validar(String token, String contenido) throws Exception {
        return post(token, "pagos/validar", json("contenido", contenido));
    }

    private static Respuesta pagar(String token, String qr, String cuenta, String importe, String clave) throws Exception {
        return post(token, "pagos", json("tokenQR", qr, "cuentaOrigen", cuenta, "importe", new BigDecimal(importe),
                "claveIdempotencia", clave));
    }

    private static String nueva() {
        return UUID.randomUUID().toString();
    }
}
