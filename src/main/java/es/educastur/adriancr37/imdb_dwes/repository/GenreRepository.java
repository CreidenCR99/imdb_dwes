package es.educastur.adriancr37.imdb_dwes.repository;

import es.educastur.adriancr37.imdb_dwes.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link Genre}.
 */
public interface GenreRepository extends JpaRepository<Genre, Integer> {

    /**
     * IA: Busca un género por su nombre sin distinguir mayúsculas ni minúsculas.
     *
     * @param name nombre del género
     * @return un {@link Optional} con el género si existe
     */
    Optional<Genre> findByNameIgnoreCase(String name);

    List<Genre> findByMoviesIdOrderByNameAsc(Integer movieId);
}
