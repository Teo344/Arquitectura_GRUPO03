<%--
    Plantilla del estadio (mashup): qué asientos están vendidos, reservados o libres en un partido.
    Al tocar un vendido se ve su factura, el cliente que compró y quién se sienta.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Plano del estadio" activo="admin" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Administración</p>
            <h1 class="titular-mediano">Plano del estadio</h1>
        </div>
    </div>
    <t:menuAdmin actual="plano"/>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <form method="get" action="${raiz}/admin/plano" class="fila espacio-m">
        <div class="crece"><t:campoLista nombre="partido" etiqueta="Partido" enviar="${true}">
            <c:forEach items="${partidos}" var="p"><option value="${p.codigo}" ${p.codigo == partido ? 'selected' : ''}>${p.codigo} · <c:out value="${p.nombre}"/> · ${f:fecha(p.fecha)}</option></c:forEach>
        </t:campoLista></div>
        <noscript><button type="submit" class="boton boton-secundario">Ver</button></noscript>
    </form>

    <c:if test="${not empty plano}">
        <div class="dos-columnas columnas-plano espacio-m">
            <section>
                <div class="fila-chips">
                    <t:chip texto="${plano.vendidos} vendidos" variante="error"/>
                    <t:chip texto="${plano.libres} libres" variante="verde"/>
                    <t:chip texto="${plano.partido.estadio}" variante="gris" icono="ESTADIO"/>
                </div>
                <div class="espacio-s"><t:plano plano="${plano}" admin="${true}" elegido="${elegido.codigo}"/></div>
            </section>

            <aside class="tarjeta pegajoso" id="detalle">
                <c:choose>
                    <c:when test="${empty elegido}">
                        <span class="icono-caja icono-caja-48 icono-caja-verde"><t:icono nombre="ASIENTO" tamano="24"/></span>
                        <h2 class="subtitulo espacio-s">Detalle del asiento</h2>
                        <p class="cuerpo secundario espacio-xxs">Toca un asiento vendido (en coral) para ver su factura, el cliente y quién se sienta.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="encabezado">
                            <span class="boleto-asiento"><strong>${elegido.etiqueta}</strong><span>FILA ${elegido.fila}</span></span>
                            <div><h2 class="subtitulo"><c:out value="${elegido.localidad}"/></h2><t:chip texto="Vendido" variante="error"/></div>
                        </div>
                        <dl class="ficha">
                            <t:filaDato etiqueta="Factura" valor="${elegido.numFactura}"/>
                            <t:filaDato etiqueta="Cliente" valor="${elegido.cliente}"/>
                            <t:filaDato etiqueta="Cédula" valor="${elegido.cedulaCliente}"/>
                            <t:filaDato etiqueta="Se sienta" valor="${elegido.asistente} · ${elegido.cedulaAsistente}"/>
                        </dl>
                        <c:url var="verFactura" value="/compras/factura"><c:param name="numero" value="${elegido.numFactura}"/></c:url>
                        <a class="boton boton-primario boton-ancho espacio-m" href="${verFactura}"><t:icono nombre="FACTURA"/>Ver factura</a>
                    </c:otherwise>
                </c:choose>
            </aside>
        </div>

        <t:tablaOcupantes plano="${plano}" elegido="${elegido.codigo}"/>
    </c:if>
</main>
</t:pagina>
