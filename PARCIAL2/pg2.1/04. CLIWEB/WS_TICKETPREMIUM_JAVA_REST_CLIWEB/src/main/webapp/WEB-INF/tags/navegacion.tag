<%-- Barra superior fija: marca, opciones según el rol (la actual resaltada), usuario y Cerrar sesión. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="activo" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<header class="navegacion">
    <div class="navegacion-fila">
        <a class="marca" href="${raiz}/inicio">
            <span class="marca-logo"><t:icono nombre="TICKET" tamano="22"/></span>
            <span>TicketPremium<small>FIFA 2026</small></span>
        </a>
        <nav class="enlaces" aria-label="Menú principal">
            <a class="enlace ${activo == 'inicio' ? 'activo' : ''}" href="${raiz}/inicio"><t:icono nombre="INICIO" tamano="18"/>Inicio</a>
            <a class="enlace ${activo == 'partidos' ? 'activo' : ''}" href="${raiz}/partidos"><t:icono nombre="BALON" tamano="18"/>Partidos</a>
            <a class="enlace ${activo == 'carrito' ? 'activo' : ''}" href="${raiz}/carrito"><t:icono nombre="CARRITO" tamano="18"/>Carrito</a>
            <a class="enlace ${activo == 'compras' ? 'activo' : ''}" href="${raiz}/compras"><t:icono nombre="FACTURA" tamano="18"/>Mis compras</a>
            <a class="enlace ${activo == 'mapa' ? 'activo' : ''}" href="${raiz}/mapa"><t:icono nombre="MAPA" tamano="18"/>Estadios</a>
            <a class="enlace ${activo == 'conversion' ? 'activo' : ''}" href="${raiz}/conversion"><t:icono nombre="MONEDA" tamano="18"/>Conversor</a>
            <c:if test="${sesion.admin}">
                <a class="enlace ${activo == 'admin' ? 'activo' : ''}" href="${raiz}/admin"><t:icono nombre="AJUSTES" tamano="18"/>Administración</a>
            </c:if>
        </nav>
        <div class="usuario">
            <span class="avatar" aria-hidden="true">${fn:substring(sesion.nombre, 0, 1)}</span>
            <span class="usuario-textos"><strong><c:out value="${sesion.nombre}"/></strong><span>${sesion.admin ? 'Administrador' : 'Cliente'}</span></span>
            <form class="en-linea" method="post" action="${raiz}/salir">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <button type="submit" class="boton-icono" title="Cerrar sesión" aria-label="Cerrar sesión"><t:icono nombre="SALIR"/></button>
            </form>
        </div>
    </div>
</header>
