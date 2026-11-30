<%--
    Historial de pagos QR del cliente (/pagos/historial), el más reciente primero. Dueña: Persona C.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Mis pagos QR" estilos="/css/pagos.css">
<t:barraSuperior titulo="Mis pagos QR" subtitulo="Cliente ${usuario.codigoCliente}" volver="${raiz}/dashboard"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <section class="tarjeta seccion-primera">
        <div class="encabezado">
            <div class="crece">
                <p class="sobretitulo">Historial</p>
                <h2 class="titulo espacio-xxs">Pagos realizados</h2>
            </div>
            <a class="boton boton-texto" href="${raiz}/pago-qr"><t:icono nombre="ESCANEAR" tamano="18"/><span class="boton-texto-contenido">Nuevo pago</span></a>
        </div>
        <c:choose>
            <c:when test="${empty pagos}">
                <t:estadoVacio icono="HISTORIAL" titulo="Sin pagos" texto="Todavía no has pagado con código QR."/>
            </c:when>
            <c:otherwise>
                <ul class="movimientos">
                    <c:forEach items="${pagos}" var="pago">
                        <li>
                            <a class="movimiento pago-enlace" href="${raiz}/pagos/comprobante?ref=${pago.referencia}">
                                <span class="movimiento-circulo salida"><t:icono nombre="QR" tamano="20"/></span>
                                <span class="movimiento-textos">
                                    <span class="cuerpo-grande-seminegrita"><c:out value="${pago.establecimiento.nombre}"/></span>
                                    <span class="leyenda secundario"><c:out value="${pago.referencia} · ${e:fechaHora(pago.fechaPago)}"/></span>
                                </span>
                                <span class="movimiento-importe">
                                    <span class="cuerpo-grande-seminegrita texto-error"><c:out value="- ${pago.moneda} ${e:importe(pago.importe)}"/></span>
                                    <span class="leyenda secundario"><c:out value="${pago.estado}"/></span>
                                </span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</t:pagina>
