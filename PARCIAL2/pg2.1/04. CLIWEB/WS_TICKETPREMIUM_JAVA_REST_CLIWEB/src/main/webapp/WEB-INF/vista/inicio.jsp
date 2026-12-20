<%-- Bienvenida del usuario: portada, accesos directos y los próximos partidos. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://monster.edu.ec/ticketpremium" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<t:pagina titulo="Inicio" activo="inicio" navegacion="${true}">
<main class="contenido">
    <t:alerta texto="${mensaje}" error="${mensajeError}"/>
    <section class="heroe" style="background-image: url('${raiz}/img/fotoLogin.jpg')">
        <p class="sobretitulo texto-pastel">Copa Mundial FIFA 2026</p>
        <h1 class="titular-grande texto-blanco espacio-xs">Hola, <c:out value="${sesion.nombre}"/></h1>
        <p class="cuerpo-grande">Hay ${empty totalPartidos ? 0 : totalPartidos} partidos con boletos a la venta. Tu sesión está activa hasta las ${f:hora(sesion.expiraEn)}.</p>
        <div class="fila-botones">
            <a class="boton boton-primario boton-grande" href="${raiz}/partidos"><t:icono nombre="BALON"/>Comprar boletos</a>
            <a class="boton boton-secundario boton-grande" href="${raiz}/compras"><t:icono nombre="FACTURA"/>Mis compras</a>
        </div>
    </section>

    <section class="seccion">
        <p class="sobretitulo">¿Qué deseas hacer?</p>
        <div class="cuadricula ${sesion.admin ? '' : 'cuadricula-3'}">
            <t:tarjetaAccion href="${raiz}/partidos" titulo="Selección de partidos" descripcion="Partidos disponibles con su fecha y estadio." icono="BALON"/>
            <t:tarjetaAccion href="${raiz}/carrito" titulo="Carrito" descripcion="Tus asientos reservados y quién se sienta." icono="CARRITO" color="durazno"/>
            <t:tarjetaAccion href="${raiz}/compras" titulo="Mis compras" descripcion="Tus facturas, boletos y créditos." icono="FACTURA" color="lavanda"/>
            <t:tarjetaAccion href="${raiz}/mapa" titulo="Estadios y cómo llegar" descripcion="Mapa de los 16 estadios y la mejor ruta en auto." icono="MAPA"/>
            <t:tarjetaAccion href="${raiz}/conversion" titulo="Conversor de moneda" descripcion="El precio de tus boletos en tu moneda." icono="MONEDA" color="durazno"/>
            <t:tarjetaAccion href="${raiz}/compras/pagosqr" titulo="Mis pagos QR" descripcion="Pagos con código QR y sus comprobantes." icono="QR" color="lavanda"/>
            <t:tarjetaAccion href="${raiz}/compras/creditos" titulo="Mis créditos" descripcion="Tus cuotas con el banco: revisa y paga la siguiente." icono="TARJETA"/>
            <t:tarjetaAccion href="${raiz}/PagoQR" titulo="Escanear un QR" descripcion="Paga el código de una compra con la cámara o una foto." icono="CAMARA" color="durazno"/>
            <c:if test="${sesion.admin}">
                <t:tarjetaAccion href="${raiz}/admin" titulo="Administración" descripcion="Catálogo, clientes, ventas y reporte." icono="AJUSTES"/>
            </c:if>
        </div>
    </section>

    <c:if test="${not empty proximos}">
        <section class="seccion">
            <div class="fila-separada">
                <div><p class="sobretitulo">Próximos partidos</p><h2 class="titulo espacio-xxs">No te quedes sin tu lugar</h2></div>
                <a class="boton boton-texto" href="${raiz}/partidos">Ver todos <t:icono nombre="SIGUIENTE" tamano="18"/></a>
            </div>
            <div class="lista-partidos">
                <c:forEach items="${proximos}" var="p"><t:tarjetaPartido partido="${p}"/></c:forEach>
            </div>
        </section>
    </c:if>
</main>
</t:pagina>
