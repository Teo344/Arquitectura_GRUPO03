# -*- coding: utf-8 -*-
"""Manual técnico de TG.2.3: EurekaBank v2 RESTful Java con la BDD en la nube (AWS RDS).

Plantilla: el manual de TG.2.1 (SOAP), que el equipo armó a mano. Mismo orden, misma redacción
adaptada a JAX-RS/JSON/Bearer y las mismas capturas donde la pantalla no cambia (túnel, DBeaver,
MER, Payara y asistentes genéricos de NetBeans y Android Studio). Las demás quedan como marcador
[Insertar captura: ...]. El código se lee completo de los proyectos de TG.2.3; nunca se escribe.

    cd HERRAMIENTAS_MANUALES/herramientas
    python build_desde_manual.py "<TG.2.1>/05. DOCUMENTACION/MANUAL_EUREKA_SOAP_JAVA_BDDNUBE_GR03.docx" \
        ../salida/MANUAL_EUREKA_RESTFUL_JAVA_BDDNUBE_GR03.docx manual_tg23_rest_java
    pwsh -File actualizar_indices.ps1 -Docx ../salida/MANUAL_EUREKA_RESTFUL_JAVA_BDDNUBE_GR03.docx -Pdf
"""
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]
TG = REPO / 'PARCIAL2' / 'TG.2.3. PAO202651_EUREKA_BDDNUBE_RESTFUL_JAVA_NRC36884_GR03'
SQL = TG / '03. BDD' / '01. SCRIPTS'
SRV = TG / '04. SERVIDOR' / 'WS_EUREKA_NUBE_JAVA_REST'
CON = TG / '04. CLICON' / 'Eureka_ClienteConsola_Nube_REST_GR3'
ESC = TG / '04. CLIESC' / 'Eureka_ClienteEscritorio_Nube_REST_GR3'
MOV = TG / '04. CLIMOV'
WEB = TG / '04. CLIWEB' / 'WS_EUREKA_NUBE_JAVA_REST_CLIWEB'
J = 'src/main/java/ec/edu/monster/'
JM = 'app/src/main/java/ec/edu/monster/'

PORTADA = [('CON SOAP Y BDD', 'CON RESTFUL Y BDD'), ('09/12/2026', '12/12/2026')]

# Capturas del manual de TG.2.1 que muestran lo mismo en REST (rId de la plantilla)
TUNEL, DBEAVER, MER, CONSULTAS = 'rId10', 'rId11', 'rId12', 'rId13'
# Capturas de la consola de AWS tomadas por el grupo (carpeta FOTOS_AWS_GRUPO03 del escritorio)
FOTO = lambda nombre: str(Path.home() / 'Desktop' / 'FOTOS_AWS_GRUPO03' / nombre)
CAP = lambda nombre: str(TG / '05. DOCUMENTACION' / 'CAPTURAS' / nombre)
TEL = 3240000  # alto máximo (9 cm) de una pantalla de celular sola
PAYARA_NUEVO, PAYARA_CONFIG, WEB_APP, PAYARA_JAKARTA = 'rId14', 'rId15', 'rId16', 'rId18'
JAVA_APP, ANDROID_NUEVO, ANDROID_PAQUETES, WEB_NUEVO = 'rId26', 'rId58', 'rId60', 'rId73'


def leer(ruta):
    return Path(ruta).read_text(encoding='utf-8-sig')


def cod(d, titulo, ruta):
    d.codigo(titulo, leer(ruta))


# =============================================================================================
def introduccion(d):
    d.h1('INTRODUCCIÓN')
    d.vacio()
    d.p('El proyecto EurekaBank v2 convierte el sistema bancario del primer parcial (TG.1.3) en un núcleo bancario '
        'orientado a servicios que se publica como servicio web RESTful desarrollado en Java. Además de la banca de '
        'ventanilla, en la que el cajero de cada sucursal consulta cuentas y movimientos y registra depósitos, retiros '
        'y transferencias, el sistema incorpora la banca en línea del cliente, que consulta sus propias cuentas, '
        'convierte importes entre monedas, ubica las agencias y paga en comercios con códigos QR. Toda la información '
        'se guarda en una base de datos MySQL alojada en la nube de AWS, de modo que cada movimiento queda registrado '
        'con el empleado o el canal que lo realizó.')
    d.p('En el desarrollo de servicios RESTful con Java, la lógica se organiza en recursos: cada recurso es una clase '
        'que responde a una ruta (URI) y a un método HTTP (GET, POST o PUT). A diferencia de SOAP, no hay un contrato '
        'WSDL ni sobres XML: el cliente conoce la lista de rutas y el formato de los datos, que viajan en JSON. El '
        'servidor sigue actuando como proveedor de funciones dentro de una arquitectura orientada a servicios, y el '
        'intercambio de datos se realiza sobre el protocolo HTTP usando sus códigos de estado para indicar el resultado.')
    d.p('Los servicios se publican bajo la ruta base /api y utilizan mensajes JSON. Los clientes de consola, '
        'escritorio, web y móvil Android son clientes ligeros: comparten el mismo backend y nunca se conectan a la '
        'base de datos, de modo que las reglas de negocio y sus resultados se gestionan de forma centralizada. El '
        'sistema atiende a dos actores, el cajero y el cliente: el inicio de sesión recibe el tipo de usuario y '
        'entrega un token que lleva el rol, y cada petición lo envía en la cabecera Authorization: Bearer para que '
        'el servidor compruebe ese rol antes de ejecutar la operación.')
    d.p('El backend se implementa en Java 21 con JAX-RS (Jakarta RESTful Web Services) y JSON-B, y se despliega en '
        'Payara Server 7. Los datos se guardan en la base eurekabank de MySQL 8.4 en AWS RDS (instancia grupo03-mysql, '
        '15 tablas), que es privada: el servidor llega a ella por un túnel SSM que la expone en 127.0.0.1:3307 y la '
        'usa por JDBC con un pool de conexiones HikariCP. La base es la misma que usa el servidor SOAP del TG.2.1, y '
        'el núcleo de negocio (modelo, datos, servicios, seguridad e integración) es idéntico en los dos servidores. '
        'El mashup se resuelve en el servidor: el núcleo consulta las tasas de cambio en la API Frankfurter, calcula '
        'las rutas a las agencias con OSRM y genera la imagen de los códigos QR con ZXing, y los cuatro clientes '
        'reciben el resultado en JSON. Las sesiones activas se guardan en memoria y caducan tras 30 minutos de '
        'inactividad.')
    d.p('El alcance cubre los requisitos funcionales RF-01 a RF-19: inicio y cierre de sesión con tipo de usuario; '
        'consulta de cuentas y movimientos; depósito y retiro en ventanilla; transferencias; mis cuentas con los '
        'totales por moneda; conversión de importes y de saldos; consulta de agencias y cálculo de rutas; '
        'administración de comercios y códigos QR; validación y pago con QR; comprobantes, historial de pagos y '
        'cobros recibidos. Quedan fuera del alcance la apertura de cuentas, el registro de clientes y la '
        'administración de agencias, que se agregan directamente en la base de datos.')


def objetivos(d):
    d.h1('OBJETIVOS')
    d.h2('Objetivo General')
    d.p('Documentar la configuración, la implementación y el consumo del servicio RESTful Java del sistema bancario '
        'EurekaBank v2 con base de datos MySQL en la nube de AWS, basado en una arquitectura orientada a servicios, '
        'para que el equipo pueda desplegarlo y utilizar sus funciones de banca de ventanilla y de banca en línea '
        'desde los clientes de escritorio, consola, web y móvil.')
    d.h2('Objetivos Específicos')
    for v in ('Describir la base de datos eurekabank en AWS RDS, el acceso a ella por el túnel SSM y los scripts que '
              'crean y cargan sus 15 tablas.',
              'Explicar el backend RESTful, sus siete recursos JAX-RS (AutenticacionRecurso, CuentaRecurso, '
              'TransaccionRecurso, ConversionRecurso, AgenciaRecurso, ComercioRecurso y PagoRecurso) y las rutas que '
              'Payara publica bajo /api al desplegar la aplicación.',
              'Explicar el inicio de sesión con tipo de usuario, el token Bearer con el rol, el filtro que lo valida y '
              'la autorización por rol y por dueño de la cuenta en cada petición, junto con los códigos HTTP de cada error.',
              'Describir la integración en el servidor de las APIs externas Frankfurter y OSRM y de la librería ZXing, '
              'y el pago con código QR como una transacción ACID e idempotente.',
              'Proporcionar guías para el desarrollo de los clientes de escritorio, consola, web y móvil, detallando el '
              'consumo de la API con JSON, el menú según el rol y las pantallas de conversión, agencias y pagos con QR.'):
        d.vineta(v, num=4)


