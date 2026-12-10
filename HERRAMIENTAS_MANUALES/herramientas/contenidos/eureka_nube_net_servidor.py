# -*- coding: utf-8 -*-
"""Capítulos de la Persona 2 en los manuales de EurekaBank v2 .NET (TG.2.2 SOAP y TG.2.4 REST):
base de datos en la nube, Entity Framework Core, servidor y despliegue en AWS EC2 + IIS.

Cada función recibe el Doc (docxlib) y el estilo 'SOAP' o 'REST'. Las clases clave se leen COMPLETAS
del proyecto real (nunca se escriben a mano); si un archivo todavía no existe (por ejemplo, el
servidor REST antes de crearse) queda un marcador [Pendiente: ...]. Las capturas quedan como
[Insertar captura: ...] hasta tener las reales contra AWS RDS y la EC2.
Responde, dentro de los capítulos, las preguntas del taller que son de la Persona 2 (ORM, Code
First frente a Database First, RDS, transacciones y OSRM caído).
"""
from pathlib import Path

from eureka_nube_servidor import archivo

REPO = Path(__file__).resolve().parents[3]
P2 = REPO / 'PARCIAL2'
TG = {
    'SOAP': P2 / 'TG.2.2. PAO202651_EUREKA_BDDNUBE_SOAP_DOTNET_NRC36884_GR03',
    'REST': P2 / 'TG.2.4. PAO202651_EUREKA_BDDNUBE_RESTFUL_DOTNET_NRC36884_GR03',
}
SERVIDOR = {'SOAP': 'WS_EUREKA_NUBE_DOTNET_SOAP', 'REST': 'WS_EUREKA_NUBE_DOTNET_REST'}
PUERTO = {'SOAP': '8196', 'REST': '8197'}


def _scripts(estilo):
    return TG[estilo] / '03. BDD' / '01. SCRIPTS'


def _carpeta(estilo):
    return TG[estilo] / '04. SERVIDOR'


def _nucleo(estilo):
    return _carpeta(estilo) / 'EurekaNube.Nucleo'


def _servidor(estilo):
    return _carpeta(estilo) / SERVIDOR[estilo]


