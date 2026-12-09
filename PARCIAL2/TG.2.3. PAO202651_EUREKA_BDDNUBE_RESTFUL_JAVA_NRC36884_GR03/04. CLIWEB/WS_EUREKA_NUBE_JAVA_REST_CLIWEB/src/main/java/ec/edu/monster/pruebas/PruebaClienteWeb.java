package ec.edu.monster.pruebas;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prueba de punta a punta del cliente web desplegado, como un navegador con cookies: sesión de
 * cajero y de cliente, protección CSRF, menú y accesos según el rol, y consultas. Solo consulta:
 * no registra depósitos, retiros, transferencias, QR ni pagos, así que no cambia datos en la BD
 * de la nube. Necesita Payara con WS_EUREKA_NUBE_JAVA_REST y este cliente desplegados.
 */
public class PruebaClienteWeb {

    private static final String URL = "http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST_CLIWEB";
    private static final Pattern CSRF = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"");

    private static HttpClient navegador;
    private static int fallidas = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaClienteWeb (EurekaBank v2, BD en la nube) ===");
        nuevoNavegador();
        HttpResponse<String> sinSesion = get("/menu");
        comprobar("sin sesión, /menu redirige al login", sinSesion.statusCode() == 302
                && sinSesion.headers().firstValue("Location").orElse("").endsWith("/login"));

        // ---- Cajero
        String csrf = token(get("/login?tipo=CAJERO").body());
        comprobar("el login trae el token CSRF", csrf != null);
        comprobar("un POST sin token CSRF da 403",
                post("/login", "tipo=CAJERO&usuario=MONSTER&clave=MONSTER9").statusCode() == 403);
        comprobar("clave incorrecta muestra AUTH-001",
                post("/login", "csrf=" + csrf + "&tipo=CAJERO&usuario=MONSTER&clave=otra").body().contains("AUTH-001"));
        HttpResponse<String> login = post("/login", "csrf=" + csrf + "&tipo=CAJERO&usuario=MONSTER&clave=MONSTER9");
        comprobar("MONSTER/MONSTER9 (cajero) redirige al menú", login.statusCode() == 302
                && login.headers().firstValue("Location").orElse("").endsWith("/menu"));
        String menu = get("/menu").body();
        comprobar("el menú del cajero muestra la sucursal y Comercios y códigos QR",
                menu.contains("Sucursal ") && menu.contains("Comercios y códigos QR"));
        comprobar("el menú del cajero no muestra Pagar con QR", !menu.contains("Pagar con QR"));
        comprobar("consultar 00100001 muestra el saldo",
                get("/consultas?modo=cuenta&cuenta=00100001").body().contains("Saldo disponible"));
        comprobar("una cuenta de 5 dígitos muestra la validación",
                get("/consultas?modo=cuenta&cuenta=12345").body().contains("debe tener exactamente 8 dígitos"));
        comprobar("la conversión USD a PEN muestra la tasa",
                get("/conversion?modo=importe&importe=100&origen=USD&destino=PEN").body().contains("Tasa"));
        comprobar("una moneda inválida muestra la validación",
                get("/conversion?modo=importe&importe=100&origen=US&destino=PEN").body().contains("código de 3 letras"));
        comprobar("las agencias se listan con el mapa", get("/agencias").body().contains("id=\"datos-mapa\""));
        comprobar("los comercios se listan", get("/comercios").statusCode() == 200);
        comprobar("el cajero no entra a /pagos (vuelve al menú)", get("/pagos").statusCode() == 302);
        comprobar("los cobros de todos los comercios se muestran", get("/cobros").body().contains("Total cobrado"));
        HttpResponse<String> salir = post("/salir", "csrf=" + csrf);
        comprobar("salir redirige al login", salir.statusCode() == 302);
        comprobar("el login informa que la sesión se cerró", get("/login").body().contains("Sesión cerrada correctamente."));

        // ---- Cliente
        nuevoNavegador();
        csrf = token(get("/login?tipo=CLIENTE").body());
        login = post("/login", "csrf=" + csrf + "&tipo=CLIENTE&usuario=juan&clave=MONSTER9");
        comprobar("juan/MONSTER9 (cliente) redirige al menú", login.statusCode() == 302);
        menu = get("/menu").body();
        comprobar("el menú del cliente muestra Pagar con QR y no Depósito",
                menu.contains("Pagar con QR") && !menu.contains("Depósito"));
        comprobar("mis cuentas muestra el total por moneda", get("/mis-cuentas").body().contains("Total en"));
        comprobar("una cuenta ajena muestra CTA-001",
                get("/consultas?modo=cuenta&cuenta=00100001").body().contains("CTA-001"));
        comprobar("el cliente solo puede transferir",
                !get("/transacciones?tipo=DEPOSITO").body().contains("Registrar depósito"));
        comprobar("mis saldos en otra moneda se muestran",
                get("/conversion?modo=saldos&destino=USD").body().contains("Total de tus cuentas activas"));
        comprobar("un QR inválido muestra el error del servidor",
                post("/pagos/validar", "csrf=" + csrf + "&contenido=EUREKABANK%7CPAY%7Cx").body().contains("(QR-"));
        comprobar("el historial de pagos se muestra", get("/pagos/historial").statusCode() == 200);
        comprobar("el cliente no entra a /comercios (vuelve al menú)", get("/comercios").statusCode() == 302);
        post("/salir", "csrf=" + csrf);
        comprobar("después de salir, /menu vuelve a pedir login", get("/menu").statusCode() == 302);

        System.out.println(fallidas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallidas + " fallas)");
    }

    private static void nuevoNavegador() {
        navegador = HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    private static String token(String html) {
        Matcher m = CSRF.matcher(html);
        return m.find() ? URLEncoder.encode(m.group(1), StandardCharsets.UTF_8) : null;
    }

    private static HttpResponse<String> get(String ruta) throws Exception {
        return navegador.send(HttpRequest.newBuilder(URI.create(URL + ruta)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static HttpResponse<String> post(String ruta, String formulario) throws Exception {
        return navegador.send(HttpRequest.newBuilder(URI.create(URL + ruta))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formulario, StandardCharsets.UTF_8)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static void comprobar(String descripcion, boolean correcto) {
        if (!correcto) {
            fallidas++;
        }
        System.out.println((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }
}
