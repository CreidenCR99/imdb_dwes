package es.educastur.adriancr37.imdb_dwes.dto;

import java.util.List;

public record ActorDetail(Integer id, String fullName, List<FilmographyItem> filmography) {
}
