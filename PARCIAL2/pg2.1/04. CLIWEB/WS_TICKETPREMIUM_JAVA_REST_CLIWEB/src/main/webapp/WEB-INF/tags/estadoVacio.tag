<%-- Mensaje centrado cuando no hay datos, con lo que hay que hacer y un botón opcional. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="icono" required="true" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="texto" required="true" %>
<%@ attribute name="enlace" %>
<%@ attribute name="textoEnlace" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="estado-vacio">
    <span class="icono-caja icono-caja-56 icono-caja-verde"><t:icono nombre="${icono}" tamano="28"/></span>
    <h3 class="titulo"><c:out value="${titulo}"/></h3>
    <p class="cuerpo secundario"><c:out value="${texto}"/></p>
    <c:if test="${not empty enlace}"><a class="boton boton-primario" href="${enlace}"><c:out value="${textoEnlace}"/></a></c:if>
</div>
