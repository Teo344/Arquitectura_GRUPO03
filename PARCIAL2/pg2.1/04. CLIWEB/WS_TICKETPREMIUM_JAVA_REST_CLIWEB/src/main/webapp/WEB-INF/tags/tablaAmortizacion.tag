<%-- Tabla de amortización: # Cuota, cuándo vence, Valor Cuota, Interés Pagado, Capital Pagado, Saldo y, en un crédito vigente, si ya se pagó. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="cuotas" required="true" type="java.util.List" %>
<%@ attribute name="conEstado" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="tabla-caja">
    <table class="tabla">
        <thead><tr><th># Cuota</th><th>Vence</th><th class="derecha">Valor Cuota</th><th class="derecha">Interés Pagado</th><th class="derecha">Capital Pagado</th><th class="derecha">Saldo</th><c:if test="${conEstado}"><th>Estado</th></c:if></tr></thead>
        <tbody>
            <c:forEach items="${cuotas}" var="q">
                <tr><td>${q.numero}</td><td>${f:fecha(q.fechaPago)}</td><td class="derecha numero">${f:importe(q.valorCuota)}</td><td class="derecha numero">${f:importe(q.interes)}</td><td class="derecha numero">${f:importe(q.capital)}</td><td class="derecha numero">${f:importe(q.saldo)}</td>
                    <c:if test="${conEstado}"><td><t:chip texto="${q.pagada ? 'Pagada' : 'Pendiente'}" variante="${q.pagada ? 'verde' : 'gris'}"/></td></c:if></tr>
            </c:forEach>
        </tbody>
    </table>
</div>
