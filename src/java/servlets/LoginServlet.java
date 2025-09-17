package servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email").toUpperCase();
        String password = request.getParameter("password");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                // ***** CAMBIO CLAVE AQUÍ: Añadir serverTimezone y useSSL *****
                "jdbc:mysql://localhost:3306/control_almacen?serverTimezone=America/Lima&useSSL=false",
                "root", "");

            String sql = "SELECT u.codigo_usuario, u.nombre, t.descripcion AS tipo, u.estado, u.fecha_cambio_contraseña " +
                         "FROM usuarios u " +
                         "JOIN tipo_usuario t ON u.id_tipo = t.id_tipo " +
                         "WHERE UPPER(u.email) = ? AND u.contraseña = SHA2(?, 256)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password); // Asegúrate de que las contraseñas en tu DB estén almacenadas como SHA2(pass, 256)
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String estado = rs.getString("estado");
                if (!"ACTIVO".equalsIgnoreCase(estado)) {
                    response.sendRedirect("index.jsp?error=inhabilitado");
                    return;
                }

                HttpSession session = request.getSession();

                // ***** AJUSTES IMPORTANTES PARA COMPATIBILIDAD CON operador.jsp y GuardarOrdenCompraServlet *****
                // El servlet GuardarOrdenCompraServlet busca "idUsuario" en la sesión
                session.setAttribute("idUsuario", rs.getInt("codigo_usuario"));
                // operador.jsp busca "nombreUsuario" para el saludo
                session.setAttribute("nombreUsuario", rs.getString("nombre"));
                // operador.jsp podría usar "rolUsuario" para lógica de interfaz (aunque actualmente no lo hace directamente)
                session.setAttribute("rolUsuario", rs.getString("tipo"));

                // Mantener tus atributos de sesión existentes si los usas en otras partes
                session.setAttribute("usuario", rs.getString("nombre")); // Duplicado de nombreUsuario, puedes simplificar
                session.setAttribute("email", email);
                session.setAttribute("codigo_usuario", rs.getInt("codigo_usuario")); // Duplicado de idUsuario, puedes simplificar
                session.setAttribute("rol", rs.getString("tipo")); // Duplicado de rolUsuario, puedes simplificar

                // Verificación de vencimiento de contraseña (cada 90 días)
                Date fechaCambio = rs.getDate("fecha_cambio_contraseña");
                if (fechaCambio != null) {
                    LocalDate ultimaFecha = fechaCambio.toLocalDate();
                    LocalDate hoy = LocalDate.now();
                    long diasPasados = ChronoUnit.DAYS.between(ultimaFecha, hoy);
                    boolean alerta = diasPasados >= 90;
                    
                    session.setAttribute("alertaCambioClave_" + email, alerta);
                }

                if ("Administrador".equalsIgnoreCase(rs.getString("tipo"))) {
                    response.sendRedirect("admin.jsp");
                } else {
                    // Si el rol no es "Administrador", redirige a operador.jsp (Gestión de Compras)
                    response.sendRedirect("operador.jsp");
                }
            } else {
                response.sendRedirect("index.jsp?error=credenciales");
            }

            // Cerrar recursos de la base de datos
            // Lo mejor es usar try-with-resources o un bloque finally para asegurar el cierre.
            // Para mantener tu estructura, lo dejo así, pero tenlo en cuenta para sistemas robustos.
            if (rs != null) { try { rs.close(); } catch (SQLException e) { e.printStackTrace(); } }
            if (ps != null) { try { ps.close(); } catch (SQLException e) { e.printStackTrace(); } }
            if (conn != null) { try { conn.close(); } catch (SQLException e) { e.printStackTrace(); } }

        } catch (SQLException e) {
            e.printStackTrace(); // Imprime la traza de la excepción para depuración
            throw new ServletException("Error de base de datos al iniciar sesión: " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            e.printStackTrace(); // Imprime la traza de la excepción para depuración
            throw new ServletException("Error de Driver JDBC: " + e.getMessage(), e);
        }
    }
}