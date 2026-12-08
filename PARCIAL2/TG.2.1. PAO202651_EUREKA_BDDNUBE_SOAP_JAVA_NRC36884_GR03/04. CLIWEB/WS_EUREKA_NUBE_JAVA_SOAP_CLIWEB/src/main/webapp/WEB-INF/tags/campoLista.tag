<%-- Igual que t:campo, pero con una lista para elegir (cuentas propias, agencias, comercios); las opciones van en el cuerpo. --%>
<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="nombre" required="true" %>
<%@ attribute name="etiqueta" required="true" %>
<%@ attribute name="ayuda" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="campo">
    <label for="${nombre}"><c:out value="${etiqueta}"/></label>
    <div class="campo-caja">
        <select id="${nombre}" name="${nombre}" <c:if test="${not empty ayuda}">aria-describedby="${nombre}-ayuda"</c:if>>
            <jsp:doBody/>
        </select>
    </div>
    <c:if test="${not empty ayuda}"><p class="campo-ayuda" id="${nombre}-ayuda"><c:out value="${ayuda}"/></p></c:if>
</div>