# ---------------------------------------------------------------------------------------------
def base_datos(d, estilo):
    s = _scripts(estilo)
    d.h2('Base de datos en la nube (AWS RDS SQL Server)')
    d.p('EurekaBank v2 .NET usa una sola base **eurekabank** en **SQL Server Express 2022 sobre AWS RDS** (instancia '
        'grupo03-mssql, región us-east-2). La RDS es privada: desde la PC se llega por un **túnel SSM** que la expone '
        'como `127.0.0.1,1434`; desde la EC2 de producción, por la red privada de la VPC. La comparten TG.2.2 (SOAP) y '
        'TG.2.4 (REST) y es independiente de la MySQL de los proyectos Java. Solo los servidores se conectan.')
    d.paso_('Encender la base y abrir el túnel')
    d.codigo('Comandos de la base en la nube', '.\\aws-bdd.ps1 encender sqlserver\n'
             '.\\aws-bdd.ps1 tunel sqlserver      # deja RDS en 127.0.0.1,1434\n'
             '.\\aws-bdd.ps1 apagar sqlserver')
    d.figura_('Instancia grupo03-mssql disponible en la consola de AWS RDS',
              'consola de AWS RDS con grupo03-mssql en estado Available')
    d.figura_('Túnel SSM abierto', 'ventana de PowerShell con "Waiting for connections..." en el puerto 1434')
    d.paso_('Cargar los scripts')
    d.p('Los scripts 01 a 03 ya estaban cargados (las 10 tablas de TG.1). Los 05, 06 y 07 agregan la versión 2 y son '
        '**idempotentes**: se pueden volver a correr sin duplicar datos y no usan DROP ni DELETE. Se ejecutan con el '
        'usuario administrador de la RDS porque agregan columnas y tablas; el usuario de la aplicación, **eureka**, '
        'solo tiene SELECT, INSERT y UPDATE.')
    d.datos('Scripts de la base de datos', ['Orden', 'Script', 'Contenido'], [
        ['1', '01_crea_bd.sql', 'Crea eurekabank y sus 10 tablas (la borra si existe: no volver a correrlo en RDS)'],
        ['2', '02_carga_datos.sql', 'Datos semilla: cajero MONSTER / MONSTER9 y las 6 cuentas'],
        ['3', '03_usuario_app.sql', "Usuario 'eureka' con SELECT, INSERT y UPDATE"],
        ['4', '05_roles_usuarios_cliente.sql', 'usuario.rol, ADMIN, cédula de 10 dígitos, usuario_cliente (BCrypt, bloqueo)'],
        ['5', '06_pagos_qr.sql', 'establecimientos con dueño, solicitudes_qr (cobros dinámicos), pagos_qr, tipos 011/012'],
        ['6', '07_agencias.sql', 'agencias de Quito (activas, inactiva y con coordenadas inválidas)'],
        ['—', '04_consultas.sql, 08_consultas_v2.sql', 'Verificación (solo SELECT): conteos, cuadre, pagos y cobros'],
    ], [900, 2900, 4704])
    d.datos('Tablas de la base eurekabank (15)', ['Tabla', 'Uso'], [
        ['moneda, tipomovimiento, sucursal', 'Catálogos (01 = PEN, 02 = USD; tipos 001-012)'],
        ['empleado, usuario, asignado, logsession', 'Empleados (ADMINISTRADOR o CAJERO), login SHA-256 y sesiones'],
        ['cliente, cuenta, movimiento', 'Núcleo bancario: saldo, contador y movimientos'],
        ['usuario_cliente', 'Banca en línea: usuario, hash BCrypt, intentos fallidos y bloqueo'],
        ['establecimientos', 'Comercios con su cliente dueño y su cuenta receptora'],
        ['solicitudes_qr', 'Cobros QR dinámicos: token, importe, vencimiento y estado (un solo uso)'],
        ['pagos_qr', 'Pagos: referencia, cobro (único), idempotencia y movimientos 011/012'],
        ['agencias', 'Agencias de Quito con latitud y longitud'],
    ], [3400, 5104])
    archivo(d, '05_roles_usuarios_cliente.sql', s / '05_roles_usuarios_cliente.sql')
    archivo(d, '06_pagos_qr.sql', s / '06_pagos_qr.sql')
    d.paso_('Verificar la carga')
    d.p('Con 08_consultas_v2.sql se comprueba que todas las cuentas cuadran (el saldo es la suma de sus movimientos y '
        'el contador es el número del último), que cada pago tiene su débito 011 y su crédito 012 por el mismo importe '
        'y que ningún cobro PAGADO queda sin su pago.')
    d.figura_('Cuadre de saldos en AWS RDS', 'resultado de 08_consultas_v2.sql en DBeaver con ok_saldo = 1 y ok_contador = 1')
    d.p('**¿Por qué una base en la nube (Amazon RDS)?** RDS administra el motor por nosotros: copias de seguridad, '
        'parches, disponibilidad y monitoreo, sin mantener un servidor. La base queda privada (sin IP pública) y solo '
        'la alcanzan los servidores de EurekaBank, por el túnel o por la VPC.')