def marco_teorico(d):
    d.h1('MARCO TEÓRICO')
    d.h2('Servicios Web RESTful y JSON')
    d.p('REST (Representational State Transfer) es un estilo de arquitectura para sistemas distribuidos en el que '
        'cada dato o función se expone como un recurso identificado por una URI. El cliente opera sobre esos recursos '
        'con los métodos estándar de HTTP: GET para consultar, POST para crear o ejecutar una operación y PUT para '
        'modificar. Cada petición es independiente (sin estado en el servidor más allá del token de sesión) y lleva '
        'consigo toda la información necesaria para atenderla.')
    d.p('Los datos viajan en JSON (JavaScript Object Notation), un formato de texto ligero de pares nombre-valor que '
        'cualquier lenguaje puede leer y escribir. En lugar del contrato WSDL de SOAP, el servicio publica la lista de '
        'rutas con su método, sus parámetros y el formato del cuerpo; el resultado se indica con los códigos de estado '
        'de HTTP (200 si la operación se completó, 400, 401, 403, 404, 500 o 503 si falló), y el cuerpo de un error '
        'lleva siempre los campos estado, codigo y mensaje.')
    d.h2('Arquitectura SOA')
    d.p('La Arquitectura Orientada a Servicios (SOA) es un enfoque de diseño pensado para que distintas aplicaciones '
        'puedan reutilizar sus componentes a través de interfaces que se comunican en la red. Bajo este esquema, cada '
        'servicio funciona de manera autónoma ejecutando una tarea puntual del negocio, como consultar una cuenta o '
        'registrar un depósito.')
    d.p('Lo verdaderamente valioso de este enfoque es la flexibilidad para conectar herramientas completamente '
        'distintas que se actualizan a su propio ritmo. En este proyecto la comunicación sigue las reglas de REST: '
        'HTTP es el medio que transporta las peticiones, las rutas identifican cada servicio y JSON es el formato '
        'común que entienden por igual la consola, el escritorio, la web y la aplicación Android. De esta forma, la '
        'arquitectura puede adaptarse y responder rápidamente a cualquier cambio en la organización.')
    d.h2('Patrón de Arquitectura Modelo-Vista-Controlador (MVC)')
    d.p('El patrón MVC divide una aplicación en tres componentes principales:')
    d.p('**Modelo:** Representa los datos y la lógica de negocio. En los clientes del proyecto, el modelo agrupa las '
        'clases que guardan la sesión del cajero o del cliente, las cuentas, los movimientos, los resultados de las '
        'transacciones, las conversiones, las agencias con sus rutas, los códigos QR y los pagos recibidos de la API REST.')
    d.p('**Vista:** Se encarga de la presentación de la información al usuario. En este proyecto corresponde a los menús '
        'de la consola, las ventanas Swing, las pantallas de Android y las páginas JSP del cliente web, incluidos los '
        'mapas de agencias y la lectura de códigos QR.')
    d.p('**Controlador:** Actúa como un intermediario, manejando las solicitudes entrantes, interactuando con el modelo '
        'y actualizando las vistas.')
    d.p('Este patrón mejora la separación de responsabilidades, facilitando el mantenimiento y escalabilidad de las '
        'aplicaciones.')
    d.h2('Servidor Payara y JAX-RS')
    d.p('Payara Server es una plataforma de software de grado empresarial diseñada para ejecutar aplicaciones Jakarta '
        'EE (anteriormente Java EE). Derivado de GlassFish, Payara ofrece un entorno robusto para el despliegue de '
        'microservicios y servicios web tradicionales, destacando por su enfoque en la ingeniería de plataformas, alta '
        'disponibilidad y seguridad integrada.')
    d.p('JAX-RS (Jakarta RESTful Web Services) permite exponer clases Java como recursos REST con anotaciones: '
        '@ApplicationPath fija la ruta base, @Path la ruta de cada recurso, @GET, @POST y @PUT el método HTTP, y '
        '@Produces y @Consumes el tipo de contenido. Payara incluye Jersey como implementación de JAX-RS y Yasson '
        'como implementación de JSON-B, que convierte automáticamente los objetos Java en JSON y viceversa. Los filtros '
        '(ContainerRequestFilter) y los mapeadores de excepciones (ExceptionMapper) completan el servicio con la '
        'autenticación y las respuestas de error.')
    d.h2('Base de datos MySQL en AWS RDS y JDBC')
    d.p('MySQL es un sistema gestor de bases de datos relacionales de código abierto. El proyecto utiliza MySQL 8.4 '
        'LTS en Amazon RDS, el servicio administrado de bases de datos relacionales de AWS, con el motor InnoDB, que '
        'admite transacciones y claves foráneas; así, un depósito, una transferencia o un pago con QR actualiza los '
        'saldos y registra los movimientos en una sola operación que se confirma o se revierte por completo. La misma '
        'base la comparten los servidores SOAP (TG.2.1) y REST (TG.2.3) del grupo.')
    d.p('JDBC (Java Database Connectivity) es la API estándar de Java para conectarse a una base de datos y ejecutar '
        'sentencias SQL. El servidor usa el driver mysql-connector-j, sentencias preparadas (PreparedStatement) que '
        'evitan la inyección SQL y la cláusula SELECT … FOR UPDATE para bloquear las cuentas mientras dura una '
        'transacción. Como abrir una conexión nueva hacia la nube es lento, las conexiones se toman de un pool '
        'HikariCP, que las reutiliza y, cuando todas están ocupadas, hace esperar a la petición en lugar de fallar.')
    d.h2('Android y Jetpack Compose')
    d.p('Android es el sistema operativo móvil sobre el que se ejecuta el cliente móvil del proyecto. La aplicación se '
        'desarrolla en Android Studio y se compila con Gradle: la lógica (modelo, servicios y controladores) está '
        'escrita en Java y las pantallas en Kotlin.')
    d.p('Jetpack Compose es el kit de herramientas declarativo de Android para construir interfaces: cada pantalla se '
        'describe con funciones @Composable que se vuelven a dibujar cuando cambia su estado. El cliente móvil llama a '
        'la API REST con la clase estándar HttpURLConnection y lee y escribe el JSON con la librería Gson. El mapa de '
        'agencias se dibuja con osmdroid y los códigos QR se leen con la cámara mediante ZXing Android Embedded.')
    d.h2('Computación en la Nube con AWS')
    d.p('La computación en la nube permite usar servidores, bases de datos y redes de un proveedor bajo demanda, '
        'pagando solo por el tiempo de uso. El proyecto usa Amazon Web Services (AWS) en la región us-east-2 (Ohio): '
        'la base de datos se aloja en Amazon RDS, que se encarga de la instalación, los respaldos y el mantenimiento '
        'del motor, y una instancia EC2 (grupo03-puente-bdd) actúa solo como puente hacia ella.')
    d.p('La instancia RDS es privada y no se puede alcanzar desde internet. Para llegar a ella se usa AWS Systems '
        'Manager Session Manager: el script aws-bdd.ps1 del grupo enciende la EC2 y la RDS y abre un túnel SSM '
        'cifrado que reenvía el puerto 3306 de la RDS al puerto 3307 del computador. Así, el servidor Payara y DBeaver '
        'se conectan a 127.0.0.1:3307 como si la base estuviera en el equipo local, sin abrir puertos públicos.')
    d.imagen_('Bases de datos del grupo en Amazon RDS: grupo03-mysql (MySQL Community) en estado Available',
              FOTO('13_RDS_bases_disponibles.jpg'))
    d.imagen_('Instancia EC2 grupo03-puente-bdd en ejecución, con el rol IAM grupo03-ec2-ssm para Session Manager',
              FOTO('18_EC2_puente_running.jpg'))
    d.h2('Mashup y APIs Externas')
    d.p('Un mashup es una aplicación que combina datos o funciones de varios servicios externos en un solo resultado. '
        'EurekaBank v2 consume la API REST Frankfurter, que publica tasas de cambio diarias en formato JSON, y el '
        'servicio público de OSRM (Open Source Routing Machine), que calcula rutas en auto sobre los datos de '
        'OpenStreetMap con sus alternativas, distancia, duración y pasos.')
    d.p('Estas APIs de datos las llama solo el servidor, con tiempos máximos de espera y códigos de error propios '
        '(EXT-001 y EXT-002, que se responden con el estado HTTP 503), y las tasas se guardan en caché durante 30 '
        'minutos; si la API de tasas no responde, se usa la última tasa obtenida con un aviso. Los clientes reciben el '
        'resultado en el JSON de la API de EurekaBank y solo consumen por su cuenta las teselas de OpenStreetMap, que '
        'son imágenes para dibujar el mapa con Leaflet, osmdroid o JXMapViewer2.')
    d.h2('Autenticación con Token Bearer y Roles')
    d.p('El sistema distingue dos actores. El cajero inicia sesión con la tabla usuario, cuya clave se guarda como hash '
        'SHA-256, y opera sobre cualquier cuenta; el cliente inicia sesión con la tabla usuario_cliente, cuya clave se '
        'guarda con BCrypt, y solo opera sobre sus propias cuentas. Tras cinco intentos fallidos seguidos, el usuario '
        'cliente queda bloqueado cinco minutos (AUTH-004).')
    d.p('Al iniciar sesión, el servidor entrega un token UUID que lleva el rol y caduca tras 30 minutos de '
        'inactividad. Los clientes lo envían en la cabecera HTTP Authorization con el esquema Bearer; un filtro JAX-RS '
        'lo valida antes de llegar al recurso y responde 401 si falta o caducó (AUTH-003). Después, cada operación '
        'comprueba que el rol tenga permiso (AUTH-005, estado 403) y que la cuenta pertenezca al cliente (CTA-001, '
        'estado 404).')
    d.h2('Códigos QR y Transacciones ACID')
    d.p('Un código QR es un código de barras bidimensional que guarda texto. En el proyecto, cada comercio tiene códigos '
        'QR con el contenido EUREKABANK|PAY|<uuid>; el servidor genera su imagen PNG de 300×300 píxeles con la '
        'librería ZXing y la envía en base64 dentro del JSON, y los clientes leen el código con la cámara o desde una '
        'imagen para pagar.')
    d.p('Una transacción ACID es atómica, consistente, aislada y durable: se aplican todos sus cambios o ninguno. El '
        'pago con QR se ejecuta en una sola transacción JDBC que bloquea las dos cuentas con SELECT … FOR UPDATE siempre '
        'en el mismo orden, registra el débito y el crédito y guarda el pago; ante cualquier error se revierte todo. '
        'Además, cada pago lleva una clave de idempotencia generada por el cliente: si el mismo POST /pagos llega dos '
        'veces por un reintento, el servidor devuelve el mismo comprobante sin cobrar de nuevo.')


# =============================================================================================
def requisitos(d):
    d.h1('DESARROLLO DEL APLICATIVO')
    d.h2('Requisitos del Entorno')
    d.p('Antes de seguir los pasos de este capítulo se instalan y configuran en el computador del desarrollador las '
        'siguientes herramientas:')
    for v in ('JDK 21 o superior y Apache Maven (incluido en NetBeans) para compilar el servidor y los clientes Java.',
              'Apache NetBeans 31 con el servidor Payara 7.2026.9 registrado en el puerto HTTP 8080.',
              'AWS CLI 2 y el complemento Session Manager Plugin, con acceso a la cuenta AWS del grupo, para encender '
              'la base de datos y abrir el túnel SSM.',
              'DBeaver Community con la conexión AWS MySQL hacia 127.0.0.1:3307 para ejecutar los scripts de la base de datos.',
              'Android Studio con un emulador o un celular con Android 7.0 (API 24) o superior para el cliente móvil.',
              'curl o Postman para probar las rutas de la API REST sin un cliente.',
              'Conexión a internet en el servidor (APIs Frankfurter y OSRM) y en los clientes gráficos (teselas de OpenStreetMap).'):
        d.vineta(v)
    d.p('Todos los usuarios de prueba tienen la clave MONSTER9: el cajero MONSTER (sucursal 001) y los clientes alan, '
        'juan, eric, edgar y maria; pedro está inactivo, y losandes, laronda y elperno son los dueños de los comercios.')


