# -*- coding: utf-8 -*-
"""Capítulos de la Persona 2 en los manuales de EurekaBank v2 (TG.2.1 SOAP y TG.2.3 REST):
Base de datos en la nube y Servidor.

Cada función recibe el Doc (docxlib) y el estilo 'SOAP' o 'REST'. Las clases clave se leen
COMPLETAS del proyecto real (nunca se escriben a mano). Si un archivo todavía no existe (por
ejemplo, el servidor REST antes de crearse), se deja un marcador [Pendiente: ...].
Las capturas quedan como [Insertar captura: ...] hasta tener las reales contra AWS RDS.
"""
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]
P2 = REPO / 'PARCIAL2'
TG = {
    'SOAP': P2 / 'TG.2.1. PAO202651_EUREKA_BDDNUBE_SOAP_JAVA_NRC36884_GR03',
    'REST': P2 / 'TG.2.3. PAO202651_EUREKA_BDDNUBE_RESTFUL_JAVA_NRC36884_GR03',
}
SERVIDOR = {'SOAP': 'WS_EUREKA_NUBE_JAVA_SOAP', 'REST': 'WS_EUREKA_NUBE_JAVA_REST'}
JAVA = 'src/main/java/ec/edu/monster/'


def leer(ruta):
    return Path(ruta).read_text(encoding='utf-8-sig')


def archivo(d, titulo, ruta):
    """Código completo del archivo real, o un marcador si todavía no existe."""
    ruta = Path(ruta)
    if ruta.exists():
        d.codigo(titulo, leer(ruta))
    else:
        d.p('[Pendiente: ' + ruta.name + ' (todavía no existe en el proyecto)]')


def _scripts(estilo):
    return TG[estilo] / '03. BDD' / '01. SCRIPTS'


def _servidor(estilo):
    return TG[estilo] / '04. SERVIDOR' / SERVIDOR[estilo]


