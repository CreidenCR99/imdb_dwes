package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

/**
 * IA: Entidad JPA que representa una película del catálogo (tabla {@code movies}).
 * Es el lado propietario de las relaciones muchos a muchos con {@link Director} y {@link Genre},
 * y propaga en cascada el borrado hacia su reparto ({@link Role}) y sus comentarios ({@link Comment}).
 */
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

    @Column(name = "name", nullable = false, length = 100)
    private String nombre;

    @Column(name = "year")
    private Integer year;

    @Column(name = "rating")
    private Float valoracion;

    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    @ManyToMany
    @JoinTable(
            name = "movies_directors",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "director_id")
    )
    @ToString.Exclude
    private Set<Director> directores = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "movies_genres",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    @ToString.Exclude
    private Set<Genre> generos = new HashSet<>();

    @OneToMany(mappedBy = "pelicula", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private Set<Role> roles = new HashSet<>();

    @OneToMany(mappedBy = "pelicula", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private Set<Comment> comentarios = new HashSet<>();

    /**
     * IA: Crea una nueva película con sus datos principales.
     *
     * @param nombre     título de la película
     * @param year       año de estreno
     * @param valoracion nota en IMDb (admite {@code null})
     * @param posterUrl  URL del cartel de estreno (admite {@code null})
     */
    public Movie(String nombre, Integer year, Float valoracion, String posterUrl) {
        this.nombre = nombre;
        this.year = year;
        this.valoracion = valoracion;
        this.posterUrl = posterUrl;
    }
}
