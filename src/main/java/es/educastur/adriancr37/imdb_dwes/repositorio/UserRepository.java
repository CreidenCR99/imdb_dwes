package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link User}.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * IA: Busca un usuario por su nombre de usuario único.
     *
     * @param username nombre de usuario
     * @return un {@link Optional} con el usuario si existe
     */
    Optional<User> findByUsername(String username);
}
