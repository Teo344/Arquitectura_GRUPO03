<%-- Mashup del mapa: los estadios del Mundial en OpenStreetMap y la mejor ruta en auto hasta uno (OSRM, la calcula el servidor). --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Estadios y cómo llegar" activo="mapa" navegacion="${true}" mapa="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Estadios del Mundial</p>
            <h1 class="titular-mediano">¿Cómo llego al estadio?</h1>
            <p class="cuerpo secundario espacio-xxs">Elige el estadio y desde dónde sales; te damos la ruta más rápida, la más corta y las indicaciones.</p>
        </div>
    </div>

    <div class="dos-columnas columnas-mapa espacio-m">
        <form class="tarjeta pila" method="get" action="${raiz}/mapa" id="formulario-ruta">
            <input type="hidden" name="calcular" value="1">
            <h2 class="subtitulo">Calcular la ruta</h2>
            <div class="espacio-m">
                <t:campoLista nombre="estadio" etiqueta="1. Estadio de destino" ayuda="También puedes tocar un estadio en el mapa">
                    <option value="">Elige un estadio</option>
                    <c:forEach items="${estadios}" var="e">
                        <option value="${e.codigo}" ${e.codigo == estadio ? 'selected' : ''}><c:out value="${e.nombre} · ${e.ciudad}"/></option>
                    </c:forEach>
                </t:campoLista>
            </div>
            <p class="etiqueta-grupo espacio-m">2. ¿Desde dónde sales?</p>
            <div class="fila-botones espacio-xs">
                <button type="button" class="boton boton-secundario" id="usar-ubicacion"><t:icono nombre="UBICACION" tamano="18"/>Mi ubicación</button>
                <button type="button" class="boton boton-secundario" id="usar-aeropuerto"><t:icono nombre="RUTA" tamano="18"/>Aeropuerto de la ciudad</button>
            </div>
            <p class="campo-ayuda" id="estado-ubicacion">O haz clic en el mapa, o escribe las coordenadas.</p>
            <div class="fila-campos espacio-s">
                <t:campo nombre="lat" etiqueta="Latitud" marcador="19.436100" valor="${latitud}"/>
                <t:campo nombre="lon" etiqueta="Longitud" marcador="-99.071900" valor="${longitud}"/>
            </div>
            <button type="submit" class="boton boton-primario boton-grande espacio-l" data-cargando><t:icono nombre="RUTA"/>Calcular ruta</button>
            <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
        </form>

        <div class="pila">
            <div class="mapa" id="mapa" role="region" aria-label="Mapa de estadios"></div>
            <script type="application/json" id="datos-mapa">${f:datosMapa(estadios, ruta, alternativa)}</script>

            <c:choose>
                <c:when test="${not empty ruta}">
                    <c:set var="elegida" value="${ruta.alternativas[alternativa]}"/>
                    <section class="tarjeta espacio-m">
                        <div class="encabezado">
                            <span class="icono-caja icono-caja-48 icono-caja-verde"><t:icono nombre="ESTADIO" tamano="24"/></span>
                            <div><p class="sobretitulo">Ruta hasta</p><h2 class="subtitulo"><c:out value="${ruta.estadio.nombre}"/></h2>
                                <p class="leyenda secundario"><c:out value="${ruta.estadio.ciudad} · ${ruta.estadio.pais}"/></p></div>
                        </div>
                        <c:if test="${ruta.alternativas.size() > 1}">
                            <nav class="selector espacio-m" aria-label="Rutas posibles">
                                <c:forEach items="${ruta.alternativas}" var="alt" varStatus="i">
                                    <c:url var="enlace" value="/mapa">
                                        <c:param name="calcular" value="1"/>
                                        <c:param name="estadio" value="${estadio}"/>
                                        <c:param name="lat" value="${latitud}"/>
                                        <c:param name="lon" value="${longitud}"/>
                                        <c:param name="alternativa" value="${i.index}"/>
                                    </c:url>
                                    <t:segmento href="${enlace}" elegido="${i.index == alternativa}"
                                                texto="Ruta ${i.index + 1}${i.index == ruta.indiceMasRapida ? ' · más rápida' : ''}${i.index == ruta.indiceMasCorta ? ' · más corta' : ''}"/>
                                </c:forEach>
                            </nav>
                        </c:if>
                        <div class="resumen-totales espacio-m">
                            <div class="tarjeta"><p class="cuerpo secundario">Distancia</p><p class="cifra">${f:distancia(elegida.distanciaMetros)}</p></div>
                            <div class="tarjeta"><p class="cuerpo secundario">Tiempo en auto</p><p class="cifra">${f:duracion(elegida.duracionSegundos)}</p></div>
                        </div>
                        <div class="fila-chips espacio-s">
                            <c:if test="${alternativa == ruta.indiceMasRapida}"><t:chip texto="Más rápida" variante="verde" icono="EXITO"/></c:if>
                            <c:if test="${alternativa == ruta.indiceMasCorta}"><t:chip texto="Más corta" variante="lavanda" icono="INFO"/></c:if>
                            <t:chip texto="Calculada con ${ruta.proveedor}" variante="suave"/>
                        </div>
                        <c:if test="${not empty elegida.pasos}">
                            <h3 class="subtitulo espacio-m">Indicaciones</h3>
                            <ol class="pasos-ruta">
                                <c:forEach items="${elegida.pasos}" var="paso">
                                    <li class="cuerpo"><c:out value="${paso.instruccion}"/> <span class="secundario">· ${f:distancia(paso.distanciaMetros)}</span></li>
                                </c:forEach>
                            </ol>
                        </c:if>
                    </section>
                </c:when>
                <c:otherwise>
                    <section class="espacio-l">
                        <p class="sobretitulo">${estadios.size()} estadios en 3 países</p>
                        <div class="lista-tarjetas">
                            <c:forEach items="${estadios}" var="e">
                                <div class="tarjeta">
                                    <div class="encabezado">
                                        <span class="icono-caja icono-caja-48 icono-caja-verde"><t:icono nombre="ESTADIO" tamano="22"/></span>
                                        <div class="crece"><p class="sobretitulo"><c:out value="${e.ciudad}"/></p><p class="cuerpo-grande-negrita"><c:out value="${e.nombre}"/></p>
                                            <p class="leyenda secundario">Capacidad ${e.capacidad} · <c:out value="${e.pais}"/></p></div>
                                    </div>
                                    <button type="button" class="boton boton-secundario espacio-s" data-elegir-estadio="${e.codigo}"><t:icono nombre="RUTA" tamano="18"/>Cómo llegar</button>
                                </div>
                            </c:forEach>
                        </div>
                    </section>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</main>
</t:pagina>
