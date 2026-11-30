<%--
    Depósito (RF06) y retiro (RF07). Dueña: Persona A.
    Formulario -> confirmación (diálogo) -> comprobante, igual que el cliente web de TG.1.3.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="esRetiro" value="${tipo.nombre == 'RETIRO'}"/>
<t:pagina titulo="${tipo.nombreVisible}" estilos="/css/nucleo.css">
<t:barraSuperior titulo="${tipo.nombreVisible}" subtitulo="${esRetiro ? 'Retira de una de tus cuentas' : 'Deposita en una de tus cuentas'}"
                 volver="${raiz}/dashboard"/>

<main class="contenido dos-columnas columnas-45">
    <form class="tarjeta pila" method="post" action="${raiz}/transaccion/preparar" novalidate>
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="tipo" value="${tipo.nombre}">
        <p class="sobretitulo">Nueva operación</p>
        <h2 class="titulo espacio-xxs"><c:out value="Registrar ${fn:toLowerCase(tipo.nombreVisible)}"/></h2>
        <nav class="selector espacio-m" aria-label="Tipo de operación">
            <c:forEach items="${tipos}" var="opcion">
                <t:segmento href="${raiz}${opcion.ruta}" texto="${opcion.nombreVisible}" icono="${opcion.nombre}"
                            elegido="${opcion == tipo}"/>
            </c:forEach>
        </nav>
        <c:choose>
            <c:when test="${empty cuentas}">
                <div class="espacio-m">
                    <t:estadoVacio icono="CUENTA" titulo="Sin cuentas activas" texto="No tienes cuentas activas para operar."/>
                </div>
            </c:when>
            <c:otherwise>
                <div class="campo espacio-m">
                    <label class="cuerpo-grande-seminegrita" for="cuenta">Cuenta</label>
                    <div class="campo-caja">
                        <select id="cuenta" name="cuenta" required>
                            <c:forEach items="${cuentas}" var="cuenta">
                                <option value="${cuenta.codigo}" ${cuenta.codigo == formulario.cuenta ? 'selected' : ''}>
                                    <c:out value="${cuenta.codigo} · ${cuenta.moneda.codigoIso} ${e:importe(cuenta.saldo)}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <p class="campo-ayuda leyenda secundario">Solo tus cuentas activas.</p>
                </div>
                <div class="espacio-m">
                    <t:campo nombre="importe" etiqueta="Importe" marcador="150.00" valor="${formulario.importe}"
                             ayuda="${esRetiro ? 'Mayor que cero, máximo dos decimales y sin superar tu saldo' : 'Mayor que cero y con máximo dos decimales'}"
                             modoEntrada="decimal" enfocar="${empty pendiente}"/>
                </div>
                <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                    <t:icono nombre="${tipo.nombre}" tamano="18"/><span class="boton-texto-contenido">Continuar</span>
                </button>
            </c:otherwise>
        </c:choose>
        <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
    </form>

    <div class="resultado">
        <c:choose>
            <c:when test="${empty registrada}">
                <t:estadoVacio icono="MOVIMIENTOS" titulo="Sin operaciones registradas"
                               texto="Completa el formulario y confirma para ver aquí el comprobante con el nuevo saldo."/>
            </c:when>
            <c:otherwise>
                <t:comprobante mensaje="${registrada.tipo.nombreVisible} registrado" filas="${e:comprobante(registrada)}"/>
                <p class="espacio-xs">
                    <a class="boton boton-texto" href="${raiz}/movimientos?cuenta=${registrada.cuenta}">
                        <t:icono nombre="MOVIMIENTOS" tamano="18"/><span>Ver movimientos de la cuenta</span>
                    </a>
                </p>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<c:if test="${not empty pendiente}">
    <t:confirmacion titulo="Confirmar ${fn:toLowerCase(pendiente.tipo.nombreVisible)}"
                    filas="${e:resumen(pendiente)}" textoConfirmar="Registrar"
                    accion="${raiz}/transaccion/registrar" cancelar="${raiz}${tipo.ruta}?cancelar=1"/>
</c:if>
</t:pagina>
