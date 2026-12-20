<%-- Administración: CRUD de partidos, estadios, localidades, países y clientes. Lista a la izquierda y formulario a la derecha. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="v" value="${valores}"/>
<c:set var="titulos" value="${{'partidos':'Partidos','estadios':'Estadios','localidades':'Localidades','paises':'Países','clientes':'Clientes'}}"/>
<c:url var="nuevo" value="/admin"><c:param name="seccion" value="${seccion}"/><c:param name="nuevo" value="1"/><c:if test="${not empty estadio}"><c:param name="estadio" value="${estadio}"/></c:if></c:url>
<c:url var="cerrar" value="/admin"><c:param name="seccion" value="${seccion}"/><c:if test="${not empty estadio}"><c:param name="estadio" value="${estadio}"/></c:if></c:url>
<t:pagina titulo="Administración" activo="admin" navegacion="${true}">
<main class="contenido">
    <div class="cabecera">
        <div>
            <p class="sobretitulo">Administración</p>
            <h1 class="titular-mediano">${titulos[seccion]}</h1>
        </div>
        <a class="boton boton-primario" href="${nuevo}"><t:icono nombre="AGREGAR"/>Nuevo</a>
    </div>
    <t:menuAdmin actual="${seccion}"/>
    <div class="espacio-m"><t:alerta texto="${mensaje}" error="${mensajeError}"/></div>

    <div class="dos-columnas ${formAbierto ? 'columnas-admin' : ''} espacio-m">
        <section>
            <c:if test="${seccion == 'localidades'}">
                <form method="get" action="${raiz}/admin" class="fila">
                    <input type="hidden" name="seccion" value="localidades">
                    <div class="crece"><t:campoLista nombre="estadio" etiqueta="Estadio" enviar="${true}">
                        <option value="">Todos los estadios</option>
                        <c:forEach items="${estadios}" var="e"><option value="${e.codigo}" ${e.codigo == estadio ? 'selected' : ''}><c:out value="${e.nombre}"/></option></c:forEach>
                    </t:campoLista></div>
                    <noscript><button type="submit" class="boton boton-secundario">Filtrar</button></noscript>
                </form>
            </c:if>
            <div class="tabla-caja">
                <table class="tabla">
                    <c:choose>
                        <c:when test="${seccion == 'partidos'}">
                            <thead><tr><th>Código</th><th>Partido</th><th>Fecha</th><th>Estadio</th><th></th></tr></thead>
                            <tbody><c:forEach items="${partidos}" var="p">
                                <tr class="${p.codigo == v.codigo ? 'seleccionada' : ''}"><td>${p.codigo}</td><td><strong><c:out value="${p.nombre}"/></strong></td><td>${f:fecha(p.fecha)}</td><td><c:out value="${p.estadio}"/></td>
                                    <td><t:accionesFila seccion="partidos" codigo="${p.codigo}"/></td></tr>
                            </c:forEach></tbody>
                        </c:when>
                        <c:when test="${seccion == 'estadios'}">
                            <thead><tr><th>Código</th><th>Nombre</th><th>Ciudad</th><th>País</th><th class="derecha">Capacidad</th><th></th></tr></thead>
                            <tbody><c:forEach items="${estadios}" var="e">
                                <tr class="${e.codigo == v.codigo ? 'seleccionada' : ''}"><td>${e.codigo}</td><td><strong><c:out value="${e.nombre}"/></strong></td><td><c:out value="${e.ciudad}"/></td><td><c:out value="${e.pais}"/></td><td class="derecha numero">${e.capacidad}</td>
                                    <td><t:accionesFila seccion="estadios" codigo="${e.codigo}"/></td></tr>
                            </c:forEach></tbody>
                        </c:when>
                        <c:when test="${seccion == 'localidades'}">
                            <thead><tr><th>Código</th><th>Descripción</th><th>Estadio</th><th class="derecha">Capacidad</th><th class="derecha">Precio base</th><th></th></tr></thead>
                            <tbody><c:forEach items="${localidades}" var="l">
                                <tr class="${l.codigo == v.codigo ? 'seleccionada' : ''}"><td>${l.codigo}</td><td><strong><c:out value="${l.descripcion}"/></strong></td><td>${l.codEstadio}</td><td class="derecha numero">${l.capacidad}</td><td class="derecha numero">${f:importe(l.precio)}</td>
                                    <td><t:accionesFila seccion="localidades" codigo="${l.codigo}" filtro="${estadio}"/></td></tr>
                            </c:forEach></tbody>
                        </c:when>
                        <c:when test="${seccion == 'paises'}">
                            <thead><tr><th>Código</th><th>Nombre</th><th>Continente</th><th></th></tr></thead>
                            <tbody><c:forEach items="${paises}" var="p">
                                <tr class="${p.codigo == v.codigo ? 'seleccionada' : ''}"><td>${p.codigo}</td><td><strong><c:out value="${p.nombre}"/></strong></td><td><c:out value="${p.continente}"/></td>
                                    <td><t:accionesFila seccion="paises" codigo="${p.codigo}"/></td></tr>
                            </c:forEach></tbody>
                        </c:when>
                        <c:otherwise>
                            <thead><tr><th>Cédula</th><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th></th></tr></thead>
                            <tbody><c:forEach items="${clientes}" var="cl">
                                <tr class="${cl.cedula == v.cedula ? 'seleccionada' : ''}"><td>${cl.cedula}</td><td><strong><c:out value="${cl.nombreCompleto}"/></strong></td><td><c:out value="${cl.email}"/></td>
                                    <td><t:chip texto="${cl.rol}" variante="${cl.rol == 'ADMIN' ? 'lavanda' : 'suave'}"/></td>
                                    <td><t:chip texto="${cl.estado}" variante="${cl.estado == 'ACTIVO' ? 'verde' : 'gris'}"/></td>
                                    <td><t:accionesFila seccion="clientes" codigo="${cl.cedula}"/></td></tr>
                            </c:forEach></tbody>
                        </c:otherwise>
                    </c:choose>
                </table>
            </div>
        </section>

        <c:if test="${formAbierto}">
            <aside class="tarjeta pegajoso">
                <div class="fila-separada">
                    <h2 class="subtitulo">${formNuevo ? 'Nuevo registro' : 'Editar registro'}</h2>
                    <a class="boton-icono" href="${cerrar}" title="Cerrar" aria-label="Cerrar"><t:icono nombre="SALIR"/></a>
                </div>
                <form method="post" action="${raiz}/admin" class="formulario espacio-m">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="seccion" value="${seccion}">
                    <input type="hidden" name="accion" value="guardar">
                    <input type="hidden" name="nuevo" value="${formNuevo}">
                    <input type="hidden" name="filtroEstadio" value="${estadio}">
                    <c:choose>
                        <c:when test="${seccion == 'partidos'}">
                            <t:campo nombre="codigo" etiqueta="Código" valor="${v.codigo}" marcador="Ej. PAR-001" soloLectura="${not formNuevo}" enfocar="${formNuevo}"/>
                            <t:campo nombre="equipoLocal" etiqueta="Equipo local" valor="${v.equipoLocal}"/>
                            <t:campo nombre="equipoVisita" etiqueta="Equipo visitante" valor="${v.equipoVisita}"/>
                            <t:campo nombre="fecha" etiqueta="Fecha y hora" tipo="datetime-local" valor="${v.fecha}"/>
                            <t:campoLista nombre="codEstadio" etiqueta="Estadio">
                                <c:forEach items="${estadios}" var="e"><option value="${e.codigo}" ${e.codigo == v.codEstadio ? 'selected' : ''}><c:out value="${e.nombre}"/></option></c:forEach>
                            </t:campoLista>
                            <c:if test="${formNuevo}"><p class="campo-ayuda">Al crear el partido se generan los asientos de todas las localidades del estadio.</p></c:if>
                        </c:when>
                        <c:when test="${seccion == 'estadios'}">
                            <t:campo nombre="codigo" etiqueta="Código" valor="${v.codigo}" soloLectura="${not formNuevo}" enfocar="${formNuevo}"/>
                            <t:campo nombre="nombre" etiqueta="Nombre" valor="${v.nombre}"/>
                            <t:campo nombre="ciudad" etiqueta="Ciudad" valor="${v.ciudad}"/>
                            <t:campo nombre="capacidad" etiqueta="Capacidad" tipo="number" valor="${v.capacidad}"/>
                            <t:campoLista nombre="codPais" etiqueta="País">
                                <c:forEach items="${paises}" var="p"><option value="${p.codigo}" ${p.codigo == v.codPais ? 'selected' : ''}><c:out value="${p.nombre}"/></option></c:forEach>
                            </t:campoLista>
                            <div class="fila-campos">
                                <t:campo nombre="latitud" etiqueta="Latitud" valor="${v.latitud}" marcador="19.302900"/>
                                <t:campo nombre="longitud" etiqueta="Longitud" valor="${v.longitud}" marcador="-99.150500"/>
                            </div>
                            <p class="campo-ayuda">Ubicación para el mapa de estadios (opcional).</p>
                        </c:when>
                        <c:when test="${seccion == 'localidades'}">
                            <t:campo nombre="codigo" etiqueta="Código" valor="${v.codigo}" marcador="Ej. L-001-3" ayuda="El último número ubica la localidad en el plano: 1 palco norte, 2 palco sur, 3 tribuna, 4 general norte, 5 general sur." soloLectura="${not formNuevo}" enfocar="${formNuevo}"/>
                            <t:campoLista nombre="codEstadio" etiqueta="Estadio">
                                <c:forEach items="${estadios}" var="e"><option value="${e.codigo}" ${e.codigo == (empty v.codEstadio ? estadio : v.codEstadio) ? 'selected' : ''}><c:out value="${e.nombre}"/></option></c:forEach>
                            </t:campoLista>
                            <t:campo nombre="descripcion" etiqueta="Descripción" valor="${v.descripcion}"/>
                            <div class="fila-campos">
                                <t:campo nombre="capacidad" etiqueta="Capacidad" tipo="number" valor="${v.capacidad}"/>
                                <t:campo nombre="precio" etiqueta="Precio base" tipo="number" valor="${v.precio}"/>
                            </div>
                        </c:when>
                        <c:when test="${seccion == 'paises'}">
                            <t:campo nombre="codigo" etiqueta="Código" valor="${v.codigo}" marcador="Ej. ECU" soloLectura="${not formNuevo}" enfocar="${formNuevo}"/>
                            <t:campo nombre="nombre" etiqueta="Nombre" valor="${v.nombre}"/>
                            <t:campo nombre="continente" etiqueta="Continente" valor="${v.continente}"/>
                        </c:when>
                        <c:otherwise>
                            <t:campo nombre="cedula" etiqueta="Cédula" valor="${v.cedula}" soloLectura="${not formNuevo}" enfocar="${formNuevo}"/>
                            <div class="fila-campos">
                                <t:campo nombre="nombre" etiqueta="Nombre" valor="${v.nombre}"/>
                                <t:campo nombre="apellido" etiqueta="Apellido" valor="${v.apellido}"/>
                            </div>
                            <div class="fila-campos">
                                <t:campo nombre="fechaNacimiento" etiqueta="Fecha de nacimiento" tipo="date" valor="${v.fechaNacimiento}"/>
                                <t:campoGenero valor="${v.genero}"/>
                            </div>
                            <t:campo nombre="telefono" etiqueta="Teléfono" valor="${v.telefono}"/>
                            <t:campo nombre="email" etiqueta="Correo" tipo="email" valor="${v.email}"/>
                            <div class="fila-campos">
                                <t:campoLista nombre="rol" etiqueta="Rol">
                                    <option value="CLIENTE" ${v.rol != 'ADMIN' ? 'selected' : ''}>Cliente</option>
                                    <option value="ADMIN" ${v.rol == 'ADMIN' ? 'selected' : ''}>Administrador</option>
                                </t:campoLista>
                                <t:campoLista nombre="estado" etiqueta="Estado">
                                    <option value="ACTIVO" ${v.estado != 'INACTIVO' ? 'selected' : ''}>Activo</option>
                                    <option value="INACTIVO" ${v.estado == 'INACTIVO' ? 'selected' : ''}>Inactivo</option>
                                </t:campoLista>
                            </div>
                            <t:campo nombre="clave" etiqueta="Contraseña" tipo="password" autocompletar="new-password"
                                     ayuda="${formNuevo ? 'Obligatoria para un cliente nuevo.' : 'Déjala vacía para no cambiarla.'}"/>
                        </c:otherwise>
                    </c:choose>
                    <button type="submit" class="boton boton-primario boton-ancho" data-cargando><t:icono nombre="EXITO"/>${formNuevo ? 'Crear' : 'Guardar cambios'}</button>
                </form>
            </aside>
        </c:if>
    </div>
</main>
</t:pagina>
