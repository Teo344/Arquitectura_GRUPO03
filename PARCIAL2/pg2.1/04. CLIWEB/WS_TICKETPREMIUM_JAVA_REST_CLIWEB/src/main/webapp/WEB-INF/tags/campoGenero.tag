<%-- Género del cliente, con los valores que admite el servidor. --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="valor" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:campoLista nombre="genero" etiqueta="Género">
    <option value="MASCULINO" ${valor == 'MASCULINO' ? 'selected' : ''}>Masculino</option>
    <option value="FEMENINO" ${valor == 'FEMENINO' ? 'selected' : ''}>Femenino</option>
    <option value="OTRO" ${valor == 'OTRO' ? 'selected' : ''}>Otro</option>
</t:campoLista>
