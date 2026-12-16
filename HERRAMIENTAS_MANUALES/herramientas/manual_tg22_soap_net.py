# -*- coding: utf-8 -*-
"""Manual técnico de TG.2.2 (EurekaBank v2 SOAP .NET con la BDD en la nube) a partir del de TG.2.4.

Uso: python manual_tg22_soap_net.py <MANUAL TG.2.4.docx> <MANUAL TG.1.2.docx> <salida.docx>
     powershell -File actualizar_indices.ps1 -Docx <salida.docx> -Pdf

Requiere python-docx y Pillow. Conserva la portada, los índices, los estilos y las capturas del manual de
TG.2.4 (el mismo stack .NET), toma del de TG.1.2 las capturas propias de SOAP (servicios, [Protegido], WSDL y estructura del móvil),
adapta los textos a CoreWCF y vuelve a leer TODO el código del proyecto TG.2.2; nunca se escribe a mano.
Las posiciones son las del cuerpo del manual de TG.2.4; cada reemplazo comprueba antes el texto viejo.
"""
import io
import re
import sys
from pathlib import Path

import docx
from docx.oxml.ns import qn
from lxml import etree
from PIL import Image

BASE = Path(__file__).resolve().parent
sys.path.insert(0, str(BASE))
from docxlib_tg2 import Doc  # noqa: E402

sys.stdout.reconfigure(encoding='utf-8')
if len(sys.argv) < 4:
    sys.exit(__doc__)
TG = BASE.parents[1] / 'PARCIAL2' / 'TG.2.2. PAO202651_EUREKA_BDDNUBE_SOAP_DOTNET_NRC36884_GR03'

SQL = '03. BDD/01. SCRIPTS/'
NUC = '04. SERVIDOR/EurekaNube.Nucleo/'
SRV = '04. SERVIDOR/WS_EUREKA_NUBE_DOTNET_SOAP/'
CON = '04. CLICON/Eureka_ClienteConsola_Nube_GR3/'
MON = 'ec/edu/monster/'
SHA = '04. CLIESC/EurekaNube.Shared/'
DES = '04. CLIESC/EurekaNube.Desktop/'
MOV = '04. CLIMOV/EurekaNube.Mobile/'
WEB = '04. CLIWEB/EurekaNube.Web/'

doc = docx.Document(sys.argv[1])
doc12 = docx.Document(sys.argv[2])
body = doc.element.body
B = list(body)
NS = ' '.join(f'xmlns:{p}="{u}"' for p, u in doc.element.nsmap.items() if p)
TABLAS = [e for e in B if e.tag == qn('w:tbl')]


def leer(ruta):
    p = str((TG / ruta).resolve())
    return io.open('\\\\?\\' + p if sys.platform == 'win32' else p, encoding='utf-8-sig').read()


def texto(p):
    return ''.join(t.text or '' for t in p.iter(qn('w:t')))


def P(i, nuevo, inicio=None):
    """Texto completo nuevo del párrafo i (conserva el formato del primer run)."""
    p = B[i]
    assert p.tag == qn('w:p') and texto(p).strip(), i
    if inicio:
        assert texto(p).startswith(inicio), (i, texto(p)[:60])
    rs = [r for r in p.findall(qn('w:r')) if r.find(qn('w:t')) is not None]
    ts = rs[0].findall(qn('w:t'))
    ts[0].text = nuevo
    ts[0].set('{http://www.w3.org/XML/1998/namespace}space', 'preserve')
    for t in ts[1:]:
        rs[0].remove(t)
    for r in rs[1:]:
        p.remove(r)


def R(i, *cambios):
    """Reemplazos puntuales (viejo, nuevo) dentro del párrafo i."""
    s = texto(B[i])
    for viejo, nuevo in cambios:
        assert viejo in s, (i, viejo)
        s = s.replace(viejo, nuevo)
    P(i, s)


def _leyenda(p, titulo):
    """Cambia el título que va después del salto de línea de una leyenda Figura/Tabla."""
    tras, primero = False, True
    for r in list(p.findall(qn('w:r'))):
        if r.find(qn('w:br')) is not None:
            tras = True
        if tras and r.find(qn('w:t')) is not None:
            if primero:
                r.find(qn('w:t')).text = titulo
                primero = False
            else:
                p.remove(r)
    assert not primero, titulo


_n = [9000]


def frag(armar):
    """Elementos XML que produce docxlib_tg2.Doc (mismo formato que el resto del manual)."""
    d = Doc()
    _n[0] += 50
    d._docpr = _n[0]
    armar(d)
    return list(etree.fromstring(f'<w:body {NS}>{d.xml()}</w:body>', etree.XMLParser(huge_tree=True)))


def agregar_imagen(d, nombre, ancho_max=5040000, alto_max=3600000):
    """Copia una captura del manual de TG.1.2 y devuelve su rId en este documento."""
    blob = next(r.target_part.blob for r in doc12.part.rels.values()
                if not r.is_external and r.target_ref.endswith('/' + nombre))
    rid, _ = doc.part.get_or_add_image(io.BytesIO(blob))
    w, h = Image.open(io.BytesIO(blob)).size
    e = min(ancho_max / w, alto_max / h, 9525)
    d.extensiones[rid] = (round(w * e), round(h * e))
    return rid


def FIG(i, titulo, imagen12=None):
    """Título nuevo de la figura de la posición i; imagen12 = captura del manual de TG.1.2."""
    _leyenda(B[i], titulo)
    dib = B[i + 1]
    for e in dib.iter():
        if isinstance(e.tag, str) and e.tag.endswith('}docPr') and e.get('descr'):
            e.set('descr', titulo)
    if imagen12:
        dib.addprevious(frag(lambda d: d.reusar_('x', agregar_imagen(d, imagen12)))[1])
        body.remove(dib)


def antes(i, armar):
    for e in frag(armar):
        B[i].addprevious(e)


def borrar(desde, hasta):
    for e in B[desde:hasta + 1]:
        body.remove(e)


def TAB(n, ruta, titulo=None):
    """Tabla de código n (numeración de TG.2.4): vuelve a leer el archivo del proyecto TG.2.2."""
    tbl = TABLAS[n - 1]
    if titulo:
        _leyenda(tbl.getprevious(), titulo)
    tbl.addprevious(frag(lambda d: d.codigo('x', leer(ruta)))[1])
    body.remove(tbl)


