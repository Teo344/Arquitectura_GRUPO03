<%-- Lista para ver el total también en otra moneda (mashup del conversor) y el importe convertido. --%>
<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="accion" required="true" %>
<%@ attribute name="monedas" type="java.util.List" %>
<%@ attribute name="moneda" %>
<%@ attribute name="conversion" type="ec.edu.monster.modelo.ConversionModelo" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:if test="${not empty monedas}">
<form method="get" action="${accion}" class="espacio-s">
    <jsp:doBody/>
    <t:campoLista nombre="moneda" etiqueta="Ver el total en" enviar="${true}">
        <option value="">Dólares (USD)</option>
        <c:forEach items="${monedas}" var="m"><c:if test="${m.codigo != 'USD'}"><option value="${m.codigo}" ${m.codigo == moneda ? 'selected' : ''}><c:out value="${m.codigo} · ${m.nombre}"/></option></c:if></c:forEach>
    </t:campoLista>
    <noscript><button type="submit" class="boton boton-secundario espacio-xs">Convertir</button></noscript>
</form>
</c:if>
<c:if test="${not empty conversion}">
    <p class="cuerpo espacio-xs">Total: <strong>${f:cantidad(conversion.importeConvertido)} <c:out value="${conversion.monedaDestino}"/></strong></p>
    <p class="leyenda secundario">1 USD = ${conversion.tasa} <c:out value="${conversion.monedaDestino}"/> · <c:out value="${conversion.proveedor}"/><c:if test="${not empty conversion.advertencia}"> · <c:out value="${conversion.advertencia}"/></c:if></p>
</c:if>
