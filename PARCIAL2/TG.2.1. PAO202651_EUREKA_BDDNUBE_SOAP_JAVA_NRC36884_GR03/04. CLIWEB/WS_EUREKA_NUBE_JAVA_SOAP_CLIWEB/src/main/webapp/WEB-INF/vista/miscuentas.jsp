<%-- Mis cuentas (RF-08, cliente): total por moneda de las cuentas activas y la lista de todas sus cuentas. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Mis cuentas">
<t:barraSuperior titulo="Mis cuentas" subtitulo="Saldos y total por moneda" volver="${raiz}/menu"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>
    <c:if test="${not empty misCuentas}">
        <p class="sobretitulo">Total disponible</p>
        <h2 class="titular-pequeno">Suma de tus cuentas activas</h2>
        <div class="resumen-totales">
            <c:forEach items="${misCuentas.totales}" var="total">
                <div class="tarjeta">
                    <p class="cuerpo secundario">Total en <c:out value="${total.moneda}"/></p>
                    <p class="cifra"><c:out value="${e:importe(total.total)}"/></p>
                </div>
            </c:forEach>
        </div>

        <section class="seccion">
            <p class="sobretitulo">Cuentas</p>
            <h3 class="titulo espacio-xxs">${misCuentas.cuentas.size()} cuentas a tu nombre</h3>
            <c:choose>
                <c:when test="${empty misCuentas.cuentas}">
                    <div class="espacio-m"><t:estadoVacio icono="CUENTA" titulo="Sin cuentas" texto="No tienes cuentas registradas."/></div>
                </c:when>
                <c:otherwise>
                    <div class="cuadricula">
                        <c:forEach items="${misCuentas.cuentas}" var="cta">
                            <section class="tarjeta pila">
                                <div class="encabezado">
                                    <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="CUENTA" tamano="22"/></span>
                                    <div class="crece">
                                        <p class="sobretitulo"><c:out value="${cta.moneda}"/></p>
                                        <h4 class="titulo"><c:out value="${cta.codigo}"/></h4>
                                    </div>
                                    <t:chipEstado estado="${cta.estado}"/>
                                </div>
                                <p class="cifra espacio-m"><c:out value="${e:importe(cta.saldo)}"/></p>
                                <p class="leyenda secundario">Sucursal <c:out value="${e:valorO(cta.sucursal)}"/></p>
                                <a class="boton boton-secundario espacio-m" href="${raiz}/consultas?modo=movimientos&cuenta=${cta.codigo}">
                                    <t:icono nombre="MOVIMIENTOS" tamano="18"/><span class="boton-texto-contenido">Ver movimientos</span>
                                </a>
                            </section>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </c:if>
</main>
</t:pagina>
