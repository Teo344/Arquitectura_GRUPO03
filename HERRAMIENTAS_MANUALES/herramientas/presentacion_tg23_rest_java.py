# -*- coding: utf-8 -*-
"""Presentación de TG.2.3 (EurekaBank RESTful Java con BDD en la nube) a partir de la de TG.2.1.

Uso: python presentacion_tg23_rest_java.py <presentacion TG.2.1.pptx> <salida.pptx>

Conserva las 44 diapositivas, el diseño y las capturas que no cambian (base de datos, MER,
Payara y asistente de Android Studio). Cambia los textos y los fragmentos de código a REST
(fragmentos copiados del código real de TG.2.3) y reemplaza las capturas que muestran SOAP
por el recuadro "ESPACIO PARA IMAGEN" que el equipo ya usaba en la diapositiva 11.
"""
import copy
import sys
from pathlib import Path
from pptx import Presentation
from pptx.oxml.ns import qn

sys.stdout.reconfigure(encoding='utf-8')
ORIGEN, SALIDA = sys.argv[1], sys.argv[2]
prs = Presentation(ORIGEN)
S = list(prs.slides)


def forma(n, nombre):
    return next(sh for sh in S[n - 1].shapes if sh.name == nombre)


def texto_runs(n, viejo, nuevo):
    """Reemplaza dentro de un run (conserva el formato)."""
    hechos = 0
    for sh in S[n - 1].shapes:
        if sh.has_text_frame:
            for par in sh.text_frame.paragraphs:
                for r in par.runs:
                    if viejo in r.text:
                        r.text = r.text.replace(viejo, nuevo)
                        hechos += 1
    assert hechos, (n, viejo)


def parrafo(n, inicio, nuevo):
    """Cambia el texto completo del párrafo que empieza por `inicio` (formato del primer run)."""
    for sh in S[n - 1].shapes:
        if not sh.has_text_frame or sh.width == 2808300:   # barra lateral de navegación
            continue
        for par in sh.text_frame.paragraphs:
            if ''.join(r.text for r in par.runs).startswith(inicio):
                par.runs[0].text = nuevo
                for r in par.runs[1:]:
                    r.text = ''
                return
    raise AssertionError((n, inicio))


def codigo(n, primera_linea, texto):
    """Reemplaza el código de la tabla de una celda cuya primera línea empieza por `primera_linea`."""
    for sh in S[n - 1].shapes:
        if not sh.has_table:
            continue
        celda = sh.table.cell(0, 0)
        if not celda.text.lstrip().startswith(primera_linea):
            continue
        txBody = celda.text_frame._txBody
        ps = txBody.findall(qn('a:p'))
        modelo_p = copy.deepcopy(ps[0])
        r0 = modelo_p.find(qn('a:r'))
        rpr = copy.deepcopy(r0.find(qn('a:rPr'))) if r0 is not None and r0.find(qn('a:rPr')) is not None else None
        for p in ps:
            txBody.remove(p)
        for linea in texto.strip('\n').split('\n'):
            p = copy.deepcopy(modelo_p)
            for k in list(p):
                if k.tag != qn('a:pPr'):
                    p.remove(k)
            r = p.makeelement(qn('a:r'), {})
            if rpr is not None:
                r.append(copy.deepcopy(rpr))
            t = r.makeelement(qn('a:t'), {})
            t.text = linea
            r.append(t)
            p.append(r)
            txBody.append(p)
        return
    raise AssertionError((n, primera_linea))


# Recuadro "ESPACIO PARA IMAGEN" de la diapositiva 11 (se copia antes de tocarla)
MODELO = copy.deepcopy(forma(11, 'Espacio para imagen 11')._element)


def espacio(n, nombre_imagen, descripcion):
    """Reemplaza una captura por el recuadro ESPACIO PARA IMAGEN en la misma posición y tamaño."""
    pic = forma(n, nombre_imagen)
    el = copy.deepcopy(MODELO)
    xfrm = el.find(qn('p:spPr')).find(qn('a:xfrm'))
    xfrm.find(qn('a:off')).set('x', str(pic.left))
    xfrm.find(qn('a:off')).set('y', str(pic.top))
    xfrm.find(qn('a:ext')).set('cx', str(pic.width))
    xfrm.find(qn('a:ext')).set('cy', str(pic.height))
    ids = [int(c.get('id')) for c in S[n - 1].shapes._spTree.iter(qn('p:cNvPr'))]
    cnv = el.find(qn('p:nvSpPr')).find(qn('p:cNvPr'))
    cnv.set('id', str(max(ids) + 1))
    cnv.set('name', 'Espacio para imagen ' + str(max(ids) + 1))
    ps = el.find(qn('p:txBody')).findall(qn('a:p'))
    rs = ps[1].findall(qn('a:r'))
    rs[0].find(qn('a:t')).text = descripcion
    for r in rs[1:]:
        ps[1].remove(r)
    pic._element.addprevious(el)
    pic._element.getparent().remove(pic._element)


