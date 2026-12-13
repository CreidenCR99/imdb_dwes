package es.educastur.adriancr37.imdb_dwes.repository;

import es.educastur.adriancr37.imdb_dwes.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link Movie}.
 */
public interface MovieRepository extends JpaRepository<Movie, Integer> {

    /**
     * IA: Devuelve las películas dirigidas por un director concreto ordenadas por año ascendente.
     *
     * @param directorId identificador del director
     * @return lista de películas ordenadas por año
     */
    List<Movie> findByDirectorsIdOrderByYearAsc(Integer directorId);

    /**
     * IA: Devuelve las películas de un género concreto ordenadas de mayor a menor valoración.
     *
     * @param genreName nombre del género (sin distinguir mayúsculas)
     * @return lista de películas ordenadas por valoración descendente
     */
    List<Movie> findByGenresNameIgnoreCaseOrderByRatingDesc(String genreName);

    /**
     * IA: Devuelve las 10 películas con mejor valoración, desempatando por título ascendente.
     *
     * @return lista con las 10 películas mejor valoradas
     */
    List<Movie> findTop10ByOrderByRatingDescNameAsc();

    /**
     * IA: Devuelve las películas que no tienen valoración asignada, ordenadas alfabéticamente por título.
     *
     * @return lista de películas sin nota
     */
    List<Movie> findByRatingIsNullOrderByNameAsc();

    /**
     * IA: Busca películas cuyo título contenga un texto sin distinguir mayúsculas, ordenadas por título.
     *
     * @param text fragmento a buscar dentro del título
     * @return lista de películas coincidentes
     */
    List<Movie> findByNameContainingIgnoreCaseOrderByNameAsc(String text);

    List<Movie> findTop10ByRatingIsNotNullOrderByRatingDescNameAsc();

    List<Movie> findByDirectorIdOrderByYearAsc();
}