# ============================================================== portada, introducción y objetivos
for p in (B[0], B[1]):
    n = 0
    for t in p.iter(qn('w:t')):
        if t.text and 'RESTFUL' in t.text:
            t.text = t.text.replace('RESTFUL', 'SOAP')
            n += 1
        elif t.text and '10/12/2026' in t.text:
            t.text = t.text.replace('10/12/2026', '15/12/2026')
    assert n

R(25, ('TG.1.4', 'TG.1.2'), ('servicio web RESTful', 'servicio web SOAP'))
P(26, 'En el desarrollo de servicios SOAP con .NET, la lógica se organiza en contratos de servicio: interfaces marcadas con [ServiceContract] '
      'cuyas operaciones implementan las clases de servicio. A diferencia del patrón MVC tradicional de aplicaciones web, el servicio se centra en la '
      'Orientación a Servicios (SOA): el servidor actúa como un proveedor de funciones específicas que el cliente consume enviando mensajes XML '
      'dentro de un sobre SOAP, según el contrato que describe el WSDL.')
R(27, ('Los recursos se publican bajo la ruta /api y se documentan con Swagger (OpenAPI).',
       'Los siete servicios se publican como archivos .svc y cada uno expone su contrato WSDL en <servicio>.svc?wsdl.'))
R(28, ('ASP.NET Core Web API sobre el servidor web Kestrel (puerto 8197)', 'CoreWCF sobre ASP.NET Core y el servidor web Kestrel (puerto 8196)'),
  ('el mismo del servidor SOAP del TG.2.2', 'el mismo del servidor REST del TG.2.4'), ('por el mismo contrato JSON', 'por el mismo contrato SOAP'))
R(33, ('servicio RESTful .NET', 'servicio web SOAP .NET'))
P(36, 'Explicar el backend SOAP, sus siete servicios con 27 operaciones y los contratos WSDL que CoreWCF publica al ejecutar la aplicación.')
P(37, 'Explicar el inicio de sesión con tipo de usuario, el token con el rol en la cabecera SOAP token, la autorización por rol y por dueño en cada '
      'operación y los errores que se devuelven como SOAP Fault.')
R(39, ('consumo del servicio REST', 'consumo del servicio SOAP'))

# ============================================================== marco teórico
P(41, 'Servicios web SOAP y WSDL')
P(42, 'Un servicio web SOAP es, en esencia, un mecanismo que permite a distintos sistemas entenderse entre sí usando mensajes organizados en formato '
      'XML. Su gran fortaleza radica en su estructura formal: cada mensaje viaja dentro de un "sobre" (Envelope) que puede incluir un encabezado '
      '(Header), en este proyecto con el token de la sesión, y un cuerpo (Body) donde se lleva la información relevante de la consulta o de la '
      'respuesta. Cuando algo falla, el cuerpo lleva un elemento Fault con el motivo y el detalle del error.')
P(43, 'Para que esta comunicación funcione sin importar qué lenguaje o tecnología use cada equipo, SOAP se apoya en un contrato llamado WSDL. Este '
      'archivo XML funciona como el manual de instrucciones del servicio: explica exactamente qué datos puede recibir, qué respuestas entregará y en '
      'qué dirección conectarse. Gracias a esta regla clara, dos sistemas completamente diferentes pueden trabajar juntos sin necesidad de conocer '
      'cómo está construido el otro por dentro.')
R(46, ('en un servicio RESTful, HTTP es el medio que entrega la información, JSON es el formato común de los mensajes y la ruta de cada recurso '
       'indica cómo interactuar con el servicio', 'SOAP define el formato de los mensajes, HTTP es el medio que los entrega y el WSDL es el manual '
       'de uso que indica cómo interactuar con cada servicio'))
R(49, ('del servicio REST', 'del servicio SOAP'))
P(53, 'CoreWCF, ASP.NET Core y Kestrel')
P(54, 'ASP.NET Core es el framework web multiplataforma de Microsoft y Kestrel, el servidor web que incluye. CoreWCF es la versión de código abierto '
      'de Windows Communication Foundation (WCF) para .NET moderno: permite publicar servicios SOAP dentro de una aplicación ASP.NET Core con los '
      'mismos atributos de WCF. [ServiceContract] marca la interfaz del servicio, [OperationContract] cada operación, [FaultContract] el detalle de '
      'sus errores y [DataContract] las clases que viajan en el XML. El binding BasicHttpBinding usa SOAP 1.1 sobre HTTP, por lo que lo consumen '
      'clientes de cualquier lenguaje, y ServiceMetadataBehavior genera el WSDL de cada servicio a partir del código.')
P(55, 'WCF permite agregar comportamiento alrededor de las operaciones. Este proyecto usa un inspector de mensajes (IDispatchMessageInspector), que lee '
      'y valida el token de la cabecera SOAP antes de llegar a la operación, y un comportamiento de servicio (IServiceBehavior) en forma de atributo, '
      'que aplica ese inspector solo a los servicios protegidos. Las excepciones de negocio se convierten en FaultException, que CoreWCF envía como un '
      'SOAP Fault con su código y su mensaje. Del lado del cliente, los paquetes System.ServiceModel ofrecen ChannelFactory, que crea el canal hacia '
      'el servicio a partir de la misma interfaz del contrato.')
P(60, '.NET MAUI (Multi-platform App UI) permite crear aplicaciones nativas para Windows, Android, iOS y macOS desde un mismo código base. La variante '
      'Blazor Hybrid incrusta componentes Razor dentro de un control BlazorWebView, de modo que la interfaz se escribe con HTML, CSS y C#. El cliente '
      'de escritorio (Windows) usa la biblioteca de clases de Razor EurekaNube.Shared, que contiene las vistas, los controladores, los modelos y el '
      'cliente SOAP; el cliente móvil (Android) sigue el mismo patrón dentro de su propio proyecto. Cada aplicación lee el código QR a su manera: de '
      'una imagen con ZXing.Net en Windows y con la cámara mediante html5-qrcode en Android.')
