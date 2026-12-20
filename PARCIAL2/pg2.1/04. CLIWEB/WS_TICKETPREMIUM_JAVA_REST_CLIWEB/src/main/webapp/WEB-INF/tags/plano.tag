<%--
    Plantilla del estadio: la cancha al centro y las localidades alrededor (generales en los extremos,
    palcos junto a la cancha y la tribuna al costado). Una localidad con otro código FIFA va debajo.
--%>
<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" %>
<%@ attribute name="plano" required="true" type="ec.edu.monster.modelo.PlanoModelo" %>
<%@ attribute name="precios" type="java.util.Map" %>
<%@ attribute name="admin" type="java.lang.Boolean" %>
<%@ attribute name="elegido" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="estadio">
    <div class="estadio-grilla">
        <div class="zona-norte"><t:sector sector="${plano.sector('GENERAL_NORTE')}" precios="${precios}" admin="${admin}" elegido="${elegido}"/></div>
        <div class="zona-palconorte"><t:sector sector="${plano.sector('PALCO_NORTE')}" precios="${precios}" admin="${admin}" elegido="${elegido}"/></div>
        <div class="zona-cancha">
            <div class="cancha"><span class="cancha-area izquierda"></span><span class="cancha-area derecha"></span><span class="cancha-texto">CANCHA</span></div>
        </div>
        <div class="zona-tribuna"><t:sector sector="${plano.sector('TRIBUNA')}" precios="${precios}" admin="${admin}" elegido="${elegido}"/></div>
        <div class="zona-palcosur"><t:sector sector="${plano.sector('PALCO_SUR')}" precios="${precios}" admin="${admin}" elegido="${elegido}"/></div>
        <div class="zona-sur"><t:sector sector="${plano.sector('GENERAL_SUR')}" precios="${precios}" admin="${admin}" elegido="${elegido}"/></div>
        <div class="zona-otros">
            <c:forEach items="${plano.sectores}" var="s">
                <c:if test="${not (s.codigoFifa == 'GENERAL_NORTE' or s.codigoFifa == 'PALCO_NORTE' or s.codigoFifa == 'TRIBUNA' or s.codigoFifa == 'PALCO_SUR' or s.codigoFifa == 'GENERAL_SUR')}">
                    <t:sector sector="${s}" precios="${precios}" admin="${admin}" elegido="${elegido}"/>
                </c:if>
            </c:forEach>
        </div>
    </div>
    <div class="leyenda-plano">
        <span class="leyenda-item"><span class="asiento"></span>Libre</span>
        <c:if test="${not admin}"><span class="leyenda-item"><span class="asiento mio"></span>En mi carrito</span></c:if>
        <span class="leyenda-item"><span class="asiento ocupado"></span>Reservado</span>
        <span class="leyenda-item"><span class="asiento vendido"></span>Vendido</span>
    </div>
</div>
