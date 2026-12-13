package es.educastur.adriancr37.imdb_dwes.dto;

import java.util.List;

public record DirectorDetail(Integer id, String fullName, List<MovieSummary> movies) {
}
