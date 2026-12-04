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
@Table(name = "comments")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "text")
    private String texto;

    @Column(name = "created_at")
    private LocalDateTime fechaCreado;

    @Column(name = "updated_at")
    private LocalDateTime fechaActualizado;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @ToString.Exclude
    private User usuario;

    @ManyToOne
    @JoinColumn(name = "movie_id")
    @ToString.Exclude
    private Movie pelicula;

    public Comment(String texto, User usuario, Movie pelicula){
        this.texto = texto;
        this.usuario = usuario;
        this.pelicula = pelicula;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreado == null) fechaCreado = LocalDateTime.now();
    }

    @PreUpdate
    void alEditar() {
        fechaActualizado = LocalDateTime.now();
    }
}
