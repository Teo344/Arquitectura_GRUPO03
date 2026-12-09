"""Genera el ERS de EurekaBank v2 .NET (BDD en la nube) para TG.2.2 (SOAP) y TG.2.4 (REST).

Uso:  python -X utf8 ers_tg2net.py            (genera los dos)
      python -X utf8 ers_tg2net.py SOAP|REST

Plantilla de formato: el ERS de TG.1.2 (misma estructura que la de TG.1.1 que usa ers_tg2.py). El contenido sigue
el orden acordado: 1) plataforma de BDD en la nube y despliegue (RC-01..08), 2) funciones anteriores (RF-01..07),
3) funciones nuevas del taller Mashup .NET (RF-08..23). Contrato: PARCIAL2/README_EUREKABANK_DOTNET_BDDNUBE.md
Decisiones del usuario (2026-12-08): el actor de la nube se llama "Operador de la nube" (Administrador es el rol del
banco), el despliegue en EC2 + IIS va dentro del grupo RC y el dueño de un comercio es una condición del Cliente.
"""
import copy
import sys
from pathlib import Path

import docx
from docx.oxml.ns import qn

sys.path.insert(0, str(Path(__file__).parent))
from docclon import Plantilla, _el, estilo, poner_imagen, reemplazar_en_parrafos, texto  # noqa: E402
from ers_tg2 import _construir, ficha, rnf  # noqa: E402

REPO = Path(__file__).resolve().parents[3]
PLANTILLA = REPO / 'PARCIAL1/TG.1.2. PAO202651_EUREKA_BDDLOCAL_SOAP_DOTNET_NRC36884_GR03/01. UML/01 ERS/ERS_EUREKA_SOAP_DOTNET_BDDLOCAL_GR03.docx'
DESTINO = {
    'SOAP': REPO / 'PARCIAL2/TG.2.2. PAO202651_EUREKA_BDDNUBE_SOAP_DOTNET_NRC36884_GR03/01. UML/01 ERS/ERS_EUREKA_SOAP_DOTNET_BDDNUBE_GR03.docx',
    'REST': REPO / 'PARCIAL2/TG.2.4. PAO202651_EUREKA_BDDNUBE_RESTFUL_DOTNET_NRC36884_GR03/01. UML/01 ERS/ERS_EUREKA_RESTFUL_DOTNET_BDDNUBE_GR03.docx',
}
# PNG de revisión de los diagramas .NET (los dejarán los scripts *_tg2net; si aún no existen, queda el marcador)
REVISION_NET = {'SOAP': REPO / 'HERRAMIENTAS_MANUALES/herramientas/powerdesigner/tmp/revision/TG22',
                'REST': REPO / 'HERRAMIENTAS_MANUALES/herramientas/powerdesigner/tmp/revision/TG24'}
FECHA = '08/12/2026'
OPERADOR = 'Operador de la nube'

# ---------------------------------------------------------------------------------------------
# Datos comunes
# ---------------------------------------------------------------------------------------------
RC = [  # código, caso de uso, requisito
    ('RC-01', 'Iniciar sesión en AWS', 'El operador debe autenticarse en la cuenta AWS del grupo (proyecto con invitación) mediante aws login antes de operar la infraestructura.'),
    ('RC-02', 'Consultar estado de la infraestructura', 'El sistema debe informar si la EC2 puente, la instancia RDS grupo03-mssql y la EC2 de publicación grupo03-iis están encendidas, apagadas o en transición.'),
    ('RC-03', 'Encender y apagar la base de datos', 'El sistema debe encender la RDS y la EC2 puente bajo demanda, esperar a que estén disponibles y apagarlas al terminar; además se apagan solas a las 23:00.'),
    ('RC-04', 'Abrir el túnel SSM', 'El sistema debe abrir un túnel cifrado de AWS Systems Manager a través de la EC2 puente que publique la RDS privada en 127.0.0.1,1434.'),
    ('RC-05', 'Cargar y verificar la base de datos', 'El operador debe ampliar la base eurekabank con los scripts 05 a 07 (roles, usuarios cliente, pagos QR y agencias) y verificar los conteos y el cuadre con los scripts 04 y 08.'),
    ('RC-06', 'Configurar la conexión del servidor', 'El servidor debe leer la cadena de conexión de conexion.json, conectarse a la RDS por el túnel con el usuario eureka mediante Entity Framework Core y comprobar la conexión.'),
    ('RC-07', 'Publicar en EC2 con IIS', 'El operador debe publicar el servidor %s y la web MVC en la EC2 Windows grupo03-iis con IIS y el .NET 10 Hosting Bundle, accesibles por HTTPS.'),
    ('RC-08', 'Configurar la conexión de producción', 'La aplicación publicada debe conectarse al endpoint privado de la RDS (puerto 1433) con la cadena en una variable de entorno; la RDS solo acepta a la EC2 y la EC2 entra al apagado nocturno.'),
]
RF_ANT = [
    ('RF-01', 'Iniciar sesión', 'El sistema debe validar las credenciales del empleado (SHA-256, con su rol ADMINISTRADOR o CAJERO) o del cliente (BCrypt) según el tipo de usuario y emitir un token de sesión con el rol.', 'Administrador, Cajero, Cliente'),
    ('RF-02', 'Cerrar sesión', 'El sistema debe invalidar el token y registrar la salida.', 'Administrador, Cajero, Cliente'),
    ('RF-03', 'Consultar cuenta', 'El sistema debe devolver los datos de una cuenta; el cliente solo puede consultar sus propias cuentas.', 'Administrador, Cajero, Cliente'),
    ('RF-04', 'Consultar movimientos', 'El sistema debe devolver el historial de movimientos de una cuenta.', 'Administrador, Cajero, Cliente'),
    ('RF-05', 'Registrar depósito', 'El sistema debe registrar un depósito en ventanilla y devolver el nuevo saldo.', 'Cajero'),
    ('RF-06', 'Registrar retiro', 'El sistema debe registrar un retiro en ventanilla con fondos suficientes y devolver el nuevo saldo.', 'Cajero'),
    ('RF-07', 'Registrar transferencia', 'El sistema debe transferir un importe entre dos cuentas de la misma moneda en una sola transacción; el cliente solo desde una cuenta propia.', 'Cajero, Cliente'),
]
RF_NUE = [
    ('RF-08', 'Consultar mis cuentas', 'El sistema debe listar las cuentas del cliente autenticado con su saldo y el total por moneda.', 'Cliente'),
    ('RF-09', 'Convertir moneda', 'El sistema debe convertir un importe entre dos monedas ISO 4217 consultando la API Frankfurter desde el servidor.', 'Administrador, Cajero, Cliente'),
    ('RF-10', 'Convertir saldos', 'El sistema debe mostrar el equivalente de los saldos del cliente en la moneda elegida.', 'Cliente'),
    ('RF-11', 'Consultar agencias', 'El sistema debe listar las agencias activas con su ubicación, horario y servicios.', 'Administrador, Cajero, Cliente'),
    ('RF-12', 'Calcular ruta a una agencia', 'El sistema debe calcular con OSRM las rutas desde un punto de origen hasta una agencia e indicar la más rápida y la más corta.', 'Administrador, Cajero, Cliente'),
    ('RF-13', 'Recomendar agencia más conveniente', 'El sistema debe recomendar la agencia activa de menor tiempo de viaje desde una ubicación, usando la matriz de OSRM (table).', 'Administrador, Cajero, Cliente'),
    ('RF-14', 'Registrar cliente', 'El sistema debe registrar un cliente con sus datos personales y su usuario de banca en línea.', 'Administrador'),
    ('RF-15', 'Consultar clientes', 'El sistema debe listar los clientes con un filtro y mostrar el detalle de uno con sus cuentas.', 'Administrador'),
    ('RF-16', 'Administrar comercios', 'El sistema debe listar, registrar y activar o desactivar los comercios que cobran con QR.', 'Administrador'),
    ('RF-17', 'Generar cobro QR', 'El sistema debe generar un cobro QR dinámico (importe, concepto y vigencia) para un comercio activo y su imagen PNG.', 'Cliente (dueño del comercio), Administrador'),
    ('RF-18', 'Consultar cobro QR', 'El sistema debe resolver el contenido leído de un QR y devolver el comercio, el importe, el vencimiento y el estado del cobro.', 'Cliente'),
    ('RF-19', 'Pagar cobro QR', 'El sistema debe pagar un cobro pendiente debitando la cuenta del cliente y acreditando la del comercio en una sola transacción ACID, con el importe del servidor, un solo uso e idempotencia.', 'Cliente'),
    ('RF-20', 'Cancelar cobro QR', 'El sistema debe cancelar un cobro pendiente para que ya no pueda pagarse.', 'Cliente (dueño del comercio), Administrador'),
    ('RF-21', 'Consultar comprobante de pago', 'El sistema debe devolver el comprobante de un pago solo al pagador, al dueño del comercio o al administrador.', 'Cliente, Administrador'),
    ('RF-22', 'Consultar historial de pagos', 'El sistema debe listar los pagos QR del cliente, del más reciente al más antiguo.', 'Cliente'),
    ('RF-23', 'Consultar cobros del comercio', 'El sistema debe listar los cobros y pagos de los comercios: el dueño ve los suyos y el administrador ve todos.', 'Cliente (dueño del comercio), Administrador'),
]

# (RF, servicio SOAP, operación, parámetros SOAP, método REST, ruta REST, parámetros REST)
OPERACIONES = [
    ('RF-01', 'AutenticacionWS', 'iniciarSesion', 'tipo, usuario, clave, equipo', 'POST', '/autenticacion/login', 'JSON: tipo, usuario, clave, equipo'),
    ('RF-02', 'AutenticacionWS', 'cerrarSesion', '—', 'POST', '/autenticacion/cerrar-sesion', '—'),
    ('RF-03', 'CuentaWS', 'consultarCuenta', 'cuenta', 'GET', '/cuentas/{cuenta}', 'cuenta (ruta)'),
    ('RF-04', 'CuentaWS', 'consultarMovimientos', 'cuenta', 'GET', '/cuentas/{cuenta}/movimientos', 'cuenta (ruta)'),
    ('RF-05', 'TransaccionWS', 'depositar', 'cuenta, importe', 'POST', '/transacciones/depositos', 'JSON: cuenta, importe'),
    ('RF-06', 'TransaccionWS', 'retirar', 'cuenta, importe', 'POST', '/transacciones/retiros', 'JSON: cuenta, importe'),
    ('RF-07', 'TransaccionWS', 'transferir', 'cuentaOrigen, cuentaDestino, importe', 'POST', '/transacciones/transferencias', 'JSON: cuentaOrigen, cuentaDestino, importe'),
    ('RF-08', 'CuentaWS', 'listarMisCuentas', '—', 'GET', '/cuentas/mias', '—'),
    ('RF-09', 'ConversionWS', 'convertir', 'importe, monedaOrigen, monedaDestino', 'GET', '/conversion', 'importe, origen, destino (consulta)'),
    ('RF-10', 'ConversionWS', 'convertirSaldos', 'monedaDestino', 'GET', '/conversion/saldos', 'destino (consulta)'),
    ('RF-11', 'AgenciaWS', 'listarAgencias', '—', 'GET', '/agencias', '—'),
    ('RF-12', 'AgenciaWS', 'calcularRuta', 'codigoAgencia, latitud, longitud', 'GET', '/agencias/{codigo}/ruta', 'codigo (ruta), lat, lon (consulta)'),
    ('RF-13', 'AgenciaWS', 'agenciaMasConveniente', 'latitud, longitud', 'GET', '/agencias/mas-conveniente', 'lat, lon (consulta)'),
    ('RF-14', 'ClienteWS', 'registrarCliente', 'cliente', 'POST', '/clientes', 'JSON: datos del cliente, usuario y clave'),
    ('RF-15', 'ClienteWS', 'listarClientes', 'filtro', 'GET', '/clientes', 'filtro (consulta)'),
    ('RF-15', 'ClienteWS', 'consultarCliente', 'codigo', 'GET', '/clientes/{codigo}', 'codigo (ruta)'),
    ('RF-16', 'PagoQRWS', 'listarEstablecimientos', '—', 'GET', '/comercios', '—'),
    ('RF-16', 'PagoQRWS', 'registrarEstablecimiento', 'establecimiento', 'POST', '/comercios', 'JSON: datos del comercio'),
    ('RF-16', 'PagoQRWS', 'cambiarEstadoEstablecimiento', 'id, estado', 'PUT', '/comercios/{id}/estado', 'id (ruta), JSON: estado'),
    ('RF-17', 'PagoQRWS', 'generarCobro', 'idEstablecimiento, importe, concepto, minutosVigencia', 'POST', '/comercios/{id}/cobros', 'id (ruta), JSON: importe, concepto, minutosVigencia'),
    ('RF-17', 'PagoQRWS', 'obtenerImagenCobro', 'tokenQR', 'GET', '/cobros/{tokenQR}/imagen', 'tokenQR (ruta)'),
    ('RF-18', 'PagoQRWS', 'consultarCobro', 'contenido', 'POST', '/cobros/consultar', 'JSON: contenido'),
    ('RF-19', 'PagoQRWS', 'pagarCobro', 'tokenQR, cuentaOrigen, claveIdempotencia', 'POST', '/pagos', 'JSON: tokenQR, cuentaOrigen, claveIdempotencia'),
    ('RF-20', 'PagoQRWS', 'cancelarCobro', 'tokenQR', 'PUT', '/cobros/{tokenQR}/cancelar', 'tokenQR (ruta)'),
    ('RF-21', 'PagoQRWS', 'consultarComprobante', 'referencia', 'GET', '/pagos/{referencia}', 'referencia (ruta)'),
    ('RF-22', 'PagoQRWS', 'historialPagos', '—', 'GET', '/pagos', '—'),
    ('RF-23', 'PagoQRWS', 'cobrosRecibidos', 'idEstablecimiento (opcional)', 'GET', '/cobros', 'comercio (consulta, opcional)'),
]

