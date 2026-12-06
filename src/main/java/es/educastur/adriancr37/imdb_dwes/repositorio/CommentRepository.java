package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * IA: Repositorio Spring Data JPA para la entidad {@link Comment}.
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * IA: Comprueba si un usuario ya ha publicado algún comentario sobre una película concreta.
     *
     * @param usuarioId  identificador del usuario
     * @param peliculaId identificador de la película
     * @return {@code true} si existe al menos un comentario
     */
    boolean existsByUsuarioIdAndPeliculaId(Long usuarioId, Integer peliculaId);

    /**
     * IA: Devuelve los comentarios de una película ordenados del más reciente al más antiguo.
     *
     * @param peliculaId identificador de la película
     * @return lista de comentarios ordenados por fecha de creación descendente
     */
    List<Comment> findByPeliculaIdOrderByFechaCreadoDesc(Integer peliculaId);
}
