package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    List<Movie> findTop10ByOrderByValoracionDescNombreAsc();

    List<Movie> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    List<Movie> findByGeneroNombreIgnoreCaseOrderByValoracionDesc(String nombreGenero);

    @Query("""
            SELECT DISTINCT m
            FROM Movie m
            LEFT JOIN m.genero g
            WHERE (:titulo IS NULL OR LOWER(m.nombre) LIKE LOWER(CONCAT('%', :titulo, '%')))
              AND (:generoId IS NULL OR g.id = :generoId)
              AND (:yearDesde IS NULL OR m.year >= :yearDesde)
              AND (:yearHasta IS NULL OR m.year <= :yearHasta)
              AND (:valoracionMinima IS NULL OR m.valoracion >= :valoracionMinima)
            ORDER BY m.valoracion DESC, m.nombre ASC
            """)
    List<Movie> buscarPeliculas(
            @Param("titulo") String titulo,
            @Param("generoId") Integer generoId,
            @Param("yearDesde") Integer yearDesde,
            @Param("yearHasta") Integer yearHasta,
            @Param("valoracionMinima") Float valoracionMinima
    );
}