CODIGOS = [  # código, mensaje, HTTP (REST), RF
    ('OK-000', 'Operación realizada correctamente.', '200', 'Todos'),
    ('AUTH-001', 'Usuario o contraseña incorrectos.', '401', 'RF-01'),
    ('AUTH-002', 'El usuario no se encuentra activo.', '401', 'RF-01'),
    ('AUTH-003', 'Sesión inválida o expirada; inicie sesión nuevamente.', '401', 'RF-02 a RF-23'),
    ('AUTH-004', 'Demasiados intentos fallidos; espere 5 minutos e intente de nuevo.', '401', 'RF-01'),
    ('AUTH-005', 'El rol del usuario no permite esta operación.', '403', 'RF-05 a RF-08, RF-10, RF-14 a RF-23'),
    ('DATA-001', 'Datos incompletos o con formato inválido.', '400', 'Todos'),
    ('CTA-001', 'La cuenta no existe (también para una cuenta, un cliente o un comprobante ajeno).', '404', 'RF-03 a RF-07, RF-15, RF-16, RF-19, RF-21'),
    ('CTA-002', 'La cuenta no se encuentra activa.', '400', 'RF-05 a RF-07, RF-19'),
    ('MOV-001', 'El importe debe ser mayor que cero y tener como máximo dos decimales.', '400', 'RF-05 a RF-07, RF-09, RF-17'),
    ('MOV-002', 'Saldo insuficiente para realizar la operación.', '400', 'RF-06, RF-07, RF-19'),
    ('MOV-003', 'La cuenta de destino debe ser diferente de la cuenta de origen.', '400', 'RF-07, RF-19'),
    ('MOV-004', 'Las cuentas deben tener la misma moneda.', '400', 'RF-07, RF-19'),
    ('CNV-001', 'Moneda no admitida o mal escrita.', '400', 'RF-09, RF-10'),
    ('EXT-001', 'El servicio externo de tasas de cambio no está disponible.', '503', 'RF-09, RF-10'),
    ('EXT-002', 'El servicio de rutas no está disponible.', '503', 'RF-12'),
    ('AGE-001', 'La agencia no existe o no está activa.', '404', 'RF-12, RF-13'),
    ('CLI-001', 'Datos del cliente inválidos (cédula, correo o teléfono).', '400', 'RF-14'),
    ('CLI-002', 'Ya existe un cliente con esa cédula o un usuario con ese nombre.', '409', 'RF-14'),
    ('QR-001', 'Código QR inválido o inexistente (también si el contenido no es una URL de EurekaBank).', '404', 'RF-17 a RF-21'),
    ('QR-002', 'El cobro expiró.', '400', 'RF-18, RF-19'),
    ('QR-003', 'El comercio no está activo.', '400', 'RF-17 a RF-19'),
    ('QR-004', 'El cobro ya fue pagado o cancelado.', '409', 'RF-19, RF-20'),
    ('SYS-001', 'No se pudo completar la operación; servicio o base de datos no disponible.', '500', 'Todos'),
]

# Reglas del pago QR del taller (tabla 25) y cómo las cumple el sistema
RQ = [
    ('RQ01', 'El establecimiento debe estar activo.', 'Se valida al generar, consultar y pagar el cobro.', 'QR-003'),
    ('RQ02', 'El QR debe existir y estar vigente.', 'El token se busca en solicitudes_qr dentro de la transacción; el estado EXPIRADO se calcula con fecha_expiracion.', 'QR-001 / QR-002'),
    ('RQ03', 'El importe debe ser mayor que cero.', 'Se valida al generar el cobro; al pagar, el importe no viaja desde el cliente: se lee del cobro guardado.', 'MOV-001'),
    ('RQ04', 'El cliente debe estar autenticado.', 'Token válido con rol CLIENTE en cada operación.', 'AUTH-003 / AUTH-005'),
    ('RQ05', 'El cliente solo puede pagar desde sus propias cuentas.', 'La cuenta de origen debe pertenecer al cliente del token; una ajena se responde como inexistente.', 'CTA-001'),
    ('RQ06', 'La cuenta debe estar activa.', 'Se verifica el estado de las dos cuentas ya bloqueadas.', 'CTA-002'),
    ('RQ07', 'Debe existir saldo suficiente.', 'Se compara el saldo bloqueado con el importe del cobro.', 'MOV-002'),
    ('RQ08', 'El QR no puede pagarse más de una vez.', 'El cobro pasa a PAGADO en la misma transacción y pagos_qr.id_solicitud es único.', 'QR-004'),
    ('RQ09', 'El débito y el crédito deben ejecutarse atómicamente.', 'Una sola transacción de EF Core (Serializable o UPDLOCK) con rollback ante cualquier error.', 'SYS-001'),
    ('RQ10', 'Cada pago debe tener un identificador único.', 'Referencia GUID única y clave de idempotencia única.', '—'),
    ('RQ11', 'Los pagos confirmados no deben eliminarse físicamente.', 'El usuario eureka no tiene DELETE; un cobro se cancela, no se borra.', '—'),
    ('RQ12', 'Una solicitud vencida no puede cobrarse.', 'Se compara fecha_expiracion con la hora de la base al consultar y al pagar.', 'QR-002'),
]


