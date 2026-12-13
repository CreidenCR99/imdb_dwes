package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.CommentSummary;
import es.educastur.adriancr37.imdb_dwes.dto.DirectorSummary;
import es.educastur.adriancr37.imdb_dwes.dto.MovieDetail;
import es.educastur.adriancr37.imdb_dwes.dto.MovieSummary;
import es.educastur.adriancr37.imdb_dwes.dto.RoleSummary;
import es.educastur.adriancr37.imdb_dwes.model.Actor;
import es.educastur.adriancr37.imdb_dwes.model.Comment;
import es.educastur.adriancr37.imdb_dwes.model.Director;
import es.educastur.adriancr37.imdb_dwes.model.Genre;
import es.educastur.adriancr37.imdb_dwes.model.Movie;
import es.educastur.adriancr37.imdb_dwes.model.Role;
import es.educastur.adriancr37.imdb_dwes.model.User;
import es.educastur.adriancr37.imdb_dwes.repository.CommentRepository;
import es.educastur.adriancr37.imdb_dwes.repository.DirectorRepository;
import es.educastur.adriancr37.imdb_dwes.repository.GenreRepository;
import es.educastur.adriancr37.imdb_dwes.repository.MovieRepository;
import es.educastur.adriancr37.imdb_dwes.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final DirectorRepository directorRepository;
    private final RoleRepository roleRepository;
    private final CommentRepository commentRepository;

    public MovieServiceImpl(MovieRepository movieRepository,
                            GenreRepository genreRepository,
                            DirectorRepository directorRepository,
                            RoleRepository roleRepository,
                            CommentRepository commentRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.directorRepository = directorRepository;
        this.roleRepository = roleRepository;
        this.commentRepository = commentRepository;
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

    @Override
    @Transactional(readOnly = true)
    public MovieDetail findDetail(Integer id) {
        Optional<Movie> encontrada = movieRepository.findById(id);
        if (encontrada.isEmpty()) {
            throw new NotFoundException("No existe la película " + id);
        }
        Movie movie = encontrada.get();

        // Géneros ordenados en SQL
        List<String> genres = new ArrayList<>();
        for (Genre genre : genreRepository.findByMoviesIdOrderByNameAsc(id)) {
            genres.add(genre.getName());
        }

        // Directores ordenados en SQL
        List<DirectorSummary> directors = new ArrayList<>();
        for (Director d : directorRepository.findByMoviesIdOrderByLastNameAscFirstNameAsc(id)) {
            directors.add(new DirectorSummary(d.getId(), d.getFirstName() + " " + d.getLastName()));
        }

        // Reparto ordenado por apellido: role.getActor() es LAZY y se lee dentro de la transacción
        List<RoleSummary> cast = new ArrayList<>();
        for (Role role : roleRepository.findByMovieIdOrderByActorLastNameAscActorFirstNameAsc(id)) {
            Actor actor = role.getActor();
            cast.add(new RoleSummary(
                    actor.getId(),
                    actor.getFirstName() + " " + actor.getLastName(),
                    role.getCharacterName()));
        }

        // Comentarios del más reciente al más antiguo: comment.getAuthor() es LAZY
        List<CommentSummary> comments = new ArrayList<>();
        for (Comment comment : commentRepository.findByMovieIdOrderByCreatedAtDesc(id)) {
            User author = comment.getAuthor();
            String authorName = author.isActive() ? author.getUsername() : "Usuario dado de baja";
            boolean edited = comment.getUpdatedAt() != null;
            comments.add(new CommentSummary(authorName, comment.getText(), comment.getCreatedAt(), edited));
        }

        return new MovieDetail(
                movie.getId(), movie.getName(), movie.getYear(), movie.getRating(), movie.getPosterUrl(),
                genres, directors, cast, comments);
    }

    private MovieSummary toSummary(Movie movie) {
        return new MovieSummary(
                movie.getId(), movie.getName(), movie.getYear(), movie.getRating(), movie.getPosterUrl());
    }
}