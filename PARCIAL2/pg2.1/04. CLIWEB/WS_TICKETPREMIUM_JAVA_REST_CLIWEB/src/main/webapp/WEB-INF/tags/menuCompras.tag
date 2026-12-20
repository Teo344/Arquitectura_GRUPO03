<%-- Pestañas de Mis compras: facturas, créditos directos y pagos QR. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="actual" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<nav class="selector espacio-m" aria-label="Mis compras">
    <t:segmento href="${raiz}/compras" texto="Facturas" icono="FACTURA" elegido="${actual == 'facturas'}"/>
    <t:segmento href="${raiz}/compras/creditos" texto="Créditos" icono="TARJETA" elegido="${actual == 'creditos'}"/>
    <t:segmento href="${raiz}/compras/pagosqr" texto="Pagos QR" icono="QR" elegido="${actual == 'qr'}"/>
</nav>
