<%--
    Pago con QR (RF-15 y RF-16), en tres pasos: 1) leer el QR con la cámara, desde una imagen o pegando su contenido;
    2) elegir la cuenta y el importe; 3) confirmar. Si la comunicación falla al pagar, el reintento usa la misma
    clave de idempotencia y el servidor no cobra dos veces.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="paso" value="${empty validado ? 1 : (empty pendiente ? 2 : 3)}"/>
<t:pagina titulo="Pagar con QR" lectorQR="${empty validado}">
<t:barraSuperior titulo="Pagar con QR" subtitulo="Paga en comercios desde tus cuentas" volver="${raiz}/menu"/>

<main class="contenido dos-columnas columnas-45">
    <div class="tarjeta pila">
        <ol class="flujo" aria-label="Pasos del pago">
            <li class="${paso == 1 ? 'actual' : 'hecho'}"><span class="flujo-numero">1</span>Leer el QR</li>
            <li class="${paso == 2 ? 'actual' : (paso > 2 ? 'hecho' : '')}"><span class="flujo-numero">2</span>Datos del pago</li>
            <li class="${paso == 3 ? 'actual' : ''}"><span class="flujo-numero">3</span>Confirmar</li>
        </ol>
        <hr class="divisor">

        <c:choose>
            <c:when test="${empty validado}">
                <h2 class="titulo espacio-m">Lee el código QR del comercio</h2>
                <p class="cuerpo secundario espacio-xxs">Apunta la cámara al código o elige una foto del QR. Se valida solo al leerlo.</p>
                <div id="lector" class="lector espacio-m"></div>
                <div class="fila-botones espacio-m">
                    <button type="button" class="boton boton-secundario" id="abrir-camara">
                        <t:icono nombre="CAMARA" tamano="18"/><span class="boton-texto-contenido">Abrir cámara</span>
                    </button>
                    <label class="boton boton-secundario" for="imagen-qr">
                        <t:icono nombre="QR" tamano="18"/><span class="boton-texto-contenido">Leer desde imagen</span>
                    </label>
                </div>
                <input type="file" id="imagen-qr" accept="image/*" class="visualmente-oculto">
                <p class="campo-ayuda" id="estado-lector"></p>
                <p class="separador espacio-l">o pega el código</p>
                <form method="post" action="${raiz}/pagos/validar" class="pila" id="formulario-qr" novalidate>
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <div class="espacio-m">
                        <t:campo nombre="contenido" etiqueta="Contenido del QR o token" valor="${contenido}"
                                 marcador="EUREKABANK|PAY|..." ayuda="Pegue el contenido del QR (EUREKABANK|PAY|...) o su token."/>
                    </div>
                    <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                        <t:icono nombre="EXITO" tamano="18"/><span class="boton-texto-contenido">Validar código</span>
                    </button>
                </form>
            </c:when>
            <c:otherwise>
                <h2 class="titulo espacio-m">¿Cuánto vas a pagar?</h2>
                <p class="cuerpo secundario espacio-xxs">Pagas a <strong><c:out value="${validado.establecimiento.nombre}"/></strong>
                    en <c:out value="${validado.establecimiento.moneda}"/>.</p>
                <form method="post" action="${raiz}/pagos/preparar" class="pila" novalidate>
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <div class="espacio-m">
                        <t:campoLista nombre="cuenta" etiqueta="Pagar desde la cuenta"
                                      ayuda="Debe ser de la misma moneda que el comercio (${validado.establecimiento.moneda})">
                            <c:forEach items="${cuentasPropias}" var="cta">
                                <option value="${cta.codigo}" ${cta.codigo == cuenta or (empty cuenta and cta.moneda == validado.establecimiento.moneda) ? 'selected' : ''}>
                                    <c:out value="${cta.codigo} · ${cta.moneda} · saldo ${e:importe(cta.saldo)}"/>
                                </option>
                            </c:forEach>
                        </t:campoLista>
                    </div>
                    <div class="espacio-m">
                        <t:campo nombre="importe" etiqueta="Importe (${validado.establecimiento.moneda})" marcador="25.50"
                                 valor="${importe}" modoEntrada="decimal" ayuda="Mayor que cero y con máximo dos decimales"
                                 enfocar="${empty pendiente}"/>
                    </div>
                    <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                        <t:icono nombre="QR" tamano="18"/><span class="boton-texto-contenido">Revisar y pagar</span>
                    </button>
                </form>
                <a class="boton boton-texto espacio-xs" href="${raiz}/pagos?cancelar=todo">Leer otro código QR</a>
            </c:otherwise>
        </c:choose>
        <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
    </div>

    <div class="resultado">
        <c:choose>
            <c:when test="${not empty validado}">
                <section class="tarjeta">
                    <div class="encabezado">
                        <span class="icono-caja icono-caja-44 icono-caja-exito"><t:icono nombre="EXITO" tamano="22"/></span>
                        <div class="crece">
                            <p class="sobretitulo texto-exito">Código válido</p>
                            <h2 class="titulo"><c:out value="${validado.establecimiento.nombre}"/></h2>
                        </div>
                    </div>
                    <hr class="divisor">
                    <dl class="ficha">
                        <t:filaDato etiqueta="RUC" valor="${e:valorO(validado.establecimiento.ruc)}"/>
                        <t:filaDato etiqueta="Dirección" valor="${e:valorO(validado.establecimiento.direccion)}"/>
                        <t:filaDato etiqueta="Cuenta del comercio" valor="${e:valorO(validado.establecimiento.cuentaReceptora)}"/>
                        <t:filaDato etiqueta="Moneda" valor="${e:valorO(validado.establecimiento.moneda)}"/>
                        <t:filaDato etiqueta="QR válido hasta" valor="${e:fecha(validado.qr.fechaExpiracion)}"/>
                    </dl>
                </section>
            </c:when>
            <c:otherwise>
                <section class="tarjeta">
                    <p class="sobretitulo">Cómo funciona</p>
                    <h2 class="titulo espacio-xxs">Pagar con QR es fácil</h2>
                    <ol class="pasos">
                        <li class="cuerpo">Lee el código QR que te muestra el comercio.</li>
                        <li class="cuerpo">Elige tu cuenta y escribe el importe.</li>
                        <li class="cuerpo">Revisa y confirma: recibes tu comprobante al instante.</li>
                    </ol>
                    <div class="fila-chips">
                        <a class="boton boton-texto boton-pequeno" href="${raiz}/pagos/historial"><t:icono nombre="HISTORIAL" tamano="16"/>Mis pagos</a>
                        <a class="boton boton-texto boton-pequeno" href="${raiz}/pagos/comprobante"><t:icono nombre="MOVIMIENTOS" tamano="16"/>Buscar comprobante</a>
                    </div>
                </section>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<c:if test="${not empty pendiente}">
    <t:confirmacion titulo="Confirmar pago con QR" filas="${e:resumenPago(pendiente)}" textoConfirmar="Pagar"
                    accion="${raiz}/pagos/registrar" cancelar="${raiz}/pagos?cancelar=1"/>
</c:if>
</t:pagina>
