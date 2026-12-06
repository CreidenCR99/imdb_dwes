package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * IA: Entidad JPA que representa una cuenta de usuario registrada o administradora (tabla {@code users}).
 */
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

    /**
     * IA: Crea un nuevo usuario activo con la fecha de alta actual.
     *
     * @param usuario    nombre de usuario único (máximo 50 caracteres)
     * @param correo     correo electrónico único (máximo 100 caracteres)
     * @param contrasena contraseña de acceso
     * @param rolUsuario rol del usuario ({@link UserRole#USER} o {@link UserRole#ADMIN})
     */
    public User(String usuario, String correo, String contrasena, UserRole rolUsuario) {
        this.usuario = usuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rolUsuario = rolUsuario;
    }
}
