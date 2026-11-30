<%--
    Escáner de pago (/pago-qr). Dueña: Persona C.
    Lee el QR con la cámara (html5-qrcode, js/pago-qr.js) o acepta el token escrito a mano; los dos abren /pago/qr?token=...
    La cámara solo funciona en https:// o en http://localhost.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Pagar con QR" estilos="/css/pagos.css"
          scripts="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js,/js/pago-qr.js">
<t:barraSuperior titulo="Pagar con QR" subtitulo="Escanea el código del comercio" volver="${raiz}/dashboard"/>

<main class="contenido" data-raiz="${raiz}">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>

    <div class="dos-columnas columnas-45 seccion-primera">
        <section class="tarjeta">
            <div class="encabezado">
                <span class="icono-caja icono-caja-44 icono-caja-cian"><t:icono nombre="ESCANEAR"/></span>
                <div class="crece">
                    <p class="sobretitulo">Cámara</p>
                    <h2 class="titulo">Escanear código</h2>
                </div>
            </div>
            <p class="cuerpo secundario espacio-xs">Apunta la cámara al código QR del comercio. También puedes elegir una foto del código.</p>
            <div id="lector" class="lector-qr espacio-m"></div>
            <p id="estado-lector" class="cuerpo secundario espacio-xs" role="status" aria-live="polite"></p>
        </section>

        <section class="tarjeta">
            <form class="pila" method="get" action="${raiz}/pago/qr" novalidate>
                <div class="encabezado">
                    <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="QR"/></span>
                    <div class="crece">
                        <p class="sobretitulo">Sin cámara</p>
                        <h2 class="titulo">Escribir el token</h2>
                    </div>
                </div>
                <p class="cuerpo secundario espacio-xs">El token aparece debajo del código QR del comercio.</p>
                <div class="espacio-l">
                    <t:campo nombre="token" etiqueta="Token del código QR" marcador="11111111-1111-4111-8111-111111111111"
                             ayuda="36 caracteres: letras, números y guiones."/>
                </div>
                <button type="submit" class="boton boton-primario espacio-l" data-cargando>
                    <span class="boton-texto-contenido">Continuar</span>
                </button>
            </form>
        </section>
    </div>
</main>
</t:pagina>
