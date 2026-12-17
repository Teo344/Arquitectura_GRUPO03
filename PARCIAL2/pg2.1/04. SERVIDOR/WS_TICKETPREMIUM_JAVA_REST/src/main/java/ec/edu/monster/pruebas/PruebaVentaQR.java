package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.asiento;
import static ec.edu.monster.pruebas.ClienteRestPrueba.banco;
import static ec.edu.monster.pruebas.ClienteRestPrueba.delete;
import static ec.edu.monster.pruebas.ClienteRestPrueba.disponibilidad;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.libres;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.numero;
import static ec.edu.monster.pruebas.ClienteRestPrueba.objetos;
import static ec.edu.monster.pruebas.ClienteRestPrueba.ocupantes;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;
import static ec.edu.monster.pruebas.ClienteRestPrueba.precio;
import static ec.edu.monster.pruebas.ClienteRestPrueba.redondear;
import static ec.edu.monster.pruebas.ClienteRestPrueba.reservar;
import static ec.edu.monster.pruebas.ClienteRestPrueba.texto;
import static ec.edu.monster.pruebas.ClienteRestPrueba.vale;

import com.google.gson.JsonObject;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
import java.math.BigDecimal;
import java.util.List;

/**
 * Prueba de una venta con código QR: la factura queda PENDIENTE_QR, el pago la deja PAGADA una sola
 * vez y un cobro anulado en el Banco anula la factura y libera los asientos. Necesita los tres
 * servidores desplegados.
 *
 * @author carlo
 */
public class PruebaVentaQR {

    private static final String PARTIDO = "PAR-022";
    private static final String CUENTA = "10000007";

    public static void main(String[] args) {
        System.out.println("=== PruebaVentaQR ===");
        ClienteRestPrueba prueba = new ClienteRestPrueba();
        String carlos = login("1709876542", "cliente123");
        delete("carrito", carlos);
        List<String> asientos = libres(carlos, PARTIDO, 4, 2);
        int disponibles = disponibilidad(carlos, PARTIDO, 4);
        BigDecimal total = redondear(precio(carlos, PARTIDO, 4).multiply(new BigDecimal("2.30")));
        asientos.forEach(a -> reservar(carlos, a));

        Respuesta r = post("facturas", carlos, "{\"formaPago\":\"QR\"," + ocupantes(asientos) + "}");
        JsonObject factura = r.datos();
        String numero = texto(factura, "numero");
        String token = texto(factura.getAsJsonObject("qr"), "token");
        prueba.comprobar("la factura " + numero + " queda PENDIENTE_QR por " + total,
                r.ok() && texto(factura, "estado").equals("PENDIENTE_QR") && vale(factura, "total", total));
        prueba.comprobar("el QR lleva la URL de la página de pago del cliente web",
                texto(factura.getAsJsonObject("qr"), "contenidoQr").endsWith("/PagoQR/" + token));
        prueba.comprobar("los asientos quedan RESERVADOS (no vencen) y la Federación bajó 2",
                texto(asiento(carlos, PARTIDO, asientos.get(0)), "estado").equals("RESERVADO") && disponibilidad(carlos, PARTIDO, 4) == disponibles - 2);
        prueba.comprobar("el carrito queda vacío", get("carrito", carlos).datos().get("cantidad").getAsInt() == 0);

        r = get("pagos-qr/" + token, carlos);
        prueba.comprobar("el cobro: " + total + " para TicketPremium S.A., PENDIENTE", r.ok() && vale(r.datos(), "importe", total)
                && texto(r.datos(), "beneficiario").equals("TicketPremium S.A.") && texto(r.datos(), "estado").equals("PENDIENTE"));
        prueba.comprobar("la imagen del QR es un PNG", get("pagos-qr/" + token + "/imagen", carlos).tipo().equals("image/png"));

        prueba.comprobar("pagar con una cuenta de otro cliente responde 404 CTA-001", pagar(token, carlos, "10000001", "ajena").es(404, "CTA-001"));
        BigDecimal saldo = objetos(get("cuentas-bancarias", carlos).lista()).filter(c -> texto(c, "numero").equals(CUENTA))
                .map(c -> numero(c, "saldo")).findFirst().orElseThrow();
        r = pagar(token, carlos, CUENTA, "qr-" + numero);
        prueba.comprobar("el pago desde su cuenta deja la factura PAGADA y el saldo baja " + total, r.ok()
                && texto(r.datos(), "estadoFactura").equals("PAGADA") && vale(r.datos(), "saldoCuentaOrigen", saldo.subtract(total)));
        prueba.comprobar("los asientos quedan VENDIDOS", texto(asiento(carlos, PARTIDO, asientos.get(0)), "estado").equals("VENDIDO"));
        r = pagar(token, carlos, CUENTA, "qr-" + numero);
        prueba.comprobar("el reintento con la misma clave devuelve el mismo pago", r.ok() && r.datos().get("repetido").getAsBoolean());
        prueba.comprobar("otro pago del mismo cobro responde 409 QR-003", pagar(token, carlos, CUENTA, "otra-" + numero).es(409, "QR-003"));
        prueba.comprobar("la factura muestra el QR como PAGADO",
                texto(get("facturas/" + numero, carlos).datos().getAsJsonObject("qr"), "estado").equals("PAGADO"));

        // Un cobro que el Banco anula (o que vence) anula la factura
        String otro = libres(carlos, PARTIDO, 4, 1).get(0);
        reservar(carlos, otro);
        disponibles = disponibilidad(carlos, PARTIDO, 4);
        factura = post("facturas", carlos, "{\"formaPago\":\"QR\"," + ocupantes(List.of(otro)) + "}").datos();
        String numero2 = texto(factura, "numero");
        String token2 = texto(factura.getAsJsonObject("qr"), "token");
        banco("PUT", "api/cobros-qr/" + token2 + "/anular");
        r = get("facturas/" + numero2, carlos);
        prueba.comprobar("con el cobro anulado en el Banco la factura " + numero2 + " pasa a ANULADA", r.ok() && texto(r.datos(), "estado").equals("ANULADA"));
        prueba.comprobar("el asiento queda LIBRE y la Federación reintegró",
                texto(asiento(carlos, PARTIDO, otro), "estado").equals("LIBRE") && disponibilidad(carlos, PARTIDO, 4) == disponibles);
        prueba.comprobar("pagar el cobro anulado responde 409 QR-003",
                post("pagos-qr/" + token2 + "/pagar", carlos, "{\"cuentaOrigen\":\"" + CUENTA + "\"}").es(409, "QR-003"));
        prueba.comprobar("un token que no es de una factura responde 404 FAC-005", get("pagos-qr/no-existe", carlos).es(404, "FAC-005"));
        prueba.terminar();
    }

    private static Respuesta pagar(String token, String sesion, String cuenta, String clave) {
        return post("pagos-qr/" + token + "/pagar", sesion, "{\"cuentaOrigen\":\"" + cuenta + "\",\"claveIdempotencia\":\"" + clave + "\"}");
    }
}
