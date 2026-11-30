package ec.edu.monster.pruebas;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import ec.edu.monster.config.Configuracion;
import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Agencia;
import ec.edu.monster.model.AgenciaJson;
import ec.edu.monster.repository.AgenciaRepository;
import ec.edu.monster.service.AgenciaService;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

/**
 * Pruebas de agencias contra la base de db.properties: MAP02, MAP03, MAP04 y MAP12.
 * Los demás casos MAP (mapa, geolocalización, rutas) se prueban en el navegador.
 *
 * <pre>
 *   mvn -q compile exec:java -Dexec.mainClass=ec.edu.monster.pruebas.PruebaAgencias
 *   (o "Run File" en el IDE)
 * </pre>
 *
 * Usa una agencia de prueba con código {@value #CODIGO_PRUEBA}: la crea la primera vez y
 * después la reutiliza (no hay DELETE). Al terminar la deja INACTIVA, así no aparece en el mapa.
 */
public final class PruebaAgencias {

    static final String CODIGO_PRUEBA = "PRUEBA-MAP";
    private static final List<String> AGENCIAS_DEL_SCRIPT = List.of("AGE001", "AGE002", "AGE003", "AGE004", "AGE005", "AGE006");

    private static final AgenciaService SERVICIO = new AgenciaService();
    private static final AgenciaRepository REPOSITORIO = new AgenciaRepository();
    private static int fallas;

    private PruebaAgencias() {
    }

    public static void main(String[] args) {
        System.out.println("Base de datos: " + Configuracion.urlSinCredenciales());
        try {
            caso("MAP02 se recuperan las agencias activas (al menos 5, las del script 12)", () -> {
                List<Agencia> lista = SERVICIO.obtenerAgenciasDisponibles();
                lista.forEach(a -> System.out.printf("      %-10s %-32s %s%n", a.getCodigo(), a.getNombre(), a.getEstado()));
                List<String> codigos = codigos(lista);
                return lista.size() >= 5 && codigos.containsAll(AGENCIAS_DEL_SCRIPT)
                        && lista.stream().allMatch(Agencia::isActiva);
            });
            caso("MAP04 la agencia inactiva AGE007 no aparece", () -> !codigos(SERVICIO.obtenerAgenciasDisponibles()).contains("AGE007"));

            guardarAgenciaPrueba("-0.1807000", "-78.4678000", Agencia.ACTIVA);
            caso("MAP03 una agencia nueva aparece al volver a consultar", () ->
                    codigos(SERVICIO.obtenerAgenciasDisponibles()).contains(CODIGO_PRUEBA));

            guardarAgenciaPrueba("999", "-78.4678000", Agencia.ACTIVA);
            caso("MAP12 latitud 999 → se excluye (ver el aviso en el log)", () ->
                    !codigos(SERVICIO.obtenerAgenciasDisponibles()).contains(CODIGO_PRUEBA));

            guardarAgenciaPrueba("0", "0", Agencia.ACTIVA);
            caso("MAP12 coordenadas (0, 0) → se excluye", () ->
                    !codigos(SERVICIO.obtenerAgenciasDisponibles()).contains(CODIGO_PRUEBA));

            caso("MAP12 reglas de rango (sin base)", () ->
                    AgenciaService.problemaDeCoordenadas(new BigDecimal("-0.2"), new BigDecimal("-78.5")) == null
                    && AgenciaService.problemaDeCoordenadas(new BigDecimal("-90.1"), new BigDecimal("-78.5")) != null
                    && AgenciaService.problemaDeCoordenadas(new BigDecimal("-0.2"), new BigDecimal("180.5")) != null
                    && AgenciaService.problemaDeCoordenadas(null, new BigDecimal("-78.5")) != null
                    && AgenciaService.problemaDeCoordenadas(new BigDecimal("90"), new BigDecimal("-180")) == null);

            guardarAgenciaPrueba("-0.1807000", "-78.4678000", Agencia.INACTIVA);
            caso("MAP04 la agencia de prueba INACTIVA no aparece", () ->
                    !codigos(SERVICIO.obtenerAgenciasDisponibles()).contains(CODIGO_PRUEBA));

            caso("JSON de /api/agencias sin datos internos (id, estado, fecha_registro)", () -> {
                Agencia primera = SERVICIO.obtenerAgenciasDisponibles().get(0);
                JsonObject json = new Gson().toJsonTree(AgenciaJson.de(primera)).getAsJsonObject();
                System.out.println("      " + json);
                return json.has("codigo") && json.has("latitud") && json.has("longitud")
                        && !json.has("id") && !json.has("idAgencia") && !json.has("estado") && !json.has("fechaRegistro");
            });
        } finally {
            JpaUtil.cerrar();
        }
        System.out.println(fallas == 0 ? "PRUEBA APROBADA" : "PRUEBA FALLIDA: " + fallas + " caso(s)");
        if (fallas > 0) {
            System.exit(1);
        }
    }

    /** Crea o actualiza la agencia de prueba (sin DELETE: siempre es la misma fila). */
    private static void guardarAgenciaPrueba(String latitud, String longitud, String estado) {
        JpaUtil.ejecutarEnTransaccion(em -> {
            Agencia agencia = REPOSITORIO.buscarPorCodigo(em, CODIGO_PRUEBA).orElse(null);
            boolean nueva = agencia == null;
            if (nueva) {
                agencia = new Agencia();
                agencia.setCodigo(CODIGO_PRUEBA);
                agencia.setNombre("Agencia de prueba (PruebaAgencias)");
                agencia.setDireccion("Registro de prueba: no es una agencia real");
                agencia.setCiudad("Quito");
                agencia.setProvincia("Pichincha");
                agencia.setHorario("Prueba");
                agencia.setServicios("Prueba");
            }
            agencia.setLatitud(new BigDecimal(latitud));
            agencia.setLongitud(new BigDecimal(longitud));
            agencia.setEstado(estado);
            if (nueva) {
                em.persist(agencia); // IDENTITY: el INSERT es inmediato, por eso va con todo completo
            }
        });
    }

    private static List<String> codigos(List<Agencia> agencias) {
        return agencias.stream().map(Agencia::getCodigo).toList();
    }

    private static void caso(String nombre, Supplier<Boolean> prueba) {
        boolean ok;
        try {
            ok = prueba.get();
        } catch (RuntimeException e) {
            System.out.println("      Excepción: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            ok = false;
        }
        System.out.println((ok ? "[OK]    " : "[FALLA] ") + nombre);
        if (!ok) {
            fallas++;
        }
    }
}
