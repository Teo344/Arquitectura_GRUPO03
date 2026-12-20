<%-- Crear cuenta: los datos del cliente nuevo; al terminar queda con la sesión iniciada. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Crear cuenta">
<main class="login">
    <section class="login-marca" style="background-image: url('${raiz}/img/fotoLogin.jpg')">
        <div class="marca">
            <span class="marca-logo"><t:icono nombre="TICKET" tamano="22"/></span>
            <span>TicketPremium<small>FIFA 2026</small></span>
        </div>
        <div class="login-marca-textos">
            <h1 class="titular-grande texto-blanco">Tu lugar en el<br>Mundial te espera</h1>
            <p class="cuerpo-grande">Crea tu cuenta en un minuto y compra los boletos de todos los partidos que quieras.</p>
        </div>
    </section>

    <section class="login-panel">
        <div class="login-contenido">
            <form class="tarjeta formulario" method="post" action="${raiz}/registro" novalidate>
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <div>
                    <a class="volver" href="${raiz}/login"><t:icono nombre="VOLVER" tamano="18"/>Ya tengo cuenta</a>
                    <h2 class="titular-pequeno espacio-xxs">Crear cuenta</h2>
                </div>
                <t:alerta texto="${mensaje}" error="${mensajeError}"/>
                <t:campo nombre="cedula" etiqueta="Cédula" marcador="10 dígitos" valor="${cedula}" enfocar="${empty cedula}"/>
                <div class="fila-campos">
                    <t:campo nombre="nombre" etiqueta="Nombre" valor="${nombre}" autocompletar="given-name"/>
                    <t:campo nombre="apellido" etiqueta="Apellido" valor="${apellido}" autocompletar="family-name"/>
                </div>
                <div class="fila-campos">
                    <t:campo nombre="fechaNacimiento" etiqueta="Fecha de nacimiento" tipo="date" valor="${fechaNacimiento}" autocompletar="bday"/>
                    <t:campoGenero valor="${genero}"/>
                </div>
                <t:campo nombre="telefono" etiqueta="Teléfono (opcional)" valor="${telefono}" marcador="0991234567" autocompletar="tel"/>
                <t:campo nombre="email" etiqueta="Correo" tipo="email" valor="${email}" autocompletar="email"/>
                <div class="fila-campos">
                    <t:campo nombre="clave" etiqueta="Contraseña" tipo="password" autocompletar="new-password"/>
                    <t:campo nombre="clave2" etiqueta="Repite la contraseña" tipo="password" autocompletar="new-password"/>
                </div>
                <p class="campo-ayuda">Debes ser mayor de edad. La contraseña tiene al menos 6 caracteres.</p>
                <button type="submit" class="boton boton-primario boton-grande boton-ancho" data-cargando>
                    <t:icono nombre="USUARIO"/><span>Crear mi cuenta</span>
                </button>
            </form>
        </div>
    </section>
</main>
</t:pagina>
