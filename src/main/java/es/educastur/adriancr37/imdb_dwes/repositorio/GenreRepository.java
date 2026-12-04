package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

    Optional<Genre> findByNombreIgnoreCase(String nombre);

    @Query(value = """
            SELECT g.name, COUNT(mg.movie_id) AS total
            FROM genres g
            LEFT JOIN movies_genres mg ON mg.genre_id = g.id
            GROUP BY g.id, g.name
            ORDER BY total DESC, g.name ASC
            """, nativeQuery = true)
    List<Object[]> countPeliculasByGenero();
}
