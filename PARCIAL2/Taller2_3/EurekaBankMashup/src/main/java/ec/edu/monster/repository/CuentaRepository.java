package ec.edu.monster.repository;

import ec.edu.monster.model.Cuenta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de cuentas. Dueña: Persona A (puede agregar métodos). Los métodos de aquí ya los
 * usan otros módulos: NO cambiar su firma.
 *
 * <p>Los repositorios reciben el EntityManager: la transacción la abre el servicio con
 * JpaUtil.enTransaccion, para que varias operaciones queden en la misma transacción.
 */
public class CuentaRepository {

    /** Cuentas del cliente (todas, incluidas las canceladas), con su moneda. */
    public List<Cuenta> listarPorCliente(EntityManager em, String codigoCliente) {
        return em.createQuery("""
                select c from Cuenta c join fetch c.moneda
                where c.cliente.codigo = :cliente
                order by c.codigo""", Cuenta.class)
                .setParameter("cliente", codigoCliente)
                .getResultList();
    }

    /** La cuenta con moneda, sucursal y cliente cargados (para mostrar su ficha). */
    public Optional<Cuenta> buscarConDetalle(EntityManager em, String codigoCuenta) {
        return em.createQuery("""
                select c from Cuenta c join fetch c.moneda join fetch c.sucursal join fetch c.cliente
                where c.codigo = :cuenta""", Cuenta.class)
                .setParameter("cuenta", codigoCuenta)
                .getResultStream()
                .findFirst();
    }

    public Optional<Cuenta> buscar(EntityManager em, String codigoCuenta) {
        return Optional.ofNullable(em.find(Cuenta.class, codigoCuenta));
    }

    /**
     * Lee la cuenta con SELECT ... FOR UPDATE (PESSIMISTIC_WRITE): ninguna otra transacción
     * puede cambiarla hasta el commit o rollback. Usar SIEMPRE antes de cambiar el saldo.
     * Si se bloquean dos cuentas, hacerlo en orden de código para evitar interbloqueos.
     */
    public Optional<Cuenta> buscarParaActualizar(EntityManager em, String codigoCuenta) {
        return Optional.ofNullable(em.find(Cuenta.class, codigoCuenta, LockModeType.PESSIMISTIC_WRITE));
    }

    /** ¿La cuenta pertenece al cliente? (para no operar cuentas ajenas). */
    public boolean perteneceA(EntityManager em, String codigoCuenta, String codigoCliente) {
        return em.createQuery("""
                select count(c) from Cuenta c
                where c.codigo = :cuenta and c.cliente.codigo = :cliente""", Long.class)
                .setParameter("cuenta", codigoCuenta)
                .setParameter("cliente", codigoCliente)
                .getSingleResult() > 0;
    }
}
