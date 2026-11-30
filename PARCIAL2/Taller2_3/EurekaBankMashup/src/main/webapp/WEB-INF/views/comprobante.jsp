<%--
    Comprobante de un pago QR (/pagos/comprobante?ref=...). Dueña: Persona C.
    Solo lo ve el cliente que pagó (lo controla ComprobanteServlet). La cuenta origen se muestra enmascarada.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="cuentaOrigen" value="${pago.cuentaOrigen.codigo}"/>
<t:pagina titulo="Comprobante" estilos="/css/pagos.css" scripts="/js/pago-qr.js">
<t:barraSuperior titulo="Comprobante de pago" subtitulo="${pago.referencia}" volver="${raiz}/pagos/historial"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <section class="tarjeta comprobante seccion-primera">
        <div class="comprobante-cabecera">
            <span class="icono-caja icono-caja-56 icono-caja-exito"><t:icono nombre="EXITO" tamano="28"/></span>
            <p class="sobretitulo espacio-m">Pago con código QR</p>
            <p class="titular-pequeno espacio-xxs"><c:out value="${pago.moneda} ${e:importe(pago.importe)}"/></p>
            <div class="fila-chips">
                <t:chip texto="${pago.estado}" variante="${pago.estado == 'COMPLETADO' ? 'exito' : 'advertencia'}"/>
            </div>
        </div>
        <dl class="ficha">
            <t:filaDato etiqueta="Referencia" valor="${pago.referencia}" destacado="${true}"/>
            <t:filaDato etiqueta="Fecha" valor="${e:fechaHora(pago.fechaPago)}"/>
            <t:filaDato etiqueta="Comercio" valor="${pago.establecimiento.nombre}"/>
            <t:filaDato etiqueta="RUC" valor="${pago.establecimiento.ruc}"/>
            <t:filaDato etiqueta="Cuenta origen" valor="****${fn:substring(cuentaOrigen, fn:length(cuentaOrigen) - 4, fn:length(cuentaOrigen))}"/>
            <t:filaDato etiqueta="Importe" valor="${pago.moneda} ${e:importe(pago.importe)}"/>
            <t:filaDato etiqueta="Moneda" valor="${pago.moneda}"/>
            <t:filaDato etiqueta="Cliente" valor="${pago.cliente.nombreCompleto}"/>
        </dl>
        <div class="comprobante-acciones no-imprimir">
            <button type="button" class="boton boton-primario" data-imprimir>
                <span class="boton-texto-contenido">Imprimir</span>
            </button>
            <a class="boton boton-texto" href="${raiz}/pagos/historial">Ver mis pagos</a>
        </div>
    </section>
</main>
</t:pagina>