# ---------------------------------------------------------------------------------------------
def base_datos(d, estilo):
    s = _scripts(estilo)
    d.h2('Base de datos en la nube (AWS RDS)')
    d.p('EurekaBank v2 usa una sola base **eurekabank** en **MySQL 8.4 sobre AWS RDS** (instancia '
        'grupo03-mysql, región us-east-2). La RDS es privada: el servidor llega a ella por un **túnel SSM** '
        'que la expone en la PC como `127.0.0.1:3307`. La misma base la comparten TG.2.1 (SOAP), TG.2.3 '
        '(REST) y el Taller 2.3. Solo los servidores se conectan; ningún cliente tiene credenciales.')
    d.paso_('Encender la base y abrir el túnel')
    d.p('Desde la carpeta PARCIAL2/BDD_NUBE_AWS se ejecuta el script del grupo. La ventana del túnel debe '
        'quedar abierta mientras se trabaja; al terminar se apaga la instancia (también se apaga sola a las 23:00).')
    d.codigo('Comandos de la base en la nube', '.\\aws-bdd.ps1 encender mysql\n'
             '.\\aws-bdd.ps1 tunel mysql      # deja RDS en 127.0.0.1:3307\n'
             '.\\aws-bdd.ps1 apagar mysql')
    d.figura_('Instancia grupo03-mysql disponible en la consola de AWS RDS',
              'consola de AWS RDS con grupo03-mysql en estado Available')
    d.figura_('Túnel SSM abierto', 'ventana de PowerShell con "Waiting for connections..." en el puerto 3307')
    d.paso_('Cargar los scripts')
    d.p('Los scripts son los mismos en TG.2.1 y TG.2.3; los 01 a 04 crean las 10 tablas de EurekaBank. Los 05, 06 y 07 agregan las '
        '5 tablas de la versión 2 y son **idempotentes**: se pueden volver a correr sin duplicar datos. '
        'El usuario de la aplicación, **eureka**, solo tiene SELECT, INSERT y UPDATE (sin DELETE ni DDL).')
    d.datos('Scripts de la base de datos', ['Orden', 'Script', 'Contenido'], [
        ['1', '01_crea_bd.sql', 'Crea eurekabank y sus 10 tablas (la borra si existe: avisar al grupo)'],
        ['2', '02_carga_datos.sql', 'Datos semilla: cajero MONSTER / MONSTER9 y las 6 cuentas'],
        ['3', '03_usuario_app.sql', "Usuario 'eureka' con SELECT, INSERT y UPDATE"],
        ['4', '05_usuarios_cliente.sql', 'usuario_cliente (BCrypt) y el cliente de los ejemplos del PDF'],
        ['5', '06_pagos_qr.sql', 'establecimientos, codigos_qr, pagos, tipos 011/012 y datos de prueba'],
        ['6', '07_agencias.sql', 'agencias de Quito (activas, inactiva y con coordenadas inválidas)'],
        ['—', '04_consultas.sql, 08_consultas_v2.sql', 'Verificación (solo SELECT): conteos y cuadre de saldos'],
    ], [900, 2700, 4904])
    d.datos('Tablas de la base eurekabank (15)', ['Tabla', 'Uso'], [
        ['moneda, tipomovimiento, sucursal', 'Catálogos (01 = PEN, 02 = USD; tipos 001-012)'],
        ['empleado, usuario, asignado, logsession', 'Cajeros: login SHA-256 y registro de sesiones'],
        ['cliente, cuenta, movimiento', 'Núcleo bancario: saldo, contador y movimientos'],
        ['usuario_cliente', 'Banca en línea: usuario, hash BCrypt, rol y estado'],
        ['establecimientos, codigos_qr, pagos', 'Comercios, sus QR y los pagos (idempotencia)'],
        ['agencias', 'Agencias de Quito con latitud y longitud'],
    ], [3600, 4904])
    archivo(d, '05_usuarios_cliente.sql', s / '05_usuarios_cliente.sql')
    archivo(d, '06_pagos_qr.sql', s / '06_pagos_qr.sql')
    d.paso_('Verificar la carga')
    d.p('Con 08_consultas_v2.sql se comprueba que todas las cuentas cuadran: el saldo es la suma de sus '
        'movimientos y el contador es el número del último movimiento. Cada pago con QR debe tener su '
        'débito 011 y su crédito 012 por el mismo importe.')
    d.figura_('Cuadre de saldos en AWS RDS', 'resultado de 08_consultas_v2.sql en DBeaver con ok_saldo = 1 y ok_contador = 1')
    d.paso_('Configurar la conexión del servidor')
    d.p('El servidor lee la conexión de **db.properties** (se copia de db.properties.example y no se sube al '
        'repositorio). La URL apunta al túnel: 127.0.0.1:3307.')
    archivo(d, 'db.properties.example', _servidor(estilo) / 'src/main/resources/db.properties.example')


