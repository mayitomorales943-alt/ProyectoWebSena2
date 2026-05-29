package util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Clase de utilidad para manejar la conexión de Hibernate.
 * 
 * Antes usábamos la clase Conexion.java con DriverManager para conectarnos
 * a MySQL manualmente. Ahora con Hibernate, esta clase reemplaza toda esa
 * lógica. Lo que hace es crear un "SessionFactory" que es como una fábrica
 * de conexiones a la base de datos.
 * 
 * Lo más pesado de esta parte fue entender que el SessionFactory se debe
 * crear UNA SOLA VEZ en toda la vida de la aplicación (por eso se usa
 * el bloque "static"). Si se crea cada vez que un usuario hace login,
 * la aplicación se volvería lentísima.
 */
public class HibernateUtil {
    
    // Esta variable guarda la fábrica de sesiones. Es "static final" porque
    // solo se inicializa una vez cuando arranca el servidor Tomcat.
    private static final SessionFactory sessionFactory;
    
    // Bloque estático: se ejecuta automáticamente cuando la clase se carga
    // por primera vez. Aquí es donde Hibernate lee el archivo hibernate.cfg.xml
    // y establece la conexión con MySQL.
    // Al principio me daba un error de JAXBException aquí porque me faltaban
    // unas librerías (jaxb-api y jaxb-runtime). Fue bastante complicado
    // identificar el problema, pero una vez agregadas las librerías funcionó.
    static {
        try {
            // Configuration().configure() busca el archivo hibernate.cfg.xml
            // dentro de src/java/ y lo lee para saber cómo conectarse a la BD.
            // buildSessionFactory() crea la fábrica con esa configuración.
            sessionFactory = new Configuration().configure().buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    // Este método es el que llaman los Servlets cada vez que necesitan
    // interactuar con la base de datos. Les devuelve la fábrica para que
    // puedan abrir una sesión (openSession) y hacer consultas.
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
