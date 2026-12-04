package es.educastur.adriancr37.imdb_dwes.operaciones;

import lombok.RequiredArgsConstructor;
import es.educastur.adriancr37.imdb_dwes.modelo.*;
import es.educastur.adriancr37.imdb_dwes.repositorio.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CatalogoOperaciones {

    private final MovieRepository movieRepository;
    private final ActorRepository actorRepository;
    private final DirectorRepository directorRepository;

    @Transactional(readOnly = true)
    public void mostrarFichaPelicula(Integer peliculaId) {
        Movie m = movieRepository.findById(peliculaId)
                .orElseThrow(() -> new IllegalArgumentException("Película no encontrada: " + peliculaId));

        System.out.println("Película: " + m.getNombre() + " (" + m.getYear() + ") · Nota: " + m.getValoracion());
        System.out.print("  Directores: ");
        m.getDirectores().forEach(d -> System.out.print(d.getNombre() + " " + d.getApellido() + " | "));
        System.out.println();

        System.out.print("  Géneros: ");
        m.getGenero().forEach(g -> System.out.print(g.getNombre() + " | "));
        System.out.println();

        System.out.println("  Total de papeles en reparto: " + m.getRoles().size());
        m.getRoles().stream().limit(5).forEach(r ->
                System.out.println("    - " + r.getActor().getNombre() + " "
                        + r.getActor().getApellido() + " como " + r.getCharacterName()));
    }

    @Transactional(readOnly = true)
    public void mostrarFilmografiaDirector(Integer directorId) {
        Director d = directorRepository.findById(directorId)
                .orElseThrow(() -> new IllegalArgumentException("Director no encontrado: " + directorId));
        System.out.println("Director: " + d.getNombre() + " " + d.getApellido()
                + " (" + d.getPeliculas().size() + " películas)");
        d.getPeliculas().forEach(m -> System.out.println("  * " + m.getNombre() + " (" + m.getYear() + ")"));
    }

    @Transactional(readOnly = true)
    public void mostrarFilmografiaActor(Integer actorId) {
        Actor a = actorRepository.findById(actorId)
                .orElseThrow(() -> new IllegalArgumentException("Actor no encontrado: " + actorId));
        System.out.println("Actor: " + a.getNombre() + " " + a.getApellido()
                + " [" + a.getGenero() + "] (" + a.getRoles().size() + " papeles)");
        a.getRoles().forEach(r -> System.out.println("  * " + r.getPelicula().getNombre()
                + " (" + r.getPelicula().getYear() + ") -> " + r.getCharacterName()));
    }
}
