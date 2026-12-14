<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:pagina titulo="Partidos" seccion="partidos">
    <div class="encabezado">
        <h1>Partidos <span class="oro">disponibles</span></h1>
        <form class="buscador" method="get">
            <input name="q" value="<c:out value='${param.q}'/>" placeholder="Equipo, estadio o ciudad">
            <button class="boton contorno">Buscar</button>
        </form>
    </div>
    <div class="rejilla">
        <c:forEach var="p" items="${partidos}">
            <article class="tarjeta partido">
                <span class="etiqueta">${p.codigo()}</span>
                <h3><c:out value="${p.equipoLocal()}"/> <span class="oro">vs</span> <c:out value="${p.equipoVisitante()}"/></h3>
                <p class="tenue"><c:out value="${p.estadio()}"/> · <c:out value="${p.ciudad()}"/></p>
                <p class="mono">${Formato.fecha(p.fechaHora())}</p>
                <a class="boton oro" href="${pageContext.request.contextPath}/asientos?partido=${p.codigo()}">Elegir asientos</a>
            </article>
        </c:forEach>
        <c:if test="${empty partidos and empty mensaje}"><p class="tenue">No hay partidos que coincidan.</p></c:if>
    </div>
</t:pagina>
