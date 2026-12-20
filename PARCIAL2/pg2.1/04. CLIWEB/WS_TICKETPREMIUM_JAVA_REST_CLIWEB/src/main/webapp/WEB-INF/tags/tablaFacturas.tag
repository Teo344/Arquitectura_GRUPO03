<%-- Lista de facturas: número, fecha, cliente, forma de pago, total y el enlace a su detalle. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="facturas" required="true" type="java.util.List" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="tabla-caja">
    <table class="tabla">
        <thead><tr><th>Factura</th><th>Fecha</th><th>Cliente</th><th>Forma de pago</th><th>Estado</th><th class="derecha">Total</th><th></th></tr></thead>
        <tbody>
            <c:forEach items="${facturas}" var="fa">
                <c:url var="detalle" value="/compras/factura"><c:param name="numero" value="${fa.numero}"/></c:url>
                <tr>
                    <td><strong>${fa.numero}</strong></td>
                    <td>${f:fecha(fa.fecha)}</td>
                    <td><c:out value="${fa.cliente}"/></td>
                    <td><c:choose><c:when test="${fa.conCredito}"><t:chip texto="Crédito · ${fa.numCuotas} cuotas" variante="lavanda"/></c:when><c:when test="${fa.qr}"><t:chip texto="Pago QR" variante="durazno" icono="QR"/></c:when><c:otherwise><t:chip texto="Efectivo" variante="verde"/></c:otherwise></c:choose></td>
                    <td><t:chip texto="${fa.estadoTexto}" variante="${fa.pagada ? 'suave' : (fa.pendiente ? 'durazno' : 'gris')}"/></td>
                    <td class="derecha numero"><strong>${f:importe(fa.total)}</strong></td>
                    <td class="derecha"><a class="boton boton-secundario boton-pequeno" href="${detalle}">Ver factura</a></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
