package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "genres")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String nombre;

    @ManyToMany(mappedBy = "genero")
    @ToString.Exclude
    private Set<Movie> peliculas = new HashSet<>();

    public Genre(String nombre) {
        this.nombre = nombre;
    }
}
