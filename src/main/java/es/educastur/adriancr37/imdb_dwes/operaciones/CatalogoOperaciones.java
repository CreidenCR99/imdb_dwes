package es.educastur.adriancr37.imdb_dwes.operaciones;

import es.educastur.adriancr37.imdb_dwes.modelo.Actor;
import es.educastur.adriancr37.imdb_dwes.modelo.Comment;
import es.educastur.adriancr37.imdb_dwes.modelo.Director;
import es.educastur.adriancr37.imdb_dwes.modelo.Genre;
import es.educastur.adriancr37.imdb_dwes.modelo.Movie;
import es.educastur.adriancr37.imdb_dwes.modelo.MovieList;
import es.educastur.adriancr37.imdb_dwes.modelo.Role;
import es.educastur.adriancr37.imdb_dwes.modelo.User;
import es.educastur.adriancr37.imdb_dwes.repositorio.ActorRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.CommentRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.DirectorRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.GenreRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.MovieListRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.MovieRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.RoleRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * IA: Componente con operaciones transaccionales sobre el catálogo de películas.
 * Se mantiene en un bean separado para que {@link Transactional} actúe mediante proxy
 * al ser invocado desde la clase de consola.
 */
@Component
@RequiredArgsConstructor
public class CatalogoOperaciones {

    private final MovieRepository movieRepository;
    private final DirectorRepository directorRepository;
    private final GenreRepository genreRepository;
    private final ActorRepository actorRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final MovieListRepository movieListRepository;

    /**
     * IA: Muestra por consola la ficha completa de una película (título, año, nota, géneros y directores),
     * cargando sus colecciones perezosas dentro de una transacción de solo lectura.
     *
     * @param peliculaId identificador de la película
     */
    @Transactional(readOnly = true)
    public void mostrarFichaPelicula(Integer peliculaId) {
        Optional<Movie> encontrada = movieRepository.findById(peliculaId);
        if (encontrada.isEmpty()) {
            throw new IllegalArgumentException("No existe la película " + peliculaId);
        }
        Movie pelicula = encontrada.get();

        System.out.println("Título: " + pelicula.getNombre());
        System.out.println("Año: " + pelicula.getYear());
        System.out.println("Nota: " + pelicula.getValoracion());

        List<String> nombresGeneros = new ArrayList<>();
        for (Genre genero : pelicula.getGeneros()) {
            nombresGeneros.add(genero.getNombre());
        }
        Collections.sort(nombresGeneros);
        System.out.println("Géneros: " + String.join(", ", nombresGeneros));

        List<String> nombresDirectores = new ArrayList<>();
        for (Director director : pelicula.getDirectores()) {
            nombresDirectores.add(director.getNombre() + " " + director.getApellido());
        }
        Collections.sort(nombresDirectores);
        System.out.println("Directores: " + String.join(", ", nombresDirectores));
    }

    /**
     * IA: Crea una película de prueba asociada a Quentin Tarantino, al género Sci-Fi,
     * a un papel para Kevin Bacon, a un comentario del usuario {@code prueba}
     * y a su lista «Ciencia ficción».
     *
     * @return identificador generado para la película de prueba
     */
    @Transactional
    public Integer crearPeliculaDePrueba() {
        Optional<Director> directorOpt = directorRepository.findByNombreAndApellido("Quentin", "Tarantino");
        if (directorOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe el director Quentin Tarantino");
        }
        Optional<Genre> generoOpt = genreRepository.findByNombreIgnoreCase("Sci-Fi");
        if (generoOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe el género Sci-Fi");
        }
        Optional<Actor> actorOpt = actorRepository.findByNombreAndApellido("Kevin", "Bacon");
        if (actorOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe el actor Kevin Bacon");
        }
        Optional<User> usuarioOpt = userRepository.findByUsuario("prueba");
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe el usuario prueba");
        }
        User usuario = usuarioOpt.get();

        Optional<MovieList> listaOpt = movieListRepository.findByUsuarioIdAndNombre(usuario.getId(), "Ciencia ficción");
        if (listaOpt.isEmpty()) {
            throw new IllegalArgumentException("No existe la lista Ciencia ficción");
        }

        Movie pelicula = new Movie("Película de prueba UT2", 2026, 7.5f, null);
        pelicula.getDirectores().add(directorOpt.get());
        pelicula.getGeneros().add(generoOpt.get());
        pelicula = movieRepository.save(pelicula);

        Role rol = new Role(actorOpt.get(), pelicula, "Rol de prueba");
        roleRepository.save(rol);

        Comment comentario = new Comment("Comentario de prueba", usuario, pelicula);
        commentRepository.save(comentario);

        MovieList lista = listaOpt.get();
        lista.getPeliculas().add(pelicula);
        movieListRepository.save(lista);

        return pelicula.getId();
    }

    /**
     * IA: Borra físicamente una película, quitándola primero de las listas en las que aparezca
     * y dejando que las cascadas de {@link Movie} eliminen su reparto y sus comentarios.
     *
     * @param peliculaId identificador de la película a borrar
     */
    @Transactional
    public void borrarPelicula(Integer peliculaId) {
        Optional<Movie> encontrada = movieRepository.findById(peliculaId);
        if (encontrada.isEmpty()) {
            throw new IllegalArgumentException("No existe la película " + peliculaId);
        }
        Movie pelicula = encontrada.get();

        // MovieList -> Movie es unidireccional: quitamos la película de todas las listas antes de borrarla
        List<MovieList> listas = movieListRepository.findByPeliculasId(peliculaId);
        for (MovieList lista : listas) {
            lista.getPeliculas().remove(pelicula);
            movieListRepository.save(lista);
        }

        // Las cascadas de Movie borran sus papeles y comentarios, y Hibernate limpia movies_directors y movies_genres
        movieRepository.delete(pelicula);
    }
}
