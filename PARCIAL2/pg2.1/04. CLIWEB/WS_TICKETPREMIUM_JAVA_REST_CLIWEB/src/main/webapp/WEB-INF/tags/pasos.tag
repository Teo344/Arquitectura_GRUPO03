<%-- Pasos de la compra: 1 Partido, 2 Asientos, 3 Carrito, 4 Pago. El actual se marca con número relleno y negrita. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="actual" required="true" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<ol class="flujo" aria-label="Pasos de la compra">
    <c:forTokens items="Partido,Asientos,Carrito,Pago" delims="," var="paso" varStatus="e">
        <li class="${e.count == actual ? 'actual' : (e.count < actual ? 'hecho' : '')}" ${e.count == actual ? 'aria-current="step"' : ''}>
            <span class="flujo-numero">${e.count < actual ? '✓' : e.count}</span><span>${paso}</span>
        </li>
    </c:forTokens>
</ol>