# ---------------------------------------------------------------------------------------------
def ef_core(d, estilo):
    n = _nucleo(estilo)
    d.h2('Acceso a datos con Entity Framework Core')
    d.p('El núcleo usa **Entity Framework Core 10**, el ORM de .NET: cada tabla es una clase (entidad) y cada consulta '
        'se escribe en LINQ; EF Core la traduce a SQL. Las transacciones con bloqueo se escriben con SQL interpolado '
        '(FromSqlInterpolated), que EF Core parametriza para evitar la inyección SQL.')
    d.p('**Code First frente a Database First.** En Code First las clases se escriben primero y las migraciones crean '
        'la base; en Database First la base existe y las clases se generan desde ella. Aquí se usa **Database First** '
        'porque la base ya estaba cargada en RDS y el usuario eureka no puede hacer DDL: el esquema lo definen los '
        'scripts y Scaffold-DbContext genera EurekaBankContext y las 15 entidades.')
    d.paso_('Generar el contexto y las entidades')
    d.codigo('Scaffold-DbContext (dotnet ef)', 'dotnet tool install --global dotnet-ef --version 10.0.16\n'
             'dotnet ef dbcontext scaffold "<cadena con el usuario admin>" Microsoft.EntityFrameworkCore.SqlServer `\n'
             '    --context EurekaBankContext --context-dir Datos --output-dir Datos/Entidades `\n'
             '    --namespace EurekaNube.Nucleo.Datos.Entidades --context-namespace EurekaNube.Nucleo.Datos `\n'
             '    --no-onconfiguring --no-pluralize --force')
    d.p('Las clases generadas son **partial**: la lógica propia va en archivos aparte (EurekaBankContext.Operaciones.cs) '
        'para poder volver a generarlas sin perder nada. --no-onconfiguring evita que la cadena de conexión quede en el '
        'código: se lee de conexion.json (no se sube al repositorio) o de una variable de entorno en la EC2.')
    archivo(d, 'EurekaNube.Nucleo.csproj', n / 'EurekaNube.Nucleo.csproj')
    archivo(d, 'Contexto.cs', n / 'Datos/Contexto.cs')
    archivo(d, 'EurekaBankContext.Operaciones.cs', n / 'Datos/EurekaBankContext.Operaciones.cs')


