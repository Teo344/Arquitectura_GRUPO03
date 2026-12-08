<%--
    Comercios y códigos QR (RF-13) e imagen del QR (RF-14), solo del cajero. A la izquierda los comercios con sus QR;
    a la derecha la imagen del QR elegido, lista para que el cliente la escanee desde su celular.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Comercios y QR">
<t:barraSuperior titulo="Comercios y códigos QR" subtitulo="Genera, muestra y administra los QR de cobro" volver="${raiz}/menu"/>

<main class="contenido dos-columnas columnas-60">
    <div class="pila">
        <t:alerta texto="${mensaje}" error="${mensajeError}"/>
        <c:if test="${empty establecimientos and empty mensaje}">
            <t:estadoVacio icono="COMERCIO" titulo="Sin comercios" texto="No hay comercios registrados en el banco."/>
        </c:if>
        <div class="lista-tarjetas">
            <c:forEach items="${establecimientos}" var="est">
                <section class="tarjeta">
                    <div class="encabezado">
                        <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="COMERCIO" tamano="22"/></span>
                        <div class="crece">
                            <p class="sobretitulo">RUC <c:out value="${e:valorO(est.ruc)}"/></p>
                            <h2 class="titulo"><c:out value="${est.nombre}"/></h2>
                            <p class="leyenda secundario">Cobra en la cuenta <c:out value="${e:valorO(est.cuentaReceptora)} (${e:valorO(est.moneda)})"/></p>
                        </div>
                        <t:chipEstado estado="${est.estado}"/>
                    </div>
                    <dl class="ficha">
                        <t:filaDato etiqueta="Dirección" valor="${e:valorO(est.direccion)}"/>
                        <t:filaDato etiqueta="Teléfono" valor="${e:valorO(est.telefono)}"/>
                        <t:filaDato etiqueta="Correo" valor="${e:valorO(est.correo)}"/>
                    </dl>
                    <hr class="divisor">
                    <p class="sobretitulo espacio-m">Códigos QR (${est.codigos.size()})</p>
                    <c:if test="${empty est.codigos}">
                        <p class="cuerpo secundario espacio-xs">Este comercio todavía no tiene códigos QR.</p>
                    </c:if>
                    <ul class="lista-qr">
                        <c:forEach items="${est.codigos}" var="qr">
                            <li>
                                <span class="icono-caja icono-caja-36 ${qr.estado == 'ACTIVO' and not qr.expirado ? 'icono-caja-cian' : 'icono-caja-azul'}"><t:icono nombre="QR" tamano="18"/></span>
                                <span class="crece">
                                    <span class="cuerpo-grande-seminegrita">QR N.º ${qr.id}</span>
                                    <span class="leyenda secundario bloque">Vence <c:out value="${e:fecha(qr.fechaExpiracion)}"/></span>
                                </span>
                                <c:choose>
                                    <c:when test="${qr.expirado}"><t:chip texto="EXPIRADO" variante="advertencia" icono="ADVERTENCIA"/></c:when>
                                    <c:otherwise><t:chipEstado estado="${qr.estado}"/></c:otherwise>
                                </c:choose>
                                <a class="boton boton-secundario boton-pequeno" href="${raiz}/comercios?qr=${qr.id}">
                                    <t:icono nombre="VER" tamano="16"/>Ver QR
                                </a>
                                <form method="post" action="${raiz}/comercios/estado">
                                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                    <input type="hidden" name="idQr" value="${qr.id}">
                                    <input type="hidden" name="estado" value="${qr.estado == 'ACTIVO' ? 'INACTIVO' : 'ACTIVO'}">
                                    <button type="submit" class="boton boton-texto boton-pequeno" data-cargando>
                                        <span class="boton-texto-contenido">${qr.estado == 'ACTIVO' ? 'Desactivar' : 'Activar'}</span>
                                    </button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>
                    <form method="post" action="${raiz}/comercios/generar" class="espacio-m">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="idEstablecimiento" value="${est.id}">
                        <button type="submit" class="boton boton-primario" data-cargando>
                            <t:icono nombre="QR" tamano="18"/><span class="boton-texto-contenido">Generar nuevo QR</span>
                        </button>
                    </form>
                </section>
            </c:forEach>
        </div>
    </div>

    <div class="resultado pegajoso">
        <c:choose>
            <c:when test="${not empty imagenQR}">
                <section class="tarjeta">
                    <div class="encabezado">
                        <div class="crece">
                            <p class="sobretitulo">Código para cobrar</p>
                            <h2 class="titulo"><c:out value="${empty comercioElegido ? 'QR' : comercioElegido.nombre}"/></h2>
                        </div>
                        <c:if test="${not empty qrElegido}"><t:chipEstado estado="${qrElegido.expirado ? 'EXPIRADO' : qrElegido.estado}"/></c:if>
                    </div>
                    <img class="imagen-qr" src="data:image/png;base64,${imagenQR}" alt="Código QR de pago N.º ${qrElegido.id}">
                    <p class="cuerpo secundario centrado espacio-xs">El cliente lo escanea en "Pagar con QR".</p>
                    <c:if test="${not empty qrElegido}">
                        <hr class="divisor">
                        <dl class="ficha">
                            <t:filaDato etiqueta="QR" valor="N.º ${qrElegido.id}"/>
                            <t:filaDato etiqueta="Creado" valor="${e:fecha(qrElegido.fechaCreacion)}"/>
                            <t:filaDato etiqueta="Vence" valor="${e:fecha(qrElegido.fechaExpiracion)}"/>
                        </dl>
                        <p class="leyenda secundario espacio-m">Contenido (para pegarlo si no hay cámara):</p>
                        <p class="texto-codigo espacio-xxs"><c:out value="${qrElegido.contenido}"/></p>
                    </c:if>
                </section>
            </c:when>
            <c:otherwise>
                <t:estadoVacio icono="QR" titulo="Ningún QR elegido"
                               texto="Pulsa Ver QR en un código, o genera uno nuevo, para mostrar aquí la imagen que escanea el cliente."/>
            </c:otherwise>
        </c:choose>
    </div>
</main>
</t:pagina>
