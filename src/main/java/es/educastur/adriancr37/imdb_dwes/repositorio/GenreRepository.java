package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

    Optional<Genre> findByNombreIgnoreCase(String nombre);
}
