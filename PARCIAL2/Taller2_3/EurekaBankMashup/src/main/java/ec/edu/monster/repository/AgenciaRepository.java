package ec.edu.monster.repository;

import ec.edu.monster.model.Agencia;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de agencias. Dueña: Persona B. Recibe el EntityManager: el servicio decide la
 * transacción (igual que CuentaRepository).
 */
public class AgenciaRepository {

    /** Agencias en estado ACTIVA, por nombre (MAP02 y MAP04). */
    public List<Agencia> listarActivas(EntityManager em) {
        return em.createQuery("""
                select a from Agencia a
                where a.estado = :activa
                order by a.nombre""", Agencia.class)
                .setParameter("activa", Agencia.ACTIVA)
                .getResultList();
    }

    public Optional<Agencia> buscarPorCodigo(EntityManager em, String codigo) {
        return em.createQuery("select a from Agencia a where a.codigo = :codigo", Agencia.class)
                .setParameter("codigo", codigo)
                .getResultStream()
                .findFirst();
    }
}