# ---------------------------------------------------------------------------------------------
def servidor(d, estilo):
    j = _servidor(estilo) / JAVA
    soap = estilo == 'SOAP'
    d.h2('Servidor ' + ('SOAP' if soap else 'RESTful'))
    d.p('El servidor es el **núcleo bancario orientado a servicios**: atiende a los dos actores (cajero y '
        'cliente), aplica las reglas de negocio y la seguridad por rol, ejecuta las transacciones ACID y '
        '**orquesta el mashup en el servidor**: llama a Frankfurter (tasas), a OSRM (rutas) y genera los '
        'códigos QR con ZXing. Los cuatro clientes reciben el resultado por el mismo contrato.')
    d.paso_('Crear el proyecto')
    d.p('Se copia el servidor de ' + ('TG.1.1' if soap else 'TG.1.3') + ' y se renombra a ' + SERVIDOR[estilo]
        + '. Es un proyecto Maven de tipo Web Application para Payara 7 (Jakarta EE 11, JDK 21). Además del '
        'driver de MySQL se agregan HikariCP (pool), jbcrypt (claves de clientes), Gson (JSON de las APIs) '
        'y ZXing (imagen del QR).')
    archivo(d, 'pom.xml', _servidor(estilo) / 'pom.xml')
    d.paso_('Organizar los paquetes')
    d.datos('Paquetes del servidor (ec.edu.monster)', ['Paquete', 'Responsabilidad'], [
        ['controladores' + ('.wservicios' if soap else '.recursos'), 'Fachada ' + estilo + ': recibe la petición y llama al núcleo'],
        ['seguridad', 'Token, sesión con rol, autorización (AUTH-005) y cuentas propias'],
        ['servicios', 'Reglas de negocio y transacciones (núcleo común)'],
        ['integracion', 'APIs externas: Frankfurter, OSRM y generador de QR'],
        ['datos', 'Pool HikariCP y DAO JDBC de las 15 tablas'],
        ['modelo / vista', 'Entidades del dominio / DTO de respuesta'],
        ['pruebas', 'Pruebas con main() sin framework'],
    ], [3000, 5504])
    d.p('Los paquetes modelo, datos, servicios, seguridad e integracion son **idénticos** en los servidores '
        'SOAP y REST: solo cambia la fachada y cuatro archivos que dependen del protocolo (ExcepcionServicio, '
        'ManejadorAutenticacion, FiltroCors y, solo en REST, Protegido). Antes de cada merge se comprueba con '
        'diff -r.')
    d.paso_('Conectar con la base en la nube')
    d.p('ConexionBD es un singleton que crea un pool **HikariCP**: cada conexión a RDS por el túnel es lenta, '
        'así que se reutilizan; si llegan más peticiones que conexiones, la petición espera (hasta 20 s) en '
        'vez de fallar.')
    archivo(d, 'ConexionBD.java', j / 'datos/ConexionBD.java')
    d.paso_('Autenticar a los dos actores')
    d.p('El login recibe el **tipo**: CAJERO (tabla usuario, SHA-256, registra logsession) o CLIENTE (tabla '
        'usuario_cliente, BCrypt). Al cliente lo bloquean 5 intentos fallidos durante 5 minutos (AUTH-004) y '
        'recibe el mismo mensaje si el usuario no existe. El token lleva el rol.')
    archivo(d, 'ServicioAutenticacion.java', j / 'servicios/ServicioAutenticacion.java')
    archivo(d, 'ServicioAutorizacion.java', j / 'seguridad/ServicioAutorizacion.java')
    d.paso_('Publicar el contrato')
    if not soap:
        _contrato_rest(d, j)
    else:
        _contrato_soap(d, j)
    _integraciones_y_pago(d, j, estilo)


def _codigos_error(d):
    filas = [
        ['AUTH-001 / 002 / 003', 'Credenciales incorrectas / usuario inactivo / sesión inválida'],
        ['AUTH-004 / 005', 'Demasiados intentos / el rol no permite la operación'],
        ['DATA-001, CTA-001 / 002', 'Formato inválido; cuenta inexistente o ajena / no activa'],
        ['MOV-001 a MOV-004', 'Importe inválido, saldo insuficiente, misma cuenta, monedas distintas'],
        ['CNV-001, EXT-001 / 002', 'Moneda no admitida; servicio de tasas / de rutas no disponible'],
        ['AGE-001, QR-001 / 002 / 003', 'Agencia no disponible; QR inválido / inactivo o expirado / comercio inactivo'],
        ['SYS-001', 'Error del sistema o de la base de datos'],
    ]
    d.datos('Códigos de error', ['Código', 'Situación'], filas, [3000, 5504])


