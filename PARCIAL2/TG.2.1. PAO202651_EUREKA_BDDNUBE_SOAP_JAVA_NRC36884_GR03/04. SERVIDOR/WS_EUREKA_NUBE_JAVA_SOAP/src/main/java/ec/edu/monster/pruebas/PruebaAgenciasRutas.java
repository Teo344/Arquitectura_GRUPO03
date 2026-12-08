package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteSoapPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.contar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.token;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.valor;

import ec.edu.monster.integracion.OsrmClient;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ServicioAgencia;
import java.math.BigDecimal;

/**
 * RF-11 y RF-12 (casos MAP del taller): agencias activas y ruta calculada por el servidor con
 * OSRM (necesita internet), y el servicio directo con OSRM caído (EXT-002).
 *
 * @author carlo
 */
public class PruebaAgenciasRutas {

    /** Punto de prueba en Quito: Parque La Carolina. */
    private static final String LATITUD = "-0.1807";
    private static final String LONGITUD = "-78.4844";

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaAgenciasRutas ===");
        ClienteSoapPrueba p = new ClienteSoapPrueba();
        String cliente = token("CLIENTE", "juan", CLAVE);

        String agencias = enviar("AgenciaWS", cliente, "<ws:listarAgencias/>");
        p.esperar("MAP02 agencias activas", "OK-000", agencias);
        p.comprobar("AGE001 a AGE006 presentes (" + contar(agencias, "agencia") + ")",
                contar(agencias, "agencia") == 6 && agencias.contains("AGE001") && agencias.contains("AGE006"));
        p.comprobar("MAP04 la inactiva AGE007 no aparece", !agencias.contains("AGE007"));
        p.comprobar("MAP12 AGE008 (latitud 999) y AGE009 (0,0) se excluyen",
                !agencias.contains("AGE008") && !agencias.contains("AGE009"));

        String ruta = enviar("AgenciaWS", cliente, "<ws:calcularRuta><codigoAgencia>AGE001</codigoAgencia>"
                + "<latitud>" + LATITUD + "</latitud><longitud>" + LONGITUD + "</longitud></ws:calcularRuta>");
        p.esperar("MAP08 ruta a AGE001 (calculada por el servidor)", "OK-000", ruta);
        p.comprobar("trae alternativas con puntos y pasos en español (" + contar(ruta, "alternativa") + " alternativas)",
                contar(ruta, "alternativa") >= 1 && contar(ruta, "punto") > 1 && ruta.contains("Llegaste a la agencia"));
        p.comprobar("MAP09/MAP10 índices de la más rápida y la más corta",
                valor(ruta, "indiceMasRapida") != null && valor(ruta, "indiceMasCorta") != null);
        p.esperar("ruta a la agencia inactiva AGE007", "AGE-001", enviar("AgenciaWS", cliente,
                "<ws:calcularRuta><codigoAgencia>AGE007</codigoAgencia><latitud>" + LATITUD + "</latitud><longitud>"
                + LONGITUD + "</longitud></ws:calcularRuta>"));
        p.esperar("ruta a una agencia con coordenadas inválidas (AGE008)", "AGE-001", enviar("AgenciaWS", cliente,
                "<ws:calcularRuta><codigoAgencia>AGE008</codigoAgencia><latitud>" + LATITUD + "</latitud><longitud>"
                + LONGITUD + "</longitud></ws:calcularRuta>"));
        p.esperar("origen con latitud inválida", "DATA-001", enviar("AgenciaWS", cliente,
                "<ws:calcularRuta><codigoAgencia>AGE001</codigoAgencia><latitud>999</latitud><longitud>"
                + LONGITUD + "</longitud></ws:calcularRuta>"));

        Sesion juan = new Sesion("9999", "juan", "JUAN", null, null, 0, Rol.CLIENTE, "00023");
        ServicioAgencia sinRutas = new ServicioAgencia(new OsrmClient("http://127.0.0.1:9/"));
        p.comprobar("MAP11 OSRM caído: EXT-002", PruebaConversionSOAP.lanza(CodigoError.EXT_002,
                () -> sinRutas.calcularRuta(juan, "AGE001", new BigDecimal(LATITUD), new BigDecimal(LONGITUD))));
        p.comprobar("con OSRM caído las agencias siguen disponibles", sinRutas.listarAgencias(juan).size() == 6);
        p.terminar();
    }
}
