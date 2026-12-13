package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.MovieListDetail;
import es.educastur.adriancr37.imdb_dwes.dto.MovieSummary;
import es.educastur.adriancr37.imdb_dwes.model.Movie;
import es.educastur.adriancr37.imdb_dwes.model.MovieList;
import es.educastur.adriancr37.imdb_dwes.repository.MovieListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MovieListServiceImpl implements MovieListService {

    private final MovieListRepository movieListRepository;

    public MovieListServiceImpl(MovieListRepository movieListRepository) {
        this.movieListRepository = movieListRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public MovieListDetail findDetail(Long id) {
        Optional<MovieList> encontrada = movieListRepository.findById(id);
        if (encontrada.isEmpty()) {
            throw new NotFoundException("No existe la lista " + id);
        }
        MovieList list = encontrada.get();
        String ownerName = list.getOwner().getUsername();

        List<MovieSummary> movies = new ArrayList<>();
        for (Movie movie : movieListRepository.findMoviesByListIdOrderByNameAsc(id)) {
            movies.add(new MovieSummary(
                    movie.getId(), movie.getName(), movie.getYear(), movie.getRating(), movie.getPosterUrl()));
        }

        return new MovieListDetail(list.getId(), list.getName(), list.getDescription(), ownerName, movies);
    }
}