<%--
    Localizador de agencias (/agencias). Dueña: Persona B.
    Mashup: agencias de MySQL (/api/agencias) + mapa Leaflet/OpenStreetMap + geolocalización
    del navegador + rutas OSRM. Toda la interacción está en js/mapa.js.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Agencias cercanas"
          estilos="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css,/css/agencias.css"
          scripts="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js,/js/mapa.js">
<t:barraSuperior titulo="Agencias cercanas" subtitulo="Quito · mapa y rutas" volver="${raiz}/dashboard"/>

<main class="contenido" data-raiz="${raiz}">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>
    <div id="avisos" class="agencias-avisos" aria-live="polite"></div>
    <noscript>
        <t:alerta texto="El mapa necesita JavaScript. Actívalo en tu navegador para ver las agencias y las rutas." error="${true}"/>
    </noscript>

    <div class="agencias-cuerpo">
        <section class="tarjeta agencias-mapa-caja" aria-label="Mapa de agencias">
            <div id="mapa" class="agencias-mapa"></div>
        </section>

        <aside class="agencias-panel">
            <section class="tarjeta">
                <p class="sobretitulo">Paso 1</p>
                <h2 class="titulo espacio-xxs">Tu ubicación</h2>
                <button type="button" id="usarUbicacion" class="boton boton-primario espacio-m">
                    <t:icono nombre="MAPA" tamano="20"/><span class="boton-texto-contenido">Usar mi ubicación</span>
                </button>
                <form id="formUbicacion" class="espacio-m" novalidate>
                    <div class="campo">
                        <label for="ubicacionManual">O escríbela</label>
                        <div class="campo-caja">
                            <input id="ubicacionManual" name="ubicacionManual" type="text" autocomplete="off"
                                   placeholder="Av. Amazonas y Colón, o -0.20, -78.49"
                                   aria-describedby="ubicacionAyuda">
                            <button type="submit" class="boton boton-texto agencias-boton-buscar">Ubicar</button>
                        </div>
                        <p class="campo-ayuda" id="ubicacionAyuda">También puedes tocar el mapa para marcar tu punto.</p>
                    </div>
                </form>
                <p id="estadoUbicacion" class="cuerpo secundario espacio-s" role="status">Aún no hay una ubicación.</p>
                <p class="leyenda secundario espacio-xs">Tu ubicación no se envía a EurekaBank ni se guarda. Solo se usa en el navegador y se comparte con el servicio de rutas OSRM al calcular el recorrido.</p>
            </section>

            <section class="tarjeta">
                <p class="sobretitulo">Paso 2</p>
                <h2 class="titulo espacio-xxs">Agencia</h2>
                <p id="estadoAgencias" class="cuerpo secundario espacio-xs" role="status">Cargando agencias…</p>
                <ul id="listaAgencias" class="agencias-lista"></ul>
                <div id="detalleAgencia" class="agencias-detalle" hidden>
                    <h3 id="detalleNombre" class="cuerpo-grande-negrita"></h3>
                    <dl class="ficha">
                        <div class="fila-dato"><dt class="cuerpo secundario">Dirección</dt><dd id="detalleDireccion" class="cuerpo-grande-seminegrita"></dd></div>
                        <div class="fila-dato"><dt class="cuerpo secundario">Teléfono</dt><dd id="detalleTelefono" class="cuerpo-grande-seminegrita"></dd></div>
                        <div class="fila-dato"><dt class="cuerpo secundario">Correo</dt><dd id="detalleCorreo" class="cuerpo-grande-seminegrita"></dd></div>
                        <div class="fila-dato"><dt class="cuerpo secundario">Horario</dt><dd id="detalleHorario" class="cuerpo-grande-seminegrita"></dd></div>
                        <div class="fila-dato"><dt class="cuerpo secundario">Servicios</dt><dd id="detalleServicios" class="cuerpo-grande-seminegrita"></dd></div>
                    </dl>
                </div>
            </section>

            <section class="tarjeta">
                <p class="sobretitulo">Paso 3</p>
                <h2 class="titulo espacio-xxs">Ruta</h2>
                <div class="selector espacio-m" role="group" aria-label="Criterio para elegir la ruta">
                    <button type="button" class="segmento elegido" data-criterio="rapida" aria-pressed="true">
                        <t:icono nombre="HISTORIAL" tamano="18"/>Más rápida
                    </button>
                    <button type="button" class="segmento" data-criterio="corta" aria-pressed="false">
                        <t:icono nombre="RUTA" tamano="18"/>Más corta
                    </button>
                </div>
                <button type="button" id="calcularRuta" class="boton boton-primario espacio-m" disabled>
                    <t:icono nombre="RUTA" tamano="20"/><span class="boton-texto-contenido">Calcular rutas</span>
                </button>
                <p id="estadoRutas" class="cuerpo secundario espacio-s" role="status">Elige tu ubicación y una agencia.</p>
                <ul id="listaRutas" class="agencias-rutas"></ul>
                <div id="instrucciones" class="agencias-instrucciones" hidden>
                    <h3 class="cuerpo-grande-negrita">Instrucciones del recorrido</h3>
                    <ol id="listaInstrucciones"></ol>
                </div>
            </section>
        </aside>
    </div>
</main>
</t:pagina>
