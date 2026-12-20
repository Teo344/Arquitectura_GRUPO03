<%-- Mis créditos directos: cuotas pagadas, saldo pendiente, tabla de amortización y pago de la siguiente cuota. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="cr" value="${credito}"/>
<c:set var="cuota" value="${cr.proximaCuota}"/>
<t:pagina titulo="Mis créditos" activo="compras" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Mis compras</p>
            <h1 class="titular-mediano">Mis créditos</h1>
            <p class="cuerpo secundario espacio-xxs">Las compras que pagas a cuotas con el banco. Abona la siguiente cuota cuando quieras.</p>
        </div>
    </div>
    <t:menuCompras actual="creditos"/>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:if test="${not empty cr}">
        <section class="tarjeta espacio-m">
            <div class="fila-separada"><h2 class="subtitulo">Crédito N.º ${cr.codigo}</h2>
                <a class="boton boton-texto" href="${raiz}/compras/creditos">Cerrar</a></div>
            <div class="dos-columnas columnas-pago espacio-s">
                <dl class="ficha">
                    <t:filaDato etiqueta="Factura" valor="${cr.referencia}"/>
                    <t:filaDato etiqueta="Monto" valor="${f:importe(cr.monto)} a ${cr.plazoMeses} meses (${cr.tasaAnual} % anual)"/>
                    <t:filaDato etiqueta="Cuotas pagadas" valor="${cr.cuotasPagadas} de ${cr.plazoMeses}"/>
                    <t:filaDato etiqueta="Total a pagar" valor="${f:importe(cr.totalPagar)} (interés ${f:importe(cr.totalIntereses)})"/>
                    <t:filaDato etiqueta="Saldo pendiente" valor="${f:importe(cr.saldoPendiente)}" total="${true}"/>
                </dl>
                <div>
                    <c:choose>
                        <c:when test="${not cr.activo}">
                            <div class="encabezado"><span class="icono-caja icono-caja-48 icono-caja-exito"><t:icono nombre="EXITO" tamano="24"/></span>
                                <div><h3 class="subtitulo">Crédito cancelado</h3><p class="cuerpo secundario">Pagaste todas las cuotas.</p></div></div>
                        </c:when>
                        <c:when test="${empty cuentas}">
                            <p class="cuerpo secundario">No tienes cuentas en el banco para pagar la cuota ${cuota.numero} (${f:importe(cuota.valorCuota)}).</p>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${raiz}/compras/creditos">
                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                <input type="hidden" name="codigo" value="${cr.codigo}">
                                <input type="hidden" name="cuota" value="${cuota.numero}">
                                <h3 class="subtitulo">Cuota ${cuota.numero}: ${f:importe(cuota.valorCuota)}</h3>
                                <div class="espacio-s"><t:campoCuenta cuentas="${cuentas}" importe="${cuota.valorCuota}"/></div>
                                <button type="submit" class="boton boton-primario boton-ancho espacio-m" data-cargando data-confirmar="¿Pagar la cuota ${cuota.numero} de ${f:importe(cuota.valorCuota)}?"><t:icono nombre="EFECTIVO"/>Pagar cuota ${cuota.numero}</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
            <t:tablaAmortizacion cuotas="${cr.cuotas}" conEstado="${true}"/>
        </section>
    </c:if>

    <c:choose>
        <c:when test="${empty creditos}">
            <div class="espacio-l"><t:estadoVacio icono="TARJETA" titulo="No tienes créditos" texto="Al pagar tus boletos elige Crédito directo: de 3 a 18 cuotas con el banco." enlace="${raiz}/partidos" textoEnlace="Ver partidos"/></div>
        </c:when>
        <c:otherwise>
            <div class="tabla-caja espacio-m">
                <table class="tabla">
                    <thead><tr><th>Crédito</th><th>Factura</th><th>Aprobado</th><th class="derecha">Cuota</th><th>Pagadas</th><th class="derecha">Saldo pendiente</th><th>Estado</th><th></th></tr></thead>
                    <tbody>
                        <c:forEach items="${creditos}" var="c">
                            <tr class="${c.codigo == cr.codigo ? 'seleccionada' : ''}">
                                <td><strong>N.º ${c.codigo}</strong></td>
                                <td><c:out value="${empty c.referencia ? '-' : c.referencia}"/></td>
                                <td>${f:fecha(c.fechaAprobacion)}</td>
                                <td class="derecha numero">${f:importe(c.cuota)}</td>
                                <td>${c.cuotasPagadas} de ${c.plazoMeses}</td>
                                <td class="derecha numero"><strong>${f:importe(c.saldoPendiente)}</strong></td>
                                <td><t:chip texto="${c.activo ? 'Activo' : 'Cancelado'}" variante="${c.activo ? 'lavanda' : 'verde'}"/></td>
                                <td class="derecha"><a class="boton boton-secundario boton-pequeno" href="${raiz}/compras/creditos?codigo=${c.codigo}"><t:icono nombre="VER" tamano="16"/>${c.activo ? 'Ver y pagar' : 'Ver cuotas'}</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
