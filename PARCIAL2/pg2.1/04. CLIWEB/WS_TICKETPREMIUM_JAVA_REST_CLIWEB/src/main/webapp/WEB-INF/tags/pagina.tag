<%-- Documento HTML común: fuentes, estilos y comportamiento. Con navegacion muestra la barra superior (pantallas con sesión). --%>
<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="activo" %>
<%@ attribute name="navegacion" type="java.lang.Boolean" %>
<%@ attribute name="mapa" type="java.lang.Boolean" %>
<%@ attribute name="lector" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>TicketPremium | <c:out value="${titulo}"/></title>
    <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Crect width='24' height='24' rx='7' fill='%23CDEBDC'/%3E%3Cpath fill='%2323714F' transform='translate(4 4) scale(0.67)' d='M22,10V6c0,-1.11 -0.9,-2 -2,-2H4c-1.1,0 -1.99,0.89 -1.99,2v4c1.1,0 1.99,0.9 1.99,2s-0.89,2 -2,2v4c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2v-4c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2z'/%3E%3C/svg%3E">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/ticketpremium.css?v=20261219">
    <script src="${pageContext.request.contextPath}/js/ticketpremium.js" defer></script>
    <c:if test="${mapa}">
        <%-- Mashup del mapa: Leaflet 1.9.4 con mosaicos de OpenStreetMap --%>
        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" crossorigin="">
        <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js" crossorigin="" defer></script>
        <script src="${pageContext.request.contextPath}/js/mapa.js" defer></script>
    </c:if>
    <c:if test="${lector}">
        <%-- Mashup de pagos QR: lector de códigos html5-qrcode 2.3.8 (cámara o foto) --%>
        <script src="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js" defer></script>
        <script src="${pageContext.request.contextPath}/js/lectorqr.js" defer></script>
    </c:if>
</head>
<body>
<c:if test="${navegacion}"><t:navegacion activo="${activo}"/></c:if>
<jsp:doBody/>
</body>
</html>
