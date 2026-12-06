package es.educastur.adriancr37.imdb_dwes.operaciones;

import es.educastur.adriancr37.imdb_dwes.modelo.*;
import es.educastur.adriancr37.imdb_dwes.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
