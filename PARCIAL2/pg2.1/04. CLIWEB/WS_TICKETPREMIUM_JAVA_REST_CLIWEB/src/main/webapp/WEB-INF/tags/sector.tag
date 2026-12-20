<%-- Una localidad del plano: nombre, precio, libres y sus filas de asientos. En compra es un formulario; en administración los vendidos son enlaces. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="sector" required="true" type="ec.edu.monster.modelo.SectorModelo" %>
<%@ attribute name="precios" type="java.util.Map" %>
<%@ attribute name="admin" type="java.lang.Boolean" %>
<%@ attribute name="elegido" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:if test="${not empty sector}">
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="oficial" value="${precios[sector.codigoFifa]}"/>
<section class="sector" id="${sector.codLocalidad}" aria-label="${sector.nombre}">
    <div class="sector-cabecera">
        <span class="sector-nombre"><c:out value="${sector.nombre}"/></span>
        <span class="fila-chips">
            <c:if test="${not empty oficial}"><t:chip texto="${f:importe(oficial.precio)}" variante="durazno"/></c:if>
            <c:choose>
                <c:when test="${admin}"><t:chip texto="${sector.vendidos} vendidos" variante="error"/></c:when>
                <c:otherwise><t:chip texto="${sector.libres} libres" variante="suave"/></c:otherwise>
            </c:choose>
        </span>
    </div>
    <c:choose>
        <c:when test="${admin}">
            <div class="sector-filas">
                <c:forEach items="${sector.filas}" var="fila">
                    <div class="sector-fila"><span class="fila-letra">${fila[0].fila}</span>
                        <c:forEach items="${fila}" var="a">
                            <c:url var="detalle" value="/admin/plano"><c:param name="partido" value="${a.codPartido}"/><c:param name="asiento" value="${a.codigo}"/></c:url>
                            <t:asiento asiento="${a}" enlaceVendido="${detalle}#detalle" elegido="${a.codigo == elegido}"/>
                        </c:forEach>
                    </div>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <form method="post" action="${raiz}/asientos" class="sector-filas">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="partido" value="${sector.filas[0][0].codPartido}">
                <input type="hidden" name="sector" value="${sector.codLocalidad}">
                <c:forEach items="${sector.filas}" var="fila">
                    <div class="sector-fila"><span class="fila-letra">${fila[0].fila}</span>
                        <c:forEach items="${fila}" var="a">
                            <t:asiento asiento="${a}" precio="${empty oficial ? '' : f:importe(oficial.precio)}"/>
                        </c:forEach>
                    </div>
                </c:forEach>
            </form>
        </c:otherwise>
    </c:choose>
</section>
</c:if>