def base_datos(d):
    d.h2('Base de Datos')
    d.paso_()
    d.p('La base de datos está en Amazon RDS (instancia grupo03-mysql, MySQL 8.4, región us-east-2) y no es pública. En '
        'PowerShell, desde la carpeta PARCIAL2/BDD_NUBE_AWS del repositorio, se inicia sesión en AWS con '
        '.\\aws-bdd.ps1 login, se enciende la base con .\\aws-bdd.ps1 encender mysql y se abre el túnel con '
        '.\\aws-bdd.ps1 tunel mysql. La ventana del túnel se deja abierta mientras se trabaja, porque es la que expone '
        'la RDS en 127.0.0.1:3307. Con el túnel abierto, en DBeaver se crea la conexión AWS MySQL con el host '
        '127.0.0.1, el puerto 3307 y el usuario admin de la RDS; desde ella se ejecutan los scripts con Alt + X. Al '
        'terminar el día se apaga la base con .\\aws-bdd.ps1 apagar mysql (además hay un apagado automático a las 23:00).')
    d.imagen_('Resumen de la instancia RDS grupo03-mysql (db.t4g.micro, us-east-2a) en la consola de AWS',
              FOTO('14_RDS_MySQL_resumen.jpg'))
    d.imagen_('Conectividad y seguridad de grupo03-mysql: puerto 3306 y acceso público deshabilitado',
              FOTO('15_RDS_MySQL_conectividad_seguridad.jpg'))
    d.reusar_('Estado de los recursos con aws-bdd.ps1: EC2 puente en ejecución, agente SSM en línea y RDS disponible', TUNEL)
    d.imagen_('Túnel SSM de aws-bdd.ps1 abierto hacia la RDS grupo03-mysql en 127.0.0.1:3307',
              FOTO('20_Tunel_MySQL_3307.png'))
    d.reusar_('Conexión AWS MySQL de DBeaver hacia 127.0.0.1:3307', DBEAVER)
    d.paso_()
    d.p('Los scripts de la base de datos están en la carpeta 03. BDD/01. SCRIPTS del proyecto y se ejecutan en la '
        'conexión AWS MySQL en el orden 01, 02, 03, 05, 06 y 07. Son los mismos del TG.2.1, porque los dos servidores '
        'comparten la base eurekabank: si ya se cargaron para el servidor SOAP, no se vuelven a ejecutar. El script '
        '01_crea_bd.sql crea la base de datos con el juego de caracteres utf8mb4 y sus 10 tablas base InnoDB: los '
        'catálogos moneda, tipomovimiento y sucursal; la seguridad con empleado, usuario, asignado y logsession; y el '
        'negocio con cliente, cuenta y movimiento. Los nombres de tablas y columnas van en minúsculas porque MySQL en '
        'Linux, como en AWS RDS, distingue mayúsculas; la clave de los empleados se guarda como hash SHA-256 de 64 '
        'caracteres y las restricciones CHECK impiden saldos negativos e importes menores o iguales a cero. Como el '
        'script borra la base si ya existe, en la RDS compartida solo se ejecuta después de avisar al grupo.')
    d.reusar_('Modelo físico de la base de datos eurekabank con sus 15 tablas', MER)
    cod(d, '01_crea_bd.sql', SQL / '01_crea_bd.sql')
    d.paso_()
    d.p('El script 02_carga_datos.sql carga los datos de trabajo: 2 monedas, 10 tipos de movimiento, 7 sucursales, 16 '
        'empleados, 13 usuarios, 12 asignaciones, 20 clientes, 6 cuentas y 38 movimientos, con saldos que coinciden con '
        'la suma de sus movimientos. El cajero principal es MONSTER con la clave MONSTER9, asignado a la sucursal 001 '
        '(Sipan); los usuarios creyes, ediaz y csarmiento están anulados y sirven para probar el error AUTH-002. Por su '
        'extensión, este script no se transcribe: se encuentra completo en la carpeta de scripts del proyecto.')
    d.paso_()
    d.p('El script 03_usuario_app.sql crea el usuario eureka que usa el servidor, con permisos SELECT, INSERT y UPDATE '
        'sobre eurekabank, porque el servidor solo consulta, inserta movimientos, sesiones y pagos y actualiza saldos. '
        'El host es \'%\' y no localhost porque, en AWS, la conexión del servidor llega a la RDS desde la EC2 puente '
        'del túnel. Antes de ejecutarlo se reemplaza la clave por la acordada en el grupo, la misma que después se '
        'coloca en el archivo db.properties del servidor.')
    cod(d, '03_usuario_app.sql', SQL / '03_usuario_app.sql')
    d.paso_()
    d.p('El script 05_usuarios_cliente.sql crea la tabla usuario_cliente de la banca en línea, enlazada al cliente '
        'existente por codigo_cliente, con la clave en BCrypt, el rol, el estado activo y la fecha del último acceso. '
        'Además agrega al cliente JUAN PEREZ (00023) con cuatro cuentas en la sucursal 004 y los usuarios alan, eric, '
        'edgar, juan, pedro (inactivo) y admin. Es idempotente (CREATE TABLE IF NOT EXISTS e INSERT IGNORE), por lo que '
        'volver a ejecutarlo no cambia nada.')
    cod(d, '05_usuarios_cliente.sql', SQL / '05_usuarios_cliente.sql')
    d.paso_()
    d.p('El script 06_pagos_qr.sql agrega los tipos de movimiento 011 (Pago QR, salida) y 012 (Cobro QR, ingreso) y crea '
        'las tablas establecimientos, codigos_qr y pagos. Carga tres comercios con sus cuentas en dólares: Supermercado '
        'Los Andes (activo), Ferretería El Perno (inactivo) y Cafetería La Ronda (activo, con cuatro cobros de la '
        'clienta maria); seis códigos QR de prueba (activos, inactivo, expirado y de un comercio inactivo) y los '
        'usuarios losandes, elperno, laronda y maria. La columna clave_idempotencia de la tabla pagos es única, lo que '
        'impide registrar dos veces el mismo pago.')
    cod(d, '06_pagos_qr.sql', SQL / '06_pagos_qr.sql')
    d.paso_()
    d.p('El script 07_agencias.sql crea la tabla agencias con el código, el nombre, la dirección, el teléfono, el '
        'correo, las coordenadas, el horario, los servicios y el estado de cada agencia. Carga seis agencias activas '
        'en Quito, una inactiva y dos con coordenadas inválidas, que el servidor excluye del mapa y registra en el log.')
    cod(d, '07_agencias.sql', SQL / '07_agencias.sql')
    d.paso_()
    d.p('Para comprobar la carga se ejecutan 04_consultas.sql y 08_consultas_v2.sql, que solo contienen consultas '
        'SELECT. En 08_consultas_v2.sql, la consulta 1 cuenta los registros de las 15 tablas (con la base recién '
        'cargada: moneda 2, tipomovimiento 12, sucursal 7, empleado 16, usuario 13, cliente 25, cuenta 14, '
        'usuario_cliente 10, establecimientos 3, codigos_qr 6, pagos 4 y agencias 9); la consulta 2 debe mostrar '
        'ok_saldo = 1 y ok_contador = 1 en todas las cuentas, y la consulta 3, ok_movimientos = 1 en todos los pagos. '
        'Para reiniciar los datos antes de una ronda de pruebas se vuelven a ejecutar 01, 02, 03, 05, 06 y 07, '
        'avisando antes al grupo porque la base es compartida con el servidor SOAP.')
    d.reusar_('Resultado de 08_consultas_v2.sql en la RDS: conteo de las tablas y cuadre de saldos y pagos', CONSULTAS)


# =============================================================================================
RUTAS = [
    ['RF-01', 'POST', '/autenticacion/login', '{tipo, usuario, clave, equipo}', 'Público'],
    ['RF-02', 'POST', '/autenticacion/cerrar-sesion', 'Cabecera Authorization', 'Ambos'],
    ['RF-03', 'GET', '/cuentas/{cuenta}', '—', 'Ambos'],
    ['RF-04', 'GET', '/cuentas/{cuenta}/movimientos', '—', 'Ambos'],
    ['RF-05', 'POST', '/transacciones/depositos', '{cuenta, importe}', 'Cajero'],
    ['RF-06', 'POST', '/transacciones/retiros', '{cuenta, importe}', 'Cajero'],
    ['RF-07', 'POST', '/transacciones/transferencias', '{cuentaOrigen, cuentaDestino, importe}', 'Ambos'],
    ['RF-08', 'GET', '/cuentas/mias', '—', 'Cliente'],
    ['RF-09', 'GET', '/conversion', '?importe=&origen=&destino=', 'Ambos'],
    ['RF-10', 'GET', '/conversion/saldos', '?destino=', 'Cliente'],
    ['RF-11', 'GET', '/agencias', '—', 'Ambos'],
    ['RF-12', 'GET', '/agencias/{codigo}/ruta', '?lat=&lon=', 'Ambos'],
    ['RF-13', 'GET', '/comercios', '—', 'Cajero'],
    ['RF-13', 'POST', '/comercios/{id}/qr', '—', 'Cajero'],
    ['RF-13', 'PUT', '/qr/{idQr}/estado', '{estado}', 'Cajero'],
    ['RF-14', 'GET', '/qr/{idQr}/imagen', 'imagenQR en base64', 'Cajero'],
    ['RF-15', 'POST', '/pagos/validar', '{contenido}', 'Cliente'],
    ['RF-16', 'POST', '/pagos', '{tokenQR, cuentaOrigen, importe, claveIdempotencia}', 'Cliente'],
    ['RF-17', 'GET', '/pagos/{referencia}', '—', 'Cliente'],
    ['RF-18', 'GET', '/pagos', '—', 'Cliente'],
    ['RF-19', 'GET', '/cobros', '—', 'Ambos'],
]

ERRORES = [
    ['AUTH-001', 'Usuario o contraseña incorrectos', '401'],
    ['AUTH-002', 'El usuario no se encuentra activo', '401'],
    ['AUTH-003', 'Sesión inválida o expirada (token ausente o caducado)', '401'],
    ['AUTH-004', 'Demasiados intentos fallidos; espera de 5 minutos', '401'],
    ['AUTH-005', 'El rol del usuario no permite la operación', '403'],
    ['CTA-001', 'La cuenta no existe o pertenece a otro cliente', '404'],
    ['AGE-001', 'La agencia no existe o no está activa', '404'],
    ['QR-001', 'Código QR inválido o no registrado', '404'],
    ['DATA-001', 'Datos incompletos, JSON mal formado o número inválido', '400'],
    ['CTA-002, MOV-001 a MOV-004', 'Cuenta inactiva, importe inválido, saldo insuficiente, misma cuenta o distinta moneda', '400'],
    ['CNV-001, QR-002, QR-003', 'Moneda no admitida, QR inactivo o expirado, comercio no habilitado', '400'],
    ['EXT-001, EXT-002', 'Servicio de tasas o de rutas no disponible', '503'],
    ['SYS-001', 'Servicio o base de datos no disponible', '500'],
]


