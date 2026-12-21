<%-- Selección de Asientos (funcionalidad 2): plano del estadio y localidades con su precio oficial de la FIFA. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="p" value="${plano.partido}"/>
<t:pagina titulo="Selección de asientos" activo="partidos" navegacion="${true}">
<main class="contenido">
    <t:pasos actual="2"/>
    <div class="cabecera">
        <div>
            <a class="volver" href="${raiz}/partidos"><t:icono nombre="VOLVER" tamano="18"/>Cambiar de partido</a>
            <h1 class="titular-mediano"><c:out value="${p.equipoLocal}"/> vs <c:out value="${p.equipoVisita}"/></h1>
            <p class="lugar espacio-xxs"><t:icono nombre="CALENDARIO" tamano="16"/>${f:fecha(p.fecha)} · <t:icono nombre="ESTADIO" tamano="16"/><c:out value="${p.estadio}"/>, <c:out value="${p.ciudad}"/></p>
        </div>
        <t:chip texto="${plano.libres} asientos libres" variante="suave" icono="ASIENTO"/>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <div class="dos-columnas columnas-plano espacio-m">
        <section>
            <p class="cuerpo secundario">Toca un asiento libre para agregarlo a tu carrito; tócalo otra vez para quitarlo.</p>
            <div class="espacio-s"><t:plano plano="${plano}" precios="${precios}"/></div>
        </section>

        <aside class="pila pegajoso">
            <section class="tarjeta">
                <h2 class="subtitulo">Localidades y precios</h2>
                <c:choose>
                    <c:when test="${empty precios}">
                        <p class="cuerpo secundario espacio-s">No quedan boletos para este partido.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="lista">
                            <c:forEach items="${precios}" var="entrada">
                                <c:set var="l" value="${entrada.value}"/>
                                <li>
                                    <span class="icono-caja icono-caja-40 icono-caja-verde"><t:icono nombre="ASIENTO" tamano="20"/></span>
                                    <span class="crece pila"><span class="cuerpo-grande-seminegrita"><c:out value="${l.descripcion}"/></span><span class="leyenda secundario">${l.disponibilidad} disponibles</span></span>
                                    <span class="precio">${f:importe(l.precio)}</span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>
            <section class="tarjeta tarjeta-suave espacio-m">
                <h2 class="subtitulo">Tu selección en este partido</h2>
                <c:choose>
                    <c:when test="${empty plano.mios}">
                        <p class="cuerpo secundario espacio-xs">Aún no eliges asientos.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="fila-chips espacio-s">
                            <c:forEach items="${plano.mios}" var="a"><t:chip texto="${a.localidad} · ${a.etiqueta}" variante="durazno" icono="ASIENTO"/></c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
                <a class="boton boton-primario boton-ancho espacio-m" href="${raiz}/carrito"><t:icono nombre="CARRITO"/>Ir al carrito</a>
                <a class="boton boton-texto boton-ancho espacio-xs" href="${raiz}/partidos">Agregar otro partido</a>
            </section>
        </aside>
    </div>

    <c:if test="${sesion.admin}">
        <t:tablaOcupantes plano="${plano}"/>
    </c:if>
</main>
</t:pagina>
