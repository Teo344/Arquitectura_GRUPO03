<%--
    Administración de códigos QR (/admin/qr, solo ADMIN). Dueña: Persona C.
    Lista los establecimientos con sus QR; genera uno nuevo (solo comercios activos) y activa o desactiva cada QR.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Códigos QR" estilos="/css/pagos.css">
<t:barraSuperior titulo="Códigos QR" subtitulo="Administración de establecimientos" volver="${raiz}/dashboard"/>

<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <section class="seccion-primera">
        <p class="sobretitulo">Administración</p>
        <h2 class="titular-pequeno espacio-xxs">Establecimientos</h2>
        <p class="cuerpo secundario espacio-xs">Cada código QR contiene solo un token aleatorio. El comercio, el estado y la vigencia se validan en EurekaBank al momento del pago.</p>

        <c:choose>
            <c:when test="${empty establecimientos}">
                <t:estadoVacio icono="QR" titulo="Sin establecimientos" texto="No hay comercios registrados para cobrar con código QR."/>
            </c:when>
            <c:otherwise>
                <c:forEach items="${establecimientos}" var="establecimiento">
                    <article class="tarjeta espacio-m">
                        <div class="encabezado">
                            <span class="icono-caja icono-caja-48 icono-caja-azul"><t:icono nombre="QR" tamano="24"/></span>
                            <div class="crece">
                                <h3 class="titulo"><c:out value="${establecimiento.nombre}"/></h3>
                                <p class="cuerpo secundario"><c:out value="RUC ${establecimiento.ruc} · Cuenta ${establecimiento.cuentaReceptora.codigo} · ${establecimiento.cuentaReceptora.moneda.codigoIso}"/></p>
                            </div>
                            <t:chip texto="${establecimiento.estado}" variante="${establecimiento.activo ? 'exito' : 'advertencia'}"/>
                        </div>
                        <p class="espacio-xs">
                            <a class="boton boton-texto" href="${raiz}/admin/cobros?establecimiento=${establecimiento.id}">
                                <t:icono nombre="TIENDA" tamano="18"/><span>Ver cobros recibidos</span>
                            </a>
                        </p>

                        <c:if test="${establecimiento.activo}">
                            <form method="post" action="${raiz}/admin/qr" class="pagos-accion">
                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                <input type="hidden" name="accion" value="generar">
                                <input type="hidden" name="establecimiento" value="${establecimiento.id}">
                                <button type="submit" class="boton boton-primario" data-cargando>
                                    <t:icono nombre="QR" tamano="18"/><span class="boton-texto-contenido">Generar QR</span>
                                </button>
                            </form>
                        </c:if>

                        <c:set var="lista" value="${codigos[establecimiento.id]}"/>
                        <c:choose>
                            <c:when test="${empty lista}">
                                <p class="cuerpo secundario espacio-m">Este establecimiento todavía no tiene códigos QR.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="qr-lista">
                                    <c:forEach items="${lista}" var="qr">
                                        <div class="qr-item">
                                            <c:choose>
                                                <c:when test="${qr.activo}">
                                                    <img class="qr-imagen" src="${raiz}/qr/imagen?id=${qr.id}" width="180" height="180"
                                                         alt="Código QR <c:out value='${qr.id}'/> de <c:out value='${establecimiento.nombre}'/>">
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="qr-imagen qr-imagen-inactiva"><t:icono nombre="QR" tamano="48"/></div>
                                                </c:otherwise>
                                            </c:choose>
                                            <div class="fila-chips">
                                                <t:chip texto="QR ${qr.id}" variante="azul"/>
                                                <t:chip texto="${qr.estado}" variante="${qr.activo ? 'exito' : 'advertencia'}"/>
                                                <c:if test="${qr.expirado}"><t:chip texto="Expirado" variante="advertencia"/></c:if>
                                            </div>
                                            <p class="leyenda secundario espacio-xs">Token</p>
                                            <code class="qr-token"><c:out value="${qr.token}"/></code>
                                            <p class="leyenda secundario espacio-xs"><c:out value="Creado ${e:fechaHora(qr.fechaCreacion)} · Expira ${empty qr.fechaExpiracion ? 'nunca' : e:fechaHora(qr.fechaExpiracion)}"/></p>
                                            <form method="post" action="${raiz}/admin/qr" class="espacio-xs">
                                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                                <input type="hidden" name="accion" value="estado">
                                                <input type="hidden" name="qr" value="${qr.id}">
                                                <button type="submit" class="boton boton-texto" data-cargando>
                                                    <span class="boton-texto-contenido">${qr.activo ? 'Desactivar' : 'Activar'}</span>
                                                </button>
                                            </form>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</t:pagina>
