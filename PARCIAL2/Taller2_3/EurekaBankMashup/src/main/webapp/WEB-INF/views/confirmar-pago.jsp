<%--
    Confirmación del pago (/pago/qr?token=...). Dueña: Persona C.
    Muestra el comercio del QR ya validado, las cuentas propias activas y el importe. El POST va a /pago/confirmar
    con csrf, el token y la clave de idempotencia (el doble envío no cobra dos veces).
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="comercio" value="${qr.establecimiento}"/>
<c:set var="monedaComercio" value="${comercio.cuentaReceptora.moneda}"/>
<t:pagina titulo="Confirmar pago" estilos="/css/pagos.css">
<t:barraSuperior titulo="Confirmar pago" subtitulo="${comercio.nombre}" volver="${raiz}/pago-qr"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <div class="dos-columnas columnas-42 seccion-primera">
        <section class="tarjeta">
            <div class="encabezado">
                <span class="icono-caja icono-caja-48 icono-caja-azul"><t:icono nombre="QR" tamano="24"/></span>
                <div class="crece">
                    <p class="sobretitulo">Comercio</p>
                    <h2 class="titulo"><c:out value="${comercio.nombre}"/></h2>
                </div>
            </div>
            <dl class="ficha">
                <t:filaDato etiqueta="RUC" valor="${comercio.ruc}"/>
                <t:filaDato etiqueta="Dirección" valor="${e:valorO(comercio.direccion)}"/>
                <t:filaDato etiqueta="Teléfono" valor="${e:valorO(comercio.telefono)}"/>
                <t:filaDato etiqueta="Cobra en" valor="${monedaComercio.descripcion} (${monedaComercio.codigoIso})"/>
            </dl>
            <div class="fila-chips">
                <t:chip texto="Código QR verificado" variante="exito" icono="EXITO"/>
            </div>
        </section>

        <section class="tarjeta">
            <c:choose>
                <c:when test="${empty cuentas}">
                    <t:estadoVacio icono="CUENTA" titulo="Sin cuentas activas" texto="Necesitas una cuenta activa para pagar con código QR."/>
                </c:when>
                <c:otherwise>
                    <form class="pila" method="post" action="${raiz}/pago/confirmar" novalidate>
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="token" value="<c:out value='${qr.token}'/>">
                        <input type="hidden" name="claveIdempotencia" value="<c:out value='${claveIdempotencia}'/>">
                        <p class="sobretitulo">Pago</p>
                        <h2 class="titulo espacio-xxs">Datos del pago</h2>

                        <div class="campo espacio-l">
                            <label for="cuenta">Cuenta de origen</label>
                            <div class="campo-caja">
                                <select id="cuenta" name="cuenta" aria-describedby="cuenta-ayuda">
                                    <c:set var="elegida" value="${false}"/>
                                    <c:forEach items="${cuentas}" var="cuenta">
                                        <c:set var="mismaMoneda" value="${cuenta.moneda.codigo == monedaComercio.codigo}"/>
                                        <option value="${cuenta.codigo}" ${mismaMoneda and not elegida ? 'selected' : ''}><c:out value="${cuenta.codigo} · ${cuenta.moneda.codigoIso} ${e:importe(cuenta.saldo)}"/></option>
                                        <c:if test="${mismaMoneda}"><c:set var="elegida" value="${true}"/></c:if>
                                    </c:forEach>
                                </select>
                            </div>
                            <p class="campo-ayuda" id="cuenta-ayuda"><c:out value="Solo cuentas activas. La cuenta debe estar en ${monedaComercio.codigoIso}, la moneda del comercio."/></p>
                        </div>

                        <div class="espacio-m">
                            <t:campo nombre="importe" etiqueta="Importe" marcador="0.00" modoEntrada="decimal" enfocar="${true}"
                                     ayuda="Hasta dos decimales. Máximo 10,000.00 por pago."/>
                        </div>

                        <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                            <t:icono nombre="QR" tamano="18"/><span class="boton-texto-contenido">Pagar</span>
                        </button>
                        <a class="boton boton-texto espacio-xs" href="${raiz}/dashboard">Cancelar</a>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
</t:pagina>