# ---------------------------------------------------------------------------------------------
def servidor(d, estilo):
    soap = estilo == 'SOAP'
    n = _nucleo(estilo)
    sv = _servidor(estilo)
    d.h2('Servidor ' + ('SOAP (CoreWCF)' if soap else 'RESTful (ASP.NET Core Web API)'))
    d.p('El servidor es el **núcleo bancario orientado a servicios**: atiende a los tres roles, aplica las reglas de '
        'negocio y los permisos, ejecuta las transacciones ACID y **orquesta el mashup en el servidor**: llama a '
        'Frankfurter (tasas), a OSRM (rutas y agencia más conveniente) y genera los QR con QRCoder. Los cuatro clientes '
        'reciben el resultado por el mismo contrato.')
    d.paso_('Organizar los proyectos')
    d.datos('Proyectos del servidor', ['Proyecto', 'Responsabilidad'], [
        ['EurekaNube.Nucleo', 'Biblioteca común (idéntica en TG.2.2 y TG.2.4): datos, modelo, seguridad, integraciones y servicios'],
        [SERVIDOR[estilo], ('Fachada SOAP con CoreWCF (puerto 8196): contratos, fachadas e inspector del token' if soap else
                            'Fachada REST con Web API (puerto 8197): controladores, filtro del token y Swagger')],
        ['EurekaNube.Pruebas', 'Pruebas con Main, sin framework, como en TG.1.x'],
    ], [2900, 5604])
    d.datos('Carpetas del núcleo (EurekaNube.Nucleo)', ['Carpeta', 'Responsabilidad'], [
        ['Datos', 'EurekaBankContext y entidades (scaffold), operaciones con bloqueo y transacciones'],
        ['Modelo', 'Códigos de error, excepción, DTO del contrato y RespuestaDto'],
        ['Seguridad', 'Sesión con rol, tokens, SHA-256 y BCrypt, autorización (AUTH-005 e IDOR)'],
        ['Integracion', 'FrankfurterClient, OsrmClient (route y table), Haversine y GeneradorQR'],
        ['Servicios', 'Reglas de negocio de cada requisito'],
    ], [2400, 6104])
    d.paso_('Autenticar a los tres roles')
    d.p('El login recibe el **tipo**: EMPLEADO (tabla usuario, SHA-256; el rol ADMINISTRADOR o CAJERO sale de '
        'usuario.rol) o CLIENTE (tabla usuario_cliente, BCrypt). Cinco claves incorrectas bloquean al cliente 5 '
        'minutos (AUTH-004) y un usuario inexistente recibe el mismo mensaje. El token lleva el rol y cada operación '
        'lo comprueba en el servidor: ocultar un botón no basta.')
    archivo(d, 'Seguridad.cs', n / 'Seguridad/Seguridad.cs')
    archivo(d, 'ServiciosBancarios.cs', n / 'Servicios/ServiciosBancarios.cs')
    d.paso_('Publicar el contrato')
    if soap:
        d.datos('Requisitos funcionales y operaciones SOAP', ['RF', 'Operación', 'Rol'], [
            ['RF-01/02', 'AutenticacionWS.iniciarSesion / cerrarSesion', 'Todos'],
            ['RF-03/04/08', 'CuentaWS.consultarCuenta / consultarMovimientos / listarMisCuentas', 'Todos / Cliente'],
            ['RF-05 a 07', 'TransaccionWS.depositar, retirar (cajero) y transferir', 'Cajero, Cliente'],
            ['RF-09/10', 'ConversionWS.convertir / convertirSaldos', 'Todos / Cliente'],
            ['RF-11 a 13', 'AgenciaWS.listarAgencias, calcularRuta, agenciaMasConveniente', 'Todos'],
            ['RF-14/15', 'ClienteWS.registrarCliente, listarClientes, consultarCliente', 'Administrador'],
            ['RF-16', 'PagoQRWS.listarEstablecimientos, registrarEstablecimiento, cambiarEstadoEstablecimiento', 'Administrador'],
            ['RF-17 a 20', 'PagoQRWS.generarCobro, obtenerImagenCobro, consultarCobro, pagarCobro, cancelarCobro', 'Dueño / Cliente'],
            ['RF-21 a 23', 'PagoQRWS.consultarComprobante, historialPagos, cobrosRecibidos', 'Cliente, Administrador'],
        ], [1400, 5600, 1504])
        archivo(d, 'Contratos.cs', sv / 'Controladores/Contratos.cs')
        archivo(d, 'ManejadorAutenticacion.cs', sv / 'Seguridad/ManejadorAutenticacion.cs')
        archivo(d, 'Program.cs', sv / 'Program.cs')
    else:
        d.p('La API vive en /api y se documenta sola en **/swagger**. Todo, salvo el login, exige la cabecera '
            'Authorization: Bearer <token>: el filtro ManejadorAutenticacion (atributo [Protegido]) valida el token y '
            'deja la sesión, con su rol, en la petición.')
        d.datos('Requisitos funcionales y rutas REST (bajo /api)', ['RF', 'Ruta', 'Rol'], [
            ['RF-01/02', 'POST /autenticacion/login, POST /autenticacion/cerrar-sesion', 'Todos'],
            ['RF-03/04/08', 'GET /cuentas/{cuenta}, /cuentas/{cuenta}/movimientos, /cuentas/mias', 'Todos / Cliente'],
            ['RF-05 a 07', 'POST /transacciones/depositos, /retiros (cajero) y /transferencias', 'Cajero, Cliente'],
            ['RF-09/10', 'GET /conversion?importe=&origen=&destino=, /conversion/saldos?destino=', 'Todos / Cliente'],
            ['RF-11 a 13', 'GET /agencias, /agencias/{codigo}/ruta?lat=&lon=, /agencias/mas-conveniente?lat=&lon=', 'Todos'],
            ['RF-14/15', 'POST /clientes, GET /clientes?filtro=, GET /clientes/{codigo}', 'Administrador'],
            ['RF-16', 'GET y POST /comercios, PUT /comercios/{id}/estado', 'Administrador'],
            ['RF-17/18', 'POST /comercios/{id}/cobros, GET /cobros/{tokenQR}/imagen, POST /cobros/consultar', 'Dueño / Cliente'],
            ['RF-19/20', 'POST /pagos, PUT /cobros/{tokenQR}/cancelar', 'Cliente / Dueño'],
            ['RF-21 a 23', 'GET /pagos/{referencia}, GET /pagos, GET /cobros?comercio=', 'Cliente, Administrador'],
        ], [1400, 5600, 1504])
        archivo(d, 'Controladores.cs', sv / 'Controladores/Controladores.cs')
        archivo(d, 'Solicitudes.cs', sv / 'Controladores/Solicitudes.cs')
        d.p('Cada error sale como JSON {estado, codigo, mensaje} con su código HTTP. Los números de la ruta y de la query se '
            'reciben como texto y los convierte la clase Parametros: el enlazador de ASP.NET acepta el separador de miles y '
            'leería importe=1,5 como 15; así responde DATA-001.')
        d.datos('Códigos HTTP de los errores', ['HTTP', 'Códigos'], [
            ['401', 'AUTH-001 a AUTH-004'],
            ['403', 'AUTH-005 (el rol no permite la operación)'],
            ['404', 'CTA-001 (también un recurso ajeno), AGE-001, QR-001 y rutas inexistentes'],
            ['409', 'QR-004 (cobro ya pagado o cancelado), CLI-002 (cliente duplicado)'],
            ['503 / 500', 'EXT-001, EXT-002 / SYS-001'],
            ['400', 'El resto, incluido un JSON mal formado'],
        ], [1400, 7104])
        archivo(d, 'ManejadorErrores.cs', sv / 'Controladores/ManejadorErrores.cs')
        archivo(d, 'ManejadorAutenticacion.cs', sv / 'Seguridad/ManejadorAutenticacion.cs')
        archivo(d, 'Program.cs', sv / 'Program.cs')
    d.datos('Códigos de error', ['Código', 'Situación'], [
        ['AUTH-001 a AUTH-005', 'Credenciales, usuario inactivo, sesión inválida, bloqueo, rol no permitido'],
        ['DATA-001, CTA-001 / 002', 'Formato inválido; cuenta, cliente o comprobante inexistente o ajeno / cuenta no activa'],
        ['MOV-001 a MOV-004', 'Importe inválido, saldo insuficiente, misma cuenta, monedas distintas'],
        ['CNV-001, EXT-001 / 002', 'Moneda no admitida; servicio de tasas / de rutas no disponible'],
        ['AGE-001, QR-001 a QR-004', 'Agencia no disponible; QR inválido, vencido, comercio inactivo, ya pagado o cancelado'],
        ['CLI-001 / 002, SYS-001', 'Datos del cliente inválidos / duplicados; error del sistema o de la base'],
    ], [3000, 5504])
    d.paso_('Integrar las APIs externas')
    d.p('Frankfurter v2 da las tasas (incluidos los soles) con timeouts de 10 y 15 s y una caché de 30 minutos; si la '
        'API cae, se usa la última tasa con un aviso. OSRM route devuelve las alternativas de ruta (el servidor marca '
        'la más rápida y la más corta y traduce los pasos) y OSRM table compara todas las agencias para recomendar la '
        'más conveniente. **Si OSRM no responde**, la ruta responde EXT-002, pero la recomendación no se pierde: se '
        'calcula por distancia en línea recta (Haversine) y se avisa en la respuesta; el mapa y las agencias siguen '
        'disponibles.')
    archivo(d, 'Integraciones.cs', n / 'Integracion/Integraciones.cs')
    archivo(d, 'ServiciosMashup.cs', n / 'Servicios/ServiciosMashup.cs')
    d.paso_('Pagar un cobro QR en una transacción ACID')
    d.p('El QR identifica un **cobro**, no demuestra un pago. El comercio genera el cobro (importe, vencimiento y un '
        'token aleatorio de 32 bytes); el contenido del QR es una URL de EurekaBank sin datos sensibles. El pago es una '
        'sola transacción: busca la clave de idempotencia (un reintento devuelve el mismo comprobante), bloquea el cobro '
        'con UPDLOCK (un segundo pago espera y lo ve PAGADO), valida estado, vencimiento y comercio, bloquea las dos '
        'cuentas en orden de código, comprueba moneda y saldo **con el importe guardado** (el cliente no envía '
        'importe), registra el débito 011 y el crédito 012, marca el cobro PAGADO e inserta el comprobante. Cualquier '
        'error revierte todo, incluido un débito ya hecho.')
    archivo(d, 'ServicioPagoQR.cs', n / 'Servicios/ServicioPagoQR.cs')
    d.paso_('Ejecutar el servidor')
    d.codigo('Compilar y ejecutar', 'dotnet build ' + ('SOAP' if soap else 'RESTFUL') + '_BDDNUBE_DOTNET.slnx\n'
             'dotnet run --project "04. SERVIDOR\\' + SERVIDOR[estilo] + '"')
    d.figura_('Servicios publicados', 'página http://localhost:' + PUERTO[estilo] + '/ con '
              + ('los 7 WSDL' if soap else 'la tabla de rutas, o /swagger'))
    pruebas(d, estilo)


