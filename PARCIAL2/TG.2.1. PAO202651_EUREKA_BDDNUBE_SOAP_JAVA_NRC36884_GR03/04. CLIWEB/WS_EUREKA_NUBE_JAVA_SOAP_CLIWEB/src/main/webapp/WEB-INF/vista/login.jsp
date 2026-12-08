<%-- Vista de acceso (RF-01): foto con la marca a la izquierda y el formulario a la derecha. Primero se elige el tipo de usuario. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="esCliente" value="${tipo == 'CLIENTE'}"/>
<t:pagina titulo="Iniciar sesión">
<main class="login">
    <section class="login-marca" style="background-image: url('${raiz}/img/fotoLogin.jpg')">
        <div class="login-marca-logo">
            <span class="icono-caja icono-caja-36 icono-caja-accion"><t:icono nombre="BANCO"/></span>
            <span class="sobretitulo texto-blanco">EurekaBank</span>
        </div>
        <div class="login-marca-textos">
            <h1 class="titular-mediano texto-blanco">Tu banco en la nube,<br>simple y seguro</h1>
            <p class="cuerpo texto-borde-suave">Cuentas, transferencias, conversión de monedas, agencias con ruta y pagos con código QR.</p>
            <div class="fila-chips">
                <t:chip texto="SOAP" variante="cian-oscuro"/>
                <t:chip texto="Java" variante="azul"/>
                <t:chip texto="BD en la nube" variante="azul"/>
                <t:chip texto="Grupo 03" variante="azul"/>
            </div>
        </div>
    </section>

    <section class="login-panel">
        <div class="login-contenido">
            <form class="tarjeta pila" method="post" action="${raiz}/login" novalidate>
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="tipo" value="${tipo}">
                <p class="sobretitulo">${esCliente ? 'Banca en línea' : 'Acceso de empleados'}</p>
                <h2 class="titular-pequeno espacio-xs">Iniciar sesión</h2>
                <p class="cuerpo secundario">Elige cómo vas a ingresar.</p>
                <nav class="selector espacio-m" aria-label="Tipo de usuario">
                    <t:segmento href="${raiz}/login?tipo=CAJERO" texto="Soy cajero" icono="BANCO" elegido="${not esCliente}"/>
                    <t:segmento href="${raiz}/login?tipo=CLIENTE" texto="Soy cliente" icono="CUENTA" elegido="${esCliente}"/>
                </nav>
                <div class="espacio-l">
                    <t:campo nombre="usuario" etiqueta="Usuario" marcador="${esCliente ? 'Ej. juan' : 'Ej. MONSTER'}"
                             valor="${usuario}" autocompletar="username" enfocar="${empty usuario}"/>
                </div>
                <div class="espacio-m">
                    <t:campo nombre="clave" etiqueta="Contraseña" clave="${true}" autocompletar="current-password"
                             enfocar="${not empty usuario}"
                             ayuda="${esCliente ? 'Después de 5 intentos fallidos el acceso se bloquea 5 minutos.' : ''}"/>
                </div>
                <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                    <span class="boton-texto-contenido">${esCliente ? 'Ingresar a mi banca' : 'Ingresar a ventanilla'}</span>
                </button>
                <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
            </form>
            <p class="leyenda secundario centrado espacio-m">Cliente web · EurekaBank SOAP · BD en la nube · Grupo 03</p>
        </div>
    </section>
</main>
</t:pagina>
