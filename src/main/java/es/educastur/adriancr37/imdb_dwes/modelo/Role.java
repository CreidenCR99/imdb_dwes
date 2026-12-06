package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "roles",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_roles_actor_movie_role",
                columnNames = {"actor_id", "movie_id", "role"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    @ToString.Exclude
    private Actor actor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    @ToString.Exclude
    private Movie pelicula;

    // En la base de datos la columna se llama "role"
    @Column(name = "role", nullable = false)
    private String rol;

    public Role(Actor actor, Movie pelicula, String rol) {
        this.actor = actor;
        this.pelicula = pelicula;
        this.rol = rol;
    }
}