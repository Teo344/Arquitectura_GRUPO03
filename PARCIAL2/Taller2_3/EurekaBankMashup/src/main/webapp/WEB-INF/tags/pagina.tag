<%--
    Documento HTML común: tema "Azul", fuentes y comportamiento (css/estilos.css + js/app.js).

    Con sesión iniciada (sessionScope.usuario) dibuja además el MENÚ LATERAL (menuLateral.tag) y
    pone la página dentro del área principal: ninguna vista tiene que incluirlo. Sin sesión (login)
    la página se dibuja sola, como antes.

    Cada módulo agrega SU propio CSS/JS sin editar este archivo, con dos atributos opcionales
    (lista separada por comas; una ruta que empieza con / es relativa a la aplicación):
        <t:pagina titulo="Agencias"
                  estilos="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css,/css/agencias.css"
                  scripts="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js,/js/mapa.js">
    Los scripts se cargan con defer, en el orden escrito y después de app.js.
--%>
<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="estilos" %>
<%@ attribute name="scripts" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="conMenu" value="${not empty sessionScope.usuario}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>EurekaBank Mashup | <c:out value="${titulo}"/></title>
    <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Crect width='24' height='24' rx='6.7' fill='%231D56CC'/%3E%3Cpath fill='white' transform='translate(4.8 4.8) scale(0.6)' d='M4,10h3v7H4zM10.5,10h3v7h-3zM2,19h20v3H2zM17,10h3v7h-3zM12,1L2,6v2h20V6z'/%3E%3C/svg%3E">
    <link rel="stylesheet" href="${raiz}/css/estilos.css">
    <c:if test="${conMenu}"><link rel="stylesheet" href="${raiz}/css/navegacion.css"></c:if>
    <c:forTokens items="${estilos}" delims="," var="hoja">
        <c:set var="hoja" value="${fn:trim(hoja)}"/>
        <link rel="stylesheet" href="${fn:startsWith(hoja, '/') ? raiz.concat(hoja) : hoja}">
    </c:forTokens>
    <script src="${raiz}/js/app.js" defer></script>
    <c:forTokens items="${scripts}" delims="," var="guion">
        <c:set var="guion" value="${fn:trim(guion)}"/>
        <script src="${fn:startsWith(guion, '/') ? raiz.concat(guion) : guion}" defer></script>
    </c:forTokens>
</head>
<c:choose>
    <c:when test="${conMenu}">
<body class="con-menu">
<a class="saltar-contenido" href="#area-principal">Saltar al contenido</a>
<div class="app">
    <t:menuLateral/>
    <div class="app-principal" id="area-principal" tabindex="-1">
        <jsp:doBody/>
    </div>
</div>
</body>
    </c:when>
    <c:otherwise>
<body>
<jsp:doBody/>
</body>
    </c:otherwise>
</c:choose>
</html>
