# imdb_dwes

Proyecto del módulo **Desarrollo Web en Entorno Servidor** (2.º DAW). Versión reducida de IMDb con Spring Boot, JPA y MariaDB.

**Autor o autora:** Adrián Cuervo Rodríguez

**Entrega actual:** `entrega-ut2`

## Modelo de clases

Este es el modelo de clases del enunciado general, con los atributos de las entidades Java. IntelliJ y GitHub lo dibujan a partir de este bloque.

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

1. **Requisitos:** Java 21, MariaDB (10.6 o superior) e IntelliJ IDEA.
2. **Base de datos:** abre el script `imdb_dwes_entidades.sql` en HeidiSQL (u otro cliente de MariaDB) y ejecútalo entero. Esto borra si existía y vuelve a crear la base de datos `imdb_dwes` con las tablas base `actors`, `directors`, `genres` y `movies` y sus datos iniciales.
3. **Configuración de conexión:** abre `src/main/resources/application.properties` y comprueba que `spring.datasource.username` y `spring.datasource.password` coinciden con el usuario y la contraseña de tu servidor MariaDB local (por defecto `root` y contraseña vacía).
4. **Arranque:** ejecuta la clase principal `ImdbDwesApplication` desde IntelliJ. Al arrancar, Hibernate crea las tablas que faltan (`movies_directors`, `movies_genres`, `roles`, `users`, `comments`, `movie_lists` y `movie_lists_movies`), Spring carga los datos de `imdb_dwes_relaciones.sql` y se ejecuta automáticamente `ComprobacionConsola` mostrando por consola los resultados de las 10 comprobaciones.

## Qué hace

### Entrega 1 · UT2

- **Modelo JPA (`modelo`):** mapeo de las entidades `Movie`, `Director`, `Genre`, `Actor`, `Role`, `User`, `Comment` y `MovieList`, junto con los enumerados `Gender` y `UserRole`, sus relaciones (uno a muchos, muchos a muchos y unidireccional de `MovieList` hacia `Movie`), sus restricciones (campos obligatorios, longitudes máximas y claves únicas) y las cascadas de borrado en `Movie`.
- **Repositorios y operaciones (`repositorio` y `operaciones`):** un repositorio de Spring Data JPA por cada entidad con métodos de consulta derivados y dos clases `@Component` (`CatalogoOperaciones` y `UsuarioOperaciones`) con `@Transactional` para navegar relaciones `LAZY` y ejecutar operaciones atómicas.
- **Consola de comprobación (`app.ComprobacionConsola`):** implementa `CommandLineRunner` y lanza automáticamente al arrancar las 10 comprobaciones del enunciado oficial.

## Cómo se prueba

1. Ejecuta `imdb_dwes_entidades.sql` en tu cliente de MariaDB para partir de una base de datos limpia.
2. Arranca `ImdbDwesApplication`. La clase `ComprobacionConsola` ejecutará seguidas las 10 comprobaciones e imprimirá sus resultados por consola.
3. Comprueba en HeidiSQL o en tu cliente de MariaDB que las tablas base (`actors`, `directors`, `genres`, `movies`) no tienen columnas añadidas y que las tablas intermedias tienen exactamente estas filas:
   - `movies_directors`: **41** filas
   - `movies_genres`: **103** filas
   - `roles`: **1.989** filas
4. Para la aplicación y vuelve a arrancarla una segunda vez: las cifras de las tablas intermedias no deben cambiar y la comprobación 9 debe seguir mostrando 1 comentario en la película 207992 y 6 películas en la lista «Ciencia ficción» sin crear duplicados.
5. La salida completa obtenida al ejecutar las 10 comprobaciones se guarda en el fichero `salida-consola.txt` en la raíz del repositorio.

## Decisiones y limitaciones

### 1. Lado propietario de cada relación muchos a muchos

En las relaciones `Movie`–`Director` (`Movie.directors`) y `Movie`–`Genre` (`Movie.genres`) el lado propietario es `Movie`, porque en esta aplicación la entidad central es la película: desde ella se asignan sus directores y géneros, y al borrar una película Hibernate limpia automáticamente sus filas en `movies_directors` y `movies_genres`. En `MovieList`–`Movie` (`MovieList.movies`) el lado propietario es `MovieList`, ya que la relación es unidireccional y es la lista la que gestiona las películas que contiene sobre la tabla intermedia `movie_lists_movies`.

### 2. Por qué `Role` es una clase y no una relación muchos a muchos

