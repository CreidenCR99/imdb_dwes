package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * IA: Entidad JPA intermedia que representa el papel interpretado por un {@link Actor}
 * en una {@link Movie} (tabla {@code roles}), con restricción de unicidad por actor, película y rol.
 */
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

    /**
     * IA: Crea un nuevo papel de reparto asociando un actor, una película y el nombre del personaje.
     *
     * @param actor    actor o actriz que interpreta el papel
     * @param pelicula película a la que pertenece el reparto
     * @param rol      nombre del personaje (obligatorio, puede ser cadena vacía)
     */
    public Role(Actor actor, Movie pelicula, String rol) {
        this.actor = actor;
        this.pelicula = pelicula;
        this.rol = rol;
    }
}
