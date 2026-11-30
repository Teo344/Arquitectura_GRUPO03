<%-- Movimientos e historial (RF05, RF10). Dueña: Persona A. Selector de cuenta propia y lista de movimientos. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Movimientos" estilos="/css/nucleo.css">
<t:barraSuperior titulo="Movimientos" subtitulo="Historial de tus cuentas" volver="${raiz}/dashboard"/>

<main class="contenido">
    <c:if test="${not empty cuentas}">
        <nav class="selector" aria-label="Cuenta">
            <c:forEach items="${cuentas}" var="item">
                <t:segmento href="${raiz}/movimientos?cuenta=${item.codigo}" texto="${item.codigo} · ${item.moneda.codigoIso}"
                            icono="CUENTA" elegido="${item.codigo == cuentaElegida}"/>
            </c:forEach>
        </nav>
    </c:if>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:choose>
        <c:when test="${empty cuentas}">
            <t:estadoVacio icono="CUENTA" titulo="Sin cuentas" texto="No tienes cuentas registradas."/>
        </c:when>
        <c:when test="${empty cuenta}">
            <t:estadoVacio icono="MOVIMIENTOS" titulo="Cuenta no disponible" texto="Elige una de tus cuentas."/>
        </c:when>
        <c:when test="${empty movimientos}">
            <t:estadoVacio icono="INFO" titulo="Cuenta ${cuenta.codigo}" texto="La cuenta no registra movimientos."/>
        </c:when>
        <c:otherwise>
            <section class="tarjeta espacio-m" aria-labelledby="titulo-movimientos">
                <div class="encabezado">
                    <div class="crece">
                        <p class="sobretitulo"><c:out value="Cuenta ${cuenta.codigo} · ${cuenta.moneda.descripcion}"/></p>
                        <h2 class="titulo" id="titulo-movimientos"><c:out value="Saldo ${cuenta.moneda.codigoIso} ${e:importe(cuenta.saldo)}"/></h2>
                    </div>
                    <t:chip texto="${movimientos.size()} movimientos" variante="azul"/>
                </div>
                <ul class="movimientos espacio-m">
                    <c:forEach items="${movimientos}" var="m">
                        <t:itemMovimiento movimiento="${m}" moneda="${cuenta.moneda.codigoIso}"/>
                    </c:forEach>
                </ul>
            </section>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
