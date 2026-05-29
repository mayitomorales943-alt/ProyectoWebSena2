package controlador;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import modelo.Usuario;
import util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query; // Query de Hibernate, no confundir con java.sql

/**
 * Servlet encargado de validar el inicio de sesión del usuario.
 * 
 * Recibe correo y contraseña desde el formulario de login en index.html,
 * consulta la base de datos usando HQL (Hibernate Query Language) y decide
 * si el usuario puede entrar al dashboard o si se le devuelve al login.
 * 
 * Este servlet fue el que más me complicó migrar a Hibernate, porque
 * aquí se usa HQL en vez de SQL normal, y la sintaxis es un poco diferente.
 * En HQL se consulta sobre la CLASE Java (Usuario), no sobre la tabla de MySQL.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/LoginServlet"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Obtenemos las credenciales que el usuario ingresó en el formulario
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        
        Session session = null;
        
        try {
            // Abrimos la sesión de Hibernate para poder hacer la consulta
            session = HibernateUtil.getSessionFactory().openSession();
            
            // ---- AQUÍ ESTÁ LA DIFERENCIA CLAVE CON JDBC ----
            // Antes en JDBC escribíamos:
            //   "SELECT * FROM usuarios WHERE correo = ? AND password = ?"
            // 
            // Con Hibernate usamos HQL (Hibernate Query Language). La diferencia
            // es que en HQL NO escribimos el nombre de la tabla ("usuarios"),
            // sino el nombre de la CLASE Java ("Usuario"). Y en vez de usar
            // columnas, usamos los ATRIBUTOS de la clase (U.correo, U.password).
            // Esto me confundió bastante al principio, pero tiene sentido
            // porque Hibernate trabaja con objetos, no con tablas directamente.
            String hql = "FROM Usuario U WHERE U.correo = :correo AND U.password = :password";
            
            // Creamos el objeto Query y le decimos que el resultado será de tipo Usuario
            Query<Usuario> query = session.createQuery(hql, Usuario.class);
            
            // Asignamos los parámetros con nombre (:correo y :password).
            // Esto es más seguro que concatenar strings porque previene
            // ataques de inyección SQL. Hibernate se encarga de escapar
            // los caracteres peligrosos automáticamente.
            query.setParameter("correo", correo);
            query.setParameter("password", password);
            
            // uniqueResult() devuelve UN solo objeto Usuario si encuentra coincidencia,
            // o null si no hay ningún usuario con ese correo y contraseña.
            Usuario usuario = query.uniqueResult();
            
            if (usuario != null) {
                // Si encontró al usuario, lo mandamos al panel de administración.
                // sendRedirect() cambia la URL en el navegador a dashboard.html.
                response.sendRedirect("dashboard.html");
            } else {
                // Si las credenciales son incorrectas, lo devolvemos al login
                // con un parámetro "error=1" que podríamos usar después para
                // mostrar un mensaje de "Credenciales inválidas".
                response.sendRedirect("index.html?error=1");
            }
            
        } catch (Exception e) {
            System.err.println("Error en el login con Hibernate: " + e.getMessage());
        } finally {
            // Cerramos la sesión siempre, pase lo que pase
            if (session != null) {
                session.close();
            }
        }
    }
}