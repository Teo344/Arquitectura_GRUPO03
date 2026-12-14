<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:pagina titulo="Reporte de ventas" seccion="reporte">
    <h1>Resumen de <span class="oro">ventas</span> de un partido</h1>
    <form method="get" class="buscador">
        <select name="partido">
            <c:forEach var="p" items="${partidos}">
                <option value="${p.codigo()}" ${param.partido == p.codigo() ? 'selected' : ''}>${p.codigo()} · <c:out value="${p.titulo()}"/></option>
            </c:forEach>
        </select>
        <button class="boton oro">Ver reporte</button>
    </form>
    <c:if test="${not empty reporte}">
        <section class="tarjeta">
            <h2><c:out value="${reporte.partido()}"/></h2>
            <p class="tenue mono"><c:out value="${reporte.estadio()}"/> · ${Formato.fecha(reporte.fechaHora())}</p>
            <table>
                <thead><tr><th>Localidad</th><th>Boletos vendidos</th><th>Total recaudado</th></tr></thead>
                <tbody>
                <c:forEach var="l" items="${reporte.localidades()}">
                    <tr><td><c:out value="${l.localidad()}"/></td><td>${l.vendidos()}</td><td>${Formato.dinero(l.totalRecaudado())}</td></tr>
                </c:forEach>
                <tr class="total"><td>Total</td><td>${reporte.totalVendidos()}</td><td>${Formato.dinero(reporte.totalRecaudado())}</td></tr>
                </tbody>
            </table>
            <a class="boton contorno" href="${pageContext.request.contextPath}/asientos?partido=${reporte.partidoCodigo()}">Ver mapa del estadio</a>
        </section>
    </c:if>
</t:pagina>
