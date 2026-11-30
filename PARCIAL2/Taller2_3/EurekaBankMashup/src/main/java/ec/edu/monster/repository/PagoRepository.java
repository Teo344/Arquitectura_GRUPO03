package ec.edu.monster.repository;

import ec.edu.monster.model.Pago;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de pagos con QR. Dueña: Persona C. Recibe el EntityManager como los demás
 * repositorios; las consultas que alimentan una vista usan JOIN FETCH porque la JSP se dibuja
 * con el EntityManager ya cerrado.
 */
public class PagoRepository {

    /** Pago registrado con esa clave de idempotencia (doble envío del mismo formulario). */
    public Optional<Pago> buscarPorClave(EntityManager em, String claveIdempotencia) {
        return em.createQuery("""
                select p from Pago p
                join fetch p.cliente
                where p.claveIdempotencia = :clave""", Pago.class)
                .setParameter("clave", claveIdempotencia)
                .getResultStream()
                .findFirst();
    }

    /** Pago con todo lo que muestra el comprobante. */
    public Optional<Pago> buscarPorReferencia(EntityManager em, String referencia) {
        return em.createQuery("""
                select p from Pago p
                join fetch p.cliente
                join fetch p.establecimiento
                join fetch p.cuentaOrigen
                where p.referencia = :referencia""", Pago.class)
                .setParameter("referencia", referencia)
                .getResultStream()
                .findFirst();
    }

    /** Pagos del cliente, el más reciente primero. */
    public List<Pago> listarPorCliente(EntityManager em, String codigoCliente) {
        return em.createQuery("""
                select p from Pago p
                join fetch p.establecimiento
                where p.cliente.codigo = :cliente
                order by p.fechaPago desc, p.id desc""", Pago.class)
                .setParameter("cliente", codigoCliente)
                .getResultList();
    }

    public boolean existeReferencia(EntityManager em, String referencia) {
        return em.createQuery("select count(p) from Pago p where p.referencia = :referencia", Long.class)
                .setParameter("referencia", referencia)
                .getSingleResult() > 0;
    }
}