# ---------------------------------------------------------------------------------------------
# Contenido según el estilo
# ---------------------------------------------------------------------------------------------
def contenido(e):
    soap = e == 'SOAP'
    TEC = 'SOAP' if soap else 'RESTFUL'
    tec = 'servicios web SOAP (CoreWCF)' if soap else 'una API REST (ASP.NET Core Web API) con JSON'
    tecc = 'SOAP' if soap else 'REST'
    proy = 'TG.2.2' if soap else 'TG.2.4'
    art = 'WS_EUREKA_NUBE_DOTNET_SOAP' if soap else 'WS_EUREKA_NUBE_DOTNET_REST'
    puerto = '8196' if soap else '8197'
    puerto_web = '8198' if soap else '8199'
    rc = [(c, n, r % art if '%s' in r else r) for c, n, r in RC]

    def op(rf):
        if soap:
            return ', '.join('%s.%s' % (o[1], o[2]) for o in OPERACIONES if o[0] == rf)
        return ', '.join('%s /api%s' % (o[4], o[5]) for o in OPERACIONES if o[0] == rf)

    def ent(rf, extra):
        tk = 'token en la cabecera SOAP <token>' if soap else 'token en Authorization: Bearer'
        if rf == 'RF-01':
            return 'Operación: %s. Entrada: %s.' % (op(rf), extra)
        if extra == 'ninguna':
            return 'Operación: %s. Entrada: %s.' % (op(rf), tk)
        return 'Operación: %s. Entrada: %s, %s.' % (op(rf), tk, extra)

    caso = [
        ('p', 'Se desea desarrollar la segunda versión del sistema bancario EurekaBank en .NET. Conserva la atención en ventanilla de la primera versión (consulta de cuentas y movimientos, depósitos, retiros y transferencias), traslada la base de datos a la nube de Amazon Web Services (AWS), publica la solución en un servidor de AWS e incorpora las funciones del Mashup EurekaBank: banca en línea del cliente, administración de clientes y comercios, tipos de cambio, agencias con mapa, rutas y recomendación de la más conveniente, y pagos con código QR dinámico.'),
        ('p', 'Se desea implementar un sistema de servicios de software basado en una Arquitectura Orientada a Servicios (SOA), la cual se atiene a las siguientes características:'),
        ('li_caso', '**Base de datos en la nube:** la base eurekabank reside en una instancia privada de Amazon RDS for SQL Server Express 2022 (grupo03-mssql, región us-east-2). Para desarrollar se accede por un túnel cifrado de AWS Systems Manager a través de una EC2 puente; en la entrega, el servidor publicado en una EC2 Windows con IIS llega a la base por la red privada de AWS. La infraestructura se enciende bajo demanda y se apaga sola cada noche.'),
        ('li_caso', '**Tres roles:** el administrador registra y consulta clientes y administra los comercios; el cajero atiende en ventanilla sobre cualquier cuenta; el cliente, desde la banca en línea, opera únicamente sobre sus propias cuentas y, si es dueño de un comercio, genera cobros QR. El inicio de sesión es único, recibe el tipo de usuario y emite un token que lleva el rol; cada operación comprueba el rol en el servidor.'),
        ('li_caso', '**Funciones anteriores:** consulta de cuentas y movimientos, depósitos, retiros y transferencias, con las mismas reglas de negocio de la primera versión.'),
        ('li_caso', '**Servicios externos (mashup):** el servidor consulta la API Frankfurter para convertir monedas y el servicio OSRM para calcular rutas y la agencia más conveniente, y genera las imágenes QR con QRCoder. Los clientes reciben el resultado por el mismo contrato %s y nunca llaman directamente a esas APIs.' % tecc),
        ('li_caso', '**Pagos con código QR dinámico:** el comercio genera un cobro con importe, vencimiento y un solo uso; el cliente lee el QR, confirma y paga desde su cuenta. El importe lo fija el servidor y cada pago es una transacción ACID e idempotente.'),
        ('li_caso', '**Multicanal:** la aplicación se despliega como cliente de consola, cliente de escritorio (.NET MAUI Blazor Hybrid para Windows), aplicación web (ASP.NET Core MVC con vistas Razor) y aplicación móvil (.NET MAUI Blazor Hybrid para Android); todos consumen los mismos servicios del servidor y aplican el patrón MVC.'),
        ('li_caso', 'Las reglas de negocio se validan siempre en el servidor y toda respuesta es estructurada: estado, código, mensaje y datos.'),
        ('li_caso', 'El sistema será desarrollado con C# y .NET 10, %s, Entity Framework Core 10 y base de datos SQL Server 2022 en AWS RDS, publicado en IIS sobre AWS EC2.' % tec),
    ]

    lista = lambda filas: [['Código', 'Requerimiento', 'Caso de uso', 'Actor']] + filas

    if soap:
        def params(o):
            if o[0] == 'RF-01':
                return o[3]
            return 'token (cabecera)' + (', ' + o[3] if o[3] != '—' else '')
        tabla_ops = ('tabla', 'Operaciones de los servicios SOAP',
                     [['Servicio', 'Operación', 'Parámetros', 'RF']] + [[o[1], o[2], params(o), o[0]] for o in OPERACIONES])
        comunicacion = [
            ('li', 'Intercambio de datos: la comunicación entre los clientes y el servidor se rige por el estándar SOAP 1.1 con BasicHttpBinding de CoreWCF, según el contrato publicado en el WSDL de cada servicio (AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS, ClienteWS y PagoQRWS), en http://localhost:%s/<Servicio>.svc?wsdl durante el desarrollo.' % puerto),
            ('li', 'Formato de datos: las peticiones y respuestas se estructuran en XML; la imagen del cobro QR viaja como texto base64.'),
            ('li', 'Autenticación: salvo iniciarSesion, toda operación envía el token en el elemento <token> de la cabecera SOAP; el núcleo lo valida y obtiene el rol antes de ejecutar la operación. El token del cobro QR se llama tokenQR para no confundirse con él.'),
            ('li', 'Errores: se devuelven como FaultException<ErrorServicio> cuyo detalle contiene codigo y mensaje (sección de códigos de respuesta).'),
        ]
        devuelto = lambda c: 'Respuesta' if c == 'OK-000' else 'SOAP Fault'
    else:
        tabla_ops = ('tabla', 'Recursos de la API REST',
                     [['Método', 'Ruta (/api)', 'Parámetros', 'RF']] + [[o[4], o[5], o[6], o[0]] for o in OPERACIONES])
        comunicacion = [
            ('li', 'Intercambio de datos: los clientes consumen la API REST publicada bajo /api (http://localhost:%s/api durante el desarrollo, documentada con Swagger) con los métodos HTTP GET, POST y PUT.' % puerto),
            ('li', 'Formato de datos: las peticiones y respuestas se estructuran en JSON (application/json); la imagen del cobro QR viaja como texto base64.'),
            ('li', 'Autenticación: salvo /autenticacion/login, toda petición envía el token en la cabecera Authorization: Bearer; un filtro del servidor lo valida y obtiene el rol.'),
            ('li', 'Errores: se devuelven en JSON {estado, codigo, mensaje} con el estado HTTP correspondiente: 401 (AUTH), 403 (AUTH-005), 404 (recurso inexistente), 409 (QR-004 y CLI-002), 503 (servicio externo), 500 (SYS) y 400 (resto).'),
        ]
        devuelto = lambda c: 'HTTP ' + [x[2] for x in CODIGOS if x[0] == c][0]

    B = []
    B += [('h1', 'Introducción'),
          ('p', 'Este documento de Especificación de Requerimientos de Software (ERS) sigue la norma IEEE 830 y forma parte de la documentación previa al desarrollo de la segunda versión del sistema “EurekaBank” en .NET (%s). Detalla la arquitectura, las interfaces y los comportamientos funcionales de una solución bancaria basada en %s, con la base de datos SQL Server 2022 alojada en AWS RDS, publicada en AWS EC2 con IIS, que integra servicios externos y es consumida por cuatro clientes: consola, escritorio .NET MAUI, web ASP.NET Core MVC y móvil .NET MAUI.' % (proy, tec)),
          ('h1', 'Propósito'),
          ('p', 'El propósito del presente documento es listar, definir y detallar los requerimientos de la plataforma en la nube, los requerimientos funcionales y los no funcionales del sistema “EurekaBank”, de manera que sirva como referencia única para el diseño, la implementación y las pruebas del servidor, de la base de datos, del despliegue y de los cuatro clientes.'),
          ('p', 'Está dirigido a los integrantes del equipo de desarrollo y al docente tutor. Es la segunda versión del documento: parte del ERS de la versión .NET con base de datos local, incorpora lo solicitado en el taller “Mashup EurekaBank .NET / SQL Server” y establece el escenario para la fase de diseño (casos de uso detallados, diagramas UML y modelo de datos).'),
          ('h1', 'Alcance'),
          ('p', 'El sistema “EurekaBank” automatiza la atención bancaria en ventanilla y en línea. Sus requisitos se organizan en tres grupos, en este orden:'),
          ('li', 'Plataforma en la nube (RC-01 a RC-08): acceso a la cuenta AWS, encendido y apagado de la RDS y de la EC2 puente, túnel SSM, carga y verificación de la base, configuración de la conexión del servidor y publicación en EC2 con IIS.'),
          ('li', 'Funciones anteriores (RF-01 a RF-07): inicio y cierre de sesión, consulta de cuentas y movimientos, depósitos, retiros y transferencias.'),
          ('li', 'Funciones nuevas del Mashup (RF-08 a RF-23): cuentas del cliente, conversión de monedas (Frankfurter), agencias, rutas y agencia más conveniente (OpenStreetMap y OSRM), registro y consulta de clientes, administración de comercios y pagos con código QR dinámico (QRCoder).'),
          ('p', 'Fuera del alcance. No forman parte de esta versión: la apertura y cancelación de cuentas (un cliente nuevo se registra sin cuentas), el mantenimiento de agencias desde una pantalla, los códigos QR estáticos, la recuperación de contraseñas, el uso de ASP.NET Core Identity en el servidor (los usuarios ya viven en las tablas usuario y usuario_cliente), el cálculo de intereses, el ITF y los cargos por movimiento. El sistema es una simulación académica: no mueve dinero real.'),
          ('p', 'Con este enfoque, la lógica bancaria y la integración con los servicios externos residen en un único núcleo de servicios; los cuatro clientes la consumen de la misma forma.'),
          ('h1', 'Definiciones, Acrónimos y Abreviaturas'),
          ('h2', 'Definiciones'),
          ('tabla', 'Definiciones', [
              ['TÉRMINO', 'DEFINICIÓN'],
              ['Arquitectura Orientada a Servicios (SOA)', 'Estilo arquitectónico en el que los componentes de software se exponen como servicios reutilizables que se comunican mediante protocolos estándar.'],
              ['SOAP' if soap else 'REST', 'Protocolo de mensajería basado en XML con el que los clientes y el servidor intercambian peticiones y respuestas.' if soap else 'Estilo arquitectónico que expone recursos identificados por URL y manipulados con los métodos de HTTP.'],
              ['CoreWCF / WSDL' if soap else 'ASP.NET Core Web API / JSON', 'Implementación de WCF para ASP.NET Core con la que se publican los servicios SOAP, y documento XML que describe su contrato.' if soap else 'Marco de ASP.NET Core para publicar recursos REST mediante controladores, y formato de texto en que viajan los datos.'],
              ['Computación en la nube', 'Uso de recursos de cómputo y almacenamiento de un proveedor (AWS) a través de internet, bajo demanda.'],
              ['Amazon RDS', 'Servicio administrado de bases de datos relacionales de AWS; aloja la instancia SQL Server grupo03-mssql.'],
              ['Amazon EC2 puente', 'Máquina virtual grupo03-puente-bdd que solo sirve de paso hacia la RDS privada durante el desarrollo.'],
              ['Amazon EC2 de publicación', 'Máquina virtual Windows Server grupo03-iis, en la misma red que la RDS, donde se publican el servidor y la web con IIS.'],
              ['IIS', 'Servidor web de Windows que, con el .NET 10 Hosting Bundle, ejecuta las aplicaciones ASP.NET Core publicadas.'],
              ['Túnel SSM', 'Conexión cifrada de AWS Systems Manager (Session Manager) que publica la RDS privada en un puerto local del equipo (127.0.0.1,1434).'],
              ['Entity Framework Core', 'ORM de .NET que traduce las clases de C# a tablas y las consultas LINQ a SQL; aquí se usa con el proveedor de SQL Server.'],
              ['Database First', 'Forma de trabajo de EF Core en la que el contexto y las entidades se generan (Scaffold-DbContext) a partir de una base que ya existe.'],
              ['Mashup', 'Aplicación que combina datos propios con datos de servicios externos; aquí el servidor combina la base de EurekaBank con Frankfurter, OSRM y QRCoder.'],
              ['API externa', 'Servicio de un tercero consumido por HTTPS: Frankfurter (tipos de cambio) y OSRM (rutas y matriz de tiempos).'],
              ['Cobro QR dinámico', 'Solicitud de pago de un comercio con importe, concepto, vencimiento y un solo uso. Su QR contiene una URL con un token aleatorio (tokenQR) y nada sensible.'],
              ['Comercio (establecimiento)', 'Negocio registrado por el administrador, con un cliente dueño y una cuenta receptora donde se acreditan los pagos QR.'],
              ['Idempotencia', 'Propiedad por la cual repetir la misma petición (misma clave) produce el mismo resultado sin efectos adicionales.'],
              ['Administrador / Cajero / Cliente', 'Roles del sistema: el empleado que administra clientes y comercios, el empleado de ventanilla y el titular de las cuentas que usa la banca en línea.'],
              ['Token y rol', 'Cadena emitida al iniciar sesión que identifica al usuario y su rol (ADMINISTRADOR, CAJERO o CLIENTE) durante 30 minutos.'],
              ['Transacción ACID', 'Conjunto de operaciones que se confirman todas juntas (commit) o se revierten todas (rollback).'],
              ['MVC', 'Patrón Modelo-Vista-Controlador que separa los datos, la presentación y la lógica de control de una aplicación.'],
          ]),
          ('h2', 'Acrónimos y abreviaturas'),
          ('tabla', 'Acrónimos y abreviaturas', [
              ['Acrónimo/ Abreviatura', 'Significado'],
              ['SOA', 'Arquitectura Orientada a Servicios (Service-Oriented Architecture).'],
              ['SOAP' if soap else 'REST', 'Simple Object Access Protocol.' if soap else 'Representational State Transfer.'],
              ['WCF / WSDL' if soap else 'JSON', 'Windows Communication Foundation / Web Services Description Language.' if soap else 'JavaScript Object Notation.'],
              ['HTTP / HTTPS', 'Protocolo de Transferencia de Hipertexto / su versión cifrada con TLS.'],
              ['AWS', 'Amazon Web Services.'],
              ['RDS', 'Amazon Relational Database Service.'],
              ['EC2', 'Amazon Elastic Compute Cloud.'],
              ['SSM', 'AWS Systems Manager.'],
              ['IAM', 'AWS Identity and Access Management.'],
              ['IIS', 'Internet Information Services.'],
              ['EF Core', 'Entity Framework Core.'],
              ['ORM', 'Mapeo Objeto-Relacional (Object-Relational Mapping).'],
              ['MAUI', '.NET Multi-platform App UI.'],
              ['API', 'Interfaz de Programación de Aplicaciones.'],
              ['OSRM', 'Open Source Routing Machine.'],
              ['OSM', 'OpenStreetMap.'],
              ['QR', 'Código de respuesta rápida (Quick Response).'],
              ['ISO 4217', 'Norma de códigos de tres letras de las monedas (USD, PEN, EUR…).'],
              ['IDOR', 'Referencia directa insegura a objetos (Insecure Direct Object Reference).'],
              ['ACID', 'Atomicidad, Consistencia, Aislamiento y Durabilidad.'],
              ['MVC', 'Modelo-Vista-Controlador.'],
              ['ERS / ECUD', 'Especificación de Requisitos de Software / Especificación de Casos de Uso Detallada.'],
              ['RC / RF / RNF / RN / RQ', 'Requisito de la plataforma en la nube / Funcional / No Funcional / Regla de Negocio / Regla del pago QR.'],
          ]),
          ('h1', 'Referencias'),
          ('tabla', 'Referencias', [
              ['Referencia', 'Titulo', 'Ruta', 'Fecha', 'Autor'],
              ['1.', 'Standard IEEE 830', 'De la plantilla de formato del documento © & Coloriuris http://www.qualitatis.org', '1998', 'IEEE'],
              ['2.', 'ERS EurekaBank %s .NET con BDD local' % TEC, 'ERS_EUREKA_%s_DOTNET_BDDLOCAL_GR03.docx' % TEC, '2026', 'Grupo 03 – NRC 36884'],
              ['3.', 'Taller Mashup EurekaBank .NET / SQL Server', 'PARCIAL2/TALLER MASHUP EUREKABANK DOTNET_SQL.pdf', '2026', 'Docente de la asignatura'],
              ['4.', 'Plan de trabajo EurekaBank .NET con BDD en la nube', 'PARCIAL2/README_EUREKABANK_DOTNET_BDDNUBE.md', '08/12/2026', 'Grupo 03 – NRC 36884'],
              ['5.', 'Plan de trabajo EurekaBank Java con BDD en la nube', 'PARCIAL2/README_EUREKABANK_JAVA_BDDNUBE.md', '06/12/2026', 'Grupo 03 – NRC 36884'],
              ['6.', 'Guía de bases de datos en la nube (AWS)', 'PARCIAL2/BDD_NUBE_AWS/GUIA.md', '16/11/2026', 'Grupo 03 – NRC 36884'],
              ['7.', 'Amazon RDS for Microsoft SQL Server User Guide', 'https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_SQLServer.html', '2026', 'Amazon Web Services'],
              ['8.', 'Entity Framework Core documentation', 'https://learn.microsoft.com/ef/core/', '2026', 'Microsoft'],
              ['9.', 'CoreWCF' if soap else 'ASP.NET Core Web API', 'https://github.com/CoreWCF/CoreWCF' if soap else 'https://learn.microsoft.com/aspnet/core/web-api/', '2026', 'CoreWCF Project' if soap else 'Microsoft'],
              ['10.', 'Frankfurter API', 'https://frankfurter.dev/', '2026', 'Frankfurter'],
              ['11.', 'OSRM API Documentation', 'https://project-osrm.org/docs/v5.24.0/api/', '2026', 'Project OSRM'],
          ]),
          ('h1', 'Visión General del Documento'),
          ('p', 'Este documento consta de tres módulos. El primero contiene la introducción y una visión general de la ERS. El segundo describe el sistema: su perspectiva, funciones, entorno, usuarios, restricciones y dependencias. El tercero define, en el orden plataforma en la nube, funciones anteriores y funciones nuevas, los requisitos, las reglas de negocio, las reglas del pago QR, los códigos de respuesta y los requisitos no funcionales.'),
          ('h1', 'Descripción General'),
          ('p', 'El sistema ejecuta de forma centralizada las operaciones de EurekaBank bajo una arquitectura orientada a servicios (SOA), con %s sobre ASP.NET Core (.NET 10), persistencia en SQL Server 2022 sobre AWS RDS mediante Entity Framework Core, publicación en IIS sobre AWS EC2 e integración, desde el servidor, con los servicios externos Frankfurter y OSRM.' % tec),
          ('h2', 'Perspectiva del Producto'),
          ('p', 'El sistema actúa como proveedor central en una arquitectura distribuida. El servidor (%s) se organiza en capas: la fachada %s, sin lógica de negocio; el núcleo EurekaNube.Nucleo, con los servicios y reglas de negocio, la seguridad (token y rol) y la orquestación de servicios externos; la capa de integración (clientes de Frankfurter y OSRM y generador de QR); y la capa de datos con Entity Framework Core (EurekaBankContext), que se comunica con la RDS. El núcleo es el mismo proyecto en los servidores SOAP y REST del grupo; solo cambia la fachada. Los cuatro clientes consumen los mismos servicios y aplican internamente el patrón MVC; ninguno se conecta a la base.' % (art, 'CoreWCF' if soap else 'Web API')),
          ('figura', 'Diagrama de arquitectura del sistema', 'arquitectura con AWS RDS SQL Server privada, EC2 con IIS, EC2 puente con túnel SSM, núcleo con EF Core, APIs externas y los 4 clientes (05_ARQUITECTURA)'),
          ('h2', 'Funciones del Producto (software)'),
          ('p', 'Las funciones del sistema se agrupan en el orden acordado:'),
          ('li', 'Plataforma en la nube: iniciar sesión en AWS, consultar el estado de la infraestructura, encender y apagar la base de datos, abrir el túnel SSM, cargar y verificar la base, configurar la conexión del servidor y publicar la solución en EC2 con IIS.'),
          ('li', 'Funciones anteriores: autenticar al administrador, al cajero o al cliente y emitir un token con el rol, validar el token y el rol en cada petición, cerrar sesión, consultar cuentas y movimientos y registrar depósitos, retiros y transferencias de forma transaccional.'),
          ('li', 'Funciones nuevas: listar las cuentas del cliente, convertir importes y saldos con Frankfurter, listar agencias, calcular rutas y recomendar la agencia más conveniente con OSRM, registrar y consultar clientes, administrar comercios, generar, consultar, pagar y cancelar cobros QR, y consultar comprobantes, historial de pagos y cobros del comercio.'),
          ('li', 'Transversal: validar en el servidor todas las reglas de negocio y los permisos por rol, y responder siempre de forma estructurada.'),
          ('figura', 'Diagrama de casos de uso general del sistema', 'CU general con el actor abstracto Usuario, que especializan Administrador, Cajero, Cliente y las cuatro aplicaciones cliente (01_CASOS_USO)'),
          ('h2', 'Condiciones del Entorno'),
          ('p', 'La base de datos está en AWS (región us-east-2, Ohio) y es privada: no tiene IP pública. Durante el desarrollo, el servidor corre en el equipo de cada integrante (Kestrel) y llega a la base por un túnel SSM que publica la RDS en 127.0.0.1,1434. Para la entrega, el servidor y la web se publican en la EC2 grupo03-iis, que llega a la RDS por la red privada de AWS. Toda la infraestructura pertenece a una sola cuenta AWS; los integrantes acceden con la invitación al proyecto y aws login. Se definen los siguientes ambientes:'),
          ('tabla', 'Ambientes de ejecución', [
              ['Ambiente', 'Base de datos', 'Configuración', 'Uso'],
              ['Desarrollo', 'SQL Server local (LocalDB o Express, opcional) o la RDS por el túnel.', 'conexion.json apunta a la instancia local o a 127.0.0.1,1434; servidor en http://localhost:%s y web en http://localhost:%s.' % (puerto, puerto_web), 'Construcción y pruebas de cada integrante.'],
              ['Integración y pruebas', 'AWS RDS grupo03-mssql, base eurekabank.', 'Túnel abierto con aws-bdd.ps1 tunel sqlserver; conexion.json en 127.0.0.1,1434 con el usuario eureka.', 'Pruebas con los cuatro clientes y evidencias.'],
              ['Producción (entrega)', 'AWS RDS grupo03-mssql por su endpoint privado (puerto 1433).', 'Servidor y web publicados en IIS de la EC2 grupo03-iis; cadena en la variable de entorno ConnectionStrings__Eureka; clientes con Servidor:Url hacia la EC2.', 'Demostración y defensa, incluido el pago QR desde un celular.'],
          ]),
          ('h2', 'Características de los Usuarios'),
          ('p', 'El sistema cuenta con cuatro tipos de usuario: el operador de la nube, que opera la infraestructura en AWS, y los tres roles del banco: administrador, cajero y cliente.'),
          ('ficha', 'Usuario operador de la nube', [['Tipo de usuario', OPERADOR], ['Formación', 'Integrante del equipo con acceso al proyecto AWS del grupo.'], ['Habilidades', 'PowerShell, AWS CLI, SQL Server Management Studio o DBeaver, IIS y nociones de redes.'], ['Actividades', 'Encender, apagar y verificar la infraestructura, abrir el túnel, cargar la base, configurar la conexión y publicar la solución en EC2 con IIS.']]),
          ('ficha', 'Usuario administrador', [['Tipo de usuario', 'Empleado (administrador)'], ['Formación', 'Procedimientos de registro de clientes y comercios.'], ['Habilidades', 'Manejo básico de interfaces gráficas y de consola.'], ['Actividades', 'Registrar y consultar clientes, administrar comercios, generar y cancelar cobros, ver todos los cobros y pagos, consultar cuentas, convertir monedas y consultar agencias. No registra depósitos ni retiros.']]),
          ('ficha', 'Usuario cajero', [['Tipo de usuario', 'Empleado (cajero de ventanilla)'], ['Formación', 'Procedimientos de atención en ventanilla.'], ['Habilidades', 'Manejo básico de interfaces gráficas y de consola.'], ['Actividades', 'Consultar cuentas y movimientos, registrar depósitos, retiros y transferencias, convertir monedas y consultar agencias y rutas.']]),
          ('ficha', 'Usuario cliente', [['Tipo de usuario', 'Cliente (banca en línea)'], ['Formación', 'No requerida.'], ['Habilidades', 'Uso de aplicaciones web o móviles; cámara del celular para leer el QR.'], ['Actividades', 'Consultar sus cuentas y movimientos, transferir, convertir saldos, ubicar agencias, pagar cobros QR y revisar comprobantes e historial. Si es dueño de un comercio, generar y cancelar cobros QR y ver lo que cobró.']]),
          ('h2', 'Interfaces Externas'),
          ('p', 'Las interfaces externas son: la base de datos SQL Server 2022 en AWS RDS, a la que solo accede el servidor mediante Entity Framework Core (15 tablas: las 10 del esquema base —usuario, empleado, asignado, sucursal, logsession, cliente, moneda, cuenta, tipomovimiento y movimiento—, con la columna usuario.rol, más usuario_cliente, establecimientos, solicitudes_qr, pagos_qr y agencias); la API Frankfurter (tipos de cambio); el servicio OSRM (rutas y matriz de tiempos); y las teselas de OpenStreetMap, que solo dibujan los clientes con mapa mediante Leaflet. Los clientes nunca acceden a la base de datos ni a Frankfurter u OSRM.'),
          ('figura', 'Modelo entidad-relación de la base de datos', 'MER físico de 15 tablas en SQL Server (02. MER)'),
          ('h2', 'Restricciones'),
          ('li', 'La base de datos es SQL Server Express 2022 en AWS RDS (grupo03-mssql), en la región us-east-2, privada; su zona horaria es SA Pacific Standard Time (UTC-5, misma hora de Ecuador), por lo que GETDATE() da la hora local.'),
          ('li', 'El usuario de la aplicación (eureka) solo tiene SELECT, INSERT y UPDATE: el esquema lo crean los scripts y no se ejecutan migraciones de EF Core contra la RDS.'),
          ('li', 'Se usa una sola cuenta AWS para todo el grupo; no se crean recursos nuevos sin acuerdo y se apaga la infraestructura al terminar (apagado automático a las 23:00, que incluye la EC2 de publicación).'),
          ('li', 'El backend se programa en C# con .NET 10, %s y Entity Framework Core 10.' % tec),
          ('li', 'Los servicios externos son gratuitos y sin clave (Frankfurter, servidor público de OSRM y teselas de OSM); se deben respetar sus límites de uso.'),
          ('li', 'Las cuentas, empleados, comercios de prueba y agencias se cargan con los scripts SQL; el sistema modifica saldos y contadores, registra clientes, comercios, cobros y pagos, e inserta movimientos y sesiones.'),
          ('li', 'Los diagramas se elaboran con PowerDesigner y los clientes con las tecnologías indicadas: consola en .NET 10, escritorio y móvil con .NET MAUI Blazor Hybrid (pantallas compartidas en EurekaNube.Shared) y web con ASP.NET Core MVC.'),
          ('h2', 'Suposiciones y Dependencias'),
          ('p', 'Se depende de la disponibilidad de AWS (RDS, EC2 y Systems Manager), de la AWS CLI v2 con el Session Manager plugin en cada equipo y de una conexión a internet estable.'),
          ('p', 'Se depende de los servicios externos Frankfurter y OSRM; si no responden, el sistema degrada su funcionamiento (tasa anterior con aviso, recomendación por distancia en línea recta, agencias sin ruta) sin afectar a las operaciones bancarias.'),
          ('p', 'Se depende de los paquetes Microsoft.EntityFrameworkCore.SqlServer, BCrypt.Net-Next, QRCoder, ZXing.Net y %s.' % ('CoreWCF (Primitives y Http) en el servidor y dotnet-svcutil en los clientes' if soap else 'Swashbuckle (Swagger) en el servidor y System.Net.Http.Json en los clientes')),
          ('p', 'Si el cliente necesita cambiar algún requisito, se realiza con 7 días laborales de anticipación; el requisito afectado cambia tanto en el desarrollo como en el documento.'),
          ]

    B += [('h1', 'Especificación de Requerimientos'),
          ('h2', 'Requisitos comunes de las interfaces'),
          ('h3', 'Interfaces de usuario'),
          ('p', 'Los clientes gráficos (escritorio .NET MAUI, web ASP.NET Core MVC y móvil .NET MAUI) aplican la identidad visual “Azul” del grupo: azul de marca #2F6FEB, botones de acción #1D56CC, acento cian #12A9C9, textos en tonos slate y tipografía Plus Jakarta Sans. Las pantallas son las mismas en los tres: inicio de sesión con selector Empleado/Cliente, menú según el rol, consultas, transacciones, conversión, agencias con mapa Leaflet, ruta y agencia recomendada, clientes, comercios, cobro QR con su imagen, lectura y pago del QR con comprobante. El cliente de consola presenta menús numéricos, muestra las agencias y rutas en forma de tabla y guarda la imagen del cobro como archivo PNG.'),
          ('h3', 'Interfaces de hardware'),
          ('tablacopia', 'Requisitos de interfaces de hardware', 'hardware'),
          ('li', 'Cámara del celular (y del equipo para la web) para leer los códigos QR; GPS del celular o geolocalización del navegador para el origen de las rutas.'),
          ('h3', 'Interfaces de software'),
          ('tabla', 'Interfaces de software', [
              ['Componente', 'Detalles', 'Definición', 'Propósito'],
              ['Sistema operativo', 'Windows 11 / Windows Server 2022 / Android 7 (API 24) o superior', 'Sistemas operativos de los equipos, la EC2 y los celulares.', 'Ejecutar el servidor, los clientes, IIS y el túnel.'],
              ['Lenguaje y plataforma', 'C# y .NET 10 (SDK), Visual Studio 2022 o posterior', 'Lenguaje y plataforma de Microsoft.', 'Construir el servidor y los cuatro clientes.'],
              ['Servicios', 'CoreWCF sobre ASP.NET Core' if soap else 'ASP.NET Core Web API con Swagger', 'Marco para publicar los servicios %s.' % tecc, 'Exponer el núcleo a los clientes.'],
              ['Acceso a datos', 'Entity Framework Core 10 (Database First)', 'ORM de .NET con el proveedor de SQL Server.', 'Consultar y actualizar la base con LINQ y transacciones.'],
              ['Servidor web', 'IIS con el .NET 10 Hosting Bundle en la EC2 grupo03-iis (Kestrel en desarrollo)', 'Servidor web de Windows para aplicaciones ASP.NET Core.', 'Publicar el servidor y la web.'],
              ['Base de datos', 'Amazon RDS for SQL Server Express 2022 (grupo03-mssql, us-east-2)', 'Gestor relacional administrado en la nube.', 'Almacenar cuentas, movimientos, clientes, cobros, pagos y agencias.'],
              ['Acceso a la nube', 'AWS CLI v2, Session Manager plugin, aws-bdd.ps1', 'Herramientas de línea de comandos de AWS.', 'Encender, apagar y abrir el túnel SSM.'],
              ['Cliente de base de datos', 'SQL Server Management Studio o DBeaver', 'Herramientas gráficas para bases de datos.', 'Cargar y verificar los scripts en la RDS.'],
              ['Tipos de cambio', 'Frankfurter API (HTTPS, JSON, sin clave)', 'Servicio público de tasas de referencia del BCE.', 'Convertir monedas (RF-09, RF-10).'],
              ['Rutas', 'OSRM route y table (HTTPS, JSON)', 'Motor de rutas sobre datos de OpenStreetMap.', 'Calcular rutas (RF-12) y la agencia más conveniente (RF-13).'],
              ['Mapas', 'Teselas de OpenStreetMap con Leaflet', 'Mapas libres y la librería JavaScript que los dibuja.', 'Mostrar agencias y rutas en web, escritorio y móvil.'],
              ['Códigos QR', 'QRCoder (servidor), html5-qrcode (web), ZXing.Net y ZXing.Net.Maui (escritorio y móvil)', 'Librerías para generar y leer QR.', 'Generar (RF-17) y leer (RF-18) los cobros QR.'],
              ['Diseño de diagramas UML', 'SAP PowerDesigner 16.5', 'Herramienta de modelado.', 'Elaborar los diagramas UML y el MER.'],
          ]),
          ('h3', 'Interfaces de comunicación'),
          ('p', 'Los clientes se comunican con el servidor por HTTP en desarrollo y por HTTPS con el servidor publicado. El servidor se comunica con la RDS por TDS cifrado (Encrypt=True): en desarrollo a través del túnel SSM (127.0.0.1,1434 → EC2 puente → RDS:1433) y en producción por la red privada de AWS; con Frankfurter y OSRM, por HTTPS.'),
          ] + comunicacion + [
          ('p', 'El servidor publica las siguientes operaciones (el contrato completo está en el plan de trabajo del grupo):'),
          tabla_ops,
          ]

    # ---- Requisitos -------------------------------------------------------------------------
    B += [('h2', 'Requisitos Funcionales'),
          ('h3', 'Objetivo General'),
          ('p', 'El sistema “EurekaBank” permite el procesamiento centralizado y seguro de las operaciones bancarias de ventanilla, de administración y de banca en línea sobre una base de datos en la nube, integrando servicios externos y garantizando la integridad de los saldos.'),
          ('h3', 'Objetivos Específicos'),
          ('p', 'A continuación, se muestran los objetivos específicos en los que se sustenta el proyecto, en el orden de los grupos de requisitos.'),
          ('ficha', 'Operar la base de datos y el despliegue en la nube', [['OBJ-001', 'Operar la base de datos y el despliegue en la nube'], ['Descripción', 'Disponer de la base eurekabank en AWS RDS de forma segura y bajo demanda, y publicar la solución en EC2 con IIS, con un procedimiento repetible para encender, conectar, cargar, publicar y apagar.'], ['Importancia', 'Alta'], ['Comentarios', 'Requisitos RC-01 a RC-08.']]),
          ('ficha', 'Autenticar y controlar el acceso por rol', [['OBJ-002', 'Autenticar y controlar el acceso por rol'], ['Descripción', 'Validar las credenciales del administrador, del cajero o del cliente, emitir un token con el rol y exigirlo en cada operación.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-01, RF-02 y la regla de roles en todas las operaciones.']]),
          ('ficha', 'Consultar y registrar las operaciones bancarias', [['OBJ-003', 'Consultar y registrar las operaciones bancarias'], ['Descripción', 'Consultar cuentas y movimientos y registrar depósitos, retiros y transferencias de forma transaccional.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-03 a RF-08.']]),
          ('ficha', 'Integrar servicios externos (mashup)', [['OBJ-004', 'Integrar servicios externos (mashup)'], ['Descripción', 'Combinar en el servidor los datos de la base con Frankfurter y OSRM, con caché y degradación controlada ante fallos.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-09 a RF-13.']]),
          ('ficha', 'Administrar clientes y comercios', [['OBJ-005', 'Administrar clientes y comercios'], ['Descripción', 'Registrar y consultar clientes con su usuario de banca en línea y administrar los comercios que cobran con QR.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-14 a RF-16.']]),
          ('ficha', 'Cobrar y pagar con código QR dinámico', [['OBJ-006', 'Cobrar y pagar con código QR dinámico'], ['Descripción', 'Generar cobros QR con importe, vencimiento y un solo uso y procesar los pagos de forma ACID e idempotente, con comprobante y trazabilidad.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-17 a RF-23 y reglas RQ01 a RQ12.']]),
          ('ficha', 'Garantizar respuestas estructuradas', [['OBJ-007', 'Garantizar respuestas estructuradas y control de errores'], ['Descripción', 'Devolver siempre estado, código, mensaje y datos, incluso ante fallos de la base o de los servicios externos.'], ['Importancia', 'Alta'], ['Comentarios', 'Ningún cliente recibe una excepción sin tratar.']]),
          ('h3', 'Actores'),
          ('ficha', 'Actor Operador de la nube', [['ACT-001', OPERADOR], ['Descripción', 'Integrante del grupo con acceso al proyecto AWS que opera la infraestructura de la base de datos y la publicación en EC2 con IIS. No es un rol del banco.'], ['Comentarios', 'Participa en RC-01 a RC-08 mediante aws-bdd.ps1, SQL Server Management Studio o DBeaver, la configuración del servidor e IIS.']]),
          ('ficha', 'Actor Usuario', [['ACT-002', 'Usuario (actor abstracto)'], ['Descripción', 'Generalización del Administrador, del Cajero y del Cliente: reúne los casos de uso que los tres roles realizan igual. No inicia sesión por sí mismo; siempre actúa con uno de esos roles.'], ['Comentarios', 'RF-01 a RF-04, RF-09 y RF-11 a RF-13. Administrador, Cajero y Cliente lo especializan y heredan esos casos de uso.']]),
          ('ficha', 'Actor Administrador', [['ACT-003', 'Administrador'], ['Descripción', 'Empleado con usuario ACTIVO en la tabla usuario y rol ADMINISTRADOR (clave SHA-256). Administra clientes y comercios; no registra depósitos ni retiros.'], ['Comentarios', 'Además de los heredados: RF-14 a RF-17, RF-20, RF-21 y RF-23 (ve los cobros de todos los comercios).']]),
          ('ficha', 'Actor Cajero', [['ACT-004', 'Cajero (empleado de ventanilla)'], ['Descripción', 'Empleado con usuario ACTIVO en la tabla usuario y rol CAJERO (clave SHA-256). Opera sobre cualquier cuenta. Corresponde al rol “Operador” del taller.'], ['Comentarios', 'Además de los heredados: RF-05 a RF-07.']]),
          ('ficha', 'Actor Cliente', [['ACT-005', 'Cliente (banca en línea)'], ['Descripción', 'Titular con usuario ACTIVO en la tabla usuario_cliente (clave BCrypt). Opera solo sobre sus cuentas. Si es dueño de un comercio, además cobra con QR: es una condición del cliente, no otro actor.'], ['Comentarios', 'Además de los heredados: RF-07, RF-08, RF-10, RF-18, RF-19, RF-21 y RF-22; como dueño de un comercio, RF-17, RF-20 y RF-23 (solo los suyos).']]),
          ('ficha', 'Actores aplicaciones cliente', [['ACT-006 a ACT-009', 'Cliente Consola, Escritorio, Web y Móvil'], ['Descripción', 'Aplicaciones por las que los tres roles usan el sistema: consola .NET 10, escritorio .NET MAUI Blazor Hybrid (Windows), web ASP.NET Core MVC y móvil .NET MAUI Blazor Hybrid (Android).'], ['Comentarios', 'Especializan al actor abstracto Usuario: cualquier rol puede operar desde cualquiera de ellas. Consumen el mismo contrato %s; nunca acceden a la base ni a las APIs de datos.' % tecc]]),
          ('ficha', 'Actores sistemas externos', [['ACT-010 a ACT-012', 'Frankfurter, OSRM y AWS'], ['Descripción', 'Sistemas externos con los que interactúa el sistema: la API de tipos de cambio, el motor de rutas y la plataforma AWS (RDS, EC2 y Systems Manager).'], ['Comentarios', 'Frankfurter y OSRM los invoca solo el servidor; AWS lo opera el operador de la nube.']]),
          ('h3', 'Lista de requisitos'),
          ('p', 'Los requisitos se presentan en tres grupos, en el orden acordado.'),
          ('tabla', 'Lista de requisitos de la plataforma en la nube', lista([[c, r, n, OPERADOR] for c, n, r in rc])),
          ('tabla', 'Lista de requisitos funcionales anteriores', lista([[c, r, n, a] for c, n, r, a in RF_ANT])),
          ('tabla', 'Lista de requisitos funcionales nuevos (Mashup y pagos QR)', lista([[c, r, n, a] for c, n, r, a in RF_NUE])),
          ]

    B += [('h3', 'Requisitos de la plataforma en la nube'),
          ('p', 'Los requisitos RC-01 a RC-06 se cumplen con el script PARCIAL2/BDD_NUBE_AWS/aws-bdd.ps1, SQL Server Management Studio o DBeaver y la configuración del servidor, y deben estar satisfechos antes de ejecutar cualquier requisito funcional. RC-07 y RC-08 se cumplen al final, para la entrega.'),
          ('ficha', 'Iniciar sesión en AWS', ficha('RQC-001', 'Iniciar sesión en AWS', 'Comando: .\\aws-bdd.ps1 login (aws login). El operador se autentica en el navegador con su cuenta del proyecto AWS del grupo; la AWS CLI queda con credenciales temporales para la región us-east-2.\nSalida: sesión de la CLI válida.', 'OBJ-001', 'Sin credenciales válidas, los demás comandos fallan con un error de autenticación. No se usan claves de acceso permanentes.')),
          ('ficha', 'Consultar estado de la infraestructura', ficha('RQC-002', 'Consultar estado de la infraestructura', 'Comando: .\\aws-bdd.ps1 estado. El sistema consulta a AWS el estado de la EC2 grupo03-puente-bdd y de la RDS grupo03-mssql (y, desde la fase de despliegue, de la EC2 grupo03-iis).\nSalida: estado de cada recurso (available/running, stopped, starting, stopping).', 'OBJ-001', 'Se ejecuta antes de encender para no duplicar el trabajo de otro integrante.')),
          ('ficha', 'Encender y apagar la base de datos', ficha('RQC-003', 'Encender y apagar la base de datos', 'Comandos: .\\aws-bdd.ps1 encender sqlserver / apagar sqlserver. Al encender, el sistema arranca la EC2 puente y la RDS y espera a que estén disponibles (5 a 15 minutos). Al apagar, detiene la RDS y la EC2 si no queda otra base encendida. Además, EventBridge Scheduler (grupo grupo03-apagado-nocturno) apaga la RDS a las 23:00 y las EC2 después, hora de Ecuador.\nSalida: recursos disponibles o detenidos.', 'OBJ-001', 'Una RDS detenida se vuelve a encender sola a los 7 días; el apagado nocturno lo corrige. El rol del apagado solo puede detener recursos.')),
          ('ficha', 'Abrir el túnel SSM', ficha('RQC-004', 'Abrir el túnel SSM', 'Comando: .\\aws-bdd.ps1 tunel sqlserver. El sistema abre una sesión de Systems Manager hacia la EC2 puente con reenvío de puerto al endpoint privado de la RDS y la publica en 127.0.0.1,1434 (en SQL Server el puerto va después de una coma).\nSalida: “Waiting for connections…”; la ventana debe quedar abierta mientras se trabaja.', 'OBJ-001', 'La RDS no tiene IP pública; su grupo de seguridad solo acepta a las EC2 del grupo. Si el túnel se cierra, el servidor de desarrollo responde SYS-001.')),
          ('ficha', 'Cargar y verificar la base de datos', ficha('RQC-005', 'Cargar y verificar la base de datos', 'En SQL Server Management Studio o DBeaver (conexión AWS SQL Server por el túnel, usuario administrador), ejecutar una sola vez y en orden: 05_roles_usuarios_cliente (columna usuario.rol, usuario ADMIN, tabla usuario_cliente y empleado 9999), 06_pagos_qr (establecimientos, solicitudes_qr y pagos_qr) y 07_agencias; luego 04_consultas y 08_consultas_v2 para verificar.\nSalida: 15 tablas cargadas, conteos esperados y cuadre de saldos, cobros y pagos correcto.', 'OBJ-001', 'Los scripts 01 a 03 (10 tablas) ya están cargados desde el 30/11/2026: el 01 borra la base de todo el grupo y no se vuelve a ejecutar. Los scripts usan GO y la misma collation que el 01.')),
          ('ficha', 'Configurar la conexión del servidor', ficha('RQC-006', 'Configurar la conexión del servidor', 'El servidor lee la cadena de conexión de conexion.json (copiado de conexion.json.example): Data Source=127.0.0.1,1434; Initial Catalog=eurekabank; User ID=eureka; Encrypt=True. EurekaBankContext y las entidades se generaron con Scaffold-DbContext a partir de la base (Database First). Una prueba verifica la conexión, la versión de SQL Server y la hora de Ecuador.\nSalida: conexión verificada.', 'OBJ-001', 'conexion.json no se sube al repositorio. El usuario eureka solo tiene SELECT, INSERT y UPDATE, por eso no se usan migraciones. Los clientes no tienen configuración de base de datos.')),
          ('ficha', 'Publicar en EC2 con IIS', ficha('RQC-007', 'Publicar en EC2 con IIS', 'En la EC2 Windows Server grupo03-iis (misma VPC que la RDS) se instalan IIS y el .NET 10 Hosting Bundle. Se publica con dotnet publish -c Release el servidor %s y la web MVC como aplicaciones del sitio (/%s y la web), con HTTPS para que la cámara del celular pueda leer el QR.\nSalida: servicio %s y web accesibles desde otra red.' % (art, art, tecc), 'OBJ-001', 'El grupo de seguridad de la EC2 admite 80/443 desde internet y RDP solo desde la IP de quien la configura. No se suben publicaciones, la clave .pem ni contraseñas de la EC2 al repositorio.')),
          ('ficha', 'Configurar la conexión de producción', ficha('RQC-008', 'Configurar la conexión de producción', 'En el grupo de aplicaciones de IIS se define la variable de entorno ConnectionStrings__Eureka con el endpoint privado de la RDS (grupo03-mssql…rds.amazonaws.com,1433) y el usuario eureka; Qr:UrlBase apunta a la web publicada. La RDS acepta el puerto 1433 solo desde el grupo de seguridad de la EC2. Los clientes cambian Servidor:Url en su appsettings.json sin recompilar.\nSalida: aplicación publicada conectada a la RDS sin túnel.', 'OBJ-001', 'La base sigue sin ser pública. La EC2 se agrega al apagado nocturno y se enciende solo para probar y para la defensa.')),
          ]

    B += [('h3', 'Requisitos funcionales anteriores'),
          ('p', 'Se conservan los requisitos de la primera versión, adaptados a los tres roles.'),
          ('ficha', 'Iniciar sesión', ficha('RQF-001', 'Iniciar sesión', ent('RF-01', 'tipo (EMPLEADO o CLIENTE), usuario, clave y equipo') + '\nEmpleado: busca el usuario en la tabla usuario, compara el hash SHA-256, verifica el estado ACTIVO y toma el rol (ADMINISTRADOR o CAJERO) de usuario.rol; registra el ingreso en logsession. Cliente: busca en usuario_cliente, verifica la clave BCrypt y el estado, controla los intentos fallidos y actualiza ultimo_acceso.\nSalida: token, expiración, rol y datos del usuario (empleado y sucursal, o código de cliente).', 'OBJ-002', 'Errores: AUTH-001, AUTH-002, AUTH-004 (solo cliente), DATA-001, SYS-001. AUTH-001 no indica si falló el usuario o la contraseña. En la web MVC el token y el rol se guardan en una cookie de autenticación.')),
          ('ficha', 'Cerrar sesión', ficha('RQF-002', 'Cerrar sesión', ent('RF-02', 'ninguna') + '\nEl sistema invalida el token; para los empleados registra la salida en logsession.\nSalida: confirmación de cierre.', 'OBJ-002', 'Error: AUTH-003 si el token ya no es válido; el usuario igualmente vuelve al inicio de sesión.')),
          ('ficha', 'Consultar cuenta', ficha('RQF-003', 'Consultar cuenta', ent('RF-03', 'código de cuenta (8 dígitos)') + '\nEl sistema valida el token y la cuenta; si el usuario es cliente, verifica que la cuenta le pertenezca.\nSalida: código, titular, moneda, saldo, estado, sucursal y fecha de creación.', 'OBJ-003', 'Errores: AUTH-003, DATA-001, CTA-001 (inexistente o ajena), SYS-001.')),
          ('ficha', 'Consultar movimientos', ficha('RQF-004', 'Consultar movimientos', ent('RF-04', 'código de cuenta') + '\nIgual control de propiedad que RF-03; obtiene los movimientos del más reciente al más antiguo.\nSalida: número, fecha, tipo, acción (INGRESO/SALIDA), importe y cuenta de referencia, incluidos los pagos y cobros QR (011 y 012).', 'OBJ-003', 'Una cuenta sin movimientos devuelve OK-000 con lista vacía. Errores: AUTH-003, DATA-001, CTA-001, SYS-001.')),
          ('ficha', 'Registrar depósito', ficha('RQF-005', 'Registrar depósito', ent('RF-05', 'cuenta e importe') + '\nSolo cajero. En una transacción de EF Core bloquea la fila de la cuenta, suma el importe, incrementa el contador y registra el movimiento 003 con el empleado autenticado.\nSalida: nuevo saldo y número de movimiento.', 'OBJ-003', 'Reglas: RN-01, RN-02, RN-06 a RN-08. Errores: AUTH-003, AUTH-005, CTA-001, CTA-002, MOV-001, SYS-001.')),
          ('ficha', 'Registrar retiro', ficha('RQF-006', 'Registrar retiro', ent('RF-06', 'cuenta e importe') + '\nSolo cajero. En una transacción bloquea la cuenta, verifica el saldo, resta el importe, incrementa el contador y registra el movimiento 004.\nSalida: nuevo saldo y número de movimiento.', 'OBJ-003', 'Reglas: RN-01 a RN-03, RN-06 a RN-08. Errores: AUTH-003, AUTH-005, CTA-001, CTA-002, MOV-001, MOV-002, SYS-001.')),
          ('ficha', 'Registrar transferencia', ficha('RQF-007', 'Registrar transferencia', ent('RF-07', 'cuentaOrigen, cuentaDestino e importe') + '\nCajero o cliente; el cliente solo puede usar una cuenta propia como origen. En una sola transacción bloquea las dos cuentas en orden de código, mueve el importe y registra los movimientos 009 (salida) y 008 (ingreso), con el empleado autenticado o el 9999 (internet) si opera un cliente.\nSalida: nuevo saldo de la cuenta de origen y números de movimiento.', 'OBJ-003', 'Reglas: RN-01 a RN-09. El administrador recibe AUTH-005. Errores: AUTH-003, AUTH-005, CTA-001, CTA-002, MOV-001 a MOV-004, SYS-001.')),
          ]

    B += [('h3', 'Requisitos funcionales nuevos: Mashup y pagos QR'),
          ('p', 'Estos requisitos incorporan las funciones del taller “Mashup EurekaBank .NET / SQL Server”. Frankfurter y OSRM los consulta el servidor, que entrega a los clientes datos ya combinados con los de la base.'),
          ('ficha', 'Consultar mis cuentas', ficha('RQF-008', 'Consultar mis cuentas', ent('RF-08', 'ninguna') + '\nSolo cliente. Lista todas sus cuentas (también las canceladas) con moneda, estado y saldo, y el total por moneda de las cuentas activas.\nSalida: lista de cuentas y totales.', 'OBJ-003', 'Errores: AUTH-003, AUTH-005, SYS-001.')),
          ('ficha', 'Convertir moneda', ficha('RQF-009', 'Convertir moneda', ent('RF-09', 'importe, moneda de origen y moneda de destino (ISO 4217)') + '\nEl servidor obtiene la tasa de Frankfurter (o de su caché de 30 minutos) y calcula importe × tasa.\nSalida: importe convertido (2 decimales), tasa (4 decimales), fecha de referencia, proveedor y, si se usó una tasa anterior, un aviso con su fecha.', 'OBJ-004', 'Reglas: RN-11, RN-12. Errores: AUTH-003, DATA-001, MOV-001, CNV-001, EXT-001. Es informativa: no modifica saldos.')),
          ('ficha', 'Convertir saldos', ficha('RQF-010', 'Convertir saldos', ent('RF-10', 'moneda de destino') + '\nSolo cliente. Para cada cuenta propia muestra el saldo de la base y su equivalente en la moneda elegida, con la tasa y su fecha.\nSalida: lista de saldos convertidos.', 'OBJ-004', 'Si Frankfurter no responde y no hay tasa previa, los saldos se devuelven sin convertir con el aviso EXT-001. Errores: AUTH-003, AUTH-005, CNV-001.')),
          ('ficha', 'Consultar agencias', ficha('RQF-011', 'Consultar agencias', ent('RF-11', 'ninguna') + '\nEl sistema lista las agencias ACTIVAS con coordenadas válidas.\nSalida: código, nombre, dirección, ciudad, teléfono, horario, servicios, latitud y longitud.', 'OBJ-004', 'Regla: RN-13. Las agencias con coordenadas inválidas se excluyen y se registran en el log. Errores: AUTH-003, SYS-001.')),
          ('ficha', 'Calcular ruta a una agencia', ficha('RQF-012', 'Calcular ruta a una agencia', ent('RF-12', 'código de agencia, latitud y longitud de origen') + '\nEl servidor consulta OSRM route con alternativas y combina el resultado con los datos de la agencia.\nSalida: alternativas con distancia (km), duración (min), geometría y pasos, marcando la más rápida y la más corta.', 'OBJ-004', 'Regla: RN-14. El origen sale del GPS o de la geolocalización del navegador, o se escribe a mano. Errores: AUTH-003, DATA-001 (coordenadas fuera de rango), AGE-001, EXT-002.')),
          ('ficha', 'Recomendar agencia más conveniente', ficha('RQF-013', 'Recomendar agencia más conveniente', ent('RF-13', 'latitud y longitud de origen') + '\nEl servidor consulta OSRM table con el origen y todas las agencias activas y elige la de menor duración. Si OSRM no responde, calcula la distancia en línea recta (Haversine) y lo indica en la advertencia.\nSalida: agencia recomendada con distancia, duración y método (OSRM o LINEA_RECTA), y la comparación de todas las agencias ordenada por duración.', 'OBJ-004', 'Regla: RN-20. Errores: AUTH-003, DATA-001, AGE-001 (no hay agencias activas).')),
          ('ficha', 'Registrar cliente', ficha('RQF-014', 'Registrar cliente', ent('RF-14', 'cédula, nombres, apellidos, ciudad, dirección, teléfono, correo, usuario y clave') + '\nSolo administrador. Valida los datos, verifica que la cédula y el usuario no existan, genera el código del cliente, guarda la clave con BCrypt e inserta el cliente y su usuario_cliente en una sola transacción.\nSalida: datos del cliente registrado (sin la clave).', 'OBJ-005', 'Regla: RN-21. El cliente nuevo no tiene cuentas (la apertura está fuera del alcance). Errores: AUTH-003, AUTH-005, CLI-001, CLI-002, DATA-001, SYS-001.')),
          ('ficha', 'Consultar clientes', ficha('RQF-015', 'Consultar clientes', ent('RF-15', 'filtro (cédula, código o nombre) o código del cliente') + '\nSolo administrador. Lista los clientes que coinciden con el filtro; el detalle incluye sus cuentas y el estado de su usuario de banca en línea.\nSalida: lista de clientes o detalle con sus cuentas.', 'OBJ-005', 'Un filtro sin coincidencias devuelve OK-000 con lista vacía. Errores: AUTH-003, AUTH-005, CTA-001 (cliente inexistente), SYS-001.')),
          ('ficha', 'Administrar comercios', ficha('RQF-016', 'Administrar comercios', ent('RF-16', 'datos del comercio, o id y estado, según la operación') + '\nAdministrador: lista todos los comercios, registra uno nuevo (nombre, RUC, dirección, teléfono, correo, cliente dueño y cuenta receptora del dueño) y lo activa o desactiva. El cliente dueño solo puede listar los suyos, para elegir dónde cobrar.\nSalida: comercios con su dueño, cuenta receptora, moneda y estado.', 'OBJ-005', 'Regla: RN-22. Errores: AUTH-003, AUTH-005, DATA-001, CTA-001 (dueño o cuenta inexistente o ajena), CTA-002, SYS-001.')),
          ('ficha', 'Generar cobro QR', ficha('RQF-017', 'Generar cobro QR', ent('RF-17', 'idEstablecimiento, importe, concepto y minutosVigencia (1 a 60, por defecto 15)') + '\nCliente dueño del comercio o administrador. Verifica que el comercio esté ACTIVO, crea el cobro PENDIENTE con un tokenQR aleatorio, la moneda de la cuenta receptora y la fecha de expiración, y arma el contenido https://<host-web>/PagosQR/Resolver/<tokenQR>. Con obtenerImagenCobro el servidor genera con QRCoder la imagen PNG de 300 × 300.\nSalida: cobro (token, contenido, comercio, importe, moneda, concepto, creación, expiración, estado) e imagen en base64.', 'OBJ-006', 'Reglas: RQ01, RQ03, RN-15. Errores: AUTH-003, AUTH-005, MOV-001, DATA-001, QR-001, QR-003, SYS-001.')),
          ('ficha', 'Consultar cobro QR', ficha('RQF-018', 'Consultar cobro QR', ent('RF-18', 'contenido leído del QR (URL completa o solo el token)') + '\nSolo cliente. El sistema extrae el token, verifica que la URL sea de EurekaBank, que el cobro exista y que el comercio esté ACTIVO, y calcula el estado (EXPIRADO si venció).\nSalida: comercio, importe, moneda, concepto, vencimiento y estado; el cliente elige una de sus cuentas activas para pagar.', 'OBJ-006', 'Reglas: RQ01, RQ02, RQ12, RN-15. El token identifica el cobro, pero no autoriza el pago. Errores: AUTH-003, AUTH-005, DATA-001, QR-001, QR-002, QR-003.')),
          ('ficha', 'Pagar cobro QR', ficha('RQF-019', 'Pagar cobro QR', ent('RF-19', 'tokenQR, cuenta de origen y claveIdempotencia (GUID); no recibe importe') + '\nSolo cliente. En una sola transacción Serializable: busca un pago con la misma clave (si existe, lo devuelve); valida que el cobro exista, esté PENDIENTE y vigente y que el comercio esté ACTIVO; verifica que la cuenta de origen sea del cliente; bloquea las dos cuentas en orden de código; comprueba estado, moneda y saldo con el importe guardado; registra el débito 011 y el crédito 012 con el empleado 9999; actualiza saldos y contadores; marca el cobro PAGADO e inserta el pago.\nSalida: comprobante (referencia, fecha, comercio, cuenta enmascarada, importe, moneda, estado y movimientos).', 'OBJ-006', 'Reglas: RQ01 a RQ12, RN-16, RN-17. Errores: AUTH-003, AUTH-005, CTA-001, CTA-002, MOV-002 a MOV-004, QR-001 a QR-004, SYS-001. Cualquier error revierte todo (rollback). En la web, después de pagar se redirige (PRG).')),
          ('ficha', 'Cancelar cobro QR', ficha('RQF-020', 'Cancelar cobro QR', ent('RF-20', 'tokenQR') + '\nCliente dueño del comercio o administrador. Solo un cobro PENDIENTE pasa a CANCELADO; el registro no se borra.\nSalida: cobro con su nuevo estado.', 'OBJ-006', 'Reglas: RQ11, RN-15. Errores: AUTH-003, AUTH-005, QR-001, QR-004.')),
          ('ficha', 'Consultar comprobante de pago', ficha('RQF-021', 'Consultar comprobante de pago', ent('RF-21', 'referencia del pago') + '\nEl pagador, el dueño del comercio que cobró o el administrador.\nSalida: comprobante del pago, consultado siempre desde la base (no desde una imagen).', 'OBJ-006', 'Regla: RN-18. Un comprobante ajeno se responde como inexistente (CTA-001). Errores: AUTH-003, AUTH-005, DATA-001.')),
          ('ficha', 'Consultar historial de pagos', ficha('RQF-022', 'Consultar historial de pagos', ent('RF-22', 'ninguna') + '\nSolo cliente. Lista sus pagos QR del más reciente al más antiguo.\nSalida: referencia, fecha, comercio, importe, moneda y estado.', 'OBJ-006', 'Sin pagos devuelve OK-000 con lista vacía. Errores: AUTH-003, AUTH-005, SYS-001.')),
          ('ficha', 'Consultar cobros del comercio', ficha('RQF-023', 'Consultar cobros del comercio', ent('RF-23', 'idEstablecimiento (opcional)') + '\nEl cliente dueño ve los cobros y pagos de sus comercios; el administrador ve los de todos o los de un comercio.\nSalida: cantidad, total cobrado, cobros (con su estado) y pagos con la cuenta de origen enmascarada.', 'OBJ-006', 'Un cliente sin comercio recibe AUTH-005. Errores: AUTH-003, AUTH-005, SYS-001.')),
          ]

    B += [('h3', 'Reglas de negocio'),
          ('p', 'Las siguientes reglas se validan obligatoriamente en el servidor. Los clientes pueden validar los mismos datos para orientar al usuario, pero esa validación no reemplaza a la del servidor.'),
          ('tabla', 'Reglas de negocio', [
              ['Código', 'Regla', 'Error', 'RF'],
              ['RN-01', 'El importe es numérico, mayor que cero, con máximo dos decimales y dentro del límite de DECIMAL(12,2); se maneja con el tipo decimal de C#.', 'MOV-001', 'RF-05 a RF-07, RF-09, RF-17'],
              ['RN-02', 'La cuenta debe existir y estar ACTIVA para registrar una transacción.', 'CTA-001 / CTA-002', 'RF-03 a RF-07, RF-19'],
              ['RN-03', 'Un retiro, una transferencia o un pago no puede superar el saldo disponible.', 'MOV-002', 'RF-06, RF-07, RF-19'],
              ['RN-04', 'La cuenta de origen y la de destino deben ser diferentes.', 'MOV-003', 'RF-07, RF-19'],
              ['RN-05', 'Solo se transfiere o paga entre cuentas de la misma moneda.', 'MOV-004', 'RF-07, RF-19'],
              ['RN-06', 'Toda operación, salvo el inicio de sesión, requiere un token válido; el movimiento se registra con el empleado autenticado o con el 9999 (internet) si opera un cliente.', 'AUTH-003', 'RF-02 a RF-23'],
              ['RN-07', 'Las operaciones monetarias son atómicas: una transacción de EF Core (Serializable o UPDLOCK, ROWLOCK) bloquea las cuentas en orden de código, actualiza saldos y contadores, registra los movimientos y confirma; ante cualquier fallo, rollback.', 'SYS-001', 'RF-05 a RF-07, RF-19'],
              ['RN-08', 'Cada operación comprueba el rol del token: depósito y retiro solo cajero; clientes y comercios solo administrador; mis cuentas, conversión de saldos, consulta y pago de cobros e historial solo cliente; generar, cancelar y ver cobros solo el dueño del comercio o el administrador. Ocultar un botón no basta.', 'AUTH-005', 'RF-05 a RF-08, RF-10, RF-14 a RF-23'],
              ['RN-09', 'El cliente solo consulta y opera sus propias cuentas; una cuenta, un cliente o un comprobante ajeno se responde igual que uno inexistente (prevención de IDOR).', 'CTA-001', 'RF-03, RF-04, RF-07, RF-19, RF-21'],
              ['RN-10', 'Cinco intentos fallidos seguidos bloquean al cliente durante 5 minutos.', 'AUTH-004', 'RF-01'],
              ['RN-11', 'Importe convertido = importe × tasa, con 2 decimales y redondeo al alza desde la mitad (MidpointRounding.AwayFromZero); tasa con 4 decimales. Con monedas iguales no se llama a la API. La conversión no modifica saldos.', 'CNV-001', 'RF-09, RF-10'],
              ['RN-12', 'Las tasas se guardan en caché (IMemoryCache) 30 minutos por par de monedas; si Frankfurter falla (10 s para conectar, 15 s por petición) se usa la última tasa con un aviso de su fecha; sin tasa previa, error.', 'EXT-001', 'RF-09, RF-10'],
              ['RN-13', 'Solo se muestran agencias ACTIVAS con latitud entre -90 y 90 y longitud entre -180 y 180.', 'AGE-001', 'RF-11 a RF-13'],
              ['RN-14', 'La ruta se pide a OSRM con alternativas; la más rápida es la de menor duración y la más corta la de menor distancia. Si OSRM falla, se informa sin afectar a la lista de agencias.', 'EXT-002', 'RF-12'],
              ['RN-15', 'Un cobro QR tiene un tokenQR de 32 bytes aleatorios en Base64Url, una vigencia de 1 a 60 minutos y uno de los estados PENDIENTE, PAGADO o CANCELADO; EXPIRADO no se guarda, se calcula al leer. Solo se generan cobros para comercios activos y solo un cobro PENDIENTE se paga o se cancela.', 'QR-001 a QR-004', 'RF-17 a RF-20'],
              ['RN-16', 'El pago debita la cuenta del cliente (movimiento 011) y acredita la cuenta receptora del comercio (012) en la misma transacción, con el importe guardado en el cobro y una referencia GUID única.', 'SYS-001', 'RF-19'],
              ['RN-17', 'Cada intento de pago lleva una claveIdempotencia única que el cliente genera al abrir la confirmación y reutiliza al reintentar; un segundo envío con la misma clave devuelve el mismo comprobante sin cobrar otra vez.', '—', 'RF-19'],
              ['RN-18', 'Un comprobante solo lo ven el pagador, el dueño del comercio y el administrador; la cuenta de origen se muestra enmascarada (****0002).', 'CTA-001', 'RF-21, RF-23'],
              ['RN-19', 'La base solo se alcanza por el túnel SSM (desarrollo) o por la red privada desde la EC2 (producción); el servidor usa el usuario eureka (SELECT, INSERT y UPDATE) y las claves nunca se guardan en el repositorio.', 'SYS-001', 'RC-04 a RC-08'],
              ['RN-20', 'La agencia más conveniente es la de menor duración según OSRM table; si OSRM no responde, se usa la menor distancia en línea recta (Haversine) y se avisa.', 'AGE-001', 'RF-13'],
              ['RN-21', 'Un cliente nuevo tiene cédula de 10 dígitos, correo y teléfono con formato válido; la cédula y el usuario no se repiten y la clave se guarda con BCrypt.', 'CLI-001 / CLI-002', 'RF-14'],
              ['RN-22', 'Un comercio tiene un cliente dueño y una cuenta receptora ACTIVA de ese dueño; un comercio inactivo no genera ni recibe pagos.', 'CTA-001 / QR-003', 'RF-16, RF-17'],
          ]),
          ('h3', 'Reglas del pago QR'),
          ('p', 'El taller define doce reglas para el pago con QR. Todas se validan en el servidor, dentro de la transacción del pago cuando corresponde:'),
          ('tabla', 'Reglas del pago QR (RQ01 a RQ12)', [['Código', 'Regla', 'Cómo se cumple', 'Error']] + [list(r) for r in RQ]),
          ('h3', 'Códigos de respuesta'),
          ('p', ('Las respuestas correctas contienen estado (OK), codigo (OK-000), mensaje y los datos de la operación. Los errores se devuelven como FaultException<ErrorServicio>, cuyo detalle contiene codigo y mensaje.' if soap else
                 'Las respuestas correctas contienen estado (OK), codigo (OK-000), mensaje y los datos de la operación con HTTP 200. Los errores se devuelven en JSON {estado, codigo, mensaje} con el estado HTTP indicado.')),
          ('tabla', 'Códigos de respuesta', [['Código', 'Devuelto como', 'Mensaje', 'RF']] + [[c, devuelto(c), m, rf] for c, m, _, rf in CODIGOS]),
          ]

    B += [('h2', 'Requisitos No Funcionales'),
          ('h3', 'Objetivo General'),
          ('p', 'Para el sistema “EurekaBank” se han identificado los siguientes requerimientos no funcionales. Los diez primeros corresponden a los del taller Mashup; los siguientes cubren la arquitectura, el despliegue, la disponibilidad de la nube y de las APIs y la calidad del software.'),
          rnf('RNF-001', 'Acceso web y multicanal', 'La aplicación funciona desde un navegador web (ASP.NET Core MVC) y, con el mismo contrato %s, desde la consola, el escritorio y el móvil.' % tecc),
          rnf('RNF-002', 'Base de datos en la nube', 'La información bancaria se almacena en Amazon RDS for SQL Server Express 2022 (instancia grupo03-mssql, clase de capa gratuita, región us-east-2). La instancia es privada (sin acceso público), su grupo de seguridad solo admite a las EC2 del grupo y su zona horaria es SA Pacific Standard Time.'),
          rnf('RNF-003', 'Comunicación cifrada con la base', 'La conexión del servidor con la RDS usa Encrypt=True (TLS). En desarrollo viaja además por el túnel cifrado de Systems Manager a través de la EC2 grupo03-puente-bdd (rol grupo03-ec2-ssm, sin puertos de entrada); en producción, por la red privada de la VPC.'),
          rnf('RNF-004', 'Contraseñas con hash', 'Las claves de los clientes se guardan con BCrypt (BCrypt.Net-Next) y las de los empleados con SHA-256, como en la base de la primera versión; ninguna clave viaja de vuelta al cliente ni se escribe en los logs.'),
          rnf('RNF-005', 'Validación en el servidor', 'Todas las entradas y reglas de negocio se validan en el núcleo del servidor; la validación de los clientes solo orienta al usuario. En la web, los formularios POST llevan [ValidateAntiForgeryToken].'),
          rnf('RNF-006', 'Acceso a datos con Entity Framework Core', 'El acceso a la base se hace con Entity Framework Core 10 y el proveedor de SQL Server, en modo Database First (Scaffold-DbContext hacia EurekaNube.Nucleo/Datos). Las entidades generadas son partial y la lógica va en archivos aparte; las consultas son LINQ o FromSql parametrizado, nunca SQL concatenado.'),
          rnf('RNF-007', 'Separación de responsabilidades con MVC', 'La web usa ASP.NET Core MVC (Controllers, Views .cshtml con Razor y Models como view models) y los otros tres clientes separan vista, controlador y servicio. La vista solo captura datos y muestra resultados; nunca construye mensajes %s, valida credenciales ni llama a APIs de datos externas.' % tecc),
          rnf('RNF-008', 'Transacciones e idempotencia', 'Las operaciones monetarias se ejecutan en transacciones de base de datos (BeginTransaction con IsolationLevel.Serializable o UPDLOCK, ROWLOCK), con bloqueo de las cuentas en orden de código para evitar interbloqueos y rollback ante cualquier error; el pago QR es idempotente por su clave única.'),
          rnf('RNF-009', 'APIs externas por HTTPS', 'Frankfurter y OSRM se consumen solo desde el servidor, por HTTPS, con IHttpClientFactory, 10 s para conectar y 15 s por petición, validación de la respuesta, caché de tasas de 30 minutos y degradación controlada (tasa anterior, línea recta o agencias sin ruta). Ninguna falla externa afecta a las operaciones bancarias.'),
          rnf('RNF-010', 'Credenciales fuera del repositorio', 'Las credenciales de AWS, la cadena de conexión (conexion.json, appsettings.Development.json), la clave .pem de la EC2 y las publicaciones no se suben a Git; en producción la cadena va en una variable de entorno del grupo de aplicaciones de IIS.'),
          rnf('RNF-011', 'Arquitectura SOA con %s' % tecc, ('El servidor expone las operaciones en siete servicios SOAP de CoreWCF con BasicHttpBinding, descritos en su WSDL (AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS, ClienteWS y PagoQRWS).' if soap else 'El servidor expone las operaciones como recursos REST bajo /api con controladores de ASP.NET Core Web API, JSON, estados HTTP coherentes y documentación Swagger.') + ' Se separan la fachada, el núcleo (servicios, seguridad e integración) y los datos; el núcleo EurekaNube.Nucleo es idéntico en los servidores SOAP y REST del grupo.'),
          rnf('RNF-012', 'Despliegue en AWS EC2 con IIS', 'Para la entrega, el servidor (%s) y la web se publican con dotnet publish en IIS sobre la EC2 Windows Server grupo03-iis, con el .NET 10 Hosting Bundle y HTTPS; durante el desarrollo se ejecutan con Kestrel en los puertos %s y %s.' % (art, puerto, puerto_web)),
          rnf('RNF-013', 'Disponibilidad y costo de la nube', 'La infraestructura se enciende bajo demanda y se apaga al terminar; EventBridge Scheduler la apaga todas las noches con un rol que solo puede detenerla. Se trabaja dentro de la capa gratuita y con un presupuesto de gasto cero; la EC2 Windows se enciende solo para probar y para la defensa.'),
          rnf('RNF-014', 'Autorización por rol', 'El token de 30 minutos lleva el rol y cada operación del núcleo lo comprueba (AUTH-005). En la web, la cookie de autenticación de ASP.NET Core guarda el token y el rol, y los controladores llevan [Authorize(Roles = "...")]. Las consultas filtran por el usuario autenticado para evitar IDOR.'),
          rnf('RNF-015', 'Manejo de errores', 'El servidor captura todas las excepciones y responde %s con el código y el mensaje de la tabla de códigos; nunca devuelve trazas de error al cliente.' % ('con un FaultException<ErrorServicio>' if soap else 'en JSON con el estado HTTP correspondiente')),
          rnf('RNF-016', 'Configuración externa', 'La cadena de conexión, la duración de la sesión, las URL de los servicios externos, Qr:UrlBase y la URL del servidor en cada cliente (Servidor:Url en appsettings.json) se leen de la configuración; pasar de desarrollo a la EC2 no requiere recompilar.'),
          rnf('RNF-017', 'Usabilidad', 'Los clientes gráficos aplican la identidad visual “Azul” (paleta, tipografía Plus Jakarta Sans, sin gradientes ni emojis como iconos) y muestran mensajes claros en español; un estado nunca se comunica solo con color.', 'Media'),
          rnf('RNF-018', 'Rendimiento', 'Cada operación bancaria responde en menos de 3 segundos considerando la latencia hacia la región de Ohio; el servidor usa el pool de conexiones de SqlClient y atiende en paralelo a los cuatro clientes.', 'Media'),
          rnf('RNF-019', 'Mantenimiento', 'El sistema cuenta con manual técnico, diagramas UML y MER actualizados con el código, una guía de operación de la nube (BDD_NUBE_AWS/GUIA.md) y una sola solución .slnx por proyecto.', 'Media'),
          ('p', 'Reglas de operación'),
          ('li', 'Antes de usar el sistema se verifica el estado de la infraestructura y se abre el túnel; al terminar se apaga si nadie más la usa.'),
          ('li', 'El sistema contará con control de acceso por usuario, contraseña, rol y token de sesión.'),
          ('li', 'Emitirá mensajes de alerta ante datos erróneos, reglas incumplidas o servicios externos no disponibles.'),
          ('li', 'Emitirá comprobantes con el nuevo saldo al registrar una transacción o un pago.'),
          ('h2', 'Otros Requerimientos'),
          ('h3', 'Restricciones de Diseño'),
          ('li', 'Se mantiene la misma línea gráfica, paleta de colores y distribución visual en todos los clientes con interfaz gráfica; escritorio y móvil comparten las pantallas de EurekaNube.Shared.'),
          ('li', 'El cliente de consola opera en modo texto; las agencias y rutas se presentan como tablas, el QR se pega como texto y la imagen del cobro se guarda como PNG.'),
          ('li', 'La lógica bancaria y la integración con servicios externos residen solo en el núcleo del servidor; las fachadas y los clientes nunca la reimplementan.'),
          ('h3', 'Restricciones de Hardware'),
          ('li', 'Procesador Intel Core i3 o superior, 8 GB de RAM en el equipo de desarrollo y 4 GB en los clientes; EC2 Windows Server de la capa gratuita para la publicación.'),
          ('li', 'Celular Android 7 o superior con cámara y GPS para las funciones de QR y rutas.'),
          ('li', 'Conexión a internet estable para el túnel SSM, la EC2 y los servicios externos.'),
          ('h3', 'Atributos de calidad'),
          ('li', 'Fiabilidad. – Las transacciones e idempotencia garantizan la consistencia de saldos, cobros y pagos.'),
          ('li', 'Disponibilidad. – Las fallas de los servicios externos se degradan de forma controlada; la base y la EC2 se operan con un procedimiento documentado.'),
          ('li', 'Portabilidad. – Cualquier cliente puede consumir el contrato %s sin importar su lenguaje.' % tecc),
          ('li', 'Seguridad. – Base privada, conexión cifrada, roles validados en el servidor, hashing de claves y privilegios mínimos.'),
          ('li', 'Mantenibilidad. – Capas en el servidor, núcleo común SOAP/REST, EF Core Database First y MVC en los clientes.'),
          ('h1', 'Requisitos de Rendimiento'),
          ('h2', 'Requisitos de Interfaces Externas'),
          ('h3', 'Interfaces de Usuario'),
          ('p', 'Los cuatro clientes tienen interfaces distintas según su entorno de ejecución:'),
          ('li', 'Clientes con interfaz gráfica (web, móvil, escritorio): formularios con validación, tablas de movimientos, mapa Leaflet de agencias con la ruta y la recomendación, lector de QR (cámara o imagen), imagen del cobro QR y comprobantes.'),
          ('li', 'Cliente de consola: menús numéricos, tablas de texto, el QR pegado como texto y la imagen del cobro guardada como archivo.'),
          ('h3', 'Interfaces de Hardware'),
          ('p', 'Pantalla, teclado, ratón o pantalla táctil; cámara y GPS en el móvil.'),
          ('h3', 'Interfaces de Software'),
          ('li', 'Sistema operativo: Windows 11, Windows Server 2022 (EC2) y Android.'),
          ('li', 'Navegador web: Chrome, Firefox o Edge (con permiso de cámara y de ubicación; la cámara exige HTTPS fuera de localhost).'),
          ('li', 'AWS CLI v2 con Session Manager plugin y SQL Server Management Studio o DBeaver para operar la base en la nube.'),
          ('h3', 'Interfaces de Comunicación'),
          ('p', 'Clientes y servidor se comunican por HTTP o HTTPS (%s). El servidor llega a la RDS con EF Core por TDS cifrado (túnel SSM en 127.0.0.1,1434 durante el desarrollo, endpoint privado en 1433 desde la EC2) y a Frankfurter y OSRM por HTTPS.' % ('mensajes SOAP en XML' if soap else 'JSON')),
          ('h3', 'Base de Datos'),
          ('p', 'El sistema utiliza la base eurekabank en AWS RDS for SQL Server Express 2022 con 15 tablas. El servidor es el único componente que accede a ella; las escrituras se limitan a saldos y contadores de cuentas, movimientos, sesiones, intentos de acceso, clientes y sus usuarios, comercios, cobros y pagos. La base es compartida por TG.2.2 y TG.2.4 e independiente de la MySQL de los proyectos Java.'),
          ('toc', 'RECOMENDACIONES'),
          ('li', 'Avisar en el grupo antes de cargar o reiniciar datos en la base en la nube: el script 01 borra los datos de todos.'),
          ('li', 'Apagar la RDS y las EC2 al terminar cada jornada, aunque exista el apagado automático; una EC2 Windows encendida todo el día consume crédito.'),
          ('li', 'Controlar el versionamiento del contrato %s: cualquier cambio exige actualizar los cuatro clientes.' % tecc),
          ('li', 'Volver a generar las entidades con Scaffold-DbContext cada vez que cambie una tabla, sin tocar los archivos generados.'),
          ('toc', 'CONCLUSIONES'),
          ('li', 'El sistema conserva las funciones de la primera versión y las amplía con banca en línea, administración de clientes y comercios, servicios externos y pagos con QR dinámico sobre una base de datos en la nube.'),
          ('li', 'Ordenar los requisitos en plataforma en la nube, funciones anteriores y funciones nuevas facilita su trazabilidad hacia los casos de uso y los diagramas.'),
          ('li', 'Concentrar las reglas, los permisos por rol y la integración con las APIs en el núcleo del servidor mantiene a los cuatro clientes ligeros y con el mismo comportamiento.'),
          ('toc', 'BIBLIOGRAFÍA'),
          ('p', 'Amazon Web Services. (2026). Amazon RDS for Microsoft SQL Server. https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_SQLServer.html'),
          ('p', 'Amazon Web Services. (2026). AWS Systems Manager Session Manager. https://docs.aws.amazon.com/systems-manager/latest/userguide/session-manager.html'),
          ('p', 'Frankfurter. (2026). Frankfurter API documentation. https://frankfurter.dev/'),
          ('p', 'IEEE. (1998). IEEE Recommended Practice for Software Requirements Specifications (IEEE Std 830-1998).'),
          ('p', 'Microsoft. (2026). Entity Framework Core. https://learn.microsoft.com/ef/core/'),
          ('p', 'Microsoft. (2026). Host ASP.NET Core on Windows with IIS. https://learn.microsoft.com/aspnet/core/host-and-deploy/iis/'),
          ('p', 'Project OSRM. (2026). OSRM API documentation. https://project-osrm.org/docs/v5.24.0/api/'),
          ]
    titulo_cover = 'SOA CON %s EN .NET CON BDD EN LA NUBE' % TEC
    return caso, B, titulo_cover


