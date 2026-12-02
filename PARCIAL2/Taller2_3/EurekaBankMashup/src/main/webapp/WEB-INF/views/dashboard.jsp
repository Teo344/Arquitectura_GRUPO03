<%--
    Dashboard del cliente (/dashboard). Dueña: Persona A.
    Datos del cliente (RF02), cuentas y saldos (RF03, RF04), totales por moneda, últimos movimientos
    (RF10) y acceso a todos los módulos. Las tarjetas de B y C ya están: no necesitan editar esta página.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Inicio" estilos="/css/nucleo.css">
<%-- "Cerrar sesión" está en el menú lateral (pie), visible en todas las páginas. --%>
<t:barraSuperior titulo="Hola, ${usuario.nombre}" subtitulo="Cliente ${usuario.codigoCliente}${usuario.admin ? ' · Administrador' : ''}${sessionScope.esComercio ? ' · Comercio' : ''}"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <div class="dos-columnas columnas-42 espacio-m">
        <section class="tarjeta" aria-labelledby="titulo-datos">
            <div class="encabezado">
                <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="INFO" tamano="22"/></span>
                <div>
                    <p class="sobretitulo">Mis datos</p>
                    <h2 class="titulo" id="titulo-datos"><c:out value="${empty cliente ? usuario.nombre : cliente.nombreCompleto}"/></h2>
                </div>
            </div>
            <hr class="divisor">
            <dl class="ficha">
                <t:filaDato etiqueta="Código de cliente" valor="${usuario.codigoCliente}"/>
                <t:filaDato etiqueta="Documento" valor="${e:valorO(cliente.dni)}"/>
                <t:filaDato etiqueta="Ciudad" valor="${e:valorO(cliente.ciudad)}"/>
                <t:filaDato etiqueta="Dirección" valor="${e:valorO(cliente.direccion)}"/>
                <t:filaDato etiqueta="Teléfono" valor="${e:valorO(cliente.telefono)}"/>
                <t:filaDato etiqueta="Correo" valor="${e:valorO(cliente.email)}"/>
            </dl>
        </section>

        <section aria-labelledby="titulo-cuentas">
            <p class="sobretitulo">Mis cuentas</p>
            <h2 class="titular-pequeno espacio-xxs" id="titulo-cuentas">Saldos</h2>
            <c:if test="${not empty totales}">
                <div class="fila-chips espacio-xs">
                    <c:forEach items="${totales}" var="total">
                        <t:chip texto="Total ${total.key} ${e:importe(total.value)}" variante="cian"/>
                    </c:forEach>
                </div>
            </c:if>
            <c:choose>
                <c:when test="${empty cuentas}">
                    <t:estadoVacio icono="CUENTA" titulo="Sin cuentas" texto="No tienes cuentas registradas."/>
                </c:when>
                <c:otherwise>
                    <div class="pila espacio-m">
                        <c:forEach items="${cuentas}" var="cuenta">
                            <a class="tarjeta tarjeta-accion" href="${raiz}/cuentas?cuenta=${cuenta.codigo}">
                                <span class="icono-caja icono-caja-48 icono-caja-azul"><t:icono nombre="CUENTA" tamano="24"/></span>
                                <span class="tarjeta-accion-textos crece">
                                    <span class="cuerpo secundario"><c:out value="Cuenta ${cuenta.codigo} · ${cuenta.moneda.descripcion}"/></span>
                                    <span class="titulo"><c:out value="${cuenta.moneda.codigoIso} ${e:importe(cuenta.saldo)}"/></span>
                                </span>
                                <t:chipEstado estado="${cuenta.estado}"/>
                            </a>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <section class="seccion" aria-labelledby="titulo-ultimos">
        <p class="sobretitulo">Actividad reciente</p>
        <h2 class="titulo espacio-xxs" id="titulo-ultimos">Últimos movimientos</h2>
        <c:choose>
            <c:when test="${empty ultimos}">
                <t:estadoVacio icono="MOVIMIENTOS" titulo="Sin movimientos" texto="Aquí aparecerán tus depósitos, retiros y pagos."/>
            </c:when>
            <c:otherwise>
                <ul class="movimientos tarjeta espacio-m">
                    <c:forEach items="${ultimos}" var="m">
                        <t:itemMovimiento movimiento="${m}" moneda="${m.cuenta.moneda.codigoIso}" mostrarCuenta="${true}"/>
                    </c:forEach>
                </ul>
                <p class="espacio-xs"><a class="boton boton-texto" href="${raiz}/movimientos">Ver todos los movimientos</a></p>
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
                <t:tarjetaAccion href="${raiz}/admin/cobros" titulo="Cobros de comercios (admin)"
                                 descripcion="Pagos QR recibidos por cada establecimiento." icono="TIENDA"/>
            </c:if>
            <c:if test="${sessionScope.esComercio}">
                <t:tarjetaAccion href="${raiz}/comercio/cobros" titulo="Cobros recibidos"
                                 descripcion="Pagos QR que recibió tu comercio, por código y por fecha." icono="TIENDA" acento="${true}"/>
            </c:if>
        </div>
    </section>
</main>
</t:pagina>
