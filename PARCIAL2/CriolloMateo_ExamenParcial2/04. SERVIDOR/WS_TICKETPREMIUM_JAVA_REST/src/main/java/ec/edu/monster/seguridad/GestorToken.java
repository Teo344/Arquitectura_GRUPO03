package ec.edu.monster.seguridad;

import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Sesiones en memoria. Emite tokens opacos (UUID) que caducan tras
 * sesion.minutos de inactividad: cada validación correcta renueva el plazo.
 * Al reiniciar el servidor se pierden las sesiones.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class GestorToken {

    public record TokenEmitido(String token, Instant expiraEn) {
    }

    private record Entrada(Sesion sesion, Instant ultimoAcceso) {
    }

    private final Map<String, Entrada> sesiones = new ConcurrentHashMap<>();

    @Inject
    @ConfigProperty(name = "sesion.minutos")
    private long minutos;

    public TokenEmitido generar(Sesion sesion) {
        Instant ahora = Instant.now();
        sesiones.entrySet().removeIf(e -> vencida(e.getValue(), ahora));
        String token = UUID.randomUUID().toString();
        sesiones.put(token, new Entrada(sesion, ahora));
        return new TokenEmitido(token, ahora.plus(Duration.ofMinutes(minutos)));
    }

    /**
     * Devuelve la sesión del token y renueva su plazo. Ausente, desconocido o
     * vencido: AUTH-003.
     */
    public Sesion validar(String token) throws ExcepcionServicio {
        Entrada entrada = token == null ? null : sesiones.get(token.trim());
        if (entrada == null || vencida(entrada, Instant.now())) {
            if (entrada != null) {
                sesiones.remove(token.trim(), entrada);
            }
            throw new ExcepcionServicio(CodigoError.AUTH_003);
        }
        sesiones.put(token.trim(), new Entrada(entrada.sesion(), Instant.now()));
        return entrada.sesion();
    }

    public void invalidar(String token) {
        if (token != null) {
            sesiones.remove(token.trim());
        }
    }

    private boolean vencida(Entrada entrada, Instant ahora) {
        return entrada.ultimoAcceso().plus(Duration.ofMinutes(minutos)).isBefore(ahora);
    }
}
