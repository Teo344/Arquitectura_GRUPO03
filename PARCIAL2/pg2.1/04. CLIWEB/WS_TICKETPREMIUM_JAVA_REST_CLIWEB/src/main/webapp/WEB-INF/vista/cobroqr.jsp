<%-- Cobro con código QR: el lector (sin token) o el cobro de una factura, con su imagen y las cuentas para pagarlo. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Pago con QR" activo="compras" navegacion="${true}" lector="${empty cobro}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Pago con QR</p>
            <h1 class="titular-mediano">${empty cobro ? 'Escanea un código' : (cobro.pendiente ? 'Paga el código QR' : 'Pago con código QR')}</h1>
            <p class="cuerpo secundario espacio-xxs">El banco debita tu cuenta y acredita la de TicketPremium al instante, con comprobante electrónico.</p>
        </div>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:choose>
        <c:when test="${empty cobro}">
            <section class="tarjeta espacio-m">
                <div class="dos-columnas">
                    <div>
                        <div id="lector" class="lector"></div>
                        <div class="fila-botones espacio-xs">
                            <button type="button" class="boton boton-secundario" id="abrir-camara"><t:icono nombre="CAMARA" tamano="18"/><span class="boton-texto-contenido">Abrir cámara</span></button>
                            <label class="boton boton-secundario"><t:icono nombre="QR" tamano="18"/>Leer una foto<input type="file" id="imagen-qr" accept="image/*" hidden></label>
                        </div>
                        <p class="campo-ayuda" id="estado-lector">Apunta la cámara al código, lee una foto o pega su contenido.</p>
                    </div>
                    <form id="formulario-qr" method="get" action="${raiz}/PagoQR">
                        <t:campo nombre="contenido" etiqueta="Contenido del QR" valor="${contenido}" marcador="http://.../PagoQR/..."/>
                        <button type="submit" class="boton boton-primario espacio-m" data-cargando><t:icono nombre="SIGUIENTE"/>Ver el cobro</button>
                    </form>
                </div>
            </section>
        </c:when>
        <c:otherwise>
            <div class="dos-columnas columnas-pago espacio-m" <c:if test="${cobro.pendiente}">data-cobro="${raiz}/PagoQR/${cobro.token}/estado"</c:if>>
                <section class="tarjeta">
                    <c:choose>
                        <c:when test="${cobro.pendiente}">
                            <h2 class="subtitulo">1. Elige tu cuenta</h2>
                            <c:choose>
                                <c:when test="${empty cuentas}"><p class="cuerpo secundario espacio-s">No tienes cuentas en el banco. Muestra el código para que lo pague otra persona desde su cuenta.</p></c:when>
                                <c:otherwise>
                                    <form method="post" action="${raiz}/PagoQR/${cobro.token}" class="espacio-s">
                                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                        <input type="hidden" name="accion" value="pagar">
                                        <input type="hidden" name="clave" value="${clave}">
                                        <t:campoCuenta cuentas="${cuentas}" importe="${cobro.importe}"/>
                                        <button type="submit" class="boton boton-primario boton-grande boton-ancho espacio-m" data-cargando data-confirmar="¿Pagar ${f:importe(cobro.importe)} a TicketPremium?"><t:icono nombre="QR"/>Pagar ${f:importe(cobro.importe)}</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                            <h2 class="subtitulo espacio-l">O escanéalo desde otro celular</h2>
                            <div class="qr-caja espacio-s">
                                <img class="qr-imagen" src="${raiz}/PagoQR/${cobro.token}/imagen" alt="Código QR de pago de TicketPremium">
                                <a class="boton boton-texto" download="qr-ticketpremium.png" href="${raiz}/PagoQR/${cobro.token}/imagen">Descargar el código</a>
                                <p class="contenido-qr centrado"><c:out value="${cobro.contenido}"/></p>
                            </div>
                        </c:when>
                        <c:when test="${cobro.pagado}">
                            <h2 class="subtitulo">Comprobante electrónico</h2>
                            <c:if test="${not empty comprobante}"><t:comprobanteQR pago="${comprobante}"/></c:if>
                        </c:when>
                        <c:otherwise>
                            <t:estadoVacio icono="QR" titulo="Este código ya no se puede pagar" texto="El tiempo terminó o la compra se canceló. Los asientos quedaron libres." enlace="${raiz}/partidos" textoEnlace="Elegir asientos de nuevo"/>
                        </c:otherwise>
                    </c:choose>
                </section>
                <aside class="tarjeta pegajoso">
                    <div class="fila-separada"><h2 class="subtitulo">Cobro</h2>
                        <t:chip texto="${cobro.pendiente ? 'Pendiente' : (cobro.pagado ? 'Pagado' : (cobro.estado == 'VENCIDO' ? 'Vencido' : 'Anulado'))}" variante="${cobro.pendiente ? 'durazno' : (cobro.pagado ? 'verde' : 'error')}"/></div>
                    <dl class="ficha">
                        <t:filaDato etiqueta="Paga a" valor="${cobro.beneficiario}"/>
                        <t:filaDato etiqueta="Concepto" valor="${cobro.concepto}"/>
                        <t:filaDato etiqueta="Factura" valor="${cobro.factura}"/>
                        <t:filaDato etiqueta="Cliente" valor="${cobro.cliente}"/>
                        <t:filaDato etiqueta="Total" valor="${f:importe(cobro.importe)}" total="${true}"/>
                    </dl>
                    <c:if test="${cobro.pendiente}">
                        <p class="cuerpo espacio-s">Tiempo para pagar: <strong class="numero" data-vence="${cobro.fechaVencimiento}">hasta ${f:fecha(cobro.fechaVencimiento)}</strong></p>
                        <c:if test="${propia}">
                            <form method="post" action="${raiz}/PagoQR/${cobro.token}" class="espacio-s">
                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                <input type="hidden" name="accion" value="cancelar">
                                <button type="submit" class="boton boton-peligro boton-ancho" data-confirmar="¿Cancelar la compra? La factura se anula y los asientos quedan libres."><t:icono nombre="BORRAR" tamano="18"/>Cancelar la compra</button>
                            </form>
                        </c:if>
                    </c:if>
                    <c:if test="${propia and not cobro.pendiente}">
                        <a class="boton boton-secundario boton-ancho espacio-m" href="${raiz}/compras/factura?numero=${cobro.factura}"><t:icono nombre="FACTURA"/>Ver factura</a>
                    </c:if>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
