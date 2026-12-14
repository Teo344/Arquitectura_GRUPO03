<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Factura" seccion="compras">
    <c:if test="${not empty factura}">
        <div class="encabezado">
            <h1>Factura <span class="oro">${factura.numero()}</span></h1>
            <span class="etiqueta estado ${factura.estado().toLowerCase()}">${factura.estado()}</span>
        </div>
        <div class="dos-columnas">
            <section class="tarjeta">
                <p><b><c:out value="${factura.clienteNombre()}"/></b> · ${factura.clienteCedula()}</p>
                <p class="mono tenue">${Formato.fecha(factura.fecha())} · ${factura.metodoPago()}
                    <c:if test="${not empty factura.plazoMeses()}"> a ${factura.plazoMeses()} meses</c:if></p>
                <table>
                    <thead><tr><th>Partido</th><th>Localidad</th><th>Asiento</th><th>Ocupante</th><th>Precio</th></tr></thead>
                    <tbody>
                    <c:forEach var="d" items="${factura.detalles()}">
                        <tr>
                            <td><c:out value="${d.partido()}"/><div class="tenue mono">${Formato.fecha(d.fechaHora())}</div></td>
                            <td><c:out value="${d.localidad()}"/></td>
                            <td class="mono">${d.fila()}${d.numero()}</td>
                            <td><c:out value="${d.nombreOcupante()}"/></td>
                            <td>${Formato.dinero(d.precioUnitario())}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
                <table class="totales">
                    <tr><td>Subtotal</td><td>${Formato.dinero(factura.subtotal())}</td></tr>
                    <tr><td>Descuento</td><td>-${Formato.dinero(factura.descuento())}</td></tr>
                    <tr><td>IVA</td><td>${Formato.dinero(factura.iva())}</td></tr>
                    <tr class="total"><td>Total</td><td>${Formato.dinero(factura.total())}</td></tr>
                </table>
            </section>
            <c:if test="${factura.estado() != 'ANULADA'}">
                <section class="tarjeta qr">
                    <h2>${factura.estado() == 'PENDIENTE' ? 'Pague con este código QR' : 'Código QR del boleto'}</h2>
                    <img src="${ctx}/qr?numero=${factura.numero()}" alt="Código QR de la factura ${factura.numero()}" width="220" height="220">
                    <c:if test="${not empty cuentas}">
                        <form method="post" action="${ctx}/factura">
                            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                            <input type="hidden" name="numero" value="${factura.numero()}">
                            <label>Cuenta de origen
                                <select name="cuenta">
                                    <c:forEach var="cu" items="${cuentas}">
                                        <option value="${cu.numero()}">${cu.numero()} · ${cu.tipo()} · ${Formato.dinero(cu.saldo())}</option>
                                    </c:forEach>
                                </select>
                            </label>
                            <button class="boton oro ancho">Confirmar pago</button>
                        </form>
                    </c:if>
                </section>
            </c:if>
        </div>
        <c:if test="${not empty credito}">
            <section class="tarjeta">
                <h2>Tabla de amortización · crédito ${credito.codigo()}</h2>
                <p class="tenue">Monto ${Formato.dinero(credito.monto())} · ${credito.plazoMeses()} meses · tasa ${credito.tasaAnual()} % anual · ${credito.estado()}</p>
                <table>
                    <thead><tr><th># Cuota</th><th>Valor cuota</th><th>Interés pagado</th><th>Capital pagado</th><th>Saldo</th></tr></thead>
                    <tbody>
                    <c:forEach var="q" items="${credito.cuotas()}">
                        <tr><td>${q.numero()}</td><td>${Formato.dinero(q.valorCuota())}</td><td>${Formato.dinero(q.interes())}</td>
                            <td>${Formato.dinero(q.capital())}</td><td>${Formato.dinero(q.saldo())}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </section>
        </c:if>
    </c:if>
</t:pagina>
