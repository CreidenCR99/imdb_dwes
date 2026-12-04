package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.MovieList;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovieListRepository extends JpaRepository<MovieList, Long> {
    List<MovieList> findByUsuarioIdOrderByFechaCreadoDesc(Long usuarioId);
    boolean existsByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);
    void deleteByUsuarioId(Long usuarioId);
}