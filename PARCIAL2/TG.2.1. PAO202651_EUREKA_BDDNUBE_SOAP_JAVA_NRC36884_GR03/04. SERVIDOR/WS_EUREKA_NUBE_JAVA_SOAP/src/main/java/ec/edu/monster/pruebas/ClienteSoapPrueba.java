package ec.edu.monster.pruebas;

import ec.edu.monster.datos.ConexionBD;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utilidades de las pruebas v2: envía sobres SOAP al servidor desplegado (como las pruebas de
 * TG.1.1), extrae valores de la respuesta, cuenta los [OK]/[FALLA] y ejecuta la consulta de cuadre
 * (saldo = suma de movimientos, contador = último movimiento) contra la BD de db.properties.
 *
 * @author carlo
 */
public final class ClienteSoapPrueba {

    public static final String URL = "http://localhost:8080/WS_EUREKA_NUBE_JAVA_SOAP/";
    public static final String CLAVE = "MONSTER9";

    private int fallidas;

    public static String enviar(String servicio, String token, String operacion) throws Exception {
        String sobre = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\""
                + " xmlns:ws=\"http://wservicios.controladores.monster.edu.ec/\">"
                + "<soapenv:Header>" + (token == null ? "" : "<ws:token>" + token + "</ws:token>") + "</soapenv:Header>"
                + "<soapenv:Body>" + operacion + "</soapenv:Body></soapenv:Envelope>";
        HttpURLConnection conexion = (HttpURLConnection) URI.create(URL + servicio).toURL().openConnection();
        conexion.setRequestMethod("POST");
        conexion.setDoOutput(true);
        conexion.setConnectTimeout(8000);
        conexion.setReadTimeout(60000);
        conexion.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        conexion.getOutputStream().write(sobre.getBytes(StandardCharsets.UTF_8));
        InputStream entrada = conexion.getResponseCode() < 400 ? conexion.getInputStream() : conexion.getErrorStream();
        return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
    }

    /** Inicia sesión y devuelve el token (null si falló). */
    public static String token(String tipo, String usuario, String clave) throws Exception {
        return valor(login(tipo, usuario, clave), "token");
    }

    public static String login(String tipo, String usuario, String clave) throws Exception {
        return enviar("AutenticacionWS", null, "<ws:iniciarSesion><tipo>" + tipo + "</tipo><usuario>" + usuario
                + "</usuario><clave>" + clave + "</clave><equipo>PruebaV2</equipo></ws:iniciarSesion>");
    }

    /** Primer valor del elemento (sin namespace), o null. */
    public static String valor(String xml, String elemento) {
        Matcher m = Pattern.compile("<(?:\\w+:)?" + elemento + ">([^<]*)</(?:\\w+:)?" + elemento + ">").matcher(xml);
        return m.find() ? m.group(1) : null;
    }

    /** OK-000 en una respuesta exitosa o el código de ErrorServicio en un SOAPFault. */
    public static String codigo(String xml) {
        return valor(xml, "codigo");
    }

    public static int contar(String xml, String elemento) {
        Matcher m = Pattern.compile("<(?:\\w+:)?" + elemento + ">").matcher(xml);
        int n = 0;
        while (m.find()) {
            n++;
        }
        return n;
    }

    public void comprobar(String descripcion, boolean correcto) {
        if (!correcto) {
            fallidas++;
        }
        System.out.println((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }

    /** Comprueba que la respuesta tenga ese código (OK-000 o el del error). */
    public void esperar(String descripcion, String esperado, String respuesta) {
        String obtenido = codigo(respuesta);
        comprobar(descripcion + " -> " + obtenido, esperado.equals(obtenido));
    }

    public void terminar() {
        System.out.println(fallidas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallidas + " fallas)");
        ConexionBD.getInstancia().cerrar();
        System.exit(fallidas == 0 ? 0 : 1);
    }

    /** Número de cuentas que no cuadran (saldo o contador); 0 es lo esperado. */
    public static int cuentasDescuadradas() throws Exception {
        String sql = """
                SELECT COUNT(*) FROM (
                    SELECT c.chr_cuencodigo,
                           c.dec_cuensaldo = COALESCE(SUM(CASE t.vch_tipoaccion WHEN 'INGRESO' THEN mv.dec_moviimporte
                                                          ELSE -mv.dec_moviimporte END), 0) AS ok_saldo,
                           c.int_cuencontmov = COALESCE(MAX(mv.int_movinumero), 0) AS ok_contador
                    FROM cuenta c
                    LEFT JOIN movimiento mv ON mv.chr_cuencodigo = c.chr_cuencodigo
                    LEFT JOIN tipomovimiento t ON t.chr_tipocodigo = mv.chr_tipocodigo
                    GROUP BY c.chr_cuencodigo, c.dec_cuensaldo, c.int_cuencontmov) x
                WHERE NOT (x.ok_saldo AND x.ok_contador)""";
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion();
                Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Saldo actual de una cuenta leído directamente de la BD. */
    public static java.math.BigDecimal saldo(String cuenta) throws Exception {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion();
                Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT dec_cuensaldo FROM cuenta WHERE chr_cuencodigo = '" + cuenta + "'")) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    public static int contarFilas(String sql) throws Exception {
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion();
                Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
