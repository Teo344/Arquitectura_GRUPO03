<%-- Mashup de conversión de moneda: el precio de los boletos en la moneda del aficionado (tasa de Frankfurter por el servidor). --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Conversor de moneda" activo="conversion" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Conversor de moneda</p>
            <h1 class="titular-mediano">Tus boletos en tu moneda</h1>
            <p class="cuerpo secundario espacio-xxs">Los precios están en dólares. Mira cuánto es en pesos mexicanos, dólares canadienses o la moneda que uses.</p>
        </div>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <div class="dos-columnas columnas-pago espacio-m">
        <form class="tarjeta pila" method="get" action="${raiz}/conversion">
            <h2 class="subtitulo">Convertir</h2>
            <div class="espacio-m"><t:campo nombre="importe" etiqueta="Importe" valor="${importe}" marcador="100.00" enfocar="${true}"/></div>
            <div class="fila-campos espacio-s">
                <t:campoLista nombre="origen" etiqueta="De">
                    <c:forEach items="${monedas}" var="m"><option value="${m.codigo}" ${m.codigo == origen ? 'selected' : ''}><c:out value="${m.codigo} · ${m.nombre}"/></option></c:forEach>
                </t:campoLista>
                <t:campoLista nombre="destino" etiqueta="A">
                    <c:forEach items="${monedas}" var="m"><option value="${m.codigo}" ${m.codigo == destino ? 'selected' : ''}><c:out value="${m.codigo} · ${m.nombre}"/></option></c:forEach>
                </t:campoLista>
            </div>
            <div class="fila-botones espacio-l">
                <button type="submit" class="boton boton-primario" data-cargando><t:icono nombre="MONEDA"/>Convertir</button>
                <button type="submit" class="boton boton-secundario" name="invertir" value="1"><t:icono nombre="MONEDA"/>Invertir monedas</button>
            </div>
            <div class="fila-chips espacio-m">
                <c:forEach items="${['MXN','CAD','EUR','COP','PEN']}" var="rapida">
                    <a class="chip chip-suave" href="${raiz}/conversion?importe=${importe}&origen=${origen}&destino=${rapida}">${rapida}</a>
                </c:forEach>
            </div>
        </form>

        <aside class="tarjeta">
            <c:choose>
                <c:when test="${not empty conversion}">
                    <p class="sobretitulo">Resultado</p>
                    <p class="cuerpo-grande espacio-xs">${f:cantidad(conversion.importe)}&nbsp;<c:out value="${conversion.monedaOrigen}"/> =</p>
                    <p class="cifra-grande">${f:cantidad(conversion.importeConvertido)}&nbsp;<c:out value="${conversion.monedaDestino}"/></p>
                    <dl class="ficha espacio-m">
                        <t:filaDato etiqueta="Tasa" valor="1 ${conversion.monedaOrigen} = ${conversion.tasa} ${conversion.monedaDestino}"/>
                        <t:filaDato etiqueta="Fecha de la tasa" valor="${f:fecha(conversion.fechaTasa)}"/>
                        <t:filaDato etiqueta="Fuente" valor="${conversion.proveedor}"/>
                    </dl>
                    <div class="fila-chips espacio-s">
                    </div>
                    <c:if test="${not empty conversion.advertencia}"><div class="espacio-s"><t:alerta texto="${conversion.advertencia}" error="${true}"/></div></c:if>
                </c:when>
                <c:otherwise>
                    <t:estadoVacio icono="MONEDA" titulo="Escribe un importe" texto="Elige las monedas y pulsa Convertir."/>
                </c:otherwise>
            </c:choose>
        </aside>
    </div>
</main>
</t:pagina>
