package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * IA: Entidad JPA que representa un comentario publicado por un {@link User} sobre una {@link Movie}
 * (tabla {@code comments}). La fecha de edición permanece nula hasta que se modifique.
 */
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

    /**
     * IA: Crea un nuevo comentario con la fecha de publicación actual y sin fecha de edición.
     *
     * @param texto    contenido del comentario (máximo 1.000 caracteres)
     * @param usuario  autor del comentario
     * @param pelicula película comentada
     */
    public Comment(String texto, User usuario, Movie pelicula) {
        this.texto = texto;
        this.usuario = usuario;
        this.pelicula = pelicula;
    }
}
