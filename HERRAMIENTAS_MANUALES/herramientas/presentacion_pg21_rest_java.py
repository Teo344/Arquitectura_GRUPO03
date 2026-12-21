# -*- coding: utf-8 -*-
"""Presentación de pg2.1 (TicketPremium FIFA 2026 RESTful Java con BDD en la nube) a partir de la de TG.2.3.

Uso: python presentacion_pg21_rest_java.py <presentacion TG.2.3.pptx> <manual TG.2.3.docx> <salida.pptx>

Conserva el diseño de la presentación de TG.2.3 y las capturas que muestran lo mismo en este proyecto
(túnel SSM, DBeaver, Payara y asistente de Android Studio). Cambia los textos y los fragmentos de código
(copiados del código real de pg2.1). Las capturas propias de EurekaBank se cambian por capturas genéricas
del manual de TG.2.3 (consola de AWS y asistentes de NetBeans) o por fragmentos de código, y se quitan las
diapositivas con la ejecución de los clientes.
"""
import copy
import io
import sys
import zipfile
from pptx import Presentation
from pptx.oxml.ns import qn

sys.stdout.reconfigure(encoding='utf-8')
ORIGEN, MANUAL, SALIDA = sys.argv[1], sys.argv[2], sys.argv[3]
prs = Presentation(ORIGEN)
S = list(prs.slides)
MEDIA = zipfile.ZipFile(MANUAL)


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


def _llenar(celda, texto):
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


def codigo(n, primera_linea, texto):
    """Reemplaza el código de la tabla de una celda cuya primera línea empieza por `primera_linea`."""
    for sh in S[n - 1].shapes:
        if sh.has_table and sh.table.cell(0, 0).text.lstrip().startswith(primera_linea):
            _llenar(sh.table.cell(0, 0), texto)
            return
    raise AssertionError((n, primera_linea))


# Tabla de código de la diapositiva 12 (se copia antes de tocarla) para crear tablas nuevas
MODELO_TABLA = copy.deepcopy(forma(12, 'Google Shape;182;p23')._element)


def _nuevo_id(n):
    return max(int(c.get('id')) for c in S[n - 1].shapes._spTree.iter(qn('p:cNvPr'))) + 1


def tabla(n, nombre_imagen, texto, caja=None):
    """Reemplaza una captura por una tabla de código en el mismo lugar (o en caja, en EMU: x, y, ancho)."""
    pic = forma(n, nombre_imagen)
    x, y, w = caja if caja else (pic.left, pic.top, pic.width)
    el = copy.deepcopy(MODELO_TABLA)
    xfrm = el.find(qn('p:xfrm'))
    xfrm.find(qn('a:off')).set('x', str(x))
    xfrm.find(qn('a:off')).set('y', str(y))
    xfrm.find(qn('a:ext')).set('cx', str(w))
    for col in el.iter(qn('a:gridCol')):
        col.set('w', str(w))
    cnv = el.find(qn('p:nvGraphicFramePr')).find(qn('p:cNvPr'))
    nid = _nuevo_id(n)
    cnv.set('id', str(nid))
    cnv.set('name', f'Codigo {nid}')
    pic._element.addprevious(el)
    pic._element.getparent().remove(pic._element)
    nueva = next(sh for sh in S[n - 1].shapes if sh.name == f'Codigo {nid}')
    _llenar(nueva.table.cell(0, 0), texto)


def quitar(n, nombre):
    el = forma(n, nombre)._element
    el.getparent().remove(el)


