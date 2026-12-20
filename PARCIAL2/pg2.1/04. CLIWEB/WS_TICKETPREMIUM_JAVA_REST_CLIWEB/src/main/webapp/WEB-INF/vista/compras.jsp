<%-- Mis Compras: facturas del cliente (el administrador ve todas en Administración › Ventas). --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Mis compras" activo="compras" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Mis compras</p>
            <h1 class="titular-mediano">Tus facturas</h1>
            <p class="cuerpo secundario espacio-xxs">Abre una factura para ver tus boletos y, si pagaste a crédito, la tabla de amortización.</p>
        </div>
        <a class="boton boton-primario" href="${raiz}/partidos"><t:icono nombre="BALON"/>Comprar más</a>
    </div>
    <t:menuCompras actual="facturas"/>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:choose>
        <c:when test="${empty facturas}">
            <div class="espacio-l"><t:estadoVacio icono="FACTURA" titulo="Aún no tienes compras" texto="Cuando pagues tus boletos, la factura aparecerá aquí." enlace="${raiz}/partidos" textoEnlace="Ver partidos"/></div>
        </c:when>
        <c:otherwise>
            <t:tablaFacturas facturas="${facturas}"/>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