R(61, ('llaman al servicio REST', 'llaman al servicio SOAP'))
R(67, ('(EXT-001 y EXT-002, con el código HTTP 503)', '(EXT-001 y EXT-002)'), ('por el contrato JSON', 'por el contrato SOAP'))
R(70, ('en la cabecera Authorization: Bearer de cada petición; un filtro de autorización lo valida antes de llegar a la acción y responde 401 si no es válido',
       'en la cabecera SOAP token de cada petición; un inspector de mensajes lo valida antes de llegar a la operación y responde un SOAP Fault con AUTH-003 si no es válido'),
  ('(AUTH-005, 403)', '(AUTH-005)'), ('(CTA-001, 404)', '(CTA-001)'))

# ============================================================== requisitos y base de datos
R(78, ('publica la API en el puerto 8197', 'publica los servicios SOAP en el puerto 8196'))
for n, f in enumerate(('01_crea_bd', '02_carga_datos', '03_usuario_app', '05_roles_usuarios_cliente', '06_pagos_qr', '07_agencias',
                       '08_consultas_v2'), 1):
    TAB(n, SQL + f + '.sql')

# ============================================================== servidor
P(132, 'En primer lugar, en Visual Studio 2026 se selecciona Crear un proyecto y se busca la plantilla ASP.NET Core Web API para C#, que sirve de base: '
       'de ella se eliminan el controlador de ejemplo y OpenAPI, porque los servicios se publican con CoreWCF.')
FIG(133, 'Selección de la plantilla de ASP.NET Core en Visual Studio')
R(136, ('WS_EUREKA_NUBE_DOTNET_REST', 'WS_EUREKA_NUBE_DOTNET_SOAP'), ('RESTFUL_BDDNUBE_DOTNET', 'SOAP_BDDNUBE_DOTNET'))
FIG(137, 'Nombre y ubicación del proyecto del servidor en Visual Studio')
P(140, 'Se selecciona .NET 10.0 como framework y sin autenticación; tampoco se usa HTTPS, ya que el servicio se publica por HTTP. La sección Kestrel de '
       'appsettings.json fija la dirección http://localhost:8196, la misma del perfil http de Properties/launchSettings.json, que al iniciar abre la '
       'página con los enlaces a los siete WSDL.')
R(144, ('del servidor SOAP del TG.2.2', 'del servidor REST del TG.2.4'))
R(148, ('En WS_EUREKA_NUBE_DOTNET_REST: Swashbuckle.AspNetCore 10.3.1 para Swagger y la referencia',
        'En WS_EUREKA_NUBE_DOTNET_SOAP: CoreWCF.Primitives y CoreWCF.Http 1.9.2, que publican los servicios SOAP, y la referencia'))
R(155, ('el servidor solo lleva Swashbuckle y la referencia al núcleo', 'el servidor solo lleva CoreWCF y la referencia al núcleo'),
  (' GenerateDocumentationFile publica en Swagger los comentarios /// de los controladores.', ''))
TAB(8, NUC + 'EurekaNube.Nucleo.csproj')
TAB(9, SRV + 'WS_EUREKA_NUBE_DOTNET_SOAP.csproj', 'WS_EUREKA_NUBE_DOTNET_SOAP.csproj')
R(163, ('Controladores (los controladores de la API, los cuerpos de las solicitudes, el filtro de errores y la página de inicio) y Seguridad (el filtro de '
        'autenticación)', 'Controladores (los contratos de los siete servicios y las fachadas que los implementan) y Seguridad (el inspector que '
        'autentica los mensajes)'))
FIG(164, 'Carpetas del núcleo EurekaNube.Nucleo y del proyecto del servidor')
P(167, 'Dentro de la carpeta Controladores se agregan las interfaces de los contratos y las clases de los servicios con Agregar > Nuevo elemento, '
       'escribiendo el nombre del archivo.')
FIG(168, 'Creación de un servicio SOAP con Agregar nuevo elemento', 'image12.png')
P(171, 'Se crean siete servicios con 27 operaciones en total: AutenticacionWS, público, para el inicio y el cierre de sesión; y, protegidos con el atributo '
       '[Protegido], CuentaWS (cuentas, movimientos y mis cuentas), TransaccionWS (depósitos, retiros y transferencias), ConversionWS (conversión de '
       'importes y de saldos), AgenciaWS (agencias, rutas y agencia más conveniente), ClienteWS (registro y consulta de clientes) y PagoQRWS '
       '(comercios, cobros QR, pagos, comprobantes e historial). Cada servicio tiene su interfaz y su clase, como en el TG.1.2, que se muestra en la '
       'figura; en esta versión las interfaces se agrupan en Contratos.cs y las clases en Fachadas.cs.')
FIG(172, 'Interfaces y clases de los servicios SOAP en el Explorador de soluciones', 'image13.png')
P(175, 'Se codifican los contratos en Contratos.cs. Cada interfaz lleva [ServiceContract] con el nombre del servicio y el namespace '
       'http://wservicios.controladores.monster.edu.ec/, y cada operación, [OperationContract] con su nombre en el WSDL, [FaultContract] con el detalle '
       'ErrorServicio y el elemento de respuesta return. Los nombres de las operaciones y de los parámetros son los mismos de los servidores Java. '
       'AutenticacionWS expone iniciarSesion, que recibe el tipo de usuario (EMPLEADO o CLIENTE), el usuario, la clave y el equipo y devuelve el token, '
       'su expiración, el rol y los datos del usuario, y cerrarSesion, que toma el token de la cabecera SOAP.')
TAB(10, SRV + 'Controladores/Contratos.cs', 'Contratos.cs')
P(179, 'Las clases de Fachadas.cs implementan los contratos y no tienen lógica de negocio: llaman al servicio del núcleo con la sesión que dejó el '
       'inspector de autenticación y arman la respuesta con la clase Respuestas, la misma que usa la fachada REST. CuentaWS expone consultarCuenta, '
       'consultarMovimientos y listarMisCuentas; TransaccionWS, depositar, retirar y transferir; ConversionWS, convertir y convertirSaldos; y AgenciaWS, '
       'listarAgencias, calcularRuta y agenciaMasConveniente. El empleado de cada movimiento sale de la sesión y nunca de la petición (el cliente opera '
       'como el empleado 9999, Internet). Los importes y las coordenadas son opcionales en el contrato (decimal?) para que sea el núcleo el que decida '
       'qué falta y responda DATA-001.')
