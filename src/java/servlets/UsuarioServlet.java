package servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/UsuarioServlet")
public class UsuarioServlet extends HttpServlet {

    private Connection conectar() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/control_almacen", "root", "");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String accion = req.getParameter("accion");

        try (Connection conn = conectar()) {
            switch (accion) {
                case "crear":
                    crear(conn, req, resp);
                    return;
                case "modificar":
                    modificar(conn, req, resp);
                    return;
                case "eliminar":
                    darDeBaja(conn, req, resp);
                    return;
                case "habilitar":
                    habilitar(conn, req);
                    break;
            }
        } catch (Exception e) {
            resp.sendRedirect("usuarios.jsp?error=" + e.getMessage());
            return;
        }

        resp.sendRedirect("usuarios.jsp");
    }

    private void crear(Connection conn, HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {

        String nombre = req.getParameter("nombre").toUpperCase().trim();
        String apellido = req.getParameter("apellido").toUpperCase().trim();
        String dni = req.getParameter("dni").trim();
        String celular = req.getParameter("celular") != null ? req.getParameter("celular").trim().toUpperCase() : "";
        String direccion = req.getParameter("direccion").toUpperCase().trim();
        String email = req.getParameter("email").trim().toLowerCase();
        String contraseña = req.getParameter("contraseña");
        int id_tipo = Integer.parseInt(req.getParameter("id_tipo"));

        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty() || email.isEmpty() || contraseña == null || contraseña.trim().isEmpty()) {

            resp.sendRedirect("usuarios.jsp?error=Todos los campos obligatorios deben estar completos.");
            return;
        }

        if (!dni.matches("\\d{8}")) {
            resp.sendRedirect("usuarios.jsp?error=El DNI debe contener exactamente 8 dígitos numéricos.");
            return;
        }

        if (!celular.isEmpty() && !celular.matches("\\d{9}")) {
            resp.sendRedirect("usuarios.jsp?error=El celular debe tener exactamente 9 dígitos numéricos.");
            return;
        }

        try (PreparedStatement chk = conn.prepareStatement("SELECT COUNT(*) FROM usuarios WHERE dni = ? OR email = ?")) {
            chk.setString(1, dni);
            chk.setString(2, email);
            ResultSet rs = chk.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                resp.sendRedirect("usuarios.jsp?error=El DNI o correo ya está registrado.");
                return;
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO usuarios(nombre, apellido, dni, celular, direccion, email, contraseña, id_tipo, estado, fecha_cambio_contraseña) "
                        + "VALUES (?, ?, ?, ?, ?, ?, SHA2(?,256), ?, 'ACTIVO', CURRENT_DATE)")) {
            ps.setString(1, nombre);
            ps.setString(2, apellido);
            ps.setString(3, dni);
            ps.setString(4, celular);
            ps.setString(5, direccion);
            ps.setString(6, email);
            ps.setString(7, contraseña);
            ps.setInt(8, id_tipo);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate entry")) {
                resp.sendRedirect("usuarios.jsp?error=No se puede guardar. El DNI o correo ya está registrado.");
            } else {
                throw ex;
            }
            return;
        }

        resp.sendRedirect("usuarios.jsp");
    }

    private void modificar(Connection conn, HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {

        int id = Integer.parseInt(req.getParameter("codigo_usuario"));
        String nombre = req.getParameter("nombre").toUpperCase().trim();
        String apellido = req.getParameter("apellido").toUpperCase().trim();
        String dni = req.getParameter("dni").trim();
        String celular = req.getParameter("celular") != null ? req.getParameter("celular").trim().toUpperCase() : "";
        // MODIFICACIÓN: Manejar 'direccion' de forma segura para evitar NullPointerException si es null
        String direccion = req.getParameter("direccion") != null ? req.getParameter("direccion").toUpperCase().trim() : "";
        String email = req.getParameter("email").trim().toLowerCase();
        String contraseña = req.getParameter("contraseña").trim();
        int id_tipo = Integer.parseInt(req.getParameter("id_tipo"));

        HttpSession session = req.getSession();
        String usuarioActual = (String) session.getAttribute("usuario");
        boolean actualizarContraseña = true;

        // MODIFICACIÓN: Quitar direccion.isEmpty() de la primera validación obligatoria
        // para que no falle si no se edita y 'direccion' estaba vacía.
        if (nombre.isEmpty() || apellido.isEmpty() || dni.isEmpty() || email.isEmpty() || contraseña.isEmpty()) {
            resp.sendRedirect("usuarios.jsp?error=No se puede modificar. Todos los campos son obligatorios.");
            return;
        }

        if (!dni.matches("\\d{8}")) {
            resp.sendRedirect("usuarios.jsp?error=El DNI debe tener exactamente 8 dígitos numéricos.");
            return;
        }

        if (!celular.isEmpty() && !celular.matches("\\d{9}")) {
            resp.sendRedirect("usuarios.jsp?error=El celular debe tener exactamente 9 dígitos numéricos.");
            return;
        }

        if ("********".equals(contraseña)) {
            actualizarContraseña = false; // no actualizar si es visual
        }

        try (PreparedStatement chk = conn.prepareStatement("SELECT estado FROM usuarios WHERE codigo_usuario = ?")) {
            chk.setInt(1, id);
            ResultSet rs = chk.executeQuery();
            if (rs.next()) {
                String estado = rs.getString("estado");
                if (!"ACTIVO".equalsIgnoreCase(estado)) {
                    resp.sendRedirect("usuarios.jsp?error=No se puede modificar un usuario inactivo. Debe estar ACTIVO.");
                    return;
                }
            }
        }

        try {
            PreparedStatement ps;
            if (actualizarContraseña) {
                ps = conn.prepareStatement(
                        "UPDATE usuarios SET nombre=?, apellido=?, dni=?, celular=?, direccion=?, email=?, contraseña=SHA2(?,256), id_tipo=?, fecha_cambio_contraseña=CURRENT_DATE WHERE codigo_usuario=?");
                ps.setString(1, nombre);
                ps.setString(2, apellido);
                ps.setString(3, dni);
                ps.setString(4, celular);
                ps.setString(5, direccion);
                ps.setString(6, email);
                ps.setString(7, contraseña);
                ps.setInt(8, id_tipo);
                ps.setInt(9, id);
            } else {
                ps = conn.prepareStatement(
                        "UPDATE usuarios SET nombre=?, apellido=?, dni=?, celular=?, direccion=?, email=?, id_tipo=? WHERE codigo_usuario=?");
                ps.setString(1, nombre);
                ps.setString(2, apellido);
                ps.setString(3, dni);
                ps.setString(4, celular);
                ps.setString(5, direccion);
                ps.setString(6, email);
                ps.setInt(7, id_tipo);
                ps.setInt(8, id);
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getMessage().contains("Duplicate entry")) {
                resp.sendRedirect("usuarios.jsp?error=No se puede modificar. El DNI o correo ya está registrado.");
            } else {
                throw ex;
            }
            return;
        }

        if (email.equalsIgnoreCase(usuarioActual)) {
            session.invalidate();
            resp.sendRedirect("index.jsp?msg=Se modificó su cuenta. La sesión se ha cerrado para aplicar los cambios.");
        } else {
            resp.sendRedirect("usuarios.jsp");
        }
    }

    private void darDeBaja(Connection conn, HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));

        String correoEliminado = "";
        try (PreparedStatement ps = conn.prepareStatement("SELECT email FROM usuarios WHERE codigo_usuario=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                correoEliminado = rs.getString("email");
            }
        }

        String usuarioActual = (String) req.getSession().getAttribute("usuario");
        if (correoEliminado.equalsIgnoreCase(usuarioActual)) {
            resp.sendRedirect("usuarios.jsp?error=No puedes darte de baja a ti mismo. Solo otro administrador puede hacerlo.");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement("UPDATE usuarios SET estado='INACTIVO' WHERE codigo_usuario=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }

        resp.sendRedirect("usuarios.jsp");
    }

    private void habilitar(Connection conn, HttpServletRequest req) throws SQLException {
        int id = Integer.parseInt(req.getParameter("id"));
        try (PreparedStatement ps = conn.prepareStatement("UPDATE usuarios SET estado='ACTIVO' WHERE codigo_usuario=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}