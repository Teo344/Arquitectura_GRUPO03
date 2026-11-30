package ec.edu.monster.service;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Cliente;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import ec.edu.monster.repository.ClienteRepository;
import ec.edu.monster.repository.CuentaRepository;
import ec.edu.monster.repository.MovimientoRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Consultas del cliente autenticado (RF02 a RF05 y RF10). El código de cliente SIEMPRE viene de
 * la sesión, nunca del formulario: un cliente solo ve sus propias cuentas. Una cuenta ajena se
 * informa como inexistente (CTA-001) para no revelar que existe.
 */
public class CuentaService {

    private final ClienteRepository clientes = new ClienteRepository();
    private final CuentaRepository cuentas = new CuentaRepository();
    private final MovimientoRepository movimientos = new MovimientoRepository();

    /** RF02: datos del cliente. */
    public Cliente datosCliente(String codigoCliente) {
        return JpaUtil.consultar(em -> clientes.buscar(em, codigoCliente))
                .orElseThrow(() -> new OperacionRechazadaException(CodigoError.DATA_001));
    }

    /** RF03: todas las cuentas del cliente (también las canceladas), con su moneda. */
    public List<Cuenta> cuentasDelCliente(String codigoCliente) {
        return JpaUtil.consultar(em -> cuentas.listarPorCliente(em, codigoCliente));
    }

    /** Cuentas activas del cliente: las que se pueden usar en depósitos, retiros y pagos. */
    public List<Cuenta> cuentasActivas(String codigoCliente) {
        return cuentasDelCliente(codigoCliente).stream().filter(Cuenta::isActiva).toList();
    }

    /** RF04: una cuenta del cliente con su saldo. */
    public Cuenta cuentaDelCliente(String codigoCliente, String codigoCuenta) {
        String cuenta = Validacion.cuenta(codigoCuenta);
        return JpaUtil.consultar(em -> cuentaPropia(em, codigoCliente, cuenta));
    }

    /** RF05 / RF10: movimientos de una cuenta del cliente, del más reciente al más antiguo. */
    public List<Movimiento> movimientos(String codigoCliente, String codigoCuenta) {
        String cuenta = Validacion.cuenta(codigoCuenta);
        return JpaUtil.consultar(em -> {
            cuentaPropia(em, codigoCliente, cuenta);
            return movimientos.listarPorCuenta(em, cuenta);
        });
    }

    /** Últimos movimientos de todas las cuentas del cliente (dashboard). */
    public List<Movimiento> ultimosMovimientos(String codigoCliente, int limite) {
        return JpaUtil.consultar(em -> movimientos.ultimosDelCliente(em, codigoCliente, limite));
    }

    /** Saldo total por moneda ISO de las cuentas activas: {PEN=6900.00, USD=4500.00}. */
    public static Map<String, BigDecimal> totalesPorMoneda(List<Cuenta> lista) {
        Map<String, BigDecimal> totales = new TreeMap<>();
        for (Cuenta cuenta : lista) {
            if (cuenta.isActiva()) {
                totales.merge(cuenta.getMoneda().getCodigoIso(), cuenta.getSaldo(), BigDecimal::add);
            }
        }
        return totales;
    }

    private Cuenta cuentaPropia(EntityManager em, String codigoCliente, String codigoCuenta) {
        return cuentas.buscarConDetalle(em, codigoCuenta)
                .filter(c -> c.getCliente().getCodigo().equals(codigoCliente))
                .orElseThrow(() -> new OperacionRechazadaException(CodigoError.CTA_001));
    }
}