def servidor(d):
    s = SRV
    d.h2('Servidor')
    d.paso_()
    d.p('En primer lugar, en NetBeans 31, en la sección de Servicios se crea un servidor, específicamente Payara. Si ya '
        'se registró para el servidor SOAP del TG.2.1, se reutiliza el mismo y se continúa en el paso 4.')
    d.reusar_('Creación de Servidor Payara', PAYARA_NUEVO)
    d.paso_()
    d.p('Se selecciona la versión 7.2026.9, se aceptan los términos de condiciones y se selecciona un directorio donde '
        'instalar el servidor.')
    d.reusar_('Configuración básica del servidor Payara', PAYARA_CONFIG)
    d.paso_()
    d.p('Para terminar la configuración del servidor de Payara se configura un nombre de dominio, un host (en nuestro '
        'caso, loopback) y se cambian los puertos si se desea; el proyecto usa el puerto HTTP 8080.')
    d.paso_()
    d.p('Una vez creado el servidor, se crea un proyecto Java with Maven de tipo Web Application.')
    d.reusar_('Creación de Proyecto Tipo Aplicación Web (Web Application).', WEB_APP)
    d.paso_()
    d.p('Se aplica el nombre del proyecto como “WS_EUREKA_NUBE_JAVA_REST” y se configura el grupo como “ec.edu.monster”. '
        'El nombre incluye NUBE para que el WAR no choque con el servidor REST del primer parcial (TG.1.3), que también '
        'está desplegado en el mismo dominio de Payara; además, puede desplegarse junto al servidor SOAP del TG.2.1 '
        'porque los dos usan la misma base de datos.')
    d.imagen_('Nombre del proyecto WS_EUREKA_NUBE_JAVA_REST y grupo ec.edu.monster', CAP('ide_srv_asistente.png'), ancho=3600000)
    d.paso_()
    d.p('Se selecciona nuestro Servidor Payara creado y Jakarta EE 11 como conjunto de desarrollo de aplicaciones Java.')
    d.reusar_('Selección del Servidor Payara y de Jakarta EE 11', PAYARA_JAKARTA)
    d.p('En el pom.xml las dependencias jakartaee-api 11.0.0 (que incluye JAX-RS, JSON-B y CDI) y '
        'microprofile-config-api 3.1 se declaran con alcance provided, porque Payara ya las incluye. A diferencia del '
        'servidor SOAP, no se necesita Metro: Payara trae Jersey para JAX-RS y Yasson para JSON-B. Se empaquetan '
        'dentro del WAR las librerías que Payara no trae: el driver mysql-connector-j 9.7.0, el pool de conexiones '
        'HikariCP 7.0.2, jbcrypt 0.4 para las claves de los clientes, Gson 2.13.1 para leer el JSON de Frankfurter y '
        'OSRM, y ZXing 3.5.3 (core y javase) para generar la imagen de los códigos QR. El proyecto se compila con Java 21.')
    cod(d, 'pom.xml del servidor', s / 'pom.xml')
    d.paso_()
    d.p('Aplicando el patrón MVC junto a otras capas, se crean los paquetes principales dentro de ec.edu.monster: '
        'controladores.recursos (los siete recursos REST, la configuración de JAX-RS y el mapeador de errores), modelo '
        '(cuenta, empleado, movimiento, cliente de la banca en línea, comercio, código QR, pago, agencia, ruta, tasa de '
        'cambio, rol, estados y códigos de error), vista (objetos que viajan en el JSON: las respuestas RespuestaDto y '
        'las solicitudes Solicitud*Dto), servicios (lógica de negocio, validaciones y transacciones), datos (pool de '
        'conexiones y DAO de las tablas), seguridad (token, sesión con el rol, autorización, hash de claves y '
        'filtros), integracion (clientes de las APIs Frankfurter y OSRM y generador de QR) y pruebas (clases de '
        'verificación con main). Los paquetes modelo, datos, servicios, seguridad e integracion son el mismo núcleo '
        'del servidor SOAP del TG.2.1; solo cambian las clases que dependen del protocolo.')
    d.imagen_('Paquetes del servidor WS_EUREKA_NUBE_JAVA_REST', CAP('ide_srv_paquetes.png'), ancho=2880000)
    d.paso_()
    d.p('Para activar JAX-RS se crea en el paquete controladores.recursos la clase ConfiguracionJaxRs, que extiende '
        'Application y lleva la anotación @ApplicationPath("api"): todos los recursos quedan bajo la ruta base /api. '
        'El archivo WEB-INF/glassfish-web.xml fija la raíz de contexto /WS_EUREKA_NUBE_JAVA_REST sin importar el '
        'nombre del WAR, de modo que la URL base de la API es http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api.')
    cod(d, 'ConfiguracionJaxRs.java', s / J / 'controladores/recursos/ConfiguracionJaxRs.java')
    cod(d, 'glassfish-web.xml del servidor', s / 'src/main/webapp/WEB-INF/glassfish-web.xml')
    d.p('Las rutas de la API cubren los requisitos RF-01 a RF-19. Todas, salvo el inicio de sesión, exigen la cabecera '
        'Authorization: Bearer <token>; la columna Rol indica qué actor puede invocarlas.')
    d.datos('Rutas de la API REST de EurekaBank v2 (base /api)', ['RF', 'Método', 'Ruta', 'Cuerpo / parámetros', 'Rol'],
            RUTAS, [800, 900, 2700, 2904, 1200])
    d.paso_()
    d.p('Se codifican los recursos. Todos inyectan con @Inject los servicios de negocio y el mapeador de respuestas, '
        'y cada método devuelve una respuesta estructurada con estado, código, mensaje y los datos de la operación, '
        'que JSON-B convierte en JSON. AutenticacionRecurso es público: POST /autenticacion/login recibe en el cuerpo '
        'el tipo de usuario (CAJERO o CLIENTE), el usuario, la clave y el nombre del equipo, y devuelve el token, su '
        'fecha de expiración, el rol y los datos del usuario; POST /autenticacion/cerrar-sesion recibe el token en la '
        'cabecera Authorization.')
    cod(d, 'AutenticacionRecurso.java', s / J / 'controladores/recursos/AutenticacionRecurso.java')
    d.p('CuentaRecurso expone GET /cuentas/{cuenta}, GET /cuentas/{cuenta}/movimientos y GET /cuentas/mias, y '
        'TransaccionRecurso expone POST /transacciones/depositos, /retiros y /transferencias. Los recursos protegidos '
        'llevan la anotación @Protegido, que activa el filtro de autenticación del paso siguiente; ese filtro deja la '
        'sesión con el rol en la petición y Parametros.sesion la recupera para entregarla al núcleo, que comprueba el '
        'rol. El empleado de cada movimiento sale de la sesión y nunca del cuerpo de la petición (el cliente opera '
        'como el empleado 9999, Internet).')
    cod(d, 'CuentaRecurso.java', s / J / 'controladores/recursos/CuentaRecurso.java')
    cod(d, 'TransaccionRecurso.java', s / J / 'controladores/recursos/TransaccionRecurso.java')
    d.p('ConversionRecurso expone GET /conversion y GET /conversion/saldos; AgenciaRecurso, GET /agencias y GET '
        '/agencias/{codigo}/ruta; ComercioRecurso reúne las operaciones del cajero sobre comercios y códigos QR (GET '
        '/comercios, POST /comercios/{id}/qr, PUT /qr/{idQr}/estado y GET /qr/{idQr}/imagen) y GET /cobros para los dos '
        'roles; y PagoRecurso las del cliente: POST /pagos/validar, POST /pagos, GET /pagos/{referencia} y GET /pagos. '
        'Los números que llegan en la ruta o en la query se leen como texto con Parametros, para que un valor mal '
        'escrito responda DATA-001 en lugar de un 404 genérico de JAX-RS.')
    cod(d, 'ConversionRecurso.java', s / J / 'controladores/recursos/ConversionRecurso.java')
    cod(d, 'AgenciaRecurso.java', s / J / 'controladores/recursos/AgenciaRecurso.java')
    cod(d, 'ComercioRecurso.java', s / J / 'controladores/recursos/ComercioRecurso.java')
    cod(d, 'PagoRecurso.java', s / J / 'controladores/recursos/PagoRecurso.java')
    cod(d, 'Parametros.java', s / J / 'controladores/recursos/Parametros.java')
    d.p('Los cuerpos de las peticiones se reciben en las clases Solicitud*Dto y CredencialesDto del paquete vista. Las '
        'respuestas son RespuestaDto, cuyos campos que no aplican a la operación quedan nulos y no se envían en el '
        'JSON. RespuestaMapeador arma cada respuesta a partir de los objetos del núcleo con los DTO CuentaDto, '
        'MovimientoDto, ConversionDto, AgenciaDto, RutaDto, EstablecimientoDto, CodigoQRDto, PagoDto y '
        'ResumenCobrosDto; es la misma clase del servidor SOAP, con anotaciones de JSON-B en lugar de JAXB.')
    cod(d, 'RespuestaDto.java', s / J / 'vista/RespuestaDto.java')
    cod(d, 'SolicitudPagoQRDto.java', s / J / 'vista/SolicitudPagoQRDto.java')
    d.paso_()
    d.p('Una clase importante es ManejadorAutenticacion.java (paquete seguridad), que actúa como middleware de los '
        'recursos REST: es un ContainerRequestFilter de JAX-RS con prioridad AUTHENTICATION que lee la cabecera '
        'Authorization: Bearer <token>, lo valida y deja en la petición la sesión del usuario con su rol; si no es '
        'válido, corta la petición con abortWith y responde 401 con el JSON del error AUTH-003. La anotación '
        '@Protegido es un @NameBinding: el filtro solo se ejecuta sobre los recursos que la llevan, por lo que el '
        'inicio de sesión queda público sin configuración adicional en web.xml.')
    cod(d, 'Protegido.java', s / J / 'seguridad/Protegido.java')
    cod(d, 'ManejadorAutenticacion.java', s / J / 'seguridad/ManejadorAutenticacion.java')
    d.p('El manejador se apoya en GestorToken, que emite tokens UUID y administra en memoria las sesiones con su último '
        'acceso: cada validación correcta renueva el plazo y, si la sesión de un cajero caduca, se registra su salida '
        'en la tabla logsession. Cada token guarda un objeto Sesion con el rol (CAJERO o CLIENTE), el código del '
        'empleado (9999 en el caso del cliente) y el código del cliente. La duración del token (30 minutos de '
        'inactividad) y los orígenes web permitidos por el filtro CORS se leen del archivo '
        'microprofile-config.properties; FiltroCors permite a esos orígenes enviar la cabecera Authorization y los '
        'métodos GET, POST y PUT, y responde la consulta previa OPTIONS del navegador.')
    cod(d, 'GestorToken.java', s / J / 'seguridad/GestorToken.java')
    cod(d, 'FiltroCors.java', s / J / 'seguridad/FiltroCors.java')
    cod(d, 'microprofile-config.properties', s / 'src/main/resources/META-INF/microprofile-config.properties')
    d.p('Con la sesión, ServicioAutorizacion aplica las reglas de acceso en cada operación del núcleo: exigir comprueba '
        'que el rol esté entre los permitidos (si no, AUTH-005) y exigirCuentaPropia comprueba que la cuenta pertenezca '
        'al cliente; una cuenta ajena se responde con CTA-001, igual que una inexistente, para no revelar qué cuentas '
        'existen. ServicioAutenticacion atiende el inicio de sesión de los dos actores: el cajero se valida con SHA-256 '
        'y registra la entrada en logsession; el cliente se valida con BCrypt, cinco fallos seguidos lo bloquean cinco '
        'minutos (AUTH-004) y cada ingreso actualiza su último acceso.')
    cod(d, 'Sesion.java', s / J / 'seguridad/Sesion.java')
    cod(d, 'ServicioAutorizacion.java', s / J / 'seguridad/ServicioAutorizacion.java')
    cod(d, 'ServicioAutenticacion.java', s / J / 'servicios/ServicioAutenticacion.java')
    d.paso_()
    d.p('Los errores viajan como JSON con los campos estado (ERROR), codigo y mensaje, y con el código de estado HTTP '
        'que corresponde a cada situación. El núcleo lanza ExcepcionServicio con un CodigoError, y MapeadorExcepciones '
        '(un ExceptionMapper de JAX-RS) la convierte en la respuesta HTTP; también transforma un JSON mal formado en '
        'DATA-001 y cualquier falla no controlada en SYS-001, de modo que el cliente nunca recibe una página de error '
        'HTML. ManejadorAutenticacion usa el mismo método para responder cuando rechaza el token.')
    d.datos('Códigos de error y estado HTTP de la API REST', ['Código', 'Situación', 'HTTP'],
            ERRORES, [2400, 5104, 1000])
    cod(d, 'CodigoError.java', s / J / 'modelo/CodigoError.java')
    cod(d, 'ExcepcionServicio.java', s / J / 'servicios/ExcepcionServicio.java')
    cod(d, 'MapeadorExcepciones.java', s / J / 'controladores/recursos/MapeadorExcepciones.java')
    d.paso_()
    d.p('Ahora se completa el acceso a la base de datos en la nube. ConexionBD es un singleton que lee el archivo '
        'db.properties (URL JDBC hacia 127.0.0.1:3307, usuario y clave) y mantiene un pool HikariCP de hasta 10 '
        'conexiones: cada llamada entrega una conexión del pool que vuelve a él al cerrarla, porque cada transacción '
        'necesita la suya. Si el túnel todavía no está abierto, la aplicación se despliega igual y responde SYS-001 '
        '(HTTP 500) hasta que la base esté disponible. El archivo db.properties no se sube al repositorio: se copia de '
        'db.properties.example y se coloca la clave del usuario eureka.')
    cod(d, 'db.properties.example', s / 'src/main/resources/db.properties.example')
    d.p('Las clases DAO del paquete datos ejecutan las sentencias SQL con PreparedStatement: UsuarioDao y '
        'UsuarioClienteDao buscan al cajero y al cliente, LogSesionDao registra el ingreso y la salida de cada sesión '
        'del cajero, CuentaDao consulta, bloquea (SELECT … FOR UPDATE) y actualiza las cuentas y comprueba a quién '
        'pertenecen, MovimientoDao lista e inserta los movimientos, y AgenciaDao, ComercioDao y PagoDao atienden las '
        'agencias, los comercios con sus códigos QR y los pagos.')
    cod(d, 'ConexionBD.java', s / J / 'datos/ConexionBD.java')
    cod(d, 'CuentaDao.java', s / J / 'datos/CuentaDao.java')
    d.p('ServicioTransaccion ejecuta cada depósito, retiro o transferencia como una transacción: valida los datos con '
        'ServicioValidacion, comprueba el rol, bloquea las cuentas, actualiza el saldo y el contador, registra los '
        'movimientos con el empleado de la sesión y confirma; ante cualquier error revierte todo. En las '
        'transferencias bloquea las dos cuentas siempre en orden de código para evitar bloqueos mutuos. El depósito y '
        'el retiro son exclusivos del cajero, y el cliente solo puede transferir desde una cuenta propia.')
    cod(d, 'ServicioTransaccion.java', s / J / 'servicios/ServicioTransaccion.java')
    d.paso_()
    d.p('En el paquete integracion se programan los servicios externos. FrankfurterClient consulta la tasa de cambio en '
        'https://api.frankfurter.dev/v2/rate/{origen}/{destino} con tiempos máximos de 10 s para conectar y 15 s por '
        'petición; una moneda no admitida responde CNV-001 y cualquier otro fallo, EXT-001. ServicioConversion '
        'orquesta la conversión: si las monedas son iguales no llama a la API, guarda cada tasa en caché durante 30 '
        'minutos y, si la API falla, usa la última tasa conocida con una advertencia. OsrmClient pide a OSRM la ruta en '
        'auto con alternativas y pasos, obtiene la línea simplificada y traduce las maniobras al español; '
        'ServicioAgencia lista las agencias activas con coordenadas válidas y marca la alternativa más rápida y la más '
        'corta. GeneradorQR crea con ZXing la imagen PNG de 300×300 del contenido EUREKABANK|PAY|<uuid> y la devuelve '
        'en base64.')
    cod(d, 'FrankfurterClient.java', s / J / 'integracion/FrankfurterClient.java')
    cod(d, 'ServicioConversion.java', s / J / 'servicios/ServicioConversion.java')
    cod(d, 'ServicioAgencia.java', s / J / 'servicios/ServicioAgencia.java')
    cod(d, 'GeneradorQR.java', s / J / 'integracion/GeneradorQR.java')
    d.paso_()
    d.p('ServicioPagoQR implementa la validación y el pago con código QR. validarQR acepta el contenido completo o solo '
        'el UUID y devuelve el código con su comercio, o los errores QR-001, QR-002 y QR-003. pagarQR se ejecuta en una '
        'sola transacción JDBC con la clase Transacciones: primero busca un pago con la misma clave de idempotencia y, '
        'si existe, devuelve ese comprobante; luego valida el QR y la cuenta del cliente, bloquea las dos cuentas con '
        'FOR UPDATE en orden de código, comprueba el estado, la moneda y el saldo, registra el movimiento 011 en la '
        'cuenta del cliente y el 012 en la del comercio, actualiza los saldos y contadores e inserta el pago COMPLETADO '
        'con su referencia. Ante cualquier error hace rollback de todo, incluido un débito ya registrado. '
        'ServicioComercio atiende la administración de comercios y códigos QR del cajero.')
    cod(d, 'Transacciones.java', s / J / 'servicios/Transacciones.java')
    cod(d, 'ServicioPagoQR.java', s / J / 'servicios/ServicioPagoQR.java')
    d.paso_()
    d.p('Con el túnel SSM abierto, se ejecuta el proyecto en el servidor Payara (puerto 8080) desde NetBeans o se '
        'despliega el WAR con asadmin deploy --force=true target\\WS_EUREKA_NUBE_JAVA_REST.war. En '
        'http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/ se muestra la tabla de rutas de la API. Para comprobar el '
        'servicio sin un cliente se inicia sesión con curl o Postman enviando POST /api/autenticacion/login con el '
        'cuerpo {"tipo":"CLIENTE","usuario":"alan","clave":"MONSTER9"}, y con el token recibido se consulta GET '
        '/api/cuentas/mias con la cabecera Authorization: Bearer <token>; sin la cabecera, la misma ruta responde 401 '
        'con AUTH-003. Las clases del paquete pruebas, por ejemplo PruebaInicioSesion, PruebaRoles, '
        'PruebaConversionREST, PruebaAgenciasRutas y PruebaPagoQR, se ejecutan con Run File, comprueban el código de '
        'error y el código HTTP de cada respuesta y terminan con el mensaje PRUEBA APROBADA.')
    d.imagen_('Servidor WS_EUREKA_NUBE_JAVA_REST en ejecución con la tabla de rutas de la API',
              CAP('srv_01_rutas.jpg'))
    d.imagen_('Inicio de sesión y consulta de mis cuentas con el token Bearer desde curl',
              CAP('srv_02_curl.png'))
    d.imagen_('Ejecución de PruebaPagoQR en la terminal contra el servidor desplegado con el resultado PRUEBA APROBADA',
              CAP('srv_03_prueba_pago_qr.png'), ancho=4680000)


