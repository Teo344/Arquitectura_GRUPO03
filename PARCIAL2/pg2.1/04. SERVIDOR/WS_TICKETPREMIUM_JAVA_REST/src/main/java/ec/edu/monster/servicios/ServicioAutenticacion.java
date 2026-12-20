package ec.edu.monster.servicios;

import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.seguridad.GestorToken;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.SesionDto;
import ec.edu.monster.vista.SolicitudClienteDto;
import ec.edu.monster.vista.SolicitudLoginDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Inicio y cierre de sesión. La contraseña se compara con el hash BCrypt de Clientes.PasswordHash.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioAutenticacion {

    private static final int COSTO_BCRYPT = 11;

    private final ClienteDao clienteDao = new ClienteDao();

    @Inject
    private GestorToken gestorToken;
    @Inject
    private ServicioCatalogo catalogo;

    public SesionDto iniciarSesion(SolicitudLoginDto solicitud) {
        String usuario = solicitud.usuario == null ? "" : solicitud.usuario.strip();
        String clave = solicitud.clave == null ? "" : solicitud.clave;
        if (usuario.isEmpty() || usuario.length() > 200 || clave.isEmpty() || clave.length() > 100) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        // La intercalación de la base no distingue mayúsculas: el correo se encuentra como se escriba
        Cliente cliente = Transaccion.consultar(cn -> clienteDao.buscarPorUsuario(cn, usuario));
        if (cliente == null || !claveCorrecta(clave, cliente.passwordHash())) {
            throw new ExcepcionServicio(CodigoError.AUTH_001);
        }
        if (!cliente.activo()) {
            throw new ExcepcionServicio(CodigoError.AUTH_002);
        }
        return emitir(cliente);
    }

    /** Registro de un cliente nuevo desde cualquier cliente; queda con la sesión iniciada. */
    public SesionDto registrar(SolicitudClienteDto solicitud) {
        return emitir(catalogo.registrarCliente(solicitud));
    }

    private SesionDto emitir(Cliente cliente) {
        Sesion sesion = new Sesion(cliente.cedula(), cliente.nombreCompleto(), cliente.email(), cliente.rol());
        GestorToken.TokenEmitido emitido = gestorToken.generar(sesion);
        SesionDto dto = Mapeador.sesion(sesion);
        dto.token = emitido.token();
        dto.expiraEn = Mapeador.fecha(LocalDateTime.ofInstant(emitido.expiraEn(), ZoneOffset.UTC));
        return dto;
    }

    public void cerrarSesion(String token) {
        gestorToken.invalidar(token);
    }

    public static String hash(String clave) {
        return BCrypt.hashpw(clave, BCrypt.gensalt(COSTO_BCRYPT));
    }

    /** Un hash vacío o dañado no deja entrar (no lanza excepción). */
    private static boolean claveCorrecta(String clave, String hash) {
        try {
            return BCrypt.checkpw(clave, hash);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
