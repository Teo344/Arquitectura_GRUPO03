<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="metodo" value="${empty param.metodoPago ? 'EFECTIVO' : param.metodoPago}"/>
<t:pagina titulo="Carrito" seccion="carrito">
    <h1>&#128722; <span class="oro">Carrito</span></h1>
    <c:choose>
        <c:when test="${empty reservas}">
            <section class="tarjeta vacio">
                <p class="tenue">Su carrito está vacío.</p>
                <a class="boton oro" href="${pageContext.request.contextPath}/partidos">Ver partidos</a>
            </section>
        </c:when>
        <c:otherwise>
            <form method="post" class="pago">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <section class="tarjeta">
                    <h2>Asientos reservados</h2>
                    <table>
                        <thead><tr><th>Partido</th><th>Localidad</th><th>Asiento</th><th>Ocupante</th><th>Vence en</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach var="r" items="${reservas}">
                            <tr>
                                <td><c:out value="${r.partido()}"/><div class="tenue mono">${Formato.fecha(r.fechaHora())}</div></td>
                                <td><c:out value="${r.localidad()}"/></td>
                                <td class="mono">${r.fila()}${r.numero()}</td>
                                <td><input name="ocupante_${r.asientoCodigo()}" placeholder="El comprador"
                                           value="<c:out value='${param["ocupante_".concat(r.asientoCodigo())]}'/>"></td>
                                <td class="mono cuenta-atras" data-segundos="${r.segundosRestantes()}">${Formato.minutos(r.segundosRestantes())}</td>
                                <td><button class="boton peligro chico" name="accion" value="liberar:${r.asientoCodigo()}" formnovalidate>Quitar</button></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </section>
                <section class="tarjeta">
                    <h2>Forma de pago</h2>
                    <div class="metodos">
                        <label><input type="radio" name="metodoPago" value="EFECTIVO" ${metodo == 'EFECTIVO' ? 'checked' : ''}> Efectivo <span class="tenue">(12 % de descuento)</span></label>
                        <label><input type="radio" name="metodoPago" value="CREDITO" ${metodo == 'CREDITO' ? 'checked' : ''}> Crédito del banco</label>
                        <label><input type="radio" name="metodoPago" value="QR" ${metodo == 'QR' ? 'checked' : ''}> Código QR</label>
                    </div>
                    <div class="fila-campos">
                        <label>Plazo (solo crédito)
                            <select name="plazoMeses">
                                <c:forEach var="m" begin="3" end="18">
                                    <option value="${m}" ${param.plazoMeses == m.toString() ? 'selected' : ''}>${m} meses</option>
                                </c:forEach>
                            </select>
                        </label>
                        <label>Ver total en
                            <select name="moneda">
                                <option value="">Solo USD</option>
                                <c:forEach var="mo" items="MXN,CAD,EUR">
                                    <option ${param.moneda == mo ? 'selected' : ''}>${mo}</option>
                                </c:forEach>
                            </select>
                        </label>
                    </div>
                    <div class="acciones">
                        <button class="boton contorno" name="accion" value="cotizar">Calcular total</button>
                        <button class="boton oro" name="accion" value="pagar">Pagar</button>
                    </div>
                </section>
                <c:if test="${not empty cotizacion}">
                    <section class="tarjeta">
                        <h2>Resumen (${cotizacion.metodoPago()})</h2>
                        <table class="totales">
                            <tr><td>Subtotal</td><td>${Formato.dinero(cotizacion.subtotal())}</td></tr>
                            <tr><td>Descuento</td><td>-${Formato.dinero(cotizacion.descuento())}</td></tr>
                            <tr><td>IVA 15 %</td><td>${Formato.dinero(cotizacion.iva())}</td></tr>
                            <tr class="total"><td>Total</td><td>${Formato.dinero(cotizacion.total())}</td></tr>
                            <c:if test="${not empty conversion}">
                                <tr><td>Equivale a</td><td>${conversion.convertido()} ${conversion.a()}
                                    <div class="tenue mono">tasa ${conversion.tasa()} del ${conversion.fechaTasa()} (Frankfurter)</div></td></tr>
                            </c:if>
                        </table>
                        <c:if test="${not empty evaluacion}">
                            <div class="evaluacion ${evaluacion.sujetoCredito() ? 'exito' : 'error'}">
                                <b>${evaluacion.sujetoCredito() ? 'Es sujeto de crédito' : 'No es sujeto de crédito'}</b>
                                <c:if test="${evaluacion.sujetoCredito()}"> · monto máximo ${Formato.dinero(evaluacion.montoMaximo())}</c:if>
                                <ul><c:forEach var="mo" items="${evaluacion.motivos()}"><li><c:out value="${mo}"/></li></c:forEach></ul>
                            </div>
                        </c:if>
                    </section>
                </c:if>
            </form>
        </c:otherwise>
    </c:choose>
</t:pagina>
