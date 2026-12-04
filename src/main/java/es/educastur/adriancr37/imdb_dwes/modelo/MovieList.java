package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
// TODO 4.3a: @Table(name = "movie_lists", uniqueConstraints = ...) para que (user_id, name) sea único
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

    @Column(name = "name")
    private String nombre;

    @Column(name = "description")
    private String descripcion;

    @Column(name = "created_at")
    private LocalDateTime fechaCreado;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @ToString.Exclude
    private User usuario;

    @ManyToMany
    @JoinTable(
            name = "movie_list_movies",
            joinColumns = @JoinColumn(name = "movie_list_id"),
            inverseJoinColumns = @JoinColumn(name = "movie_id")
    )
    @ToString.Exclude
    private Set<Movie> peliculas = new HashSet<>();

    public MovieList(String nombre, String descripcion, User usuario) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.usuario = usuario;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreado == null) fechaCreado = LocalDateTime.now();
    }
}
