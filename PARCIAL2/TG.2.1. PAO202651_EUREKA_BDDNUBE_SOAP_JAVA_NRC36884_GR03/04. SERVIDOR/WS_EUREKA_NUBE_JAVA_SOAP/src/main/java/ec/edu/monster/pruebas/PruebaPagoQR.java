package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteSoapPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.contar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.contarFilas;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.cuentasDescuadradas;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.saldo;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.token;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.valor;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ServicioPagoQR;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pagos con QR: casos QR01 a QR16 del taller, administración de QR (cajero) y cobros recibidos,
 * contra el servidor desplegado; QR14 (falla después del débito) con el servicio directo.
 * Datos del script 06: cliente alan (00005) paga desde 00100002 (USD) a Supermercado Los Andes
 * (00200004). Deja pagos y movimientos (no hay DELETE): en RDS correrla una sola vez.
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
        ClienteSoapPrueba p = new ClienteSoapPrueba();
        String alan = token("CLIENTE", "alan", CLAVE);
        String eric = token("CLIENTE", "eric", CLAVE);
        String cajero = token("CAJERO", "MONSTER", CLAVE);

        System.out.println("-- Validar el QR (RF-15) --");
        String valido = enviar("PagoQRWS", alan, validar(QR_VALIDO));
        p.esperar("QR01 QR válido", "OK-000", valido);
        p.comprobar("identifica al comercio", valido.contains("Supermercado Los Andes"));
        p.esperar("QR01 con el contenido completo EUREKABANK|PAY|<uuid>", "OK-000",
                enviar("PagoQRWS", alan, validar("EUREKABANK|PAY|" + QR_VALIDO)));
        p.esperar("QR02 QR inexistente", "QR-001", enviar("PagoQRWS", alan, validar(UUID.randomUUID().toString())));
        p.esperar("QR02 texto que no es un QR de EurekaBank", "QR-001", enviar("PagoQRWS", alan, validar("hola")));
        p.esperar("QR03 QR inactivo", "QR-002", enviar("PagoQRWS", alan, validar(QR_INACTIVO)));
        p.esperar("QR04 QR expirado", "QR-002", enviar("PagoQRWS", alan, validar(QR_EXPIRADO)));
        p.esperar("QR11 comercio inactivo", "QR-003", enviar("PagoQRWS", alan, validar(QR_COMERCIO_INACTIVO)));

        System.out.println("-- Pagar (RF-16) --");
        BigDecimal origenAntes = saldo(CUENTA_USD);
        BigDecimal comercioAntes = saldo(CUENTA_COMERCIO);
        int pagosAntes = contarFilas("SELECT COUNT(*) FROM pagos");
        String pago = enviar("PagoQRWS", alan, pagar(QR_VALIDO, CUENTA_USD, "45.50", UUID.randomUUID().toString()));
        p.esperar("QR05/QR07/QR09 pago de 45.50 desde la cuenta propia en USD", "OK-000", pago);
        String referencia = valor(pago, "referencia");
        p.comprobar("comprobante " + referencia + " COMPLETADO", referencia != null && pago.contains("COMPLETADO"));
        p.comprobar("saldo del cliente -45.50", saldo(CUENTA_USD).compareTo(origenAntes.subtract(new BigDecimal("45.50"))) == 0);
        p.comprobar("saldo del comercio +45.50", saldo(CUENTA_COMERCIO).compareTo(comercioAntes.add(new BigDecimal("45.50"))) == 0);
        p.comprobar("un pago nuevo", contarFilas("SELECT COUNT(*) FROM pagos") == pagosAntes + 1);
        p.comprobar("movimientos 011 (débito) y 012 (crédito)", contarFilas(
                "SELECT COUNT(*) FROM movimiento WHERE chr_tipocodigo IN ('011','012') AND chr_cuenreferencia IN ('"
                + CUENTA_USD + "','" + CUENTA_COMERCIO + "') AND dtt_movifecha = CURRENT_DATE") >= 2);
        p.esperar("QR06 importe negativo", "MOV-001", enviar("PagoQRWS", alan, pagar(QR_VALIDO, CUENTA_USD, "-1", nueva())));
        p.esperar("QR06 importe cero", "MOV-001", enviar("PagoQRWS", alan, pagar(QR_VALIDO, CUENTA_USD, "0", nueva())));
        p.esperar("QR08 cuenta de otro cliente (00200003)", "CTA-001",
                enviar("PagoQRWS", alan, pagar(QR_VALIDO, "00200003", "1", nueva())));
        BigDecimal antesDeRechazo = saldo(CUENTA_USD);
        p.esperar("QR10 saldo insuficiente", "MOV-002", enviar("PagoQRWS", alan,
                pagar(QR_VALIDO, CUENTA_USD, antesDeRechazo.add(BigDecimal.ONE).toPlainString(), nueva())));
        p.comprobar("QR10 el saldo no cambió", saldo(CUENTA_USD).compareTo(antesDeRechazo) == 0);
        p.esperar("QR11 pagar a un comercio inactivo", "QR-003",
                enviar("PagoQRWS", alan, pagar(QR_COMERCIO_INACTIVO, CUENTA_USD, "1", nueva())));
        p.esperar("QR12 monedas diferentes (cuenta PEN a comercio USD)", "MOV-004",
                enviar("PagoQRWS", alan, pagar(QR_VALIDO, CUENTA_PEN, "1", nueva())));

        String clave = nueva();
        BigDecimal antesDoble = saldo(CUENTA_USD);
        String primero = enviar("PagoQRWS", alan, pagar(QR_VALIDO, CUENTA_USD, "2.00", clave));
        String segundo = enviar("PagoQRWS", alan, pagar(QR_VALIDO, CUENTA_USD, "2.00", clave));
        p.comprobar("QR13 la misma clave devuelve el mismo comprobante",
                valor(primero, "referencia") != null && valor(primero, "referencia").equals(valor(segundo, "referencia")));
        p.comprobar("QR13 un solo débito", saldo(CUENTA_USD).compareTo(antesDoble.subtract(new BigDecimal("2.00"))) == 0);

        Sesion sesionAlan = new Sesion("9999", "alan", "ALAN", null, null, 0, Rol.CLIENTE, "00005");
        BigDecimal origenFalla = saldo(CUENTA_USD);
        BigDecimal comercioFalla = saldo(CUENTA_COMERCIO);
        int pagosFalla = contarFilas("SELECT COUNT(*) FROM pagos");
        ServicioPagoQR conFalla = new ServicioPagoQR(() -> {
            throw new IllegalStateException("falla simulada después del débito");
        });
        p.comprobar("QR14 la falla en el crédito interrumpe el pago (SYS-001)", PruebaConversionSOAP.lanza(
                CodigoError.SYS_001, () -> conFalla.pagarQR(sesionAlan, QR_VALIDO, CUENTA_USD, new BigDecimal("3.00"), nueva())));
        p.comprobar("QR14 rollback: el débito también se revirtió", saldo(CUENTA_USD).compareTo(origenFalla) == 0
                && saldo(CUENTA_COMERCIO).compareTo(comercioFalla) == 0
                && contarFilas("SELECT COUNT(*) FROM pagos") == pagosFalla);

        System.out.println("-- Comprobante e historial (RF-17, RF-18) --");
        String historial = enviar("PagoQRWS", alan, "<ws:historialPagos/>");
        p.comprobar("QR15 el historial contiene el pago " + referencia, historial.contains(referencia));
        p.esperar("QR16 el dueño ve su comprobante", "OK-000", enviar("PagoQRWS", alan, comprobante(referencia)));
        p.esperar("QR16 otro cliente (eric) no lo ve", "CTA-001", enviar("PagoQRWS", eric, comprobante(referencia)));

        System.out.println("-- Administración y cobros (RF-13, RF-14, RF-19) --");
        String generado = enviar("PagoQRWS", cajero, "<ws:generarQR><idEstablecimiento>1</idEstablecimiento></ws:generarQR>");
        p.esperar("el cajero genera un QR para Los Andes", "OK-000", generado);
        String idNuevo = valor(generado, "id");
        p.esperar("no se genera QR para un comercio inactivo", "QR-003", enviar("PagoQRWS", cajero,
                "<ws:generarQR><idEstablecimiento>2</idEstablecimiento></ws:generarQR>"));
        String imagen = enviar("PagoQRWS", cajero, "<ws:obtenerImagenQR><idQr>" + idNuevo + "</idQr></ws:obtenerImagenQR>");
        p.comprobar("imagen PNG en base64 del QR nuevo", valor(imagen, "imagenQR") != null
                && valor(imagen, "imagenQR").startsWith("iVBOR"));
        p.esperar("desactivar el QR nuevo", "OK-000", enviar("PagoQRWS", cajero,
                "<ws:cambiarEstadoQR><idQr>" + idNuevo + "</idQr><estado>INACTIVO</estado></ws:cambiarEstadoQR>"));
        p.esperar("la imagen de un QR inactivo no se entrega", "QR-002", enviar("PagoQRWS", cajero,
                "<ws:obtenerImagenQR><idQr>" + idNuevo + "</idQr></ws:obtenerImagenQR>"));
        String cobrosCajero = enviar("PagoQRWS", cajero, "<ws:cobrosRecibidos/>");
        p.comprobar("el cajero ve los cobros de los 3 comercios", contar(cobrosCajero, "establecimiento") == 3
                && cobrosCajero.contains(referencia));
        String laronda = token("CLIENTE", "laronda", CLAVE);
        String cobrosRonda = enviar("PagoQRWS", laronda, "<ws:cobrosRecibidos/>");
        p.comprobar("laronda solo ve Cafetería La Ronda y sus 4 cobros",
                contar(cobrosRonda, "establecimiento") == 1 && cobrosRonda.contains("PQR-20261124-RONDA1")
                && !cobrosRonda.contains(referencia));
        p.comprobar("alan no tiene comercios: lista vacía",
                contar(enviar("PagoQRWS", alan, "<ws:cobrosRecibidos/>"), "establecimiento") == 0);
        p.comprobar("Cuadre: saldo y contador OK en todas las cuentas", cuentasDescuadradas() == 0);
        p.terminar();
    }

    private static String validar(String contenido) {
        return "<ws:validarQR><contenido>" + contenido + "</contenido></ws:validarQR>";
    }

    private static String pagar(String qr, String cuenta, String importe, String clave) {
        return "<ws:pagarQR><tokenQR>" + qr + "</tokenQR><cuentaOrigen>" + cuenta + "</cuentaOrigen><importe>"
                + importe + "</importe><claveIdempotencia>" + clave + "</claveIdempotencia></ws:pagarQR>";
    }

    private static String comprobante(String referencia) {
        return "<ws:consultarComprobante><referencia>" + referencia + "</referencia></ws:consultarComprobante>";
    }

    private static String nueva() {
        return UUID.randomUUID().toString();
    }
}
