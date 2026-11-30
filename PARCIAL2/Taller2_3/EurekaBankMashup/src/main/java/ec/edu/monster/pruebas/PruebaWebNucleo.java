package ec.edu.monster.pruebas;

import ec.edu.monster.service.CuentaService;
import java.io.IOException;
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
 * Prueba de la aplicación desplegada en Payara, como lo haría un navegador (cookies de sesión y
 * token CSRF): login real, dashboard, control de acceso, depósito completo y doble envío.
 * Usa la misma base de db.properties para verificar el contador de la cuenta.
 *
 * <p>Argumento opcional: URL base (por defecto http://localhost:8080/EurekaBankMashup).
 */
public final class PruebaWebNucleo {

    private static final Pattern CSRF = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"");

    private final HttpClient http = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    private final String base;

    private PruebaWebNucleo(String base) {
        this.base = base;
    }

    public static void main(String[] args) throws Exception {
        new PruebaWebNucleo(args.length > 0 ? args[0] : "http://localhost:8080/EurekaBankMashup").ejecutar();
    }

    private void ejecutar() throws Exception {
        Comprobador c = new Comprobador();
        HttpResponse<String> respuesta = get("/dashboard");
        c.comprobar("Sin sesión, /dashboard redirige al login", esRedireccionA(respuesta, "/login"));
        c.comprobar("Sin sesión, /movimientos redirige al login", esRedireccionA(get("/movimientos"), "/login"));

        String token = csrf(get("/login").body());
        c.comprobar("POST /login sin token CSRF -> 403", post("/login", "usuario=alan&clave=Eureka123").statusCode() == 403);
        respuesta = post("/login", "csrf=" + url(token) + "&usuario=alan&clave=incorrecta");
        c.comprobar("Clave incorrecta vuelve al login", esRedireccionA(respuesta, "/login"));
        String login = get("/login").body();
        c.comprobar("Muestra AUTH-001 y conserva el usuario",
                login.contains("AUTH-001") && login.contains("value=\"alan\""));
        respuesta = post("/login", "csrf=" + url(token) + "&usuario=alan&clave=Eureka123");
        c.comprobar("Login correcto lleva al dashboard", esRedireccionA(respuesta, "/dashboard"));

        String dashboard = get("/dashboard").body();
        c.comprobar("Dashboard: nombre, datos y cuentas del cliente",
                dashboard.contains("ALAN ALBERTO") && dashboard.contains("Documento") && dashboard.contains("00100002"));
        token = csrf(dashboard);
        c.comprobar("Movimientos de una cuenta ajena -> CTA-001",
                get("/movimientos?cuenta=00200003").body().contains("CTA-001"));
        c.comprobar("Ficha de una cuenta propia", get("/cuentas?cuenta=00100002").body().contains("Saldo disponible"));

        int contador = new CuentaService().cuentaDelCliente("00005", "00100002").getContadorMovimientos();
        respuesta = post("/transaccion/preparar", "csrf=" + url(token) + "&tipo=DEPOSITO&cuenta=00100002&importe=25.50");
        c.comprobar("Preparar depósito redirige a /deposito", esRedireccionA(respuesta, "/deposito"));
        c.comprobar("Se muestra la confirmación con el importe",
                get("/deposito").body().matches("(?s).*Confirmar depósito.*USD 25\\.50.*"));
        respuesta = post("/transaccion/registrar", "csrf=" + url(token));
        c.comprobar("Registrar redirige a /deposito", esRedireccionA(respuesta, "/deposito"));
        c.comprobar("Se muestra el comprobante", get("/deposito").body().contains("Depósito registrado"));
        post("/transaccion/registrar", "csrf=" + url(token));
        int despues = new CuentaService().cuentaDelCliente("00005", "00100002").getContadorMovimientos();
        c.comprobar("El segundo envío no repite el depósito (contador " + contador + " -> " + despues + ")",
                despues == contador + 1);

        post("/transaccion/preparar", "csrf=" + url(token) + "&tipo=RETIRO&cuenta=00100002&importe=99999999");
        c.comprobar("Retiro mayor que el saldo -> MOV-002", get("/retiro").body().contains("MOV-002"));
        post("/transaccion/preparar", "csrf=" + url(token) + "&tipo=DEPOSITO&cuenta=00200003&importe=10");
        c.comprobar("Depositar en cuenta ajena -> CTA-001", get("/deposito").body().contains("CTA-001"));

        respuesta = post("/logout", "csrf=" + url(token));
        c.comprobar("Salir redirige al login", esRedireccionA(respuesta, "/login"));
        c.comprobar("Después de salir, /dashboard pide login", esRedireccionA(get("/dashboard"), "/login"));
        c.terminar();
    }

    private HttpResponse<String> get(String ruta) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(URI.create(base + ruta)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String ruta, String formulario) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(URI.create(base + ruta))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(formulario)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static boolean esRedireccionA(HttpResponse<String> respuesta, String ruta) {
        return respuesta.statusCode() == 302
                && respuesta.headers().firstValue("Location").orElse("").endsWith(ruta);
    }

    private static String csrf(String html) {
        Matcher m = CSRF.matcher(html);
        return m.find() ? m.group(1) : "";
    }

    private static String url(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