# ---------------------------------------------------------------------------------------------
def generar(e):
    doc = docx.Document(str(PLANTILLA))
    pl = Plantilla(doc)
    body = pl.body
    hijos = list(body)

    def buscar(cond, desde=0):
        for i in range(desde, len(hijos)):
            if cond(hijos[i]):
                return i
        raise LookupError

    P, T = qn('w:p'), qn('w:tbl')
    i_caso = buscar(lambda el: el.tag == P and texto(el).strip() == 'CASO DE ESTUDIO')
    i_corte = buscar(lambda el: el.tag == P and el.find('./' + qn('w:pPr') + '/' + qn('w:sectPr')) is not None, i_caso)
    fin = hijos[-1]
    tablas = [el for el in hijos[i_caso:] if el.tag == T]

    def par(cond):
        return hijos[buscar(lambda el: el.tag == P and cond(el), i_caso)]

    pl.muestra('p', hijos[i_caso + 1])
    pl.muestra('li_caso', par(lambda el: texto(el).startswith('Gestión de acceso')))
    pl.muestra('li', par(lambda el: texto(el).startswith('Permitir el ingreso del empleado')))
    pl.muestra('li2', par(lambda el: texto(el).startswith('Campos de texto para las credenciales')))
    pl.muestra('h1', par(lambda el: texto(el) == 'Introducción'))
    pl.muestra('h2', par(lambda el: texto(el) == 'Definiciones' and estilo(el) == 'Ttulo2'))
    pl.muestra('h3', par(lambda el: texto(el) == 'Interfaces de usuario'))
    pl.muestra('toc', par(lambda el: texto(el) == 'RECOMENDACIONES'))
    pl.muestra('leyenda_tabla', par(lambda el: texto(el) == 'Tabla 1. Definiciones'))
    pl.muestra('leyenda_figura', par(lambda el: estilo(el) == 'Descripcin' and 'SEQ Ilustración' in ''.join(x.text or '' for x in el.iter(qn('w:instrText')))))
    centro = copy.deepcopy(pl.muestras['p'])
    ppr = centro.find(qn('w:pPr'))
    jc = _el('w:jc')
    jc.set(qn('w:val'), 'center')
    ppr.append(jc)
    pl.muestras['centro'] = centro
    pl.muestra('tabla2', tablas[0])
    pl.muestra('tabla5', tablas[2])
    pl.muestra('tabla4', tablas[17])
    pl.muestra('ficha', tablas[18])
    hardware = tablas[5]

    caso, cuerpo, titulo_cover = contenido(e)

    for el in hijos[i_caso + 1:i_corte]:
        body.remove(el)
    corte = hijos[i_corte]
    for el in hijos[i_corte + 1:]:
        if el is not fin:
            body.remove(el)
    for b in caso:
        for el in _construir(pl, b, hardware):
            corte.addprevious(el)
    for b in cuerpo:
        for el in _construir(pl, b, hardware):
            fin.addprevious(el)

    # diagramas (si ya están los PNG de revisión .NET): CU general, arquitectura y MER físico
    TEC = 'SOAP' if e == 'SOAP' else 'RESTFUL'
    imagenes = [('[Insertar diagrama: CU general', 'CU_General_EurekaBank_%s_DotNet_Nube' % e, 16, 20),
                ('[Insertar diagrama: arquitectura', 'Arquitectura_EurekaBank_v2_%s_DotNet_Nube' % e, 16, 12),
                ('[Insertar diagrama: MER físico', 'MER_Fisico_EurekaBank_%s_DOTNET_Nube' % TEC, 16, 20)]
    faltan = []
    for p in list(body.iter(qn('w:p'))):
        for prefijo, nombre, ancho, alto in imagenes:
            if texto(p).startswith(prefijo) and not poner_imagen(doc, p, REVISION_NET[e] / (nombre + '.png'), ancho, alto):
                faltan.append(nombre)
    reemplazar_en_parrafos(body, [('SOA CON SOAP EN .NET CON BDD LOCAL', titulo_cover), ('02/11/2026', FECHA)])
    destino = DESTINO[e]
    destino.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(destino))
    print('Generado:', destino, '| tablas:', pl.n_tabla, '| figuras:', pl.n_figura,
          '| diagramas pendientes:', ', '.join(faltan) or 'ninguno')
    return destino


if __name__ == '__main__':
    estilos = [a.upper() for a in sys.argv[1:]] or ['SOAP', 'REST']
    for est in estilos:
        generar(est)
