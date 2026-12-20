<%-- Administración › Pagos QR: códigos QR de TicketPremium en el banco y dashboard de cobros recibidos. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Pagos QR" activo="admin" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Administración</p>
            <h1 class="titular-mediano">Pagos con QR</h1>
            <p class="cuerpo secundario espacio-xxs">Los cobros con código QR de TicketPremium: recibidos, pendientes y anulados.</p>
        </div>
    </div>
    <t:menuAdmin actual="qr"/>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <div class="resumen-totales espacio-m">
        <div class="tarjeta"><p class="cuerpo secundario">Cobros completados</p><p class="cifra">${empty cobros ? 0 : cobros.cantidad}</p></div>
        <div class="tarjeta"><p class="cuerpo secundario">Pendientes de pago</p><p class="cifra">${empty cobros ? 0 : cobros.pendientes}</p></div>
        <div class="tarjeta"><p class="cuerpo secundario">Total recibido</p><p class="cifra">${f:importe(cobros.total)}</p></div>
    </div>

    <h2 class="subtitulo espacio-l">Cobros</h2>
    <c:choose>
        <c:when test="${empty cobros.pagos}">
            <div class="espacio-s"><t:estadoVacio icono="QR" titulo="Sin cobros todavía" texto="Los pagos con QR de los clientes aparecerán aquí."/></div>
        </c:when>
        <c:otherwise>
            <div class="tabla-caja espacio-s">
                <table class="tabla">
                    <thead><tr><th>Factura</th><th>Fecha</th><th>Cliente</th><th>Estado</th><th class="derecha">Importe</th><th></th></tr></thead>
                    <tbody>
                        <c:forEach items="${cobros.pagos}" var="p">
                            <tr><td><strong><c:out value="${p.factura}"/></strong></td><td>${f:fecha(p.fecha)}</td>
                                <td><c:out value="${p.cliente}"/><br><span class="leyenda secundario">${p.cedula}</span></td>
                                <td><t:chip texto="${p.estadoTexto}" variante="${p.completado ? 'verde' : (p.pendiente ? 'durazno' : 'gris')}"/></td>
                                <td class="derecha numero">${f:importe(p.importe)}</td>
                                <td><div class="acciones-tabla"><a class="boton boton-secundario boton-pequeno" href="${raiz}/PagoQR/${p.referencia}"><t:icono nombre="VER" tamano="16"/>Ver</a>
                                    <c:if test="${p.pendiente}"><form class="en-linea" method="post" action="${raiz}/admin/qr"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="token" value="${p.referencia}"><button type="submit" class="boton boton-peligro boton-pequeno" data-confirmar="¿Cancelar este cobro? La factura se anula."><t:icono nombre="BORRAR" tamano="16"/>Cancelar</button></form></c:if></div></td></tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
