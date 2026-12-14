<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="clave" value="${campos[0].nombre()}"/>
<t:pagina titulo="Administración" seccion="admin">
    <h1>&#128737; <span class="oro">Administración</span></h1>
    <nav class="pestanas">
        <c:forEach var="cat" items="${catalogos}">
            <a href="${ctx}/admin?c=${cat}" class="${cat == catalogo ? 'activo' : ''}">${cat}</a>
        </c:forEach>
    </nav>
    <section class="tarjeta">
        <h2>${empty edicion ? 'Nuevo registro' : 'Editar '.concat(edicion[clave])}</h2>
        <form method="post" action="${ctx}/admin" class="formulario-crud">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="c" value="${catalogo}">
            <input type="hidden" name="original" value="<c:out value='${edicion[clave]}'/>">
            <c:forEach var="campo" items="${campos}">
                <label>${campo.etiqueta()}
                    <input name="${campo.nombre()}" type="${campo.tipo()}" ${campo.tipo() == 'number' ? 'step="any"' : ''}
                           value="<c:out value='${campo.tipo() == "password" ? "" : edicion[campo.nombre()]}'/>"
                           ${campo.tipo() == 'password' ? 'placeholder="Solo si se cambia" autocomplete="new-password"' : ''}>
                </label>
            </c:forEach>
            <div class="acciones">
                <button class="boton oro">${empty edicion ? 'Crear' : 'Guardar cambios'}</button>
                <c:if test="${not empty edicion}"><a class="boton contorno" href="${ctx}/admin?c=${catalogo}">Cancelar</a></c:if>
            </div>
        </form>
    </section>
    <section class="tarjeta">
        <table>
            <thead><tr><c:forEach var="campo" items="${campos}"><c:if test="${campo.tipo() != 'password'}"><th>${campo.etiqueta()}</th></c:if></c:forEach><th></th></tr></thead>
            <tbody>
            <c:forEach var="f" items="${filas}">
                <tr>
                    <c:forEach var="campo" items="${campos}"><c:if test="${campo.tipo() != 'password'}"><td><c:out value="${f[campo.nombre()]}"/></td></c:if></c:forEach>
                    <td class="acciones">
                        <a class="boton contorno chico" href="${ctx}/admin?c=${catalogo}&editar=${f[clave]}">Editar</a>
                        <form method="post" action="${ctx}/admin" data-confirmar="¿Eliminar ${f[clave]}?">
                            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                            <input type="hidden" name="c" value="${catalogo}">
                            <input type="hidden" name="original" value="<c:out value='${f[clave]}'/>">
                            <button class="boton peligro chico" name="accion" value="eliminar">Eliminar</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>
</t:pagina>
