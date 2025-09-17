<%@ page contentType="text/html; charset=UTF-8" language="java" session="true" %>
<%
    String usuario = (String) session.getAttribute("usuario");
    String rol = (String) session.getAttribute("rol");
    if (usuario == null || !"Administrador".equalsIgnoreCase(rol)) {
        response.sendRedirect("index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Panel Administrador</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background-color: #f8f9fa;
        }

        .sidebar {
            background-color: #e3f2fd;
            height: 100vh;
            width: 270px;
            position: fixed;
            top: 56px; /* Altura de la navbar */
            left: 0;
            padding-top: 20px;
        }

        .content {
            margin-left: 270px;
            margin-top: 70px; /* espacio para la navbar */
            padding: 20px;
        }
    </style>
</head>
<body>

<!-- Barra superior -->
<nav class="navbar navbar-expand-lg navbar-dark bg-primary fixed-top">
    <div class="container-fluid px-4">
        <span class="navbar-brand fw-bold">Panel Principal</span>
        <div class="mx-auto text-white fw-bold">MUNDO TECNOLÓGICO</div>
        <div class="ms-auto text-white">
            Bienvenido, <%= usuario %>
            <a href="index.jsp" class="btn btn-outline-light btn-sm ms-2">Cerrar sesión</a>
        </div>
    </div>
</nav>

<%
    String emailSesion = (String) session.getAttribute("email");
    Object alertaObj = session.getAttribute("alertaCambioClave_" + emailSesion);
    boolean mostrarAlerta = false;

    if (alertaObj instanceof Boolean) {
        mostrarAlerta = (Boolean) alertaObj;
    }

    if (mostrarAlerta) {
%>
    <div class="alert alert-warning text-center m-0 mt-5">
        Han pasado más de 3 meses desde el último cambio de contraseña. Por seguridad, actualízala pronto.
    </div>
<%
    }
%>

<!-- Contenedor principal -->
<div class="d-flex">
    <!-- Menú lateral -->
    <div class="sidebar border-end">
        <h5 class="px-3">Opciones</h5>
        <ul class="nav flex-column px-3">
            <li class="nav-item"><a class="nav-link" href="usuarios.jsp">👤 Usuarios</a></li>
            <li class="nav-item"><a class="nav-link" href="productos.jsp">📦 Productos</a></li>
            <li class="nav-item"><a class="nav-link" href="categoria.jsp">📂 Categorías</a></li>
            <li class="nav-item"><a class="nav-link" href="proveedor.jsp">🚚 Proveedores</a></li>
            <li class="nav-item"><a class="nav-link" href="cliente.jsp">🧾 Clientes</a></li>
            <li class="nav-item"><a class="nav-link" href="entrada.jsp">🛒️ Registro de Compras</a></li>
            <li class="nav-item"><a class="nav-link" href="salida.jsp">💰️ Registro de Ventas</a></li>
            
            <li class="nav-item"><a class="nav-link" href="ReporteGeneral.jsp">📊 Reportes Gráficos</a></li>
            
            <li class="nav-item"><a class="nav-link" href="cambiar_clave.jsp">🔑 Cambiar contraseña</a></li>
            <li class="nav-item"><a class="nav-link text-danger" href="index.jsp">🔒 Cerrar sesión</a></li>
        </ul>
    </div>

    <!-- Contenido -->
    <div class="content">
        <h3>Bienvenido al panel del administrador</h3>
        <p>Utiliza el menú lateral para gestionar el sistema.</p>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
