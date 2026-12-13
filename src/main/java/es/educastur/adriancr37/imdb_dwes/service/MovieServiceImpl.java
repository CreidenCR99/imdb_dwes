package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.MovieSummary;
import es.educastur.adriancr37.imdb_dwes.model.Movie;
import es.educastur.adriancr37.imdb_dwes.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;

    public MovieServiceImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieSummary> findTop10() {
        List<MovieSummary> resultado = new ArrayList<>();
        for (Movie movie : movieRepository.findTop10ByRatingIsNotNullOrderByRatingDescNameAsc()) {
            resultado.add(toSummary(movie));
        }
        return resultado;
    }

    private MovieSummary toSummary(Movie movie) {
        return new MovieSummary(
                movie.getId(), movie.getName(), movie.getYear(), movie.getRating(), movie.getPosterUrl());
    }
}