# =============================================================================================
def consola(d):
    c = CON
    d.h2('Cliente Consola')
    d.paso_()
    d.p('Para el cliente consola se usó NetBeans. Se crea un nuevo proyecto con la categoría Java with Maven y el tipo '
        'de proyecto Java Application.')
    d.reusar_('Creación del proyecto Java Application con Maven', JAVA_APP)
    d.paso_()
    d.p('Se asigna el nombre Eureka_ClienteConsola_Nube_REST_GR3, se selecciona como ubicación la carpeta 04. CLICON y '
        'se configura el Group Id ec.edu.monster.')
    d.imagen_('Nombre Eureka_ClienteConsola_Nube_REST_GR3 y Group Id ec.edu.monster del cliente consola', CAP('ide_con_asistente.png'), ancho=3600000)
    d.paso_()
    d.p('Una vez creado el proyecto se generan los paquetes donde se colocarán los archivos con código fuente: '
        'ec.edu.monster.servicio (acceso a la API REST), ec.edu.monster.modelo, ec.edu.monster.vista, '
        'ec.edu.monster.controlador, ec.edu.monster.util y ec.edu.monster.pruebas.')
    d.imagen_('Paquetes del cliente consola Eureka_ClienteConsola_Nube_REST_GR3', CAP('ide_con_paquetes.png'), ancho=2880000)
    d.paso_()
    d.p('En el archivo pom.xml se agrega solo la dependencia Gson 2.13.1, que lee y escribe el JSON. Las peticiones HTTP '
        'se hacen con java.net.http.HttpClient, incluido en el JDK, por lo que, a diferencia del cliente SOAP, no se '
        'necesita Metro ni ninguna librería de servicios web. La consola tampoco necesita librerías de mapas ni de QR: '
        'la ruta se muestra como texto y el código QR se pega como token. El proyecto se compila con Java 21 y la clase '
        'principal ec.edu.monster.Eureka_ClienteConsola_Nube_REST_GR3 se indica en la propiedad exec.mainClass.')
    cod(d, 'pom.xml del cliente consola', c / 'pom.xml')
    d.paso_()
    d.p('El paquete servicio contiene ContratoRESTEureka, el espejo del JSON que devuelve la API (las clases que Gson '
        'llena por nombre de campo, iguales a RespuestaDto del servidor), y ClienteRESTEureka, la única clase que '
        'conoce HTTP, JSON y las rutas: arma cada petición, envía el token en la cabecera Authorization: Bearer, guarda '
        'la sesión activa con el rol y convierte las respuestas en objetos del modelo y los errores JSON {estado, '
        'codigo, mensaje} en ErrorServicioModelo. Usa HTTP/1.1, 8 s para conectar y 30 s por respuesta, no sigue '
        'redirecciones para no enviar el token a otro host y no reintenta las operaciones que escriben. Tiene los '
        'mismos métodos que ClienteWSEureka de la consola SOAP, por lo que los controladores y las vistas no cambian. '
        'La URL base se toma de la propiedad -Dservidor.url o, si no se indica, del archivo '
        'src/main/resources/servidor.properties (http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api).')
    cod(d, 'ContratoRESTEureka.java', c / J / 'servicio/ContratoRESTEureka.java')
    cod(d, 'ClienteRESTEureka.java', c / J / 'servicio/ClienteRESTEureka.java')
    cod(d, 'servidor.properties', c / 'src/main/resources/servidor.properties')
    d.paso_()
    d.p('El paquete modelo contiene clases simples con los datos que maneja la consola: SesionModelo (token, '
        'expiración, rol y datos del usuario), LoginModelo, CuentaModelo, MisCuentasModelo, MovimientoModelo, '
        'TransaccionModelo, ResultadoTransaccionModelo, ConversionModelo, SaldosConvertidosModelo, AgenciaModelo, '
        'RutaModelo, EstablecimientoModelo, CodigoQRModelo, QRValidadoModelo, PagoModelo, CobrosModelo, '
        'ErrorServicioModelo (código y mensaje del error JSON) y TipoTransaccion (depósito, retiro y transferencia). '
        'El paquete util contiene EntradaUtil, que valida los datos ingresados por teclado: textos, clave, opciones, '
        'importes y confirmaciones.')
    d.paso_()
    d.p('El paquete vista muestra el inicio de sesión con el selector 1. Cajero / 2. Cliente, el menú según el rol '
        '(ventanilla para el cajero y banca en línea para el cliente), las consultas, las transacciones, la '
        'conversión, las agencias con su ruta y los comercios y pagos con QR; MensajesVista presenta los títulos, '
        'recuadros y errores en colores y quita las tildes que la consola no muestra bien. Se muestran la vista de '
        'acceso, el menú, las transacciones y el pago con QR; las demás siguen la misma estructura.')
    cod(d, 'LoginVista.java', c / J / 'vista/LoginVista.java')
    cod(d, 'MenuVista.java', c / J / 'vista/MenuVista.java')
    cod(d, 'TransaccionVista.java', c / J / 'vista/TransaccionVista.java')
    cod(d, 'PagoQRVista.java', c / J / 'vista/PagoQRVista.java')
    d.paso_()
    d.p('El paquete controlador conecta las vistas con el cliente REST y valida los datos antes de enviarlos: '
        'LoginControlador, CuentaControlador, TransaccionControlador, ConversionControlador, AgenciaControlador y '
        'PagoQRControlador, que además guarda la imagen PNG del código QR en un archivo y genera la clave de '
        'idempotencia de cada pago. La clase principal Eureka_ClienteConsola_Nube_REST_GR3 inicia la vista de acceso.')
    cod(d, 'LoginControlador.java', c / J / 'controlador/LoginControlador.java')
    cod(d, 'TransaccionControlador.java', c / J / 'controlador/TransaccionControlador.java')
    cod(d, 'PagoQRControlador.java', c / J / 'controlador/PagoQRControlador.java')
    d.paso_()
    d.p('Con el túnel SSM abierto y el servidor WS_EUREKA_NUBE_JAVA_REST desplegado en Payara, se ejecuta el cliente con '
        'Run Project o con mvn clean package exec:java. En el inicio de sesión se elige 1. Cajero (usuario MONSTER) o 2. '
        'Cliente (por ejemplo alan o juan), con la clave MONSTER9. El menú del cajero permite consultar cuentas y '
        'movimientos, registrar depósitos, retiros y transferencias, convertir monedas, ver las agencias y su ruta, '
        'administrar comercios y códigos QR (generar, activar o desactivar y guardar la imagen PNG) y ver los cobros de '
        'todos los comercios; el del cliente muestra sus cuentas y totales, los movimientos, la transferencia desde una '
        'cuenta propia, la conversión de importes y de saldos, las agencias y su ruta, el pago con QR pegando el token, '
        'el historial, el comprobante y los cobros recibidos.')
    for titulo, cap in (
            ('Inicio de sesión del cliente consola con el selector Cajero / Cliente', 'con_01_login.png'),
            ('Menú de ventanilla del cajero y registro de una transacción en el cliente consola', 'con_02_deposito.png'),
            ('Consulta de cuenta y movimientos en el cliente consola', 'con_03_movimientos.png'),
            ('Menú de banca en línea del cliente en el cliente consola', 'con_04_menu_cliente.png'),
            ('Conversión de moneda y saldos en otra moneda en el cliente consola', 'con_05_conversion.png'),
            ('Tabla de agencias y ruta con sus pasos en el cliente consola', 'con_06_ruta.png'),
            ('Generación del código QR y archivo PNG guardado por el cajero en el cliente consola', 'con_07_qr.png'),
            ('Pago con código QR y comprobante en el cliente consola', 'con_08_pago_qr.png')):
        d.imagen_(titulo, CAP(cap), ancho=3960000)


