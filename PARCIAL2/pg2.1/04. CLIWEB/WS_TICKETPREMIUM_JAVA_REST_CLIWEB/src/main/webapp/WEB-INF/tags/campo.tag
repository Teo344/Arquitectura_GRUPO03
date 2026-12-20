<%-- Campo de texto con etiqueta visible encima y ayuda debajo. tipo: text, password, date, datetime-local, number, email. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="nombre" required="true" %>
<%@ attribute name="etiqueta" required="true" %>
<%@ attribute name="valor" %>
<%@ attribute name="marcador" %>
<%@ attribute name="ayuda" %>
<%@ attribute name="tipo" %>
<%@ attribute name="soloLectura" type="java.lang.Boolean" %>
<%@ attribute name="enfocar" type="java.lang.Boolean" %>
<%@ attribute name="autocompletar" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="esClave" value="${tipo == 'password'}"/>
<div class="campo">
    <label for="${nombre}"><c:out value="${etiqueta}"/></label>
    <div class="campo-caja">
        <input id="${nombre}" name="${nombre}" type="${empty tipo ? 'text' : tipo}" value="<c:out value='${valor}'/>"
               <c:if test="${tipo == 'number'}">step="any" min="0"</c:if>
               <c:if test="${not empty marcador}">placeholder="<c:out value='${marcador}'/>"</c:if>
               <c:if test="${not empty ayuda}">aria-describedby="${nombre}-ayuda"</c:if>
               autocomplete="${empty autocompletar ? 'off' : autocompletar}" ${soloLectura ? 'readonly' : ''} ${enfocar ? 'autofocus' : ''}>
        <c:if test="${esClave}">
            <button type="button" class="boton-icono boton-ver" data-ver-clave="${nombre}" title="Mostrar contraseña" aria-label="Mostrar contraseña">
                <span class="ver"><t:icono nombre="VER"/></span><span class="ocultar"><t:icono nombre="OCULTAR"/></span>
            </button>
        </c:if>
    </div>
    <c:if test="${not empty ayuda}"><p class="campo-ayuda" id="${nombre}-ayuda"><c:out value="${ayuda}"/></p></c:if>
</div>
