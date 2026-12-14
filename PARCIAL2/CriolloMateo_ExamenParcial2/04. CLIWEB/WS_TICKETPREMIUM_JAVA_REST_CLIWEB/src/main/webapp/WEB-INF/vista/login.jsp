<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:pagina titulo="Iniciar sesión">
    <section class="tarjeta login">
        <h1>Iniciar <span class="oro">sesión</span></h1>
        <p class="tenue">Use su cédula o su correo registrado en TicketPremium.</p>
        <form method="post" action="${pageContext.request.contextPath}/login">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <label>Cédula o correo
                <input name="usuario" value="<c:out value='${usuario}'/>" required autofocus autocomplete="username">
            </label>
            <label>Clave
                <input name="clave" type="password" required autocomplete="current-password">
            </label>
            <button class="boton oro ancho">Ingresar</button>
        </form>
    </section>
</t:pagina>
