package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "actors")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Actor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "first_name", length = 100)
    private String nombre;

    @Column(name = "last_name", length = 100)
    private String apellido;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 1)
    private Gender genero;

    @OneToMany(mappedBy = "actor")
    @ToString.Exclude
    private Set<Role> roles = new HashSet<>();

    public Actor(String nombre, String apellido, Gender genero) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.genero = genero;
    }
}