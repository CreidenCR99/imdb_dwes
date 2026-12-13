package es.educastur.adriancr37.imdb_dwes.service;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
