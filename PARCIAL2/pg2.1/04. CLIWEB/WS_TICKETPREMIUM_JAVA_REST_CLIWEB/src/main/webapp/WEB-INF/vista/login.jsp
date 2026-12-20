<%-- Bienvenida: foto de portada con la marca a la izquierda y el acceso a la derecha. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Bienvenida">
<main class="login">
    <section class="login-marca" style="background-image: url('${raiz}/img/fotoLogin.jpg')">
        <div class="marca">
            <span class="marca-logo"><t:icono nombre="TICKET" tamano="22"/></span>
            <span>TicketPremium<small>FIFA 2026</small></span>
        </div>
        <div class="login-marca-textos">
            <h1 class="titular-grande texto-blanco">Vive el Mundial<br>desde tu asiento</h1>
            <p class="cuerpo-grande">Elige el partido, escoge tus asientos en el plano del estadio y paga en efectivo, con QR o con crédito directo.</p>
            <div class="fila-chips espacio-m">
                <t:chip texto="RESTful" variante="blanco"/>
                <t:chip texto="Java" variante="blanco"/>
                <t:chip texto="BD en la nube" variante="blanco"/>
            </div>
        </div>
    </section>

    <section class="login-panel">
        <div class="login-contenido">
            <form class="tarjeta formulario" method="post" action="${raiz}/login" novalidate>
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <div>
                    <p class="sobretitulo">Bienvenido</p>
                    <h2 class="titular-pequeno espacio-xxs">Iniciar sesión</h2>
                    <p class="cuerpo secundario espacio-xxs">Ingresa con tu cédula o tu correo.</p>
                </div>
                <t:campo nombre="usuario" etiqueta="Cédula o correo" marcador="Ej. 1712345678" valor="${usuario}"
                         autocompletar="username" enfocar="${empty usuario}"/>
                <t:campo nombre="clave" etiqueta="Contraseña" tipo="password" autocompletar="current-password"
                         enfocar="${not empty usuario}"/>
                <button type="submit" class="boton boton-primario boton-grande boton-ancho" data-cargando>
                    <t:icono nombre="SIGUIENTE"/><span>Ingresar</span>
                </button>
                <t:alerta texto="${mensaje}" error="${mensajeError}"/>
                <a class="boton boton-secundario boton-ancho" href="${raiz}/registro"><t:icono nombre="USUARIO"/>Crear una cuenta</a>
            </form>
            <p class="leyenda secundario centrado espacio-m">Cliente web · TicketPremium RESTful · Grupo 03</p>
        </div>
    </section>
</main>
</t:pagina>
