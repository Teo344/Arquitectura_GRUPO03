<%--
    Agencias (RF-11) y ruta hasta una agencia (RF-12). El mapa (Leaflet + OpenStreetMap) solo dibuja lo que
    devuelve el servidor: las agencias y la línea de cada ruta. El origen sale del GPS del navegador, de un clic
    en el mapa, de un punto conocido de Quito o se escribe a mano.
--%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Agencias" mapa="${true}">
<t:barraSuperior titulo="Agencias y ruta" subtitulo="Encuentra una agencia y cómo llegar" volver="${raiz}/menu"/>

<main class="contenido dos-columnas columnas-42">
    <form class="tarjeta pila" method="get" action="${raiz}/agencias" id="formulario-ruta">
        <p class="sobretitulo">Cómo llegar</p>
        <h2 class="titulo espacio-xxs">Calcular la ruta</h2>
        <div class="espacio-m">
            <t:campoLista nombre="agencia" etiqueta="1. Agencia de destino" ayuda="También puedes tocar una agencia en el mapa">
                <option value="">Elige una agencia</option>
                <c:forEach items="${agencias}" var="a">
                    <option value="${a.codigo}" ${a.codigo == agencia ? 'selected' : ''}><c:out value="${a.nombre} (${a.codigo})"/></option>
                </c:forEach>
            </t:campoLista>
        </div>
        <p class="etiqueta-grupo espacio-m">2. ¿Desde dónde sales?</p>
        <button type="button" class="boton boton-secundario espacio-xs" id="usar-ubicacion">
            <t:icono nombre="UBICACION" tamano="18"/><span class="boton-texto-contenido">Usar mi ubicación actual</span>
        </button>
        <p class="campo-ayuda" id="estado-ubicacion">O haz clic en el mapa, elige un punto conocido o escribe las coordenadas.</p>
        <div class="espacio-m">
            <t:campoLista nombre="punto" etiqueta="Punto conocido de Quito">
                <option value="">Ninguno (uso las coordenadas)</option>
                <c:forEach items="${puntos}" var="p" varStatus="i">
                    <option value="${i.index}" data-lat="${p[1]}" data-lon="${p[2]}"><c:out value="${p[0]}"/></option>
                </c:forEach>
            </t:campoLista>
        </div>
        <div class="fila-campos espacio-m">
            <t:campo nombre="lat" etiqueta="Latitud" marcador="-0.1807" valor="${latitud}" modoEntrada="decimal"/>
            <t:campo nombre="lon" etiqueta="Longitud" marcador="-78.4844" valor="${longitud}" modoEntrada="decimal"/>
        </div>
        <button type="submit" class="boton boton-primario espacio-l" data-cargando>
            <t:icono nombre="AGENCIA" tamano="18"/><span class="boton-texto-contenido">Calcular ruta</span>
        </button>
        <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>
    </form>

    <div class="resultado pila">
        <div class="mapa" id="mapa" role="region" aria-label="Mapa de agencias"></div>
        <script type="application/json" id="datos-mapa">${e:datosMapa(agencias, ruta, alternativa)}</script>

        <c:choose>
            <c:when test="${not empty ruta}">
                <c:set var="elegida" value="${ruta.alternativas[alternativa]}"/>
                <section class="tarjeta espacio-m">
                    <div class="encabezado">
                        <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="AGENCIA" tamano="22"/></span>
                        <div class="crece">
                            <p class="sobretitulo">Ruta hasta</p>
                            <h2 class="titulo"><c:out value="${e:valorO(ruta.agencia.nombre)}"/></h2>
                            <p class="leyenda secundario"><c:out value="${e:valorO(ruta.agencia.direccion)}"/></p>
                        </div>
                    </div>
                    <c:if test="${ruta.alternativas.size() > 1}">
                        <nav class="selector espacio-m" aria-label="Rutas posibles">
                            <c:forEach items="${ruta.alternativas}" var="alt" varStatus="i">
                                <c:url var="enlace" value="/agencias">
                                    <c:param name="agencia" value="${agencia}"/>
                                    <c:param name="lat" value="${latitud}"/>
                                    <c:param name="lon" value="${longitud}"/>
                                    <c:param name="alternativa" value="${i.index}"/>
                                </c:url>
                                <t:segmento href="${enlace}" elegido="${i.index == alternativa}"
                                            texto="Ruta ${i.index + 1}${i.index == ruta.indiceMasRapida ? ' · más rápida' : ''}${i.index == ruta.indiceMasCorta ? ' · más corta' : ''}"/>
                            </c:forEach>
                        </nav>
                    </c:if>
                    <div class="resumen-totales">
                        <div class="tarjeta"><p class="cuerpo secundario">Distancia</p><p class="cifra"><c:out value="${e:distancia(elegida.distanciaMetros)}"/></p></div>
                        <div class="tarjeta"><p class="cuerpo secundario">Tiempo en auto</p><p class="cifra"><c:out value="${e:duracion(elegida.duracionSegundos)}"/></p></div>
                    </div>
                    <div class="fila-chips">
                        <c:if test="${alternativa == ruta.indiceMasRapida}"><t:chip texto="Más rápida" variante="exito" icono="EXITO"/></c:if>
                        <c:if test="${alternativa == ruta.indiceMasCorta}"><t:chip texto="Más corta" variante="cian" icono="INFO"/></c:if>
                        <t:chip texto="Calculada con ${e:valorO(ruta.proveedor)}" variante="azul"/>
                    </div>
                    <c:if test="${not empty elegida.pasos}">
                        <hr class="divisor">
                        <p class="sobretitulo espacio-m">Indicaciones</p>
                        <ol class="pasos">
                            <c:forEach items="${elegida.pasos}" var="paso">
                                <li class="cuerpo"><c:out value="${paso.instruccion}"/> <span class="secundario">· <c:out value="${e:distancia(paso.distanciaMetros)}"/></span></li>
                            </c:forEach>
                        </ol>
                    </c:if>
                </section>
            </c:when>
            <c:otherwise>
                <section class="espacio-l">
                    <p class="sobretitulo">Agencias activas</p>
                    <h3 class="titulo espacio-xxs">${agencias.size()} agencias</h3>
                    <div class="lista-tarjetas">
                        <c:forEach items="${agencias}" var="a">
                            <section class="tarjeta">
                                <div class="encabezado">
                                    <span class="icono-caja icono-caja-44 icono-caja-azul"><t:icono nombre="AGENCIA" tamano="22"/></span>
                                    <div class="crece">
                                        <p class="sobretitulo"><c:out value="${a.codigo} · ${e:valorO(a.ciudad)}"/></p>
                                        <h4 class="titulo"><c:out value="${a.nombre}"/></h4>
                                    </div>
                                    <button type="button" class="boton boton-secundario boton-pequeno" data-elegir-agencia="${a.codigo}">Ir aquí</button>
                                </div>
                                <dl class="ficha">
                                    <t:filaDato etiqueta="Dirección" valor="${e:valorO(a.direccion)}"/>
                                    <t:filaDato etiqueta="Horario" valor="${e:valorO(a.horario)}"/>
                                    <t:filaDato etiqueta="Teléfono" valor="${e:valorO(a.telefono)}"/>
                                    <t:filaDato etiqueta="Correo" valor="${e:valorO(a.correo)}"/>
                                    <t:filaDato etiqueta="Servicios" valor="${e:valorO(a.servicios)}"/>
                                </dl>
                            </section>
                        </c:forEach>
                    </div>
                </section>
            </c:otherwise>
        </c:choose>
    </div>
</main>
</t:pagina>
