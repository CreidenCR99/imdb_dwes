package es.educastur.adriancr37.imdb_dwes.operaciones;

import es.educastur.adriancr37.imdb_dwes.modelo.Comment;
import es.educastur.adriancr37.imdb_dwes.modelo.Movie;
import es.educastur.adriancr37.imdb_dwes.modelo.MovieList;
import es.educastur.adriancr37.imdb_dwes.modelo.User;
import es.educastur.adriancr37.imdb_dwes.modelo.UserRole;
import es.educastur.adriancr37.imdb_dwes.repositorio.CommentRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.MovieListRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.MovieRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * IA: Componente con operaciones transaccionales para la gestión de usuarios,
 * comentarios y listas de películas en las comprobaciones de consola.
 */
@Component
@RequiredArgsConstructor
public class UsuarioOperaciones {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final CommentRepository commentRepository;
    private final MovieListRepository movieListRepository;

    /**
     * IA: Crea el usuario {@code prueba}, su comentario sobre la película 207992 y su lista
     * «Ciencia ficción» con las películas Sci-Fi únicamente si todavía no existen en la base de datos.
     */
    @Transactional
    public void crearDatosDePruebaSiNoExisten() {
        Optional<User> usuarioOpt = userRepository.findByUsername("prueba");
        User usuario;
        if (usuarioOpt.isPresent()) {
            usuario = usuarioOpt.get();
        } else {
            usuario = new User();
            usuario.setUsername("prueba");
            usuario.setEmail("prueba@imdb.local");
            usuario.setPassword("12345678");
            usuario.setUserRole(UserRole.USER);
            usuario = userRepository.save(usuario);
        }

        if (!commentRepository.existsByAuthorIdAndMovieId(usuario.getId(), 207992)) {
            Optional<Movie> peliculaOpt = movieRepository.findById(207992);
            if (peliculaOpt.isEmpty()) {
                throw new IllegalArgumentException("No existe la película 207992");
            }
            Comment comentario = new Comment();
            comentario.setText("Un clásico imprescindible de la ciencia ficción.");
            comentario.setAuthor(usuario);
            comentario.setMovie(peliculaOpt.get());
            commentRepository.save(comentario);
        }

        Optional<MovieList> listaOpt = movieListRepository.findByOwnerIdAndName(usuario.getId(), "Ciencia ficción");
        if (listaOpt.isEmpty()) {
            MovieList lista = new MovieList();
            lista.setName("Ciencia ficción");
            lista.setDescription("Películas del género Sci-Fi");
            lista.setOwner(usuario);
            List<Movie> peliculasSciFi = movieRepository.findByGenresNameIgnoreCaseOrderByRatingDesc("Sci-Fi");
            for (Movie pelicula : peliculasSciFi) {
                lista.getMovies().add(pelicula);
            }
            movieListRepository.save(lista);
        }
    }

    /**
     * IA: Muestra los comentarios de una película accediendo al autor dentro de una transacción.
     *
     * @param peliculaId identificador de la película
     */
    @Transactional(readOnly = true)
    public void mostrarComentariosDePelicula(Integer peliculaId) {
        List<Comment> comentarios = commentRepository.findByMovieIdOrderByCreatedAtDesc(peliculaId);
        System.out.println("Comentarios de la película " + peliculaId + ": " + comentarios.size());
        for (Comment comentario : comentarios) {
            System.out.println("  - " + comentario.getAuthor().getUsername() + ": " + comentario.getText());
        }
    }

    /**
     * IA: Imprime por consola el nombre, el total y los títulos ordenados de una lista de usuario.
     *
     * @param nombreUsuario nombre de usuario propietario de la lista
     * @param nombreLista   nombre de la lista a mostrar
     */
    @Transactional(readOnly = true)
    public void mostrarListaDeUsuario(String nombreUsuario, String nombreLista) {
        MovieList lista = buscarLista(nombreUsuario, nombreLista);

        List<String> titulos = new ArrayList<>();
        for (Movie pelicula : lista.getMovies()) {
            titulos.add(pelicula.getName());
        }
        Collections.sort(titulos);

        System.out.println("Lista \"" + lista.getName() + "\" (" + titulos.size() + " películas):");
        for (String titulo : titulos) {
            System.out.println("  - " + titulo);
        }
    }

    /**
     * IA: Devuelve cuántas películas contiene una lista concreta de un usuario.
     *
     * @param nombreUsuario nombre de usuario propietario
     * @param nombreLista   nombre de la lista
     * @return número de películas guardadas en la lista
     */
    @Transactional(readOnly = true)
    public int contarPeliculasDeLista(String nombreUsuario, String nombreLista) {
        MovieList lista = buscarLista(nombreUsuario, nombreLista);
        return lista.getMovies().size();
    }

    private MovieList buscarLista(String nombreUsuario, String nombreLista) {
        Optional<User> usuarioOpt = userRepository.findByUsername(nombreUsuario);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe el usuario " + nombreUsuario);
        }
        Optional<MovieList> listaOpt = movieListRepository.findByOwnerIdAndName(usuarioOpt.get().getId(), nombreLista);
        if (listaOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe la lista " + nombreLista);
        }
        return listaOpt.get();
    }
}