def pruebas(d, estilo):
    d.paso_('Probar el servidor')
    d.p('Las pruebas son clases con Main que terminan en PRUEBA APROBADA. Las que escriben datos se corren una sola vez '
        'en RDS (el usuario eureka no puede borrar).'
        + ('' if estilo == 'SOAP' else ' Cada una comprueba el código de error y también el código HTTP.'))
    d.datos('Pruebas del servidor', ['Prueba', 'Qué comprueba'], [
        ['PruebaConexion, PruebaConsistencia', '15 tablas, cuadre de saldos y pagos con sus movimientos'],
        ['PruebaInicioSesion ... PruebaConcurrencia', 'RF-01 a RF-07 de ' + ('TG.1.2' if estilo == 'SOAP' else 'TG.1.4') + ', ahora en la nube'],
        ['PruebaLoginRoles, PruebaPermisos', 'Tres roles, BCrypt, bloqueo, AUTH-005 e IDOR (CTA-001)'],
        ['PruebaClientes, PruebaComercios', 'Registro con cédula, CLI-001/002, comercios con dueño'],
        ['PruebaConversion' + estilo + ', PruebaAgencias', 'Frankfurter y OSRM reales y caídos, respaldo Haversine'],
        ['PruebaCobroQR, PruebaConcurrenciaPagoQR', 'Los 14 casos de la tabla 29 y pagos simultáneos'],
    ] + ([] if estilo == 'SOAP' else [
        ['PruebaRutasYJson', 'JSON mal formado, números mal escritos, rutas literales, 404, 405 y Swagger'],
        ['PruebaCruzadaSoapRest', 'Un cobro generado en SOAP se paga en REST (y al revés) una sola vez'],
    ]), [3900, 4604])
    d.datos('Casos de prueba del módulo QR (tabla 29 del taller)', ['N.º', 'Prueba', 'Esperado', 'Obtenido'], [
        ['1', 'Generar QR para comercio activo', 'QR generado', 'OK-000, token de 43 caracteres'],
        ['2', 'Generar QR para comercio inactivo', 'Operación rechazada', 'QR-003'],
        ['3', 'Escanear QR válido', 'Se muestra comercio e importe', 'OK-000, Los Andes 12.34'],
        ['4', 'Escanear QR inexistente', 'Solicitud rechazada', 'QR-001 (también otro dominio)'],
        ['5', 'Escanear QR vencido', 'Pago bloqueado', 'EXPIRADO; el pago responde QR-002'],
        ['6', 'Pagar con saldo suficiente', 'Débito y crédito', 'Movimientos 011 y 012, cobro PAGADO'],
        ['7', 'Pagar con saldo insuficiente', 'Pago rechazado', 'MOV-002, saldos sin cambio'],
        ['8', 'Repetir pago', 'Sin segundo débito', 'Mismo comprobante (idempotencia)'],
        ['9', 'Alterar el importe', 'Se usa el importe guardado', 'Se cobra 12.34 aunque se envíe 0.01'],
        ['10', 'Seleccionar cuenta ajena', 'Acceso denegado', 'CTA-001'],
        ['11', 'Pagar solicitud ya pagada', 'Operación rechazada', 'QR-004'],
        ['12', 'Simular error SQL', 'Rollback', 'SYS-001; saldos, cobro y pagos como antes'],
        ['13', 'Consultar comprobante ajeno', 'Acceso denegado', 'CTA-001'],
        ['14', 'Dos pagos simultáneos', 'Saldo consistente', 'Uno OK-000 y otro QR-004; un solo crédito'],
    ], [700, 2700, 2300, 2804])
    d.p('**¿Cómo se garantiza la transacción?** Con una transacción de base de datos (ReadCommitted) y bloqueos de fila '
        'UPDLOCK + ROWLOCK: el cobro y las dos cuentas quedan bloqueados hasta el commit, siempre en el mismo orden para '
        'evitar interbloqueos; los índices únicos de pagos_qr (cobro, referencia e idempotencia) son la última barrera '
        'contra un pago doble.')
    d.figura_('Pruebas del servidor contra AWS RDS', 'salida de PruebaCobroQR con PRUEBA APROBADA')


