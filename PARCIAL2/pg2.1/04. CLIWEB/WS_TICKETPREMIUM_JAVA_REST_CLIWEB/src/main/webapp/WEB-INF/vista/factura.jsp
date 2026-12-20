<%-- Factura con IVA: boletos (partido, localidad, asiento, quién se sienta), totales y, si es a crédito, la tabla de amortización. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="fa" value="${factura}"/>
<t:pagina titulo="Factura ${fa.numero}" activo="compras" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <a class="volver" href="${fa.cedula != sesion.cedula ? raiz.concat('/admin/ventas') : raiz.concat('/compras')}"><t:icono nombre="VOLVER" tamano="18"/>Volver</a>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <article class="tarjeta espacio-m">
        <div class="factura-cabecera">
            <div>
                <p class="sobretitulo">TicketPremium · Factura</p>
                <h1 class="titular-mediano">N.º ${fa.numero}</h1>
                <p class="cuerpo secundario espacio-xxs">${f:fecha(fa.fecha)}</p>
            </div>
            <span class="sello ${fa.pagada ? '' : (fa.pendiente ? 'sello-pendiente' : 'sello-anulada')}"><t:icono nombre="${fa.pagada ? 'EXITO' : 'ADVERTENCIA'}" tamano="18"/>${fa.estadoTexto} · ${fa.formaPagoTexto}</span>
        </div>
        <dl class="ficha">
            <t:filaDato etiqueta="Cliente" valor="${fa.cliente}"/>
            <t:filaDato etiqueta="Cédula" valor="${fa.cedula}"/>
            <c:if test="${fa.conCredito}"><t:filaDato etiqueta="Crédito" valor="${empty fa.credito ? '' : 'N.º '.concat(fa.credito.codigo).concat(' · ')}${fa.numCuotas} cuotas"/></c:if>
            <c:if test="${not empty fa.cedulaVendedor}"><t:filaDato etiqueta="Vendido por" valor="Administrador · ${fa.cedulaVendedor}"/></c:if>
        </dl>
        <c:if test="${not empty fa.aviso}"><div class="espacio-s"><t:alerta texto="${fa.aviso}" error="${true}"/></div></c:if>
        <c:if test="${fa.pendiente}">
            <div class="encabezado espacio-m"><span class="icono-caja icono-caja-48 icono-caja-durazno"><t:icono nombre="QR" tamano="24"/></span>
                <div><h2 class="subtitulo">Falta pagar el código QR</h2><p class="cuerpo secundario">Tiempo para pagar: <strong class="numero" data-vence="${fa.venceQR}">hasta ${f:fecha(fa.venceQR)}</strong></p></div></div>
            <a class="boton boton-primario espacio-s" href="${raiz}/PagoQR/${fa.tokenQR}"><t:icono nombre="QR"/>Pagar ahora</a>
        </c:if>

        <div class="tabla-caja">
            <table class="tabla">
                <thead><tr><th>Partido</th><th>Localidad</th><th>Asiento</th><th>Se sienta</th><th class="derecha">Precio</th></tr></thead>
                <tbody>
                    <c:forEach items="${fa.detalles}" var="d">
                        <tr>
                            <td><strong><c:out value="${d.partido}"/></strong><br><span class="leyenda secundario">${f:fecha(d.fechaPartido)}</span></td>
                            <td><c:out value="${d.localidad}"/></td>
                            <td>Fila ${d.fila} · ${d.numero}</td>
                            <td><c:out value="${d.asistente}"/><br><span class="leyenda secundario"><c:out value="${d.cedulaAsistente}"/></span></td>
                            <td class="derecha numero">${f:importe(d.precioUnitario)}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>

        <div class="dos-columnas columnas-pago espacio-m">
            <div><t:campoMoneda accion="${raiz}/compras/factura" monedas="${monedas}" moneda="${moneda}" conversion="${fa.conversion}"><input type="hidden" name="numero" value="${fa.numero}"></t:campoMoneda></div>
            <dl class="ficha">
                <t:filaDato etiqueta="Subtotal" valor="${f:importe(fa.subtotal)}"/>
                <t:filaDato etiqueta="Descuento efectivo (12 %)" valor="− ${f:importe(fa.descuento)}"/>
                <t:filaDato etiqueta="IVA (15 %)" valor="${f:importe(fa.iva)}"/>
                <t:filaDato etiqueta="Total" valor="${f:importe(fa.total)}" total="${true}"/>
            </dl>
        </div>

        <c:if test="${fa.qr and not empty fa.pagoQR}">
            <h2 class="subtitulo espacio-l">Comprobante electrónico del pago con QR</h2>
            <t:comprobanteQR pago="${fa.pagoQR}"/>
        </c:if>

        <c:if test="${fa.conCredito and not empty fa.cuotas}">
            <div class="fila-separada espacio-l"><h2 class="subtitulo">Tabla de amortización</h2>
                <c:if test="${fa.cedula == sesion.cedula}"><a class="boton boton-secundario" href="${raiz}/compras/creditos?codigo=${fa.credito.codigo}"><t:icono nombre="TARJETA" tamano="18"/>Pagar cuotas</a></c:if></div>
            <t:tablaAmortizacion cuotas="${fa.cuotas}" conEstado="${true}"/>
        </c:if>
    </article>
</main>
</t:pagina>
