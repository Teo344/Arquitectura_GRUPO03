package ec.edu.monster.service;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import ec.edu.monster.model.TipoMovimiento;
import ec.edu.monster.repository.CuentaRepository;
import java.math.BigDecimal;

/**
 * Depósitos (RF06) y retiros (RF07) del cliente autenticado, en una sola transacción ACID:
 *
 * <ol>
 *   <li>Valida formato de cuenta e importe (fuera de la transacción).</li>
 *   <li>Bloquea la cuenta con SELECT ... FOR UPDATE (PESSIMISTIC_WRITE): dos operaciones
 *       simultáneas sobre la misma cuenta se ejecutan una después de otra.</li>
 *   <li>Exige que la cuenta exista, sea del cliente (CTA-001) y esté activa (CTA-002); en un
 *       retiro, saldo suficiente (MOV-002).</li>
 *   <li>Registra el movimiento (003 o 004, empleado 9999 Internet) con el siguiente número del
 *       contador int_cuencontmov y actualiza el saldo.</li>
 * </ol>
 * Cualquier excepción deshace TODO (JpaUtil.enTransaccion).
 */
public class TransaccionService {

    private final CuentaRepository cuentas = new CuentaRepository();
    private final Runnable puntoDeFalla;

    public TransaccionService() {
        this(() -> { });
    }

    /** Solo para pruebas: se ejecuta después de cambiar saldo y movimiento, antes del commit. */
    public TransaccionService(Runnable puntoDeFalla) {
        this.puntoDeFalla = puntoDeFalla;
    }

    public ResultadoTransaccion depositar(String codigoCliente, String codigoCuenta, BigDecimal importe) {
        return registrar(TipoTransaccion.DEPOSITO, codigoCliente, codigoCuenta, importe);
    }

    public ResultadoTransaccion retirar(String codigoCliente, String codigoCuenta, BigDecimal importe) {
        return registrar(TipoTransaccion.RETIRO, codigoCliente, codigoCuenta, importe);
    }

    public ResultadoTransaccion registrar(TipoTransaccion tipo, String codigoCliente, String codigoCuenta,
                                          BigDecimal importe) {
        String cliente = Validacion.cliente(codigoCliente);
        String codigo = Validacion.cuenta(codigoCuenta);
        BigDecimal valor = Validacion.importe(importe);

        return JpaUtil.enTransaccion(em -> {
            Cuenta cuenta = cuentas.buscarParaActualizar(em, codigo)
                    .filter(c -> c.getCliente().getCodigo().equals(cliente))
                    .orElseThrow(() -> new OperacionRechazadaException(CodigoError.CTA_001));
            if (!cuenta.isActiva()) {
                throw new OperacionRechazadaException(CodigoError.CTA_002);
            }
            BigDecimal saldoAnterior = cuenta.getSaldo();
            BigDecimal saldoNuevo;
            if (tipo == TipoTransaccion.RETIRO) {
                if (saldoAnterior.compareTo(valor) < 0) {
                    throw new OperacionRechazadaException(CodigoError.MOV_002);
                }
                saldoNuevo = saldoAnterior.subtract(valor);
            } else {
                saldoNuevo = saldoAnterior.add(valor);
                if (saldoNuevo.compareTo(Validacion.MAXIMO) > 0) {
                    throw new OperacionRechazadaException(CodigoError.MOV_001);
                }
            }
            TipoMovimiento tipoMovimiento = em.find(TipoMovimiento.class, tipo.getTipoMovimiento());
            Movimiento movimiento = new Movimiento(cuenta, tipoMovimiento, valor, Movimiento.EMPLEADO_INTERNET, null);
            cuenta.setSaldo(saldoNuevo);
            em.persist(movimiento);
            puntoDeFalla.run();
            return new ResultadoTransaccion(tipo, codigo, cuenta.getMoneda().getCodigoIso(), valor,
                    saldoAnterior, saldoNuevo, movimiento.getNumero(), movimiento.getFecha());
        });
    }
}
