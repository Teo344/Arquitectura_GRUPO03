<%--
    Menú lateral de la aplicación (lo dibuja <t:pagina> cuando hay sesión; ninguna vista lo incluye a mano).
    - La opción actual se calcula con la ruta ORIGINAL de la petición (el servlet hace forward a la JSP).
    - "Mi comercio" solo aparece si el cliente es dueño de un establecimiento (sessionScope.esComercio,
      lo guarda el login); "Administración" solo para el rol ADMIN.
    - En pantallas angostas es un panel que se abre con el botón de menú de la barra superior (js/app.js).
--%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="actual" value="${empty requestScope['jakarta.servlet.forward.servlet_path'] ? pageContext.request.servletPath : requestScope['jakarta.servlet.forward.servlet_path']}"/>
<c:set var="u" value="${sessionScope.usuario}"/>
<aside class="menu-lateral" id="menu-lateral" aria-label="Menú principal">
    <div class="menu-marca">
        <span class="icono-caja icono-caja-36 icono-caja-accion"><t:icono nombre="BANCO"/></span>
        <span class="menu-marca-textos">
            <span class="cuerpo-grande-negrita">EurekaBank</span>
            <span class="leyenda secundario">Banca en línea · Mashup</span>
        </span>
        <button type="button" class="boton-icono menu-cerrar" data-cerrar-menu aria-label="Cerrar menú" title="Cerrar menú">
            <t:icono nombre="CERRAR" tamano="22"/>
        </button>
    </div>

    <nav class="menu-navegacion">
        <ul class="menu-grupo">
            <t:itemMenu ruta="/dashboard" texto="Inicio" icono="INICIO" actual="${actual}"/>
        </ul>

        <p class="menu-titulo">Mi banca</p>
        <ul class="menu-grupo">
            <t:itemMenu ruta="/cuentas" texto="Mis cuentas" icono="CUENTA" actual="${actual}"/>
            <t:itemMenu ruta="/movimientos" texto="Movimientos" icono="MOVIMIENTOS" actual="${actual}"/>
            <t:itemMenu ruta="/deposito" texto="Depósito" icono="DEPOSITO" actual="${actual}"/>
            <t:itemMenu ruta="/retiro" texto="Retiro" icono="RETIRO" actual="${actual}"/>
        </ul>

        <p class="menu-titulo">Servicios</p>
        <ul class="menu-grupo">
            <t:itemMenu ruta="/conversion" texto="Conversión de monedas" icono="CONVERSION" actual="${actual}"/>
            <t:itemMenu ruta="/agencias" texto="Agencias cercanas" icono="MAPA" actual="${actual}"/>
        </ul>

        <p class="menu-titulo">Pagos QR</p>
        <ul class="menu-grupo">
            <t:itemMenu ruta="/pago-qr" texto="Pagar con QR" icono="ESCANEAR" actual="${actual}"
                        rutasExtra="/pago/qr,/pago/confirmar"/>
            <t:itemMenu ruta="/pagos/historial" texto="Mis pagos" icono="HISTORIAL" actual="${actual}"
                        rutasExtra="/pagos/comprobante"/>
        </ul>

        <c:if test="${sessionScope.esComercio}">
            <p class="menu-titulo">Mi comercio</p>
            <ul class="menu-grupo">
                <t:itemMenu ruta="/comercio/cobros" texto="Cobros recibidos" icono="TIENDA" actual="${actual}"/>
            </ul>
        </c:if>

        <c:if test="${u.admin}">
            <p class="menu-titulo">Administración</p>
            <ul class="menu-grupo">
                <t:itemMenu ruta="/admin/qr" texto="Códigos QR" icono="QR" actual="${actual}"/>
                <t:itemMenu ruta="/admin/cobros" texto="Cobros de comercios" icono="TIENDA" actual="${actual}"/>
            </ul>
        </c:if>
    </nav>

    <div class="menu-pie">
        <div class="menu-usuario">
            <span class="menu-avatar" aria-hidden="true"><c:out value="${empty u.nombre ? '?' : u.nombre.substring(0, 1)}"/></span>
            <span class="menu-usuario-textos">
                <span class="cuerpo-grande-seminegrita"><c:out value="${u.nombre}"/></span>
                <span class="leyenda secundario"><c:out value="Cliente ${u.codigoCliente}${u.admin ? ' · Administrador' : ''}${sessionScope.esComercio ? ' · Comercio' : ''}"/></span>
            </span>
        </div>
        <form method="post" action="${raiz}/salir">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <button type="submit" class="menu-item menu-salir" data-cargando>
                <t:icono nombre="SALIR" tamano="20"/><span>Cerrar sesión</span>
            </button>
        </form>
    </div>
</aside>
<div class="menu-velo" data-cerrar-menu hidden></div>
