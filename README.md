# imdb_dwes

Proyecto del módulo **Desarrollo Web en Entorno Servidor** (2.º DAW). Versión reducida de IMDb desarrollada con Spring Boot, Spring Data JPA, Thymeleaf y MariaDB.

**Autor:** Adrián Cuervo Rodríguez

**Entrega actual:** `entrega-ut3`

## Modelo de clases

Modelo común del proyecto en `es.educastur.adriancr37.imdb_dwes.model` (8 entidades y 2 enumerados):

```mermaid
classDiagram
  direction LR
  class Movie {
    Integer id
    String name
    Integer year
    Float rating
    String posterUrl
  }
  class Director {
    Integer id
    String firstName
    String lastName
  }
  class Genre {
    Integer id
    String name
  }
  class Actor {
    Integer id
    String firstName
    String lastName
    Gender gender
  }
  class Role {
    Integer id
    String characterName
  }
  class Gender {
    <<enumeration>>
    M
    F
  }
  class User {
    Long id
    String username
    String email
    String password
    UserRole userRole
    boolean active
    LocalDateTime createdAt
  }
  class UserRole {
    <<enumeration>>
    USER
    ADMIN
  }
  class Comment {
    Long id
    String text
    LocalDateTime createdAt
    LocalDateTime updatedAt
  }
  class MovieList {
    Long id
    String name
    String description
    LocalDateTime createdAt
  }
  Movie "1..*" -- "1..*" Director : dirigida por
  Movie "*" -- "1..*" Genre : clasificada en
  Actor "1" -- "*" Role : interpreta
  Movie "1" -- "*" Role : reparto
  Actor ..> Gender
  User ..> UserRole
  User "1" -- "*" Comment : escribe
  Movie "1" -- "*" Comment : recibe
  User "1" -- "*" MovieList : crea
  MovieList "*" --> "*" Movie : contiene
```

## Cómo arrancar

1. **Requisitos:** Java 21, MariaDB (10.6 o superior), HeidiSQL (u otro cliente SQL) e IntelliJ IDEA.
2. **Base de datos inicial:** ejecuta `imdb_dwes_entidades.sql` en tu cliente de MariaDB para crear la base de datos `imdb_dwes` con las tablas base (`actors`, `directors`, `genres`, `movies`) y sus datos.
3. **Configuración:** revisa en `src/main/resources/application.properties` que `spring.datasource.url` (`jdbc:mariadb://localhost:3306/imdb_dwes`), `spring.datasource.username` y `spring.datasource.password` coinciden con tu servidor local.
4. **Primer arranque:** ejecuta `ImdbDwesApplication` una vez y detén la aplicación cuando Tomcat arranque en el puerto `8080`. Hibernate (`ddl-auto=update`) creará las tablas restantes (`movies_directors`, `movies_genres`, `roles`, `users`, `comments`, `movie_lists`, `movie_lists_movies`) y Spring cargará `imdb_dwes_relaciones.sql`.
5. **Datos de prueba:** ejecuta `imdb_dwes_pruebas.sql` manualmente en tu cliente de MariaDB (no está en `src/main/resources`) para insertar usuarios, comentarios y listas de prueba.
6. **Arranque definitivo:** vuelve a arrancar `ImdbDwesApplication` y abre `http://localhost:8080/` en el navegador.

## Qué hace

### Entrega 1 · UT2

odelo JPA común, repositorios Spring Data JPA y operaciones transaccionales de la primera entrega (`ComprobacionConsola` queda sin `@Component` para no ejecutarse al arrancar).

## Cómo se prueba

Comprobaciones realizadas en el navegador con **F12 › Red** abierto sobre los datos de `imdb_dwes_entidades.sql`, `imdb_dwes_relaciones.sql` e `imdb_dwes_pruebas.sql`:

