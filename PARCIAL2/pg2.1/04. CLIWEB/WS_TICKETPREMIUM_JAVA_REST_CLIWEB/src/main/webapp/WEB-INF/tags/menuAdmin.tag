<%-- Pestañas de Administración: los CRUD del catálogo, el reporte de ventas y el plano del estadio. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="actual" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<nav class="selector espacio-m" aria-label="Secciones de administración" style="overflow-x:auto; max-width:100%">
    <t:segmento href="${raiz}/admin?seccion=partidos" texto="Partidos" icono="BALON" elegido="${actual == 'partidos'}"/>
    <t:segmento href="${raiz}/admin?seccion=estadios" texto="Estadios" icono="ESTADIO" elegido="${actual == 'estadios'}"/>
    <t:segmento href="${raiz}/admin?seccion=localidades" texto="Localidades" icono="ASIENTO" elegido="${actual == 'localidades'}"/>
    <t:segmento href="${raiz}/admin?seccion=paises" texto="Países" icono="BANDERA" elegido="${actual == 'paises'}"/>
    <t:segmento href="${raiz}/admin?seccion=clientes" texto="Clientes" icono="USUARIO" elegido="${actual == 'clientes'}"/>
    <t:segmento href="${raiz}/admin/ventas" texto="Ventas" icono="REPORTE" elegido="${actual == 'ventas'}"/>
    <t:segmento href="${raiz}/admin/plano" texto="Plano" icono="ESTADIO" elegido="${actual == 'plano'}"/>
    <t:segmento href="${raiz}/admin/qr" texto="Pagos QR" icono="QR" elegido="${actual == 'qr'}"/>
</nav>
