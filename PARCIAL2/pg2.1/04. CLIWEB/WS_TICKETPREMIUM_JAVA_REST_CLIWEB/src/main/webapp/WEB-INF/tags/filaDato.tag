<%-- Fila etiqueta / valor de una ficha. total: la fila del total, más grande y separada. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="etiqueta" required="true" %>
<%@ attribute name="valor" %>
<%@ attribute name="total" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="fila-dato ${total ? 'fila-total' : ''}">
    <dt class="${total ? 'subtitulo' : 'cuerpo secundario'}"><c:out value="${etiqueta}"/></dt>
    <dd class="${total ? '' : 'cuerpo-grande-seminegrita'} numero"><c:out value="${empty valor ? '-' : valor}"/></dd>
</div>
