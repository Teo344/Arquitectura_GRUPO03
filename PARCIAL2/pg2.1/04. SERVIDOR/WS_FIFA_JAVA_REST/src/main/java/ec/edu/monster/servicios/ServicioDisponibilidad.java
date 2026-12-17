package ec.edu.monster.servicios;

import ec.edu.monster.datos.LocalidadDao;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.LocalidadPartido;
import ec.edu.monster.modelo.ResultadoDisponibilidad;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Punto 5 del PDF: decrementa la DISPONIBILIDAD cuando TicketPremium vende boletos. Cada movimiento
 * se registra con la referencia de la venta (número de factura): repetir la misma petición no
 * descuenta dos veces. Reintegrar es la compensación cuando la venta falla después.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioDisponibilidad {

    private static final String DECREMENTO = "DEC";
    private static final String REINTEGRO = "REI";

    private final LocalidadDao localidadDao = new LocalidadDao();
    private final ServicioValidacion validacion = new ServicioValidacion();

    public ResultadoDisponibilidad decrementar(String localidad, Integer cantidad, String referencia) {
        String codigo = validacion.validarCodigo(localidad);
        int n = validacion.validarCantidad(cantidad);
        String r = validacion.validarCodigo(referencia);
        return Transaccion.ejecutar(cn -> {
            LocalidadPartido actual = bloquear(cn, codigo);
            Integer previa = localidadDao.movimiento(cn, r, codigo, DECREMENTO);
            if (previa != null) {
                if (previa != n) {
                    throw new ExcepcionServicio(CodigoError.FIFA_004);
                }
                return new ResultadoDisponibilidad(actual, r, n, true);
            }
            Integer nueva = localidadDao.decrementar(cn, codigo, n);
            if (nueva == null) {
                throw new ExcepcionServicio(CodigoError.FIFA_003);
            }
            localidadDao.registrarMovimiento(cn, r, codigo, DECREMENTO, n);
            return new ResultadoDisponibilidad(actual.conDisponibilidad(nueva), r, n, false);
        });
    }

    public ResultadoDisponibilidad reintegrar(String localidad, String referencia) {
        String codigo = validacion.validarCodigo(localidad);
        String r = validacion.validarCodigo(referencia);
        return Transaccion.ejecutar(cn -> {
            LocalidadPartido actual = bloquear(cn, codigo);
            Integer vendida = localidadDao.movimiento(cn, r, codigo, DECREMENTO);
            if (vendida == null) {
                throw new ExcepcionServicio(CodigoError.FIFA_005);
            }
            if (localidadDao.movimiento(cn, r, codigo, REINTEGRO) != null) {
                return new ResultadoDisponibilidad(actual, r, vendida, true);
            }
            int nueva = localidadDao.sumar(cn, codigo, vendida);
            localidadDao.registrarMovimiento(cn, r, codigo, REINTEGRO, vendida);
            return new ResultadoDisponibilidad(actual.conDisponibilidad(nueva), r, vendida, false);
        });
    }

    private LocalidadPartido bloquear(Connection cn, String codigo) throws SQLException {
        LocalidadPartido localidad = localidadDao.buscarBloqueando(cn, codigo);
        if (localidad == null) {
            throw new ExcepcionServicio(CodigoError.FIFA_002);
        }
        return localidad;
    }
}
