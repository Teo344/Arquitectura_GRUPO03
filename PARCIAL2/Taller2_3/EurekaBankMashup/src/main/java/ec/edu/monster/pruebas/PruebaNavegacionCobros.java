package ec.edu.monster.pruebas;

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
 * Prueba de la aplicación desplegada (como un navegador): menú lateral según el rol, opción
 * actual marcada, cobros recibidos por QR del comercio y del administrador, y los usuarios de
 * prueba de los scripts 10 y 11 (clave MONSTER9).
 *
 * <p>Usa los cobros de prueba de Cafetería La Ronda (script 11). Argumento opcional: URL base.
 */
public final class PruebaNavegacionCobros {

    private static final Pattern CSRF = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"");
    private static final String CLAVE = "MONSTER9";
    private static final String[] COBROS_RONDA = {
        "PQR-20261124-RONDA1", "PQR-20261126-RONDA2", "PQR-20261128-RONDA3", "PQR-20261129-RONDA4"};

    private final String base;
    private HttpClient http;

    private PruebaNavegacionCobros(String base) {
        this.base = base;
    }

    public static void main(String[] args) throws Exception {
        new PruebaNavegacionCobros(args.length > 0 ? args[0] : "http://localhost:8080/EurekaBankMashup").ejecutar();
    }

    private void ejecutar() throws Exception {
        Comprobador c = new Comprobador();

        System.out.println("== Usuarios de prueba (clave MONSTER9) ==");
        c.comprobar("pedro (usuario inactivo) no entra: AUTH-002", !entrar("pedro") && get("/login").body().contains("AUTH-002"));
        c.comprobar("juan entra y ve su cuenta de 2,500.00 (ejemplo del PDF)",
                entrar("juan") && get("/dashboard").body().contains("USD 2,500.00"));
        c.comprobar("juan ve su cuenta CANCELADA 00400004 (CP08)",
                get("/cuentas?cuenta=00400004").body().contains("CANCELADO"));
        c.comprobar("Depósito de juan solo ofrece cuentas activas (no 00400004)",
                !get("/deposito").body().contains("value=\"00400004\""));

        System.out.println();
        System.out.println("== Menú lateral ==");
        c.comprobar("alan entra", entrar("alan"));
        String dashboard = get("/dashboard").body();
        c.comprobar("El dashboard tiene el menú lateral", dashboard.contains("class=\"menu-lateral\""));
        c.comprobar("\"Inicio\" es la opción actual en el dashboard", actual(dashboard, "/dashboard"));
        c.comprobar("\"Mis cuentas\" es la opción actual en /cuentas", actual(get("/cuentas").body(), "/cuentas"));
        c.comprobar("\"Pagar con QR\" sigue marcada en la confirmación del pago",
                actual(get("/pago/qr?token=11111111-1111-4111-8111-111111111111").body(), "/pago-qr"));
        c.comprobar("alan no es comercio: sin \"Cobros recibidos\" en el menú", !dashboard.contains("/comercio/cobros"));
        c.comprobar("alan no es admin: sin \"Administración\"", !dashboard.contains("/admin/cobros"));
        c.comprobar("El menú tiene \"Cerrar sesión\" con token CSRF",
                dashboard.contains("Cerrar sesión") && dashboard.matches("(?s).*action=\"[^\"]*/salir\".*name=\"csrf\".*"));
        c.comprobar("/comercio/cobros para alan: sin establecimientos",
                get("/comercio/cobros").body().contains("Sin establecimientos"));
        c.comprobar("/admin/cobros para alan -> 403", get("/admin/cobros").statusCode() == 403);
        c.comprobar("El login no muestra el menú", !nueva().get("/login").body().contains("menu-lateral"));

        System.out.println();
        System.out.println("== Cobros recibidos del comercio (laronda) ==");
        c.comprobar("laronda entra", entrar("laronda"));
        c.comprobar("laronda ve \"Mi comercio > Cobros recibidos\" en el menú",
                get("/dashboard").body().contains("/comercio/cobros"));
        String cobros = get("/comercio/cobros").body();
        c.comprobar("Ve sus 4 cobros de prueba", contieneTodos(cobros, COBROS_RONDA));
        c.comprobar("Solo ve Cafetería La Ronda (no Supermercado Los Andes)",
                cobros.contains("Cafetería La Ronda") && !cobros.contains("Supermercado Los Andes"));
        c.comprobar("El pagador aparece abreviado y la cuenta enmascarada",
                cobros.contains("MARIA L.") && cobros.contains("****0005") && !cobros.contains("MARIA LOPEZ VERA"));
        c.comprobar("Totales por código QR (…555555555555 y …666666666666)",
                cobros.contains("555555555555") && cobros.contains("666666666666"));
        String filtrado = get("/comercio/cobros?desde=2026-11-28&hasta=2026-11-30").body();
        c.comprobar("Filtro por fechas: solo los cobros del 28 y 29/11",
                filtrado.contains("PQR-20261128-RONDA3") && filtrado.contains("PQR-20261129-RONDA4")
                        && !filtrado.contains("PQR-20261124-RONDA1"));
        String ajeno = get("/comercio/cobros?establecimiento=1").body();
        c.comprobar("Pedir el establecimiento 1 (ajeno) no muestra sus cobros",
                !ajeno.contains("Supermercado Los Andes") && ajeno.contains("PQR-20261124-RONDA1"));
        c.comprobar("/admin/cobros para laronda -> 403", get("/admin/cobros").statusCode() == 403);

        System.out.println();
        System.out.println("== Cobros de todos los comercios (admin) ==");
        c.comprobar("admin entra", entrar("admin"));
        String admin = get("/admin/cobros").body();
        c.comprobar("admin ve los tres establecimientos",
                admin.contains("Supermercado Los Andes") && admin.contains("Ferretería El Perno")
                        && admin.contains("Cafetería La Ronda"));
        c.comprobar("admin ve el nombre completo del pagador", admin.contains("MARIA LOPEZ VERA"));
        c.comprobar("El menú de admin tiene \"Cobros de comercios\" marcada", actual(admin, "/admin/cobros"));
        c.comprobar("/admin/qr enlaza a los cobros de cada establecimiento",
                get("/admin/qr").body().contains("/admin/cobros?establecimiento=3"));

        c.terminar();
    }

    private PruebaNavegacionCobros nueva() {
        http = HttpClient.newBuilder().cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NEVER).build();
        return this;
    }

    /** Inicia sesión desde cero; true si redirige al dashboard. */
    private boolean entrar(String usuario) throws IOException, InterruptedException {
        nueva();
        Matcher m = CSRF.matcher(get("/login").body());
        String token = m.find() ? m.group(1) : "";
        HttpResponse<String> r = post("/login", "csrf=" + URLEncoder.encode(token, StandardCharsets.UTF_8)
                + "&usuario=" + usuario + "&clave=" + CLAVE);
        return r.statusCode() == 302 && r.headers().firstValue("Location").orElse("").endsWith("/dashboard");
    }

    private static boolean actual(String html, String ruta) {
        return Pattern.compile("class=\"menu-item actual\" href=\"[^\"]*" + Pattern.quote(ruta) + "\" aria-current=\"page\"")
                .matcher(html).find();
    }

    private static boolean contieneTodos(String html, String... textos) {
        for (String texto : textos) {
            if (!html.contains(texto)) {
                return false;
            }
        }
        return true;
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
}
