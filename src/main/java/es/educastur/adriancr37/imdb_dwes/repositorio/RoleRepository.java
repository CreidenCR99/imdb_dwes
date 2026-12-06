package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link Role}.
 */
public interface RoleRepository extends JpaRepository<Role, Integer> {

    /**
     * IA: Devuelve el reparto completo de una película ordenado por apellido y nombre del actor.
     *
     * @param peliculaId identificador de la película
     * @return lista de papeles ordenados por apellido y nombre del actor
     */
    List<Role> findByPeliculaIdOrderByActorApellidoAscActorNombreAsc(Integer peliculaId);

    /**
     * IA: Devuelve los papeles de un actor o actriz ordenados por el año de estreno de cada película.
     *
     * @param nombre   nombre de pila del actor
     * @param apellido apellido del actor
     * @return lista de papeles ordenados cronológicamente
     */
    List<Role> findByActorNombreAndActorApellidoOrderByPeliculaYearAsc(String nombre, String apellido);
}