TAB(11, SRV + 'Controladores/Fachadas.cs', 'Fachadas.cs')
P(183, 'ClienteWS expone registrarCliente, listarClientes y consultarCliente para el administrador, y PagoQRWS reúne las operaciones de comercios y '
       'cobros: listarEstablecimientos, registrarEstablecimiento y cambiarEstadoEstablecimiento; generarCobro, obtenerImagenCobro, consultarCobro (cobro '
       'leído del QR) y cancelarCobro; pagarCobro, que paga un cobro con la cuenta de origen y la claveIdempotencia generada por el cliente, sin recibir '
       'el importe; y consultarComprobante, historialPagos y cobrosRecibidos. El código del cobro se llama tokenQR para no confundirse con la cabecera '
       'token de la sesión.')
R(184, ('quedan nulos y no se envían en el JSON', 'quedan nulos y no se envían en el XML, y las listas viajan envueltas, por ejemplo '
        '<cuentas><cuenta>…</cuenta></cuentas>'))
TAB(12, NUC + 'Modelo/RespuestaDto.cs')
TAB(13, NUC + 'Modelo/Respuestas.cs')
P(192, 'Una clase importante es ManejadorAutenticacion.cs (carpeta Seguridad), que actúa como middleware de los servicios SOAP: es un '
       'IDispatchMessageInspector que lee el elemento token de la cabecera SOAP, lo valida con GestorToken y deja en las propiedades del mensaje la '
       'sesión del usuario con su rol; si no es válido, responde un SOAP Fault con el código AUTH-003 antes de llegar a la operación. El atributo '
       '[Protegido], un IServiceBehavior, registra este inspector en los seis servicios protegidos, salvo en su endpoint de metadatos (?wsdl).')
antes(195, lambda d: d.reusar_('Atributo [Protegido] en un servicio SOAP', agregar_imagen(d, 'image15.png')))
P(195, 'Program.cs configura la aplicación: carga conexion.json, appsettings.json y las variables de entorno con ConfiguracionNucleo; registra CoreWCF '
       'con AddServiceModelServices y AddServiceModelMetadata; publica los siete servicios con BasicHttpBinding (SOAP 1.1) en <servicio>.svc; activa el '
       'WSDL por HTTP, que usa el mismo host con el que se pidió (localhost, la IP del computador o la EC2); y muestra en la raíz una página con los '
       'enlaces a los siete WSDL.')
TAB(14, SRV + 'Seguridad/ManejadorAutenticacion.cs')
TAB(15, SRV + 'Program.cs')
R(204, ('El filtro se apoya', 'El inspector se apoya'), ('la web REST en el puerto 8199', 'la web SOAP en el puerto 8198'),
  ('(Qr:UrlsAceptadas, la web SOAP del TG.2.2) y los orígenes de CORS se leen', '(Qr:UrlsAceptadas, la web REST del TG.2.4) se leen'),
  ('puerto 8198), las webs', 'puerto 8198) y las webs'))
TAB(16, NUC + 'Seguridad/Seguridad.cs')
TAB(17, SRV + 'appsettings.json')
R(211, ('(si no, AUTH-005, que se responde con 403)', '(si no, AUTH-005)'), ('se responde con CTA-001 y 404, igual', 'se responde con CTA-001, igual'))
TAB(18, NUC + 'Servicios/ServiciosBancarios.cs')
P(215, 'Los errores viajan como un SOAP Fault con el detalle ErrorServicio {codigo, mensaje}. La clase Fachada de Fachadas.cs ejecuta cada operación y '
       'convierte la ExcepcionServicio del núcleo en FaultException<ErrorServicio>; cualquier otro error se registra en el log y se responde como '
       'SYS-001. Los códigos son: AUTH-001 (usuario o contraseña incorrectos), AUTH-002 (usuario no activo), AUTH-003 (sesión inválida o expirada), '
       'AUTH-004 (demasiados intentos fallidos) y AUTH-005 (rol sin permiso); DATA-001 (datos incompletos o con formato inválido); CTA-001 (la cuenta no '
       'existe o es ajena) y CTA-002; MOV-001 a MOV-004 para las reglas de los movimientos; CNV-001 (moneda no admitida); AGE-001 (agencia inexistente o '
       'inactiva); QR-001 (código QR inválido o inexistente), QR-002 (cobro expirado), QR-003 (comercio no activo) y QR-004 (cobro ya pagado o '
       'cancelado); CLI-001 (datos del cliente inválidos) y CLI-002 (cliente o usuario duplicado); EXT-001 (servicio de tasas no disponible) y EXT-002 '
       '(servicio de rutas no disponible); y SYS-001 (servicio o base de datos no disponible).')
TAB(19, NUC + 'Modelo/CodigoError.cs')
TAB(20, NUC + 'Modelo/ExcepcionServicio.cs')
# ManejadorErrores.cs (tabla 21) no existe en SOAP: su trabajo lo hace la clase Fachada
body.remove(TABLAS[20].getprevious())
body.remove(TABLAS[20])
R(226, ('la API arranca igual', 'el servidor arranca igual'))
TAB(22, SRV + 'conexion.json.example')
TAB(23, NUC + 'Datos/Contexto.cs')
TAB(24, NUC + 'Datos/EurekaBankContext.Operaciones.cs')
TAB(25, NUC + 'Servicios/Validacion.cs')
TAB(26, NUC + 'Integracion/Integraciones.cs')
TAB(27, NUC + 'Servicios/ServiciosMashup.cs')
TAB(28, NUC + 'Servicios/ServicioPagoQR.cs')
TAB(29, NUC + 'Servicios/ServiciosClientes.cs')
P(258, 'Con el túnel SSM abierto y conexion.json configurado, se ejecuta WS_EUREKA_NUBE_DOTNET_SOAP con Iniciar en Visual Studio o, desde la raíz del TG, '
       'con dotnet build SOAP_BDDNUBE_DOTNET.slnx y dotnet run --project "04. SERVIDOR\\WS_EUREKA_NUBE_DOTNET_SOAP". En http://localhost:8196/ se '
       'comprueban los enlaces a los siete contratos: AutenticacionWS.svc?wsdl, CuentaWS.svc?wsdl, TransaccionWS.svc?wsdl, ConversionWS.svc?wsdl, '
       'AgenciaWS.svc?wsdl, ClienteWS.svc?wsdl y PagoQRWS.svc?wsdl. Las pruebas del proyecto EurekaNube.Pruebas, por ejemplo PruebaLoginRoles, '
       'PruebaPermisos, PruebaConversionSOAP, PruebaAgencias y PruebaCobroQR, se ejecutan con dotnet run --project "04. SERVIDOR\\EurekaNube.Pruebas" -- '
       '<Prueba> y terminan con el mensaje PRUEBA APROBADA.')
