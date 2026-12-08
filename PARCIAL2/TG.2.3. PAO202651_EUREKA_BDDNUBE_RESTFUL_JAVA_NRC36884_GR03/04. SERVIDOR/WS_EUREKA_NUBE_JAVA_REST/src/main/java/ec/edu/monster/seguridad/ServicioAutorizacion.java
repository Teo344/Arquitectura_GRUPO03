package ec.edu.monster.seguridad;

import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.servicios.ExcepcionServicio;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Autorización por rol y por dueño de la cuenta. Cada operación del núcleo la llama antes de
 * hacer nada:
 * <ul>
 *   <li>{@link #exigir}: el rol de la sesión debe estar entre los permitidos (si no, AUTH-005).</li>
 *   <li>{@link #exigirCuentaPropia}: un CLIENTE solo opera sus cuentas; una cuenta ajena se
 *       responde con CTA-001, igual que una inexistente, para no revelar qué cuentas existen.
 *       El CAJERO puede operar cualquier cuenta.</li>
 * </ul>
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioAutorizacion {

    private final CuentaDao cuentaDao;

    public ServicioAutorizacion() {
        this(new CuentaDao());
    }

    public ServicioAutorizacion(CuentaDao cuentaDao) {
        this.cuentaDao = cuentaDao;
    }

    public void exigir(Sesion sesion, Rol... permitidos) throws ExcepcionServicio {
        if (sesion == null) {
            throw new ExcepcionServicio(CodigoError.AUTH_003);
        }
        if (!Arrays.asList(permitidos).contains(sesion.rol())) {
            throw new ExcepcionServicio(CodigoError.AUTH_005);
        }
    }

    public void exigirCuentaPropia(Connection cn, Sesion sesion, String cuenta)
            throws SQLException, ExcepcionServicio {
        if (sesion.esCliente() && !cuentaDao.perteneceA(cn, cuenta, sesion.codigoCliente())) {
            throw new ExcepcionServicio(CodigoError.CTA_001);
        }
    }
}
