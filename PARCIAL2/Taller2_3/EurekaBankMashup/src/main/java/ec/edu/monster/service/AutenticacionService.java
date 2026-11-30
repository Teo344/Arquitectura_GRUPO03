package ec.edu.monster.service;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.controller.SesionUsuario;
import ec.edu.monster.model.UsuarioCliente;
import ec.edu.monster.repository.UsuarioClienteRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Login de clientes (RF01) contra usuario_cliente, con claves BCrypt.
 *
 * <ul>
 *   <li>Mensaje genérico (AUTH-001) para usuario inexistente o clave incorrecta, y el mismo
 *       trabajo de BCrypt en ambos casos: ni el texto ni el tiempo revelan si el usuario existe.</li>
 *   <li>Contra fuerza bruta: {@value #MAX_FALLOS} fallos seguidos bloquean ese usuario durante
 *       {@link #BLOQUEO} (AUTH-004). El contador vive en memoria; se reinicia al redesplegar.</li>
 *   <li>Un usuario inactivo recibe AUTH-002 solo si la clave es correcta.</li>
 * </ul>
 */
public class AutenticacionService {

    public static final int MAX_FALLOS = 5;
    public static final Duration BLOQUEO = Duration.ofMinutes(5);

    /** Hash de una clave aleatoria: se compara contra él cuando el usuario no existe. */
    private static final String HASH_FICTICIO = BCrypt.hashpw("usuario-inexistente", BCrypt.gensalt(10));

    /** Fallos por usuario, compartidos por todas las peticiones. */
    private static final Map<String, Intentos> INTENTOS = new ConcurrentHashMap<>();

    private record Intentos(int fallos, Instant bloqueadoHasta) {
    }

    private final UsuarioClienteRepository usuarios = new UsuarioClienteRepository();
    private final Clock reloj;

    public AutenticacionService() {
        this(Clock.systemUTC());
    }

    /** Para las pruebas (permite adelantar el reloj). */
    public AutenticacionService(Clock reloj) {
        this.reloj = reloj;
    }

    public SesionUsuario autenticar(String username, String clave) {
        String nombre = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (nombre.isEmpty() || nombre.length() > 50 || clave == null || clave.isEmpty() || clave.length() > 72) {
            throw new OperacionRechazadaException(CodigoError.DATA_001);
        }
        Instant ahora = reloj.instant();
        Intentos previos = INTENTOS.get(nombre);
        if (previos != null && previos.bloqueadoHasta() != null && ahora.isBefore(previos.bloqueadoHasta())) {
            throw new OperacionRechazadaException(CodigoError.AUTH_004);
        }

        Optional<UsuarioCliente> encontrado = JpaUtil.consultar(em -> usuarios.buscarPorUsername(em, nombre));
        String hash = encontrado.map(UsuarioCliente::getPasswordHash).orElse(HASH_FICTICIO);
        boolean claveCorrecta = verificar(clave, hash) && encontrado.isPresent();
        if (!claveCorrecta) {
            registrarFallo(nombre, ahora);
            throw new OperacionRechazadaException(CodigoError.AUTH_001);
        }
        UsuarioCliente usuario = encontrado.get();
        if (!usuario.isActivo()) {
            throw new OperacionRechazadaException(CodigoError.AUTH_002);
        }
        INTENTOS.remove(nombre);
        JpaUtil.ejecutarEnTransaccion(em -> em.find(UsuarioCliente.class, usuario.getId()).registrarAcceso());
        return new SesionUsuario(usuario.getCliente().getCodigo(), usuario.getCliente().getNombreCompleto(),
                usuario.getRol());
    }

    private static boolean verificar(String clave, String hash) {
        try {
            return BCrypt.checkpw(clave, hash);
        } catch (IllegalArgumentException e) {
            return false; // hash mal formado en la base
        }
    }

    private void registrarFallo(String nombre, Instant ahora) {
        INTENTOS.compute(nombre, (clave, previos) -> {
            int fallos = (previos == null || previos.bloqueadoHasta() != null ? 0 : previos.fallos()) + 1;
            return fallos >= MAX_FALLOS ? new Intentos(fallos, ahora.plus(BLOQUEO)) : new Intentos(fallos, null);
        });
    }

    /** Solo para pruebas: olvida los intentos fallidos de un usuario. */
    public static void reiniciarIntentos(String username) {
        INTENTOS.remove(username.toLowerCase(Locale.ROOT));
    }
}
