<%-- Componentes.itemMovimiento: icono y signo indican ingreso o salida (además del color), con número, fecha y referencia. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="movimiento" required="true" type="ec.edu.monster.model.Movimiento" %>
<%@ attribute name="moneda" %>
<%@ attribute name="mostrarCuenta" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ingreso" value="${movimiento.tipo.ingreso}"/>
<c:set var="detalle" value="N.º ${movimiento.numero} · ${e:fecha(movimiento.fecha)}"/>
<c:if test="${mostrarCuenta}"><c:set var="detalle" value="Cuenta ${movimiento.id.cuentaCodigo} · ${detalle}"/></c:if>
<c:if test="${not empty movimiento.cuentaReferencia}"><c:set var="detalle" value="${detalle} · Ref. ${movimiento.cuentaReferencia}"/></c:if>
<li class="movimiento">
    <span class="movimiento-circulo ${ingreso ? 'ingreso' : 'salida'}" title="${ingreso ? 'Ingreso' : 'Salida'}">
        <t:icono nombre="${ingreso ? 'DEPOSITO' : 'RETIRO'}"/>
    </span>
    <span class="movimiento-textos">
        <span class="cuerpo-grande-seminegrita"><c:out value="${movimiento.tipo.descripcion}"/></span>
        <span class="leyenda secundario"><c:out value="${detalle}"/></span>
    </span>
    <span class="movimiento-importe">
        <span class="cuerpo-grande-negrita ${ingreso ? 'texto-exito' : 'texto-error'}"><c:out value="${ingreso ? '+ ' : '− '}${empty moneda ? '' : moneda.concat(' ')}${e:importe(movimiento.importe)}"/></span>
        <span class="leyenda secundario"><c:out value="${movimiento.tipo.accion}"/></span>
    </span>
</li>
