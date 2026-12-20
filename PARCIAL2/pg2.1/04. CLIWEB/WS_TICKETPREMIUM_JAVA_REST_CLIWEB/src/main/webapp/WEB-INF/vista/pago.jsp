<%-- Pago (funcionalidad 3): efectivo con 12 % de descuento, crédito directo del banco con su tabla de amortización o pago con código QR (mashup). --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="c" value="${cotizacion}"/>
<c:set var="credito" value="${forma == 'CREDITO'}"/>
<c:set var="qr" value="${forma == 'QR'}"/>
<c:url var="opciones" value=""><c:param name="cuotas" value="${cuotas}"/><c:param name="moneda" value="${moneda}"/><c:param name="comprador" value="${comprador}"/></c:url>
<c:set var="base" value="${raiz}/pago${opciones}&forma="/>
<t:pagina titulo="Pago" activo="carrito" navegacion="${true}">
<main class="contenido">
    <t:pasos actual="4"/>
    <div class="cabecera">
        <div>
            <a class="volver" href="${raiz}/carrito"><t:icono nombre="VOLVER" tamano="18"/>Volver al carrito</a>
            <h1 class="titular-mediano">Pago</h1>
            <p class="cuerpo secundario espacio-xxs">Elige cómo pagar. Los totales incluyen el IVA.</p>
        </div>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <div class="dos-columnas columnas-pago espacio-m">
        <section class="pila">
            <div class="tarjeta">
                <c:if test="${sesion.admin}">
                    <form method="get" action="${raiz}/pago" class="fila venta-cliente">
                        <input type="hidden" name="forma" value="${forma}">
                        <input type="hidden" name="cuotas" value="${cuotas}">
                        <input type="hidden" name="moneda" value="${moneda}">
                        <div class="crece"><t:campo nombre="comprador" etiqueta="Vender a un cliente (su cédula)" valor="${comprador}" marcador="Vacío: la compra es tuya"/></div>
                        <button type="submit" class="boton boton-secundario" data-cargando><t:icono nombre="USUARIO" tamano="18"/>Aplicar</button>
                    </form>
                </c:if>
                <h2 class="subtitulo">Forma de pago</h2>
                <div class="opciones-pago">
                    <a class="opcion-pago ${credito or qr ? '' : 'elegida'}" href="${base}EFECTIVO">
                        <span class="marcador"></span>
                        <span class="pila"><span class="cuerpo-grande-negrita">Efectivo</span><span class="cuerpo secundario">12 % de descuento sobre el subtotal.</span></span>
                    </a>
                    <a class="opcion-pago ${credito ? 'elegida' : ''}" href="${base}CREDITO">
                        <span class="marcador"></span>
                        <span class="pila"><span class="cuerpo-grande-negrita">Crédito directo</span><span class="cuerpo secundario">De 3 a 18 cuotas fijas con el banco (16,5 % anual).</span></span>
                    </a>
                    <a class="opcion-pago ${qr ? 'elegida' : ''}" href="${base}QR">
                        <span class="marcador"></span>
                        <span class="pila"><span class="cuerpo-grande-negrita">Pago con QR</span><span class="cuerpo secundario">Te damos un código para pagar desde tu cuenta del banco.</span></span>
                    </a>
                </div>
                <c:if test="${credito}">
                    <form method="get" action="${raiz}/pago" class="espacio-m">
                        <input type="hidden" name="forma" value="CREDITO">
                        <input type="hidden" name="moneda" value="${moneda}">
                        <input type="hidden" name="comprador" value="<c:out value='${comprador}'/>">
                        <t:campoLista nombre="cuotas" etiqueta="Número de cuotas mensuales" enviar="${true}">
                            <c:forEach begin="3" end="18" var="n"><option value="${n}" ${n == cuotas ? 'selected' : ''}>${n} cuotas</option></c:forEach>
                        </t:campoLista>
                        <noscript><button type="submit" class="boton boton-secundario espacio-s">Calcular</button></noscript>
                    </form>
                </c:if>
            </div>

            <c:if test="${credito}">
                <div class="tarjeta espacio-m">
                    <c:choose>
                        <c:when test="${not c.sujetoCredito}">
                            <div class="encabezado"><span class="icono-caja icono-caja-48 icono-caja-durazno"><t:icono nombre="ADVERTENCIA" tamano="24"/></span>
                                <div><h2 class="subtitulo">No es sujeto de crédito</h2><p class="cuerpo secundario">El banco indica: <c:out value="${c.motivos}"/>. Puedes pagar en efectivo o con QR.</p></div></div>
                        </c:when>
                        <c:when test="${not c.creditoAprobable}">
                            <div class="encabezado"><span class="icono-caja icono-caja-48 icono-caja-durazno"><t:icono nombre="ADVERTENCIA" tamano="24"/></span>
                                <div><h2 class="subtitulo">El total supera tu monto máximo</h2><p class="cuerpo secundario">Tu monto máximo de crédito es ${f:importe(c.montoMaximo)}. Quita asientos o paga en efectivo o con QR.</p></div></div>
                        </c:when>
                        <c:otherwise>
                            <div class="fila-separada">
                                <div class="encabezado"><span class="icono-caja icono-caja-48 icono-caja-exito"><t:icono nombre="EXITO" tamano="24"/></span>
                                    <div><h2 class="subtitulo">Crédito aprobable</h2><p class="cuerpo secundario">Monto máximo: ${f:importe(c.montoMaximo)}</p></div></div>
                                <t:chip texto="${c.numCuotas} cuotas de ${f:importe(c.cuotas[0].valorCuota)}" variante="verde"/>
                            </div>
                            <h3 class="subtitulo espacio-l">Tabla de amortización</h3>
                            <t:tablaAmortizacion cuotas="${c.cuotas}"/>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <c:if test="${qr}">
                <div class="tarjeta espacio-m">
                    <div class="encabezado"><span class="icono-caja icono-caja-48 icono-caja-verde"><t:icono nombre="QR" tamano="24"/></span>
                        <div><h2 class="subtitulo">Así se paga con QR</h2>
                            <p class="cuerpo secundario">Al confirmar apartamos tus asientos y te mostramos un código QR con tu total. Págalo desde tu cuenta del banco, ahí mismo o escaneándolo con otro celular. Tienes 15 minutos; si no se paga, la compra se anula y los asientos quedan libres.</p></div></div>
                </div>
            </c:if>
        </section>

        <aside class="tarjeta pegajoso">
            <h2 class="subtitulo">Tu compra</h2>
            <p class="leyenda secundario">A nombre de <c:out value="${c.cliente} · ${c.cedulaCliente}"/></p>
            <ul class="lista">
                <c:forEach items="${c.items}" var="item">
                    <li><span class="crece pila"><span class="cuerpo-grande-seminegrita"><c:out value="${item.partido}"/></span>
                        <span class="leyenda secundario"><c:out value="${item.asiento.localidad}"/> · ${item.asiento.etiqueta} · <c:out value="${asistentes[item.asiento.codigo].nombre}"/></span></span>
                        <span class="precio">${f:importe(item.precio)}</span></li>
                </c:forEach>
            </ul>
            <dl class="ficha">
                <t:filaDato etiqueta="Subtotal" valor="${f:importe(c.subtotal)}"/>
                <t:filaDato etiqueta="Descuento efectivo (12 %)" valor="− ${f:importe(c.descuento)}"/>
                <t:filaDato etiqueta="IVA (15 %)" valor="${f:importe(c.iva)}"/>
                <t:filaDato etiqueta="Total" valor="${f:importe(c.total)}" total="${true}"/>
            </dl>
            <t:campoMoneda accion="${raiz}/pago" monedas="${monedas}" moneda="${moneda}" conversion="${c.conversion}">
                <input type="hidden" name="forma" value="${forma}">
                <input type="hidden" name="cuotas" value="${cuotas}">
                <input type="hidden" name="comprador" value="<c:out value='${comprador}'/>">
            </t:campoMoneda>
            <c:choose>
                <c:when test="${c.pagable}">
                    <a class="boton boton-primario boton-grande boton-ancho espacio-m" href="${base}${forma}&confirmar=1"><t:icono nombre="${credito ? 'TARJETA' : (qr ? 'QR' : 'EFECTIVO')}"/>${qr ? 'Obtener el código QR' : 'Pagar'} ${f:importe(c.total)}</a>
                </c:when>
                <c:otherwise>
                    <button type="button" class="boton boton-primario boton-grande boton-ancho espacio-m" disabled>No se puede pagar con crédito</button>
                </c:otherwise>
            </c:choose>
        </aside>
    </div>

    <c:if test="${confirmar and c.pagable}">
        <dialog class="dialogo" open data-modal data-cancelar="${base}${forma}" aria-labelledby="dialogo-titulo">
            <form method="post" action="${raiz}/pago">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="forma" value="${forma}">
                <input type="hidden" name="cuotas" value="${cuotas}">
                <input type="hidden" name="comprador" value="<c:out value='${comprador}'/>">
                <h2 class="titulo" id="dialogo-titulo">¿Confirmas la compra?</h2>
                <dl class="ficha">
                    <t:filaDato etiqueta="Boletos" valor="${c.items.size()}"/>
                    <t:filaDato etiqueta="Forma de pago" valor="${credito ? 'Crédito directo' : (qr ? 'Pago con QR' : 'Efectivo')}"/>
                    <t:filaDato etiqueta="Cliente" valor="${c.cliente}"/>
                    <c:if test="${credito}"><t:filaDato etiqueta="Cuotas" valor="${c.numCuotas} de ${f:importe(c.cuotas[0].valorCuota)}"/></c:if>
                    <t:filaDato etiqueta="Total" valor="${f:importe(c.total)}" total="${true}"/>
                </dl>
                <div class="dialogo-acciones">
                    <a class="boton boton-texto" href="${base}${forma}">Cancelar</a>
                    <button type="submit" class="boton boton-primario" data-cargando autofocus><t:icono nombre="EXITO"/>${qr ? 'Confirmar y ver el código' : 'Confirmar y pagar'}</button>
                </div>
            </form>
        </dialog>
    </c:if>
</main>
</t:pagina>
