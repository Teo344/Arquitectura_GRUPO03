<%-- Tarjeta de acceso directo: icono, título y descripción; toda la tarjeta es el enlace. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="href" required="true" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="descripcion" required="true" %>
<%@ attribute name="icono" required="true" %>
<%@ attribute name="color" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<a class="tarjeta tarjeta-accion" href="${href}">
    <span class="icono-caja icono-caja-48 icono-caja-${empty color ? 'verde' : color}"><t:icono nombre="${icono}" tamano="24"/></span>
    <span class="tarjeta-accion-textos">
        <span class="subtitulo"><c:out value="${titulo}"/></span>
        <span class="cuerpo secundario"><c:out value="${descripcion}"/></span>
    </span>
    <span class="ir">Abrir <t:icono nombre="SIGUIENTE" tamano="16"/></span>
</a>
