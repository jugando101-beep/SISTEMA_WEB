<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page session="true" %>
<%
    String usuario = (String) session.getAttribute("usuario");
    String rol = (String) session.getAttribute("rol");

    if (usuario == null || !"Operador".equalsIgnoreCase(rol)) {
        response.sendRedirect("index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MUNDO TECNOLÓGICO: Panel Operador</title>
    <link href="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f7f6;
            margin: 0;
            display: flex;
        }
        .sidebar {
            width: 250px;
            background-color: #007bff;
            color: white;
            padding-top: 20px;
            height: 100vh;
            position: fixed;
            box-shadow: 2px 0 5px rgba(0,0,0,0.1);
            border-right: 1px solid rgba(0,0,0,.1);
        }
        .sidebar a {
            color: white;
            padding: 15px 20px;
            text-decoration: none;
            display: block;
            transition: background-color 0.3s ease;
        }
        .sidebar a:hover {
            background-color: #0056b3;
            text-decoration: none;
        }
        .sidebar .active {
            background-color: #0056b3;
        }
        .content {
            margin-left: 250px;
            flex-grow: 1;
            padding: 20px;
            width: calc(100% - 250px);
        }
        .navbar {
            background-color: #007bff;
            color: white;
            padding: 10px 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            width: 100%;
            margin-bottom: 20px;
            border-radius: 5px;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }
        .navbar .btn-danger {
            background-color: #dc3545;
            border-color: #dc3545;
            color: white;
        }
        .navbar .btn-danger:hover {
            background-color: #c82333;
            border-color: #bd2130;
        }
        .card {
            margin-bottom: 20px;
            border-radius: 8px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.05);
        }
        .card-header {
            background-color: #f8f9fa;
            border-bottom: 1px solid #e9ecef;
            font-weight: bold;
            padding: 15px 20px;
            display: flex;
            align-items: center;
        }
        .card-header .fas {
            margin-right: 10px;
        }
        .carousel-item {
            min-height: 220px;
        }
        .carousel-indicators li {
            background-color: #007bff;
        }
    </style>
