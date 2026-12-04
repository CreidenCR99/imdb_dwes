package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String nombre;

    @Column(name = "year")
    private Integer year;

    @Column(name = "rating")
    private Float valoracion;

    @Column(name = "poster_url")
    private String posterUrl;

    @ManyToMany
    @JoinTable(
            name = "movies_directors",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "director_id")
    )
    @ToString.Exclude
    private Set<Director> directors = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "movies_genres",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    @ToString.Exclude
    private Set<Genre> genres = new HashSet<>();

    @OneToMany(mappedBy = "movie")
    @ToString.Exclude
    private Set<Role> roles = new HashSet<>();


    public Movie(String nombre, Integer year, Float valoracion, String posterUrl) {
        this.nombre = nombre;
        this.year = year;
        this.valoracion = valoracion;
        this.posterUrl = posterUrl;
    }
}
