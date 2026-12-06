package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

/**
 * IA: Entidad JPA que representa un género cinematográfico (tabla {@code genres}).
 */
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

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String nombre;

    @ManyToMany(mappedBy = "generos")
    @ToString.Exclude
    private Set<Movie> peliculas = new HashSet<>();

    /**
     * IA: Crea un nuevo género cinematográfico.
     *
     * @param nombre nombre único del género
     */
    public Genre(String nombre) {
        this.nombre = nombre;
    }
}
