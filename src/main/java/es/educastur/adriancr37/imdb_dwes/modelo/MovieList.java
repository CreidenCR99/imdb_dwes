package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * IA: Entidad JPA que representa una lista personalizada de películas de un {@link User}
 * (tabla {@code movie_lists}). Mantiene una relación unidireccional hacia {@link Movie}
 * sobre {@code movie_lists_movies} y garantiza nombres únicos por usuario.
 */
@Entity
@Table(name = "movie_lists",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_movie_lists_user_name",
                columnNames = {"user_id", "name"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@ToString
public class MovieList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String nombre;

    @Column(name = "description", length = 500)
    private String descripcion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime fechaCreado = LocalDateTime.now();

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User usuario;

    @ManyToMany
    @JoinTable(
            name = "movie_lists_movies",
            joinColumns = @JoinColumn(name = "list_id"),
            inverseJoinColumns = @JoinColumn(name = "movie_id")
    )
    @ToString.Exclude
    private Set<Movie> peliculas = new HashSet<>();

    /**
     * IA: Crea una nueva lista vacía para un usuario con la fecha de creación actual.
     *
     * @param nombre      nombre de la lista (único para ese usuario, máximo 100 caracteres)
     * @param descripcion descripción opcional (máximo 500 caracteres)
     * @param usuario     usuario propietario de la lista
     */
    public MovieList(String nombre, String descripcion, User usuario) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.usuario = usuario;
    }
}
