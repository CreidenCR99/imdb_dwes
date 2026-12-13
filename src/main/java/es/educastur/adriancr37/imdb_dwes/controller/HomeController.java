package es.educastur.adriancr37.imdb_dwes.controller;

import es.educastur.adriancr37.imdb_dwes.service.MovieService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final MovieService movieService;

    public HomeController(MovieService movieService) {
        this.movieService = movieService;
    }

    // GET / -> templates/index.html
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("movies", movieService.findTop10());
        return "index";
    }
}