FIG(259, 'Contrato WSDL de un servicio publicado por el servidor', 'image16.png')

# ============================================================== cliente consola
R(265, ('RESTFUL_BDDNUBE_DOTNET', 'SOAP_BDDNUBE_DOTNET'))
R(269, ('Eureka_ClienteConsola_Nube_REST_GR3', 'Eureka_ClienteConsola_Nube_GR3'))
FIG(270, 'Nombre y ubicación del proyecto del cliente consola')
R(273, ('acceso al servicio REST', 'contrato y acceso al servicio SOAP'))
R(277, ('que leen la URL del servidor desde appsettings.json; las llamadas HTTP y el JSON usan HttpClient y System.Text.Json, que ya vienen en .NET.',
        'que leen la URL del servidor desde appsettings.json, y System.ServiceModel.Http y System.ServiceModel.Primitives 10.1.0, el cliente WCF de .NET '
        'que envía los sobres SOAP.'), ('Eureka_ClienteConsola_Nube_REST_GR3.dll', 'Eureka_ClienteConsola_Nube_GR3.dll'))
TAB(30, CON + 'Eureka_ClienteConsola_Nube_GR3.csproj', 'Eureka_ClienteConsola_Nube_GR3.csproj')
P(282, 'La carpeta servicio contiene ContratoWSEureka.cs, la copia de los siete contratos del servidor (las mismas interfaces de Contratos.cs, con los '
       'atributos de System.ServiceModel), y ClienteWSEureka, la única clase que conoce SOAP: crea un ChannelFactory con BasicHttpBinding por cada '
       'servicio, agrega el token en la cabecera SOAP token, guarda la sesión activa con el rol y convierte cada SOAP Fault en ErrorServicioModelo con su '
       'código. Los datos se leen con las clases de DatosContrato.cs, escritas con [DataContract] igual que en el WSDL. La URL del servidor se toma del '
       'argumento --url, de la variable de entorno Eureka_Servidor__Url o, si no se indica, de Servidor:Url en appsettings.json (http://localhost:8196).')
TAB(31, CON + MON + 'servicio/ClienteWSEureka.cs', 'ClienteWSEureka.cs')
TAB(32, CON + MON + 'modelo/DatosContrato.cs')
TAB(33, CON + 'appsettings.json')
R(293, ('los DTO del JSON', 'los DTO del contrato SOAP'))
for n, f in ((34, 'LoginMenuVista'), (35, 'CuentaConversionAgenciaVista'), (36, 'ClientePagoQRVista'), (37, 'MensajesVista')):
    TAB(n, CON + MON + f'vista/{f}.cs')
R(309, ('con el cliente REST', 'con el cliente SOAP'), ('PruebaConsolaREST', 'PruebaConsolaSOAP'))
TAB(38, CON + MON + 'controlador/Controladores.cs')
TAB(39, CON + 'Program.cs')
R(317, ('WS_EUREKA_NUBE_DOTNET_REST', 'WS_EUREKA_NUBE_DOTNET_SOAP'), ('Eureka_ClienteConsola_Nube_REST_GR3', 'Eureka_ClienteConsola_Nube_GR3'))

# ============================================================== cliente de escritorio
R(335, ('consume las rutas REST del servidor', 'consume los servicios SOAP del servidor'),
  ('(modelo, servicio REST, controladores y pantallas Razor con el diseño Azul), que también reutiliza el cliente móvil, y',
   '(modelo, servicio SOAP, controladores y pantallas Razor con el diseño Azul), y'))
R(337, ('RESTFUL_BDDNUBE_DOTNET', 'SOAP_BDDNUBE_DOTNET'))
R(347, ('http://localhost:8197', 'http://localhost:8196'))
TAB(40, DES + 'Resources/Raw/appsettings.json')
R(352, ('ec.edu.monster.eurekanube.escritorio.rest', 'ec.edu.monster.eurekanube.escritorio'))
TAB(41, DES + 'EurekaNube.Desktop.csproj')
R(359, ('RESTFUL_BDDNUBE_DOTNET', 'SOAP_BDDNUBE_DOTNET'), ('MonsterBuild\\TG.2.4', 'MonsterBuild\\TG.2.2'))
TAB(42, '04. CLIESC/Directory.Build.props')
R(368, ('y ServicioEurekaRest, su implementación y única clase que conoce HTTP y JSON: llama a las rutas /api, envía el token en la cabecera '
        'Authorization: Bearer y convierte cada error JSON {estado, codigo, mensaje} en ErrorServicioModelo con su código. Es la misma lógica que '
        'ClienteRESTEureka de la consola',
        'ContratoWSEureka.cs, la copia de los siete contratos, y ServicioEurekaSoap, la implementación de la interfaz y única clase que conoce SOAP: crea '
        'un ChannelFactory por servicio, envía el token en la cabecera SOAP token y convierte cada SOAP Fault en ErrorServicioModelo con su código. Es la '
        'misma lógica que ClienteWSEureka de la consola'),
  ('en el TG.2.2 se registra la implementación SOAP', 'en el TG.2.4 se registra la implementación REST'), ('con los DTO del JSON', 'con los DTO del contrato'))
TAB(43, SHA + MON + 'servicio/ServicioEurekaSoap.cs', 'ServicioEurekaSoap.cs (EurekaNube.Shared)')
TAB(44, SHA + MON + 'servicio/IServicioEureka.cs')
TAB(45, SHA + MON + 'servicio/ILectorQR.cs')
TAB(46, DES + 'Platforms/Windows/LectorQRImagen.cs')
TAB(47, SHA + MON + 'vista/LoginVista.razor')
TAB(48, SHA + MON + 'vista/TransaccionVista.razor')
TAB(49, SHA + MON + 'vista/AgenciasVista.razor')
TAB(50, SHA + 'wwwroot/js/mapa.js')
TAB(51, SHA + MON + 'vista/PagarQRVista.razor')
for n, f in enumerate(('LoginControlador', 'MenuControlador', 'TransaccionControlador', 'ControladorBase', 'AgenciaControlador',
                       'PagoQRControlador'), 52):
    TAB(n, SHA + MON + f'controlador/{f}.cs')
