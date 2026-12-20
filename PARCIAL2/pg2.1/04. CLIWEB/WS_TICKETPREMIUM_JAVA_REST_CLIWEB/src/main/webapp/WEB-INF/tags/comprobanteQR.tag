<%-- Comprobante electrónico de un pago con código QR (lo emite el banco). --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="pago" required="true" type="ec.edu.monster.modelo.PagoQRModelo" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="comprobante espacio-s">
    <div class="fila-separada">
        <div class="encabezado"><span class="icono-caja icono-caja-48 ${pago.completado ? 'icono-caja-exito' : 'icono-caja-durazno'}"><t:icono nombre="QR" tamano="24"/></span>
            <div><p class="sobretitulo">Referencia</p><p class="cuerpo-grande-negrita contenido-qr"><c:out value="${pago.referencia}"/></p></div></div>
        <t:chip texto="${pago.estadoTexto}" variante="${pago.completado ? 'verde' : 'durazno'}"/>
    </div>
    <dl class="ficha">
        <t:filaDato etiqueta="Fecha" valor="${f:fecha(pago.fecha)}"/>
        <t:filaDato etiqueta="Beneficiario" valor="TicketPremium"/>
        <t:filaDato etiqueta="Factura" valor="${pago.factura}"/>
        <t:filaDato etiqueta="Cuenta debitada" valor="${pago.cuentaOrigen}"/>
        <t:filaDato etiqueta="Importe" valor="${f:importe(pago.importe)}" total="${true}"/>
    </dl>
</div>
