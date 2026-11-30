package ec.edu.monster.repository;

import ec.edu.monster.model.Cliente;
import jakarta.persistence.EntityManager;
import java.util.Optional;

/** Consultas de clientes. Dueña: Persona A. */
public class ClienteRepository {

    public Optional<Cliente> buscar(EntityManager em, String codigoCliente) {
        return Optional.ofNullable(em.find(Cliente.class, codigoCliente));
    }
}
