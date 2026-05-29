package controlador;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// Importamos nuestra clase entidad y la utilidad de Hibernate.
// Antes aquí importábamos java.sql.Connection y java.sql.PreparedStatement
// porque usábamos JDBC puro. Con Hibernate ya no necesitamos nada de eso.
import modelo.Usuario;
import util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.net.URLEncoder;

/**
 * Servlet encargado de registrar nuevos usuarios en la base de datos.
 * 
 * Recibe los datos del formulario de registro (nombre, correo, contraseña)
 * desde el index.html y los guarda en la tabla "usuarios" de MySQL
 * usando Hibernate en vez de sentencias SQL manuales.
 * 
 * La URL "/RegistroServlet" es la que se configura en el atributo "action"
 * del formulario HTML.
 */
@WebServlet(name = "RegistroServlet", urlPatterns = {"/RegistroServlet"})
public class RegistroServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Recibimos los datos que el usuario escribió en el formulario HTML.
        // request.getParameter() obtiene el valor del campo cuyo atributo "name"
        // coincida con el texto que le pasamos.
        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String password = request.getParameter("password"); 
        
        // --- VALIDACIONES DEL LADO DEL SERVIDOR ---
        // Validar nombre (no vacío, min 3 letras, solo letras y espacios)
        if (nombre == null || nombre.trim().isEmpty() || nombre.length() < 3) {
            response.sendRedirect("index.html?errorReg=El nombre debe tener al menos 3 caracteres.");
            return;
        }
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            response.sendRedirect("index.html?errorReg=" + URLEncoder.encode("El nombre solo debe contener letras y espacios.", "UTF-8"));
            return;
        }
        
        // Validar correo (formato básico)
        if (correo == null || !correo.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            response.sendRedirect("index.html?errorReg=" + URLEncoder.encode("Formato de correo inválido.", "UTF-8"));
            return;
        }
        
        // Validar contraseña (longitud mínima 6)
        if (password == null || password.length() < 6) {
            response.sendRedirect("index.html?errorReg=" + URLEncoder.encode("La contraseña debe tener mínimo 6 caracteres.", "UTF-8"));
            return;
        }
        // --- FIN DE VALIDACIONES ---

        // Creamos un objeto Usuario con los datos del formulario.
        // Esto es lo bonito de Hibernate: trabajamos con objetos Java
        // en lugar de armar cadenas SQL como hacíamos antes con:
        // "INSERT INTO usuarios (nombre, correo, password) VALUES (?, ?, ?)"
        Usuario usuario = new Usuario(nombre, correo, password);
        
        // Declaramos la sesión y la transacción fuera del try para poder
        // cerrarlas en el finally. Esto me costó entenderlo al inicio,
        // pero es una buena práctica para evitar que las conexiones queden
        // abiertas si algo falla.
        Session session = null;
        Transaction tx = null;
        
        try {
            // Abrimos una sesión de Hibernate (es como el "Connection" de JDBC).
            session = HibernateUtil.getSessionFactory().openSession();
            
            // Iniciamos una transacción. En bases de datos, una transacción
            // garantiza que si algo falla a la mitad, NADA se guarda (todo o nada).
            tx = session.beginTransaction();
            
            // ¡Esta línea reemplaza TODO el código de PreparedStatement!
            // session.save() toma el objeto Usuario y genera internamente
            // el INSERT INTO con todos sus campos. Muy práctico.
            session.save(usuario);
            
            // Confirmamos la transacción. Aquí es cuando realmente se ejecuta
            // el INSERT en MySQL.
            tx.commit();
            
            System.out.println("¡Usuario guardado con Hibernate con éxito!");
        } catch (Exception e) {
            // Si algo sale mal (por ejemplo, correo duplicado o BD caída),
            // hacemos rollback para deshacer cualquier cambio parcial.
            if (tx != null) {
                tx.rollback();
            }
            System.err.println("Error al insertar con Hibernate: " + e.getMessage());
        } finally {
            // SIEMPRE cerramos la sesión para liberar recursos.
            // Esto es equivalente al con.close() que hacíamos antes.
            if (session != null) {
                session.close();
            }
        }

        // Redirigimos a la página de inicio con un parámetro de éxito.
        response.sendRedirect("index.html?successReg=1");
    }
}