# =============================================================================================
def escritorio(d):
    e = ESC
    d.h2('Cliente de Escritorio')
    d.p('El cliente de escritorio se desarrolló en Java Swing y consume la API REST del servidor con HttpClient y Gson. '
        'Su estructura separa las pantallas, los controladores, el acceso a la API y los datos de sesión, y es la misma '
        'del escritorio SOAP del TG.2.1: solo cambia el paquete servicio. El usuario elige si ingresa como cajero o como '
        'cliente y ve un menú de tarjetas según su rol: el cajero consulta cuentas y movimientos, registra depósitos, '
        'retiros y transferencias, convierte monedas, ve las agencias en un mapa y administra comercios y códigos QR; el '
        'cliente consulta sus cuentas, transfiere desde una cuenta propia, convierte importes y saldos, calcula la ruta '
        'a una agencia y paga con código QR.')
    d.paso_()
    d.p('En NetBeans se selecciona File > New Project > Java with Maven > Java Application con los siguientes valores:')
    for v in ('Project Name: Eureka_ClienteEscritorio_Nube_REST_GR3', 'Group Id: ec.edu.monster',
              'Artifact Id: Eureka_ClienteEscritorio_Nube_REST_GR3', 'Package: ec.edu.monster'):
        d.vineta(v)
    d.p('El proyecto utiliza Java 21, según la propiedad maven.compiler.release del pom.xml.')
    d.imagen_('Creación del proyecto Eureka_ClienteEscritorio_Nube_REST_GR3', CAP('ide_esc_asistente.png'), ancho=3600000)
    d.paso_()
    d.p('La URL de la API se configura en el archivo src/main/resources/servidor.properties, con /api al final, que '
        'junto a las carpetas fuentes (tipografía Plus Jakarta Sans) e imagenes (fotoLogin.jpg de la pantalla de '
        'acceso) forma los recursos del proyecto.')
    cod(d, 'servidor.properties del cliente de escritorio', e / 'src/main/resources/servidor.properties')
    d.paso_()
    d.p('En el pom.xml se agregan las dependencias Gson 2.13.1, que lee y escribe el JSON de la API; jxmapviewer2 2.8, '
        'que dibuja el mapa de agencias con las teselas de OpenStreetMap; y javase 3.5.3 de ZXing, que lee en la PC el '
        'código QR de una imagen. Las peticiones se hacen con java.net.http.HttpClient del JDK. La clase principal '
        'ec.edu.monster.Eureka_ClienteEscritorio_Nube_REST_GR3 se indica en la propiedad exec.mainClass.')
    d.imagen_('Dependencias del cliente de escritorio en el pom.xml: Gson, JXMapViewer2 y ZXing', CAP('ide_esc_pom.png'), ancho=3240000)
    cod(d, 'pom.xml del cliente de escritorio', e / 'pom.xml')
    d.paso_()
    d.p('Se ejecuta Clean and Build desde NetBeans o mvn clean compile en la terminal del proyecto. Maven descarga Gson, '
        'JXMapViewer2 y ZXing y compila el cliente; no hay clases generadas porque la forma del JSON ya está escrita en '
        'ContratoRESTEureka.')
    d.paso_()
    d.p('En src/main/java se crean los paquetes ec.edu.monster.controlador, ec.edu.monster.modelo, '
        'ec.edu.monster.servicio, ec.edu.monster.vista y ec.edu.monster.pruebas.')
    d.imagen_('Paquetes del cliente de escritorio Eureka_ClienteEscritorio_Nube_REST_GR3', CAP('ide_esc_paquetes.png'), ancho=2880000)
    d.paso_()
    d.p('En el paquete servicio se colocan ContratoRESTEureka y ClienteRESTEureka, los mismos del cliente de consola con '
        'dos diferencias: los mensajes van con tildes porque Swing sí las muestra, y la ruta conserva los puntos de cada '
        'alternativa y el origen, que el escritorio necesita para dibujarla en el mapa (la consola solo cuenta los '
        'puntos). También está LectorQR, que decodifica con ZXing la imagen del código QR elegida en la PC. El paquete '
        'modelo contiene SesionModelo, que guarda el token, su expiración, el rol y los datos del usuario, TipoUsuario '
        '(CAJERO o CLIENTE) y las clases de cuentas, movimientos, transacciones, conversiones, agencias, rutas, '
        'comercios, códigos QR y pagos.')
    cod(d, 'SesionModelo.java', e / J / 'modelo/SesionModelo.java')
    cod(d, 'TipoUsuario.java', e / J / 'modelo/TipoUsuario.java')
    cod(d, 'LectorQR.java', e / J / 'servicio/LectorQR.java')
    d.paso_()
    d.p('En el paquete vista se crean las pantallas Swing, que se muestran dentro de una única Ventana: LoginVista (con '
        'el selector Cajero / Cliente), MenuVista (tarjetas según el rol), CuentaVista, MisCuentasVista, '
        'TransaccionVista, ConversionVista, AgenciaVista, ComercioVista (imagen del QR en un JLabel y opción de '
        'guardarla en PNG), PagoQRVista y PagosVista (historial, comprobante y cobros). MapaAgencias dibuja con '
        'JXMapViewer2 las teselas de OpenStreetMap, que guarda en %USERPROFILE%\\.eurekabank\\teselas, los marcadores '
        'pulsables de las agencias y la ruta que devuelve el servidor. Todas usan la identidad visual Azul de Tema '
        '(colores y fuente Plus Jakarta Sans), los componentes reutilizables de Componentes y ComponentesNube y los '
        'iconos de Iconos. Se muestran la vista de acceso, el mapa y la del pago con QR; las demás siguen la misma '
        'estructura.')
    cod(d, 'LoginVista.java (escritorio)', e / J / 'vista/LoginVista.java')
    cod(d, 'MapaAgencias.java (escritorio)', e / J / 'vista/MapaAgencias.java')
    cod(d, 'PagoQRVista.java (escritorio)', e / J / 'vista/PagoQRVista.java')
    d.paso_()
    d.p('En el paquete controlador se crean los controladores que responden a los eventos de las vistas: '
        'LoginControlador, MenuControlador, CuentaControlador, TransaccionControlador, ConversionControlador, '
        'AgenciaControlador, ComercioControlador, PagoQRControlador y PagosControlador. Extienden ControladorBase, que '
        'ejecuta las llamadas HTTP en un hilo secundario y devuelve el resultado a la ventana con '
        'SwingUtilities.invokeLater para no bloquear la interfaz. Si el servidor responde AUTH-003, se vuelve al inicio '
        'de sesión. PagoQRControlador genera la clave de idempotencia al preparar la confirmación y la reutiliza si se '
        'reintenta el pago, para que no se cobre dos veces.')
    cod(d, 'ControladorBase.java (escritorio)', e / J / 'controlador/ControladorBase.java')
    cod(d, 'LoginControlador.java (escritorio)', e / J / 'controlador/LoginControlador.java')
    cod(d, 'TransaccionControlador.java (escritorio)', e / J / 'controlador/TransaccionControlador.java')
    cod(d, 'PagoQRControlador.java (escritorio)', e / J / 'controlador/PagoQRControlador.java')
    d.paso_()
    d.p('La clase principal es Eureka_ClienteEscritorio_Nube_REST_GR3: su método main abre la Ventana con la vista de '
        'acceso. En el pom.xml esta clase aparece en la propiedad exec.mainClass '
        '(ec.edu.monster.Eureka_ClienteEscritorio_Nube_REST_GR3).')
    d.paso_()
    d.p('Primero se abre el túnel SSM hacia la base de datos y se confirma que el servidor WS_EUREKA_NUBE_JAVA_REST esté '
        'desplegado en Payara. Después se ejecuta el proyecto de escritorio desde NetBeans o con mvn clean package '
        'exec:java. La secuencia de uso es:')
    for v in ('Elegir el tipo de usuario (Cajero o Cliente) e ingresar el usuario y la contraseña.',
              'Esperar la respuesta de POST /autenticacion/login, que devuelve el token y el rol.',
              'Elegir en el menú de tarjetas la operación: consultas y transacciones, conversión, agencias, comercios y '
              'códigos QR (cajero) o pagos con QR (cliente).',
              'Ingresar los datos que pide cada pantalla, por ejemplo el número de cuenta de 8 dígitos, el importe, las '
              'monedas o el punto de origen de la ruta.',
              'Para pagar con QR, elegir la imagen del código o pegar su contenido, revisar el comercio, elegir la cuenta, '
              'ingresar el importe y confirmar la operación.',
              'Revisar el comprobante, el resultado o el mensaje de error en la ventana.'):
        d.vineta(v)
    d.p('Las credenciales para acceder son: cajero MONSTER y clientes alan, juan o eric, todos con la clave MONSTER9.')
    d.p('Las cuentas de prueba del cajero son 00100001, 00100002, 00200001, 00200002 y 00200003, que están activas, y '
        '00300001, que está cancelada; el cliente juan tiene activas las cuentas 00400001, 00400002 y 00400003 y '
        'cancelada la 00400004. Una transferencia o un pago solo se permite entre cuentas de la misma moneda, y el token '
        'QR de prueba 11111111-1111-4111-8111-111111111111 corresponde al Supermercado Los Andes.')
    for titulo, cap in (
            ('Inicio de sesión del cliente de escritorio con el selector Cajero / Cliente', 'esc_01_login.png'),
            ('Menú de tarjetas del cajero en el cliente de escritorio', 'esc_02_menu_cajero.png'),
            ('Consulta de cuenta y movimientos en el cliente de escritorio', 'esc_03_movimientos.png'),
            ('Registro de transacciones con comprobante en el cliente de escritorio', 'esc_04_deposito.png'),
            ('Menú de banca en línea del cliente en el cliente de escritorio', 'esc_05_menu_cliente.png'),
            ('Conversión de moneda y saldos en otra moneda en el cliente de escritorio', 'esc_06_conversion.png'),
            ('Mapa de agencias con la ruta dibujada en el cliente de escritorio', 'esc_07_mapa.png'),
            ('Administración de comercios con la imagen del código QR en el cliente de escritorio', 'esc_08_comercios_qr.png'),
            ('Pago con código QR y comprobante en el cliente de escritorio', 'esc_09_pago_qr.png'),
            ('Historial de pagos en el cliente de escritorio', 'esc_10_historial.png')):
        d.imagen_(titulo, CAP(cap), ancho=4500000)


