package es.educastur.adriancr37.imdb_dwes.controller;

import es.educastur.adriancr37.imdb_dwes.service.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class ErrorHandler {

    // No existe la película, actor, director o lista: 404 Not Found
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(NotFoundException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "error/404";
    }

    // Parámetro de ruta con tipo inválido (por ejemplo /movies/abc): 400 Bad Request
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String datoIncorrecto(MethodArgumentTypeMismatchException ex, Model model) {
        model.addAttribute("mensaje", "El valor «" + ex.getValue() + "» no es válido para " + ex.getName() + ".");
        return "error/400";
    }
}