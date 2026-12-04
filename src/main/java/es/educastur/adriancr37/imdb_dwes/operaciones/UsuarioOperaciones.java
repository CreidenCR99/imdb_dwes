package es.educastur.adriancr37.imdb_dwes.operaciones;

import lombok.RequiredArgsConstructor;
import es.educastur.adriancr37.imdb_dwes.modelo.*;
import es.educastur.adriancr37.imdb_dwes.repositorio.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Component
@RequiredArgsConstructor
public class UsuarioOperaciones {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final CommentRepository commentRepository;
    private final MovieListRepository movieListRepository;

    @Transactional
    public User prepararUsuarioDemo(String usuario, String correo) {
        userRepository.findByUsuario(usuario).ifPresent(u -> {
            commentRepository.deleteByUsuarioId(u.getId());
            movieListRepository.deleteByUsuarioId(u.getId());
            movieListRepository.flush();
            userRepository.delete(u);
            userRepository.flush();
        });
        return userRepository.save(new User(usuario, correo, "clave-demo", UserRole.USER));
    }

    @Transactional(readOnly = true)
    public int contarPeliculasDeLista(Long listaId) {
        return movieListRepository.findById(listaId).orElseThrow().getPeliculas().size();
    }

    @Transactional
    public Comment publicarComentario(Long usuarioId, Integer peliculaId, String texto) {
        User u = userRepository.findById(usuarioId).orElseThrow();
        Movie m = movieRepository.findById(peliculaId).orElseThrow();
        return commentRepository.save(new Comment(texto, u, m));
    }

    @Transactional
    public Comment editarComentario(Long comentarioId, String nuevoTexto) {
        Comment c = commentRepository.findById(comentarioId).orElseThrow();
        c.setTexto(nuevoTexto);
        return commentRepository.saveAndFlush(c); // dispara @PreUpdate
    }

    @Transactional
    public MovieList crearListaDesdePeliculas(Long usuarioId, String nombre, List<Integer> peliculaIds) {
        if (movieListRepository.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre)) {
            throw new IllegalArgumentException("Ya existe la lista: " + nombre);
        }
        User u = userRepository.findById(usuarioId).orElseThrow();
        MovieList lista = new MovieList(nombre, "Creada desde búsqueda UT2", u);
        for (Integer id : peliculaIds) {
            movieRepository.findById(id).ifPresent(lista.getPeliculas()::add);
        }
        return movieListRepository.save(lista);
    }

    @Transactional
    public void demoRollback(Long usuarioId, String nombreLista) {
        User u = userRepository.findById(usuarioId).orElseThrow();
        movieListRepository.saveAndFlush(new MovieList(nombreLista, "No debería guardarse", u));
        throw new IllegalStateException("Fallo simulado a mitad de transacción");
    }
}