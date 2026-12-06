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

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String usuario;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String correo;

    @Column(name = "password", nullable = false)
    private String contrasena;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false)
    private UserRole rolUsuario = UserRole.USER;

    @Column(name = "active", nullable = false)
    private boolean activo = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime fechaCreado = LocalDateTime.now();

    @OneToMany(mappedBy = "usuario")
    @ToString.Exclude
    private Set<Comment> comentarios = new HashSet<>();

    @OneToMany(mappedBy = "usuario")
    @ToString.Exclude
    private Set<MovieList> listas = new HashSet<>();

    public User(String usuario, String correo, String contrasena, UserRole rolUsuario) {
        this.usuario = usuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rolUsuario = rolUsuario;
    }
}