R(419, ('ServicioEurekaRest', 'ServicioEurekaSoap'), ('respecto del escritorio SOAP del TG.2.2', 'respecto del escritorio REST del TG.2.4'))
TAB(58, DES + 'MauiProgram.cs')
R(424, ('WS_EUREKA_NUBE_DOTNET_REST', 'WS_EUREKA_NUBE_DOTNET_SOAP'))

# ============================================================== cliente móvil (proyecto con su propio MVC)
P(456, 'El cliente móvil es una aplicación .NET MAUI Blazor Hybrid para Android desarrollada en Visual Studio. Sigue el mismo patrón MVC que los demás '
       'clientes, con el modelo, el servicio SOAP, los controladores y las pantallas Razor dentro de ec/edu/monster en el propio proyecto '
       'EurekaNube.Mobile, y arma los sobres SOAP directamente sobre HttpClient, por lo que no necesita los paquetes de WCF. Aprovecha lo propio del '
       'teléfono: lee el código QR con la cámara mediante html5-qrcode y toma el origen de la ruta con el GPS. Ofrece el mismo inicio de sesión con '
       'selector y el mismo menú por rol: clientes, comercios y cobros QR para el administrador; consultas y transacciones para el cajero; y mis cuentas, '
       'transferencias, conversión, agencias en un mapa Leaflet con la ruta que calcula el servidor, pago con QR, historial y comprobantes para el '
       'cliente.')
R(458, ('RESTFUL_BDDNUBE_DOTNET', 'SOAP_BDDNUBE_DOTNET'))
P(471, 'En EurekaNube.Mobile.csproj se deja solo el destino Android y los paquetes de MAUI y BlazorWebView; el icono y la pantalla de inicio usan el azul '
       'de acción #1D56CC y los archivos de Resources/Raw se declaran como MauiAsset. La URL del servidor se toma de urlServidor en '
       'Resources/Raw/servidor.json (http://localhost:8196/); en el emulador de Android, adb reverse tcp:8196 tcp:8196 redirige ese puerto al localhost del '
       'computador. Como la ruta de la carpeta del grupo es tan larga que aapt2 no puede abrir los archivos de obj, Directory.Build.props envía bin y obj '
       'a %LOCALAPPDATA%\\MonsterBuild\\TG.2.2, igual que en el escritorio.')
TAB(59, MOV + 'EurekaNube.Mobile.csproj')
TAB(60, MOV + 'Resources/Raw/servidor.json', 'servidor.json')
TAB(61, '04. CLIMOV/Directory.Build.props')
TAB(62, MOV + 'Platforms/Android/AndroidManifest.xml')
TAB(63, MOV + 'Platforms/Android/Resources/xml/network_security_config.xml')
TAB(64, MOV + 'Platforms/Android/MainActivity.cs')
P(494, 'Dentro de ec/edu/monster se crean las carpetas modelo, servicio, controlador y vista (con la subcarpeta componentes), y en wwwroot los recursos: '
       'css/eureka.css, las fuentes Plus Jakarta Sans, la imagen fotoLogin.jpg y los scripts js/mapa.js y js/lectorqr.js. Fuera del MVC quedan '
       'MauiProgram.cs, App y MainPage, que aloja la BlazorWebView, wwwroot/index.html, Resources/Raw/servidor.json y, en Platforms/Android, el '
       'manifiesto, MainActivity y ClienteChromeCamara. La figura muestra la organización general de un proyecto .NET MAUI Blazor Hybrid para Android.')
FIG(495, 'Estructura de un proyecto .NET MAUI Blazor Hybrid para Android', 'image32.png')
P(498, 'La carpeta servicio contiene ClienteSoap, la única clase que conoce el protocolo: arma el sobre SOAP 1.1 con la cabecera token, lo envía por POST a '
       '<servicio>.svc con la SOAPAction de la operación, lee el elemento return de la respuesta y convierte el SOAP Fault en ErrorServicioModelo con su '
       'código; al leer el XML prohíbe las DTD para evitar ataques XXE. Sobre ella se apoya una clase por servicio del WSDL: AutenticacionSoapService, '
       'CuentaSoapService, TransaccionSoapService, ConversionSoapService, AgenciaSoapService, ClienteSoapService y PagoQRSoapService, que arman los '
       'parámetros y convierten la respuesta en los modelos. Son las mismas clases del cliente web. Se muestran ClienteSoap y los servicios de '
       'autenticación y de pagos.')
TAB(65, MOV + MON + 'servicio/ClienteSoap.cs', 'ClienteSoap.cs')
TAB(66, MOV + MON + 'servicio/AutenticacionSoapService.cs', 'AutenticacionSoapService.cs')
antes(505, lambda d: d.codigo('PagoQRSoapService.cs', leer(MOV + MON + 'servicio/PagoQRSoapService.cs')))
P(506, 'MauiProgram registra los servicios de la aplicación: OpcionesCliente con la URL de servidor.json y el nombre del dispositivo, un HttpClient con 30 '
       'segundos de espera, ClienteSoap, los siete servicios SOAP y EstadoSesion, que guarda la sesión activa entre pantallas.')
TAB(67, MOV + 'MauiProgram.cs')
P(511, 'En la carpeta controlador hay un controlador por pantalla y la clase Validacion, con las reglas de formato. Extienden ControladorBase, que descarta '
       'las respuestas que lleguen después de cerrar la vista; las llamadas al servidor son asíncronas y no bloquean la interfaz. Si el servidor responde '
       'AUTH-003 se vuelve al inicio de sesión, y cualquier otro error se muestra con su código. AgenciaControlador calcula la ruta desde la ubicación del '
       'teléfono, un punto conocido de Quito, un toque en el mapa o unas coordenadas escritas a mano, y PagoQRControlador genera una sola vez la clave de '
       'idempotencia de cada pago y la reutiliza si se reintenta.')
