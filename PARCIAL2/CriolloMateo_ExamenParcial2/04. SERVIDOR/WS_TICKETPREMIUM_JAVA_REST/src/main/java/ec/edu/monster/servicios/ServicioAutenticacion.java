package ec.edu.monster.servicios;

import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.seguridad.GestorToken;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.vista.SesionDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Inicio y cierre de sesión. El usuario puede ser la cédula o el correo.
 *
 * @author Mateo Criollo
 */
@ApplicationScoped
public class ServicioAutenticacion {

    /** Hash de relleno: se compara igual cuando el usuario no existe, para no revelarlo por el tiempo. */
    private static final String HASH_FALSO = BCrypt.hashpw("sin-usuario", BCrypt.gensalt(10));

    private final ConexionBD bd = ConexionBD.getInstancia();

    @Inject
    private ClienteDao clienteDao;
    @Inject
    private GestorToken gestorToken;

    public SesionDto iniciar(String usuario, String clave) throws ExcepcionServicio {
        String u = ServicioValidacion.texto(usuario, "usuario", 200);
        String c = ServicioValidacion.texto(clave, "clave", 72);
        var encontrado = bd.transaccion(cn -> clienteDao.paraIngreso(cn, u));
        String hash = encontrado.map(ClienteDao.ConClave::hash).filter(h -> h.startsWith("$2")).orElse(HASH_FALSO);
        boolean valida = BCrypt.checkpw(c, hash);
        if (encontrado.isEmpty() || !valida || HASH_FALSO.equals(hash)) {
            throw new ExcepcionServicio(CodigoError.AUTH_001);
        }
        var cliente = encontrado.get().cliente();
        Sesion sesion = new Sesion(cliente.cedula(), cliente.nombreCompleto(), cliente.rol());
        GestorToken.TokenEmitido token = gestorToken.generar(sesion);
        return new SesionDto(token.token(), token.expiraEn(), sesion.cedula(), sesion.nombre(), sesion.rol());
    }

    public void cerrar(String token) {
        gestorToken.invalidar(token);
    }
}
