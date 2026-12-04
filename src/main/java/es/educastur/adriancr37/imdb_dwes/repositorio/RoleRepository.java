package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    List<Role> findByPeliculaIdOrderByCharacterNameAsc(Integer peliculaId);
    List<Role> findByActorIdOrderByPeliculaYearDesc(Integer actorId);
}