# =============================================================================================
def movil(d):
    m = MOV
    d.h2('Cliente Móvil')
    d.p('El cliente móvil es una aplicación Android nativa desarrollada en Android Studio. Sigue el mismo patrón MVC que '
        'los demás clientes: las clases de modelo, servicio y controlador están en Java y las pantallas en Kotlin con '
        'Jetpack Compose. Consume la API REST enviando peticiones HTTP con JSON y ofrece el mismo inicio de sesión con '
        'selector y el mismo menú por rol que el cliente de escritorio: consultas y transacciones, mis cuentas, '
        'conversión, agencias en un mapa osmdroid con la ubicación GPS, administración de comercios con la imagen del '
        'QR, pago con QR leyendo el código con la cámara, historial, comprobante y cobros.')
    d.paso_()
    d.p('En Android Studio se selecciona File > New > New Project y la plantilla Empty Activity, que utiliza Jetpack Compose.')
    d.reusar_('Creación del proyecto en Android Studio', ANDROID_NUEVO)
    d.paso_()
    d.p('Se configura el proyecto con los siguientes valores:')
    for v in ('Nombre: Eureka_ClienteMovil_Nube_REST_GR3', 'Paquete (namespace): ec.edu.monster',
              'Identificador de la aplicación (applicationId): ec.edu.monster.cliente_movil_eureka_nube_rest, distinto '
              'del cliente SOAP para poder instalar las dos aplicaciones en el mismo dispositivo',
              'SDK mínimo: API 24; compileSdk y targetSdk: 37',
              'Lenguaje de configuración de compilación: Kotlin DSL (build.gradle.kts)'):
        d.vineta(v)
    d.imagen_('Configuración del proyecto Eureka_ClienteMovil_Nube_REST_GR3 en Android Studio', CAP('ide_mov_config.png'), ancho=3960000)
    d.paso_()
    d.p('En el archivo app/build.gradle.kts se habilitan Compose y BuildConfig, se crea el campo URL_SERVIDOR con la '
        'dirección de la API y se agregan las librerías Gson (JSON), osmdroid (mapa de agencias) y ZXing Android '
        'Embedded (lectura del QR con la cámara). El valor de URL_SERVIDOR se toma de la propiedad servidor.url del '
        'archivo gradle.properties; si no existe se usa http://10.0.2.2:8080/WS_EUREKA_NUBE_JAVA_REST/api, que es la '
        'dirección con la que el emulador de Android llega al localhost del computador. Las versiones del plugin de '
        'Android, Kotlin, Compose, osmdroid 6.1.20 y ZXing Android Embedded 4.3.0 se centralizan en '
        'gradle/libs.versions.toml.')
    cod(d, 'app/build.gradle.kts', m / 'app/build.gradle.kts')
    cod(d, 'gradle.properties', m / 'gradle.properties')
    cod(d, 'gradle/libs.versions.toml', m / 'gradle/libs.versions.toml')
    d.paso_()
    d.p('En AndroidManifest.xml se declaran los permisos INTERNET, ACCESS_LOCAL_NETWORK (Android 17 o superior bloquea '
        'la red local sin él), ACCESS_NETWORK_STATE, CAMERA (lectura del código QR) y ACCESS_FINE_LOCATION y '
        'ACCESS_COARSE_LOCATION (ubicación para la ruta), la configuración de seguridad de red y las once actividades: '
        'LoginActivity (pantalla inicial), MenuActivity, CuentaActivity, TransaccionActivity, MisCuentasActivity, '
        'ConversionActivity, AgenciaActivity, ComercioActivity, PagoQRActivity, PagosActivity y CobrosActivity. Las '
        'actividades declaran configChanges para que, al girar o redimensionar la pantalla, la vista se reorganice sin '
        'perder los datos escritos.')
    cod(d, 'AndroidManifest.xml', m / 'app/src/main/AndroidManifest.xml')
    d.p('Como la API se publica por HTTP, el archivo res/xml/network_security_config.xml permite tráfico sin cifrar solo '
        'hacia 10.0.2.2 y localhost. La compilación debug usa src/debug/res/xml/network_security_config.xml, que permite '
        'HTTP hacia cualquier dirección para probar con el emulador o con un celular físico.')
    cod(d, 'network_security_config.xml (main)', m / 'app/src/main/res/xml/network_security_config.xml')
    cod(d, 'network_security_config.xml (debug)', m / 'app/src/debug/res/xml/network_security_config.xml')
    d.paso_()
    d.p('Dentro de ec.edu.monster se crean los paquetes del patrón MVC: modelo, servicio, controlador y vista.')
    d.reusar_('Paquetes del cliente móvil Eureka_ClienteMovil_Nube_REST_GR3', ANDROID_PAQUETES)
    d.paso_()
    d.p('El paquete servicio contiene el acceso al servidor. ClienteRest centraliza el transporte: abre la conexión con '
        'HttpURLConnection (HTTP/1.1, 8 s para conectar y 30 s para la respuesta, sin seguir redirecciones), agrega la '
        'cabecera Authorization: Bearer cuando hay sesión, envía el cuerpo en JSON con Gson y convierte las respuestas '
        'de error en ErrorServicioModelo con su código (por ejemplo AUTH-001, AUTH-003, AUTH-005, CTA-001, MOV-002 o '
        'QR-002); si la respuesta no es JSON, por ejemplo la página HTML de un proxy, informa el código HTTP. '
        'AutenticacionRestService, CuentaRestService, TransaccionRestService, ConversionRestService, AgenciaRestService '
        'y PagoQRRestService arman la ruta y el cuerpo de cada operación, y MapeoRest convierte el JSON de la respuesta '
        'en objetos del modelo. PagoQRRestService decodifica la imagen del QR que llega en base64.')
    cod(d, 'ClienteRest.java', m / JM / 'servicio/ClienteRest.java')
    cod(d, 'MapeoRest.java', m / JM / 'servicio/MapeoRest.java')
    cod(d, 'AutenticacionRestService.java', m / JM / 'servicio/AutenticacionRestService.java')
    cod(d, 'CuentaRestService.java', m / JM / 'servicio/CuentaRestService.java')
    cod(d, 'TransaccionRestService.java', m / JM / 'servicio/TransaccionRestService.java')
    cod(d, 'PagoQRRestService.java', m / JM / 'servicio/PagoQRRestService.java')
    d.paso_()
    d.p('El paquete modelo contiene SesionModelo, que guarda el token, su expiración, el rol y los datos del usuario y se '
        'envía entre pantallas, y las clases que representan los datos enviados y recibidos del servidor: CuentaModelo, '
        'MisCuentasModelo, TotalMonedaModelo, MovimientoModelo, TransaccionModelo, ResultadoTransaccionModelo, '
        'ConversionModelo, SaldoConvertidoModelo, SaldosConvertidosModelo, AgenciaModelo, RutaModelo, AlternativaModelo, '
        'PuntoModelo, PasoModelo, EstablecimientoModelo, CodigoQRModelo, QRValidadoModelo, PagoQRModelo, PagoModelo, '
        'CobrosModelo, ErrorServicioModelo y TipoTransaccion.')
    d.paso_()
    d.p('Los controladores reciben las acciones de la vista y extienden ControladorBase, que ejecuta las llamadas HTTP en '
        'un hilo secundario, porque Android no permite operaciones de red en el hilo de la interfaz, y devuelve el '
        'resultado a la pantalla con un Handler; descarta la respuesta si la pantalla ya se cerró. Si el servidor '
        'responde AUTH-003, se regresa al inicio de sesión. MenuControlador arma las opciones del menú según el rol '
        '(OpcionMenu) y cierra la sesión, y Validacion revisa las cuentas, los importes, las monedas y las coordenadas '
        'con las mismas reglas del servidor. AgenciaControlador toma el origen de la ruta del GPS, de un toque en el '
        'mapa, de un punto conocido de Quito o de lo que se escribe a mano, y PagoQRControlador genera una sola vez la '
        'clave de idempotencia de cada pago y la conserva si hay que reintentar.')
    cod(d, 'ControladorBase.java (móvil)', m / JM / 'controlador/ControladorBase.java')
    cod(d, 'LoginControlador.java (móvil)', m / JM / 'controlador/LoginControlador.java')
    cod(d, 'TransaccionControlador.java (móvil)', m / JM / 'controlador/TransaccionControlador.java')
    cod(d, 'PagoQRControlador.java (móvil)', m / JM / 'controlador/PagoQRControlador.java')
    d.paso_()
    d.p('Las pantallas se construyen con Jetpack Compose. Tema.kt define la paleta de colores y la tipografía Plus '
        'Jakarta Sans, y Componentes.kt reúne los elementos reutilizables (barra superior, tarjetas, campos, selectores, '
        'botones, alertas y diálogo de confirmación). Cada actividad dibuja una pantalla y delega sus acciones a su '
        'controlador. AgenciaActivity muestra el mapa osmdroid con las teselas de OpenStreetMap, los marcadores de las '
        'agencias y la ruta que devuelve el servidor, y PagoQRActivity abre la cámara con ZXing Android Embedded para '
        'leer el código. Se muestran la pantalla de acceso y la del pago con QR; las demás siguen la misma estructura.')
    cod(d, 'LoginActivity.kt', m / JM / 'vista/LoginActivity.kt')
    cod(d, 'PagoQRActivity.kt', m / JM / 'vista/PagoQRActivity.kt')
    d.paso_()
    d.p('Con el túnel SSM abierto y el servidor desplegado en Payara, se ejecuta la aplicación en un emulador desde '
        'Android Studio o se compila con .\\gradlew.bat assembleDebug. Para un celular físico conectado a la misma red, '
        'se cambia servidor.url en gradle.properties por la IP del computador (o se compila con '
        '-Pservidor.url=http://IP:8080/WS_EUREKA_NUBE_JAVA_REST/api). Se elige Cajero o Cliente y se ingresa, por '
        'ejemplo, con MONSTER o alan y la clave MONSTER9; en Android 17 o superior la aplicación solicita el permiso de '
        'acceso a la red local, y al abrir las agencias o el pago con QR pide los permisos de ubicación y de cámara.')
    for titulo, cap, alto in (
            ('Inicio de sesión del cliente móvil con el selector Cajero / Cliente', 'mov_01_login.png', TEL),
            ('Menú del cajero y menú del cliente en el cliente móvil', 'mov_02_menus.png', 3600000),
            ('Consulta de cuenta y movimientos en el cliente móvil', 'mov_03_movimientos.png', TEL),
            ('Registro de un depósito con su comprobante en el cliente móvil', 'mov_04_deposito.png', TEL),
            ('Mis cuentas y totales por moneda en el cliente móvil', 'mov_08_mis_cuentas.png', TEL),
            ('Conversión de moneda en el cliente móvil', 'mov_05_conversion.png', TEL),
            ('Mapa de agencias con la ruta y su distancia y tiempo en el cliente móvil', 'mov_06_mapa_ruta.png', 3600000),
            ('Comercios con la imagen del código QR en el cliente móvil', 'mov_07_comercios_qr.png', 3600000),
            ('Validación del código QR, confirmación y comprobante del pago en el cliente móvil', 'mov_09_pago_qr.png', 3600000),
            ('Historial de pagos del cliente y cobros de los comercios en el cliente móvil', 'mov_10_historial_cobros.png', 3600000)):
        d.imagen_(titulo, CAP(cap), alto_max=alto)