| N.º | Abre | Qué ves | Resultado |
|---|---|---|---|
| 1 | `GET /` | 10 películas, de *Godfather, The* (9.0) a *Garden State* (8.3). *Reservoir Dogs* (8.3) queda fuera por el desempate, y las dos sin nota no aparecen. Cada una enlaza a su ficha | OK |
| 2 | `GET /movies/207992` | *Matrix, The*, 1999, 8.5; Action, Sci-Fi y Thriller; Andy y Larry Wachowski, enlazados; 36 papeles, entre ellos Keanu Reeves (Neo). Tres comentarios en este orden: el de `luis`, marcado como `editado`; el de «Usuario dado de baja»; y el de `ana`, en el que se leen las etiquetas `<b>Imprescindible</b>` tal cual | OK |
| 3 | `GET /movies/30959` | *Batman Begins*, 2005, «Sin nota», sin comentarios | OK |
| 4 | `GET /actors/22591` | Kevin Bacon: 9 películas, de *Animal House* (1978, Chip Diller) a *Mystic River* (2003, Sean Devine) | OK |
| 5 | `GET /directors/78273` | Quentin Tarantino: *Reservoir Dogs* (1992), *Pulp Fiction* (1994), *Kill Bill: Vol. 1* (2003) y *Kill Bill: Vol. 2* (2004) | OK |
| 6 | `GET /lists/1` | «Ciencia ficción», de `ana`, con su descripción y 6 películas por título, de *Aliens* a *Vanilla Sky* | OK |
| 7 | `GET /movies/9999`, `/actors/9999`, `/lists/999`, `/no/existe` y `/movies/abc` | Con F12 › Red: `404`, `404`, `404`, `404` y `400`, cada uno con la página de error propia, manteniendo la cabecera y el pie de la aplicación y sin detalles técnicos | OK |

## Decisiones y limitaciones

### 1. El viaje de `GET /movies/9999` desde el navegador hasta la página 404

La petición entra por `MovieController.detail(@PathVariable Integer id, Model model)` (`@GetMapping("/{id}")` bajo `@RequestMapping("/movies")`), que llama a `movieService.findDetail(9999)`. En `MovieServiceImpl.findDetail`, `movieRepository.findById(9999)` devuelve un `Optional` vacío y el servicio lanza `NotFoundException`. El `@ControllerAdvice` global `ErrorHandler` la captura en `noEncontrado(NotFoundException ex, Model model)` y devuelve la vista `"error/404"` (`templates/error/404.html`). El código de estado `404` lo decide la anotación `@ResponseStatus(HttpStatus.NOT_FOUND)` de ese método; sin ella, Spring devolvería un `200 OK`.

### 2. Por qué los controladores reciben DTO y no entidades

Los controladores solo reciben `record` del paquete `dto` (`MovieSummary`, `MovieDetail`, `ActorDetail`, `DirectorDetail`, `MovieListDetail`) para desacoplar las vistas de las tablas de base de datos, evitar exponer campos sensibles o innecesarios (como `User.password` o `User.email`) y entregar los datos ya resueltos. Si `MovieController.detail` pasara directamente la entidad `Movie` al `Model` con `spring.jpa.open-in-view=false`, la sesión de Hibernate se cerraría al terminar `MovieServiceImpl.findDetail` y, al intentar Thymeleaf recorrer sus colecciones `LAZY` (`genres`, `directors`, `cast`, `comments`), lanzaría `LazyInitializationException` y devolvería un `500`.

### 3. Dónde se leen el reparto y los comentarios, y por qué ahí no da `LazyInitializationException`

El reparto y los comentarios se leen dentro de `MovieServiceImpl.findDetail(Integer id)`, anotado con `@Transactional(readOnly = true)`. Ahí se consultan `roleRepository.findByMovieIdOrderByActorLastNameAscActorFirstNameAsc(id)` y `commentRepository.findByMovieIdOrderByCreatedAtDesc(id)` y, dentro del mismo bucle, se accede a `role.getActor()` y `comment.getAuthor()` (relaciones `LAZY`) para construir `RoleSummary` y `CommentSummary`. Al mantenerse abierta la sesión de Hibernate durante toda la transacción del servicio, esas cargas bajo demanda funcionan sin lanzar `LazyInitializationException`.

