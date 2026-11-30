package ec.edu.monster.repository;

import ec.edu.monster.model.Movimiento;
import jakarta.persistence.EntityManager;
import java.util.List;

/** Consultas de movimientos. Dueña: Persona A. */
public class MovimientoRepository {

    /** Movimientos de una cuenta, del más reciente al más antiguo, con su tipo. */
    public List<Movimiento> listarPorCuenta(EntityManager em, String codigoCuenta) {
        return em.createQuery("""
                select m from Movimiento m join fetch m.tipo
                where m.id.cuentaCodigo = :cuenta
                order by m.id.numero desc""", Movimiento.class)
                .setParameter("cuenta", codigoCuenta)
                .getResultList();
    }

    /** Últimos movimientos de todas las cuentas del cliente (para el dashboard). */
    public List<Movimiento> ultimosDelCliente(EntityManager em, String codigoCliente, int limite) {
        return em.createQuery("""
                select m from Movimiento m join fetch m.tipo join fetch m.cuenta c join fetch c.moneda
                where c.cliente.codigo = :cliente
                order by m.fecha desc, m.id.cuentaCodigo, m.id.numero desc""", Movimiento.class)
                .setParameter("cliente", codigoCliente)
                .setMaxResults(limite)
                .getResultList();
    }
}
