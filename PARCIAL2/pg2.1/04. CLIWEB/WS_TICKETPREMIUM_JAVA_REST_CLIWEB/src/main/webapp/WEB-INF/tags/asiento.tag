<%--
    Un asiento del plano. Compra: libre o mío es un botón que lo agrega o lo quita del carrito; ocupado
    y vendido no se pueden tocar. Administración (enlaceVendido): el vendido es un enlace a su detalle.
--%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="asiento" required="true" type="ec.edu.monster.modelo.AsientoModelo" %>
<%@ attribute name="precio" %>
<%@ attribute name="enlaceVendido" %>
<%@ attribute name="elegido" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="descripcion" value="Fila ${asiento.fila}, asiento ${asiento.numero} · ${asiento.localidad}"/>
<c:set var="detalleVenta"><c:if test="${not empty asiento.numFactura}"> · ${asiento.numFactura}<c:if test="${not empty asiento.cliente}"> · ${asiento.cliente}</c:if><c:if test="${not empty asiento.asistente}"> · ocupa ${asiento.asistente}</c:if></c:if></c:set>
<c:choose>
    <c:when test="${not empty enlaceVendido and asiento.vendido}">
        <a class="asiento vendido ${elegido ? 'elegido' : ''}" href="${enlaceVendido}" title="${descripcion} · Vendido${detalleVenta}">${asiento.numero}</a>
    </c:when>
    <c:when test="${not empty enlaceVendido}">
        <span class="asiento ${asiento.libre ? '' : 'ocupado'}" title="${descripcion} · ${asiento.libre ? 'Libre' : 'Reservado'}">${asiento.numero}</span>
    </c:when>
    <c:when test="${asiento.vendido}">
        <button type="button" class="asiento vendido" disabled title="${descripcion} · Vendido${detalleVenta}">${asiento.numero}</button>
    </c:when>
    <c:when test="${asiento.ocupado}">
        <button type="button" class="asiento ocupado" disabled title="${descripcion} · Reservado por otra persona">${asiento.numero}</button>
    </c:when>
    <c:when test="${asiento.reservadoPorMi}">
        <button type="submit" name="liberar" value="${asiento.codigo}" class="asiento mio" title="${descripcion} · En tu carrito (toca para quitarlo)">${asiento.numero}</button>
    </c:when>
    <c:otherwise>
        <button type="submit" name="reservar" value="${asiento.codigo}" class="asiento" title="${descripcion} · Libre ${precio} (toca para agregarlo)">${asiento.numero}</button>
    </c:otherwise>
</c:choose>
