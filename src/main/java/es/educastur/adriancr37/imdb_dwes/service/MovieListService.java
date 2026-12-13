package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.MovieListDetail;

public interface MovieListService {

    MovieListDetail findDetail(Long id);
}