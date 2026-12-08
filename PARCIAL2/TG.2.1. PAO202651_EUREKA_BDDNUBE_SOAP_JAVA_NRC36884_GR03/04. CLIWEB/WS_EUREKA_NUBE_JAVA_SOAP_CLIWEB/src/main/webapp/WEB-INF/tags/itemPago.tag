<%-- Pago con QR en una lista, con el mismo diseño de t:itemMovimiento: comercio, referencia, fecha e importe. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="pago" required="true" type="ec.edu.monster.modelo.PagoModelo" %>
<%@ attribute name="enlace" %>
<%@ attribute name="ingreso" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<li class="movimiento">
    <span class="movimiento-circulo ${ingreso ? 'ingreso' : 'salida'}" title="${ingreso ? 'Cobro' : 'Pago'}">
        <t:icono nombre="QR"/>
    </span>
    <span class="movimiento-textos">
        <span class="cuerpo-grande-seminegrita"><c:out value="${ingreso ? e:valorO(pago.cliente) : e:valorO(pago.nombreEstablecimiento)}"/></span>
        <span class="leyenda secundario">
            <c:choose>
                <c:when test="${not empty enlace}"><a class="texto-cian" href="${enlace}"><c:out value="${pago.referencia}"/></a></c:when>
                <c:otherwise><c:out value="${pago.referencia}"/></c:otherwise>
            </c:choose>
            · <c:out value="${e:fecha(pago.fechaPago)}"/>
            <c:if test="${ingreso}"> · <c:out value="${e:valorO(pago.nombreEstablecimiento)}"/></c:if>
            <c:if test="${not ingreso}"> · Cuenta <c:out value="${e:valorO(pago.cuentaOrigen)}"/></c:if>
        </span>
    </span>
    <span class="movimiento-importe">
        <span class="cuerpo-grande-negrita ${ingreso ? 'texto-exito' : 'texto-error'}">${ingreso ? '+ ' : '− '}<c:out value="${e:importe(pago.importe)} ${pago.moneda}"/></span>
        <span class="leyenda secundario"><c:out value="${pago.estado}"/></span>
    </span>
</li>