# ---------------------------------------------------------------------------------------------
def despliegue(d, estilo):
    d.h2('Despliegue en AWS EC2 con IIS')
    d.p('Para la entrega, el servidor se publica en una instancia **EC2 Windows Server** (grupo03-iis) con IIS, en la '
        'misma VPC que la RDS: la base sigue sin ser pública y solo acepta conexiones desde la EC2.')
    d.paso_('Preparar la instancia')
    d.vineta('Grupo de seguridad: entrada 80/443 desde Internet y RDP solo desde la IP de quien administra.')
    d.vineta('RDS: el grupo de seguridad acepta el puerto 1433 solo desde el grupo de la EC2.')
    d.vineta('Instalar IIS y el .NET 10 Hosting Bundle.')
    d.vineta('Agregar la EC2 al apagado nocturno (grupo03-apagado-nocturno) para no gastar crédito.')
    d.paso_('Publicar el servidor')
    d.codigo('Publicar', 'dotnet publish "04. SERVIDOR\\' + SERVIDOR[estilo] + '" -c Release -o publicar\\' + SERVIDOR[estilo])
    d.p('La carpeta publicada se copia a la EC2 y se crea la aplicación /' + SERVIDOR[estilo] + ' en el sitio de IIS. '
        'La cadena de conexión va en la variable de entorno **ConnectionStrings__Eureka** del grupo de aplicaciones '
        '(endpoint privado de RDS, puerto 1433), la URL de la web en **Qr__UrlBase** y la de la otra web (SOAP o REST, '
        'comparten la base) en **Qr__UrlsAceptadas__0**: ninguna clave queda en el repositorio. Una EC2 Windows arranca en '
        'UTC, pero el núcleo usa siempre la hora de Ecuador, así que los vencimientos de los cobros no cambian.')
    d.figura_('Instancia EC2 grupo03-iis en ejecución', 'consola de EC2 con la instancia y su grupo de seguridad')
    d.figura_('Servidor publicado en IIS', 'página del servidor abierta desde otra red con la URL de la EC2')
