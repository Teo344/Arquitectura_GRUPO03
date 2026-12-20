<%-- Tarjeta de un partido: fecha, equipos con su escudo, estadio y el botón para elegir asientos. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="partido" required="true" type="ec.edu.monster.modelo.PartidoModelo" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="asientos" value="/asientos"><c:param name="partido" value="${partido.codigo}"/></c:url>
<article class="tarjeta partido">
    <div class="partido-cabecera">
        <span class="fecha-caja"><strong>${f:numeroDia(partido.fecha)}</strong><span>${f:mes(partido.fecha)}</span></span>
        <span class="pila derecha">
            <t:chip texto="${partido.hora}" variante="suave" icono="CALENDARIO"/>
            <span class="leyenda secundario espacio-xxs"><c:out value="${partido.codigo}"/></span>
        </span>
    </div>
    <div class="equipos">
        <span class="equipo"><span class="escudo">${f:iniciales(partido.equipoLocal)}</span><c:out value="${partido.equipoLocal}"/></span>
        <span class="versus">VS</span>
        <span class="equipo visita"><span class="escudo">${f:iniciales(partido.equipoVisita)}</span><c:out value="${partido.equipoVisita}"/></span>
    </div>
    <p class="lugar"><t:icono nombre="UBICACION" tamano="16"/><c:out value="${partido.lugar}"/></p>
    <a class="boton boton-primario boton-ancho" href="${asientos}"><t:icono nombre="ASIENTO"/>Elegir asientos</a>
</article>