Una relación `@ManyToMany` solo sirve cuando la tabla intermedia únicamente contiene las dos claves ajenas. En este caso la relación entre `Actor` y `Movie` tiene un atributo propio obligatorio: el nombre del personaje (`Role.characterName`, columna `role`), y además un mismo actor podría tener más de un papel distinto en la misma película. Modelar `Role` como entidad propia permite guardar ese atributo, tener su clave primaria autoincremental y definir una restricción única sobre `(actor_id, movie_id, role)`.

### 3. Por qué `MovieList` conoce sus películas, pero `Movie` no conoce sus listas

En la aplicación el usuario navega desde sus listas (`MovieList.movies`) para ver qué películas contienen, mientras que la ficha de una película nunca muestra en qué listas privadas está guardada. Si la relación fuera bidireccional, ganaríamos poder navegar desde `Movie` a sus listas (lo que facilitaría saber en qué listas aparece al borrarla), pero perderíamos simplicidad y rendimiento: habría que mantener sincronizados ambos lados y `Movie` arrastraría referencias a listas de muchos usuarios que no se necesitan en la mayoría de consultas.

### 4. Cascadas configuradas y qué ocurre en la comprobación 10 si se quitan

En `Movie.cast` y `Movie.comments` se ha configurado `cascade = CascadeType.REMOVE`, porque el reparto y los comentarios dependen directamente de la película y deben desaparecer con ella al borrarla. En los `@ManyToMany` (`Movie.directors`, `Movie.genres` y `MovieList.movies`) no hay cascadas porque borrar una película o una lista no debe borrar directores, géneros ni películas. Si se quitan las cascadas de `Movie`, en la comprobación 10 el borrado de la película de prueba falla con un error de clave ajena (`Cannot delete or update a parent row: a foreign key constraint fails`) porque `roles` y `comments` seguirían apuntando a esa película.

### 5. Cómo se ha evitado `LazyInitializationException` en la consola

Las relaciones `@OneToMany`, `@ManyToMany` y los `@ManyToOne` marcados con `FetchType.LAZY` (`Role`, `Comment` y `MovieList`) requieren una sesión abierta de Hibernate para cargar sus datos; acceder a ellos fuera de sesión provoca `LazyInitializationException`. Para evitarlo sin cambiar las relaciones a `EAGER`, las operaciones que recorren estas relaciones (`CatalogoOperaciones.mostrarFichaPelicula`, `CatalogoOperaciones.mostrarRepartoPelicula`, `CatalogoOperaciones.mostrarFilmografiaActor`, `CatalogoOperaciones.borrarPelicula`, `UsuarioOperaciones.mostrarComentariosDePelicula`, `UsuarioOperaciones.mostrarListaDeUsuario` y `UsuarioOperaciones.contarPeliculasDeLista`) se han separado en clases `@Component` aparte con `@Transactional` (y `readOnly = true` en lecturas). Al llamarlas desde otro bean (`ComprobacionConsola`), Spring aplica el proxy transaccional y mantiene la sesión abierta.

### 6. Por qué unos `id` son `Integer` y otros pueden ser `Long`

Las tablas `movies`, `directors`, `actors` y `genres` las crea previamente `imdb_dwes_entidades.sql` con la columna `id` de tipo `int(11)`. En MariaDB, una clave ajena debe tener exactamente el mismo tipo que la clave primaria a la que apunta; usar `Long` generaría columnas `bigint` en las tablas intermedias y MariaDB rechazaría las claves ajenas. En cambio, `users`, `comments` y `movie_lists` son tablas creadas desde cero por Hibernate, por lo que pueden usar `Long` (`bigint`) sin incompatibilidades de tipo y con un rango más amplio.

### Limitaciones

- Ninguna limitación conocida dentro del alcance de la entrega 1.

## Uso de IA

La profesora no ha indicado explícitamente que esté permitida la inteligencia artificial para el desarrollo de esta entrega. A pesar de ello he utilizado la Inteligencia Artificial **Google Gemini 4 Hydrogen** como apoyo para:

- Revisar la ortografía en la documentación (`README.md`) y redactar los comentarios Javadoc del código (incluyen explícitamente la etiqueta `IA:`).
- Organizar y optimizar los `import` del proyecto (por ejemplo, sustituyendo `import es.educastur.adriancr37.imdb_dwes.modelo.*;` por cada clase concreta como `Actor` o `Movie`).
- Resolver dudas generales sobre el funcionamiento de distintos metodos de Java, Srping-Boot, etc.

Durante el desarrollo se creo la estructura del HTML y del CSS con Inteligencia Artificial para probar rapidamente el backend. Se generó unicamente una plantilla de HTML5, la interactividad de Thymeleaf siempre fue hecha 100% manualmente.

Proximamente:
Antes de entregar la práctica final, estas plantillas y estilos temporales generados con Inteligencia Artificial fueron reemplazados por unos hechos completamente sin Inteligencia Artificial.