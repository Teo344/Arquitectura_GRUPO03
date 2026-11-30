<%--
    Conversión de monedas (/conversion). Dueña: Persona B.
    Mashup: saldos de MySQL (EurekaBank) + tasas de la API REST Frankfurter.
    La conversión es informativa: no cambia ningún saldo.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Conversión de monedas" estilos="/css/conversion.css">
<t:barraSuperior titulo="Conversión de monedas" subtitulo="Tasas de referencia de Frankfurter" volver="${raiz}/dashboard"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <div class="dos-columnas columnas-42 conversion-cuerpo">
        <form class="tarjeta pila" method="post" action="${raiz}/conversion" novalidate>
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <p class="sobretitulo">Calculadora</p>
            <h2 class="titular-pequeno espacio-xs">Convertir un importe</h2>
            <p class="cuerpo secundario">Escribe el importe y las monedas en código ISO de 3 letras.</p>

            <div class="espacio-l">
                <t:campo nombre="importe" etiqueta="Importe" valor="${importe}" marcador="100.00"
                         modoEntrada="decimal" enfocar="${empty resultado}"/>
            </div>

            <div class="conversion-monedas espacio-m">
                <div class="campo">
                    <label for="origen">De</label>
                    <div class="campo-caja">
                        <input id="origen" name="origen" type="text" list="monedas" maxlength="3"
                               value="<c:out value='${origen}'/>" placeholder="USD" autocomplete="off"
                               autocapitalize="characters" spellcheck="false" class="conversion-codigo">
                    </div>
                </div>
                <span class="conversion-flecha" aria-hidden="true"><t:icono nombre="TRANSFERENCIA" tamano="22"/></span>
                <div class="campo">
                    <label for="destino">A</label>
                    <div class="campo-caja">
                        <input id="destino" name="destino" type="text" list="monedas" maxlength="3"
                               value="<c:out value='${destino}'/>" placeholder="PEN" autocomplete="off"
                               autocapitalize="characters" spellcheck="false" class="conversion-codigo">
                    </div>
                </div>
            </div>
            <datalist id="monedas">
                <c:forEach items="${monedas}" var="moneda"><option value="${moneda}"></c:forEach>
            </datalist>
            <p class="campo-ayuda">EurekaBank opera en soles (PEN) y dólares (USD); puedes consultar cualquier moneda que publique Frankfurter.</p>

            <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                <t:icono nombre="CONVERSION" tamano="20"/><span class="boton-texto-contenido">Convertir</span>
            </button>
        </form>

        <section class="tarjeta" aria-live="polite">
            <p class="sobretitulo">Resultado</p>
            <c:choose>
                <c:when test="${not empty resultado}">
                    <p class="cuerpo secundario espacio-xs"><c:out value="${e:importe(resultado.importeOriginal)} ${resultado.origen} equivalen a"/></p>
                    <p class="titular-mediano conversion-importe"><c:out value="${e:importe(resultado.importeConvertido)} ${resultado.destino}"/></p>
                    <dl class="ficha">
                        <t:filaDato etiqueta="Tasa" valor="1 ${resultado.origen} = ${e:tasa(resultado.tasa)} ${resultado.destino}"/>
                        <t:filaDato etiqueta="Fecha de la tasa" valor="${e:fecha(resultado.fecha)}"/>
                        <t:filaDato etiqueta="Proveedor" valor="${resultado.proveedor}"/>
                        <t:filaDato etiqueta="Origen del dato" valor="${resultado.desdeCache ? 'Caché (consulta reciente)' : 'Consulta en línea'}"/>
                    </dl>
                    <c:if test="${resultado.conAdvertencia}">
                        <div class="alerta alerta-advertencia espacio-m" role="status">
                            <t:icono nombre="ADVERTENCIA"/>
                            <p><c:out value="${resultado.advertencia}"/></p>
                        </div>
                    </c:if>
                    <p class="leyenda secundario espacio-m">Valor informativo: la conversión no modifica tus saldos.</p>
                </c:when>
                <c:otherwise>
                    <div class="espacio-m">
                        <t:estadoVacio icono="CONVERSION" titulo="Aún no hay resultado"
                                       texto="Ingresa un importe y las monedas para ver el equivalente, la tasa y su fecha."/>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <section class="seccion">
        <p class="sobretitulo">Mashup MySQL + Frankfurter</p>
        <h2 class="titular-pequeno espacio-xxs"><c:out value="Mis saldos en ${empty saldos ? destino : saldos.destino}"/></h2>
        <p class="cuerpo secundario espacio-xxs">El saldo sale de tu cuenta en EurekaBank; el equivalente usa la tasa del día.</p>
        <c:choose>
            <c:when test="${not empty errorSaldos}">
                <div class="espacio-m"><t:alerta texto="${errorSaldos}" error="${true}"/></div>
            </c:when>
            <c:when test="${empty saldos}">
                <p class="cuerpo secundario espacio-m">Escribe una moneda de destino válida para ver tus saldos convertidos.</p>
            </c:when>
            <c:when test="${empty saldos.cuentas}">
                <div class="espacio-m">
                    <t:estadoVacio icono="CUENTA" titulo="Sin cuentas" texto="No tienes cuentas registradas."/>
                </div>
            </c:when>
            <c:otherwise>
                <c:if test="${not empty saldos.advertencia}">
                    <div class="alerta alerta-advertencia espacio-m" role="status">
                        <t:icono nombre="ADVERTENCIA"/>
                        <p><c:out value="${saldos.advertencia}"/></p>
                    </div>
                </c:if>
                <ul class="tarjeta movimientos saldos-convertidos espacio-m">
                    <c:forEach items="${saldos.cuentas}" var="fila">
                        <li class="movimiento">
                            <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="CUENTA" tamano="22"/></span>
                            <span class="movimiento-textos">
                                <span class="cuerpo-grande-seminegrita"><c:out value="Cuenta ${fila.codigoCuenta}"/></span>
                                <span class="cuerpo secundario"><c:out value="Saldo: ${fila.moneda} ${e:importe(fila.saldo)} · ${fila.estado}"/></span>
                            </span>
                            <span class="movimiento-importe">
                                <c:choose>
                                    <c:when test="${fila.convertido}">
                                        <span class="cuerpo-grande-negrita"><c:out value="≈ ${fila.conversion.destino} ${e:importe(fila.conversion.importeConvertido)}"/></span>
                                        <span class="leyenda secundario"><c:out value="Tasa ${e:tasa(fila.conversion.tasa)} · ${e:fecha(fila.conversion.fecha)}"/></span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="cuerpo secundario">Sin tasa disponible</span>
                                    </c:otherwise>
                                </c:choose>
                            </span>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</t:pagina>
