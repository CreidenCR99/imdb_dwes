package es.educastur.adriancr37.imdb_dwes.dto;

import java.time.LocalDateTime;

public record CommentSummary(String authorName, String text, LocalDateTime createdAt, boolean edited) {
}
