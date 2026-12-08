<%--
    Cobros recibidos con QR (RF-19): cantidad y total de pagos completados, total por comercio y el detalle.
    El cajero ve todos los comercios; el cliente, solo los comercios que cobran en sus cuentas.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Cobros recibidos">
<t:barraSuperior titulo="${sesion.cajero ? 'Cobros de los comercios' : 'Cobros recibidos'}"
                 subtitulo="${sesion.cajero ? 'Pagos con QR de todos los comercios' : 'Pagos con QR en los comercios de tus cuentas'}"
                 volver="${raiz}/menu"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>
    <c:if test="${not empty cobros}">
        <div class="resumen-totales">
            <div class="tarjeta"><p class="cuerpo secundario">Pagos completados</p><p class="cifra">${cobros.cantidad}</p></div>
            <div class="tarjeta"><p class="cuerpo secundario">Total cobrado</p><p class="cifra"><c:out value="${e:importe(cobros.total)}"/></p></div>
            <div class="tarjeta"><p class="cuerpo secundario">Comercios</p><p class="cifra">${cobros.establecimientos.size()}</p></div>
        </div>
        <c:choose>
            <c:when test="${cobros.cantidad == 0 and empty cobros.establecimientos}">
                <div class="espacio-l"><t:estadoVacio icono="COBROS" titulo="Sin cobros"
                    texto="${sesion.cajero ? 'Los comercios todavía no han recibido pagos con QR.' : 'No tienes comercios que cobren en tus cuentas, o aún no reciben pagos.'}"/></div>
            </c:when>
            <c:otherwise>
                <section class="seccion">
                    <p class="sobretitulo">Por comercio</p>
                    <h3 class="titulo espacio-xxs">Total cobrado por cada comercio</h3>
                    <div class="cuadricula">
                        <c:forEach items="${cobros.establecimientos}" var="est">
                            <section class="tarjeta">
                                <div class="encabezado">
                                    <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="COMERCIO" tamano="22"/></span>
                                    <div class="crece">
                                        <p class="sobretitulo">Cuenta <c:out value="${e:valorO(est.cuentaReceptora)}"/></p>
                                        <h4 class="titulo"><c:out value="${est.nombre}"/></h4>
                                    </div>
                                </div>
                                <p class="cifra espacio-m"><c:out value="${e:importe(est.totalCobrado)} ${e:valorO(est.moneda)}"/></p>
                                <p class="leyenda secundario">${empty est.cobros ? 0 : est.cobros} pagos recibidos</p>
                            </section>
                        </c:forEach>
                    </div>
                </section>
                <section class="seccion">
                    <section class="tarjeta">
                        <div class="encabezado">
                            <div class="crece">
                                <p class="sobretitulo">Detalle</p>
                                <h3 class="titulo">Pagos recibidos</h3>
                            </div>
                            <t:chip texto="${cobros.pagos.size()} pagos" variante="azul"/>
                        </div>
                        <c:choose>
                            <c:when test="${empty cobros.pagos}"><p class="cuerpo secundario espacio-m">Sin pagos para mostrar.</p></c:when>
                            <c:otherwise>
                                <ul class="movimientos">
                                    <c:forEach items="${cobros.pagos}" var="p"><t:itemPago pago="${p}" ingreso="${true}"/></c:forEach>
                                </ul>
                            </c:otherwise>
                        </c:choose>
                    </section>
                </section>
            </c:otherwise>
        </c:choose>
    </c:if>
</main>
</t:pagina>
