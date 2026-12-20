<%-- Igual que t:campo, pero con una lista para elegir; las opciones van en el cuerpo. --%>
<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="nombre" required="true" %>
<%@ attribute name="etiqueta" required="true" %>
<%@ attribute name="ayuda" %>
<%@ attribute name="enviar" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="campo">
    <label for="${nombre}"><c:out value="${etiqueta}"/></label>
    <div class="campo-caja">
        <select id="${nombre}" name="${nombre}" ${enviar ? 'data-enviar' : ''}><jsp:doBody/></select>
    </div>
    <c:if test="${not empty ayuda}"><p class="campo-ayuda"><c:out value="${ayuda}"/></p></c:if>
</div>
