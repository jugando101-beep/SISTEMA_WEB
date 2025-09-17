package servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/ChatbotServlet")


public class ChatbotServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        // 🔹 Cambio aquí: Content-Type ahora es text/plain
        response.setContentType("text/plain;charset=UTF-8");

        String mensaje = request.getParameter("mensaje");
        String respuesta;

        String mensajeLowerCase = (mensaje != null) ? mensaje.toLowerCase() : "";

        if (mensajeLowerCase.contains("hola") || mensajeLowerCase.contains("saludos") || mensajeLowerCase.contains("buenos dias")) {
            respuesta = "¡Hola! 👋 Soy tu asistente virtual. ¿En qué puedo ayudarte hoy?";
        } else if (mensajeLowerCase.contains("usuario") || mensajeLowerCase.contains("administrador") || mensajeLowerCase.contains("cuenta")) {
            respuesta = "Claro, para gestionar usuarios, ve a la sección 'Usuarios' en el menú principal.";
        } else if (mensajeLowerCase.contains("producto") || mensajeLowerCase.contains("articulo") || mensajeLowerCase.contains("stock")) {
            respuesta = "Puedes ver y administrar los productos y su stock desde la opción 'Productos'.";
        } else if (mensajeLowerCase.contains("compra") || mensajeLowerCase.contains("orden")) {
            respuesta = "Si necesitas revisar una compra o una orden, ve a la sección de reportes de compras o consulta tus órdenes pendientes.";
        } else if (mensajeLowerCase.contains("reporte") || mensajeLowerCase.contains("informe")) {
            respuesta = "Los reportes de ventas y otros informes están disponibles en la sección 'Reportes'.";
        } else if (mensajeLowerCase.contains("gracias")) {
            respuesta = "¡De nada! Estoy para ayudarte. 😊";
        } else if (mensajeLowerCase.contains("adios") || mensajeLowerCase.contains("chao") || mensajeLowerCase.contains("salir")) {
            respuesta = "¡Hasta pronto! Que tengas un excelente día.";
        } else {
            respuesta = "Lo siento, aún no tengo una respuesta para eso. ¿Podrías reformular tu pregunta?";
        }

        try (PrintWriter out = response.getWriter()) {
            // 🔹 Cambio aquí: Enviamos la respuesta como texto simple
            out.print(respuesta);
        }
    }
}