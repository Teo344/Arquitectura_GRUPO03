package ec.edu.monster.repository;

import ec.edu.monster.model.CodigoQR;
import ec.edu.monster.model.Establecimiento;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de códigos QR y de sus establecimientos. Dueña: Persona C.
 *
 * <p>Igual que CuentaRepository, recibe el EntityManager: la transacción la decide el servicio.
 * Se usa getResultStream().findFirst() en vez de getSingleResult() para no lanzar
 * NoResultException cuando no hay fila.
 */
public class CodigoQRRepository {

    /** QR por token, con su establecimiento y la cuenta receptora del comercio. */
    public Optional<CodigoQR> buscarPorToken(EntityManager em, String token) {
        return em.createQuery("""
                select q from CodigoQR q
                join fetch q.establecimiento e
                join fetch e.cuentaReceptora
                where q.token = :token""", CodigoQR.class)
                .setParameter("token", token)
                .getResultStream()
                .findFirst();
    }

    public Optional<CodigoQR> buscar(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(CodigoQR.class, id));
    }

    /**
     * Solo el código de la cuenta del comercio dueño del QR (sin cargar la cuenta). PagoService
     * lo usa para bloquear las dos cuentas ANTES de leer sus saldos.
     */
    public Optional<String> buscarCuentaReceptora(EntityManager em, String token) {
        return em.createQuery("""
                select e.cuentaReceptora.codigo from CodigoQR q
                join q.establecimiento e
                where q.token = :token""", String.class)
                .setParameter("token", token)
                .getResultStream()
                .findFirst();
    }

    /** Todos los QR con su establecimiento (pantalla de administración). */
    public List<CodigoQR> listar(EntityManager em) {
        return em.createQuery("""
                select q from CodigoQR q
                join fetch q.establecimiento e
                order by e.nombre, q.id desc""", CodigoQR.class)
                .getResultList();
    }

    public boolean existeToken(EntityManager em, String token) {
        return em.createQuery("select count(q) from CodigoQR q where q.token = :token", Long.class)
                .setParameter("token", token)
                .getSingleResult() > 0;
    }

    /** Establecimientos con su cuenta receptora, ordenados por nombre. */
    public List<Establecimiento> listarEstablecimientos(EntityManager em) {
        return em.createQuery("""
                select e from Establecimiento e
                join fetch e.cuentaReceptora
                order by e.nombre""", Establecimiento.class)
                .getResultList();
    }

    public Optional<Establecimiento> buscarEstablecimiento(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Establecimiento.class, id));
    }
}
