<%-- Selección de Partidos (funcionalidad 1): partidos disponibles según la FIFA, agrupados por día. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Selección de partidos" activo="partidos" navegacion="${true}">
<main class="contenido">
    <t:pasos actual="1"/>
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Paso 1 · Selección de partidos</p>
            <h1 class="titular-mediano">¿A qué partido quieres ir?</h1>
            <p class="cuerpo secundario espacio-xxs">${empty totalPartidos ? 0 : totalPartidos} partidos disponibles, con la información oficial de la Federación.</p>
        </div>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:choose>
        <c:when test="${empty porDia}">
            <div class="espacio-l"><t:estadoVacio icono="BALON" titulo="No hay partidos disponibles" texto="Cuando la Federación publique nuevos partidos aparecerán aquí."/></div>
        </c:when>
        <c:otherwise>
            <c:forEach items="${porDia}" var="dia">
                <section class="dia">
                    <h2 class="dia-titulo"><t:icono nombre="CALENDARIO" tamano="18"/>${f:diaLargo(dia.key)}</h2>
                    <div class="lista-partidos">
                        <c:forEach items="${dia.value}" var="p"><t:tarjetaPartido partido="${p}"/></c:forEach>
                    </div>
                </section>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
