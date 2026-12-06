package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link Genre}.
 */
public interface GenreRepository extends JpaRepository<Genre, Integer> {

    /**
     * IA: Busca un género por su nombre sin distinguir mayúsculas ni minúsculas.
     *
     * @param nombre nombre del género
     * @return un {@link Optional} con el género si existe
     */
    Optional<Genre> findByNombreIgnoreCase(String nombre);
}
