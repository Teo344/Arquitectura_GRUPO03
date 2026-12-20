<%-- Resumen de Ventas de un Partido (funcionalidad 4) y todas las facturas emitidas. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Ventas" activo="admin" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Administración</p>
            <h1 class="titular-mediano">Resumen de ventas de un partido</h1>
        </div>
    </div>
    <t:menuAdmin actual="ventas"/>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <section class="tarjeta espacio-m">
        <form method="get" action="${raiz}/admin/ventas" class="fila">
            <div class="crece"><t:campoLista nombre="partido" etiqueta="Partido" enviar="${true}">
                <option value="">Elige un partido</option>
                <c:forEach items="${partidos}" var="p"><option value="${p.codigo}" ${p.codigo == partido ? 'selected' : ''}>${p.codigo} · <c:out value="${p.nombre}"/> · ${f:fecha(p.fecha)}</option></c:forEach>
            </t:campoLista></div>
            <noscript><button type="submit" class="boton boton-secundario">Ver</button></noscript>
        </form>

        <c:if test="${not empty reporte}">
            <div class="resumen-totales">
                <div class="tarjeta"><p class="cuerpo secundario">Boletos vendidos</p><p class="cifra">${reporte.totalBoletos}</p></div>
                <div class="tarjeta"><p class="cuerpo secundario">Total recaudado</p><p class="cifra">${f:importe(reporte.totalRecaudado)}</p></div>
                <div class="tarjeta"><p class="cuerpo secundario">Estadio</p><p class="subtitulo espacio-xxs"><c:out value="${reporte.partido.estadio}"/></p></div>
            </div>
            <div class="tabla-caja">
                <table class="tabla">
                    <thead><tr><th>Localidad</th><th class="derecha">Asientos</th><th class="derecha">Boletos vendidos</th><th class="derecha">Reservados</th><th class="derecha">Total recaudado</th></tr></thead>
                    <tbody>
                        <c:forEach items="${reporte.filas}" var="r">
                            <tr><td><strong><c:out value="${r.localidad}"/></strong></td><td class="derecha numero">${r.asientos}</td><td class="derecha numero">${r.vendidos}</td><td class="derecha numero">${r.reservados}</td><td class="derecha numero">${f:importe(r.totalRecaudado)}</td></tr>
                        </c:forEach>
                    </tbody>
                    <tfoot><tr><td>Total</td><td></td><td class="derecha numero">${reporte.totalBoletos}</td><td></td><td class="derecha numero">${f:importe(reporte.totalRecaudado)}</td></tr></tfoot>
                </table>
            </div>
            <c:url var="verPlano" value="/admin/plano"><c:param name="partido" value="${partido}"/></c:url>
            <a class="boton boton-secundario espacio-m" href="${verPlano}"><t:icono nombre="ESTADIO"/>Ver plano del estadio</a>
        </c:if>
    </section>

    <section class="seccion">
        <h2 class="titulo">Facturas emitidas</h2>
        <c:choose>
            <c:when test="${empty facturas}"><div class="espacio-m"><t:estadoVacio icono="FACTURA" titulo="Sin facturas" texto="Todavía no se ha vendido ningún boleto."/></div></c:when>
            <c:otherwise><t:tablaFacturas facturas="${facturas}"/></c:otherwise>
        </c:choose>
    </section>
</main>
</t:pagina>
