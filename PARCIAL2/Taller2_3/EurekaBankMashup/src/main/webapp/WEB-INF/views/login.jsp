<%-- Login de clientes (RF01). Dueña: Persona A. El POST a /login valida contra usuario_cliente con BCrypt. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Iniciar sesión">
<main class="login">
    <section class="login-marca" style="background-image: url('${raiz}/img/fotoLogin.jpg')">
        <div class="login-marca-logo">
            <span class="icono-caja icono-caja-36 icono-caja-accion"><t:icono nombre="BANCO"/></span>
            <span class="sobretitulo texto-blanco">EurekaBank</span>
        </div>
        <div class="login-marca-textos">
            <h1 class="titular-mediano texto-blanco">Tu banca en línea,<br>con todo en un solo lugar</h1>
            <p class="cuerpo texto-borde-suave">Cuentas y movimientos, conversión de monedas, agencias cercanas y pagos con código QR.</p>
            <div class="fila-chips">
                <t:chip texto="Mashup" variante="cian-oscuro"/>
                <t:chip texto="Java + MySQL" variante="azul"/>
                <t:chip texto="Grupo 03" variante="azul"/>
            </div>
        </div>
    </section>

    <section class="login-panel">
        <div class="login-contenido">
            <form class="tarjeta pila" method="post" action="${raiz}/login" novalidate>
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <p class="sobretitulo">Banca en línea</p>
                <h2 class="titular-pequeno espacio-xs">Iniciar sesión</h2>
                <p class="cuerpo secundario">Ingresa con tu usuario de cliente EurekaBank.</p>
                <div class="espacio-l">
                    <t:campo nombre="usuario" etiqueta="Usuario" marcador="Ej. alan" valor="${usuarioEscrito}"
                             autocompletar="username" enfocar="${empty usuarioEscrito}"/>
                </div>
                <div class="espacio-m">
                    <t:campo nombre="clave" etiqueta="Contraseña" clave="${true}" autocompletar="current-password"
                             enfocar="${not empty usuarioEscrito}"/>
                </div>
                <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                    <span class="boton-texto-contenido">Ingresar</span>
                </button>
                <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
                <c:if test="${modoDesarrollo}">
                    <p class="leyenda secundario espacio-m">
                        Modo desarrollo: <a href="${raiz}/dev/login?cliente=00005">entrar como cliente 00005</a>
                        · <a href="${raiz}/dev/login?cliente=00005&amp;rol=ADMIN">como administrador</a>
                    </p>
                </c:if>
            </form>
            <p class="leyenda secundario centrado espacio-m">EurekaBank Mashup · Taller 2.3 · Grupo 03</p>
        </div>
    </section>
</main>
</t:pagina>