# =============================================================================================
def web(d):
    w = WEB
    d.h2('Cliente Web')
    d.p('El cliente web es una aplicación Jakarta EE que se despliega en Payara. Sigue el patrón MVC: los servlets del '
        'paquete controlador atienden las peticiones, las páginas JSP de WEB-INF/vista muestran la información y el '
        'paquete servicio consume la API REST con ContratoRESTEureka y ClienteRESTEureka. Ofrece el mismo inicio de '
        'sesión con selector y el mismo menú por rol: consultas y transacciones con confirmación y comprobante, mis '
        'cuentas, conversión, agencias en un mapa Leaflet con la ruta que calcula el servidor, comercios y códigos QR, '
        'pago con QR leyendo el código con la cámara del navegador (html5-qrcode), historial, comprobante y cobros. '
        'Conserva el diseño, la paleta azul y los componentes del cliente web SOAP del TG.2.1.')
    d.paso_()
    d.p('En NetBeans se selecciona File > New Project > Java with Maven > Web Application.')
    d.reusar_('Creación del proyecto web', WEB_NUEVO)
    d.paso_()
    d.p('Se asigna el nombre WS_EUREKA_NUBE_JAVA_REST_CLIWEB con el Group Id ec.edu.monster y se selecciona el servidor '
        'Payara con Jakarta EE 11 Web.')
    d.imagen_('Nombre WS_EUREKA_NUBE_JAVA_REST_CLIWEB y Group Id ec.edu.monster del cliente web', CAP('ide_web_asistente.png'), ancho=3600000)
    d.paso_()
    d.p('El pom.xml declara jakartaee-api 11.0.0 (Servlets, JSP, JSTL y JSON-P) con alcance provided porque Payara ya lo '
        'incluye, y empaqueta Gson 2.11.0 para el JSON de la API; las peticiones se hacen con java.net.http.HttpClient '
        'del JDK. El archivo WEB-INF/glassfish-web.xml fija la ruta /WS_EUREKA_NUBE_JAVA_REST_CLIWEB. Las librerías '
        'Leaflet 1.9.4 y html5-qrcode 2.3.8 se cargan desde unpkg solo en las páginas de agencias y de pago con QR.')
    cod(d, 'pom.xml del cliente web', w / 'pom.xml')
    d.p('En web.xml se fija la codificación UTF-8 de formularios, respuestas y páginas JSP, y la sesión dura 30 minutos, '
        'igual que el token del servidor; la cookie de sesión es http-only y SameSite=Lax.')
    cod(d, 'web.xml', w / 'src/main/webapp/WEB-INF/web.xml')
    d.paso_()
    d.p('Se ejecuta Clean and Build desde NetBeans y se despliega el WAR en Payara. La URL de la API se configura en '
        'src/main/resources/servidor.properties (servidor.url=http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api) o al '
        'iniciar Payara con -Dservidor.url=http://IP:8080/WS_EUREKA_NUBE_JAVA_REST/api, que tiene prioridad; en los dos '
        'casos se incluye /api al final.')
    d.paso_()
    d.p('Se crean los paquetes ec.edu.monster.controlador, ec.edu.monster.modelo, ec.edu.monster.servicio, '
        'ec.edu.monster.vista y ec.edu.monster.pruebas, la carpeta WEB-INF/vista para las páginas JSP, WEB-INF/tags para '
        'los componentes reutilizables y las carpetas css, js, fuentes e img para los recursos.')
    d.imagen_('Paquetes y carpetas del cliente web WS_EUREKA_NUBE_JAVA_REST_CLIWEB', CAP('ide_web_paquetes.png'), ancho=2880000)
    d.paso_()
    d.p('El paquete servicio contiene ContratoRESTEureka y ClienteRESTEureka. Este último es el único que conoce HTTP y '
        'JSON: usa HttpClient con HTTP/1.1, 8 s para conectar y 30 s por respuesta, no sigue redirecciones, envía el '
        'token en la cabecera Authorization: Bearer y convierte los errores JSON en ErrorServicioModelo; el equipo que '
        'se envía al iniciar sesión es la dirección IP del navegador. Cada sesión del navegador guarda su propio '
        'ClienteRESTEureka en la sesión HTTP, de modo que el token del servidor nunca llega al HTML. El paquete modelo '
        'contiene las mismas clases del cliente móvil (cuentas, movimientos, conversiones, agencias, rutas, comercios, '
        'códigos QR y pagos) y el paquete vista contiene Formato, Fichas y Mapa: los dos primeros dan formato a los '
        'importes y arman las filas de la confirmación y del comprobante, y Mapa convierte las agencias y la ruta en el '
        'JSON que dibuja el mapa.')
    d.paso_()
    d.p('Cada controlador es un servlet que extiende ControladorBase, que reúne la navegación a las vistas JSP, los avisos '
        'entre redirecciones y la lectura de los errores de la API: si el código es AUTH-003 se cierra la sesión y se '
        'vuelve al inicio. FiltroSesion redirige al inicio de sesión cuando se intenta abrir una página protegida sin '
        'haber ingresado; FiltroCsrf exige un token CSRF en todos los formularios POST, y EscuchaSesion cierra la sesión '
        'en el servidor REST cuando termina la sesión web. MenuControlador muestra el menú según el rol y atiende '
        '/salir. PagoQRControlador valida el QR, guarda en la sesión el pago pendiente con su clave de idempotencia, que '
        'se reutiliza si se reintenta, y después de pagar redirige al comprobante (Post/Redirect/Get) para que recargar '
        'la página no repita el pago.')
    cod(d, 'ControladorBase.java', w / J / 'controlador/ControladorBase.java')
    cod(d, 'FiltroSesion.java', w / J / 'controlador/FiltroSesion.java')
    cod(d, 'FiltroCsrf.java', w / J / 'controlador/FiltroCsrf.java')
    cod(d, 'LoginControlador.java (web)', w / J / 'controlador/LoginControlador.java')
    cod(d, 'PagoQRControlador.java (web)', w / J / 'controlador/PagoQRControlador.java')
    d.paso_()
    d.p('Las páginas JSP están en WEB-INF/vista, por lo que solo se muestran a través de los controladores. Usan las '
        'etiquetas JSTL, los componentes de WEB-INF/tags y la hoja de estilos css/eureka.css con la identidad visual '
        'Azul. Se muestran login.jsp, transacciones.jsp y pagoqr.jsp; las demás (menu.jsp, consultas.jsp, '
        'miscuentas.jsp, conversion.jsp, agencias.jsp, comercios.jsp, comprobante.jsp, historial.jsp y cobros.jsp) '
        'siguen la misma estructura. El script js/mapa.js dibuja con Leaflet las agencias y la ruta recibidas del '
        'servidor, sin llamar a OSRM desde el navegador, y js/lectorqr.js lee el código con la cámara o desde una imagen '
        'mediante html5-qrcode, con la opción de pegar su contenido.')
    cod(d, 'login.jsp', w / 'src/main/webapp/WEB-INF/vista/login.jsp')
    cod(d, 'transacciones.jsp', w / 'src/main/webapp/WEB-INF/vista/transacciones.jsp')
    cod(d, 'pagoqr.jsp', w / 'src/main/webapp/WEB-INF/vista/pagoqr.jsp')
    cod(d, 'js/mapa.js', w / 'src/main/webapp/js/mapa.js')
    d.paso_()
    d.p('Con el túnel SSM abierto y el servidor REST desplegado, se despliega el cliente web en Payara. La aplicación se '
        'abre en http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST_CLIWEB/login, que muestra el inicio de sesión; se elige '
        'Cajero o Cliente y se ingresa, por ejemplo, con MONSTER o alan y la clave MONSTER9. La clase '
        'ec.edu.monster.pruebas.PruebaClienteWeb comprueba el inicio de sesión de los dos roles, el CSRF, los permisos, '
        'las consultas, la conversión, las agencias, los comercios, los cobros y la salida sin registrar operaciones '
        'financieras.')
    for titulo, cap in (
            ('Inicio de sesión del cliente web con el selector Cajero / Cliente', 'web_01_login.jpg'),
            ('Menú del cajero y menú del cliente en el cliente web', 'web_02_menus.jpg'),
            ('Consulta de cuenta y movimientos en el cliente web', 'web_03_movimientos.jpg'),
            ('Registro de transacciones en el cliente web', 'web_04_deposito.jpg'),
            ('Mis cuentas y conversión de saldos en el cliente web', 'web_05_cuentas_saldos.jpg'),
            ('Mapa Leaflet de agencias con la ruta en el cliente web', 'web_06_mapa.jpg'),
            ('Administración de comercios y códigos QR en el cliente web', 'web_07_comercios.jpg'),
            ('Validación del código QR y confirmación del pago en el cliente web', 'web_08_pago_qr.jpg'),
            ('Comprobante e historial de pagos en el cliente web', 'web_09_comprobante_historial.jpg')):
        d.imagen_(titulo, CAP(cap))


# =============================================================================================
def cierre(d):
    d.h1('CONCLUSIONES')
    for c in (
            'La ERS establece el alcance funcional y tecnológico que organiza este manual: backend RESTful Java con base de '
            'datos MySQL en AWS RDS y cuatro clientes. El sistema cubre los requisitos RF-01 a RF-19: la banca de '
            'ventanilla del cajero, la banca en línea del cliente, la conversión de monedas, las agencias con sus rutas y '
            'los pagos con código QR, con un acceso protegido por token Bearer y controlado por rol.',
            'Los clientes consumen respuestas JSON estructuradas del backend, que mantiene centralizadas las reglas de '
            'negocio, el acceso a la base de datos y la orquestación de las APIs externas: el mashup con Frankfurter, OSRM '
            'y ZXing se resuelve en el servidor y todos los clientes reciben el mismo resultado. Cada transacción y cada '
            'pago con QR se ejecutan de forma atómica: se confirman completos o se revierten, y la clave de idempotencia '
            'evita cobrar dos veces el mismo pago aunque el POST se reintente.',
            'Separar el núcleo de negocio de la fachada permitió que los servidores SOAP y REST compartan las mismas clases '
            'de modelo, datos, servicios, seguridad e integración y la misma base de datos; solo cambian los recursos '
            'JAX-RS, el filtro Bearer, el mapeador de excepciones y los DTO. Del mismo modo, los clientes conservan sus '
            'vistas y controladores, y únicamente se reemplazó la capa de servicio por clientes HTTP con JSON.',
            'Los códigos de estado HTTP junto con el cuerpo {estado, codigo, mensaje} hacen que cada error sea fácil de '
            'interpretar en cualquier cliente y de probar con curl o Postman. La base de datos en AWS RDS, accesible solo '
            'por el túnel SSM y usada mediante el pool HikariCP, permitió que todo el grupo trabajara sobre los mismos '
            'datos sin exponer la base a internet.'):
        d.conclusion(c)
    d.h1('RECOMENDACIONES')
    for r in (
            'Verificar la dirección de la API configurada en cada cliente antes de ejecutarlo, siempre con /api al final: '
            'servidor.url en servidor.properties (o -Dservidor.url) en la consola, el escritorio y la web, y servidor.url '
            'en gradle.properties en el cliente móvil.',
            'Mantener sincronizadas las rutas y los campos del JSON entre el servidor y los cuatro clientes cuando cambie '
            'una operación; ContratoRESTEureka de cada cliente debe reflejar RespuestaDto del servidor.',
            'Abrir el túnel SSM antes de desplegar el servidor y apagar la base con .\\aws-bdd.ps1 apagar mysql al '
            'terminar, para no consumir los créditos de AWS.',
            'Cambiar la clave del usuario eureka en 03_usuario_app.sql y en db.properties, y no subir el archivo '
            'db.properties al repositorio.',
            'Avisar al grupo antes de volver a ejecutar 01_crea_bd.sql en la RDS, porque borra la base que comparten los '
            'servidores SOAP y REST; para una ronda de pruebas se recargan los scripts 01, 02, 03, 05, 06 y 07.',
            'Verificar la conexión a internet del servidor antes de probar la conversión y las rutas: si Frankfurter u '
            'OSRM no responden, el sistema devuelve EXT-001 o EXT-002 con el estado HTTP 503.',
            'Publicar la API mediante HTTPS en un entorno productivo, porque el token Bearer viaja en una cabecera; el '
            'cliente móvil solo admite HTTP hacia direcciones locales durante el desarrollo.'):
        d.vineta(r, num=11)
    d.h1('REFERENCIAS BIBLIOGRÁFICAS')
    for ref in (
            'MVC: Oracle. (s. f.). Developing with EJB and JPA Components. https://docs.oracle.com/middleware/12213/jdev/user-guide/developing-ejb-and-jpa-components1.htm',
            'REST: Fielding, R. T. (2000). Architectural Styles and the Design of Network-based Software Architectures [Tesis doctoral, University of California, Irvine]. https://ics.uci.edu/~fielding/pubs/dissertation/top.htm',
            'HTTP: Fielding, R., Nottingham, M., & Reschke, J. (2022). HTTP Semantics (RFC 9110). IETF. https://www.rfc-editor.org/rfc/rfc9110',
            'JSON: Bray, T. (2017). The JavaScript Object Notation (JSON) Data Interchange Format (RFC 8259). IETF. https://www.rfc-editor.org/rfc/rfc8259',
            'Token Bearer: Jones, M., & Hardt, D. (2012). The OAuth 2.0 Authorization Framework: Bearer Token Usage (RFC 6750). IETF. https://www.rfc-editor.org/rfc/rfc6750',
            'JAX-RS: Eclipse Foundation. (s. f.). Jakarta RESTful Web Services. https://jakarta.ee/specifications/restful-ws/',
            'JSON-B: Eclipse Foundation. (s. f.). Jakarta JSON Binding. https://jakarta.ee/specifications/jsonb/',
            'Payara: Payara Services Ltd. (s. f.). Payara Server Documentation. https://docs.payara.fish/',
            'HttpClient: Oracle. (s. f.). java.net.http.HttpClient. Java SE 21 API. https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.html',
            'Gson: Google. (s. f.). Gson. https://github.com/google/gson',
            'Android: Google. (s. f.). Jetpack Compose. Android Developers. https://developer.android.com/develop/ui/compose',
            'Seguridad de red en Android: Google. (s. f.). Network security configuration. Android Developers. https://developer.android.com/privacy-and-security/security-config',
            'MySQL: Oracle Corporation. (s. f.). MySQL Documentation. https://dev.mysql.com/doc/',
            'JDBC: Oracle. (s. f.). JDBC Basics. The Java Tutorials. https://docs.oracle.com/javase/tutorial/jdbc/basics/index.html',
            'AWS RDS: Amazon Web Services. (s. f.). MySQL on Amazon RDS. Amazon RDS User Guide. https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_MySQL.html',
            'AWS Systems Manager: Amazon Web Services. (s. f.). Start a session (port forwarding). AWS Systems Manager User Guide. https://docs.aws.amazon.com/systems-manager/latest/userguide/session-manager-working-with-sessions-start.html',
            'HikariCP: Wooldridge, B. (s. f.). HikariCP. https://github.com/brettwooldridge/HikariCP',
            'jBCrypt: Miller, D. (s. f.). jBCrypt. https://www.mindrot.org/projects/jBCrypt/',
            'Frankfurter: Frankfurter. (s. f.). Frankfurter API. https://frankfurter.dev/',
            'OSRM: Project OSRM. (s. f.). OSRM API Documentation. https://project-osrm.org/docs/v5.24.0/api/',
            'OpenStreetMap: OpenStreetMap Foundation. (s. f.). Tile Usage Policy. https://operations.osmfoundation.org/policies/tiles/',
            'ZXing: ZXing Project. (s. f.). ZXing ("Zebra Crossing") barcode scanning library. https://github.com/zxing/zxing',
            'Leaflet: Agafonkin, V. (s. f.). Leaflet API reference. https://leafletjs.com/reference.html',
            'osmdroid: osmdroid. (s. f.). osmdroid. https://github.com/osmdroid/osmdroid'):
        d.referencia(ref)


def construir(d):
    introduccion(d)
    objetivos(d)
    marco_teorico(d)
    requisitos(d)
    base_datos(d)
    servidor(d)
    consola(d)
    escritorio(d)
    movil(d)
    web(d)
    cierre(d)
