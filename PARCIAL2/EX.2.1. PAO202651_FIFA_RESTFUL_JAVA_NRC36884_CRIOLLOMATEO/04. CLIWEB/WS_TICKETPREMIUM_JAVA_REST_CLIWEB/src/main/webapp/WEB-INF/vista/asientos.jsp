<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="admin" value="${sessionScope.usuarioSesion.esAdmin()}"/>
<t:pagina titulo="Selección de asientos" seccion="partidos">
    <c:if test="${not empty mapa}">
        <section class="tarjeta cabecera-partido">
            <h1><c:out value="${mapa.partido()}"/></h1>
            <div class="derecha">
                <div class="oro"><c:out value="${mapa.estadio()}"/></div>
                <div class="mono tenue"><c:out value="${mapa.ciudad()}"/> · ${Formato.fecha(mapa.fechaHora())}</div>
            </div>
        </section>
        <form method="post" class="seleccion">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="partido" value="${mapa.partidoCodigo()}">
            <section class="tarjeta">
                <div class="leyenda mono">
                    <span><i class="punto libre"></i>Disponible (${mapa.libres()})</span>
                    <span><i class="punto reservado"></i>Reservado (${mapa.reservados()})</span>
                    <span><i class="punto vendido"></i>Vendido (${mapa.vendidos()})</span>
                    <span><i class="punto propio"></i>Míos</span>
                    <span><i class="punto elegido"></i>Seleccionado</span>
                </div>
                <div class="estadio">
                    <div class="cancha"><div class="circulo"></div></div>
                    <c:forEach var="z" items="${zonas}">
                        <fieldset class="zona z${z.indice()}">
                            <legend>${z.descripcion()} · ${empty z.precio() ? 'agotada' : Formato.dinero(z.precio())}</legend>
                            <div class="asientos">
                                <c:forEach var="a" items="${z.asientos()}">
                                    <c:set var="detalle" value="${a.fila()}${a.numero()} · ${a.estado()}${admin and not empty a.factura() ? ' · '.concat(a.factura()).concat(' · ').concat(a.cliente()).concat(' · ocupante: ').concat(a.ocupante()) : ''}"/>
                                    <label class="asiento ${a.propio() ? 'propio' : a.estado().toLowerCase()}" title="<c:out value='${detalle}'/>">
                                        <input type="checkbox" name="asiento" value="${a.codigo()}" ${a.libre() ? '' : 'disabled'}
                                               data-precio="${z.precio()}">
                                    </label>
                                </c:forEach>
                            </div>
                        </fieldset>
                    </c:forEach>
                </div>
            </section>
            <aside class="tarjeta resumen">
                <h2>&#128722; Tus entradas</h2>
                <p class="tenue">Haga clic en los asientos libres. La reserva dura 10 minutos.</p>
                <p><span id="cantidad">0</span> asiento(s) · <b class="oro" id="subtotal">$0.00</b></p>
                <button class="boton oro ancho">Reservar y ver carrito</button>
                <c:if test="${admin}"><p class="tenue">Como ADMIN, pase el cursor sobre un asiento vendido para ver
                    la factura, el cliente y el ocupante.</p></c:if>
            </aside>
        </form>
    </c:if>
</t:pagina>
