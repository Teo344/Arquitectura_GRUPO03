<%-- Cuenta del banco que se debita; las que no tienen saldo para ese importe no se pueden elegir. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="cuentas" required="true" type="java.util.List" %>
<%@ attribute name="importe" required="true" type="java.math.BigDecimal" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:campoLista nombre="cuenta" etiqueta="Cuenta del banco que se debita">
    <option value="">Elige tu cuenta</option>
    <c:forEach items="${cuentas}" var="cu">
        <option value="${cu.numCuenta}" ${cu.alcanza(importe) ? '' : 'disabled'}><c:out value="${cu.numCuenta} · ${cu.tipo}"/> · saldo ${f:importe(cu.saldo)}${cu.alcanza(importe) ? '' : ' (insuficiente)'}</option>
    </c:forEach>
</t:campoLista>
