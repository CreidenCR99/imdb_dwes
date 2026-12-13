package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.ActorDetail;
import es.educastur.adriancr37.imdb_dwes.dto.FilmographyItem;
import es.educastur.adriancr37.imdb_dwes.model.Actor;
import es.educastur.adriancr37.imdb_dwes.model.Movie;
import es.educastur.adriancr37.imdb_dwes.model.Role;
import es.educastur.adriancr37.imdb_dwes.repository.ActorRepository;
import es.educastur.adriancr37.imdb_dwes.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ActorServiceImpl implements ActorService {

    private final ActorRepository actorRepository;
    private final RoleRepository roleRepository;

    public ActorServiceImpl(ActorRepository actorRepository, RoleRepository roleRepository) {
        this.actorRepository = actorRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ActorDetail findDetail(Integer id) {
        Optional<Actor> encontrado = actorRepository.findById(id);
        if (encontrado.isEmpty()) {
            throw new NotFoundException("No existe el actor " + id);
        }
        Actor actor = encontrado.get();

        List<FilmographyItem> filmography = new ArrayList<>();
        for (Role role : roleRepository.findByActorIdOrderByMovieYearAscMovieNameAsc(id)) {
            Movie movie = role.getMovie();
            filmography.add(new FilmographyItem(
                    movie.getId(), movie.getName(), movie.getYear(), role.getCharacterName()));
        }
        return new ActorDetail(actor.getId(), actor.getFirstName() + " " + actor.getLastName(), filmography);
    }
}
