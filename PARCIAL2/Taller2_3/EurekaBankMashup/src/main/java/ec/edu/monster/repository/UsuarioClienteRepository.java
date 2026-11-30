package ec.edu.monster.repository;

import ec.edu.monster.model.UsuarioCliente;
import jakarta.persistence.EntityManager;
import java.util.Optional;

/** Consultas de usuarios de la banca en línea. Dueña: Persona A. */
public class UsuarioClienteRepository {

    /** El usuario con su cliente ya cargado (para armar la sesión con el nombre). */
    public Optional<UsuarioCliente> buscarPorUsername(EntityManager em, String username) {
        return em.createQuery("""
                select u from UsuarioCliente u join fetch u.cliente
                where u.username = :username""", UsuarioCliente.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }
}
