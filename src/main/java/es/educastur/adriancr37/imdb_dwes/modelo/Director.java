package es.educastur.adriancr37.imdb_dwes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

/**
 * IA: Entidad JPA que representa a un director o directora de cine (tabla {@code directors}).
 */
@Entity
@Table(name = "directors")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Director {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "first_name", length = 100)
    private String nombre;

    @Column(name = "last_name", length = 100)
    private String apellido;

    @ManyToMany(mappedBy = "directores")
    @ToString.Exclude
    private Set<Movie> peliculas = new HashSet<>();

    /**
     * IA: Crea un nuevo director con nombre y apellido.
     *
     * @param nombre   nombre de pila
     * @param apellido apellido
     */
    public Director(String nombre, String apellido) {
        this.nombre = nombre;
        this.apellido = apellido;
    }
}
