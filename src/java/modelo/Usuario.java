package modelo;

// Estas anotaciones vienen del paquete javax.persistence, que es parte de JPA (Java Persistence API).
// Al principio se me complicó bastante entender para qué servía cada una, pero básicamente
// le dicen a Hibernate cómo mapear esta clase Java con la tabla "usuarios" de MySQL.
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

// @Entity le dice a Hibernate: "Oye, esta clase representa una tabla en la base de datos"
// @Table especifica el nombre exacto de la tabla en MySQL. Si no se pone, Hibernate
// asumiría que la tabla se llama igual que la clase ("Usuario"), pero la mía se llama "usuarios".
@Entity
@Table(name = "usuarios")
public class Usuario {

    // @Id marca este campo como la llave primaria de la tabla.
    // @GeneratedValue con IDENTITY le dice a Hibernate que el ID es auto-incrementable
    // en MySQL (es decir, MySQL lo genera solito cada vez que se inserta un registro).
    // Esto fue algo que me costó entender al inicio, porque si no se pone, Hibernate
    // intenta asignar el ID manualmente y da error.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    // @Column mapea cada atributo de Java con su columna correspondiente en la tabla.
    // El "name" debe coincidir EXACTAMENTE con el nombre de la columna en MySQL.
    @Column(name = "nombre")
    private String nombre;

    @Column(name = "correo")
    private String correo;

    @Column(name = "password")
    private String password;

    // Constructor vacío: Hibernate lo necesita obligatoriamente para poder crear
    // objetos internamente. Si no se pone, lanza un error en tiempo de ejecución.
    // Esto me pasó y me tomó un rato darme cuenta de que era por esto.
    public Usuario() {
    }

    // Constructor con parámetros: Este lo uso yo en los Servlets para crear
    // un usuario nuevo de forma más rápida, por ejemplo:
    // Usuario u = new Usuario("Maira", "maira@correo.com", "123456");
    public Usuario(String nombre, String correo, String password) {
        this.nombre = nombre;
        this.correo = correo;
        this.password = password;
    }

    // Getters y Setters: Son necesarios para que Hibernate pueda leer y escribir
    // los valores de cada campo. Sin estos, Hibernate no puede acceder a los datos
    // del objeto y lanza excepciones.
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
