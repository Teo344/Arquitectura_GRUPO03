<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="admin" value="${sessionScope.usuarioSesion.esAdmin()}"/>
<t:pagina titulo="Compras" seccion="compras">
    <h1>&#9993; <span class="oro">${admin ? 'Facturas' : 'Mis compras'}</span></h1>
    <div class="rejilla">
        <c:forEach var="f" items="${facturas}">
            <a class="tarjeta compra ${f.estado().toLowerCase()}" href="${pageContext.request.contextPath}/factura?numero=${f.numero()}">
                <span class="etiqueta">#${f.numero()}</span>
                <c:if test="${admin}"><h3><c:out value="${f.clienteNombre()}"/></h3></c:if>
                <p class="mono tenue">${Formato.fecha(f.fecha())}</p>
                <div class="pie"><span>${f.metodoPago()} · ${f.estado()}</span><b class="oro">${Formato.dinero(f.total())}</b></div>
            </a>
        </c:forEach>
        <c:if test="${empty facturas and empty mensaje}"><p class="tenue">Aún no hay compras.</p></c:if>
    </div>
</t:pagina>
