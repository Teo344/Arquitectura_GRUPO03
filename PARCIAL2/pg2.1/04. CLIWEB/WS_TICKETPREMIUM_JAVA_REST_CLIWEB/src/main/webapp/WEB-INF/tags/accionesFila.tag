<%-- Editar y Eliminar de una fila del CRUD. Eliminar pide confirmación. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="seccion" required="true" %>
<%@ attribute name="codigo" required="true" %>
<%@ attribute name="filtro" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="editar" value="/admin"><c:param name="seccion" value="${seccion}"/><c:param name="editar" value="${codigo}"/><c:if test="${not empty filtro}"><c:param name="estadio" value="${filtro}"/></c:if></c:url>
<div class="acciones-tabla">
    <a class="boton boton-secundario boton-pequeno" href="${editar}"><t:icono nombre="EDITAR" tamano="16"/>Editar</a>
    <form class="en-linea" method="post" action="${pageContext.request.contextPath}/admin">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="seccion" value="${seccion}">
        <input type="hidden" name="accion" value="eliminar">
        <input type="hidden" name="codigo" value="${codigo}">
        <input type="hidden" name="filtroEstadio" value="${filtro}">
        <button type="submit" class="boton boton-peligro boton-pequeno" data-confirmar="¿Eliminar ${codigo}? Esta acción no se puede deshacer."><t:icono nombre="BORRAR" tamano="16"/>Eliminar</button>
    </form>
</div>
