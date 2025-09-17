package servlets;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/control_almacen?serverTimezone=America/Lima";
    private static final String USUARIO = "root"; // reemplaza si tienes otro usuario
    private static final String CONTRASENA = "";  // reemplaza si tu contraseña no está vacía

    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Asegura que el driver esté cargado
            return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Error al cargar el driver de MySQL", e);
        }
    }
}

