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
import org.hibernate.Transaction;
import java.net.URLEncoder;

/**
 * Servlet encargado de actualizar los datos de un usuario existente.
 * 
 * Este servlet es parte del CRUD (Create, Read, Update, Delete).
 * Recibe un ID de usuario desde el formulario del dashboard y modifica
 * su nombre y correo en la base de datos MySQL usando Hibernate.
 * 
 * Lo interesante de este servlet es que Hibernate primero busca el usuario
 * por su ID con session.get(), luego le cambiamos los datos con los setters,
 * y al hacer session.update() + commit, Hibernate automáticamente genera
 * el UPDATE SQL correspondiente. Ya no necesitamos escribir a mano:
 * "UPDATE usuarios SET nombre = ?, correo = ? WHERE id = ?"
 */
@WebServlet(name = "ActualizarServlet", urlPatterns = {"/ActualizarServlet"})
public class ActualizarServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Recibimos los datos del formulario de actualización en dashboard.html
        // El ID viene como String desde el formulario, así que toca convertirlo a int.
        String idStr = request.getParameter("id");
        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        
        // --- VALIDACIONES DEL LADO DEL SERVIDOR ---
        if (nombre == null || nombre.trim().isEmpty() || nombre.length() < 3) {
            response.sendRedirect("dashboard.html?errorUpd=" + URLEncoder.encode("El nombre debe tener al menos 3 caracteres.", "UTF-8"));
            return;
        }
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            response.sendRedirect("dashboard.html?errorUpd=" + URLEncoder.encode("El nombre solo debe contener letras.", "UTF-8"));
            return;
        }
        if (correo == null || !correo.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            response.sendRedirect("dashboard.html?errorUpd=" + URLEncoder.encode("Formato de correo inválido.", "UTF-8"));
            return;
        }
        // --- FIN DE VALIDACIONES ---
        
        try {
            // Convertimos el ID de String a int. Si el usuario escribió letras
            // en vez de números, esto lanzará NumberFormatException y lo atrapamos abajo.
            int id = Integer.parseInt(idStr);
            
            Session session = null;
            Transaction tx = null;
            
            try {
                session = HibernateUtil.getSessionFactory().openSession();
                
                // Abrimos la transacción porque vamos a MODIFICAR datos.
                // Las consultas de solo lectura (como el login) no necesitan transacción,
                // pero las operaciones de escritura (insert, update, delete) sí la necesitan.
                tx = session.beginTransaction();
                
                // session.get() busca un registro por su llave primaria (ID).
                // Le pasamos la clase Usuario y el ID, y nos devuelve el objeto completo
                // con todos sus datos (nombre, correo, password, etc.) ya cargados.
                // Si no encuentra ningún usuario con ese ID, devuelve null.
                // Esto es equivalente a: SELECT * FROM usuarios WHERE id = ?
                Usuario usuario = session.get(Usuario.class, id);
                
                if (usuario != null) {
                    // Si encontró al usuario, le cambiamos los datos usando los setters.
                    // Hibernate internamente "detecta" que los valores del objeto cambiaron,
                    // esto se llama "dirty checking" (verificación de cambios).
                    usuario.setNombre(nombre);
                    usuario.setCorreo(correo);
                    
                    // session.update() le dice explícitamente a Hibernate que queremos
                    // guardar estos cambios. Al hacer tx.commit(), Hibernate genera
                    // y ejecuta el UPDATE en MySQL automáticamente.
                    session.update(usuario);
                    tx.commit();
                    
                    System.out.println("¡Usuario con ID " + id + " actualizado con Hibernate!");
                } else {
                    // Si el ID no existe en la base de datos, mostramos un mensaje.
                    // Aquí podríamos mejorar enviando un mensaje de error al usuario
                    // en la vista, pero por ahora solo lo mostramos en consola.
                    System.out.println("No se encontró ningún usuario con el ID: " + id);
                }
                
            } catch (Exception e) {
                // Si algo falla durante la actualización, deshacemos todo (rollback).
                // Por ejemplo, si la BD se cae a la mitad de la operación,
                // el rollback garantiza que los datos no queden corruptos.
                if (tx != null) {
                    tx.rollback();
                }
                System.err.println("Error al actualizar con Hibernate: " + e.getMessage());
            } finally {
                // Cerramos la sesión de Hibernate para liberar la conexión
                if (session != null) {
                    session.close();
                }
            }
            
        } catch (NumberFormatException e) {
            // Este catch atrapa el error si el usuario escribió algo como "abc"
            System.err.println("ID inválido: " + idStr);
            response.sendRedirect("dashboard.html?errorUpd=" + URLEncoder.encode("El ID debe ser un número entero válido.", "UTF-8"));
            return;
        }
        
        // Redirigimos al dashboard con un parámetro de éxito
        response.sendRedirect("dashboard.html?successUpd=1");
    }
}