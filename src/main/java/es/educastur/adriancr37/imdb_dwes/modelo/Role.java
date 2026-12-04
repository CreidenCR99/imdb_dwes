package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "roles")
@Getter @Setter @NoArgsConstructor @ToString
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "actor_id", nullable = false)
    @ToString.Exclude
    private Actor actor;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    @ToString.Exclude
    private Movie movie;

    // En Java es characterName, pero el script SQL espera exactamente la columna "role"
    @Column(name = "role", nullable = false, length = 100)
    private String characterName;

    public Role(Actor actor, Movie movie, String characterName) {
        this.actor = actor;
        this.movie = movie;
        this.characterName = characterName;
    }
}