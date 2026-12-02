<%--
    Opción del menú lateral. Se marca como actual (aria-current="page") si la ruta de la petición
    es "ruta" o alguna de "rutasExtra" (lista separada por comas, p. ej. "/pago/qr,/pago/confirmar").
--%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="ruta" required="true" %>
<%@ attribute name="texto" required="true" %>
<%@ attribute name="icono" required="true" %>
<%@ attribute name="actual" required="true" %>
<%@ attribute name="rutasExtra" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="extra" value="${empty rutasExtra ? '' : rutasExtra}"/>
<c:set var="esActual" value="${actual == ruta or (not empty extra and fn:contains(','.concat(extra).concat(','), ','.concat(actual).concat(',')))}"/>
<li>
    <a class="menu-item${esActual ? ' actual' : ''}" href="${pageContext.request.contextPath}${ruta}" ${esActual ? 'aria-current="page"' : ''}>
        <t:icono nombre="${icono}" tamano="20"/><span><c:out value="${texto}"/></span>
    </a>
</li>
