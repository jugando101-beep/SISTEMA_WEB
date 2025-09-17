<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css" rel="stylesheet">

    <meta charset="UTF-8">
    <title>Login - Mundo Tecnológico</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background-color: #f0f2f5;
        }
        .login-card {
            max-width: 400px;
            margin: auto;
        }
        .text-uppercase-input {
            text-transform: uppercase;
        }
        .eye-icon {
    position: absolute;
    top: 38px;
    right: 15px;
    cursor: pointer;
    color: #6c757d;
    z-index: 10;
}

    </style>
</head>
<body>

<main class="d-flex align-items-center min-vh-100 py-3">
    <div class="container">
        <div class="login-card card shadow-lg border-0">
            <div class="card-header bg-primary text-white text-center fw-bold">
                MUNDO TECNOLÓGICO
            </div>
            <div class="card-body p-4">
                <h5 class="text-center mb-4 fw-semibold text-uppercase">Inicio de Sesión</h5>
                <form method="post" action="LoginServlet">
                    <div class="mb-3">
                        <label for="email" class="form-label">Correo electrónico</label>
                        <input type="email" name="email" class="form-control text-uppercase-input" required>
                    </div>
                    <div class="mb-3 position-relative">
    <label for="password" class="form-label">Contraseña</label>
    <input type="password" name="password" id="password" class="form-control" required>
    <i class="bi bi-eye-slash eye-icon"
       onmousedown="mostrar('password', this)"
       onmouseup="ocultar('password', this)"
       onmouseleave="ocultar('password', this)"></i>
</div>

                    <div class="d-grid mb-2">
                        <button type="submit" class="btn btn-primary">Ingresar</button>
                    </div>
                </form>

                <% if (request.getParameter("error") != null) {
                    String error = request.getParameter("error");
                    String mensaje = "";
                    if ("credenciales".equals(error)) {
                        mensaje = "Credenciales incorrectas. Inténtalo de nuevo.";
                    } else if ("inhabilitado".equals(error)) {
                        mensaje = "Usuario inhabilitado. Comuníquese con el administrador del sistema.";
                    }
                %>
                    <div class="alert alert-danger mt-3"><%= mensaje %></div>
                <% } %>

                <div class="text-center mt-3">
                    
                    
                 <!-- <a href="#" onclick="alert('Comunícate con el administrador del sistema para restablecer tu contraseña.')" class="text-decoration-none">¿Olvidaste tu contraseña?</a>  -->

                    <a href="recuperar.jsp" class="text-decoration-none">¿Olvidaste tu contraseña?</a>
                
                
                </div>
            </div>
        </div>
    </div>
</main>
<script>
function mostrar(id, icono) {
    const input = document.getElementById(id);
    input.type = "text";
    icono.classList.remove("bi-eye-slash");
    icono.classList.add("bi-eye");
}

function ocultar(id, icono) {
    const input = document.getElementById(id);
    input.type = "password";
    icono.classList.remove("bi-eye");
    icono.classList.add("bi-eye-slash");
}
</script>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>


<%@ include file="/WEB-INF/jspf/chatbot.jspf" %>


</body>
</html>
