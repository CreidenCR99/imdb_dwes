package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.DirectorDetail;
import es.educastur.adriancr37.imdb_dwes.dto.MovieSummary;
import es.educastur.adriancr37.imdb_dwes.model.Director;
import es.educastur.adriancr37.imdb_dwes.model.Movie;
import es.educastur.adriancr37.imdb_dwes.repository.DirectorRepository;
import es.educastur.adriancr37.imdb_dwes.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DirectorServiceImpl implements DirectorService {

    private final DirectorRepository directorRepository;
    private final MovieRepository movieRepository;

    public DirectorServiceImpl(DirectorRepository directorRepository, MovieRepository movieRepository) {
        this.directorRepository = directorRepository;
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DirectorDetail findDetail(Integer id) {
        Optional<Director> encontrado = directorRepository.findById(id);
        if (encontrado.isEmpty()) {
            throw new NotFoundException("No existe el director " + id);
        }
        Director director = encontrado.get();

        List<MovieSummary> movies = new ArrayList<>();
        for (Movie movie : movieRepository.findByDirectorsIdOrderByYearAsc(id)) {
            movies.add(new MovieSummary(
                    movie.getId(), movie.getName(), movie.getYear(), movie.getRating(), movie.getPosterUrl()));
        }

        return new DirectorDetail(
                director.getId(), director.getFirstName() + " " + director.getLastName(), movies);
    }
}