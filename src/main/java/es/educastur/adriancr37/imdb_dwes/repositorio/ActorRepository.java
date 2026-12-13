package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link Actor}.
 */
public interface ActorRepository extends JpaRepository<Actor, Integer> {

    /**
     * IA: Busca un actor o actriz por su nombre y apellido exactos.
     *
     * @param firstName nombre de pila del actor
     * @param lastName  apellido del actor
     * @return un {@link Optional} con el actor si existe
     */
    Optional<Actor> findByFirstNameAndLastName(String firstName, String lastName);
}