def _contrato_soap(d, j):
    d.datos('Requisitos funcionales y operaciones', ['RF', 'Operación', 'Rol'], [
        ['RF-01/02', 'AutenticacionWS.iniciarSesion / cerrarSesion', 'Ambos'],
        ['RF-03/04', 'CuentaWS.consultarCuenta / consultarMovimientos', 'Ambos'],
        ['RF-05/06', 'TransaccionWS.depositar / retirar', 'Cajero'],
        ['RF-07', 'TransaccionWS.transferir', 'Ambos'],
        ['RF-08', 'CuentaWS.listarMisCuentas', 'Cliente'],
        ['RF-09/10', 'ConversionWS.convertir / convertirSaldos', 'Ambos / Cliente'],
        ['RF-11/12', 'AgenciaWS.listarAgencias / calcularRuta', 'Ambos'],
        ['RF-13/14', 'PagoQRWS.listarEstablecimientos, generarQR, cambiarEstadoQR, obtenerImagenQR', 'Cajero'],
        ['RF-15 a 18', 'PagoQRWS.validarQR, pagarQR, consultarComprobante, historialPagos', 'Cliente'],
        ['RF-19', 'PagoQRWS.cobrosRecibidos', 'Ambos'],
    ], [1400, 5600, 1504])
    _codigos_error(d)
    archivo(d, 'PagoQRWS.java', j / 'controladores/wservicios/PagoQRWS.java')


def _contrato_rest(d, j):
    d.p('La API vive en /api (ConfiguracionJaxRs). Todo, salvo el login, exige la cabecera '
        'Authorization: Bearer <token>: el filtro ManejadorAutenticacion, que se aplica a los recursos '
        'marcados con @Protegido, valida el token y deja la sesión (con el rol) en la petición.')
    d.datos('Requisitos funcionales y rutas', ['RF', 'Ruta', 'Rol'], [
        ['RF-01/02', 'POST /autenticacion/login {tipo, usuario, clave, equipo} / POST /autenticacion/cerrar-sesion', 'Ambos'],
        ['RF-03/04', 'GET /cuentas/{cuenta} / GET /cuentas/{cuenta}/movimientos', 'Ambos'],
        ['RF-05/06', 'POST /transacciones/depositos / retiros {cuenta, importe}', 'Cajero'],
        ['RF-07', 'POST /transacciones/transferencias {cuentaOrigen, cuentaDestino, importe}', 'Ambos'],
        ['RF-08', 'GET /cuentas/mias', 'Cliente'],
        ['RF-09/10', 'GET /conversion?importe=&origen=&destino= / GET /conversion/saldos?destino=', 'Ambos / Cliente'],
        ['RF-11/12', 'GET /agencias / GET /agencias/{codigo}/ruta?lat=&lon=', 'Ambos'],
        ['RF-13/14', 'GET /comercios, POST /comercios/{id}/qr, PUT /qr/{idQr}/estado, GET /qr/{idQr}/imagen', 'Cajero'],
        ['RF-15 a 18', 'POST /pagos/validar, POST /pagos, GET /pagos/{referencia}, GET /pagos', 'Cliente'],
        ['RF-19', 'GET /cobros', 'Ambos'],
    ], [1400, 5600, 1504])
    _codigos_error(d)
    d.p('Cada error sale como JSON {estado, codigo, mensaje} con el código HTTP que fija el contrato. Un número '
        'mal escrito en la ruta o en la query responde DATA-001 (los recursos reciben texto y lo convierte '
        'la clase Parametros) en vez del 404 que daría JAX-RS.')
    d.datos('Códigos HTTP de los errores', ['HTTP', 'Códigos'], [
        ['401', 'AUTH-001, AUTH-002, AUTH-003, AUTH-004'],
        ['403', 'AUTH-005'],
        ['404', 'CTA-001 (también una cuenta ajena), AGE-001, QR-001 y rutas inexistentes'],
        ['503', 'EXT-001, EXT-002'],
        ['500', 'SYS-001'],
        ['400', 'El resto (DATA-001, CTA-002, MOV-001 a MOV-004, CNV-001, QR-002, QR-003)'],
    ], [1400, 7104])
    archivo(d, 'ManejadorAutenticacion.java', j / 'seguridad/ManejadorAutenticacion.java')
    archivo(d, 'MapeadorExcepciones.java', j / 'controladores/recursos/MapeadorExcepciones.java')
    archivo(d, 'PagoRecurso.java', j / 'controladores/recursos/PagoRecurso.java')


