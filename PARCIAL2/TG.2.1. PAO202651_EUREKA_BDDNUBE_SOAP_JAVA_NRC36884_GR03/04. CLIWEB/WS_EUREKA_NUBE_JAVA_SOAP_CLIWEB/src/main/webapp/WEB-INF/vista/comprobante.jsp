<%-- Comprobante de un pago con QR (RF-17): buscar por referencia y ver el detalle. Aquí llega el cliente después de pagar. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Comprobante">
<t:barraSuperior titulo="Comprobante de pago" subtitulo="Pagos con QR" volver="${raiz}/menu"/>

<main class="contenido dos-columnas columnas-42">
    <form class="tarjeta pila" method="get" action="${raiz}/pagos/comprobante">
        <p class="sobretitulo">Buscar</p>
        <h2 class="titulo espacio-xxs">Ver un comprobante</h2>
        <div class="espacio-m">
            <t:campo nombre="referencia" etiqueta="Referencia" marcador="PQR-20261130-ABC123" valor="${referencia}"
                     ayuda="Está en tu historial de pagos" enfocar="${empty pago}"/>
        </div>
        <button type="submit" class="boton boton-primario espacio-l" data-cargando>
            <t:icono nombre="MOVIMIENTOS" tamano="18"/><span class="boton-texto-contenido">Buscar comprobante</span>
        </button>
        <div class="fila-botones espacio-m">
            <a class="boton boton-secundario" href="${raiz}/pagos/historial"><t:icono nombre="HISTORIAL" tamano="18"/>Mis pagos</a>
            <a class="boton boton-secundario" href="${raiz}/pagos"><t:icono nombre="QR" tamano="18"/>Nuevo pago</a>
        </div>
        <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
    </form>

    <div class="resultado">
        <c:choose>
            <c:when test="${not empty pago}">
                <section class="tarjeta" aria-live="polite">
                    <div class="encabezado">
                        <span class="icono-caja icono-caja-44 ${pago.estado == 'COMPLETADO' ? 'icono-caja-exito' : 'icono-caja-azul'}"><t:icono nombre="${pago.estado == 'COMPLETADO' ? 'EXITO' : 'INFO'}" tamano="22"/></span>
                        <div class="crece">
                            <p class="sobretitulo ${pago.estado == 'COMPLETADO' ? 'texto-exito' : ''}">Pago <c:out value="${fn:toLowerCase(pago.estado)}"/></p>
                            <h2 class="titulo"><c:out value="${pago.nombreEstablecimiento}"/></h2>
                        </div>
                    </div>
                    <hr class="divisor">
                    <dl class="ficha">
                        <c:forEach items="${e:comprobantePago(pago)}" var="fila" varStatus="estado">
                            <t:filaDato etiqueta="${fila[0]}" valor="${fila[1]}" destacado="${estado.first}"/>
                        </c:forEach>
                    </dl>
                </section>
            </c:when>
            <c:otherwise>
                <t:estadoVacio icono="MOVIMIENTOS" titulo="Sin comprobante"
                               texto="Escribe la referencia de un pago o ábrelo desde tu historial."/>
            </c:otherwise>
        </c:choose>
    </div>
</main>
</t:pagina>
