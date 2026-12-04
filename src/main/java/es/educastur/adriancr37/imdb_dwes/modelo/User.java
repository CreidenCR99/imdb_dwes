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
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username")
    private String usuario;

    @Column(name = "email")
    private String correo;

    @Column(name = "password")
    private String contrasena;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role")
    private UserRole rolUsuario = UserRole.USER;

    @Column(name = "active")
    private boolean activo = true;

    @Column(name = "created_at")
    private LocalDateTime fechaCreado;

    @OneToMany(mappedBy = "usuario")
    @ToString.Exclude
    private Set<Comment> comentarios = new HashSet<>();

    @OneToMany(mappedBy = "usuario")
    @ToString.Exclude
    private Set<MovieList> listaPeliculas = new HashSet<>();

    public User(String usuario, String correo, String contrasena, UserRole rolUsuario) {
        this.usuario = usuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rolUsuario = rolUsuario;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreado == null) fechaCreado = LocalDateTime.now();
    }
}