### 4. Por qué cada servicio tiene interfaz e implementación, y por qué los repositorios entran por el constructor

Separar cada servicio en una interfaz (`MovieService`, `ActorService`, `DirectorService`, `MovieListService`) y una implementación `@Service` (`*ServiceImpl`) desacopla los controladores de la implementación concreta: el controlador solo depende del contrato de la interfaz. Inyectar los repositorios por el constructor en atributos `private final` garantiza que el servicio se construya siempre con todas sus dependencias, las mantiene inmutables y facilita instanciarlo directamente en pruebas sin contenedor de Spring.

### 5. El comentario con `<b>` en Matrix: `th:text` frente a `th:utext`

En `templates/movies/detail.html`, el texto del comentario se pinta con `<p th:text="${c.text}">`, por lo que el comentario de `ana` en Matrix muestra literalmente `Cambió el cine de acción. <b>Imprescindible</b>.` en lugar de texto en negrita. Esto sucede porque `th:text` escapa automáticamente los caracteres HTML (`<` y `>` pasan a `&lt;` y `&gt;`). Si se usara `th:utext`, «Imprescindible» se vería en negrita, pero abriría una vulnerabilidad **XSS**: cualquier usuario podría introducir etiquetas `<script>` en un comentario y ejecutar JavaScript arbitrario en el navegador de otros visitantes.

### 6. Fragmentos utilizados y cómo añadir el enlace *Mis listas* al menú

Todas las plantillas (incluidas `error/400.html`, `error/404.html` y `error/500.html`) reutilizan mediante `th:replace` los tres fragmentos de `templates/fragments.html`: `cabeza(titulo)`, `cabecera` y `pie`. El único que recibe parámetros es `cabeza(titulo)` para componer el `<title>` de cada página y enlazar las hojas de estilo (`base.css`, `layout.css`, `cards.css`, `detail.css`). Para añadir el enlace *Mis listas* al menú de toda la aplicación, solo habría que editar `templates/fragments.html` y añadir ese `<a th:href="@{...}">` dentro del `<nav>` del fragmento `cabecera`.

### Limitaciones

- Quedan fuera de esta entrega (para entregas posteriores) el buscador, el inicio de sesión y los formularios de escritura (comentarios, listas y administración).
- También queda fuera una página genérica de `error/4xx.html`
- Las URLs externas de los carteles de *Braveheart* y *JFK* fallan al cargar desde origen; la imagen sustituta por defecto queda pendiente para la entrega 3.
- Por coherencia con el modelo común del proyecto, se han cambiado los nombres a inglés para todos los archivos, incluyendo Java, HTML y CSS.

## Uso de IA

La profesora ha indicado en la primera entrega que no está permitida la inteligencia artificial para el desarrollo de esta entrega. Durante la entrega 1 se utilizó la Inteligencia Artificial **Google Gemini 4 Hydrogen** como apoyo para:

- Revisar la ortografía en la documentación (`README.md`) y redactar los comentarios Javadoc del código (incluyen explícitamente la etiqueta `IA:`).
- Organizar y optimizar los `import` del proyecto (por ejemplo, sustituyendo `import es.educastur.adriancr37.imdb_dwes.modelo.*;` por cada clase concreta como `Actor` o `Movie`).
- Resolver dudas generales sobre el funcionamiento de distintos metodos de Java, Srping-Boot, etc.

En esta segunda entre también se ha utilizado Inteligencia Artificial durante el proceso, pero se ha eliminado antes de hacer la entrega real: 
- Durante el desarrollo se creo la estructura del HTML y del CSS usando Gemini 4 Hydrogen para probar rápidamente el backend. Se generó únicamente una plantilla de HTML5, la interactividad de Thymeleaf siempre fue hecha 100% manualmente.
- Antes de entregar la práctica final, estas plantillas y estilos temporales generados con Inteligencia Artificial fueron reemplazados por unos hechos completamente sin Inteligencia Artificial.