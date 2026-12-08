package ec.edu.monster.servicios;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.CuentaDao;
import ec.edu.monster.datos.MovimientoDao;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Estado;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.modelo.TipoMovimiento;
import ec.edu.monster.seguridad.ServicioAutorizacion;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Depósitos (RF-05), retiros (RF-06) y transferencias (RF-07). Cada
 * operación es una transacción: bloquea las cuentas, actualiza saldo y
 * contador, registra los movimientos y confirma; ante cualquier error revierte
 * todo (RN-07, RNF-008).
 *
 * <p>v2: el depósito y el retiro son SOLO de ventanilla (CAJERO): el cliente no puede depositarse
 * dinero a sí mismo (AUTH-005). La transferencia la hacen los dos, pero el cliente solo desde una
 * cuenta propia (CTA-001 si es ajena). El empleado del movimiento sale de la sesión: el cajero
 * autenticado o 9999 (Internet) para el cliente.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioTransaccion {

    private static final Logger LOG = Logger.getLogger(ServicioTransaccion.class.getName());

    /**
     * numeroMovimientoDestino solo aplica a las transferencias.
     */
    public record ResultadoTransaccion(BigDecimal nuevoSaldo, int numeroMovimiento,
            Integer numeroMovimientoDestino) {
    }

    @FunctionalInterface
    private interface OperacionTransaccional<T> {

        T ejecutar(Connection cn) throws SQLException, ExcepcionServicio;
    }

    @Inject
    private ServicioValidacion validacion;

    @Inject
    private CuentaDao cuentaDao;

    @Inject
    private MovimientoDao movimientoDao;

    @Inject
    private ServicioAutorizacion autorizacion;

    public ResultadoTransaccion depositar(Sesion sesion, String cuenta, BigDecimal importe)
            throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO);
        String codigo = validacion.validarCuenta(cuenta);
        validacion.validarImporte(importe);
        return enTransaccion(cn -> {
            Cuenta actual = bloquearActiva(cn, codigo);
            BigDecimal nuevoSaldo = actual.saldo().add(importe);
            validacion.validarMaximo(nuevoSaldo);
            int numero = registrar(cn, actual, nuevoSaldo, sesion, TipoMovimiento.DEPOSITO, importe, null);
            return new ResultadoTransaccion(nuevoSaldo, numero, null);
        });
    }

    public ResultadoTransaccion retirar(Sesion sesion, String cuenta, BigDecimal importe)
            throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO);
        String codigo = validacion.validarCuenta(cuenta);
        validacion.validarImporte(importe);
        return enTransaccion(cn -> {
            Cuenta actual = bloquearActiva(cn, codigo);
            BigDecimal nuevoSaldo = restar(actual.saldo(), importe);
            int numero = registrar(cn, actual, nuevoSaldo, sesion, TipoMovimiento.RETIRO, importe, null);
            return new ResultadoTransaccion(nuevoSaldo, numero, null);
        });
    }

    /**
     * Las dos cuentas se bloquean siempre en orden de código: así dos
     * transferencias cruzadas (A→B y B→A) no se bloquean mutuamente.
     */
    public ResultadoTransaccion transferir(Sesion sesion, String cuentaOrigen, String cuentaDestino,
            BigDecimal importe) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO, Rol.CLIENTE);
        String origen = validacion.validarCuenta(cuentaOrigen);
        String destino = validacion.validarCuenta(cuentaDestino);
        if (origen.equals(destino)) {
            throw new ExcepcionServicio(CodigoError.MOV_003);
        }
        validacion.validarImporte(importe);
        return enTransaccion(cn -> {
            autorizacion.exigirCuentaPropia(cn, sesion, origen);
            boolean origenPrimero = origen.compareTo(destino) < 0;
            Cuenta primera = bloquear(cn, origenPrimero ? origen : destino);
            Cuenta segunda = bloquear(cn, origenPrimero ? destino : origen);
            Cuenta actualOrigen = origenPrimero ? primera : segunda;
            Cuenta actualDestino = origenPrimero ? segunda : primera;

            exigirActiva(actualOrigen);
            exigirActiva(actualDestino);
            if (!actualOrigen.codigoMoneda().equals(actualDestino.codigoMoneda())) {
                throw new ExcepcionServicio(CodigoError.MOV_004);
            }
            BigDecimal saldoOrigen = restar(actualOrigen.saldo(), importe);
            BigDecimal saldoDestino = actualDestino.saldo().add(importe);
            validacion.validarMaximo(saldoDestino);

            int numeroOrigen = registrar(cn, actualOrigen, saldoOrigen, sesion,
                    TipoMovimiento.TRANSFERENCIA_SALIDA, importe, destino);
            int numeroDestino = registrar(cn, actualDestino, saldoDestino, sesion,
                    TipoMovimiento.TRANSFERENCIA_INGRESO, importe, origen);
            return new ResultadoTransaccion(saldoOrigen, numeroOrigen, numeroDestino);
        });
    }

    private <T> T enTransaccion(OperacionTransaccional<T> operacion) throws ExcepcionServicio {
        return Transacciones.enTransaccion(operacion::ejecutar);
    }

    private Cuenta bloquear(Connection cn, String codigo) throws SQLException, ExcepcionServicio {
        return cuentaDao.bloquear(cn, codigo).orElseThrow(() -> new ExcepcionServicio(CodigoError.CTA_001));
    }

    private Cuenta bloquearActiva(Connection cn, String codigo) throws SQLException, ExcepcionServicio {
        Cuenta cuenta = bloquear(cn, codigo);
        exigirActiva(cuenta);
        return cuenta;
    }

    private static void exigirActiva(Cuenta cuenta) throws ExcepcionServicio {
        if (!Estado.esActivo(cuenta.estado())) {
            throw new ExcepcionServicio(CodigoError.CTA_002);
        }
    }

    private static BigDecimal restar(BigDecimal saldo, BigDecimal importe) throws ExcepcionServicio {
        if (saldo.compareTo(importe) < 0) {
            throw new ExcepcionServicio(CodigoError.MOV_002);
        }
        return saldo.subtract(importe);
    }

    /**
     * Actualiza saldo y contador e inserta el movimiento con el número
     * siguiente. Devuelve ese número.
     */
    private int registrar(Connection cn, Cuenta cuenta, BigDecimal nuevoSaldo, Sesion sesion,
            TipoMovimiento tipo, BigDecimal importe, String referencia) throws SQLException {
        int numero = cuenta.contador() + 1;
        cuentaDao.actualizar(cn, cuenta.codigo(), nuevoSaldo, numero);
        movimientoDao.insertar(cn, cuenta.codigo(), numero, sesion.codigoEmpleado(), tipo, importe, referencia);
        return numero;
    }
}
