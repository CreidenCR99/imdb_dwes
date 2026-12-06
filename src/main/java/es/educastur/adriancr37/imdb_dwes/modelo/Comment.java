package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "text", nullable = false, length = 1000)
    private String texto;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime fechaCreado = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime fechaActualizado;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    @ToString.Exclude
    private Movie pelicula;

    public Comment(String texto, User usuario, Movie pelicula) {
        this.texto = texto;
        this.usuario = usuario;
        this.pelicula = pelicula;
    }
}
