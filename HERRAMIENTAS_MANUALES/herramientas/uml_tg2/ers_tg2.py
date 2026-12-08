"""Genera el ERS de EurekaBank v2 (BDD en la nube) para TG.2.1 (SOAP) y TG.2.3 (REST).

Uso:  python -X utf8 ers_tg2.py            (genera los dos)
      python -X utf8 ers_tg2.py SOAP|REST

Plantilla de formato: el ERS de TG.1.1 (portada, estilos, índices y tablas). El contenido sigue el
orden acordado: 1) plataforma de BDD en la nube (RC), 2) funciones anteriores (RF-01..07),
3) funciones nuevas con APIs externas y mashup (RF-08..19). Contrato: PARCIAL2/README_EUREKABANK_JAVA_BDDNUBE.md
"""
import copy
import sys
from pathlib import Path

import docx
from docx.oxml.ns import qn

sys.path.insert(0, str(Path(__file__).parent))
from docclon import (REVISION, Plantilla, _el, _limpiar_ids, estilo, poner_imagen, poner_texto,  # noqa: E402
                     reemplazar_en_parrafos, texto)

REPO = Path(__file__).resolve().parents[3]
PLANTILLA = REPO / 'PARCIAL1/TG.1.1. PAO202651_EUREKA_BDDLOCAL_SOAP_JAVA_NRC36884_GR03/01. UML/01 ERS/ERS_EUREKA_SOAP_JAVA_BDDLOCAL_GR03.docx'
DESTINO = {
    'SOAP': REPO / 'PARCIAL2/TG.2.1. PAO202651_EUREKA_BDDNUBE_SOAP_JAVA_NRC36884_GR03/01. UML/01 ERS/ERS_EUREKA_SOAP_JAVA_BDDNUBE_GR03.docx',
    'REST': REPO / 'PARCIAL2/TG.2.3. PAO202651_EUREKA_BDDNUBE_RESTFUL_JAVA_NRC36884_GR03/01. UML/01 ERS/ERS_EUREKA_RESTFUL_JAVA_BDDNUBE_GR03.docx',
}
FECHA = '06/12/2026'

# ---------------------------------------------------------------------------------------------
# Datos comunes
# ---------------------------------------------------------------------------------------------
RC = [  # código, caso de uso, requisito
    ('RC-01', 'Iniciar sesión en AWS', 'El administrador debe autenticarse en la cuenta AWS del grupo (proyecto con invitación) mediante aws login antes de operar la infraestructura.'),
    ('RC-02', 'Consultar estado de la infraestructura', 'El sistema debe informar si la EC2 puente y la instancia RDS grupo03-mysql están encendidas, apagadas o en transición.'),
    ('RC-03', 'Encender y apagar la base de datos', 'El sistema debe encender la RDS y la EC2 bajo demanda, esperar a que estén disponibles y apagarlas al terminar; además se apagan solas a las 23:00.'),
    ('RC-04', 'Abrir el túnel SSM', 'El sistema debe abrir un túnel cifrado de AWS Systems Manager a través de la EC2 que publique la RDS privada en 127.0.0.1:3307.'),
    ('RC-05', 'Cargar y verificar la base de datos', 'El administrador debe crear y cargar la base eurekabank con los scripts del proyecto y verificar los conteos y el cuadre de saldos.'),
    ('RC-06', 'Configurar la conexión del servidor', 'El servidor debe leer la URL, el usuario y la clave de db.properties, conectarse a la RDS por el túnel con el usuario eureka y comprobar la conexión.'),
]
RF_ANT = [
    ('RF-01', 'Iniciar sesión', 'El sistema debe validar las credenciales del cajero (SHA-256) o del cliente (BCrypt) según el tipo de usuario y emitir un token de sesión con el rol.', 'Cajero, Cliente'),
    ('RF-02', 'Cerrar sesión', 'El sistema debe invalidar el token y registrar la salida.', 'Cajero, Cliente'),
    ('RF-03', 'Consultar cuenta', 'El sistema debe devolver los datos de una cuenta; el cliente solo puede consultar sus propias cuentas.', 'Cajero, Cliente'),
    ('RF-04', 'Consultar movimientos', 'El sistema debe devolver el historial de movimientos de una cuenta.', 'Cajero, Cliente'),
    ('RF-05', 'Registrar depósito', 'El sistema debe registrar un depósito en ventanilla y devolver el nuevo saldo.', 'Cajero'),
    ('RF-06', 'Registrar retiro', 'El sistema debe registrar un retiro en ventanilla con fondos suficientes y devolver el nuevo saldo.', 'Cajero'),
    ('RF-07', 'Registrar transferencia', 'El sistema debe transferir un importe entre dos cuentas de la misma moneda en una sola transacción; el cliente solo desde una cuenta propia.', 'Cajero, Cliente'),
]
RF_NUE = [
    ('RF-08', 'Consultar mis cuentas', 'El sistema debe listar las cuentas del cliente autenticado con su saldo y el total por moneda.', 'Cliente'),
    ('RF-09', 'Convertir moneda', 'El sistema debe convertir un importe entre dos monedas ISO 4217 consultando la API Frankfurter desde el servidor.', 'Cajero, Cliente'),
    ('RF-10', 'Convertir saldos', 'El sistema debe mostrar el equivalente de los saldos del cliente en la moneda elegida.', 'Cliente'),
    ('RF-11', 'Consultar agencias', 'El sistema debe listar las agencias activas con su ubicación, horario y servicios.', 'Cajero, Cliente'),
    ('RF-12', 'Calcular ruta a una agencia', 'El sistema debe calcular con OSRM las rutas desde un punto de origen hasta una agencia e indicar la más rápida y la más corta.', 'Cajero, Cliente'),
    ('RF-13', 'Administrar comercios y códigos QR', 'El sistema debe listar los comercios, generar códigos QR de cobro para los activos y activarlos o desactivarlos.', 'Cajero'),
    ('RF-14', 'Obtener imagen del código QR', 'El sistema debe generar la imagen PNG del código QR (ZXing) y devolverla en base64.', 'Cajero'),
    ('RF-15', 'Validar código QR', 'El sistema debe validar el contenido leído de un QR y devolver los datos del comercio que cobra.', 'Cliente'),
    ('RF-16', 'Pagar con código QR', 'El sistema debe debitar la cuenta del cliente y acreditar la del comercio en una sola transacción ACID, sin cobrar dos veces el mismo intento.', 'Cliente'),
    ('RF-17', 'Consultar comprobante de pago', 'El sistema debe devolver el comprobante de un pago solo a su dueño.', 'Cliente'),
    ('RF-18', 'Consultar historial de pagos', 'El sistema debe listar los pagos QR del cliente, del más reciente al más antiguo.', 'Cliente'),
    ('RF-19', 'Consultar cobros recibidos', 'El sistema debe listar los cobros QR de los comercios: el dueño ve los suyos y el cajero ve todos.', 'Cajero, Cliente'),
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
    ('RF-13', 'PagoQRWS', 'listarEstablecimientos', '—', 'GET', '/comercios', '—'),
    ('RF-13', 'PagoQRWS', 'generarQR', 'idEstablecimiento', 'POST', '/comercios/{id}/qr', 'id (ruta)'),
    ('RF-13', 'PagoQRWS', 'cambiarEstadoQR', 'idQr, estado', 'PUT', '/qr/{idQr}/estado', 'idQr (ruta), JSON: estado'),
    ('RF-14', 'PagoQRWS', 'obtenerImagenQR', 'idQr', 'GET', '/qr/{idQr}/imagen', 'idQr (ruta)'),
    ('RF-15', 'PagoQRWS', 'validarQR', 'contenido', 'POST', '/pagos/validar', 'JSON: contenido'),
    ('RF-16', 'PagoQRWS', 'pagarQR', 'token, cuentaOrigen, importe, claveIdempotencia', 'POST', '/pagos', 'JSON: token, cuentaOrigen, importe, claveIdempotencia'),
    ('RF-17', 'PagoQRWS', 'consultarComprobante', 'referencia', 'GET', '/pagos/{referencia}', 'referencia (ruta)'),
    ('RF-18', 'PagoQRWS', 'historialPagos', '—', 'GET', '/pagos', '—'),
    ('RF-19', 'PagoQRWS', 'cobrosRecibidos', '—', 'GET', '/cobros', '—'),
]

CODIGOS = [  # código, mensaje, HTTP (REST), RF
    ('OK-000', 'Operación realizada correctamente.', '200', 'Todos'),
    ('AUTH-001', 'Usuario o contraseña incorrectos.', '401', 'RF-01'),
    ('AUTH-002', 'El usuario no se encuentra activo.', '401', 'RF-01'),
    ('AUTH-003', 'Sesión inválida o expirada; inicie sesión nuevamente.', '401', 'RF-02 a RF-19'),
    ('AUTH-004', 'Demasiados intentos fallidos; espere 5 minutos e intente de nuevo.', '401', 'RF-01'),
    ('AUTH-005', 'El rol del usuario no permite esta operación.', '403', 'RF-05, RF-06, RF-08, RF-10, RF-13 a RF-18'),
    ('DATA-001', 'Datos incompletos o con formato inválido.', '400', 'Todos'),
    ('CTA-001', 'La cuenta no existe (también para una cuenta ajena del cliente).', '404', 'RF-03 a RF-07, RF-16'),
    ('CTA-002', 'La cuenta no se encuentra activa.', '400', 'RF-05 a RF-07, RF-16'),
    ('MOV-001', 'El importe debe ser mayor que cero y tener como máximo dos decimales.', '400', 'RF-05 a RF-07, RF-09, RF-16'),
    ('MOV-002', 'Saldo insuficiente para realizar la operación.', '400', 'RF-06, RF-07, RF-16'),
    ('MOV-003', 'La cuenta de destino debe ser diferente de la cuenta de origen.', '400', 'RF-07, RF-16'),
    ('MOV-004', 'Las cuentas deben tener la misma moneda.', '400', 'RF-07, RF-16'),
    ('CNV-001', 'Moneda no admitida o mal escrita.', '400', 'RF-09, RF-10'),
    ('EXT-001', 'El servicio externo de tasas de cambio no está disponible.', '503', 'RF-09, RF-10'),
    ('EXT-002', 'El servicio de rutas no está disponible.', '503', 'RF-12'),
    ('AGE-001', 'La agencia no existe o no está activa.', '404', 'RF-12'),
    ('QR-001', 'Código QR inválido o inexistente.', '404', 'RF-14 a RF-16'),
    ('QR-002', 'El código QR está inactivo o expiró.', '400', 'RF-15, RF-16'),
    ('QR-003', 'El comercio no está activo.', '400', 'RF-13, RF-15, RF-16'),
    ('SYS-001', 'No se pudo completar la operación; servicio o base de datos no disponible.', '500', 'Todos'),
]


