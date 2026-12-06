package es.educastur.adriancr37.imdb_dwes.app;

import es.educastur.adriancr37.imdb_dwes.modelo.Comment;
import es.educastur.adriancr37.imdb_dwes.modelo.Director;
import es.educastur.adriancr37.imdb_dwes.modelo.Movie;
import es.educastur.adriancr37.imdb_dwes.modelo.Role;
import es.educastur.adriancr37.imdb_dwes.modelo.User;
import es.educastur.adriancr37.imdb_dwes.operaciones.CatalogoOperaciones;
import es.educastur.adriancr37.imdb_dwes.operaciones.UsuarioOperaciones;
import es.educastur.adriancr37.imdb_dwes.repositorio.CommentRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.DirectorRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.MovieRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.RoleRepository;
import es.educastur.adriancr37.imdb_dwes.repositorio.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * IA: Clase de consola que implementa {@link CommandLineRunner} para ejecutar automáticamente
 * al arrancar las diez comprobaciones del modelo JPA de la entrega 1 (UT2).
 */
@Component
@RequiredArgsConstructor
public class ComprobacionConsola implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final DirectorRepository directorRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final CatalogoOperaciones catalogoOperaciones;
    private final UsuarioOperaciones usuarioOperaciones;

    /**
     * IA: Ejecuta de forma secuencial las diez comprobaciones de la entrega 1.
     *
     * @param args argumentos de arranque de la aplicación
     */
    @Override
    public void run(String... args) {
        comprobacion1();
        comprobacion2();
        comprobacion3();
        comprobacion4();
        comprobacion5();
        comprobacion6();
        comprobacion7();
        comprobacion8();
        comprobacion9();
        comprobacion10();
    }

    private void comprobacion1() {
        System.out.println("=== 1. Ficha de la película con id 207992: título, año, nota, géneros y directores ===");
        catalogoOperaciones.mostrarFichaPelicula(207992);
    }

    private void comprobacion2() {
        System.out.println("\n=== 2. Reparto de esa película: actor y papel, ordenado por apellido ===");
        List<Role> reparto = roleRepository.findByPeliculaIdOrderByActorApellidoAscActorNombreAsc(207992);
        System.out.println("Total de papeles: " + reparto.size());
        for (Role role : reparto) {
            String nombreCompleto = role.getActor().getNombre() + " " + role.getActor().getApellido();
            System.out.println("  - " + nombreCompleto + " (" + role.getRol() + ")");
        }
    }

    private void comprobacion3() {
        System.out.println("\n=== 3. Filmografía de Kevin Bacon: película, año y papel, ordenada por año ===");
        List<Role> filmografia = roleRepository.findByActorNombreAndActorApellidoOrderByPeliculaYearAsc("Kevin", "Bacon");
        System.out.println("Total de películas: " + filmografia.size());
        for (Role role : filmografia) {
            Movie pelicula = role.getPelicula();
            System.out.println("  - " + pelicula.getNombre() + " (" + pelicula.getYear() + ", " + role.getRol() + ")");
        }
    }

    private void comprobacion4() {
        System.out.println("\n=== 4. Películas de Quentin Tarantino, ordenadas por año ===");
        Optional<Director> directorOpt = directorRepository.findByNombreAndApellido("Quentin", "Tarantino");
        if (directorOpt.isEmpty()) {
            System.out.println("No se ha encontrado al director Quentin Tarantino.");
            return;
        }
        List<Movie> peliculas = movieRepository.findByDirectoresIdOrderByYearAsc(directorOpt.get().getId());
        for (Movie pelicula : peliculas) {
            System.out.println("  - " + pelicula.getNombre() + " (" + pelicula.getYear() + ")");
        }
    }

    private void comprobacion5() {
        System.out.println("\n=== 5. Películas del género Sci-Fi, de mayor a menor nota ===");
        List<Movie> peliculas = movieRepository.findByGenerosNombreIgnoreCaseOrderByValoracionDesc("Sci-Fi");
        System.out.println("Total de películas: " + peliculas.size());
        for (Movie pelicula : peliculas) {
            System.out.println("  - " + pelicula.getNombre() + " (" + pelicula.getValoracion() + ")");
        }
    }

    private void comprobacion6() {
        System.out.println("\n=== 6. Las 10 películas con mejor nota; si empatan, por título ===");
        List<Movie> top10 = movieRepository.findTop10ByOrderByValoracionDescNombreAsc();
        for (Movie pelicula : top10) {
            System.out.println("  - " + pelicula.getNombre() + " (" + pelicula.getValoracion() + ")");
        }
    }

    private void comprobacion7() {
        System.out.println("\n=== 7. Películas sin nota ===");
        List<Movie> sinNota = movieRepository.findByValoracionIsNullOrderByNombreAsc();
        for (Movie pelicula : sinNota) {
            System.out.println("  - " + pelicula.getNombre() + " (" + pelicula.getYear() + ")");
        }
    }

    private void comprobacion8() {
        System.out.println("\n=== 8. Películas cuyo título contiene «the», sin distinguir mayúsculas ===");
        List<Movie> peliculas = movieRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc("the");
        System.out.println("Total de películas: " + peliculas.size());
        for (Movie pelicula : peliculas) {
            System.out.println("  - " + pelicula.getNombre() + " (" + pelicula.getYear() + ")");
        }
    }

    private void comprobacion9() {
        System.out.println("\n=== 9. Si no existe, crear el usuario \"prueba\", un comentario suyo sobre la película 207992 y su lista «Ciencia ficción» con las películas de la comprobación 5. Después, leerlos de nuevo de la base de datos ===");
        usuarioOperaciones.crearDatosDePruebaSiNoExisten();

        Optional<User> usuarioOpt = userRepository.findByUsuario("prueba");
        if (usuarioOpt.isPresent()) {
            User usuario = usuarioOpt.get();
            System.out.println("Usuario: " + usuario.getUsuario() + " (" + usuario.getCorreo() + ")");
        }

        List<Comment> comentarios = commentRepository.findByPeliculaIdOrderByFechaCreadoDesc(207992);
        System.out.println("Comentarios de la película 207992: " + comentarios.size());
        for (Comment comentario : comentarios) {
            System.out.println("  - " + comentario.getUsuario().getUsuario() + ": " + comentario.getTexto());
        }

        usuarioOperaciones.mostrarListaDeUsuario("prueba", "Ciencia ficción");
    }

    private void comprobacion10() {
        System.out.println("\n=== 10. Crear una película de prueba con un director, un género, un papel para Kevin Bacon y un comentario del usuario prueba, y añadirla a su lista. Después, borrarla ===");
        Integer peliculaPruebaId = catalogoOperaciones.crearPeliculaDePrueba();

        int peliculasKevinAntes = roleRepository
                .findByActorNombreAndActorApellidoOrderByPeliculaYearAsc("Kevin", "Bacon").size();
        int peliculasListaAntes = usuarioOperaciones.contarPeliculasDeLista("prueba", "Ciencia ficción");
        int papelesPruebaAntes = roleRepository
                .findByPeliculaIdOrderByActorApellidoAscActorNombreAsc(peliculaPruebaId).size();
        int comentariosPruebaAntes = commentRepository
                .findByPeliculaIdOrderByFechaCreadoDesc(peliculaPruebaId).size();

        System.out.println("Antes del borrado:");
        System.out.println("  - Películas de Kevin Bacon: " + peliculasKevinAntes);
        System.out.println("  - Películas en la lista Ciencia ficción: " + peliculasListaAntes);
        System.out.println("  - Papeles de la película de prueba: " + papelesPruebaAntes);
        System.out.println("  - Comentarios de la película de prueba: " + comentariosPruebaAntes);

        catalogoOperaciones.borrarPelicula(peliculaPruebaId);

        int peliculasKevinDespues = roleRepository
                .findByActorNombreAndActorApellidoOrderByPeliculaYearAsc("Kevin", "Bacon").size();
        int peliculasListaDespues = usuarioOperaciones.contarPeliculasDeLista("prueba", "Ciencia ficción");
        boolean existePelicula = movieRepository.existsById(peliculaPruebaId);
        int papelesPruebaDespues = roleRepository
                .findByPeliculaIdOrderByActorApellidoAscActorNombreAsc(peliculaPruebaId).size();
        int comentariosPruebaDespues = commentRepository
                .findByPeliculaIdOrderByFechaCreadoDesc(peliculaPruebaId).size();

        System.out.println("Después del borrado:");
        System.out.println("  - Películas de Kevin Bacon: " + peliculasKevinDespues);
        System.out.println("  - Películas en la lista Ciencia ficción: " + peliculasListaDespues);
        System.out.println("  - ¿Existe la película de prueba?: " + existePelicula);
        System.out.println("  - Papeles de la película de prueba: " + papelesPruebaDespues);
        System.out.println("  - Comentarios de la película de prueba: " + comentariosPruebaDespues);
    }
}
