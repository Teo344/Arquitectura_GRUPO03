<%--
    Documento común de TicketPremium: barra superior con el menú según el rol, avisos y contenido.
--%>
<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="seccion" %>
<%@ attribute name="cabecera" fragment="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="u" value="${sessionScope.usuarioSesion}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>TicketPremium | <c:out value="${titulo}"/></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Oswald:wght@500;700&family=Inter:wght@400;600&family=JetBrains+Mono:wght@500&display=swap">
    <link rel="stylesheet" href="${ctx}/css/ticketpremium.css">
    <jsp:invoke fragment="cabecera"/>
    <script src="${ctx}/js/ticketpremium.js" defer></script>
</head>
<body>
<header class="barra">
    <a class="marca" href="${ctx}/inicio">&#127915; TICKET PREMIUM MONSTER</a>
    <nav>
        <a href="${ctx}/inicio" class="${seccion == 'inicio' ? 'activo' : ''}">Inicio</a>
        <a href="${ctx}/partidos" class="${seccion == 'partidos' ? 'activo' : ''}">Partidos</a>
        <c:if test="${not empty u}">
            <a href="${ctx}/compras" class="${seccion == 'compras' ? 'activo' : ''}">${u.esAdmin() ? 'Facturas' : 'Mis compras'}</a>
            <a href="${ctx}/carrito" class="${seccion == 'carrito' ? 'activo' : ''}">Carrito</a>
            <c:if test="${u.esAdmin()}">
                <a href="${ctx}/admin" class="admin ${seccion == 'admin' ? 'activo' : ''}">Administración</a>
                <a href="${ctx}/reporte" class="admin ${seccion == 'reporte' ? 'activo' : ''}">Reporte</a>
            </c:if>
        </c:if>
    </nav>
    <div class="usuario">
        <c:choose>
            <c:when test="${not empty u}">
                <span class="mono"><c:out value="${u.nombre()}"/> (${u.rol()})</span>
                <form method="post" action="${ctx}/salir">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <button class="boton contorno">Cerrar sesión</button>
                </form>
            </c:when>
            <c:otherwise><a class="boton contorno" href="${ctx}/login">Iniciar sesión</a></c:otherwise>
        </c:choose>
    </div>
</header>
<main class="contenido">
    <c:if test="${not empty mensaje}">
        <div class="alerta ${mensajeError ? 'error' : 'exito'}" role="alert"><c:out value="${mensaje}"/></div>
    </c:if>
    <jsp:doBody/>
</main>
</body>
</html>
