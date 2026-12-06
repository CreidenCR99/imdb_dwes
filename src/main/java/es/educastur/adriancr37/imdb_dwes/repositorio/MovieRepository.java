package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    List<Movie> findByDirectoresIdOrderByYearAsc(Integer directorId);

    List<Movie> findByGenerosNombreIgnoreCaseOrderByValoracionDesc(String nombreGenero);

    List<Movie> findTop10ByOrderByValoracionDescNombreAsc();

    List<Movie> findByValoracionIsNullOrderByNombreAsc();

    List<Movie> findByNombreContainingIgnoreCaseOrderByNombreAsc(String texto);
}