P(513, 'En la carpeta vista se crean las pantallas Razor: LoginVista, MenuVista, CuentaVista, MisCuentasVista, TransaccionVista, ConversionVista, '
       'AgenciaVista, ClienteVista, ComercioVista, CobrosVista, PagoQRVista, HistorialVista y ComprobanteVista, con la paleta Azul y los componentes '
       'reutilizables de la carpeta componentes. El archivo wwwroot/index.html carga la hoja de estilos css/eureka.css, Leaflet y html5-qrcode; MainPage.xaml '
       'aloja la BlazorWebView con el componente Rutas, que muestra el inicio de sesión y navega entre las pantallas, y App.xaml.cs crea la ventana única y '
       'cierra la sesión en el servidor al salir. El script js/lectorqr.js lee el QR con la cámara o desde una foto y avisa a la vista; como la cámara se '
       'abre dentro de la BlazorWebView, ClienteChromeCamara pide el permiso de Android y se lo concede a la vista web. Se muestran la vista de acceso y la '
       'del pago con QR, y los archivos que las alojan.')
P(524, 'Con el túnel SSM abierto y el servidor WS_EUREKA_NUBE_DOTNET_SOAP en ejecución, se ejecuta EurekaNube.Mobile desde Visual Studio eligiendo un '
       'emulador Android como destino. Antes se ejecuta adb reverse tcp:8196 tcp:8196, para que el localhost del emulador llegue al del computador; también '
       'se puede usar http://10.0.2.2:8196/ en servidor.json. Para un celular físico conectado a la misma red, se cambia urlServidor en servidor.json por la '
       'IP del computador, se agrega esa IP en network_security_config.xml y se configura Kestrel para escuchar en la red. Se elige Empleado o Cliente y se '
       'ingresa, por ejemplo, con MONSTER o alan y la clave MONSTER9; al pagar con QR la aplicación pide el permiso de la cámara, y al usar la ubicación '
       'actual, el de ubicación.')

# ============================================================== cliente web
R(548, ('RESTFUL_BDDNUBE_DOTNET', 'SOAP_BDDNUBE_DOTNET'))
R(556, ('HttpClient, System.Text.Json, la autenticación por cookie', 'HttpClient, LINQ to XML, la autenticación por cookie'))
TAB(71, WEB + 'EurekaNube.Web.csproj')
R(560, ('http://localhost:8199', 'http://localhost:8198'), ('servidor REST (http://localhost:8197)', 'servidor SOAP (http://localhost:8196)'))
TAB(72, WEB + 'appsettings.json')
TAB(73, WEB + 'Program.cs')
P(574, 'La carpeta servicio contiene ClienteSoap, la única clase de la web que conoce el protocolo, y los siete servicios SOAP (AutenticacionSoapService, '
       'CuentaSoapService, TransaccionSoapService, ConversionSoapService, AgenciaSoapService, ClienteSoapService y PagoQRSoapService), los mismos archivos '
       'del cliente móvil: ClienteSoap arma el sobre con la cabecera token y convierte el SOAP Fault en ErrorServicioModelo, y cada servicio arma los '
       'parámetros de sus operaciones y lee el XML de la respuesta en los modelos. Como ClienteSoap, AutenticacionSoapService y PagoQRSoapService ya se '
       'mostraron en el cliente móvil, aquí se muestran los servicios de cuentas, transacciones y agencias. La carpeta modelo contiene SesionModelo, los '
       'modelos de cuentas, movimientos, transacciones, conversiones, agencias, clientes, comercios, cobros y pagos, y PantallasModelo con los datos de cada '
       'vista; la carpeta vista contiene Formato, Componentes, Iconos y Mapa, que dan formato a los importes, arman las fichas y convierten las agencias y la '
       'ruta en los datos que dibuja el mapa.')
TAB(74, WEB + MON + 'servicio/CuentaSoapService.cs', 'CuentaSoapService.cs')
for n, f in enumerate(('ControladorBase', 'MenuControlador', 'LoginControlador', 'TransaccionControlador', 'CuentaControlador', 'AgenciaControlador',
                       'PagoQRControlador'), 75):
    TAB(n, WEB + MON + f'controlador/{f}.cs')
for n, f in enumerate(('login', 'transacciones', 'agencias', 'pagoqr'), 82):
    TAB(n, WEB + MON + f'vista/{f}.cshtml')
TAB(86, WEB + 'wwwroot/js/mapa.js')
TAB(87, WEB + 'wwwroot/js/lectorqr.js')
R(622, ('WS_EUREKA_NUBE_DOTNET_REST', 'WS_EUREKA_NUBE_DOTNET_SOAP'), ('http://localhost:8199/', 'http://localhost:8198/'))

# ============================================================== conclusiones, recomendaciones y referencias
R(644, ('backend RESTful .NET', 'backend SOAP .NET'))
P(646, 'Los clientes consumen los mismos contratos WSDL con técnicas distintas: la consola y el escritorio usan el cliente WCF de .NET (ChannelFactory) con '
       'una copia del contrato, mientras que la web y la aplicación Android arman y leen los sobres SOAP directamente con HttpClient, lo que confirma la '
       'interoperabilidad del servicio. Los mapas y la lectura de los códigos QR se resuelven en cada cliente con Leaflet, ZXing.Net y html5-qrcode.')
P(648, 'El uso de CoreWCF permitió llevar los servicios del TG.1.2 a la nueva versión conservando los contratos, la generación automática de los WSDL y los '
       'mensajes SOAP 1.1, y el inspector de mensajes y la clase Fachada dieron a todas las operaciones la misma autenticación y el mismo formato de error. '
       'EF Core con Database First sobre la base en AWS RDS, accesible solo por el túnel SSM, permitió compartir un mismo núcleo con el servidor REST y que '
       'todo el grupo trabajara sobre los mismos datos sin exponer la base a internet.')
P(659, 'CoreWCF: CoreWCF. (s. f.). CoreWCF. https://github.com/CoreWCF/CoreWCF')
P(660, 'Inspectores de mensajes: Microsoft. (s. f.). Message Inspectors. Microsoft Learn. '
       'https://learn.microsoft.com/dotnet/framework/wcf/samples/message-inspectors')
P(662, 'SOAP: World Wide Web Consortium (W3C). (2000). Simple Object Access Protocol (SOAP) 1.1. W3C Note. '
       'https://www.w3.org/TR/2000/NOTE-SOAP-20000508/')
