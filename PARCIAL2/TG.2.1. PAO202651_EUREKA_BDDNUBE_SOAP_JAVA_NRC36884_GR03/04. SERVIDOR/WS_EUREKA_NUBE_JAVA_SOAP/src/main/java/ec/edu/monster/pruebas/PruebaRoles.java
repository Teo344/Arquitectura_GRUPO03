package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteSoapPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.contar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.token;

/**
 * Permisos por rol y por dueño de la cuenta (AUTH-005, CTA-001) contra el servidor desplegado.
 * Cliente: juan (00023, cuentas 00400001-00400004). Cajero: MONSTER. Deja movimientos (no hay DELETE).
 *
 * @author carlo
 */
public class PruebaRoles {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaRoles ===");
        ClienteSoapPrueba p = new ClienteSoapPrueba();
        String cliente = token("CLIENTE", "juan", CLAVE);
        String cajero = token("CAJERO", "MONSTER", CLAVE);
        p.comprobar("los dos inician sesión", cliente != null && cajero != null);

        System.out.println("-- Cliente --");
        p.esperar("depositar", "AUTH-005", enviar("TransaccionWS", cliente,
                "<ws:depositar><cuenta>00400001</cuenta><importe>10</importe></ws:depositar>"));
        p.esperar("retirar", "AUTH-005", enviar("TransaccionWS", cliente,
                "<ws:retirar><cuenta>00400001</cuenta><importe>10</importe></ws:retirar>"));
        p.esperar("consultar su cuenta 00400001", "OK-000", enviar("CuentaWS", cliente,
                "<ws:consultarCuenta><cuenta>00400001</cuenta></ws:consultarCuenta>"));
        p.esperar("consultar la cuenta ajena 00100001", "CTA-001", enviar("CuentaWS", cliente,
                "<ws:consultarCuenta><cuenta>00100001</cuenta></ws:consultarCuenta>"));
        p.esperar("movimientos de la cuenta ajena", "CTA-001", enviar("CuentaWS", cliente,
                "<ws:consultarMovimientos><cuenta>00100001</cuenta></ws:consultarMovimientos>"));
        p.esperar("transferir desde una cuenta ajena", "CTA-001", enviar("TransaccionWS", cliente,
                "<ws:transferir><cuentaOrigen>00100002</cuentaOrigen><cuentaDestino>00400001</cuentaDestino>"
                + "<importe>5</importe></ws:transferir>"));
        p.esperar("transferir desde su cuenta 00400001 a la 00400002", "OK-000", enviar("TransaccionWS", cliente,
                "<ws:transferir><cuentaOrigen>00400001</cuentaOrigen><cuentaDestino>00400002</cuentaDestino>"
                + "<importe>5</importe></ws:transferir>"));
        String mias = enviar("CuentaWS", cliente, "<ws:listarMisCuentas/>");
        p.esperar("listarMisCuentas", "OK-000", mias);
        p.comprobar("sus 4 cuentas (incluida la cancelada) y totales en PEN y USD",
                mias.contains("00400004") && mias.contains("<moneda>PEN</moneda>") && mias.contains("<moneda>USD</moneda>"));
        p.esperar("administrar comercios", "AUTH-005", enviar("PagoQRWS", cliente, "<ws:listarEstablecimientos/>"));
        p.esperar("generar un QR", "AUTH-005", enviar("PagoQRWS", cliente,
                "<ws:generarQR><idEstablecimiento>1</idEstablecimiento></ws:generarQR>"));

        System.out.println("-- Cajero --");
        p.esperar("depositar en cualquier cuenta", "OK-000", enviar("TransaccionWS", cajero,
                "<ws:depositar><cuenta>00400001</cuenta><importe>10</importe></ws:depositar>"));
        p.esperar("consultar cualquier cuenta", "OK-000", enviar("CuentaWS", cajero,
                "<ws:consultarCuenta><cuenta>00400001</cuenta></ws:consultarCuenta>"));
        p.esperar("listarMisCuentas (es del cliente)", "AUTH-005", enviar("CuentaWS", cajero, "<ws:listarMisCuentas/>"));
        p.esperar("convertirSaldos (es del cliente)", "AUTH-005", enviar("ConversionWS", cajero,
                "<ws:convertirSaldos><monedaDestino>EUR</monedaDestino></ws:convertirSaldos>"));
        p.esperar("validarQR (pagar es del cliente)", "AUTH-005", enviar("PagoQRWS", cajero,
                "<ws:validarQR><contenido>11111111-1111-4111-8111-111111111111</contenido></ws:validarQR>"));
        p.esperar("historialPagos (es del cliente)", "AUTH-005", enviar("PagoQRWS", cajero, "<ws:historialPagos/>"));
        String comercios = enviar("PagoQRWS", cajero, "<ws:listarEstablecimientos/>");
        p.esperar("listarEstablecimientos", "OK-000", comercios);
        p.comprobar("3 establecimientos con sus QR", contar(comercios, "establecimiento") == 3
                && contar(comercios, "codigoQR") >= 6);

        System.out.println("-- Sin sesión --");
        p.esperar("cualquier operación nueva sin token", "AUTH-003", enviar("AgenciaWS", null, "<ws:listarAgencias/>"));
        p.terminar();
    }
}
