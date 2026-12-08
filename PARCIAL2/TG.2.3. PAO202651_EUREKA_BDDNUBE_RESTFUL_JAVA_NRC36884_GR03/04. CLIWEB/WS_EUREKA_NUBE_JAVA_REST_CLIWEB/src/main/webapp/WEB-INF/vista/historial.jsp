<%-- Historial de pagos con QR del cliente (RF-18), el más reciente primero; cada referencia abre su comprobante. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Historial de pagos">
<t:barraSuperior titulo="Historial de pagos" subtitulo="Tus pagos con QR" volver="${raiz}/menu">
    <a class="boton boton-primario boton-auto" href="${raiz}/pagos"><t:icono nombre="QR" tamano="18"/>Nuevo pago</a>
</t:barraSuperior>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>
    <c:choose>
        <c:when test="${empty pagos and empty mensaje}">
            <t:estadoVacio icono="HISTORIAL" titulo="Todavía no tienes pagos"
                           texto="Cuando pagues con un código QR, tus pagos aparecerán aquí."/>
        </c:when>
        <c:when test="${not empty pagos}">
            <section class="tarjeta">
                <div class="encabezado">
                    <div class="crece">
                        <p class="sobretitulo">Pagos con QR</p>
                        <h2 class="titulo">Del más reciente al más antiguo</h2>
                    </div>
                    <t:chip texto="${pagos.size()} pagos" variante="azul"/>
                </div>
                <p class="leyenda secundario espacio-xs">Toca una referencia para ver su comprobante.</p>
                <ul class="movimientos">
                    <c:forEach items="${pagos}" var="p">
                        <c:url var="enlace" value="/pagos/comprobante"><c:param name="referencia" value="${p.referencia}"/></c:url>
                        <t:itemPago pago="${p}" enlace="${enlace}" ingreso="${false}"/>
                    </c:forEach>
                </ul>
            </section>
        </c:when>
    </c:choose>
</main>
</t:pagina>
