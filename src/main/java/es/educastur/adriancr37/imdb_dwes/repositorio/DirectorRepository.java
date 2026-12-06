package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Director;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link Director}.
 */
public interface DirectorRepository extends JpaRepository<Director, Integer> {

    /**
     * IA: Busca un director o directora por su nombre y apellido exactos.
     *
     * @param nombre   nombre de pila del director
     * @param apellido apellido del director
     * @return un {@link Optional} con el director si existe
     */
    Optional<Director> findByNombreAndApellido(String nombre, String apellido);
}
