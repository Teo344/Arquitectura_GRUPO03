package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.json;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.token;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;

/**
 * Permisos por rol y por dueño de la cuenta contra el servidor desplegado: AUTH-005 con 403 y
 * CTA-001 con 404 (una cuenta ajena se ve igual que una inexistente). Cliente: juan (00023, cuentas
 * 00400001-00400004). Cajero: MONSTER. Deja movimientos (no hay DELETE).
 *
 * @author carlo
 */
public class PruebaRoles {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaRoles ===");
        ClienteRestPrueba p = new ClienteRestPrueba();
        String cliente = token("CLIENTE", "juan", CLAVE);
        String cajero = token("CAJERO", "MONSTER", CLAVE);
        p.comprobar("los dos inician sesión", cliente != null && cajero != null);

        System.out.println("-- Cliente --");
        p.esperar("depositar", "AUTH-005", post(cliente, "transacciones/depositos",
                json("cuenta", "00400001", "importe", 10)));
        p.esperar("retirar", "AUTH-005", post(cliente, "transacciones/retiros",
                json("cuenta", "00400001", "importe", 10)));
        p.esperar("consultar su cuenta 00400001", "OK-000", get(cliente, "cuentas/00400001"));
        p.esperar("consultar la cuenta ajena 00100001", "CTA-001", get(cliente, "cuentas/00100001"));
        p.esperar("movimientos de la cuenta ajena", "CTA-001", get(cliente, "cuentas/00100001/movimientos"));
        p.esperar("transferir desde una cuenta ajena", "CTA-001", post(cliente, "transacciones/transferencias",
                json("cuentaOrigen", "00100002", "cuentaDestino", "00400001", "importe", 5)));
        p.esperar("transferir desde su cuenta 00400001 a la 00400002", "OK-000", post(cliente,
                "transacciones/transferencias", json("cuentaOrigen", "00400001", "cuentaDestino", "00400002",
                        "importe", 5)));
        Respuesta mias = get(cliente, "cuentas/mias");
        p.esperar("GET /cuentas/mias", "OK-000", mias);
        p.comprobar("sus 4 cuentas (incluida la cancelada) y totales en PEN y USD", mias.tamano("cuentas") == 4
                && mias.contiene("00400004") && mias.contiene("\"moneda\":\"PEN\"") && mias.contiene("\"moneda\":\"USD\""));
        p.esperar("administrar comercios", "AUTH-005", get(cliente, "comercios"));
        p.esperar("generar un QR", "AUTH-005", post(cliente, "comercios/1/qr", null));

        System.out.println("-- Cajero --");
        p.esperar("depositar en cualquier cuenta", "OK-000", post(cajero, "transacciones/depositos",
                json("cuenta", "00400001", "importe", 10)));
        p.esperar("consultar cualquier cuenta", "OK-000", get(cajero, "cuentas/00400001"));
        p.esperar("GET /cuentas/mias (es del cliente)", "AUTH-005", get(cajero, "cuentas/mias"));
        p.esperar("GET /conversion/saldos (es del cliente)", "AUTH-005", get(cajero, "conversion/saldos?destino=EUR"));
        p.esperar("POST /pagos/validar (pagar es del cliente)", "AUTH-005", post(cajero, "pagos/validar",
                json("contenido", "11111111-1111-4111-8111-111111111111")));
        p.esperar("GET /pagos (es del cliente)", "AUTH-005", get(cajero, "pagos"));
        Respuesta comercios = get(cajero, "comercios");
        p.esperar("GET /comercios", "OK-000", comercios);
        int codigos = 0;
        for (var e : comercios.arreglo("establecimientos")) {
            codigos += e.getAsJsonObject().getAsJsonArray("codigos").size();
        }
        p.comprobar("3 establecimientos con sus QR (" + codigos + ")", comercios.tamano("establecimientos") == 3
                && codigos >= 6);

        System.out.println("-- Sin sesión --");
        p.esperar("cualquier recurso nuevo sin token", "AUTH-003", get(null, "agencias"));
        p.esperar("token inventado", "AUTH-003", get("token-inventado", "agencias"));
        p.terminar();
    }
}