P(663, 'WSDL: World Wide Web Consortium (W3C). (2001). Web Services Description Language (WSDL) 1.1. W3C Note. '
       'https://www.w3.org/TR/2001/NOTE-wsdl-20010315')
P(671, 'Cliente WCF: .NET Foundation. (s. f.). WCF Client Libraries. https://github.com/dotnet/wcf')
P(678, 'ZXing.Net: Jahn, M. (s. f.). ZXing.Net. https://github.com/micjahn/ZXing.Net')
B[678].addnext(etree.fromstring(etree.tostring(B[678])))
next(B[678].getnext().iter(qn('w:t'))).text = 'html5-qrcode: Mebjas. (s. f.). html5-qrcode. https://github.com/mebjas/html5-qrcode'

# ============================================================== textos y leyendas sueltos
R(50, ('los componentes Razor que comparten los clientes de escritorio y móvil', 'los componentes Razor de los clientes de escritorio y móvil'))
R(82, ('y, en la web, las librerías Leaflet y html5-qrcode', 'y, en la web y el móvil, las librerías Leaflet y html5-qrcode'))
FIG(87, 'Conexión local a SQL Server y verificación de las 15 tablas')
FIG(149, 'Paquetes NuGet del núcleo y de la solución')
FIG(274, 'Carpetas del cliente consola')
R(342, ('La biblioteca solo depende del paquete Microsoft.AspNetCore.Components.Web 10.0.16 y no usa',
        'La biblioteca depende de los paquetes Microsoft.AspNetCore.Components.Web 10.0.16, para los componentes Razor, y System.ServiceModel.Http y '
        'System.ServiceModel.Primitives 10.1.0, los mismos del cliente SOAP de la consola, y no usa'),
  ('como leer un QR de una imagen o con la cámara, entra', 'como leer un QR de una imagen, entra'))
R(465, ('cliente_movil_rest_eureka_nube_dotnet', 'cliente_movil_eureka_nube_dotnet'))
R(482, ('INTERNET, ACCESS_NETWORK_STATE y CAMERA, que usa el escáner del QR, la cámara como característica opcional y',
        'INTERNET y ACCESS_NETWORK_STATE, CAMERA para el lector del QR y los de ubicación para la ruta a una agencia, con la cámara y la ubicación como '
        'características opcionales, y'))
antes(512, lambda d: [d.codigo(f'{c}.cs (móvil)', leer(MOV + MON + f'controlador/{c}.cs'))
                      for c in ('ControladorBase', 'LoginControlador', 'AgenciaControlador', 'PagoQRControlador')])
antes(514, lambda d: [d.codigo('LoginVista.razor (móvil)', leer(MOV + MON + 'vista/LoginVista.razor')),
                      d.codigo('PagoQRVista.razor (móvil)', leer(MOV + MON + 'vista/PagoQRVista.razor')),
                      d.codigo('js/lectorqr.js (móvil)', leer(MOV + 'wwwroot/js/lectorqr.js')),
                      d.codigo('ClienteChromeCamara.cs', leer(MOV + 'Platforms/Android/ClienteChromeCamara.cs'))])
TAB(68, MOV + 'wwwroot/index.html')
TAB(69, MOV + 'MainPage.xaml')
TAB(70, MOV + 'App.xaml.cs')
R(546, ('puerto 8199', 'puerto 8198'),
  ('el servicio consume la API REST con ServicioEurekaRest, la misma lógica del cliente de escritorio',
   'el servicio consume el servidor SOAP con ClienteSoap, la misma clase del cliente móvil'))
FIG(553, 'Nombre y ubicación del proyecto del cliente web')
R(565, ('registra OpcionesCliente con la URL del servidor y ServicioEurekaRest como IServicioEureka;',
        'registra OpcionesCliente con la URL del servidor, un HttpClient con 30 segundos de espera, ClienteSoap y los siete servicios SOAP;'),
  ('Las cookies llevan nombres propios para poder tener abierta a la vez la web SOAP del TG.2.2 en el puerto 8198.',
   'La cookie se llama EurekaNube.Sesion, un nombre distinto del de la web REST del TG.2.4, para poder tener abiertas las dos a la vez.'))
antes(578, lambda d: [d.codigo(f'{s}.cs', leer(WEB + MON + f'servicio/{s}.cs')) for s in ('TransaccionSoapService', 'AgenciaSoapService')])
R(650, ('en el appsettings.json de la consola, del escritorio, del móvil y de la web (o el argumento --url y la variable Eureka_Servidor__Url)',
        'en el appsettings.json de la consola, del escritorio y de la web, y urlServidor en el servidor.json del móvil (en la consola también sirven el '
        'argumento --url y la variable Eureka_Servidor__Url)'))
R(651, ('y actualizar los cuatro clientes cuando cambien las rutas o los campos del contrato JSON',
        'y actualizar los cuatro clientes cuando cambien las operaciones o los parámetros de los WSDL'))


def cerrar():
    # Numeración de figuras y tablas (valor guardado de los campos SEQ; Word los recalcula después)
    cuenta = {'Ttulo4': 0, 'Ttulo5': 0}
    for p in body.findall(qn('w:p')):
        s = p.find(f'{qn("w:pPr")}/{qn("w:pStyle")}')
        s = s.get(qn('w:val')) if s is not None else ''
        if s not in cuenta or not texto(p).strip():
            continue
        cuenta[s] += 1
        sep = False
        for r in p.findall(qn('w:r')):
            fc = r.find(qn('w:fldChar'))
            if fc is not None:
                sep = fc.get(qn('w:fldCharType')) == 'separate'
            elif sep and r.find(qn('w:t')) is not None:
                r.find(qn('w:t')).text = str(cuenta[s])
                sep = False
    # Quitar las imágenes de la plantilla que ya no se usan
    usados = set(re.findall(r'"(rId\d+)"', etree.tostring(doc.element, encoding='unicode')))
    for rid, rel in list(doc.part.rels.items()):
        if rel.reltype.endswith('/image') and rid not in usados:
            doc.part.rels.pop(rid)
    doc.core_properties.title = 'Manual de configuración sistema EurekaBank con SOAP y BDD en la nube en .NET'
    doc.save(sys.argv[3])
    print('OK', sys.argv[3], '| figuras:', cuenta['Ttulo4'], '| tablas:', cuenta['Ttulo5'])


cerrar()
