package es.educastur.adriancr37.imdb_dwes.dto;

import java.util.List;

public record MovieListDetail(Long id, String name, String description, String ownerName, List<MovieSummary> movies) {
}
