<%-- Carrito: asientos reservados de uno o varios partidos, quién se sienta en cada uno y el subtotal. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Carrito" activo="carrito" navegacion="${true}">
<main class="contenido">
    <t:pasos actual="3"/>
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Paso 3 · Carrito</p>
            <h1 class="titular-mediano">Tu carrito</h1>
            <p class="cuerpo secundario espacio-xxs">Cada asiento queda reservado 10 minutos y es para una persona distinta: escribe su nombre y su cédula.</p>
        </div>
        <c:if test="${not empty venceEn}"><span class="chip chip-durazno"><t:icono nombre="CALENDARIO" tamano="14"/>Reservado: <strong class="numero" data-vence="${venceEn}">hasta ${f:fecha(venceEn)}</strong></span></c:if>
    </div>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <c:choose>
        <c:when test="${empty items}">
            <div class="espacio-l"><t:estadoVacio icono="CARRITO" titulo="Tu carrito está vacío" texto="Elige un partido y toca los asientos que quieras en el plano del estadio." enlace="${raiz}/partidos" textoEnlace="Ver partidos"/></div>
        </c:when>
        <c:otherwise>
            <%-- Quitar un asiento usa el atributo form, así no hay formularios anidados --%>
            <form id="quitar" method="post" action="${raiz}/carrito">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="accion" value="quitar">
            </form>
            <form id="vaciar" method="post" action="${raiz}/carrito">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="accion" value="vaciar">
            </form>
            <form method="post" action="${raiz}/carrito" class="dos-columnas columnas-pago espacio-m">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="accion" value="continuar">
                <section class="tarjeta">
                    <c:forEach items="${porPartido}" var="grupo">
                        <div class="grupo-partido">
                            <div class="grupo-partido-titulo">
                                <span class="icono-caja icono-caja-40 icono-caja-verde"><t:icono nombre="BALON" tamano="20"/></span>
                                <span class="pila"><span class="subtitulo"><c:out value="${grupo.value[0].partido}"/></span>
                                    <span class="leyenda secundario">${f:fecha(grupo.value[0].fecha)} · <c:out value="${grupo.value[0].estadio}"/></span></span>
                            </div>
                            <c:forEach items="${grupo.value}" var="item">
                                <c:set var="a" value="${item.asiento}"/>
                                <div class="boleto">
                                    <span class="boleto-asiento"><strong>${a.etiqueta}</strong><span>FILA ${a.fila}</span></span>
                                    <span class="pila"><span class="cuerpo-grande-seminegrita"><c:out value="${a.localidad}"/></span><span class="precio">${f:importe(item.precio)}</span></span>
                                    <button type="submit" form="quitar" name="asiento" value="${a.codigo}" class="boton boton-peligro boton-pequeno" data-cargando><t:icono nombre="BORRAR" tamano="18"/>Quitar</button>
                                    <div class="boleto-persona">
                                        <t:campo nombre="nombre_${a.codigo}" etiqueta="¿Quién se sienta aquí?" marcador="Nombre y apellido" valor="${asistentes[a.codigo].nombre}"/>
                                        <t:campo nombre="cedula_${a.codigo}" etiqueta="Su cédula" marcador="10 dígitos" valor="${asistentes[a.codigo].cedula}"/>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:forEach>
                </section>
                <aside class="tarjeta pegajoso">
                    <h2 class="subtitulo">Resumen</h2>
                    <dl class="ficha">
                        <t:filaDato etiqueta="Asientos" valor="${items.size()}"/>
                        <t:filaDato etiqueta="Subtotal" valor="${f:importe(subtotal)}" total="${true}"/>
                    </dl>
                    <p class="leyenda secundario espacio-xs">El IVA y el descuento por pago en efectivo se calculan en el siguiente paso.</p>
                    <button type="submit" class="boton boton-primario boton-grande boton-ancho espacio-m" data-cargando><t:icono nombre="SIGUIENTE"/>Continuar al pago</button>
                    <a class="boton boton-texto boton-ancho espacio-xs" href="${raiz}/partidos">Seguir eligiendo</a>
                    <button type="submit" form="vaciar" class="boton boton-peligro boton-ancho espacio-xs" data-confirmar="¿Vaciar el carrito? Los asientos quedan libres."><t:icono nombre="BORRAR" tamano="18"/>Vaciar carrito</button>
                </aside>
            </form>
        </c:otherwise>
    </c:choose>
</main>
</t:pagina>
