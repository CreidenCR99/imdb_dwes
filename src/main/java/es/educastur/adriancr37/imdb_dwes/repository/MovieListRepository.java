package es.educastur.adriancr37.imdb_dwes.repository;

import es.educastur.adriancr37.imdb_dwes.model.Movie;
import es.educastur.adriancr37.imdb_dwes.model.MovieList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link MovieList}.
 */
public interface MovieListRepository extends JpaRepository<MovieList, Long> {

    /**
     * IA: Busca una lista concreta de un usuario por su nombre.
     *
     * @param ownerId identificador del usuario propietario
     * @param name    nombre de la lista
     * @return un {@link Optional} con la lista si existe
     */
    Optional<MovieList> findByOwnerIdAndName(Long ownerId, String name);

    /**
     * IA: Devuelve todas las listas que contienen una película determinada.
     *
     * @param movieId identificador de la película
     * @return lista de {@link MovieList} que incluyen esa película
     */
    List<MovieList> findByMoviesId(Integer movieId);

    @Query("SELECT m FROM MovieList l JOIN l.movies m WHERE l.id = :listId ORDER BY m.name ASC")
    List<Movie> findMoviesByListIdOrderByNameAsc(@Param("listId") Long listId);
}
