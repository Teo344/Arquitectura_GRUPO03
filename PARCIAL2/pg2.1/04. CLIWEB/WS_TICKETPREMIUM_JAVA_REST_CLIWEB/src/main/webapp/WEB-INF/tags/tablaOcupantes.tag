<%-- Lista de usuarios que ocupan cada asiento vendido de un partido (solo administrador). --%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="plano" required="true" type="ec.edu.monster.modelo.PlanoModelo" %>
<%@ attribute name="elegido" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section class="tarjeta espacio-l">
    <p class="sobretitulo">Solo administrador</p>
    <h2 class="titulo espacio-xxs">¿Quién está sentado en cada asiento vendido?</h2>
    <c:choose>
        <c:when test="${empty plano.asientosVendidos}">
            <p class="cuerpo secundario espacio-xs">Todavía no hay asientos vendidos en este partido.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla-caja">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>Localidad</th>
                            <th>Asiento</th>
                            <th>Factura</th>
                            <th>Cliente</th>
                            <th>Ocupante</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${plano.asientosVendidos}" var="a">
                            <c:url var="verFactura" value="/compras/factura"><c:param name="numero" value="${a.numFactura}"/></c:url>
                            <tr class="${not empty elegido and a.codigo == elegido ? 'seleccionada' : ''}">
                                <td><c:out value="${empty a.localidad ? '-' : a.localidad}"/></td>
                                <td><strong><c:out value="${a.etiqueta}"/></strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty a.numFactura}">
                                            <a class="volver" href="${verFactura}"><c:out value="${a.numFactura}"/></a>
                                        </c:when>
                                        <c:otherwise>-</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <span class="pila">
                                        <span><c:out value="${empty a.cliente ? '-' : a.cliente}"/></span>
                                        <c:if test="${not empty a.cedulaCliente}"><span class="leyenda secundario"><c:out value="${a.cedulaCliente}"/></span></c:if>
                                    </span>
                                </td>
                                <td>
                                    <span class="pila">
                                        <span><c:out value="${empty a.asistente ? '-' : a.asistente}"/></span>
                                        <c:if test="${not empty a.cedulaAsistente}"><span class="leyenda secundario"><c:out value="${a.cedulaAsistente}"/></span></c:if>
                                    </span>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>
