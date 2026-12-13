package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.MovieSummary;

import java.util.List;

public interface MovieService {

    List<MovieSummary> findTop10();
}
