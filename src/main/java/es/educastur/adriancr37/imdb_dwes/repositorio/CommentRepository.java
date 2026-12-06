package es.educastur.adriancr37.imdb_dwes.repositorio;

import es.educastur.adriancr37.imdb_dwes.modelo.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    boolean existsByUsuarioIdAndPeliculaId(Long usuarioId, Integer peliculaId);

    List<Comment> findByPeliculaIdOrderByFechaCreadoDesc(Integer peliculaId);
}
