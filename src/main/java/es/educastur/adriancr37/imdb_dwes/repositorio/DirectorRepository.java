package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Director;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DirectorRepository extends JpaRepository<Director, Integer> {
    List<Director> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(String nombre, String apellido);
}
