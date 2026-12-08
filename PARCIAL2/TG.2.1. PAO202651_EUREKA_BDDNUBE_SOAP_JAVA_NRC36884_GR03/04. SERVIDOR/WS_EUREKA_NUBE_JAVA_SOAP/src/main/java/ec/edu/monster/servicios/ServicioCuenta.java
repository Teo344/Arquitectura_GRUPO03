package ec.edu.monster.servicios;

import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.datos.MovimientoDao;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Estado;
import ec.edu.monster.modelo.Movimiento;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.seguridad.ServicioAutorizacion;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Consultas de solo lectura: datos de la cuenta (RF-03), movimientos (RF-04) y "mis cuentas" con
 * totales por moneda (RF-08). Una cuenta no activa se consulta igual y muestra su estado. El
 * cajero consulta cualquier cuenta; el cliente solo las suyas (una ajena es CTA-001).
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioCuenta {

    /** Cuentas del cliente y total por moneda ISO de las cuentas activas: {PEN=6900.00, USD=4500.00}. */
    public record MisCuentas(List<Cuenta> cuentas, Map<String, BigDecimal> totales) {
    }

    @Inject
    private ServicioValidacion validacion;

    @Inject
    private CuentaDao cuentaDao;

    @Inject
    private MovimientoDao movimientoDao;

    @Inject
    private ServicioAutorizacion autorizacion;

    public Cuenta consultarCuenta(Sesion sesion, String cuenta) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        String codigo = validacion.validarCuenta(cuenta);
        return Transacciones.consultar(cn -> {
            autorizacion.exigirCuentaPropia(cn, sesion, codigo);
            return buscar(cn, codigo);
        });
    }

    /** Una cuenta sin movimientos devuelve una lista vacía, no un error. */
    public List<Movimiento> consultarMovimientos(Sesion sesion, String cuenta) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        String codigo = validacion.validarCuenta(cuenta);
        return Transacciones.consultar(cn -> {
            autorizacion.exigirCuentaPropia(cn, sesion, codigo);
            buscar(cn, codigo);
            return movimientoDao.listar(cn, codigo);
        });
    }

    public MisCuentas listarMisCuentas(Sesion sesion) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CLIENTE);
        List<Cuenta> cuentas = Transacciones.consultar(cn -> cuentaDao.listarPorCliente(cn, sesion.codigoCliente()));
        Map<String, BigDecimal> totales = new TreeMap<>();
        for (Cuenta cuenta : cuentas) {
            if (Estado.esActivo(cuenta.estado())) {
                totales.merge(cuenta.monedaIso(), cuenta.saldo(), BigDecimal::add);
            }
        }
        return new MisCuentas(cuentas, totales);
    }

    private Cuenta buscar(Connection cn, String codigo) throws SQLException, ExcepcionServicio {
        return cuentaDao.buscar(cn, codigo).orElseThrow(() -> new ExcepcionServicio(CodigoError.CTA_001));
    }
}
