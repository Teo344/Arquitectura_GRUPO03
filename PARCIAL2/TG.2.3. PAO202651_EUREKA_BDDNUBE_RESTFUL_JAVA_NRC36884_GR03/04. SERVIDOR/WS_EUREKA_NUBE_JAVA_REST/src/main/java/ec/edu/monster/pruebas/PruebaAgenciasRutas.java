package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.token;

import ec.edu.monster.integracion.OsrmClient;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;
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
    private static final String ORIGEN = "?lat=" + LATITUD + "&lon=" + LONGITUD;

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaAgenciasRutas ===");
        ClienteRestPrueba p = new ClienteRestPrueba();
        String cliente = token("CLIENTE", "juan", CLAVE);

        Respuesta agencias = get(cliente, "agencias");
        p.esperar("MAP02 agencias activas", "OK-000", agencias);
        p.comprobar("AGE001 a AGE006 presentes (" + agencias.tamano("agencias") + ")",
                agencias.tamano("agencias") == 6 && agencias.contiene("AGE001") && agencias.contiene("AGE006"));
        p.comprobar("MAP04 la inactiva AGE007 no aparece", !agencias.contiene("AGE007"));
        p.comprobar("MAP12 AGE008 (latitud 999) y AGE009 (0,0) se excluyen",
                !agencias.contiene("AGE008") && !agencias.contiene("AGE009"));

        Respuesta ruta = get(cliente, "agencias/AGE001/ruta" + ORIGEN);
        p.esperar("MAP08 ruta a AGE001 (calculada por el servidor)", "OK-000", ruta);
        int alternativas = ruta.tamano("ruta.alternativas");
        int puntos = alternativas > 0
                ? ruta.arreglo("ruta.alternativas").get(0).getAsJsonObject().getAsJsonArray("puntos").size() : 0;
        p.comprobar("trae alternativas con puntos y pasos en español (" + alternativas + " alternativas)",
                alternativas >= 1 && puntos > 1 && ruta.contiene("Llegaste a la agencia"));
        p.comprobar("MAP09/MAP10 índices de la más rápida y la más corta",
                ruta.texto("ruta.indiceMasRapida") != null && ruta.texto("ruta.indiceMasCorta") != null);
        p.esperar("ruta a la agencia inactiva AGE007", "AGE-001", get(cliente, "agencias/AGE007/ruta" + ORIGEN));
        p.esperar("ruta a una agencia con coordenadas inválidas (AGE008)", "AGE-001",
                get(cliente, "agencias/AGE008/ruta" + ORIGEN));
        p.esperar("origen con latitud inválida", "DATA-001",
                get(cliente, "agencias/AGE001/ruta?lat=999&lon=" + LONGITUD));
        p.esperar("latitud que no es número", "DATA-001", get(cliente, "agencias/AGE001/ruta?lat=abc&lon=" + LONGITUD));
        p.esperar("sin origen", "DATA-001", get(cliente, "agencias/AGE001/ruta"));

        Sesion juan = new Sesion("9999", "juan", "JUAN", null, null, 0, Rol.CLIENTE, "00023");
        ServicioAgencia sinRutas = new ServicioAgencia(new OsrmClient("http://127.0.0.1:9/"));
        p.comprobar("MAP11 OSRM caído: EXT-002", PruebaConversionREST.lanza(CodigoError.EXT_002,
                () -> sinRutas.calcularRuta(juan, "AGE001", new BigDecimal(LATITUD), new BigDecimal(LONGITUD))));
        p.comprobar("con OSRM caído las agencias siguen disponibles", sinRutas.listarAgencias(juan).size() == 6);
        p.terminar();
    }
}
