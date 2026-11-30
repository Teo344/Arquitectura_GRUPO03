<%-- Mis cuentas (RF03, RF04). Dueña: Persona A. Lista a la izquierda y ficha de la cuenta elegida a la derecha. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Mis cuentas" estilos="/css/nucleo.css">
<t:barraSuperior titulo="Mis cuentas" subtitulo="Saldos y datos de cada cuenta" volver="${raiz}/dashboard"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>
    <div class="dos-columnas columnas-42 espacio-m">
        <section aria-labelledby="titulo-lista">
            <p class="sobretitulo">Cuentas</p>
            <h2 class="titulo espacio-xxs" id="titulo-lista">Elige una cuenta</h2>
            <c:choose>
                <c:when test="${empty cuentas}">
                    <t:estadoVacio icono="CUENTA" titulo="Sin cuentas" texto="No tienes cuentas registradas."/>
                </c:when>
                <c:otherwise>
                    <nav class="pila espacio-m" aria-label="Cuentas del cliente">
                        <c:forEach items="${cuentas}" var="item">
                            <c:set var="esElegida" value="${not empty cuenta and item.codigo == cuenta.codigo}"/>
                            <a class="tarjeta tarjeta-accion" href="${raiz}/cuentas?cuenta=${item.codigo}" ${esElegida ? 'aria-current="page"' : ''}>
                                <span class="icono-caja icono-caja-44 ${esElegida ? 'icono-caja-accion' : 'icono-caja-azul'}"><t:icono nombre="CUENTA" tamano="22"/></span>
                                <span class="tarjeta-accion-textos crece">
                                    <span class="cuerpo-grande-seminegrita"><c:out value="${item.codigo}"/></span>
                                    <span class="leyenda secundario"><c:out value="${item.moneda.descripcion} · ${item.moneda.codigoIso} ${e:importe(item.saldo)}"/></span>
                                </span>
                                <t:chipEstado estado="${item.estado}"/>
                            </a>
                        </c:forEach>
                    </nav>
                </c:otherwise>
            </c:choose>
        </section>

        <section aria-live="polite">
            <c:choose>
                <c:when test="${empty cuenta}">
                    <t:estadoVacio icono="CUENTA" titulo="Sin cuenta elegida" texto="Elige una cuenta para ver su detalle."/>
                </c:when>
                <c:otherwise>
                    <div class="tarjeta">
                        <div class="encabezado">
                            <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="CUENTA" tamano="22"/></span>
                            <div class="crece">
                                <p class="sobretitulo"><c:out value="Cuenta ${cuenta.codigo}"/></p>
                                <h2 class="titular-pequeno"><c:out value="${cuenta.moneda.codigoIso} ${e:importe(cuenta.saldo)}"/></h2>
                                <p class="leyenda secundario">Saldo disponible</p>
                            </div>
                            <t:chipEstado estado="${cuenta.estado}"/>
                        </div>
                        <hr class="divisor">
                        <dl class="ficha">
                            <t:filaDato etiqueta="Titular" valor="${cuenta.cliente.nombreCompleto}"/>
                            <t:filaDato etiqueta="Moneda" valor="${cuenta.moneda.descripcion} (${cuenta.moneda.codigoIso})"/>
                            <t:filaDato etiqueta="Sucursal" valor="${cuenta.sucursal.nombre} · ${cuenta.sucursal.ciudad}"/>
                            <t:filaDato etiqueta="Fecha de creación" valor="${e:fecha(cuenta.fechaCreacion)}"/>
                            <t:filaDato etiqueta="Movimientos registrados" valor="${cuenta.contadorMovimientos}"/>
                        </dl>
                        <div class="fila-chips espacio-m">
                            <a class="boton boton-texto" href="${raiz}/movimientos?cuenta=${cuenta.codigo}">
                                <t:icono nombre="MOVIMIENTOS" tamano="18"/><span>Ver movimientos</span>
                            </a>
                            <c:if test="${cuenta.activa}">
                                <a class="boton boton-texto" href="${raiz}/deposito"><t:icono nombre="DEPOSITO" tamano="18"/><span>Depositar</span></a>
                                <a class="boton boton-texto" href="${raiz}/retiro"><t:icono nombre="RETIRO" tamano="18"/><span>Retirar</span></a>
                            </c:if>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
</t:pagina>
