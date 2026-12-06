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

import java.util.HashSet;
import java.util.Set;

/**
 * IA: Entidad JPA que representa a un actor o actriz (tabla {@code actors}).
 */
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

    /**
     * IA: Crea un nuevo actor o actriz con sus datos básicos.
     *
     * @param nombre   nombre de pila
     * @param apellido apellido
     * @param genero   género ({@link Gender#M} o {@link Gender#F})
     */
    public Actor(String nombre, String apellido, Gender genero) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.genero = genero;
    }
}
