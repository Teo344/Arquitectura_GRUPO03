package ec.edu.monster.servicios;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.LogSesionDao;
import ec.edu.monster.datos.UsuarioClienteDao;
import ec.edu.monster.datos.UsuarioDao;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.modelo.Estado;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.modelo.UsuarioCliente;
import ec.edu.monster.seguridad.GestorToken;
import ec.edu.monster.seguridad.GestorToken.TokenEmitido;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.seguridad.UtilHash;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Inicio (RF-01) y cierre (RF-02) de sesión de los dos actores. El login recibe el tipo:
 * <ul>
 *   <li><b>CAJERO</b>: tabla usuario con SHA-256, como TG.1.1; registra la entrada en logsession y
 *       exige una sucursal vigente (AUTH-002 si no).</li>
 *   <li><b>CLIENTE</b>: tabla usuario_cliente con BCrypt. Mismo mensaje AUTH-001 y mismo trabajo de
 *       BCrypt si el usuario no existe (no revela qué usuarios existen); 5 fallos seguidos bloquean
 *       a ese usuario 5 minutos (AUTH-004); inactivo: AUTH-002; actualiza ultimo_acceso.</li>
 * </ul>
 * El token que se emite lleva el rol, que cada operación comprueba.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioAutenticacion {

    private static final Logger LOG = Logger.getLogger(ServicioAutenticacion.class.getName());

    public static final int MAX_FALLOS = 5;
    public static final Duration BLOQUEO = Duration.ofMinutes(5);
    private static final String HASH_FICTICIO = BCrypt.hashpw("usuario-inexistente", BCrypt.gensalt(10));

    /** Intentos fallidos de clientes por usuario (en memoria, se reinicia al redesplegar). */
    private static final Map<String, Intentos> INTENTOS = new ConcurrentHashMap<>();

    private record Intentos(int fallos, Instant bloqueadoHasta) {
    }

    public record SesionIniciada(TokenEmitido token, Sesion sesion) {
    }

    @Inject
    private UsuarioDao usuarioDao;

    @Inject
    private UsuarioClienteDao usuarioClienteDao;

    @Inject
    private LogSesionDao logSesionDao;

    @Inject
    private GestorToken gestorToken;

    private Clock reloj = Clock.systemUTC();

    public SesionIniciada iniciarSesion(String tipo, String usuario, String clave, String ip, String equipo)
            throws ExcepcionServicio {
        Rol rol = Rol.de(tipo);
        if (rol == null || usuario == null || usuario.isBlank() || clave == null || clave.isEmpty()
                || usuario.length() > 50 || clave.length() > 72) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            Sesion sesion = rol == Rol.CAJERO
                    ? sesionCajero(cn, usuario.trim(), clave, ip, equipo)
                    : sesionCliente(cn, usuario.trim().toLowerCase(Locale.ROOT), clave);
            return new SesionIniciada(gestorToken.generar(sesion), sesion);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error de base de datos al iniciar sesión", e);
            throw new ExcepcionServicio(CodigoError.SYS_001, e);
        }
    }

    /** AUTH-001 no indica si falló el usuario o la clave. Sin sucursal vigente: AUTH-002. */
    private Sesion sesionCajero(Connection cn, String usuario, String clave, String ip, String equipo)
            throws SQLException, ExcepcionServicio {
        Empleado empleado = usuarioDao.buscar(cn, usuario, UtilHash.sha256(clave))
                .orElseThrow(() -> new ExcepcionServicio(CodigoError.AUTH_001));
        if (!Estado.esActivo(empleado.estado()) || empleado.codigoSucursal() == null) {
            throw new ExcepcionServicio(CodigoError.AUTH_002);
        }
        int logId = logSesionDao.registrarIngreso(cn, empleado.codigo(), ip, equipo);
        return new Sesion(empleado.codigo(), empleado.usuario(), empleado.nombre(),
                empleado.codigoSucursal(), empleado.sucursal(), logId, Rol.CAJERO, null);
    }

    private Sesion sesionCliente(Connection cn, String usuario, String clave)
            throws SQLException, ExcepcionServicio {
        Instant ahora = reloj.instant();
        Intentos previos = INTENTOS.get(usuario);
        if (previos != null && previos.bloqueadoHasta() != null && ahora.isBefore(previos.bloqueadoHasta())) {
            throw new ExcepcionServicio(CodigoError.AUTH_004);
        }
        Optional<UsuarioCliente> encontrado = usuarioClienteDao.buscar(cn, usuario);
        String hash = encontrado.map(UsuarioCliente::hashClave).orElse(HASH_FICTICIO);
        if (!verificar(clave, hash) || encontrado.isEmpty()) {
            registrarFallo(usuario, ahora);
            throw new ExcepcionServicio(CodigoError.AUTH_001);
        }
        UsuarioCliente cliente = encontrado.get();
        if (!cliente.activo()) {
            throw new ExcepcionServicio(CodigoError.AUTH_002);
        }
        INTENTOS.remove(usuario);
        usuarioClienteDao.registrarAcceso(cn, cliente.id());
        return new Sesion(Sesion.EMPLEADO_INTERNET, cliente.usuario(), cliente.nombreCliente(), null, null, 0,
                Rol.CLIENTE, cliente.codigoCliente());
    }

    private static boolean verificar(String clave, String hash) {
        try {
            return BCrypt.checkpw(clave, hash);
        } catch (IllegalArgumentException e) {
            return false; // hash mal formado en la base
        }
    }

    private static void registrarFallo(String usuario, Instant ahora) {
        INTENTOS.compute(usuario, (clave, previos) -> {
            int fallos = (previos == null || previos.bloqueadoHasta() != null ? 0 : previos.fallos()) + 1;
            return fallos >= MAX_FALLOS ? new Intentos(fallos, ahora.plus(BLOQUEO)) : new Intentos(fallos, null);
        });
    }

    /**
     * Invalida el token y, si es un cajero, registra la salida en logsession. Un token ya inválido
     * da AUTH-003.
     */
    public void cerrarSesion(String token) throws ExcepcionServicio {
        Sesion sesion = gestorToken.invalidar(token);
        if (sesion.logId() <= 0) {
            return;
        }
        try (Connection cn = ConexionBD.getInstancia().obtenerConexion()) {
            logSesionDao.registrarSalida(cn, sesion.logId(), Instant.now());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error de base de datos al cerrar sesión", e);
            throw new ExcepcionServicio(CodigoError.SYS_001, e);
        }
    }
}