</head>
<body>

    <!-- Sidebar -->
    <div class="sidebar border-end">
        <h4 class="text-center mb-4">MUNDO TECNOLÓGICO</h4>
        <h5 class="px-3">Opciones</h5>
        <ul class="nav flex-column px-3">
            <li class="nav-item">
                <a class="nav-link active" href="operador.jsp">
                    <i class="fas fa-info-circle"></i> Nosotros
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="entrada.jsp">
                    <i class="fas fa-file-invoice"></i> Órdenes de Compra
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="salida.jsp">
                    <i class="fas fa-shopping-cart"></i> Órdenes de Venta
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="ReporteGeneral.jsp">
                    <i class="fas fa-chart-bar"></i> Reportes Gráficos
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="cambiar_clave.jsp">
                    <i class="fas fa-key"></i> Cambiar contraseña
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="https://mailtrap.io/signin" target="_blank">
                    <i class="fas fa-envelope"></i> Correo
                </a>

            </li>
            <li class="nav-item">
                <a class="nav-link" href="index.jsp">
                    <i class="fas fa-sign-out-alt"></i> Cerrar Sesión
                </a>
            </li>
        </ul>
    </div>

    <!-- Contenido principal -->
    <div class="content">
        <div class="navbar">
            <span>Bienvenido, <%= usuario != null ? usuario.toUpperCase() : "OPERADOR" %></span>
            <a href="cerrar_sesion.jsp" class="btn btn-danger btn-sm">Cerrar sesión</a>
        </div>

        <!-- Alerta de cambio de contraseña -->
        <%
            String emailSesion = (String) session.getAttribute("email");
            Object alertaObj = session.getAttribute("alertaCambioClave_" + emailSesion);
            boolean mostrarAlerta = false;

            if (alertaObj instanceof Boolean) {
                mostrarAlerta = (Boolean) alertaObj;
            }

            if (mostrarAlerta) {
        %>
        <div class="alert alert-warning text-center">
            Han pasado más de 3 meses desde el último cambio de contraseña. Por seguridad, actualízala pronto.
            <a href="cambiar_clave.jsp" class="btn btn-sm btn-warning ml-2">Cambiar ahora</a>
        </div>
        <%
            }
        %>

        <div class="card">
            <div class="card-header">
                <i class="fas fa-user-circle"></i> Panel del Operador
            </div>
            <div class="card-body">
                <h3>Bienvenido</h3>
                <p>Desde aquí puedes gestionar las órdenes de compra y venta, así como consultar reportes.</p>
                <p>Utiliza el menú lateral para navegar por las diferentes secciones del sistema.</p>

                <!-- Carrusel informativo -->
                <div id="infoCarousel" class="carousel slide mt-4" data-ride="carousel" data-interval="4000">
                    
                    <!-- Indicadores -->
                    <ol class="carousel-indicators">
                        <li data-target="#infoCarousel" data-slide-to="0" class="active"></li>
                        <li data-target="#infoCarousel" data-slide-to="1"></li>
                        <li data-target="#infoCarousel" data-slide-to="2"></li>
                        <li data-target="#infoCarousel" data-slide-to="3"></li>
                    </ol>

                    <div class="carousel-inner">
                        <!-- Slide 1 -->
                        <div class="carousel-item active">
                            <div class="card">
                                <div class="card-header bg-primary text-white">
                                    <i class="fas fa-building"></i> ¿Quiénes Somos?
                                </div>
                                <div class="card-body">
                                    <p>Somos una empresa especializada en brindar soluciones integrales en TIC. Contamos con profesionales con sólidos valores y amplia experiencia en el mercado.</p>
                                    <ul>
                                        <li><strong>Nombre:</strong> Mundo Tecnológico E.I.R.L.</li>
                                        <li><strong>Sector:</strong> Tecnología</li>
                                        <li><strong>Tamaño:</strong> Pequeña empresa</li>
                                        <li><strong>Ubicación:</strong> Av. Esteban Campodónico N° 315, Lima – Perú</li>
                                    </ul>
                                </div>
                            </div>
                        </div>

                        <!-- Slide 2 -->
                        <div class="carousel-item">
                            <div class="card">
                                <div class="card-header bg-success text-white">
                                    <i class="fas fa-cogs"></i> ¿Qué Hacemos?
                                </div>
                                <div class="card-body">
                                    <p>Desarrollamos un programa informático con interfaz gráfica en Java (NetBeans), para gestionar entradas y salidas de productos del almacén y controlar sus movimientos.</p>
                                </div>
                            </div>
                        </div>

                        <!-- Slide 3 -->
                        <div class="carousel-item">
                            <div class="card">
                                <div class="card-header bg-warning text-dark">
                                    <i class="fas fa-bullseye"></i> Nuestra Misión
                                </div>
                                <div class="card-body">
                                    <p>Diseñar una interfaz de software intuitiva y eficiente para facilitar el registro de ingresos y salidas de productos, incluyendo ventas, demostraciones y envíos externos.</p>
                                </div>
                            </div>
                        </div>

                        <!-- Slide 4 -->
                        <div class="carousel-item">
                            <div class="card">
                                <div class="card-header bg-info text-white">
                                    <i class="fas fa-eye"></i> Nuestra Visión
                                </div>
                                <div class="card-body">
                                    <p>Ser líderes en soluciones tecnológicas para la gestión de almacenes, ofreciendo herramientas seguras, rápidas y amigables para pequeñas y medianas empresas.</p>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Controles -->
                    <a class="carousel-control-prev" href="#infoCarousel" role="button" data-slide="prev">
                        <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                        <span class="sr-only">Anterior</span>
                    </a>
                    <a class="carousel-control-next" href="#infoCarousel" role="button" data-slide="next">
                        <span class="carousel-control-next-icon" aria-hidden="true"></span>
                        <span class="sr-only">Siguiente</span>
                    </a>
                </div>
            </div>
        </div>
    </div>

    <!-- Scripts al final para mejor rendimiento -->
    <script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