CAPTURAS = (Path(__file__).resolve().parents[2] / 'PARCIAL2' / 'TG.2.3. PAO202651_EUREKA_BDDNUBE_RESTFUL_JAVA_NRC36884_GR03'
            / '05. DOCUMENTACION' / 'CAPTURAS')


def captura(n, nombre_imagen, archivo, caja=None):
    """Reemplaza una captura SOAP por la captura REST real, centrada en el mismo recuadro y sin deformarla."""
    from PIL import Image
    pic = forma(n, nombre_imagen)
    ruta = str(CAPTURAS / archivo)
    w, h = Image.open(ruta).size
    if caja:   # (x, y, ancho, alto) en fracciones de la diapositiva, para agrandar recuadros chicos
        W, H = prs.slide_width, prs.slide_height
        pic.left, pic.top, pic.width, pic.height = (round(caja[0] * W), round(caja[1] * H), round(caja[2] * W), round(caja[3] * H))
    escala = min(pic.width / w, pic.height / h)
    cx, cy = round(w * escala), round(h * escala)
    nueva = S[n - 1].shapes.add_picture(ruta, pic.left + (pic.width - cx) // 2, pic.top + (pic.height - cy) // 2, cx, cy)
    pic._element.addprevious(nueva._element)
    pic._element.getparent().remove(pic._element)


# ---------------------------------------------------------------- portada y objetivo
texto_runs(1, 'SOAP JAVA ', 'RESTFUL JAVA ')
texto_runs(1, '10/12/2026', '12/12/2026')
parrafo(3, 'Implementar EurekaBank v2', 'Implementar EurekaBank v2 con siete recursos REST (JAX-RS) en Java y MySQL en AWS RDS '
        'para que cajeros y clientes operen cuentas, conviertan monedas, ubiquen agencias y paguen con QR desde cuatro clientes.')

# ---------------------------------------------------------------- base de datos y servidor
parrafo(4, 'El esquema eurekabank', 'El esquema eurekabank reúne 15 tablas InnoDB en AWS RDS (MySQL 8.4), la misma base del '
        'TG.2.1. Solo el servidor accede a ella por el túnel SSM; los cuatro clientes operan mediante la API REST.')
parrafo(8, 'Payara Server 7.2026.9', 'Payara Server 7.2026.9 aloja el backend REST y el cliente web. Se configura domain1, '
        'HTTP 8080 y administración 4848.')
parrafo(9, 'En NetBeans se crea', 'En NetBeans se crea WS_EUREKA_NUBE_JAVA_REST: Java with Maven, Web Application, Java 21 '
        'y Jakarta EE 11 (JAX-RS y JSON-B incluidos en Payara).')
captura(9, 'Imagen 3', 'ide_srv_asistente.png')
parrafo(10, 'Los seis endpoints', 'Los siete recursos JAX-RS delegan en servicios de negocio. Los DAO usan JDBC con HikariCP, '
        'integracion consume Frankfurter, OSRM y ZXing, seguridad gestiona el token Bearer y el rol, y vista contiene los DTO JSON.')
captura(10, 'Imagen 3', 'ide_srv_paquetes.png')
parrafo(11, '1.2.4', '1.2.4 \tRecursos REST')
parrafo(11, 'AutenticacionWS', 'AutenticacionRecurso, CuentaRecurso y TransaccionRecurso: sesión por rol y operaciones bajo /api.')
parrafo(11, 'ConversionWS', 'ConversionRecurso, AgenciaRecurso, ComercioRecurso y PagoRecurso: Frankfurter, OSRM y ZXing.')
parrafo(11, 'Los seis servicios web', 'Los siete recursos del paquete controladores.recursos.')
captura(11, 'Imagen 3', 'ide_srv_recursos.png')
captura(11, 'Espacio para imagen 11', 'ide_srv_jaxrs_codigo.png')
parrafo(13, 'iniciarSesion recibe', 'POST /autenticacion/login recibe en JSON el tipo CAJERO o CLIENTE, valida SHA-256 o BCrypt, '
        'bloquea 5 minutos tras 5 fallos y devuelve el token con el rol.')
codigo(13, '@WebMethod', '''@POST
@Path("login")
public RespuestaDto login(CredencialesDto credenciales)
        throws ExcepcionServicio {
    CredencialesDto c = credenciales != null
        ? credenciales : new CredencialesDto();
    return mapeador.deSesion(servicioAutenticacion
        .iniciarSesion(c.tipo, c.usuario, c.clave,
            peticion.getRemoteAddr(), c.equipo));
}''')
parrafo(14, 'Eureka_handler.xml', '@Protegido (@NameBinding) aplica el filtro solo a los recursos que exigen token; el login '
        'queda público. Las credenciales se validan en la RDS.')
captura(14, 'Imagen 1', 'ide_srv_seguridad.png', (0.04, 0.42, 0.62, 0.34))
parrafo(15, 'El manejador valida', 'El filtro lee Authorization: Bearer, valida el token y deja la Sesion en la petición. Un '
        'token inválido o expirado responde 401 con AUTH-003.')
codigo(15, 'try {', '''try {
    Sesion sesion = gestorToken.validar(leerToken(
        contexto.getHeaderString(HttpHeaders.AUTHORIZATION)));
    contexto.setProperty(PROPIEDAD_SESION, sesion);
} catch (ExcepcionServicio e) {
    contexto.abortWith(MapeadorExcepciones.respuesta(e));
}''')
parrafo(19, '1.2.5', '1.2.5 \tRutas y códigos HTTP')
parrafo(19, 'Los WSDL describen', 'Payara publica las rutas bajo /api. Los errores llegan en JSON {estado, codigo, '
        'mensaje} con 401, 403, 404, 400, 503 o 500.')
captura(19, 'Imagen 3', 'srv_01_rutas.jpg', (0.29, 0.30, 0.47, 0.62))

# ---------------------------------------------------------------- cliente consola
parrafo(20, 'Eureka_ClienteConsola_Nube_GR3', 'Eureka_ClienteConsola_Nube_REST_GR3: Java Application con Maven, Java 21 y Gson.')
captura(20, 'Imagen 2', 'ide_con_asistente.png')
captura(20, 'Imagen 5', 'ide_con_paquetes.png')
parrafo(21, 'ContratoWSEureka', 'ContratoRESTEureka refleja el JSON de la API. Cada operación arma su cuerpo JSON y envía el '
        'token en Authorization: Bearer.')
codigo(21, '@WebMethod', '''public PagoModelo pagarQR(String tokenQR,
        String cuentaOrigen, BigDecimal importe,
        String claveIdempotencia) {
    JsonObject datos = new JsonObject();
    datos.addProperty("tokenQR", tokenQR);
    datos.addProperty("cuentaOrigen", cuentaOrigen);
    datos.addProperty("importe", importe);
    datos.addProperty("claveIdempotencia", claveIdempotencia);
    return aPago(post("/pagos", datos).pago);
}''')
parrafo(22, 'ClienteWSEureka', 'ClienteRESTEureka usa HttpClient con HTTP/1.1 y sin redirecciones. La URL (con /api) se lee '
        'de servidor.properties o de -Dservidor.url.')
codigo(22, 'String endpoint', '''HttpRequest.Builder peticion = HttpRequest
    .newBuilder(URI.create(baseUrl + ruta))
    .timeout(TIEMPO_RESPUESTA)
    .header("Accept", TIPO_JSON);
if (token != null) {
    peticion.header("Authorization", "Bearer " + token);
}
if (cuerpo != null) {
    peticion.header("Content-Type", TIPO_JSON + "; charset=UTF-8")
        .method(metodo, HttpRequest.BodyPublishers.ofString(
            cuerpo.toString(), StandardCharsets.UTF_8));
}
respuesta = http.send(peticion.build(), BodyHandlers.ofString());''')
captura(24, 'Imagen 3', 'con_01_login.png')

# ---------------------------------------------------------------- cliente escritorio
parrafo(25, 'Eureka_ClienteEscritorio_Nube_GR3', 'Eureka_ClienteEscritorio_Nube_REST_GR3: Java 21, Maven, Swing, '
        'HttpClient y Gson.')
captura(25, 'Imagen 3', 'ide_esc_asistente.png')
captura(25, 'Imagen 7', 'ide_esc_pom.png', (0.41, 0.50, 0.33, 0.47))
codigo(26, 'enSegundoPlano', '''enSegundoPlano(() -> {
    try {
        if (clienteRest == null) {
            clienteRest = new ClienteRESTEureka();
        }
        SesionModelo sesion = clienteRest.iniciarSesion(
            tipo.name(), usuarioLimpio, clave);
        enPantalla(() -> {
            vista.setProcesando(false);
            vista.abrirMenu(clienteRest, sesion);
        });
    } catch (RuntimeException ex) {
        // ... mostrar error y limpiar clave ...
    }
});''')
captura(28, 'Imagen 3', 'esc_01_login.png')
captura(29, 'Imagen 3', 'esc_07_mapa.png')
captura(30, 'Imagen 3', 'esc_09_pago_qr.png')

# ---------------------------------------------------------------- cliente web
captura(31, 'Imagen 3', 'ide_web_asistente.png')
captura(31, 'Imagen 7', 'ide_web_paquetes.png')
codigo(32, 'HttpSession sesion', '''HttpSession sesion = req.getSession(false);
ClienteRESTEureka clienteWs = sesion == null ? null
    : (ClienteRESTEureka) sesion.getAttribute(
        ControladorBase.ATRIBUTO_CLIENTE);
if (clienteWs == null || clienteWs.getSesion() == null) {
    resp.sendRedirect(req.getContextPath() + "/login");
    return;
}
if (!rolPermitido(req.getServletPath(), clienteWs.getSesion())) {
    resp.sendRedirect(req.getContextPath() + "/menu");
    return;
}''')
captura(34, 'Imagen 3', 'web_01_login.jpg')
captura(35, 'Imagen 3', 'web_06_mapa.jpg')
captura(36, 'Imagen 3', 'web_08_pago_qr.jpg')

# ---------------------------------------------------------------- cliente móvil
captura(37, 'Imagen 7', 'ide_mov_config.png')
parrafo(38, 'ClienteSoap', 'ClienteRest envía JSON por HTTP/1.1 con HttpURLConnection y agrega el token Bearer. Los errores '
        'JSON se convierten en errores del modelo.')
codigo(38, 'conexion.setRequestMethod', '''c.setRequestMethod(metodo);
c.setRequestProperty("Accept", "application/json");
if (token != null)
    c.setRequestProperty("Authorization", "Bearer " + token);
if (datos != null) {
    c.setRequestProperty("Content-Type",
        "application/json; charset=UTF-8");
    c.setDoOutput(true);
    try (OutputStream out = c.getOutputStream()) {
        out.write(datos.toString().getBytes(StandardCharsets.UTF_8));
    }
}
// ... leer JSON y convertir el error en ErrorServicioModelo ...''')
codigo(39, 'namespace', '''namespace = "ec.edu.monster"
compileSdk { version = release(37) }
defaultConfig {
    applicationId = "ec.edu.monster.cliente_movil_eureka_nube_rest"
    minSdk = 24
    targetSdk = 37

    val urlServidor = providers.gradleProperty("servidor.url")
        .getOrElse("http://10.0.2.2:8080/WS_EUREKA_NUBE_JAVA_REST/api")
    buildConfigField("String", "URL_SERVIDOR", "\\"$urlServidor\\"")
}''')
captura(40, 'Imagen 3', 'mov_01_login.png')
captura(41, 'Imagen 3', 'mov_06_mapa_ruta.png', (0.07, 0.38, 0.68, 0.59))
captura(42, 'Imagen 3', 'mov_09_pago_qr.png', (0.07, 0.38, 0.68, 0.59))

# ---------------------------------------------------------------- cierre
parrafo(43, 'EurekaBank v2 publica', 'EurekaBank v2 publica siete recursos REST Java sobre MySQL en AWS RDS. Los cuatro '
        'clientes comparten el backend, el token Bearer y el menú por rol de cajero y cliente.')
parrafo(43, 'El mashup', 'El mashup con Frankfurter, OSRM y ZXing se resuelve en el servidor y el pago con QR es atómico e '
        'idempotente. Consola, Swing y web usan HttpClient con Gson; Android usa HttpURLConnection. El núcleo es el mismo '
        'del servidor SOAP.')
parrafo(44, 'Abrir el túnel', 'Abrir el túnel SSM antes de desplegar, verificar servidor.url (con /api) y la tabla de rutas, '
        'y apagar la RDS al terminar para no consumir créditos.')
parrafo(44, 'Mantener sincronizados', 'Mantener sincronizadas las rutas y el JSON entre el servidor y los cuatro clientes. '
        'Avisar al grupo antes de recargar los scripts en la base compartida.')

prs.save(SALIDA)
print('OK', SALIDA, len(prs.slides), 'diapositivas')