def imagen(n, nombre_imagen, media):
    """Reemplaza una captura por una imagen del manual de TG.2.3, centrada en el mismo recuadro."""
    from PIL import Image
    pic = forma(n, nombre_imagen)
    datos = MEDIA.read('word/media/' + media)
    w, h = Image.open(io.BytesIO(datos)).size
    escala = min(pic.width / w, pic.height / h)
    cx, cy = round(w * escala), round(h * escala)
    nueva = S[n - 1].shapes.add_picture(io.BytesIO(datos), pic.left + (pic.width - cx) // 2,
                                        pic.top + (pic.height - cy) // 2, cx, cy)
    pic._element.addprevious(nueva._element)
    pic._element.getparent().remove(pic._element)


# Capturas genéricas del manual de TG.2.3
RDS_BASES, PAYARA_JAKARTA, JAVA_APP, WEB_NUEVO = 'image2.jpg', 'image15.png', 'image20.png', 'image57.png'

# ---------------------------------------------------------------- portada y objetivo
texto_runs(1, 'EUREKABANK', 'TICKETPREMIUM FIFA 2026')
texto_runs(1, '12/12/2026', '21/12/2026')
parrafo(3, 'Implementar EurekaBank v2', 'Implementar TicketPremium FIFA 2026 con tres servidores REST (JAX-RS) en Java '
        '(TicketPremium, Federación FIFA y Core bancario) y MySQL en AWS RDS, para vender boletos en efectivo, a crédito o '
        'con QR desde cuatro clientes.')

# ---------------------------------------------------------------- base de datos
parrafo(4, 'El esquema eurekabank', 'Tres bases InnoDB en AWS RDS (MySQL 8.4): ticketpremium_pg21 (11 tablas), fifa_pg21 '
        '(4) y banco_pg21 (7). Cada servidor usa solo la suya por el túnel SSM; los clientes usan la API REST.')
imagen(4, 'Imagen 3', RDS_BASES)
parrafo(5, 'Las claves foráneas', 'Asientos guarda el estado y quién lo reservó. CHECK y las FK protegen los datos; un '
        'UPDATE condicionado evita vender dos veces un asiento.')
codigo(5, 'CREATE TABLE', '''CREATE TABLE Asientos (
    Codigo           VARCHAR(20) NOT NULL,
    Fila             VARCHAR(5)  NULL,
    Numero           INT         NOT NULL,
    Estado           VARCHAR(20) NULL DEFAULT 'LIBRE',
    TimestampReserva DATETIME(6) NULL,
    ReservadoPor     VARCHAR(30) NULL,
    -- ... localidad y partido ...
    CONSTRAINT CK_Asientos_Estado CHECK
        (Estado IN ('LIBRE', 'RESERVADO', 'VENDIDO'))
) ENGINE = InnoDB;''')
parrafo(6, 'Cajeros con SHA-256', 'Usuarios con clave BCrypt (Monster9 / cliente123).')
parrafo(6, 'RDS: usuario eureka', 'RDS: un usuario pg21_ por servidor, solo sobre su base.')
codigo(6, '-- 05_usuarios_cliente.sql', '''-- DML/04_ticketpremium_carga_datos.sql, BCrypt:
('1712345675', 'Monster', 'Admin', ..., 'ADMIN')''')
codigo(6, 'CREATE USER', '''CREATE USER IF NOT EXISTS 'pg21_ticket'@'%'
    IDENTIFIED BY 'cambiar_pg21_ticket';
GRANT SELECT, INSERT, UPDATE, DELETE
    ON ticketpremium_pg21.* TO 'pg21_ticket'@'%';''')
parrafo(7, 'Con el túnel SSM abierto', 'Con el túnel SSM abierto (aws-bdd.ps1), se ejecutan en DBeaver los scripts DDL 00 a 05 '
        'y después los DML 01 a 05.')
parrafo(7, '08_consultas_v2.sql', 'Cada script de carga termina con una consulta que comprueba los conteos antes de las pruebas.')

# ---------------------------------------------------------------- servidores
parrafo(8, 'Payara Server 7.2026.9', 'Payara Server 7.2026.9 aloja los tres servidores REST y el cliente web. Se configura '
        'domain1, HTTP 8080 y administración 4848.')
parrafo(9, 'En NetBeans se crea', 'En NetBeans se crean WS_FIFA_JAVA_REST, WS_BANCO_JAVA_REST y WS_TICKETPREMIUM_JAVA_REST: '
        'Java with Maven, Web Application, Java 21 y Jakarta EE 11.')
imagen(9, 'Picture 147', PAYARA_JAKARTA)
parrafo(10, 'Los siete recursos JAX-RS', 'Los recursos JAX-RS delegan en servicios de negocio. Los DAO usan JDBC con '
        'HikariCP; integracion llama a la FIFA, al Banco, Frankfurter y OSRM, y seguridad valida el token o la clave de API.')
tabla(10, 'Picture 164', '''ec.edu.monster
+ controladores.recursos
+ servicios     ServicioVenta
+ datos         ConexionBD, DAO
+ modelo        CodigoError
+ vista         RespuestaDto
+ seguridad     GestorToken
+ integracion   ClienteFifaRest
+ pruebas       PruebaVentaQR''')
parrafo(11, 'AutenticacionRecurso, CuentaRecurso', 'TicketPremium: 15 recursos bajo /api con token Bearer y rol ADMIN o CLIENTE.')
parrafo(11, 'ConversionRecurso, AgenciaRecurso', 'FIFA (partidos y localidades) y Banco (clientes, créditos y cobros QR) '
        'con la clave X-Clave-Api.')
tabla(11, 'Picture 172', '''POST /api/autenticacion/login
GET  /api/catalogo/partidos/{codigo}/asientos
POST /api/carrito/asientos/{codigo}
POST /api/facturas      EFECTIVO, CREDITO o QR
POST /api/pagos-qr/{token}/pagar
GET  /api/mapa-estadios/ruta?estadio=&lat=&lon=
FIFA   POST /api/localidades/{codigo}/decrementar
BANCO  POST /api/creditos    POST /api/cobros-qr''', caja=(964507, 3641868, 7400000))
quitar(11, 'Picture 173')
parrafo(12, 'HikariCP lee db.properties', 'ConexionBD lee db.properties y mantiene un pool HikariCP hacia la RDS por el '
        'túnel 127.0.0.1:3307.')
codigo(12, 'HikariConfig', '''HikariConfig config = new HikariConfig();
config.setDriverClassName("com.mysql.cj.jdbc.Driver");
config.setJdbcUrl(propiedades.getProperty("db.url"));
config.setUsername(propiedades.getProperty("db.usuario"));
config.setPassword(propiedades.getProperty("db.clave"));
config.setMaximumPoolSize(Integer.parseInt(
    propiedades.getProperty("db.pool.maximo", "10")));
config.setTransactionIsolation("TRANSACTION_READ_COMMITTED");
// No falla al desplegar si la BD (o el túnel) no está lista
config.setInitializationFailTimeout(-1);
creado = new HikariDataSource(config);''')
parrafo(13, 'POST /autenticacion/login', 'POST /autenticacion/login recibe la cédula o el correo y la clave, la compara con '
        'BCrypt y devuelve el token con el rol ADMIN o CLIENTE.')
codigo(13, '@POST', '''@POST
@Path("login")
public RespuestaDto login(SolicitudLoginDto solicitud) {
    return RespuestaDto.ok(servicio.iniciarSesion(
        cuerpo(solicitud)), "Sesión iniciada");
}''')
parrafo(14, '@Protegido (@NameBinding)', '@Protegido(Roles.ADMIN) limita las escrituras al administrador; el login y el '
        'registro quedan públicos.')
codigo(14, '# microprofile', '''# microprofile-config.properties
sesion.minutos=30
reserva.minutos=10
reserva.maximo-asientos=20''')
tabla(14, 'Picture 224', '''@Path("paises")
@Protegido
public class PaisRecurso extends RecursoBase {
    @GET
    public RespuestaDto listar() { ... }

    @POST
    @Protegido(Roles.ADMIN)
    public RespuestaDto crear(SolicitudPaisDto s)
}''')
parrafo(15, 'El filtro lee', 'El filtro lee Authorization: Bearer, valida el token y el rol, y deja la Sesion en la '
        'petición. Responde 401 con AUTH-003 o 403 con AUTH-005.')
codigo(15, 'try {', '''try {
    Sesion sesion = gestorToken.validar(leerToken(
        contexto.getHeaderString(HttpHeaders.AUTHORIZATION)));
    List<String> roles = rolesPermitidos(recurso.getResourceMethod());
    if (!roles.isEmpty() && !roles.contains(sesion.rol())) {
        throw new ExcepcionServicio(CodigoError.AUTH_005);
    }
    contexto.setProperty(PROPIEDAD_SESION, sesion);
} catch (ExcepcionServicio e) {
    contexto.abortWith(MapeadorExcepciones.respuesta(e));
}''')
parrafo(16, 'ServicioAutorizacion exige', 'La FIFA y el Banco solo atienden a TicketPremium: FiltroClaveApi compara '
        'X-Clave-Api en tiempo constante y responde 401 con API-001.')
codigo(16, 'public void exigir', '''String recibida = contexto.getHeaderString(CABECERA);
if (recibida == null || !MessageDigest.isEqual(
        clave.getBytes(StandardCharsets.UTF_8),
        recibida.getBytes(StandardCharsets.UTF_8))) {
    contexto.abortWith(MapeadorExcepciones.respuesta(
        new ExcepcionServicio(CodigoError.API_001)));
}''')
parrafo(17, 'ServicioConversion consulta', 'ServicioVenta orquesta la compra como saga: asientos a la factura, la FIFA '
        'baja la disponibilidad, el Banco da el crédito o el cobro QR y se guarda la factura.')
codigo(17, 'EnCache guardada', '''apartarAsientos(compra, ocupantes(solicitud.ocupantes));
try {
    compra.items = carrito.conPrecios(compra.items);
    compra.totales = totales(compra.items, forma);
    compra.porLocalidadFifa().forEach((localidad, cantidad) ->
        fifa.decrementar(localidad, cantidad.intValue(), compra.numero));
    pedirAlBanco(compra);
    guardarFactura(compra);
} catch (RuntimeException e) {
    compensar(compra, e);
    throw e;
}''')
parrafo(18, 'El pago con QR es atómico', 'Si un paso falla se compensa: el Banco anula, la FIFA reintegra y los asientos '
        'vuelven al carrito. Una persona no ocupa dos asientos a la vez (FAC-007).')
codigo(18, 'Optional<Pago> previo', '''if (compra.bancoLlamado && Factura.CREDITO.equals(compra.forma)) {
    seguro &= intentar("anular el crédito de " + numero,
        () -> banco.anularCreditoDe(numero));
}
for (Map.Entry<String, Long> l : compra.porLocalidadFifa().entrySet()) {
    seguro &= intentar("reintegrar " + l.getKey() + " de " + numero,
        () -> fifa.reintegrar(l.getKey(), l.getValue().intValue(), numero));
}
// ... los asientos vuelven al carrito ...''')
parrafo(19, 'Payara publica las rutas', 'Los tres servidores responden {estado, codigo, mensaje, datos}. Los errores '
        'llevan detalles y 400, 401, 403, 404, 409, 503 o 500.')
tabla(19, 'Picture 295', '''HTTP 409
{
  "estado": "ERROR",
  "codigo": "FAC-007",
  "mensaje": "Una persona no puede ocupar dos asientos a la vez",
  "detalles": [
    "La cédula 1712345678 ya tiene un asiento en ...",
    "Indique un ocupante distinto para cada asiento; ..."
  ]
}''')

# ---------------------------------------------------------------- cliente consola
parrafo(20, 'Eureka_ClienteConsola_Nube_REST_GR3', 'WS_TICKETPREMIUM_JAVA_REST_CLICON: Java Application con Maven, '
        'Java 21, Gson y ZXing.')
parrafo(20, 'Aplica MVC con menú por rol', 'Aplica MVC con menú por rol: carrito, compra con tres formas de pago, '
        'facturas, créditos y mashups.')
imagen(20, 'Picture 303', JAVA_APP)
quitar(20, 'Picture 304')
parrafo(21, 'ContratoRESTEureka refleja', 'ClienteRESTTicketPremium arma el JSON de la compra con la forma de pago, el '
        'plazo y los ocupantes, y envía el token Bearer.')
codigo(21, 'public PagoModelo pagarQR', '''List<Map<String, String>> ocupantes = new ArrayList<>();
asistentes.forEach((asiento, a) -> {
    Map<String, String> ocupante = new LinkedHashMap<>();
    ocupante.put("asiento", asiento);
    ocupante.put("nombre", a.getNombre());
    ocupante.put("cedula", a.getCedula());
    ocupantes.add(ocupante);
});
return aFactura(leer(solicitar("POST", "/facturas", tokenActivo(),
    json("formaPago", formaPago, "plazoMeses", numCuotas,
        "clienteCedula", vacioANulo(cedulaCliente),
        "ocupantes", ocupantes)), DatosFactura.class), null);''')
parrafo(22, 'ClienteRESTEureka usa HttpClient', 'La URL (con /api) se lee de servidor.properties o de -Dservidor.url. '
        'Una respuesta que no es 2xx se convierte en error del modelo.')
codigo(22, 'HttpRequest.Builder', '''HttpRequest.Builder peticion = HttpRequest
    .newBuilder(URI.create(baseUrl + ruta))
    .timeout(Duration.ofSeconds(TIEMPO_RESPUESTA_SEG));
if (token != null) {
    peticion.header("Authorization", "Bearer " + token);
}
if (datos != null) {
    peticion.header("Content-Type", "application/json; charset=UTF-8");
}
peticion.method(metodo, datos == null ? BodyPublishers.noBody()
    : BodyPublishers.ofString(datos.toString(), StandardCharsets.UTF_8));
HttpResponse<byte[]> respuesta = HTTP.send(peticion.build(),
    HttpResponse.BodyHandlers.ofByteArray());''')
parrafo(23, 'PagoQRControlador valida', 'CompraControlador cotiza, pide los ocupantes y confirma antes de comprar; si la '
        'factura queda pendiente, abre el cobro QR. El servidor vuelve a validar las reglas.')
codigo(23, '// Se genera una vez', '''Map<String, AsistenteModelo> asistentes = asistentes(cotizacion);
if (!vista.confirmar("¿Confirmar la compra por "
        + cotizacion.getTotal().toPlainString() + "?")) {
    vista.mensaje("Compra cancelada.");
    return;
}
FacturaModelo factura = servicio.comprar(forma, cuotas,
    asistentes, comprador);
vista.factura(factura);
if (factura.isPendiente() && factura.getTokenQR() != null) {
    cobroQR(factura.getTokenQR());
}''')

# ---------------------------------------------------------------- cliente escritorio
parrafo(25, 'Eureka_ClienteEscritorio_Nube_REST_GR3', 'WS_TICKETPREMIUM_JAVA_REST_CLIESC: Java 21, Maven, Swing, '
        'HttpClient y Gson.')
parrafo(25, 'Agrega JXMapViewer2', 'Agrega JXMapViewer2 para el mapa de estadios y ZXing para leer el QR.')
imagen(25, 'Picture 303', JAVA_APP)
tabla(25, 'Picture 304', '''<dependency>
    <groupId>org.jxmapviewer</groupId>
    <artifactId>jxmapviewer2</artifactId>
    <version>2.8</version>
</dependency>
<!-- + gson 2.13.1 y zxing 3.5.3 -->''')
parrafo(26, 'LoginControlador envía', 'LoginControlador inicia sesión en segundo plano; enPantalla abre el menú del rol '
        'sin bloquear la ventana.')
codigo(26, 'enSegundoPlano', '''enSegundoPlano(() -> {
    try {
        if (clienteRest == null) {
            clienteRest = new ClienteRESTTicketPremium();
        }
        SesionModelo sesion = clienteRest.iniciarSesion(
            usuarioLimpio, clave);
        enPantalla(() -> {
            vista.setProcesando(false);
            vista.abrirMenu(clienteRest, sesion);
        });
    } catch (RuntimeException ex) {
        // ... mostrar error y limpiar clave ...
    }
});''')
parrafo(27, 'MapaAgencias dibuja', 'MapaEstadios dibuja con JXMapViewer2 las teselas de OpenStreetMap, los estadios y la '
        'ruta que calcula el servidor con OSRM.')
codigo(27, 'OSMTileFactoryInfo', '''OSMTileFactoryInfo info = new OSMTileFactoryInfo(
    "OpenStreetMap", "https://tile.openstreetmap.org");
DefaultTileFactory teselas = new DefaultTileFactory(info);
setTileFactory(teselas);
setOverlayPainter(new Capas());

/** Dibuja la alternativa indicada de la ruta. */
public void setRuta(RutaModelo ruta, int alternativa) {
    origen = new GeoPosition(ruta.getLatitudOrigen().doubleValue(),
        ruta.getLongitudOrigen().doubleValue());
    // ... puntos de la alternativa y encuadre ...
}''')

# ---------------------------------------------------------------- cliente web
parrafo(31, 'Cliente web:', 'WS_TICKETPREMIUM_JAVA_REST_CLIWEB: Java 21 y Jakarta EE 11 en Payara, con Servlets y JSP.')
parrafo(31, 'Leaflet dibuja', 'Leaflet dibuja el mapa y html5-qrcode lee el QR; /PagoQR/{token} abre el cobro del banco.')
imagen(31, 'Picture 303', WEB_NUEVO)
quitar(31, 'Picture 304')
parrafo(32, 'FiltroSesion protege', 'FiltroSesion protege las páginas privadas y las del administrador; si se abrió un QR, '
        'vuelve al cobro después del login. FiltroCsrf verifica los POST.')
codigo(32, 'HttpSession sesion', '''HttpSession sesion = req.getSession(false);
ClienteRESTTicketPremium clienteRest = sesion == null ? null
    : (ClienteRESTTicketPremium) sesion.getAttribute(
        ControladorBase.ATRIBUTO_CLIENTE);
if (clienteRest == null || clienteRest.getSesion() == null) {
    // ... si era un QR, recordar /PagoQR/{token} ...
    resp.sendRedirect(req.getContextPath() + "/login");
    return;
}
if (req.getServletPath().startsWith("/admin")
        && !clienteRest.getSesion().isAdmin()) {
    resp.sendRedirect(req.getContextPath() + "/inicio");
    return;
}''')
parrafo(33, 'El pago pendiente guarda', 'PagoControlador compra con los ocupantes escritos; si es QR redirige al cobro y, '
        'si no, a la factura (Post/Redirect/Get).')
codigo(33, 'PagoQRModelo pendiente', '''FacturaModelo factura = cliente(req).comprar(forma, cuotas,
    asistentes, comprador);
req.getSession().removeAttribute(CarritoControlador.ATRIBUTO_ASISTENTES);
if (factura.isPendiente() && factura.getTokenQR() != null) {
    avisar(req, "Tus asientos están apartados. Paga el código "
        + "para completar la compra.", false);
    redirigir("/PagoQR/" + factura.getTokenQR(), req, resp);
    return;
}
redirigir("/compras/factura?numero=" + factura.getNumero(), req, resp);''')

# ---------------------------------------------------------------- cliente móvil
parrafo(37, 'Cliente Android:', 'Cliente Android: Empty Activity, API mínima 26 y targetSdk 37.')
quitar(37, 'Picture 303')
parrafo(38, 'ClienteRest envía JSON', 'ClienteRest envía JSON con HttpURLConnection, sin seguir redirecciones, y agrega el '
        'token Bearer. Los errores JSON se convierten en errores del modelo.')
codigo(38, 'c.setRequestMethod', '''conexion.setConnectTimeout(TIEMPO_CONEXION_MS);
conexion.setReadTimeout(TIEMPO_RESPUESTA_MS);
conexion.setInstanceFollowRedirects(false);
conexion.setRequestMethod(metodo);
if (token != null) {
    conexion.setRequestProperty("Authorization", "Bearer " + token);
}
if (datos != null) {
    conexion.setDoOutput(true);
    conexion.setRequestProperty("Content-Type",
        "application/json; charset=UTF-8");
    try (OutputStream salida = conexion.getOutputStream()) {
        salida.write(datos.toString().getBytes(StandardCharsets.UTF_8));
    }
}''')
codigo(39, 'namespace', '''defaultConfig {
    applicationId = "ec.edu.monster.ticketpremium.pg21"
    minSdk = 26
    targetSdk = 37

    // URL del servidor RESTful: gradle.properties (servidor.url)
    val urlServidor = providers.gradleProperty("servidor.url")
        .getOrElse("http://10.0.2.2:8080/WS_TICKETPREMIUM_JAVA_REST/api")
    buildConfigField("String", "URL_SERVIDOR", "\\"$urlServidor\\"")
}''')

# ---------------------------------------------------------------- cierre
parrafo(43, 'EurekaBank v2 publica', 'TicketPremium FIFA 2026 publica tres servidores REST Java, cada uno con su base MySQL '
        'en AWS RDS. Los cuatro clientes solo consumen TicketPremium con el token Bearer y el rol ADMIN o CLIENTE.')
parrafo(43, 'El mashup', 'La compra es una saga con compensación e idempotente entre TicketPremium, la FIFA y el Banco; '
        'los UPDATE condicionados y el bloqueo por cédula resuelven la concurrencia. Frankfurter, OSRM y ZXing se '
        'consumen en los servidores.')
parrafo(44, 'Abrir el túnel', 'Abrir el túnel SSM antes de desplegar, desplegar FIFA, Banco y TicketPremium en ese orden '
        'y apagar la RDS al terminar para no consumir créditos.')
parrafo(44, 'Mantener sincronizadas', 'Verificar servidor.url (con /api) en cada cliente, las claves de API en db.properties '
        'y qr.url-base del Banco con la dirección del cliente web.')
parrafo(44, 'Cambiar la clave de eureka', 'Cambiar las claves de los usuarios pg21_, excluir db.properties del repositorio '
        'y utilizar HTTPS en producción.')

# ---------------------------------------------------------------- sin ejecuciones de los clientes
for n in sorted((24, 28, 29, 30, 34, 35, 36, 40, 41, 42), reverse=True):
    sld = prs.slides._sldIdLst[n - 1]
    prs.part.drop_rel(sld.rId)
    prs.slides._sldIdLst.remove(sld)

prs.save(SALIDA)
print('OK', SALIDA, len(prs.slides), 'diapositivas')
