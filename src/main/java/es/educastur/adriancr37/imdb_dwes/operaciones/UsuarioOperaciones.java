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
        Optional<User> usuarioOpt = userRepository.findByUsuario("prueba");
        User usuario;
        if (usuarioOpt.isPresent()) {
            usuario = usuarioOpt.get();
        } else {
            usuario = new User("prueba", "prueba@imdb.local", "12345678", UserRole.USER);
            usuario = userRepository.save(usuario);
        }

        if (!commentRepository.existsByUsuarioIdAndPeliculaId(usuario.getId(), 207992)) {
            Optional<Movie> peliculaOpt = movieRepository.findById(207992);
            if (peliculaOpt.isEmpty()) {
                throw new IllegalArgumentException("No existe la película 207992");
            }
            Comment comentario = new Comment("Un clásico imprescindible de la ciencia ficción.", usuario, peliculaOpt.get());
            commentRepository.save(comentario);
        }

        Optional<MovieList> listaOpt = movieListRepository.findByUsuarioIdAndNombre(usuario.getId(), "Ciencia ficción");
        if (listaOpt.isEmpty()) {
            MovieList lista = new MovieList("Ciencia ficción", "Películas del género Sci-Fi", usuario);
            List<Movie> peliculasSciFi = movieRepository.findByGenerosNombreIgnoreCaseOrderByValoracionDesc("Sci-Fi");
            for (Movie pelicula : peliculasSciFi) {
                lista.getPeliculas().add(pelicula);
            }
            movieListRepository.save(lista);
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
        for (Movie pelicula : lista.getPeliculas()) {
            titulos.add(pelicula.getNombre());
        }
        Collections.sort(titulos);

        System.out.println("Lista \"" + lista.getNombre() + "\" (" + titulos.size() + " películas):");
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
        return lista.getPeliculas().size();
    }

    private MovieList buscarLista(String nombreUsuario, String nombreLista) {
        Optional<User> usuarioOpt = userRepository.findByUsuario(nombreUsuario);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe el usuario " + nombreUsuario);
        }
        Optional<MovieList> listaOpt = movieListRepository.findByUsuarioIdAndNombre(usuarioOpt.get().getId(), nombreLista);
        if (listaOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe la lista " + nombreLista);
        }
        return listaOpt.get();
    }
}
