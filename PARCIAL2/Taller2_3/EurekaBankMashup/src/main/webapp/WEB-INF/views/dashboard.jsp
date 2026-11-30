<%--
    Dashboard del cliente (/dashboard). Dueña: Persona A (agrega el saldo convertido de B, últimos movimientos...).
    Las tarjetas de cada módulo ya están: B y C NO necesitan editar esta página.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Inicio">
<t:barraSuperior titulo="Hola, ${usuario.nombre}" subtitulo="Cliente ${usuario.codigoCliente}${usuario.admin ? ' · Administrador' : ''}">
    <form method="post" action="${raiz}/salir">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <button type="submit" class="boton boton-peligro" data-cargando>
            <t:icono nombre="SALIR" tamano="18"/><span class="boton-texto-contenido">Salir</span>
        </button>
    </form>
</t:barraSuperior>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <section class="seccion">
        <p class="sobretitulo">Mis cuentas</p>
        <h2 class="titular-pequeno espacio-xxs">Resumen</h2>
        <c:choose>
            <c:when test="${empty cuentas}">
                <t:estadoVacio icono="CUENTA" titulo="Sin cuentas" texto="Este cliente no tiene cuentas registradas."/>
            </c:when>
            <c:otherwise>
                <div class="cuadricula">
                    <c:forEach items="${cuentas}" var="cuenta">
                        <a class="tarjeta tarjeta-accion" href="${raiz}/movimientos?cuenta=${cuenta.codigo}">
                            <span class="icono-caja icono-caja-48 icono-caja-azul"><t:icono nombre="CUENTA" tamano="24"/></span>
                            <span class="tarjeta-accion-textos">
                                <span class="cuerpo secundario">Cuenta <c:out value="${cuenta.codigo}"/> · <c:out value="${cuenta.moneda.descripcion}"/></span>
                                <span class="titulo"><c:out value="${cuenta.moneda.codigoIso} ${e:importe(cuenta.saldo)}"/></span>
                                <span class="leyenda secundario"><c:out value="${cuenta.estado}"/></span>
                            </span>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="seccion">
        <p class="sobretitulo">Operaciones</p>
        <h3 class="titulo espacio-xxs">Núcleo bancario</h3>
        <div class="cuadricula">
            <t:tarjetaAccion href="${raiz}/cuentas" titulo="Mis cuentas"
                             descripcion="Detalle, moneda y estado de cada cuenta." icono="CUENTA"/>
            <t:tarjetaAccion href="${raiz}/movimientos" titulo="Movimientos"
                             descripcion="Historial de ingresos y salidas de tus cuentas." icono="MOVIMIENTOS"/>
            <t:tarjetaAccion href="${raiz}/deposito" titulo="Depósito"
                             descripcion="Suma un importe al saldo de una cuenta." icono="DEPOSITO"/>
            <t:tarjetaAccion href="${raiz}/retiro" titulo="Retiro"
                             descripcion="Descuenta un importe con saldo suficiente." icono="RETIRO"/>
        </div>
    </section>

    <section class="seccion">
        <p class="sobretitulo">Servicios externos</p>
        <h3 class="titulo espacio-xxs">Mashup</h3>
        <div class="cuadricula">
            <t:tarjetaAccion href="${raiz}/conversion" titulo="Conversión de monedas"
                             descripcion="Convierte entre soles y dólares con la tasa del día (Frankfurter)." icono="CONVERSION"/>
            <t:tarjetaAccion href="${raiz}/agencias" titulo="Agencias cercanas"
                             descripcion="Mapa de agencias en Quito y la ruta desde tu ubicación." icono="MAPA"/>
            <t:tarjetaAccion href="${raiz}/pago-qr" titulo="Pagar con QR"
                             descripcion="Escanea el código del comercio y paga desde tu cuenta." icono="ESCANEAR" acento="${true}"/>
            <t:tarjetaAccion href="${raiz}/pagos/historial" titulo="Mis pagos QR"
                             descripcion="Comprobantes de los pagos realizados." icono="HISTORIAL"/>
            <c:if test="${usuario.admin}">
                <t:tarjetaAccion href="${raiz}/admin/qr" titulo="Códigos QR (admin)"
                                 descripcion="Genera los códigos QR de los establecimientos." icono="QR"/>
            </c:if>
        </div>
    </section>
</main>
</t:pagina>
