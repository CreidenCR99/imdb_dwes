package es.educastur.adriancr37.imdb_dwes.app;

import lombok.RequiredArgsConstructor;
import es.educastur.adriancr37.imdb_dwes.modelo.*;
import es.educastur.adriancr37.imdb_dwes.operaciones.*;
import es.educastur.adriancr37.imdb_dwes.repositorio.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ComprobacionesConsola implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final ActorRepository actorRepository;
    private final DirectorRepository directorRepository;
    private final GenreRepository genreRepository;
    private final RoleRepository roleRepository;
    private final CommentRepository commentRepository;
    private final MovieListRepository movieListRepository;
    private final CatalogoOperaciones catalogoOperaciones;
    private final UsuarioOperaciones usuarioOperaciones;

    @Override
    public void run(String... args) {
        System.out.println("=== 1. RECUENTOS GENERALES ===");
        System.out.println("Movies: " + movieRepository.count()
                + " | Actors: " + actorRepository.count()
                + " | Directors: " + directorRepository.count()
                + " | Genres: " + genreRepository.count()
                + " | Roles: " + roleRepository.count());

        System.out.println("\n=== 2. TOP 10 PELÍCULAS ===");
        movieRepository.findTop10ByOrderByValoracionDescNombreAsc()
                .forEach(m -> System.out.println("  " + m.getValoracion() + " · " + m.getNombre() + " (" + m.getYear() + ")"));

        System.out.println("\n=== 3. BÚSQUEDA AVANZADA: SCI-FI (1980-1999) ===");
        Genre scifi = genreRepository.findByNombreIgnoreCase("Sci-Fi").orElseThrow();
        List<Movie> encontradas = movieRepository.searchPeliculas(null, scifi.getId(), 1980, 1999, null);
        encontradas.forEach(m -> System.out.println("  * " + m.getNombre() + " (" + m.getYear() + ") · " + m.getValoracion()));

        System.out.println("\n=== 4. RELACIONES LAZY DENTRO DE @Transactional ===");
        catalogoOperaciones.mostrarFichaPelicula(207992);
        catalogoOperaciones.mostrarFilmografiaDirector(78273);
        catalogoOperaciones.mostrarFilmografiaActor(393411);

        System.out.println("\n=== 5. SQL NATIVO: PELÍCULAS POR GÉNERO (TOP 5) ===");
        genreRepository.countPeliculasByGenero().stream().limit(5).forEach(fila ->
                System.out.println("  " + fila[0] + ": " + fila[1] + " películas"));

        System.out.println("\n=== 6. USUARIO, COMENTARIO, LISTA SIN DUPLICADOS Y ROLLBACK ===");
        User demo = usuarioOperaciones.prepararUsuarioDemo("demo_ut2", "demo@imdb.local");

        Comment c = usuarioOperaciones.publicarComentario(demo.getId(), 207992, "Obra maestra");
        System.out.println("Comentario creado · updatedAt = " + c.getFechaActualizado());
        c = usuarioOperaciones.editarComentario(c.getId(), "Obra maestra (editado)");
        System.out.println("Comentario editado · updatedAt != null -> " + (c.getFechaActualizado() != null));
        System.out.println("Comentarios totales en Matrix, The: "
                + commentRepository.findByPeliculaIdOrderByFechaCreadoDesc(207992).size());

        List<Integer> idsConDuplicado = List.of(10920, 207992, 254943, 207992);
        MovieList lista = usuarioOperaciones.crearListaDesdePeliculas(demo.getId(), "Sci-Fi 80-90", idsConDuplicado);
        int totalPeliculas = usuarioOperaciones.contarPeliculasDeLista(lista.getId());
        System.out.println("Lista creada: " + lista.getNombre() + " (películas únicas guardadas: " + totalPeliculas + ")");

        try {
            usuarioOperaciones.demoRollback(demo.getId(), "Lista Fantasma");
        } catch (IllegalStateException ex) {
            boolean existe = movieListRepository.existsByUsuarioIdAndNombreIgnoreCase(demo.getId(), "Lista Fantasma");
            System.out.println("Rollback verificado (" + ex.getMessage() + ") · ¿Existe en BD? " + existe);
        }
    }
}