def _integraciones_y_pago(d, j, estilo):
    soap = estilo == 'SOAP'
    d.paso_('Integrar las APIs externas')
    d.p('El servidor consulta Frankfurter v2 (con soles), con timeouts de 10 y 15 s, y guarda la tasa en '
        'caché 30 minutos; si la API cae, usa la tasa anterior con un aviso. OSRM devuelve las alternativas '
        'de ruta; el servidor marca la más rápida y la más corta y traduce los pasos al español.')
    archivo(d, 'FrankfurterClient.java', j / 'integracion/FrankfurterClient.java')
    archivo(d, 'ServicioConversion.java', j / 'servicios/ServicioConversion.java')
    archivo(d, 'OsrmClient.java', j / 'integracion/OsrmClient.java')
    d.paso_('Pagar con QR en una transacción ACID')
    d.p('El pago es una sola transacción JDBC: busca primero la clave de idempotencia (un reintento devuelve '
        'el mismo comprobante), valida el QR y el comercio, bloquea las dos cuentas con FOR UPDATE en orden '
        'de código, comprueba moneda y saldo, registra el débito 011 y el crédito 012 con sus contadores e '
        'inserta el pago. Cualquier error revierte todo, incluido un débito ya hecho.')
    archivo(d, 'ServicioPagoQR.java', j / 'servicios/ServicioPagoQR.java')
    d.paso_('Desplegar en Payara')
    d.codigo('Compilar y desplegar', '& "C:\\Program Files\\Apache NetBeans\\java\\maven\\bin\\mvn.cmd" clean package\n'
             '& "C:\\payara7\\payara-7.2026.9\\payara7\\bin\\asadmin.bat" deploy --force=true target\\'
             + SERVIDOR[estilo] + '.war')
    d.figura_('Servicios publicados', 'página http://localhost:8080/' + SERVIDOR[estilo] + '/ con '
              + ('los 6 WSDL' if soap else 'la tabla de rutas de /api'))
    d.paso_('Probar el servidor')
    d.p('Las pruebas son clases con main() que terminan en PRUEBA APROBADA. Las que escriben datos se corren '
        'una sola vez en RDS (el usuario eureka no puede borrar).'
        + ('' if soap else ' En REST cada prueba comprueba también el código HTTP de la respuesta.'))
    d.datos('Pruebas del servidor', ['Prueba', 'Qué comprueba'], [
        ['PruebaConexion, PruebaConsistencia', 'Conteos de las 15 tablas y cuadre de saldos'],
        ['PruebaLoginCliente, PruebaRoles', 'BCrypt, AUTH-002/004, permisos por rol y cuentas ajenas'
         + ('' if soap else ' (401, 403 y 404)')],
        ['PruebaConsultas, PruebaTransacciones, PruebaConcurrencia',
         'RF-03 a RF-07 (' + ('TG.1.1' if soap else 'TG.1.3') + ') en la nube'],
        ['PruebaConversion' + estilo + ', PruebaAgenciasRutas', 'Frankfurter y OSRM reales y caídos (EXT-001/002)'],
        ['PruebaPagoQR, PruebaConcurrenciaPagoQR', 'QR01-QR16, rollback, idempotencia y 10 pagos simultáneos'],
    ], [3900, 4604])
    d.figura_('Pruebas del servidor contra AWS RDS', 'salida de PruebaPagoQR con PRUEBA APROBADA')
