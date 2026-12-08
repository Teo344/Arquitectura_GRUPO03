<%-- Menú principal: saludo, vigencia de la sesión y las opciones según el rol (cajero: ventanilla; cliente: banca en línea). --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Menú principal">
<c:choose>
    <c:when test="${sesion.cajero}">
        <c:set var="subtitulo" value="Cajero · Sucursal ${e:valorO(sesion.codigoSucursal)} · ${e:valorO(sesion.sucursal)}"/>
    </c:when>
    <c:otherwise>
        <c:set var="subtitulo" value="Cliente ${e:valorO(sesion.codigoCliente)} · Banca en línea"/>
    </c:otherwise>
</c:choose>
<t:barraSuperior titulo="Hola, ${empty sesion.nombreEmpleado ? 'usuario' : sesion.nombreEmpleado}" subtitulo="${subtitulo}">
    <form method="post" action="${raiz}/salir">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <button type="submit" class="boton boton-peligro" data-cargando>
            <t:icono nombre="SALIR" tamano="18"/><span class="boton-texto-contenido">Cerrar sesión</span>
        </button>
    </form>
</t:barraSuperior>

<main class="contenido">
    <p class="sobretitulo">${sesion.cajero ? 'Panel de ventanilla' : 'Mi banca en línea'}</p>
    <h2 class="titular-pequeno">¿Qué deseas hacer hoy?</h2>
    <div class="espacio-m">
        <t:chip texto="Sesión activa hasta las ${e:hora(sesion.expiraEn)} · se renueva con cada operación"
                variante="cian" icono="INFO"/>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:choose>
        <c:when test="${sesion.cajero}">
            <section class="seccion">
                <p class="sobretitulo">Consultas</p>
                <h3 class="titulo espacio-xxs">Información de cuentas</h3>
                <div class="cuadricula">
                    <t:tarjetaAccion href="${raiz}/consultas?modo=cuenta" titulo="Consultar cuenta"
                                     descripcion="Titular, moneda, saldo y estado de una cuenta." icono="CUENTA"/>
                    <t:tarjetaAccion href="${raiz}/consultas?modo=movimientos" titulo="Movimientos"
                                     descripcion="Historial de ingresos y salidas de una cuenta." icono="MOVIMIENTOS"/>
                </div>
            </section>
            <section class="seccion">
                <p class="sobretitulo">Transacciones</p>
                <h3 class="titulo espacio-xxs">Registrar una operación</h3>
                <div class="cuadricula">
                    <t:tarjetaAccion href="${raiz}/transacciones?tipo=DEPOSITO" titulo="Depósito"
                                     descripcion="Suma un importe al saldo de una cuenta." icono="DEPOSITO"/>
                    <t:tarjetaAccion href="${raiz}/transacciones?tipo=RETIRO" titulo="Retiro"
                                     descripcion="Descuenta un importe con saldo suficiente." icono="RETIRO"/>
                    <t:tarjetaAccion href="${raiz}/transacciones?tipo=TRANSFERENCIA" titulo="Transferencia"
                                     descripcion="Mueve fondos entre cuentas de la misma moneda." icono="TRANSFERENCIA"
                                     acento="${true}"/>
                </div>
            </section>
            <section class="seccion">
                <p class="sobretitulo">Servicios</p>
                <h3 class="titulo espacio-xxs">Monedas, agencias y comercios</h3>
                <div class="cuadricula">
                    <t:tarjetaAccion href="${raiz}/conversion" titulo="Convertir moneda"
                                     descripcion="Equivalencia de un importe con la tasa del día." icono="CONVERSION"/>
                    <t:tarjetaAccion href="${raiz}/agencias" titulo="Agencias y ruta"
                                     descripcion="Mapa de agencias y cómo llegar desde un punto." icono="AGENCIA"/>
                    <t:tarjetaAccion href="${raiz}/comercios" titulo="Comercios y códigos QR"
                                     descripcion="Genera, muestra, activa o desactiva los QR de cobro." icono="QR"
                                     acento="${true}"/>
                    <t:tarjetaAccion href="${raiz}/cobros" titulo="Cobros de los comercios"
                                     descripcion="Pagos con QR recibidos por todos los comercios." icono="COBROS"/>
                </div>
            </section>
        </c:when>
        <c:otherwise>
            <section class="seccion">
                <p class="sobretitulo">Mis cuentas</p>
                <h3 class="titulo espacio-xxs">Saldos y movimientos</h3>
                <div class="cuadricula">
                    <t:tarjetaAccion href="${raiz}/mis-cuentas" titulo="Mis cuentas y saldos"
                                     descripcion="Todas tus cuentas y el total por moneda." icono="CUENTA"/>
                    <t:tarjetaAccion href="${raiz}/consultas?modo=movimientos" titulo="Movimientos"
                                     descripcion="Historial de ingresos y salidas de una cuenta tuya." icono="MOVIMIENTOS"/>
                    <t:tarjetaAccion href="${raiz}/transacciones?tipo=TRANSFERENCIA" titulo="Transferir"
                                     descripcion="Envía dinero desde una de tus cuentas." icono="TRANSFERENCIA"
                                     acento="${true}"/>
                </div>
            </section>
            <section class="seccion">
                <p class="sobretitulo">Pagos con QR</p>
                <h3 class="titulo espacio-xxs">Paga en comercios</h3>
                <div class="cuadricula">
                    <t:tarjetaAccion href="${raiz}/pagos" titulo="Pagar con QR"
                                     descripcion="Escanea o pega el código del comercio y paga." icono="QR" acento="${true}"/>
                    <t:tarjetaAccion href="${raiz}/pagos/historial" titulo="Historial de pagos"
                                     descripcion="Tus pagos con QR, del más reciente al más antiguo." icono="HISTORIAL"/>
                    <t:tarjetaAccion href="${raiz}/pagos/comprobante" titulo="Ver un comprobante"
                                     descripcion="Busca un pago por su referencia PQR-..." icono="MOVIMIENTOS"/>
                    <t:tarjetaAccion href="${raiz}/cobros" titulo="Cobros recibidos"
                                     descripcion="Pagos recibidos en los comercios de tus cuentas." icono="COBROS"/>
                </div>
            </section>
            <section class="seccion">
                <p class="sobretitulo">Servicios</p>
                <h3 class="titulo espacio-xxs">Monedas y agencias</h3>
                <div class="cuadricula">
                    <t:tarjetaAccion href="${raiz}/conversion?modo=importe" titulo="Convertir moneda"
                                     descripcion="Equivalencia de un importe con la tasa del día." icono="CONVERSION"/>
                    <t:tarjetaAccion href="${raiz}/conversion?modo=saldos" titulo="Mis saldos en otra moneda"
                                     descripcion="Cuánto suman tus cuentas en USD, PEN, EUR..." icono="CONVERSION"/>
                    <t:tarjetaAccion href="${raiz}/agencias" titulo="Agencias y ruta"
                                     descripcion="Mapa de agencias y cómo llegar desde un punto." icono="AGENCIA"/>
                </div>
            </section>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