def ficha(codigo, nombre, descripcion, objetivo, comentarios, importancia='Alta'):
    return [[codigo, nombre], ['Descripción', descripcion], ['Objetivo', objetivo], ['Importancia', importancia],
            ['Estado', 'Aprobado'], ['Estabilidad', 'Alta'], ['Comentarios', comentarios]]


def rnf(codigo, nombre, descripcion, importancia='Alta'):
    return ('ficha', 'Requerimiento no funcional ' + nombre,
            [[codigo, nombre], ['Descripción', descripcion], ['Importancia', importancia], ['Estado', 'Aprobado']])


# ---------------------------------------------------------------------------------------------
# Contenido según el estilo
# ---------------------------------------------------------------------------------------------
def contenido(e):
    soap = e == 'SOAP'
    TEC = 'SOAP' if soap else 'RESTFUL'
    tec = 'servicios web SOAP (JAX-WS)' if soap else 'una API REST (Jakarta RESTful Web Services) con JSON'
    tecc = 'SOAP' if soap else 'REST'
    proy = 'TG.2.1' if soap else 'TG.2.3'
    art = 'WS_EUREKA_NUBE_JAVA_SOAP' if soap else 'WS_EUREKA_NUBE_JAVA_REST'

    def op(rf):
        if soap:
            return ', '.join('%s.%s' % (o[1], o[2]) for o in OPERACIONES if o[0] == rf)
        return ', '.join('%s /api%s' % (o[4], o[5]) for o in OPERACIONES if o[0] == rf)

    def ent(rf, extra):
        tk = 'token en la cabecera SOAP' if soap else 'token en Authorization: Bearer'
        if rf == 'RF-01':
            return 'Operación: %s. Entrada: %s.' % (op(rf), extra)
        if extra == 'ninguna':
            return 'Operación: %s. Entrada: %s.' % (op(rf), tk)
        return 'Operación: %s. Entrada: %s, %s.' % (op(rf), tk, extra)

    caso = [
        ('p', 'Se desea desarrollar la segunda versión del sistema bancario EurekaBank. Conserva la atención en ventanilla de la primera versión (consulta de cuentas y movimientos, depósitos, retiros y transferencias), traslada la base de datos a la nube de Amazon Web Services (AWS) e incorpora la banca en línea del cliente, que integra servicios externos: tipos de cambio, agencias con mapa y rutas, y pagos con código QR.'),
        ('p', 'Se desea implementar un sistema de servicios de software basado en una Arquitectura Orientada a Servicios (SOA), la cual se atiene a las siguientes características:'),
        ('li_caso', '**Base de datos en la nube:** la base eurekabank reside en una instancia privada de Amazon RDS for MySQL 8.4 (grupo03-mysql, región us-east-2). Solo se accede a ella mediante un túnel cifrado de AWS Systems Manager a través de una instancia EC2 puente; la infraestructura se enciende bajo demanda y se apaga sola cada noche.'),
        ('li_caso', '**Dos actores:** el cajero atiende en ventanilla sobre cualquier cuenta; el cliente, desde la banca en línea, opera únicamente sobre sus propias cuentas. El inicio de sesión es único, recibe el tipo de usuario y emite un token que lleva el rol.'),
        ('li_caso', '**Funciones anteriores:** consulta de cuentas y movimientos, depósitos, retiros y transferencias, con las mismas reglas de negocio de la primera versión.'),
        ('li_caso', '**Servicios externos (mashup):** el servidor consulta la API Frankfurter para convertir monedas y el servicio OSRM para calcular rutas hacia las agencias, y genera los códigos QR con ZXing. Los clientes reciben el resultado por el mismo contrato %s y nunca llaman directamente a esas APIs.' % tecc),
        ('li_caso', '**Pagos con código QR:** el cajero genera los códigos QR de cobro de los comercios y el cliente los paga desde su cuenta; cada pago es una transacción ACID e idempotente.'),
        ('li_caso', '**Multicanal:** la aplicación se despliega como cliente de consola, cliente de escritorio (Java Swing), aplicación web y aplicación móvil (Android con Java (modelo, controlador y servicio) y Kotlin con Jetpack Compose (vista)); todos consumen los mismos servicios del servidor y aplican el patrón MVC.'),
        ('li_caso', 'Las reglas de negocio se validan siempre en el servidor y toda respuesta es estructurada: estado, código, mensaje y datos.'),
        ('li_caso', 'El sistema será desarrollado con Java 21, Jakarta EE 11 y Payara Server 7, con %s y base de datos MySQL 8.4 en AWS RDS.' % tec),
    ]

    lista = lambda filas: [['Código', 'Requerimiento', 'Caso de uso', 'Actor']] + filas

    if soap:
        tabla_ops = ('tabla', 'Operaciones de los servicios SOAP',
                     [['Servicio', 'Operación', 'Parámetros', 'RF']] +
                     [[o[1], o[2], ('token (cabecera), ' + o[3]) if o[0] != 'RF-01' and o[3] != '—' else ('token (cabecera)' if o[0] != 'RF-01' else o[3]), o[0]] for o in OPERACIONES])
        comunicacion = [
            ('li', 'Intercambio de datos: la comunicación entre los clientes y el servidor se rige por el estándar SOAP, según el contrato publicado en el WSDL de cada servicio (AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS y PagoQRWS).'),
            ('li', 'Formato de datos: las peticiones y respuestas se estructuran en XML; la imagen del QR viaja como texto base64.'),
            ('li', 'Autenticación: salvo iniciarSesion, toda operación envía el token en el elemento <token> de la cabecera SOAP; un manejador SOAP (SOAPHandler) lo valida y obtiene el rol antes de que la petición llegue al servicio.'),
            ('li', 'Errores: se devuelven como SOAP Fault cuyo detalle ErrorServicio contiene codigo y mensaje (sección de códigos de respuesta).'),
        ]
        devuelto = lambda c: 'Respuesta' if c == 'OK-000' else 'SOAP Fault'
    else:
        tabla_ops = ('tabla', 'Recursos de la API REST',
                     [['Método', 'Ruta (/api)', 'Parámetros', 'RF']] + [[o[4], o[5], o[6], o[0]] for o in OPERACIONES])
        comunicacion = [
            ('li', 'Intercambio de datos: los clientes consumen la API REST publicada bajo /api con los métodos HTTP GET, POST y PUT.'),
            ('li', 'Formato de datos: las peticiones y respuestas se estructuran en JSON (application/json); la imagen del QR viaja como texto base64.'),
            ('li', 'Autenticación: salvo /autenticacion/login, toda petición envía el token en la cabecera Authorization: Bearer; un filtro del servidor lo valida y obtiene el rol.'),
            ('li', 'Errores: se devuelven en JSON {estado, codigo, mensaje} con el estado HTTP correspondiente: 401 (AUTH), 403 (AUTH-005), 404 (recurso inexistente), 503 (servicio externo), 500 (SYS) y 400 (resto).'),
        ]
        devuelto = lambda c: 'HTTP ' + [x[2] for x in CODIGOS if x[0] == c][0]

    B = []
    B += [('h1', 'Introducción'),
          ('p', 'Este documento de Especificación de Requerimientos de Software (ERS) sigue la norma IEEE 830 y forma parte de la documentación previa al desarrollo de la segunda versión del sistema “EurekaBank” (%s). Detalla la arquitectura, las interfaces y los comportamientos funcionales de una solución bancaria basada en %s, con la base de datos MySQL 8.4 alojada en AWS RDS, que integra servicios externos y es consumida por cuatro clientes: consola, escritorio Java Swing, web y móvil Android.' % (proy, tec)),
          ('h1', 'Propósito'),
          ('p', 'El propósito del presente documento es listar, definir y detallar los requerimientos de la plataforma en la nube, los requerimientos funcionales y los no funcionales del sistema “EurekaBank”, de manera que sirva como referencia única para el diseño, la implementación y las pruebas del servidor, de la base de datos y de los cuatro clientes.'),
          ('p', 'Está dirigido a los integrantes del equipo de desarrollo y al docente tutor. Es la segunda versión del documento: parte del ERS de la versión con base de datos local y establece el escenario para la fase de diseño (casos de uso detallados, diagramas UML y modelo de datos).'),
          ('h1', 'Alcance'),
          ('p', 'El sistema “EurekaBank” automatiza la atención bancaria en ventanilla y en línea. Sus requisitos se organizan en tres grupos, en este orden:'),
          ('li', 'Plataforma de base de datos en la nube (RC-01 a RC-06): acceso a la cuenta AWS, encendido y apagado de la RDS y de la EC2 puente, túnel SSM, carga y verificación de la base y configuración de la conexión del servidor.'),
          ('li', 'Funciones anteriores (RF-01 a RF-07): inicio y cierre de sesión, consulta de cuentas y movimientos, depósitos, retiros y transferencias.'),
          ('li', 'Funciones nuevas con APIs externas y mashup (RF-08 a RF-19): cuentas del cliente, conversión de monedas (Frankfurter), agencias y rutas (OpenStreetMap y OSRM) y pagos con código QR (ZXing).'),
          ('p', 'Fuera del alcance. El sistema trabaja con las cuentas, clientes, empleados, comercios y agencias registrados mediante los scripts. No forman parte de esta versión: la apertura y cancelación de cuentas, el registro de clientes, el mantenimiento de agencias desde una pantalla, el cálculo de intereses, el ITF, los cargos por movimiento y el despliegue del servidor de aplicaciones en la nube (por ahora el servidor corre en los equipos del grupo y solo la base de datos está en AWS).'),
          ('p', 'Con este enfoque, la lógica bancaria y la integración con los servicios externos residen en un único servidor; los cuatro clientes la consumen de la misma forma.'),
          ('h1', 'Definiciones, Acrónimos y Abreviaturas'),
          ('h2', 'Definiciones'),
          ('tabla', 'Definiciones', [
              ['TÉRMINO', 'DEFINICIÓN'],
              ['Arquitectura Orientada a Servicios (SOA)', 'Estilo arquitectónico en el que los componentes de software se exponen como servicios reutilizables que se comunican mediante protocolos estándar.'],
              ['SOAP' if soap else 'REST', 'Protocolo de mensajería basado en XML con el que los clientes y el servidor intercambian peticiones y respuestas.' if soap else 'Estilo arquitectónico que expone recursos identificados por URL y manipulados con los métodos de HTTP.'],
              ['JAX-WS / WSDL' if soap else 'Jakarta REST / JSON', 'API de Java para publicar servicios SOAP y documento XML que describe su contrato.' if soap else 'API de Java para publicar recursos REST y formato de texto en que viajan los datos.'],
              ['Computación en la nube', 'Uso de recursos de cómputo y almacenamiento de un proveedor (AWS) a través de internet, bajo demanda.'],
              ['Amazon RDS', 'Servicio administrado de bases de datos relacionales de AWS; aloja la instancia MySQL grupo03-mysql.'],
              ['Amazon EC2 puente', 'Máquina virtual grupo03-puente-bdd que solo sirve de paso hacia la RDS privada.'],
              ['Túnel SSM', 'Conexión cifrada de AWS Systems Manager (Session Manager) que publica la RDS privada en un puerto local del equipo (127.0.0.1:3307).'],
              ['Mashup', 'Aplicación que combina datos propios con datos de servicios externos; aquí el servidor combina la base de EurekaBank con Frankfurter, OSRM y ZXing.'],
              ['API externa', 'Servicio de un tercero consumido por HTTP: Frankfurter (tipos de cambio) y OSRM (rutas).'],
              ['Código QR de cobro', 'Imagen que contiene el texto EUREKABANK|PAY|<token UUID> y que identifica el comercio que cobra.'],
              ['Idempotencia', 'Propiedad por la cual repetir la misma petición (misma clave) produce el mismo resultado sin efectos adicionales.'],
              ['Cajero / Cliente', 'Actores del sistema: el empleado de ventanilla y el titular de las cuentas que usa la banca en línea.'],
              ['Token y rol', 'Cadena emitida al iniciar sesión que identifica al usuario y su rol (CAJERO o CLIENTE) durante 30 minutos.'],
              ['Transacción ACID', 'Conjunto de operaciones que se confirman todas juntas (commit) o se revierten todas (rollback).'],
              ['MVC', 'Patrón Modelo-Vista-Controlador que separa los datos, la presentación y la lógica de control de una aplicación.'],
          ]),
          ('h2', 'Acrónimos y abreviaturas'),
          ('tabla', 'Acrónimos y abreviaturas', [
              ['Acrónimo/ Abreviatura', 'Significado'],
              ['SOA', 'Arquitectura Orientada a Servicios (Service-Oriented Architecture).'],
              ['SOAP' if soap else 'REST', 'Simple Object Access Protocol.' if soap else 'Representational State Transfer.'],
              ['WSDL' if soap else 'JSON', 'Web Services Description Language.' if soap else 'JavaScript Object Notation.'],
              ['HTTP', 'Protocolo de Transferencia de Hipertexto.'],
              ['AWS', 'Amazon Web Services.'],
              ['RDS', 'Amazon Relational Database Service.'],
              ['EC2', 'Amazon Elastic Compute Cloud.'],
              ['SSM', 'AWS Systems Manager.'],
              ['IAM', 'AWS Identity and Access Management.'],
              ['API', 'Interfaz de Programación de Aplicaciones.'],
              ['OSRM', 'Open Source Routing Machine.'],
              ['OSM', 'OpenStreetMap.'],
              ['QR', 'Código de respuesta rápida (Quick Response).'],
              ['ISO 4217', 'Norma de códigos de tres letras de las monedas (USD, PEN, EUR…).'],
              ['JDBC / DAO', 'Java Database Connectivity / Objeto de Acceso a Datos.'],
              ['ACID', 'Atomicidad, Consistencia, Aislamiento y Durabilidad.'],
              ['MVC', 'Modelo-Vista-Controlador.'],
              ['ERS / ECUD', 'Especificación de Requisitos de Software / Especificación de Casos de Uso Detallada.'],
              ['RC / RF / RNF / RN', 'Requisito de la plataforma en la nube / Funcional / No Funcional / Regla de Negocio.'],
          ]),
          ('h1', 'Referencias'),
          ('tabla', 'Referencias', [
              ['Referencia', 'Titulo', 'Ruta', 'Fecha', 'Autor'],
              ['1.', 'Standard IEEE 830', 'De la plantilla de formato del documento © & Coloriuris http://www.qualitatis.org', '1998', 'IEEE'],
              ['2.', 'ERS EurekaBank %s Java con BDD local' % TEC, 'ERS_EUREKA_%s_JAVA_BDDLOCAL_GR03.docx' % TEC, '2026', 'Grupo 03 – NRC 36884'],
              ['3.', 'Taller 2.3 Mashup EurekaBank Java + MySQL', 'PARCIAL2/Taller2_3/docs', '30/11/2026', 'Grupo 03 – NRC 36884'],
              ['4.', 'Plan de trabajo EurekaBank Java con BDD en la nube', 'PARCIAL2/README_EUREKABANK_JAVA_BDDNUBE.md', '06/12/2026', 'Grupo 03 – NRC 36884'],
              ['5.', 'Guía de bases de datos en la nube (AWS)', 'PARCIAL2/BDD_NUBE_AWS/GUIA.md', '16/11/2026', 'Grupo 03 – NRC 36884'],
              ['6.', 'Manual técnico BDD MySQL en la nube AWS', 'MANUAL_TECNICO_BDD_MYSQL_NUBE_AWS_GR05.docx', '2026', 'Grupo 05'],
              ['7.', 'Amazon RDS for MySQL User Guide', 'https://docs.aws.amazon.com/AmazonRDS/', '2026', 'Amazon Web Services'],
              ['8.', 'Frankfurter API', 'https://frankfurter.dev/', '2026', 'Frankfurter'],
              ['9.', 'OSRM API Documentation', 'https://project-osrm.org/docs/v5.24.0/api/', '2026', 'Project OSRM'],
              ['10.', 'Jakarta EE 11 Platform', 'https://jakarta.ee/specifications/platform/11/', '2025', 'Eclipse Foundation'],
          ]),
          ('h1', 'Visión General del Documento'),
          ('p', 'Este documento consta de tres módulos. El primero contiene la introducción y una visión general de la ERS. El segundo describe el sistema: su perspectiva, funciones, entorno, usuarios, restricciones y dependencias. El tercero define, en el orden plataforma en la nube, funciones anteriores y funciones nuevas, los requisitos, las reglas de negocio, los códigos de respuesta y los requisitos no funcionales.'),
          ('h1', 'Descripción General'),
          ('p', 'El sistema ejecuta de forma centralizada las operaciones de EurekaBank bajo una arquitectura orientada a servicios (SOA), con %s publicados en Payara Server 7, persistencia en MySQL 8.4 sobre AWS RDS e integración, desde el servidor, con los servicios externos Frankfurter y OSRM.' % tec),
          ('h2', 'Perspectiva del Producto'),
          ('p', 'El sistema actúa como proveedor central en una arquitectura distribuida. El servidor (%s) se organiza en capas: la fachada %s, la capa de servicio con las reglas de negocio y la orquestación de servicios externos, la capa de integración (clientes de Frankfurter y OSRM y generador de QR) y la capa de acceso a datos (DAO) que se comunica por JDBC con la RDS a través del túnel SSM. El núcleo (servicios, datos, seguridad e integración) es el mismo en los servidores SOAP y REST del grupo; solo cambia la fachada. Los cuatro clientes consumen los mismos servicios y aplican internamente el patrón MVC.' % (art, tecc)),
          ('figura', 'Diagrama de arquitectura del sistema', 'arquitectura con AWS RDS privada, EC2 puente, túnel SSM, Payara, APIs externas y los 4 clientes (05_ARQUITECTURA)'),
          ('h2', 'Funciones del Producto (software)'),
          ('p', 'Las funciones del sistema se agrupan en el orden acordado:'),
          ('li', 'Plataforma en la nube: iniciar sesión en AWS, consultar el estado de la infraestructura, encender y apagar la base de datos, abrir el túnel SSM, cargar y verificar la base y configurar la conexión del servidor.'),
          ('li', 'Funciones anteriores: autenticar al cajero o al cliente y emitir un token con el rol, validar el token en cada petición, cerrar sesión, consultar cuentas y movimientos y registrar depósitos, retiros y transferencias de forma transaccional.'),
          ('li', 'Funciones nuevas: listar las cuentas del cliente, convertir importes y saldos con Frankfurter, listar agencias y calcular rutas con OSRM, administrar comercios y códigos QR, validar y pagar un QR, y consultar comprobantes, historial de pagos y cobros.'),
          ('li', 'Transversal: validar en el servidor todas las reglas de negocio y responder siempre de forma estructurada.'),
          ('figura', 'Diagrama de casos de uso general del sistema', 'CU general con el actor abstracto Usuario, que especializan Cajero, Cliente y las cuatro aplicaciones cliente (01_CASOS_USO)'),
          ('h2', 'Condiciones del Entorno'),
          ('p', 'La base de datos está en AWS (región us-east-2, Ohio) y es privada: no tiene IP pública. El servidor de aplicaciones corre en el equipo de cada integrante y llega a la base por un túnel SSM que publica la RDS en 127.0.0.1:3307. Toda la infraestructura pertenece a una sola cuenta AWS; los integrantes acceden con la invitación al proyecto y aws login. Se definen los siguientes ambientes:'),
          ('tabla', 'Ambientes de ejecución', [
              ['Ambiente', 'Base de datos', 'Configuración', 'Uso'],
              ['Desarrollo', 'MySQL local (opcional) o la RDS por el túnel.', 'db.properties apunta a 127.0.0.1:3306 (local) o 127.0.0.1:3307 (RDS).', 'Construcción y pruebas unitarias de cada integrante.'],
              ['Integración y pruebas', 'AWS RDS grupo03-mysql, base eurekabank.', 'Túnel abierto con aws-bdd.ps1 tunel mysql; db.properties en 3307 con el usuario eureka.', 'Pruebas con los cuatro clientes y evidencias.'],
              ['Presentación', 'AWS RDS grupo03-mysql.', 'Igual que integración; datos reiniciados con los scripts si hace falta, avisando al grupo.', 'Demostración con los cuatro clientes conectados.'],
          ]),
          ('h2', 'Características de los Usuarios'),
          ('p', 'El sistema cuenta con tres tipos de usuario: el administrador de la plataforma, que opera la infraestructura en la nube, y los dos usuarios finales, cajero y cliente.'),
          ('ficha', 'Usuario administrador de la plataforma', [['Tipo de usuario', 'Administrador de la plataforma'], ['Formación', 'Integrante del equipo con acceso al proyecto AWS del grupo.'], ['Habilidades', 'PowerShell, AWS CLI, DBeaver y nociones de redes.'], ['Actividades', 'Encender, apagar y verificar la infraestructura, abrir el túnel, cargar la base y configurar el servidor.']]),
          ('ficha', 'Usuario cajero', [['Tipo de usuario', 'Empleado (cajero)'], ['Formación', 'Procedimientos de atención en ventanilla.'], ['Habilidades', 'Manejo básico de interfaces gráficas y de consola.'], ['Actividades', 'Consultar cuentas y movimientos, registrar depósitos, retiros y transferencias, convertir monedas, consultar agencias y administrar comercios y QR.']]),
          ('ficha', 'Usuario cliente', [['Tipo de usuario', 'Cliente (banca en línea)'], ['Formación', 'No requerida.'], ['Habilidades', 'Uso de aplicaciones web o móviles; cámara del celular para leer el QR.'], ['Actividades', 'Consultar sus cuentas y movimientos, transferir, convertir saldos, ubicar agencias, pagar con QR y revisar comprobantes, historial y cobros.']]),
          ('h2', 'Interfaces Externas'),
          ('p', 'Las interfaces externas son: la base de datos MySQL 8.4 en AWS RDS, a la que solo accede el servidor por JDBC (15 tablas: las 10 del esquema base —usuario, empleado, asignado, sucursal, logsession, cliente, moneda, cuenta, tipomovimiento y movimiento— más usuario_cliente, establecimientos, codigos_qr, pagos y agencias); la API Frankfurter (tipos de cambio); el servicio OSRM (rutas); y las teselas de OpenStreetMap, que solo usan los clientes con mapa. Los clientes nunca acceden a la base de datos ni a Frankfurter u OSRM.'),
          ('figura', 'Modelo entidad-relación de la base de datos', 'MER físico de 15 tablas (02. MER)'),
          ('h2', 'Restricciones'),
          ('li', 'La base de datos es MySQL 8.4 en AWS RDS (grupo03-mysql), en la región us-east-2, privada y accesible solo por el túnel SSM; su zona horaria es America/Bogota (UTC-5, misma hora de Ecuador) mediante el parameter group grupo03-mysql84.'),
          ('li', 'Se usa una sola cuenta AWS para todo el grupo; no se crean recursos nuevos sin acuerdo y se apaga la infraestructura al terminar (apagado automático a las 23:00).'),
          ('li', 'El backend se programa en Java 21 con %s sobre Jakarta EE 11 y Payara Server 7.' % tec),
          ('li', 'Los servicios externos son gratuitos y sin clave (Frankfurter, servidor público de OSRM y teselas de OSM); se deben respetar sus límites de uso.'),
          ('li', 'Las cuentas, clientes, empleados, comercios y agencias se cargan con los scripts SQL; el sistema solo modifica saldos y contadores e inserta movimientos, sesiones, códigos QR y pagos.'),
          ('li', 'Los diagramas se elaboran con PowerDesigner y los clientes con las tecnologías indicadas: consola en Java, escritorio en Java Swing, web con Servlets y JSP, y móvil en Android con Java (modelo, controlador y servicio) y Kotlin con Jetpack Compose (vista).'),
          ('h2', 'Suposiciones y Dependencias'),
          ('p', 'Se depende de la disponibilidad de AWS (RDS, EC2 y Systems Manager), de la AWS CLI v2 con el Session Manager plugin en cada equipo y de una conexión a internet estable.'),
          ('p', 'Se depende de los servicios externos Frankfurter y OSRM; si no responden, el sistema degrada su funcionamiento (tasa anterior con aviso, agencias sin ruta) sin afectar a las operaciones bancarias.'),
          ('p', 'Se depende del controlador JDBC mysql-connector-j, de HikariCP, de jbcrypt, de ZXing y de %s.' % ('la implementación Metro de Jakarta XML Web Services' if soap else 'la implementación de Jakarta REST incluida en Payara')),
          ('p', 'Si el cliente necesita cambiar algún requisito, se realiza con 7 días laborales de anticipación; el requisito afectado cambia tanto en el desarrollo como en el documento.'),
          ]

    B += [('h1', 'Especificación de Requerimientos'),
          ('h2', 'Requisitos comunes de las interfaces'),
          ('h3', 'Interfaces de usuario'),
          ('p', 'Los clientes gráficos (escritorio Java Swing, web y móvil Android) aplican la identidad visual “Azul” del grupo: azul de marca #2F6FEB, botones de acción #1D56CC, acento cian #12A9C9, textos en tonos slate y tipografía Plus Jakarta Sans. Las pantallas son las mismas en los tres: inicio de sesión con selector Cajero/Cliente, menú según el rol, consultas, transacciones, conversión, agencias con mapa y ruta, administración de QR y pago QR con comprobante. El cliente de consola presenta menús numéricos y muestra las agencias y rutas en forma de tabla.'),
          ('h3', 'Interfaces de hardware'),
          ('tablacopia', 'Requisitos de interfaces de hardware', 'hardware'),
          ('li', 'Cámara del dispositivo móvil (y opcionalmente del equipo de escritorio) para leer los códigos QR; GPS del celular para el origen de las rutas.'),
          ('h3', 'Interfaces de software'),
          ('tabla', 'Interfaces de software', [
              ['Componente', 'Detalles', 'Definición', 'Propósito'],
              ['Sistema operativo', 'Windows 11 / Android 7 (API 24) o superior', 'Sistemas operativos de los equipos y celulares.', 'Ejecutar el servidor, los clientes y el túnel.'],
              ['Lenguaje y plataforma', 'Java SE 21 (LTS), Jakarta EE 11, Maven', 'Lenguaje y APIs empresariales de Java.', 'Construir el servidor y los clientes Java.'],
              ['Servidor de aplicaciones', 'Payara Server 7 Community', 'Servidor compatible con Jakarta EE.', 'Alojar el servidor y el cliente web.'],
              ['Base de datos', 'Amazon RDS for MySQL 8.4 (grupo03-mysql, us-east-2)', 'Gestor relacional administrado en la nube.', 'Almacenar cuentas, movimientos, pagos y agencias (InnoDB).'],
              ['Acceso a la nube', 'AWS CLI v2, Session Manager plugin, aws-bdd.ps1', 'Herramientas de línea de comandos de AWS.', 'Encender, apagar y abrir el túnel SSM.'],
              ['Cliente de base de datos', 'DBeaver Community', 'Herramienta gráfica para bases de datos.', 'Cargar y verificar los scripts en la RDS.'],
              ['Tipos de cambio', 'Frankfurter API (HTTPS, JSON, sin clave)', 'Servicio público de tasas de referencia del BCE.', 'Convertir monedas (RF-09, RF-10).'],
              ['Rutas', 'OSRM (HTTPS, JSON)', 'Motor de rutas sobre datos de OpenStreetMap.', 'Calcular rutas y alternativas (RF-12).'],
              ['Mapas', 'Teselas de OpenStreetMap; Leaflet, osmdroid y JXMapViewer2', 'Mapas libres y librerías que los dibujan.', 'Mostrar agencias y rutas en web, móvil y escritorio.'],
              ['Códigos QR', 'ZXing (servidor y escritorio), html5-qrcode (web)', 'Librerías para generar y leer QR.', 'Generar (RF-14) y leer (RF-15) los códigos QR.'],
              ['Diseño de diagramas UML', 'SAP PowerDesigner 16.5', 'Herramienta de modelado.', 'Elaborar los diagramas UML y el MER.'],
          ]),
          ('h3', 'Interfaces de comunicación'),
          ('p', 'Los clientes se comunican con el servidor por HTTP. El servidor se comunica con la RDS por JDBC a través del túnel SSM (127.0.0.1:3307 → EC2 → RDS:3306, cifrado) y con Frankfurter y OSRM por HTTPS.'),
          ] + comunicacion + [
          ('p', 'El servidor publica las siguientes operaciones (el contrato completo está en el plan de trabajo del grupo):'),
          tabla_ops,
          ]

    # ---- Requisitos -------------------------------------------------------------------------
    B += [('h2', 'Requisitos Funcionales'),
          ('h3', 'Objetivo General'),
          ('p', 'El sistema “EurekaBank” permite el procesamiento centralizado y seguro de las operaciones bancarias de ventanilla y de banca en línea sobre una base de datos en la nube, integrando servicios externos y garantizando la integridad de los saldos.'),
          ('h3', 'Objetivos Específicos'),
          ('p', 'A continuación, se muestran los objetivos específicos en los que se sustenta el proyecto, en el orden de los grupos de requisitos.'),
          ('ficha', 'Operar la base de datos en la nube', [['OBJ-001', 'Operar la base de datos en la nube'], ['Descripción', 'Disponer de la base eurekabank en AWS RDS de forma segura y bajo demanda, con un procedimiento repetible para encenderla, conectarse, cargarla y apagarla.'], ['Importancia', 'Alta'], ['Comentarios', 'Requisitos RC-01 a RC-06.']]),
          ('ficha', 'Autenticar y controlar el acceso por rol', [['OBJ-002', 'Autenticar y controlar el acceso por rol'], ['Descripción', 'Validar las credenciales del cajero o del cliente, emitir un token con el rol y exigirlo en cada operación.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-01, RF-02 y la regla de roles en todas las operaciones.']]),
          ('ficha', 'Consultar y registrar las operaciones bancarias', [['OBJ-003', 'Consultar y registrar las operaciones bancarias'], ['Descripción', 'Consultar cuentas y movimientos y registrar depósitos, retiros y transferencias de forma transaccional.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-03 a RF-08.']]),
          ('ficha', 'Integrar servicios externos (mashup)', [['OBJ-004', 'Integrar servicios externos (mashup)'], ['Descripción', 'Combinar en el servidor los datos de la base con Frankfurter y OSRM, con caché y degradación controlada ante fallos.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-09 a RF-12.']]),
          ('ficha', 'Cobrar y pagar con código QR', [['OBJ-005', 'Cobrar y pagar con código QR'], ['Descripción', 'Generar códigos QR de cobro y procesar los pagos de forma ACID e idempotente, con comprobante y trazabilidad.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-13 a RF-19.']]),
          ('ficha', 'Garantizar respuestas estructuradas', [['OBJ-006', 'Garantizar respuestas estructuradas y control de errores'], ['Descripción', 'Devolver siempre estado, código, mensaje y datos, incluso ante fallos de la base o de los servicios externos.'], ['Importancia', 'Alta'], ['Comentarios', 'Ningún cliente recibe una excepción sin tratar.']]),
          ('h3', 'Actores'),
          ('ficha', 'Actor Administrador de la plataforma', [['ACT-001', 'Administrador de la plataforma'], ['Descripción', 'Integrante del grupo con acceso al proyecto AWS que opera la infraestructura de la base de datos.'], ['Comentarios', 'Participa en RC-01 a RC-06 mediante aws-bdd.ps1, DBeaver y la configuración del servidor.']]),
          ('ficha', 'Actor Usuario', [['ACT-002', 'Usuario (actor abstracto)'], ['Descripción', 'Generalización del Cajero y del Cliente: reúne los casos de uso que los dos roles realizan igual. No inicia sesión por sí mismo; siempre actúa como Cajero o como Cliente.'], ['Comentarios', 'RF-01 a RF-04, RF-07, RF-09, RF-11, RF-12 y RF-19. Cajero y Cliente lo especializan y heredan esos casos de uso.']]),
          ('ficha', 'Actor Cajero', [['ACT-003', 'Cajero (empleado de ventanilla)'], ['Descripción', 'Empleado con usuario ACTIVO en la tabla usuario (clave SHA-256). Opera sobre cualquier cuenta.'], ['Comentarios', 'RF-01 a RF-07, RF-09, RF-11 a RF-14 y RF-19.']]),
          ('ficha', 'Actor Cliente', [['ACT-004', 'Cliente (banca en línea)'], ['Descripción', 'Titular con usuario ACTIVO en la tabla usuario_cliente (clave BCrypt). Opera solo sobre sus cuentas.'], ['Comentarios', 'RF-01 a RF-04, RF-07 a RF-12 y RF-15 a RF-19.']]),
          ('ficha', 'Actores aplicaciones cliente', [['ACT-005 a ACT-008', 'Cliente Consola, Escritorio, Web y Móvil Android'], ['Descripción', 'Aplicaciones por las que el cajero y el cliente usan el sistema: consola Java, escritorio Java Swing, web con Servlets y JSP, y Android con Java (modelo, controlador y servicio) y Kotlin con Jetpack Compose (vista).'], ['Comentarios', 'Especializan al actor abstracto Usuario: el cajero y el cliente pueden operar desde cualquiera de ellas. Consumen el mismo contrato %s; nunca acceden a la base ni a las APIs de datos.' % tecc]]),
          ('ficha', 'Actores sistemas externos', [['ACT-009 a ACT-011', 'Frankfurter, OSRM y AWS'], ['Descripción', 'Sistemas externos con los que interactúa el sistema: la API de tipos de cambio, el motor de rutas y la plataforma AWS (RDS, EC2 y Systems Manager).'], ['Comentarios', 'Frankfurter y OSRM los invoca solo el servidor; AWS lo opera el administrador.']]),
          ('h3', 'Lista de requisitos'),
          ('p', 'Los requisitos se presentan en tres grupos, en el orden acordado.'),
          ('tabla', 'Lista de requisitos de la plataforma en la nube', lista([[c, r, n, 'Administrador de la plataforma'] for c, n, r in RC])),
          ('tabla', 'Lista de requisitos funcionales anteriores', lista([[c, r, n, a] for c, n, r, a in RF_ANT])),
          ('tabla', 'Lista de requisitos funcionales nuevos (APIs y mashup)', lista([[c, r, n, a] for c, n, r, a in RF_NUE])),
          ]

    B += [('h3', 'Requisitos de la plataforma en la nube'),
          ('p', 'Estos requisitos se cumplen con el script PARCIAL2/BDD_NUBE_AWS/aws-bdd.ps1, DBeaver y la configuración del servidor. Deben estar satisfechos antes de ejecutar cualquier requisito funcional.'),
          ('ficha', 'Iniciar sesión en AWS', ficha('RQC-001', 'Iniciar sesión en AWS', 'Comando: .\\aws-bdd.ps1 login (aws login). El administrador se autentica en el navegador con su cuenta del proyecto AWS del grupo; la AWS CLI queda con credenciales temporales para la región us-east-2.\nSalida: sesión de la CLI válida.', 'OBJ-001', 'Sin credenciales válidas, los demás comandos fallan con un error de autenticación. No se usan claves de acceso permanentes.')),
          ('ficha', 'Consultar estado de la infraestructura', ficha('RQC-002', 'Consultar estado de la infraestructura', 'Comando: .\\aws-bdd.ps1 estado. El sistema consulta a AWS el estado de la EC2 grupo03-puente-bdd y de la RDS grupo03-mysql.\nSalida: estado de cada recurso (available/running, stopped, starting, stopping).', 'OBJ-001', 'Se ejecuta antes de encender para no duplicar el trabajo de otro integrante.')),
          ('ficha', 'Encender y apagar la base de datos', ficha('RQC-003', 'Encender y apagar la base de datos', 'Comandos: .\\aws-bdd.ps1 encender mysql / apagar mysql. Al encender, el sistema arranca la EC2 y la RDS y espera a que estén disponibles (5 a 15 minutos). Al apagar, detiene la RDS y la EC2 si no queda otra base encendida. Además, EventBridge Scheduler (grupo grupo03-apagado-nocturno) apaga la RDS a las 23:00 y la EC2 a las 23:05, hora de Ecuador.\nSalida: recursos disponibles o detenidos.', 'OBJ-001', 'Una RDS detenida se vuelve a encender sola a los 7 días; el apagado nocturno lo corrige. El rol del apagado solo puede detener recursos.')),
          ('ficha', 'Abrir el túnel SSM', ficha('RQC-004', 'Abrir el túnel SSM', 'Comando: .\\aws-bdd.ps1 tunel mysql. El sistema abre una sesión de Systems Manager hacia la EC2 con reenvío de puerto al endpoint privado de la RDS y la publica en 127.0.0.1:3307.\nSalida: “Waiting for connections…”; la ventana debe quedar abierta mientras se trabaja.', 'OBJ-001', 'La RDS no tiene IP pública; su grupo de seguridad solo acepta a la EC2. Si el túnel se cierra, el servidor responde SYS-001.')),
          ('ficha', 'Cargar y verificar la base de datos', ficha('RQC-005', 'Cargar y verificar la base de datos', 'En DBeaver (conexión AWS MySQL, usuario admin), ejecutar en orden: 01_crea_bd, 02_carga_datos, 03_usuario_app, 05_usuarios_cliente, 06_pagos_qr y 07_agencias; luego 04_consultas para verificar.\nSalida: 15 tablas cargadas, conteos esperados y cuadre de saldos correcto (ok_saldo = 1 y ok_contador = 1).', 'OBJ-001', 'El script 01 borra la base de todo el grupo: solo se ejecuta avisando antes. Los scripts 05 a 07 son idempotentes. La base ya está cargada desde el 30/11/2026.')),
          ('ficha', 'Configurar la conexión del servidor', ficha('RQC-006', 'Configurar la conexión del servidor', 'El servidor lee db.url, db.usuario y db.clave de db.properties (copiado de db.properties.example) y crea un pool de conexiones HikariCP hacia jdbc:mysql://127.0.0.1:3307/eurekabank con el usuario eureka. La prueba PruebaConexion verifica la conexión, la versión 8.4 y la hora America/Bogota.\nSalida: conexión verificada.', 'OBJ-001', 'db.properties no se sube al repositorio. El usuario eureka solo tiene SELECT, INSERT y UPDATE. Los clientes no tienen configuración de base de datos.')),
          ]

    B += [('h3', 'Requisitos funcionales anteriores'),
          ('p', 'Se conservan los requisitos de la primera versión, adaptados a los dos actores.'),
          ('ficha', 'Iniciar sesión', ficha('RQF-001', 'Iniciar sesión', ent('RF-01', 'tipo (CAJERO o CLIENTE), usuario, clave y equipo') + '\nCajero: busca el usuario en la tabla usuario, compara el hash SHA-256 y verifica el estado ACTIVO; registra el ingreso en logsession. Cliente: busca en usuario_cliente, verifica la clave BCrypt y el estado, controla los intentos fallidos y actualiza ultimo_acceso.\nSalida: token, expiración, rol y datos del usuario (empleado y sucursal, o cliente).', 'OBJ-002', 'Errores: AUTH-001, AUTH-002, AUTH-004 (solo cliente), DATA-001, SYS-001. AUTH-001 no indica si falló el usuario o la contraseña.')),
          ('ficha', 'Cerrar sesión', ficha('RQF-002', 'Cerrar sesión', ent('RF-02', 'ninguna') + '\nEl sistema invalida el token; para el cajero registra la salida en logsession.\nSalida: confirmación de cierre.', 'OBJ-002', 'Error: AUTH-003 si el token ya no es válido; el cliente igualmente vuelve al inicio de sesión.')),
          ('ficha', 'Consultar cuenta', ficha('RQF-003', 'Consultar cuenta', ent('RF-03', 'código de cuenta (8 dígitos)') + '\nEl sistema valida el token y la cuenta; si el usuario es cliente, verifica que la cuenta le pertenezca.\nSalida: código, titular, moneda, saldo, estado, sucursal y fecha de creación.', 'OBJ-003', 'Errores: AUTH-003, DATA-001, CTA-001 (inexistente o ajena), SYS-001.')),
          ('ficha', 'Consultar movimientos', ficha('RQF-004', 'Consultar movimientos', ent('RF-04', 'código de cuenta') + '\nIgual control de propiedad que RF-03; obtiene los movimientos del más reciente al más antiguo.\nSalida: número, fecha, tipo, acción (INGRESO/SALIDA), importe y cuenta de referencia, incluidos los pagos y cobros QR (011 y 012).', 'OBJ-003', 'Una cuenta sin movimientos devuelve OK-000 con lista vacía. Errores: AUTH-003, DATA-001, CTA-001, SYS-001.')),
          ('ficha', 'Registrar depósito', ficha('RQF-005', 'Registrar depósito', ent('RF-05', 'cuenta e importe') + '\nSolo cajero. En una transacción bloquea la fila de la cuenta, suma el importe, incrementa el contador y registra el movimiento 003 con el empleado autenticado.\nSalida: nuevo saldo y número de movimiento.', 'OBJ-003', 'Reglas: RN-01, RN-02, RN-06, RN-07, RN-08. Errores: AUTH-003, AUTH-005, CTA-001, CTA-002, MOV-001, SYS-001.')),
          ('ficha', 'Registrar retiro', ficha('RQF-006', 'Registrar retiro', ent('RF-06', 'cuenta e importe') + '\nSolo cajero. En una transacción bloquea la cuenta, verifica el saldo, resta el importe, incrementa el contador y registra el movimiento 004.\nSalida: nuevo saldo y número de movimiento.', 'OBJ-003', 'Reglas: RN-01 a RN-03, RN-06 a RN-08. Errores: AUTH-003, AUTH-005, CTA-001, CTA-002, MOV-001, MOV-002, SYS-001.')),
          ('ficha', 'Registrar transferencia', ficha('RQF-007', 'Registrar transferencia', ent('RF-07', 'cuentaOrigen, cuentaDestino e importe') + '\nEl cliente solo puede usar una cuenta propia como origen. En una sola transacción bloquea las dos cuentas en orden de código, mueve el importe y registra los movimientos 009 (salida) y 008 (ingreso), con el empleado autenticado o el 9999 (internet) si opera un cliente.\nSalida: nuevo saldo de la cuenta de origen y números de movimiento.', 'OBJ-003', 'Reglas: RN-01 a RN-07, RN-09. Errores: AUTH-003, CTA-001, CTA-002, MOV-001 a MOV-004, SYS-001.')),
          ]

    B += [('h3', 'Requisitos funcionales nuevos: APIs externas y mashup'),
          ('p', 'Estos requisitos incorporan las funciones del Taller 2.3. Frankfurter y OSRM los consulta el servidor, que entrega a los clientes datos ya combinados con los de la base.'),
          ('ficha', 'Consultar mis cuentas', ficha('RQF-008', 'Consultar mis cuentas', ent('RF-08', 'ninguna') + '\nSolo cliente. Lista todas sus cuentas (también las canceladas) con moneda, estado y saldo, y el total por moneda de las cuentas activas.\nSalida: lista de cuentas y totales.', 'OBJ-003', 'Errores: AUTH-003, AUTH-005, SYS-001.')),
          ('ficha', 'Convertir moneda', ficha('RQF-009', 'Convertir moneda', ent('RF-09', 'importe, moneda de origen y moneda de destino (ISO 4217)') + '\nEl servidor obtiene la tasa de Frankfurter (o de su caché de 30 minutos) y calcula importe × tasa.\nSalida: importe convertido (2 decimales), tasa (4 decimales), fecha de referencia, proveedor y, si se usó una tasa anterior, un aviso con su fecha.', 'OBJ-004', 'Reglas: RN-11, RN-12. Errores: AUTH-003, DATA-001, MOV-001, CNV-001, EXT-001. Es informativa: no modifica saldos.')),
          ('ficha', 'Convertir saldos', ficha('RQF-010', 'Convertir saldos', ent('RF-10', 'moneda de destino') + '\nSolo cliente. Para cada cuenta propia muestra el saldo de la base y su equivalente en la moneda elegida, con la tasa y su fecha.\nSalida: lista de saldos convertidos.', 'OBJ-004', 'Si Frankfurter no responde y no hay tasa previa, los saldos se devuelven sin convertir con el aviso EXT-001. Errores: AUTH-003, AUTH-005, CNV-001.')),
          ('ficha', 'Consultar agencias', ficha('RQF-011', 'Consultar agencias', ent('RF-11', 'ninguna') + '\nEl sistema lista las agencias ACTIVAS con coordenadas válidas.\nSalida: código, nombre, dirección, ciudad, teléfono, horario, servicios, latitud y longitud.', 'OBJ-004', 'Regla: RN-13. Las agencias con coordenadas inválidas se excluyen y se registran en el log. Errores: AUTH-003, SYS-001.')),
          ('ficha', 'Calcular ruta a una agencia', ficha('RQF-012', 'Calcular ruta a una agencia', ent('RF-12', 'código de agencia, latitud y longitud de origen') + '\nEl servidor consulta OSRM con alternativas y combina el resultado con los datos de la agencia.\nSalida: alternativas con distancia (km), duración (min), geometría y pasos, marcando la más rápida y la más corta.', 'OBJ-004', 'Regla: RN-14. Errores: AUTH-003, DATA-001 (coordenadas fuera de rango), AGE-001, EXT-002. Si OSRM falla, la lista de agencias sigue disponible.')),
          ('ficha', 'Administrar comercios y códigos QR', ficha('RQF-013', 'Administrar comercios y códigos QR', ent('RF-13', 'idEstablecimiento o idQr y estado, según la operación') + '\nSolo cajero. Lista los comercios con su cuenta receptora y sus QR; genera un QR nuevo (token UUID) solo para comercios ACTIVOS; activa o desactiva un QR.\nSalida: comercios y QR con su estado.', 'OBJ-005', 'Regla: RN-15. Errores: AUTH-003, AUTH-005, QR-001, QR-003, SYS-001.')),
          ('ficha', 'Obtener imagen del código QR', ficha('RQF-014', 'Obtener imagen del código QR', ent('RF-14', 'idQr') + '\nSolo cajero. El servidor genera con ZXing una imagen PNG de 300 × 300 con el texto EUREKABANK|PAY|<token>.\nSalida: imagen en base64.', 'OBJ-005', 'Errores: AUTH-003, AUTH-005, QR-001 (inexistente o inactivo).')),
          ('ficha', 'Validar código QR', ficha('RQF-015', 'Validar código QR', ent('RF-15', 'contenido leído del QR (texto completo o solo el token)') + '\nSolo cliente. El sistema verifica el formato, que el QR exista, esté ACTIVO y no haya expirado y que el comercio esté ACTIVO.\nSalida: comercio, RUC, moneda de cobro y las cuentas propias activas del cliente.', 'OBJ-005', 'Regla: RN-15. Errores: AUTH-003, AUTH-005, DATA-001, QR-001, QR-002, QR-003.')),
          ('ficha', 'Pagar con código QR', ficha('RQF-016', 'Pagar con código QR', ent('RF-16', 'token del QR, cuenta de origen, importe y claveIdempotencia (UUID)') + '\nSolo cliente. En una sola transacción: busca un pago con la misma clave (si existe, lo devuelve), valida el QR y el comercio, bloquea las dos cuentas en orden de código, verifica propiedad, moneda y saldo, registra el débito 011 y el crédito 012 con el empleado 9999, actualiza saldos y contadores e inserta el pago COMPLETADO.\nSalida: comprobante (referencia, fecha, comercio, cuenta enmascarada, importe, moneda y estado).', 'OBJ-005', 'Reglas: RN-15 a RN-17. Errores: AUTH-003, AUTH-005, CTA-001, CTA-002, MOV-001 a MOV-004, QR-001 a QR-003, SYS-001. Cualquier error después del débito revierte todo.')),
          ('ficha', 'Consultar comprobante de pago', ficha('RQF-017', 'Consultar comprobante de pago', ent('RF-17', 'referencia del pago') + '\nSolo cliente y solo si el pago es suyo.\nSalida: comprobante del pago.', 'OBJ-005', 'Regla: RN-18. Un pago ajeno se responde como inexistente. Errores: AUTH-003, AUTH-005, DATA-001.')),
          ('ficha', 'Consultar historial de pagos', ficha('RQF-018', 'Consultar historial de pagos', ent('RF-18', 'ninguna') + '\nSolo cliente. Lista sus pagos QR del más reciente al más antiguo.\nSalida: referencia, fecha, comercio, importe, moneda y estado.', 'OBJ-005', 'Sin pagos devuelve OK-000 con lista vacía. Errores: AUTH-003, AUTH-005, SYS-001.')),
          ('ficha', 'Consultar cobros recibidos', ficha('RQF-019', 'Consultar cobros recibidos', ent('RF-19', 'ninguna') + '\nEl cliente dueño de un comercio ve los cobros de su comercio; el cajero ve los de todos.\nSalida: referencia, fecha, comercio, cuenta de origen enmascarada, importe y total cobrado.', 'OBJ-005', 'Un cliente sin comercio recibe una lista vacía. Errores: AUTH-003, SYS-001.')),
          ]

    B += [('h3', 'Reglas de negocio'),
          ('p', 'Las siguientes reglas se validan obligatoriamente en el servidor. Los clientes pueden validar los mismos datos para orientar al usuario, pero esa validación no reemplaza a la del servidor.'),
          ('tabla', 'Reglas de negocio', [
              ['Código', 'Regla', 'Error', 'RF'],
              ['RN-01', 'El importe es numérico, mayor que cero, con máximo dos decimales y dentro del límite de DECIMAL(12,2); se maneja con BigDecimal.', 'MOV-001', 'RF-05 a RF-07, RF-09, RF-16'],
              ['RN-02', 'La cuenta debe existir y estar ACTIVA para registrar una transacción.', 'CTA-001 / CTA-002', 'RF-03 a RF-07, RF-16'],
              ['RN-03', 'Un retiro, una transferencia o un pago no puede superar el saldo disponible.', 'MOV-002', 'RF-06, RF-07, RF-16'],
              ['RN-04', 'La cuenta de origen y la de destino deben ser diferentes.', 'MOV-003', 'RF-07, RF-16'],
              ['RN-05', 'Solo se transfiere o paga entre cuentas de la misma moneda.', 'MOV-004', 'RF-07, RF-16'],
              ['RN-06', 'Toda operación, salvo el inicio de sesión, requiere un token válido; el movimiento se registra con el empleado autenticado o con el 9999 (internet) si opera un cliente.', 'AUTH-003', 'RF-02 a RF-19'],
              ['RN-07', 'Las operaciones monetarias son atómicas: bloqueo de filas (SELECT … FOR UPDATE) en orden de código de cuenta, actualización de saldos y contadores, registro de movimientos y commit; ante cualquier fallo, rollback.', 'SYS-001', 'RF-05 a RF-07, RF-16'],
              ['RN-08', 'Depósito, retiro y administración de comercios y QR son solo del cajero; mis cuentas, conversión de saldos, validación y pago QR, comprobante e historial son solo del cliente.', 'AUTH-005', 'RF-05, RF-06, RF-08, RF-10, RF-13 a RF-18'],
              ['RN-09', 'El cliente solo consulta y opera sus propias cuentas; una cuenta ajena se responde igual que una inexistente.', 'CTA-001', 'RF-03, RF-04, RF-07, RF-16'],
              ['RN-10', 'Cinco intentos fallidos seguidos bloquean al cliente durante 5 minutos.', 'AUTH-004', 'RF-01'],
              ['RN-11', 'Importe convertido = importe × tasa, con 2 decimales y redondeo HALF_UP; tasa con 4 decimales. Con monedas iguales no se llama a la API. La conversión no modifica saldos.', 'CNV-001', 'RF-09, RF-10'],
              ['RN-12', 'Las tasas se guardan en caché 30 minutos por par de monedas; si Frankfurter falla (10 s para conectar, 15 s por petición) se usa la última tasa con un aviso de su fecha; sin tasa previa, error.', 'EXT-001', 'RF-09, RF-10'],
              ['RN-13', 'Solo se muestran agencias ACTIVAS con latitud entre -90 y 90 y longitud entre -180 y 180.', 'AGE-001', 'RF-11, RF-12'],
              ['RN-14', 'La ruta se pide a OSRM con alternativas; la más rápida es la de menor duración y la más corta la de menor distancia. Si OSRM falla, se informa sin afectar a la lista de agencias.', 'EXT-002', 'RF-12'],
              ['RN-15', 'Un QR contiene EUREKABANK|PAY|<UUID>; debe existir, estar ACTIVO, no haber expirado y pertenecer a un comercio ACTIVO. Solo se generan QR para comercios activos.', 'QR-001 a QR-003', 'RF-13 a RF-16'],
              ['RN-16', 'El pago debita la cuenta del cliente (movimiento 011) y acredita la del comercio (012) en la misma transacción, con referencia única PQR-aaaammdd-xxxxxx.', 'SYS-001', 'RF-16'],
              ['RN-17', 'Cada intento de pago lleva una claveIdempotencia única; un segundo envío con la misma clave devuelve el mismo comprobante sin cobrar otra vez.', '—', 'RF-16'],
              ['RN-18', 'Un comprobante solo lo ve el cliente que hizo el pago; la cuenta de origen se muestra enmascarada (****0002).', 'DATA-001', 'RF-17, RF-19'],
              ['RN-19', 'La base solo se alcanza por el túnel SSM; el servidor usa el usuario eureka (SELECT, INSERT y UPDATE) y las claves nunca se guardan en el repositorio.', 'SYS-001', 'RC-04 a RC-06'],
          ]),
          ('h3', 'Códigos de respuesta'),
          ('p', ('Las respuestas correctas contienen estado (OK), codigo (OK-000), mensaje y los datos de la operación. Los errores se devuelven como SOAP Fault: su detalle ErrorServicio contiene codigo y mensaje.' if soap else
                 'Las respuestas correctas contienen estado (OK), codigo (OK-000), mensaje y los datos de la operación con HTTP 200. Los errores se devuelven en JSON {estado, codigo, mensaje} con el estado HTTP indicado.')),
          ('tabla', 'Códigos de respuesta', [['Código', 'Devuelto como', 'Mensaje', 'RF']] + [[c, devuelto(c), m, rf] for c, m, _, rf in CODIGOS]),
          ]

    B += [('h2', 'Requisitos No Funcionales'),
          ('h3', 'Objetivo General'),
          ('p', 'Para el sistema “EurekaBank” se han identificados los siguientes requerimientos no funcionales sobre la plataforma en la nube, la tecnología, la arquitectura, la integración, la seguridad y la calidad del software.'.replace('identificados', 'identificado')),
          rnf('RNF-001', 'Base de datos en la nube', 'La información se almacena en Amazon RDS for MySQL 8.4 (instancia grupo03-mysql, clase de capa gratuita, región us-east-2) con InnoDB y utf8mb4. La instancia es privada (sin acceso público), su grupo de seguridad solo admite a la EC2 puente y su parameter group (grupo03-mysql84) fija time_zone = America/Bogota para que NOW() y CURDATE() den la hora de Ecuador.'),
          rnf('RNF-002', 'Conectividad segura con la nube', 'El acceso a la RDS se realiza únicamente por un túnel de AWS Systems Manager (Session Manager) a través de la EC2 grupo03-puente-bdd, con el rol grupo03-ec2-ssm; el tráfico viaja cifrado y no se abren puertos de entrada en la EC2.'),
          rnf('RNF-003', 'Disponibilidad y costo de la nube', 'La infraestructura se enciende bajo demanda y se apaga al terminar; EventBridge Scheduler la apaga todas las noches (23:00 la RDS y 23:05 la EC2) con un rol que solo puede detenerla. Se trabaja dentro de la capa gratuita y con un presupuesto de gasto cero.'),
          rnf('RNF-004', 'Arquitectura SOA con %s' % tecc, ('El servidor expone las operaciones en seis servicios SOAP descritos en su WSDL (AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS y PagoQRWS).' if soap else 'El servidor expone las operaciones como recursos REST bajo /api, con JSON y estados HTTP coherentes.') + ' Se separan las capas fachada, servicio, integración y datos; el núcleo es idéntico en los servidores SOAP y REST del grupo.'),
          rnf('RNF-005', 'Integración con servicios externos', 'Frankfurter y OSRM se consumen solo desde el servidor con java.net.http.HttpClient, con 10 s para conectar y 15 s por petición, caché de tasas de 30 minutos y degradación controlada (tasa anterior con aviso o agencias sin ruta). Ninguna falla externa afecta a las operaciones bancarias.'),
          rnf('RNF-006', 'Especificación de software', 'El backend y los clientes Java se desarrollan con Java SE 21 (LTS) y Jakarta EE 11 y se construyen con Maven; el móvil con Gradle (minSdk 24).'),
          rnf('RNF-007', 'Servidor de aplicaciones', 'El servidor (%s) y el cliente web se despliegan en Payara Server 7 Community en el puerto 8080; por ahora corren en los equipos del grupo y se conectan a la RDS por el túnel.' % art),
          rnf('RNF-008', 'Patrón MVC en los clientes', 'Los cuatro clientes separan vista, controlador y servicio. La vista solo captura datos y muestra resultados; nunca construye mensajes %s, valida credenciales ni llama a APIs de datos externas.' % tecc),
          rnf('RNF-009', 'Seguridad', 'Claves del cajero en SHA-256 y del cliente en BCrypt; token de 30 minutos con rol, validado en cada operación; control de propiedad de cuentas; bloqueo por intentos fallidos; usuario de base con privilegios mínimos (SELECT, INSERT, UPDATE); credenciales fuera del repositorio; sin contraseñas ni coordenadas de clientes en los logs.'),
          rnf('RNF-010', 'Integridad transaccional e idempotencia', 'Las operaciones monetarias cumplen ACID con bloqueo de filas en orden de código (sin interbloqueos) y rollback ante cualquier error; el pago QR es idempotente por su clave única.'),
          rnf('RNF-011', 'Manejo de errores', 'El servidor captura todas las excepciones y responde %s con el código y el mensaje de la tabla de códigos; nunca devuelve trazas de error al cliente.' % ('con un SOAP Fault' if soap else 'en JSON con el estado HTTP correspondiente')),
          rnf('RNF-012', 'Configuración externa', 'La conexión a la base (db.properties), la duración de la sesión, las URL de los servicios externos y la URL del servidor en cada cliente se leen de archivos de configuración; cambiar de ambiente (local o RDS) solo requiere editar esos archivos.'),
          rnf('RNF-013', 'Usabilidad', 'Los clientes gráficos aplican la identidad visual “Azul” (paleta, tipografía Plus Jakarta Sans, componentes y accesibilidad) y muestran mensajes claros en español; un estado nunca se comunica solo con color.', 'Media'),
          rnf('RNF-014', 'Rendimiento', 'Cada operación bancaria responde en menos de 3 segundos considerando la latencia hacia la región de Ohio; el servidor usa un pool de 10 conexiones HikariCP y atiende en paralelo a los cuatro clientes.', 'Media'),
          rnf('RNF-015', 'Mantenimiento', 'El sistema cuenta con manual técnico, diagramas UML y MER actualizados con el código y una guía de operación de la nube (BDD_NUBE_AWS/GUIA.md).', 'Media'),
          ('p', 'Reglas de operación'),
          ('li', 'Antes de usar el sistema se verifica el estado de la infraestructura y se abre el túnel; al terminar se apaga si nadie más la usa.'),
          ('li', 'El sistema contará con control de acceso por usuario, contraseña, rol y token de sesión.'),
          ('li', 'Emitirá mensajes de alerta ante datos erróneos, reglas incumplidas o servicios externos no disponibles.'),
          ('li', 'Emitirá comprobantes con el nuevo saldo al registrar una transacción o un pago.'),
          ('h2', 'Otros Requerimientos'),
          ('h3', 'Restricciones de Diseño'),
          ('li', 'Se mantiene la misma línea gráfica, paleta de colores y distribución visual en todos los clientes con interfaz gráfica.'),
          ('li', 'El cliente de consola opera en modo texto; las agencias y rutas se presentan como tablas y el QR se ingresa como texto.'),
          ('li', 'La lógica bancaria y la integración con servicios externos residen solo en el servidor; los clientes nunca la reimplementan.'),
          ('h3', 'Restricciones de Hardware'),
          ('li', 'Procesador Intel Core i3 o superior, 8 GB de RAM en el equipo servidor y 4 GB en los clientes.'),
          ('li', 'Celular Android 7 o superior con cámara y GPS para las funciones de QR y rutas.'),
          ('li', 'Conexión a internet estable para el túnel SSM y los servicios externos.'),
          ('h3', 'Atributos de calidad'),
          ('li', 'Fiabilidad. – Las transacciones e idempotencia garantizan la consistencia de saldos y pagos.'),
          ('li', 'Disponibilidad. – Las fallas de los servicios externos se degradan de forma controlada; la base en la nube se opera con un procedimiento documentado.'),
          ('li', 'Portabilidad. – Cualquier cliente puede consumir el contrato %s sin importar su lenguaje.' % tecc),
          ('li', 'Seguridad. – Base privada, túnel cifrado, roles, hashing de claves y privilegios mínimos.'),
          ('li', 'Mantenibilidad. – Capas en el servidor, núcleo común SOAP/REST y MVC en los clientes.'),
          ('h1', 'Requisitos de Rendimiento'),
          ('h2', 'Requisitos de Interfaces Externas'),
          ('h3', 'Interfaces de Usuario'),
          ('p', 'Los cuatro clientes tienen interfaces distintas según su entorno de ejecución:'),
          ('li', 'Clientes con interfaz gráfica (web, móvil, escritorio): formularios con validación, tablas de movimientos, mapa de agencias con la ruta, lector o carga de QR, imagen del QR y comprobantes.'),
          ('li', 'Cliente de consola: menús numéricos, tablas de texto y el QR pegado como token.'),
          ('h3', 'Interfaces de Hardware'),
          ('p', 'Pantalla, teclado, ratón o pantalla táctil; cámara y GPS en el móvil.'),
          ('h3', 'Interfaces de Software'),
          ('li', 'Sistema operativo: Windows 11 y Android.'),
          ('li', 'Navegador web: Chrome, Firefox o Edge (con permiso de cámara para leer QR).'),
          ('li', 'AWS CLI v2 con Session Manager plugin y DBeaver para operar la base en la nube.'),
          ('h3', 'Interfaces de Comunicación'),
          ('p', 'Clientes y servidor se comunican por HTTP (%s). El servidor llega a la RDS por JDBC a través del túnel SSM en 127.0.0.1:3307 y a Frankfurter y OSRM por HTTPS.' % ('mensajes SOAP en XML' if soap else 'JSON')),
          ('h3', 'Base de Datos'),
          ('p', 'El sistema utiliza la base eurekabank en AWS RDS for MySQL 8.4 con 15 tablas. El servidor es el único componente que accede a ella; las escrituras se limitan a saldos y contadores de cuentas, movimientos, sesiones, intentos de acceso, códigos QR y pagos. La base es compartida por TG.2.1 y TG.2.3.'),
          ('toc', 'RECOMENDACIONES'),
          ('li', 'Avisar en el grupo antes de reiniciar la base en la nube: el script 01 borra los datos de todos.'),
          ('li', 'Apagar la RDS y la EC2 al terminar cada jornada, aunque exista el apagado automático.'),
          ('li', 'Controlar el versionamiento del contrato %s: cualquier cambio exige actualizar los cuatro clientes.' % tecc),
          ('li', 'En una siguiente fase, desplegar el servidor en la EC2 para que la conexión use directamente el endpoint de la RDS.'),
          ('toc', 'CONCLUSIONES'),
          ('li', 'El sistema conserva las funciones de la primera versión y las amplía con banca en línea, servicios externos y pagos QR sobre una base de datos en la nube.'),
          ('li', 'Ordenar los requisitos en plataforma en la nube, funciones anteriores y funciones nuevas facilita su trazabilidad hacia los casos de uso y los diagramas.'),
          ('li', 'Concentrar la integración con las APIs en el servidor mantiene a los cuatro clientes ligeros y con el mismo comportamiento.'),
          ('toc', 'BIBLIOGRAFÍA'),
          ('p', 'Amazon Web Services. (2026). Amazon RDS for MySQL. https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_MySQL.html'),
          ('p', 'Amazon Web Services. (2026). AWS Systems Manager Session Manager. https://docs.aws.amazon.com/systems-manager/latest/userguide/session-manager.html'),
          ('p', 'Frankfurter. (2026). Frankfurter API documentation. https://frankfurter.dev/'),
          ('p', 'IEEE. (1998). IEEE Recommended Practice for Software Requirements Specifications (IEEE Std 830-1998).'),
          ('p', 'Project OSRM. (2026). OSRM API documentation. https://project-osrm.org/docs/v5.24.0/api/'),
          ]
    titulo_cover = 'SOA CON %s EN JAVA CON BDD EN LA NUBE' % TEC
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
    fin = hijos[-1]  # sectPr final del cuerpo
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

    # borrar el contenido viejo (caso de estudio y cuerpo) y escribir el nuevo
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

    # diagramas (si ya están los PNG de revisión): CU general, arquitectura y MER físico
    imagenes = [('[Insertar diagrama: CU general', 'CU_General_EurekaBank_%s_Java_Nube' % e, 16, 20),
                ('[Insertar diagrama: arquitectura', 'Arquitectura_EurekaBank_v2_%s_Java_Nube' % e, 16, 12),
                ('[Insertar diagrama: MER físico', 'MER_Fisico_EurekaBank_%s_JAVA_Nube' % ('SOAP' if e == 'SOAP' else 'RESTFUL'), 16, 20)]
    for p in list(body.iter(qn('w:p'))):
        for prefijo, nombre, ancho, alto in imagenes:
            if texto(p).startswith(prefijo):
                poner_imagen(doc, p, REVISION[e] / (nombre + '.png'), ancho, alto)
    # portada, título e índice
    reemplazar_en_parrafos(body, [('SOA CON SOAP EN JAVA CON BDD LOCAL', titulo_cover), ('02/11/2026', FECHA)])
    destino = DESTINO[e]
    destino.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(destino))
    print('Generado:', destino, '| tablas:', pl.n_tabla, '| figuras:', pl.n_figura)
    return destino


def _construir(pl, b, hardware):
    if b[0] == 'li_caso':
        return [poner_texto(copy.deepcopy(pl.muestras['li_caso']), b[1])]
    if b[0] == 'tablacopia':
        return [pl.leyenda(b[1]), _limpiar_ids(copy.deepcopy(hardware))]
    return pl.bloque(b)


if __name__ == '__main__':
    estilos = [a.upper() for a in sys.argv[1:]] or ['SOAP', 'REST']
    for est in estilos:
        generar(est)
