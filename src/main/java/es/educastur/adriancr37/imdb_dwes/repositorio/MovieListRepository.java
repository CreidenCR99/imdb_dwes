package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.MovieList;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
