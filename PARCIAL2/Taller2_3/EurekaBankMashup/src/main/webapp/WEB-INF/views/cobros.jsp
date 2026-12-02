<%--
    Cobros recibidos por QR (/comercio/cobros para el dueño del comercio, /admin/cobros para el
    administrador): filtros, indicadores, totales por establecimiento y por código QR, y el detalle
    de cada pago. El comercio ve el nombre abreviado del pagador y la cuenta enmascarada; el
    administrador ve el nombre completo.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="tituloPagina" value="${vistaAdmin ? 'Cobros de comercios' : 'Cobros recibidos'}"/>
<t:pagina titulo="${tituloPagina}" estilos="/css/cobros.css">
<t:barraSuperior titulo="${tituloPagina}"
                 subtitulo="${vistaAdmin ? 'Pagos QR recibidos por todos los establecimientos' : 'Pagos QR que recibieron tus establecimientos'}"
                 volver="${raiz}/dashboard"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <c:choose>
        <c:when test="${empty establecimientos}">
            <div class="espacio-m">
                <t:estadoVacio icono="TIENDA" titulo="Sin establecimientos"
                               texto="${vistaAdmin ? 'Todavía no hay establecimientos registrados.' : 'Ninguna de tus cuentas recibe pagos QR de un establecimiento.'}"/>
            </div>
        </c:when>
        <c:otherwise>
            <%-- Filtros (GET: se pueden compartir o guardar como enlace) --%>
            <form class="tarjeta filtros-cobros espacio-m" method="get" action="${raiz}${rutaCobros}">
                <div class="campo">
                    <label for="establecimiento">Establecimiento</label>
                    <div class="campo-caja">
                        <select id="establecimiento" name="establecimiento">
                            <option value="">Todos (${fn:length(establecimientos)})</option>
                            <c:forEach items="${establecimientos}" var="est">
                                <option value="${est.id}" ${est.id == elegido ? 'selected' : ''}><c:out value="${est.nombre}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="campo">
                    <label for="desde">Desde</label>
                    <div class="campo-caja"><input id="desde" name="desde" type="date" value="${desde}"></div>
                </div>
                <div class="campo">
                    <label for="hasta">Hasta</label>
                    <div class="campo-caja"><input id="hasta" name="hasta" type="date" value="${hasta}"></div>
                </div>
                <div class="filtros-acciones">
                    <button type="submit" class="boton boton-primario"><span class="boton-texto-contenido">Filtrar</span></button>
                    <a class="boton boton-texto" href="${raiz}${rutaCobros}">Limpiar</a>
                </div>
            </form>

            <%-- Indicadores --%>
            <section class="indicadores espacio-m" aria-label="Resumen de cobros">
                <div class="tarjeta indicador">
                    <p class="sobretitulo">Cobros</p>
                    <p class="titular-pequeno"><c:out value="${resumen.cantidad}"/></p>
                    <p class="leyenda secundario">pagos completados</p>
                </div>
                <div class="tarjeta indicador">
                    <p class="sobretitulo">Total cobrado</p>
                    <c:choose>
                        <c:when test="${empty resumen.totales}"><p class="titular-pequeno">0.00</p></c:when>
                        <c:otherwise>
                            <c:forEach items="${resumen.totales}" var="total">
                                <p class="titular-pequeno texto-exito"><c:out value="${total.key} ${e:importe(total.value)}"/></p>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    <p class="leyenda secundario">acreditado en las cuentas receptoras</p>
                </div>
                <div class="tarjeta indicador">
                    <p class="sobretitulo">Ticket promedio</p>
                    <p class="titular-pequeno"><c:out value="${empty resumen.promedio ? '-' : resumen.monedaUnica.concat(' ').concat(e:importe(resumen.promedio))}"/></p>
                    <p class="leyenda secundario">por pago</p>
                </div>
                <div class="tarjeta indicador">
                    <p class="sobretitulo">Último cobro</p>
                    <p class="titulo espacio-xs"><c:out value="${e:fechaHora(resumen.ultimo)}"/></p>
                </div>
            </section>

            <%-- Por establecimiento --%>
            <section class="seccion" aria-labelledby="titulo-establecimientos">
                <p class="sobretitulo">Establecimientos</p>
                <h2 class="titulo espacio-xxs" id="titulo-establecimientos">Totales por establecimiento</h2>
                <div class="cuadricula">
                    <c:forEach items="${resumen.establecimientos}" var="t">
                        <a class="tarjeta tarjeta-establecimiento ${t.establecimiento.id == elegido ? 'elegido' : ''}"
                           href="${raiz}${rutaCobros}?establecimiento=${t.establecimiento.id}&amp;desde=${desde}&amp;hasta=${hasta}">
                            <div class="encabezado">
                                <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="TIENDA" tamano="22"/></span>
                                <div class="crece">
                                    <p class="cuerpo-grande-seminegrita"><c:out value="${t.establecimiento.nombre}"/></p>
                                    <p class="leyenda secundario"><c:out value="RUC ${t.establecimiento.ruc}"/></p>
                                </div>
                                <t:chipEstado estado="${t.establecimiento.estado}"/>
                            </div>
                            <dl class="ficha">
                                <t:filaDato etiqueta="Cuenta receptora" valor="${t.establecimiento.cuentaReceptora.codigo}"/>
                                <t:filaDato etiqueta="Saldo actual" valor="${t.establecimiento.cuentaReceptora.moneda.codigoIso} ${e:importe(t.establecimiento.cuentaReceptora.saldo)}"/>
                                <t:filaDato etiqueta="Cobros" valor="${t.cantidad}"/>
                                <t:filaDato etiqueta="Total cobrado" valor="${t.establecimiento.cuentaReceptora.moneda.codigoIso} ${e:importe(t.total)}" destacado="${true}"/>
                            </dl>
                        </a>
                    </c:forEach>
                </div>
            </section>

            <%-- Por código QR --%>
            <c:if test="${not empty resumen.codigos}">
                <section class="seccion" aria-labelledby="titulo-qr">
                    <p class="sobretitulo">Códigos QR</p>
                    <h2 class="titulo espacio-xxs" id="titulo-qr">Cobros por código</h2>
                    <div class="tarjeta espacio-m tabla-contenedor">
                        <table class="tabla">
                            <thead>
                            <tr><th>Código QR</th><th>Establecimiento</th><th>Estado</th><th class="numero">Cobros</th><th class="numero">Total</th><th>Último cobro</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${resumen.codigos}" var="t">
                                <tr>
                                    <td data-etiqueta="Código QR"><span class="token" title="${t.qr.token}"><c:out value="…${fn:substring(t.qr.token, 24, 36)}"/></span></td>
                                    <td data-etiqueta="Establecimiento"><c:out value="${t.establecimiento.nombre}"/></td>
                                    <td data-etiqueta="Estado">
                                        <c:choose>
                                            <c:when test="${t.qr.expirado}"><t:chip texto="EXPIRADO" variante="advertencia" icono="ADVERTENCIA"/></c:when>
                                            <c:otherwise><t:chipEstado estado="${t.qr.estado}"/></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td data-etiqueta="Cobros" class="numero"><c:out value="${t.cantidad}"/></td>
                                    <td data-etiqueta="Total" class="numero"><c:out value="${t.establecimiento.cuentaReceptora.moneda.codigoIso} ${e:importe(t.total)}"/></td>
                                    <td data-etiqueta="Último cobro"><c:out value="${e:fechaHora(t.ultimo)}"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </section>
            </c:if>

            <%-- Detalle --%>
            <section class="seccion" aria-labelledby="titulo-detalle">
                <p class="sobretitulo">Detalle</p>
                <h2 class="titulo espacio-xxs" id="titulo-detalle">Pagos recibidos</h2>
                <c:choose>
                    <c:when test="${empty resumen.pagos}">
                        <div class="espacio-m">
                            <t:estadoVacio icono="HISTORIAL" titulo="Sin cobros"
                                           texto="No hay pagos QR para los filtros elegidos."/>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="tarjeta espacio-m tabla-contenedor">
                            <table class="tabla">
                                <thead>
                                <tr><th>Fecha</th><th>Referencia</th><th>Pagado por</th><th>Establecimiento</th><th class="numero">Importe</th><th>Estado</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${resumen.pagos}" var="p">
                                    <c:set var="pagador" value="${vistaAdmin ? p.cliente.nombreCompleto : p.cliente.nombre.concat(' ').concat(fn:substring(p.cliente.paterno, 0, 1)).concat('.')}"/>
                                    <tr>
                                        <td data-etiqueta="Fecha"><c:out value="${e:fechaHora(p.fechaPago)}"/></td>
                                        <td data-etiqueta="Referencia">
                                            <span class="celda-doble">
                                                <span class="token"><c:out value="${p.referencia}"/></span>
                                                <span class="leyenda secundario" title="${p.qr.token}"><c:out value="QR …${fn:substring(p.qr.token, 24, 36)}"/></span>
                                            </span>
                                        </td>
                                        <td data-etiqueta="Pagado por">
                                            <span class="celda-doble">
                                                <span><c:out value="${pagador}"/></span>
                                                <span class="leyenda secundario"><c:out value="Cuenta ****${fn:substring(p.cuentaOrigen.codigo, 4, 8)}"/></span>
                                            </span>
                                        </td>
                                        <td data-etiqueta="Establecimiento"><c:out value="${p.establecimiento.nombre}"/></td>
                                        <td data-etiqueta="Importe" class="numero texto-exito cuerpo-grande-seminegrita"><c:out value="+ ${p.moneda} ${e:importe(p.importe)}"/></td>
                                        <td data-etiqueta="Estado"><t:chip texto="${p.estado}" variante="${p.estado == 'COMPLETADO' ? 'exito' : 'advertencia'}"/></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
