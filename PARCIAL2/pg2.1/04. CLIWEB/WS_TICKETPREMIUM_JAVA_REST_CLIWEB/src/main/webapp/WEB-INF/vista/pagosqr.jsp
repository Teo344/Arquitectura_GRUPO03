<%-- Mis pagos con QR: historial y el comprobante electrónico de cada pago. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Mis pagos QR" activo="compras" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Mis compras</p>
            <h1 class="titular-mediano">Mis pagos con QR</h1>
            <p class="cuerpo secundario espacio-xxs">Tus compras con código QR y el comprobante del banco de cada una.</p>
        </div>
        <a class="boton boton-primario" href="${raiz}/PagoQR"><t:icono nombre="CAMARA"/>Escanear un código</a>
    </div>
    <t:menuCompras actual="qr"/>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:if test="${not empty comprobante}">
        <section class="tarjeta espacio-m">
            <div class="fila-separada"><h2 class="subtitulo">Comprobante electrónico</h2>
                <a class="boton boton-texto" href="${raiz}/compras/pagosqr">Cerrar</a></div>
            <t:comprobanteQR pago="${comprobante}"/>
        </section>
    </c:if>

    <c:choose>
        <c:when test="${empty pagos}">
            <div class="espacio-l"><t:estadoVacio icono="QR" titulo="Aún no tienes pagos con QR" texto="Al pagar tus boletos elige Pago con QR." enlace="${raiz}/carrito" textoEnlace="Ir al carrito"/></div>
        </c:when>
        <c:otherwise>
            <div class="tabla-caja espacio-m">
                <table class="tabla">
                    <thead><tr><th>Factura</th><th>Fecha</th><th>Estado</th><th class="derecha">Importe</th><th></th></tr></thead>
                    <tbody>
                        <c:forEach items="${pagos}" var="p">
                            <tr class="${p.referencia == comprobante.referencia ? 'seleccionada' : ''}">
                                <td><strong><c:out value="${p.factura}"/></strong></td>
                                <td>${f:fecha(p.fecha)}</td>
                                <td><t:chip texto="${p.estadoTexto}" variante="${p.completado ? 'verde' : (p.pendiente ? 'durazno' : 'gris')}"/></td>
                                <td class="derecha numero">${f:importe(p.importe)}</td>
                                <td class="derecha"><c:if test="${p.completado}"><a class="boton boton-texto" href="${raiz}/compras/pagosqr?referencia=${p.referencia}"><t:icono nombre="VER" tamano="18"/>Comprobante</a></c:if><c:if test="${p.pendiente}"><a class="boton boton-primario boton-pequeno" href="${raiz}/PagoQR/${p.referencia}"><t:icono nombre="QR" tamano="16"/>Pagar</a></c:if></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
