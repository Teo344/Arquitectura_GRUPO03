<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:pagina titulo="Inicio" seccion="inicio">
    <jsp:attribute name="cabecera">
        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
        <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js" defer></script>
    </jsp:attribute>
    <jsp:body>
        <section class="tarjeta portada">
            <div>
                <h1 class="titulo-portada">MUNDIAL DE FÚTBOL <span class="oro">2026</span></h1>
                <p class="tenue">Vive la emoción del torneo más grande del planeta. Reserva tus boletos en los estadios
                    más icónicos de Norteamérica.</p>
                <div class="cifras">
                    <div><b>3</b><span>Países sede</span></div>
                    <div><b>48</b><span>Selecciones</span></div>
                    <div><b>${empty totalPartidos ? 104 : totalPartidos}</b><span>Partidos a la venta</span></div>
                    <div><b>${empty estadios ? 16 : estadios.size()}</b><span>Estadios</span></div>
                </div>
                <a class="boton oro" href="${pageContext.request.contextPath}/partidos">Ver partidos disponibles</a>
            </div>
        </section>
        <section class="tarjeta">
            <h2>Estadios sede</h2>
            <p class="tenue">Mapa de OpenStreetMap con la ubicación de cada estadio.</p>
            <div id="mapa-estadios" class="mapa-geo" data-estadios="<c:out value='${estadiosJson}'/>"></div>
        </section>
    </jsp:body>
</t:pagina>
