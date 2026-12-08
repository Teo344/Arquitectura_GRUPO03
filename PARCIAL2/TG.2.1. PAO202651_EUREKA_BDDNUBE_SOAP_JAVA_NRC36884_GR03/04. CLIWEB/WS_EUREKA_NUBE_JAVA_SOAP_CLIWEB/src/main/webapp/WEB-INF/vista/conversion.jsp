<%--
    Conversión de monedas (RF-09) y saldos del cliente en otra moneda (RF-10). La tasa la obtiene el servidor;
    si la API externa no respondió, el servidor usa la última tasa conocida y envía un aviso, que se muestra aquí.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="esImporte" value="${modo == 'importe'}"/>
<t:pagina titulo="Convertir moneda">
<t:barraSuperior titulo="Convertir moneda" subtitulo="Tasa del día obtenida por el servidor" volver="${raiz}/menu"/>

<main class="contenido dos-columnas columnas-42">
    <form class="tarjeta pila" method="get" action="${raiz}/conversion">
        <input type="hidden" name="modo" value="${modo}">
        <p class="sobretitulo">Conversión</p>
        <h2 class="titulo espacio-xxs">${esImporte ? 'Convertir un importe' : 'Mis saldos en otra moneda'}</h2>
        <c:if test="${sesion.cliente}">
            <nav class="selector espacio-m" aria-label="Tipo de conversión">
                <t:segmento href="${raiz}/conversion?modo=importe" texto="Un importe" icono="CONVERSION" elegido="${esImporte}"/>
                <t:segmento href="${raiz}/conversion?modo=saldos" texto="Mis saldos" icono="CUENTA" elegido="${not esImporte}"/>
            </nav>
        </c:if>
        <c:if test="${esImporte}">
            <div class="espacio-m">
                <t:campo nombre="importe" etiqueta="Importe" marcador="100.00" valor="${importe}" modoEntrada="decimal"
                         ayuda="Cero o mayor" enfocar="${true}"/>
            </div>
            <div class="espacio-m">
                <t:campo nombre="origen" etiqueta="Moneda de origen" marcador="USD" valor="${empty origen ? 'USD' : origen}"
                         ayuda="Código de 3 letras: USD, PEN, EUR..."/>
            </div>
        </c:if>
        <div class="espacio-m">
            <t:campo nombre="destino" etiqueta="Moneda de destino" marcador="PEN"
                     valor="${empty destino ? (esImporte ? 'PEN' : 'USD') : destino}" ayuda="Código de 3 letras: USD, PEN, EUR..."
                     enfocar="${not esImporte}"/>
        </div>
        <div class="fila-chips">
            <c:forEach items="${monedas}" var="m"><t:chip texto="${m}" variante="azul"/></c:forEach>
        </div>
        <button type="submit" class="boton boton-primario espacio-l" data-cargando>
            <t:icono nombre="CONVERSION" tamano="18"/>
            <span class="boton-texto-contenido">${esImporte ? 'Convertir' : 'Ver mis saldos convertidos'}</span>
        </button>
        <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
    </form>

    <div class="resultado">
        <c:choose>
            <c:when test="${esImporte and not empty conversion}">
                <section class="tarjeta">
                    <div class="encabezado">
                        <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="CONVERSION" tamano="22"/></span>
                        <div class="crece">
                            <p class="sobretitulo"><c:out value="${e:importe(conversion.importe)} ${conversion.monedaOrigen}"/> equivalen a</p>
                            <h2 class="titular-mediano texto-azul-oscuro"><c:out value="${e:importe(conversion.importeConvertido)}"/></h2>
                            <p class="boton-letra texto-cian"><c:out value="${conversion.monedaDestino}"/></p>
                        </div>
                    </div>
                    <div class="espacio-m"><t:alerta texto="${conversion.advertencia}" error="${false}"/></div>
                    <hr class="divisor">
                    <dl class="ficha">
                        <t:filaDato etiqueta="Tasa" valor="1 ${conversion.monedaOrigen} = ${e:tasa(conversion.tasa)} ${conversion.monedaDestino}"/>
                        <t:filaDato etiqueta="Fecha de la tasa" valor="${e:valorO(conversion.fechaTasa)}"/>
                        <t:filaDato etiqueta="Proveedor" valor="${e:valorO(conversion.proveedor)}"/>
                        <t:filaDato etiqueta="Origen de la tasa" valor="${conversion.desdeCache ? 'Guardada (caché)' : 'Consultada ahora'}"/>
                    </dl>
                </section>
            </c:when>
            <c:when test="${not esImporte and not empty saldos}">
                <section class="tarjeta">
                    <div class="encabezado">
                        <div class="crece">
                            <p class="sobretitulo">Total de tus cuentas activas en <c:out value="${saldos.monedaDestino}"/></p>
                            <h2 class="titular-mediano texto-azul-oscuro"><c:out value="${e:importe(saldos.total)}"/></h2>
                        </div>
                        <t:chip texto="${saldos.saldos.size()} cuentas" variante="azul"/>
                    </div>
                    <div class="espacio-m"><t:alerta texto="${saldos.advertencia}" error="${false}"/></div>
                    <dl class="ficha">
                        <c:forEach items="${saldos.saldos}" var="s">
                            <t:filaDato etiqueta="${s.cuenta} · ${e:importe(s.saldo)} ${s.moneda}"
                                        valor="${empty s.saldoConvertido ? 'Sin tasa' : e:importe(s.saldoConvertido).concat(' ').concat(s.monedaDestino)}"/>
                        </c:forEach>
                    </dl>
                </section>
            </c:when>
            <c:otherwise>
                <t:estadoVacio icono="CONVERSION" titulo="Sin conversión"
                               texto="${esImporte ? 'Escribe un importe y las monedas para ver su equivalencia.' : 'Elige la moneda para ver cuánto suman tus cuentas en ella.'}"/>
            </c:otherwise>
        </c:choose>
    </div>
</main>
</t:pagina>
