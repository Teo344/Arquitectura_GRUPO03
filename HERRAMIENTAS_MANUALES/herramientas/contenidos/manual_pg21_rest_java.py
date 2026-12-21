# -*- coding: utf-8 -*-
"""Manual técnico de pg2.1: TicketPremium FIFA 2026 RESTful Java con la BDD en la nube (AWS RDS).

Plantilla: el manual de TG.2.3 (EurekaBank RESTful Java), ya entregado. Se conserva su portada, sus
índices y sus estilos, y solo se reutilizan sus capturas genéricas, que muestran lo mismo en este
proyecto: consola de AWS, túnel SSM, DBeaver, Payara y los asistentes de NetBeans y Android Studio.
No se ponen capturas de la ejecución de los clientes. El código se lee completo de los proyectos de
pg2.1; nunca se escribe aquí.

    cd HERRAMIENTAS_MANUALES/herramientas
    python build_desde_manual.py "<TG.2.3>/05. DOCUMENTACION/MANUAL_EUREKA_RESTFUL_JAVA_BDDNUBE_GR03.docx" \
        ../salida/MANUAL_TICKETPREMIUM_FIFA_RESTFUL_JAVA_BDDNUBE_GR03.docx manual_pg21_rest_java
    pwsh -File actualizar_indices.ps1 -Docx ../salida/MANUAL_TICKETPREMIUM_FIFA_RESTFUL_JAVA_BDDNUBE_GR03.docx -Pdf
"""
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]
PG = REPO / 'PARCIAL2' / 'pg2.1'
SQL = PG / '03. BDD'
SRV = PG / '04. SERVIDOR'
FIFA = SRV / 'WS_FIFA_JAVA_REST'
BANCO = SRV / 'WS_BANCO_JAVA_REST'
TP = SRV / 'WS_TICKETPREMIUM_JAVA_REST'
CON = PG / '04. CLICON' / 'WS_TICKETPREMIUM_JAVA_REST_CLICON'
ESC = PG / '04. CLIESC' / 'WS_TICKETPREMIUM_JAVA_REST_CLIESC'
WEB = PG / '04. CLIWEB' / 'WS_TICKETPREMIUM_JAVA_REST_CLIWEB'
MOV = PG / '04. CLIMOV'
J = 'src/main/java/ec/edu/monster/'
JM = 'app/src/main/java/ec/edu/monster/'

PORTADA = [('SISTEMA EUREKABANK', 'SISTEMA TICKETPREMIUM FIFA 2026'), ('12/12/2026', '21/12/2026')]

# Capturas del manual de TG.2.3 (rId de la plantilla) que muestran lo mismo en este proyecto
RDS_BASES, EC2_PUENTE, RDS_RESUMEN, RDS_SEGURIDAD = 'rId10', 'rId11', 'rId12', 'rId13'
AWS_ESTADO, TUNEL, DBEAVER = 'rId14', 'rId15', 'rId16'
PAYARA_NUEVO, PAYARA_CONFIG, WEB_APP, PAYARA_JAKARTA = 'rId19', 'rId20', 'rId21', 'rId23'
JAVA_APP, ANDROID_NUEVO, WEB_NUEVO = 'rId28', 'rId52', 'rId65'


def leer(ruta):
    return Path(ruta).read_text(encoding='utf-8-sig')


def cod(d, titulo, ruta):
    d.codigo(titulo, leer(ruta))


# =============================================================================================
def introduccion(d):
    d.h1('INTRODUCCIÓN')
    d.vacio()
    d.p('El proyecto TicketPremium FIFA 2026 automatiza la venta de los boletos del Mundial de Fútbol que se juega en '
        'dieciséis estadios de Estados Unidos, México y Canadá. La empresa TicketPremium S.A. vende los asientos, pero '
        'no es dueña de la información con la que trabaja: los partidos y la disponibilidad de cada localidad '
        'pertenecen a la Federación Internacional de Fútbol (FIFA), y el crédito directo y los cobros con código QR '
        'los otorga el Core de un banco. Por eso la solución no es una sola aplicación, sino tres sistemas '
        'independientes que se comunican mediante servicios web RESTful desarrollados en Java.')
    d.p('El proyecto parte del examen EX.2.1, en el que los tres servidores se construyeron con ASP.NET Core y SQL '
        'Server. En pg2.1 los servidores se migraron a Java conservando las mismas rutas, las mismas reglas de negocio, '
        'los mismos códigos de error y el mismo formato JSON, de modo que un cliente solo necesita cambiar la URL. '
        'Además, las tres bases de datos se trasladaron a MySQL 8.4 en la nube de AWS y se desarrollaron cuatro '
        'clientes en Java: consola, escritorio, web y móvil Android.')
    d.p('En un servicio RESTful la lógica se organiza en recursos: cada recurso es una clase que responde a una ruta y '
        'a un método HTTP (GET, POST, PUT o DELETE). Los datos viajan en JSON y el resultado se indica con los códigos '
        'de estado de HTTP. Cada servidor publica su API bajo la ruta /api. TicketPremium atiende a los usuarios, que '
        'inician sesión con su cédula o su correo y reciben un token con su rol (ADMIN o CLIENTE); la Federación y el '
        'banco solo atienden a TicketPremium, que se identifica con una clave de API en la cabecera X-Clave-Api.')
    d.p('Los tres servidores se implementan en Java 21 con Jakarta RESTful Web Services (JAX-RS) y se despliegan en '
        'Payara Server 7. Cada uno tiene su propia base en la instancia grupo03-mysql de AWS RDS: ticketpremium_pg21, '
        'fifa_pg21 y banco_pg21. La base es privada: los servidores llegan a ella por un túnel SSM que la expone en '
        '127.0.0.1:3307 y la usan por JDBC con un pool de conexiones HikariCP. Ningún sistema lee la base de otro. Una '
        'compra recorre los tres sistemas como una saga con compensación: si un paso falla, se deshacen los anteriores '
        'y no quedan ventas a medias.')
    d.p('El alcance cubre los requisitos funcionales RF-01 a RF-15 de la ERS. TicketPremium (RF-01 a RF-10) ofrece '
        'inicio y cierre de sesión, catálogos del Mundial, clientes, partidos y asientos, carrito, compra en efectivo, '
        'a crédito o con código QR, pago del QR, facturas con su crédito y el mapa con la ruta al estadio. La Federación '
        '(RF-11 y RF-12) informa los partidos y actualiza la disponibilidad, y el Core bancario (RF-13 a RF-15) evalúa '
        'al sujeto de crédito, otorga el crédito con su tabla de amortización y cobra con código QR. El mashup se '
        'resuelve en los servidores: TicketPremium convierte los importes con la API Frankfurter y calcula las rutas '
        'con OSRM, y el banco genera la imagen del código QR con ZXing.')


def objetivos(d):
    d.h1('OBJETIVOS')
    d.h2('Objetivo General')
    d.p('Documentar la configuración, la implementación y el consumo de los tres servicios RESTful Java del sistema '
        'TicketPremium FIFA 2026 (TicketPremium, Federación FIFA y Core bancario) con bases de datos MySQL en la nube de '
        'AWS, basados en una arquitectura orientada a servicios, para que el equipo pueda desplegarlos y vender boletos '
        'desde los clientes de consola, escritorio, web y móvil.')
    d.h2('Objetivos Específicos')
    for v in ('Describir las bases ticketpremium_pg21, fifa_pg21 y banco_pg21 en AWS RDS, el acceso a ellas por el túnel '
              'SSM y los scripts que las crean y cargan.',
              'Explicar los recursos JAX-RS de los tres servidores, las rutas que Payara publica bajo /api y los códigos '
              'HTTP con los que responde cada error.',
              'Explicar la seguridad de los servicios: el token Bearer con el rol para los usuarios de TicketPremium y la '
              'clave de API con la que TicketPremium se identifica ante la Federación y el banco.',
              'Describir la venta de boletos como una saga con compensación entre los tres sistemas, junto con las reglas '
              'que evitan vender dos veces un asiento o asignar dos asientos a la misma persona.',
              'Proporcionar guías para el desarrollo de los clientes de consola, escritorio, web y móvil, detallando el '
              'consumo de la API con JSON y la configuración de la dirección del servidor.'):
        d.vineta(v, num=4)


def marco_teorico(d):
    d.h1('MARCO TEÓRICO')
    d.h2('Servicios Web RESTful y JSON')
    d.p('REST (Representational State Transfer) es un estilo de arquitectura para sistemas distribuidos en el que '
        'cada dato o función se expone como un recurso identificado por una URI. El cliente opera sobre esos recursos '
        'con los métodos estándar de HTTP: GET para consultar, POST para crear o ejecutar una operación, PUT para '
        'modificar y DELETE para eliminar. Cada petición es independiente y lleva consigo toda la información necesaria '
        'para atenderla, incluido el token o la clave que identifica a quien la envía.')
    d.p('Los datos viajan en JSON (JavaScript Object Notation), un formato de texto de pares nombre-valor que cualquier '
        'lenguaje puede leer y escribir. Los tres servidores responden con el mismo sobre: una operación correcta '
        'devuelve {estado: "OK", codigo: "OK-000", mensaje, datos} con HTTP 200, y un error devuelve {estado: "ERROR", '
        'codigo, mensaje, detalles} con el estado HTTP que corresponde: 400 si los datos son inválidos, 401 o 403 si '
        'falta el permiso, 404 si el recurso no existe, 409 si una regla de negocio lo impide, 503 si otro sistema no '
        'responde y 500 si la base de datos no está disponible.')
    d.h2('Arquitectura SOA')
    d.p('La Arquitectura Orientada a Servicios (SOA) es un enfoque de diseño en el que cada servicio funciona de manera '
        'autónoma, ejecuta una tarea del negocio y se comunica con los demás a través de interfaces en la red. En este '
        'proyecto hay tres servicios con dueños distintos: TicketPremium vende, la Federación administra los partidos y '
        'su disponibilidad, y el banco administra las cuentas, los créditos y los cobros. Cada uno tiene su propia base '
        'de datos y ninguno accede a la base de otro: solo se comunican por sus API REST.')
    d.p('Esta separación permite que cada sistema cambie a su propio ritmo mientras respete su contrato. TicketPremium '
        'actúa como orquestador: los cuatro clientes solo conocen su API, y es su servidor el que consulta a la '
        'Federación, pide el crédito o el cobro al banco y llama a las APIs externas, de modo que las reglas y los '
        'resultados quedan centralizados.')
    d.h2('Patrón de Arquitectura Modelo-Vista-Controlador (MVC)')
    d.p('El patrón MVC divide una aplicación en tres componentes principales:')
    d.p('**Modelo:** Representa los datos y la lógica de negocio. En los clientes del proyecto, el modelo agrupa las '
        'clases que guardan la sesión, los partidos, los asientos, el carrito, las facturas, los créditos con sus '
        'cuotas, los cobros QR, las conversiones y las rutas que llegan de la API REST.')
    d.p('**Vista:** Se encarga de la presentación de la información al usuario. En este proyecto corresponde a los menús '
        'de la consola, las ventanas Swing, las pantallas de Android y las páginas JSP del cliente web, incluidos el '
        'plano del estadio, el mapa con la ruta y el código QR.')
    d.p('**Controlador:** Actúa como un intermediario, manejando las solicitudes entrantes, interactuando con el modelo '
        'y actualizando las vistas.')
    d.p('Este patrón mejora la separación de responsabilidades, facilitando el mantenimiento y escalabilidad de las '
        'aplicaciones.')
    d.h2('Servidor Payara y JAX-RS')
    d.p('Payara Server es una plataforma de software de grado empresarial diseñada para ejecutar aplicaciones Jakarta '
        'EE (anteriormente Java EE). Derivado de GlassFish, Payara ofrece un entorno robusto para el despliegue de '
        'microservicios y servicios web tradicionales, destacando por su enfoque en la ingeniería de plataformas, alta '
        'disponibilidad y seguridad integrada. Los tres servidores del proyecto se despliegan en el mismo dominio '
        '(domain1, puerto HTTP 8080) y se distinguen por su raíz de contexto.')
    d.p('JAX-RS (Jakarta RESTful Web Services) permite exponer clases Java como recursos REST con anotaciones: '
        '@ApplicationPath fija la ruta base, @Path la ruta de cada recurso, @GET, @POST, @PUT y @DELETE el método HTTP, '
        'y @Produces y @Consumes el tipo de contenido. Payara incluye Jersey como implementación de JAX-RS. Los filtros '
        '(ContainerRequestFilter) validan el token o la clave antes de llegar al recurso, los mapeadores de excepciones '
        '(ExceptionMapper) convierten los errores en JSON y los proveedores de mensajes (MessageBodyReader y '
        'MessageBodyWriter) leen y escriben los cuerpos. MicroProfile Config inyecta los parámetros del negocio, como '
        'el IVA o el tiempo de reserva, desde el archivo microprofile-config.properties.')
    d.h2('Base de datos MySQL en AWS RDS y JDBC')
    d.p('MySQL es un sistema gestor de bases de datos relacionales de código abierto. El proyecto utiliza MySQL 8.4 '
        'LTS en Amazon RDS con el motor InnoDB, que admite transacciones y claves foráneas, y el juego de caracteres '
        'utf8mb4. La misma instancia grupo03-mysql aloja las tres bases del proyecto; cada servidor usa su propio '
        'usuario (pg21_ticket, pg21_fifa y pg21_banco), que solo tiene permisos sobre su base.')
    d.p('JDBC (Java Database Connectivity) es la API estándar de Java para conectarse a una base de datos y ejecutar '
        'sentencias SQL. Los servidores usan el driver mysql-connector-j, sentencias preparadas (PreparedStatement) que '
        'evitan la inyección SQL, el aislamiento READ COMMITTED y sentencias UPDATE condicionadas al estado anterior '
        'para que dos peticiones simultáneas no tomen el mismo asiento ni dejen negativa una disponibilidad. Las '
        'conexiones se toman de un pool HikariCP, que las reutiliza y evita abrir una conexión nueva hacia la nube en '
        'cada petición.')
    d.h2('Computación en la Nube con AWS')
    d.p('La computación en la nube permite usar servidores, bases de datos y redes de un proveedor bajo demanda, '
        'pagando solo por el tiempo de uso. El proyecto usa Amazon Web Services (AWS) en la región us-east-2 (Ohio): '
        'las bases se alojan en Amazon RDS, que se encarga de la instalación, los respaldos y el mantenimiento del '
        'motor, y una instancia EC2 (grupo03-puente-bdd) actúa solo como puente hacia ella. Es la misma '
        'infraestructura que el grupo preparó para los talleres TG.2.1 a TG.2.4.')
    d.p('La instancia RDS es privada y no se puede alcanzar desde internet. Para llegar a ella se usa AWS Systems '
        'Manager Session Manager: el script aws-bdd.ps1 del grupo enciende la EC2 y la RDS y abre un túnel SSM cifrado '
        'que reenvía el puerto 3306 de la RDS al puerto 3307 del computador. Así, Payara y DBeaver se conectan a '
        '127.0.0.1:3307 como si la base estuviera en el equipo local, sin abrir puertos públicos.')
    d.reusar_('Bases de datos del grupo en Amazon RDS: grupo03-mysql (MySQL Community) en estado Available', RDS_BASES)
    d.reusar_('Instancia EC2 grupo03-puente-bdd en ejecución, con el rol IAM grupo03-ec2-ssm para Session Manager', EC2_PUENTE)
    d.h2('Integración entre Sistemas: Saga con Compensación')
    d.p('Una compra modifica datos en tres bases que pertenecen a tres sistemas, por lo que no puede hacerse en una '
        'sola transacción de base de datos. Se usa el patrón saga: una secuencia de pasos locales, cada uno con su '
        'transacción, en la que cada paso tiene una acción que lo deshace (compensación). En TicketPremium la compra '
        'aparta los asientos en la factura, pide a la Federación que baje la disponibilidad, pide al banco el crédito o '
        'el cobro QR y, por último, guarda la factura; si un paso falla, el banco anula, la Federación reintegra y los '
        'asientos vuelven al carrito.')
    d.p('Para que la compensación sea segura, las llamadas entre sistemas son idempotentes: llevan como referencia el '
        'número de la factura, y repetir la misma petición devuelve el mismo resultado sin descontar ni cobrar dos '
        'veces. Si el servidor se detiene a la mitad de una compra o un sistema no responde al deshacerla, la compra '
        'queda anotada en la tabla ComprasEnCurso y una tarea periódica termina de compensarla.')
    d.h2('Mashup y APIs Externas')
    d.p('Un mashup es una aplicación que combina datos propios con los de servicios externos en un solo resultado. '
        'TicketPremium consume la API REST Frankfurter, que publica tasas de cambio diarias en JSON, para mostrar los '
        'importes en otra moneda, y el servicio público de OSRM (Open Source Routing Machine), que calcula rutas en auto '
        'sobre los datos de OpenStreetMap, para trazar la ruta desde el aeropuerto o desde la ubicación del usuario '
        'hasta el estadio. El banco usa la librería ZXing para dibujar el código QR de cada cobro.')
    d.p('Estas APIs las llama solo el servidor, con tiempos máximos de espera y códigos de error propios (EXT-001 y '
        'EXT-004, que se responden con HTTP 503). Las tasas se guardan en caché durante 30 minutos y, si Frankfurter no '
        'responde, se usa la última tasa obtenida con un aviso. Los clientes reciben el resultado en el JSON de '
        'TicketPremium y solo descargan por su cuenta las teselas de OpenStreetMap para dibujar el mapa.')
    d.h2('Autenticación con Token Bearer, Roles y Clave de API')
    d.p('TicketPremium tiene dos roles. El administrador (ADMIN) mantiene los países, estadios, localidades, partidos y '
        'clientes, vende a cualquier cliente y consulta el reporte de ventas; el cliente (CLIENTE) compra para sí '
        'mismo, paga con código QR y consulta sus facturas y créditos. Ambos inician sesión con su cédula o su correo; '
        'la clave se guarda como hash BCrypt en la tabla Clientes.')
    d.p('Al iniciar sesión, el servidor entrega un token UUID que lleva el rol y caduca tras 30 minutos de '
        'inactividad. Los clientes lo envían en la cabecera Authorization con el esquema Bearer; un filtro JAX-RS lo '
        'valida antes de llegar al recurso y responde 401 si falta o caducó (AUTH-003), y 403 si el rol no permite la '
        'operación (AUTH-005). La Federación y el banco no tienen usuarios: solo atienden peticiones que traen en la '
        'cabecera X-Clave-Api la clave configurada en su db.properties, que únicamente conoce TicketPremium (API-001).')
    d.h2('Códigos QR y Transacciones ACID')
    d.p('Un código QR es un código de barras bidimensional que guarda texto. Cuando una factura se paga con QR, el banco '
        'crea un cobro con el importe y la fecha de vencimiento a favor de la cuenta de TicketPremium; el código solo '
        'lleva la dirección de la página de pago del cliente web con un token aleatorio, y el importe se lee del cobro '
        'guardado. El cobro vence a los 15 minutos o antes, si el partido empieza primero.')
    d.p('Una transacción ACID es atómica, consistente, aislada y durable: se aplican todos sus cambios o ninguno. El '
        'pago del cobro se ejecuta en una sola transacción del banco que bloquea el cobro y las dos cuentas siempre en '
        'el mismo orden, debita al cliente, acredita a TicketPremium y registra el pago; ante cualquier error se '
        'revierte todo. Cada pago lleva una clave de idempotencia: si el mismo pago llega dos veces por un reintento, '
        'el banco devuelve el mismo comprobante sin cobrar de nuevo.')
    d.h2('Android y Jetpack Compose')
    d.p('Android es el sistema operativo móvil sobre el que se ejecuta el cliente móvil del proyecto. La aplicación se '
        'desarrolla en Android Studio y se compila con Gradle: la lógica (modelo, servicios y controladores) está '
        'escrita en Java y las pantallas en Kotlin.')
    d.p('Jetpack Compose es el kit de herramientas declarativo de Android para construir interfaces: cada pantalla se '
        'describe con funciones @Composable que se vuelven a dibujar cuando cambia su estado. El cliente móvil llama a '
        'la API REST con la clase estándar HttpURLConnection y lee y escribe el JSON con la librería Gson. El mapa de '
        'estadios se dibuja con osmdroid y el código QR se lee con la cámara mediante ZXing Android Embedded.')


# =============================================================================================
USUARIOS = [
    ['1712345675', 'Monster Admin (monster@ticketpremium.com)', 'ADMIN', 'Monster9', '—'],
    ['1712345678', 'Juan Perez', 'CLIENTE', 'cliente123', 'Sujeto de crédito, hasta 2250.00'],
    ['1712345683', 'Ana Clienta (ana@email.com)', 'CLIENTE', 'cliente123', 'Sujeto de crédito, hasta 2700.00'],
    ['1709876542', 'Carlos Lopez', 'CLIENTE', 'cliente123', 'Sujeto de crédito, hasta 1260.00'],
    ['1712345691', 'Pedro Usuario (pedro@email.com)', 'CLIENTE', 'cliente123', 'Sujeto de crédito, hasta 1080.00'],
    ['1712345679', 'Maria Gomez', 'CLIENTE', 'cliente123', 'Sujeto de crédito, hasta 360.00'],
    ['1712345680', 'Pedro Ramirez', 'CLIENTE', 'cliente123', 'Rechazado: hombre menor de 25 años'],
    ['1712345681', 'Ana Lopez', 'CLIENTE', 'cliente123', 'Rechazada: inactiva en el banco'],
    ['1712345682', 'Carlos Ruiz', 'CLIENTE', 'cliente123', 'Rechazado: tiene un crédito activo'],
    ['1718765439', 'Maria Garcia', 'CLIENTE', 'cliente123', 'Rechazada: sin depósitos en el último mes'],
]


def requisitos(d):
    d.h1('DESARROLLO DEL APLICATIVO')
    d.h2('Requisitos del Entorno')
    d.p('Antes de seguir los pasos de este capítulo se instalan y configuran en el computador del desarrollador las '
        'siguientes herramientas:')
    for v in ('JDK 21 o superior y Apache Maven (incluido en NetBeans) para compilar los servidores y los clientes Java.',
              'Apache NetBeans con el servidor Payara 7.2026.9 registrado en el puerto HTTP 8080.',
              'AWS CLI 2 y el complemento Session Manager Plugin, con acceso a la cuenta AWS del grupo, para encender '
              'la base de datos y abrir el túnel SSM.',
              'DBeaver Community con la conexión AWS MySQL hacia 127.0.0.1:3307 para ejecutar los scripts de la base de datos.',
              'Android Studio con un emulador o un celular con Android 8.0 (API 26) o superior para el cliente móvil.',
              'curl o Postman para probar las rutas de la API REST sin un cliente.',
              'Conexión a internet en el servidor (APIs Frankfurter y OSRM) y en los clientes gráficos (teselas de OpenStreetMap).'):
        d.vineta(v)
    d.p('Los scripts de carga dejan los siguientes usuarios de prueba en TicketPremium. Todos son también clientes del '
        'banco, salvo el administrador, y la última columna indica qué responde el banco al evaluarlos como sujetos de '
        'crédito. La cuenta del banco que recibe los cobros con QR es la 90000001, de TicketPremium S.A.')
    d.datos('Usuarios de prueba de TicketPremium', ['Cédula', 'Nombre', 'Rol', 'Clave', 'Crédito en el banco'],
            USUARIOS, [1300, 2700, 1000, 1200, 2304])


def base_datos(d):
    d.h2('Base de Datos')
    d.paso_()
    d.p('Las bases de datos están en Amazon RDS (instancia grupo03-mysql, MySQL 8.4, región us-east-2) y no son '
        'públicas. En PowerShell, desde la carpeta PARCIAL2/BDD_NUBE_AWS del repositorio, se inicia sesión en AWS con '
        '.\\aws-bdd.ps1 login, se enciende la base con .\\aws-bdd.ps1 encender mysql y se abre el túnel con '
        '.\\aws-bdd.ps1 tunel mysql. La ventana del túnel se deja abierta mientras se trabaja, porque es la que expone '
        'la RDS en 127.0.0.1:3307. Con el túnel abierto, en DBeaver se usa la conexión AWS MySQL con el host 127.0.0.1, '
        'el puerto 3307 y el usuario admin de la RDS; desde ella se ejecutan los scripts con Alt + X. Al terminar el '
        'día se apaga la base con .\\aws-bdd.ps1 apagar mysql (además hay un apagado automático a las 23:00).')
    d.reusar_('Resumen de la instancia RDS grupo03-mysql (db.t4g.micro, us-east-2a) en la consola de AWS', RDS_RESUMEN)
    d.reusar_('Conectividad y seguridad de grupo03-mysql: puerto 3306 y acceso público deshabilitado', RDS_SEGURIDAD)
    d.reusar_('Estado de los recursos con aws-bdd.ps1: EC2 puente en ejecución, agente SSM en línea y RDS disponible', AWS_ESTADO)
    d.reusar_('Túnel SSM de aws-bdd.ps1 abierto hacia la RDS grupo03-mysql en 127.0.0.1:3307', TUNEL)
    d.reusar_('Conexión AWS MySQL de DBeaver hacia 127.0.0.1:3307', DBEAVER)
    d.paso_()
    d.p('Los scripts están en la carpeta 03. BDD del proyecto, separados en DDL (estructura) y DML (datos), y se '
        'ejecutan en este orden: DDL 00 a 05 y después DML 01 a 05. Las bases terminan en _pg21 y los usuarios empiezan con '
        'pg21_ para no tocar las bases de los talleres anteriores, que comparten la misma instancia. El script '
        'DDL/00_usuarios.sql crea los tres usuarios de los servidores con el host \'%\', porque en AWS la conexión llega '
        'desde la EC2 puente y no desde localhost, y les da permisos SELECT, INSERT, UPDATE y DELETE solo sobre su base. '
        'Las claves son las de los db.properties.example; si se cambian en el script, se cambian también en el '
        'db.properties de cada servidor.')
    cod(d, 'DDL/00_usuarios.sql', SQL / 'DDL' / '00_usuarios.sql')
    d.paso_()
    d.p('El script DDL/01_fifa_crea_bd.sql crea la base fifa_pg21 de la Federación con cuatro tablas: PartidosFutbol, '
        'LocalidadesPartido, cuya columna Capacidad es la disponibilidad que las ventas restan y las anulaciones '
        'devuelven, Asientos y MovimientosDisponibilidad, que registra cada decremento (DEC) o reintegro (REI) una sola '
        'vez por referencia y localidad. Las restricciones CHECK impiden una disponibilidad negativa. El script '
        'DML/01_fifa_carga_datos.sql carga los 104 partidos del Mundial, 5 localidades por partido (520) y sus 23 920 '
        'asientos; por su extensión no se transcribe y se encuentra completo en la carpeta del proyecto.')
    cod(d, 'DDL/01_fifa_crea_bd.sql', SQL / 'DDL' / '01_fifa_crea_bd.sql')
    d.paso_()
    d.p('El script DDL/02_banco_crea_bd.sql crea la base banco_pg21 con el core bancario (Clientes, Cuentas y Movimientos) y '
        'el módulo de crédito (Creditos y Amortizaciones). Un crédito ACTIVO impide otorgar otro al mismo cliente, y su '
        'referencia es la factura de TicketPremium, de modo que repetir la petición devuelve el mismo crédito. El '
        'script DML/02_banco_carga_datos.sql carga diez clientes con movimientos cuyas fechas son relativas al día de carga, '
        'así las reglas del último mes y de los últimos tres meses dan siempre el mismo resultado; por eso se recarga '
        'antes de cada presentación.')
    cod(d, 'DDL/02_banco_crea_bd.sql', SQL / 'DDL' / '02_banco_crea_bd.sql')
    d.p('El script DDL/03_banco_pagos_qr.sql crea las tablas CobrosQr y PagosQr, y DML/03_banco_pagos_qr.sql agrega a '
        'TicketPremium S.A. como cliente del banco con la cuenta 90000001, que recibe los cobros. Una factura tiene un solo cobro, un cobro se paga una sola vez y la clave '
        'de idempotencia del pago es única, lo que impide cobrar dos veces el mismo pago.')
    cod(d, 'DDL/03_banco_pagos_qr.sql', SQL / 'DDL' / '03_banco_pagos_qr.sql')
    d.paso_()
    d.p('El script DDL/04_ticketpremium_crea_bd.sql crea la base ticketpremium_pg21 con los catálogos (Paises, Estadios, '
        'Localidades y Partidos), los Clientes con su rol y su clave BCrypt, los Asientos con su estado y su reserva, '
        'las Facturas con sus DetallesFactura y el ocupante de cada asiento, y dos tablas de control de la venta: '
        'BloqueosOcupante, que la compra bloquea por cédula para que dos compras simultáneas no asignen a la misma '
        'persona, y ComprasEnCurso, que anota las compras que todavía no terminan para poder deshacerlas si se '
        'interrumpen.')
    cod(d, 'DDL/04_ticketpremium_crea_bd.sql', SQL / 'DDL' / '04_ticketpremium_crea_bd.sql')
    d.p('El script DML/04_ticketpremium_carga_datos.sql carga 3 países, 16 estadios, 80 localidades, los 104 partidos (los '
        'mismos de la Federación), 23 920 asientos y 10 clientes, además de tres ventas de ejemplo del partido PAR-001 '
        'para el reporte. El script DDL/05_ticketpremium_mashups.sql agrega las columnas de coordenadas de los estadios '
        'y la tabla PuntosPartida para el mapa, y las columnas TokenQr y VenceQr de la factura para el pago con QR; '
        'DML/05_ticketpremium_mashups.sql carga las coordenadas y el aeropuerto de referencia de cada ciudad. La '
        'conversión de moneda no necesita tablas.')
    cod(d, 'DDL/05_ticketpremium_mashups.sql', SQL / 'DDL' / '05_ticketpremium_mashups.sql')
    d.paso_()
    d.p('Cada script de carga termina con una consulta de comprobación. Con las bases recién cargadas se espera: en '
        'fifa_pg21, 104 partidos, 520 localidades y 23 920 asientos; en banco_pg21, 10 clientes y 11 cuentas; y en '
        'ticketpremium_pg21, 3 países, 16 estadios, 80 localidades, 104 partidos, 23 920 asientos y 10 clientes. Para '
        'reiniciar los datos antes de una ronda de pruebas se vuelven a ejecutar todos los scripts en el mismo orden, '
        'avisando antes al grupo porque la instancia es compartida.')


# =============================================================================================
RUTAS_TP = [
    ['RF-01', 'POST', '/autenticacion/login, /autenticacion/registro', 'Público'],
    ['RF-02', 'POST, GET', '/autenticacion/logout, /autenticacion/sesion', 'Ambos'],
    ['RF-03', 'GET', '/paises, /estadios, /localidades, /partidos y /{codigo}', 'Ambos'],
    ['RF-03', 'POST, PUT, DELETE', '/paises, /estadios, /localidades, /partidos y /{codigo}', 'ADMIN'],
    ['RF-04', 'GET, POST, PUT, DELETE', '/clientes, /clientes/{cedula}', 'ADMIN'],
    ['RF-05', 'GET', '/catalogo/partidos, /{codigo}, /{codigo}/asientos', 'Ambos'],
    ['RF-05', 'GET', '/reportes/ventas/{partido}', 'ADMIN'],
    ['RF-06', 'GET, DELETE', '/carrito', 'Ambos'],
    ['RF-06', 'POST, DELETE', '/carrito/asientos/{codigo}', 'Ambos'],
    ['RF-07', 'POST', '/facturas/simulacion, /facturas', 'Ambos'],
    ['RF-07', 'GET', '/conversion, /conversion/monedas', 'Ambos'],
    ['RF-08', 'GET', '/pagos-qr/{token}, /imagen, /comprobante', 'Ambos'],
    ['RF-08', 'POST', '/pagos-qr/{token}/pagar, /cancelar', 'Ambos'],
    ['RF-08', 'GET', '/cuentas-bancarias', 'Ambos'],
    ['RF-09', 'GET', '/facturas, /facturas/{numero}, /{numero}/amortizacion', 'Ambos'],
    ['RF-09', 'GET, POST', '/creditos, /creditos/{codigo}, /{codigo}/cuotas/{n}/pagar', 'Ambos'],
    ['RF-10', 'GET', '/mapa-estadios/estadios, /mapa-estadios/ruta', 'Ambos'],
]

RUTAS_FIFA = [
    ['RF-11', 'GET', '/partidos, /partidos/{codigo}, /partidos/{codigo}/localidades'],
    ['RF-11', 'GET', '/localidades/{codigo}'],
    ['RF-12', 'POST', '/localidades/{codigo}/decrementar, /localidades/{codigo}/reintegrar'],
    ['RF-03', 'POST, PUT, DELETE', '/partidos, /partidos/{codigo} (sincronización desde TicketPremium)'],
]

RUTAS_BANCO = [
    ['RF-13', 'GET', '/clientes/{cedula}/sujeto-credito, /clientes/{cedula}/monto-maximo'],
    ['RF-08', 'GET', '/clientes/{cedula}/cuentas'],
    ['RF-14', 'GET', '/creditos/simulacion?monto=&plazo='],
    ['RF-14', 'POST, GET', '/creditos, /creditos/{codigo}, /creditos/{codigo}/amortizacion'],
    ['RF-14', 'PUT', '/creditos/{codigo}/anular, /creditos/referencia/{referencia}/anular'],
    ['RF-09', 'POST', '/creditos/{codigo}/cuotas/{numero}/pagar'],
    ['RF-15', 'POST', '/cobros-qr'],
    ['RF-15', 'GET', '/cobros-qr/{token}, /{token}/imagen, /{token}/pago'],
    ['RF-15', 'POST, PUT', '/cobros-qr/{token}/pagar, /cobros-qr/{token}/anular'],
]

ERRORES_TP = [
    ['AUTH-001, AUTH-003', 'Credenciales incorrectas; token ausente, inválido o vencido', '401'],
    ['AUTH-002, AUTH-005', 'Usuario inactivo; el rol no permite la operación', '403'],
    ['DATA-001', 'Datos incompletos, JSON mal formado o tipo inválido', '400'],
    ['REC-001, REC-004, CLI-001', 'El registro, el registro relacionado o el cliente no existen', '404'],
    ['REC-002, REC-003, CLI-002', 'Código o cédula repetidos; registro con datos que dependen de él', '409'],
    ['PAR-001, ASI-001, FAC-001', 'El partido, el asiento o la factura no existen', '404'],
    ['PAR-002', 'El partido ya comenzó o ya se jugó', '409'],
    ['ASI-002, ASI-003', 'Asiento no disponible o fuera del carrito', '409'],
    ['CAR-001', 'El carrito está vacío', '400'],
    ['CAR-002, CAR-003', 'Carrito lleno; el carrito cambió mientras se facturaba', '409'],
    ['FAC-002, FAC-003, FAC-006', 'Forma de pago, ocupante o plazo inválidos', '400'],
    ['FAC-004, FAC-005', 'La factura no es a crédito; el cobro no es de una factura pendiente', '404'],
    ['FAC-007, FAC-008', 'Una persona en dos asientos a la vez; factura no pendiente de QR', '409'],
    ['CNV-001', 'Moneda no admitida', '400'],
    ['EST-001', 'El estadio no tiene ubicación registrada', '404'],
    ['INT-001, INT-002', 'La Federación o el Banco no están disponibles', '503'],
    ['EXT-001, EXT-004', 'Frankfurter u OSRM no están disponibles', '503'],
    ['SYS-001', 'Servicio o base de datos no disponible', '500'],
]


def servidor_comun(d):
    d.h2('Servidor')
    d.p('El sistema tiene tres servidores, uno por cada dueño de la información. Los tres son proyectos Maven '
        'independientes de tipo Web Application que se despliegan en el mismo Payara: WS_FIFA_JAVA_REST (Federación), '
        'WS_BANCO_JAVA_REST (Core bancario) y WS_TICKETPREMIUM_JAVA_REST (comercializadora). Se construyen en ese '
        'orden, porque TicketPremium consume a los otros dos. Los pasos de este apartado son comunes a los tres.')
    d.paso_()
    d.p('En primer lugar, en NetBeans, en la sección de Servicios se crea un servidor, específicamente Payara. Si ya '
        'se registró para los talleres anteriores, se reutiliza el mismo y se continúa en el paso 4.')
    d.reusar_('Creación de Servidor Payara', PAYARA_NUEVO)
    d.paso_()
    d.p('Se selecciona la versión 7.2026.9, se aceptan los términos de condiciones y se selecciona un directorio donde '
        'instalar el servidor.')
    d.reusar_('Configuración básica del servidor Payara', PAYARA_CONFIG)
    d.paso_()
    d.p('Para terminar la configuración del servidor de Payara se configura un nombre de dominio (domain1), un host y '
        'los puertos; el proyecto usa el puerto HTTP 8080 y el de administración 4848. Para que los clientes de otros '
        'equipos de la red consuman la API, Payara escucha en todas las interfaces (0.0.0.0) y el firewall de Windows '
        'debe permitir el puerto 8080.')
    d.paso_()
    d.p('Una vez creado el servidor, se crea un proyecto Java with Maven de tipo Web Application por cada sistema.')
    d.reusar_('Creación de Proyecto Tipo Aplicación Web (Web Application).', WEB_APP)
    d.paso_()
    d.p('Se aplica el nombre de cada proyecto (WS_FIFA_JAVA_REST, WS_BANCO_JAVA_REST y WS_TICKETPREMIUM_JAVA_REST), '
        'se configura el grupo como “ec.edu.monster” y se selecciona el servidor Payara con Jakarta EE 11 como conjunto '
        'de desarrollo de aplicaciones Java.')
    d.reusar_('Selección del Servidor Payara y de Jakarta EE 11', PAYARA_JAKARTA)
    d.paso_()
    d.p('En el pom.xml de cada servidor las dependencias jakartaee-api 11.0.0 (JAX-RS, CDI, Servlets y Concurrency) y '
        'microprofile-config-api se declaran con alcance provided, porque Payara ya las incluye. Se empaquetan dentro '
        'del WAR el driver mysql-connector-j 9.7.0, el pool de conexiones HikariCP 7.0.2 y Gson 2.13.1, que lee y '
        'escribe el JSON. TicketPremium agrega jbcrypt 0.4 para las claves de los usuarios y el banco agrega ZXing '
        '3.5.3 (core y javase) para la imagen del código QR. Los proyectos se compilan con Java 21. Se muestra el '
        'pom.xml de TicketPremium; los otros dos tienen la misma estructura.')
    cod(d, 'pom.xml de WS_TICKETPREMIUM_JAVA_REST', TP / 'pom.xml')
    d.paso_()
    d.p('Aplicando el patrón MVC junto a otras capas, en cada servidor se crean los paquetes dentro de ec.edu.monster: '
        'controladores.recursos (recursos REST, configuración de JAX-RS, proveedor JSON y mapeador de errores), modelo '
        '(entidades y códigos de error), vista (objetos que viajan en el JSON: RespuestaDto, los Dto de cada recurso y '
        'las solicitudes Solicitud*Dto), servicios (lógica de negocio, validaciones y transacciones), datos (pool de '
        'conexiones y DAO de las tablas), seguridad (token o clave de API) y pruebas (clases de verificación con main). '
        'TicketPremium agrega el paquete integracion, con los clientes HTTP de la Federación, el banco, Frankfurter y '
        'OSRM.')
    d.paso_()
    d.p('Para activar JAX-RS se crea en el paquete controladores.recursos la clase ConfiguracionJaxRs, que extiende '
        'Application y lleva la anotación @ApplicationPath("api"): todos los recursos quedan bajo la ruta base /api. '
        'Además desactiva el soporte JSON por defecto de Jersey para que todos los cuerpos pasen por ProveedorJson, '
        'que lee y escribe el JSON con Gson de forma estricta: JSON-B aceptaría el texto "5" como número, mientras que '
        'el servidor original en .NET lo rechazaba con DATA-001. El archivo WEB-INF/glassfish-web.xml fija la raíz de '
        'contexto de cada aplicación sin importar el nombre del WAR.')
    cod(d, 'ConfiguracionJaxRs.java (TicketPremium)', TP / J / 'controladores/recursos/ConfiguracionJaxRs.java')
    cod(d, 'ProveedorJson.java (TicketPremium)', TP / J / 'controladores/recursos/ProveedorJson.java')
    cod(d, 'glassfish-web.xml de TicketPremium', TP / 'src/main/webapp/WEB-INF/glassfish-web.xml')
    d.paso_()
    d.p('Cada servidor lee la conexión de su archivo src/main/resources/db.properties, que no se sube al repositorio: '
        'se copia de db.properties.example y se coloca la clave del usuario de la base. El mismo archivo guarda la '
        'clave de API: en la Federación y el banco, la clave que deben enviar las peticiones (api.clave); en '
        'TicketPremium, las claves con las que llama a los otros dos (fifa.clave-api y banco.clave-api). La URL JDBC '
        'apunta al túnel 127.0.0.1:3307, fija la zona horaria de Ecuador en la sesión de MySQL (la RDS trabaja en UTC) '
        'y limita a 10 segundos la espera de un bloqueo.')
    cod(d, 'db.properties.example de TicketPremium', TP / 'src/main/resources/db.properties.example')
    d.p('ConexionBD es un singleton que lee ese archivo y mantiene un pool HikariCP de hasta 10 conexiones con '
        'aislamiento READ COMMITTED. Si el túnel todavía no está abierto, la aplicación se despliega igual y responde '
        'SYS-001 (HTTP 500) hasta que la base esté disponible. Transaccion ejecuta cada trabajo en una transacción: '
        'confirma si termina, revierte si falla, reintenta una vez ante un deadlock de MySQL y convierte una clave '
        'única repetida en una excepción que el servicio traduce a su código de error.')
    cod(d, 'ConexionBD.java (TicketPremium)', TP / J / 'datos/ConexionBD.java')
    cod(d, 'Transaccion.java (TicketPremium)', TP / J / 'servicios/Transaccion.java')
    d.paso_()
    d.p('Los errores viajan como JSON con los campos estado (ERROR), codigo, mensaje y detalles, y con el código HTTP '
        'de cada situación. Los servicios lanzan ExcepcionServicio con un CodigoError, y MapeadorExcepciones (un '
        'ExceptionMapper de JAX-RS) la convierte en la respuesta; también transforma las rutas inexistentes (404), los '
        'métodos no permitidos (405) y los tipos de contenido no admitidos (415) en el mismo formato, y cualquier falla '
        'no controlada en SYS-001, de modo que el cliente nunca recibe una página de error HTML.')
    cod(d, 'RespuestaDto.java (TicketPremium)', TP / J / 'vista/RespuestaDto.java')
    cod(d, 'MapeadorExcepciones.java (TicketPremium)', TP / J / 'controladores/recursos/MapeadorExcepciones.java')


def servidor_fifa(d):
    s = FIFA
    d.h2('Servidor de la Federación FIFA')
    d.paso_()
    d.p('WS_FIFA_JAVA_REST publica los partidos del Mundial y la disponibilidad de cada localidad (RF-11), y la '
        'actualiza por cada venta de TicketPremium (RF-12). Usa la base fifa_pg21 con el usuario pg21_fifa y su URL '
        'base es http://localhost:8080/WS_FIFA_JAVA_REST/api. Sus rutas son las siguientes:')
    d.datos('Rutas de la API REST de la Federación FIFA (base /api)', ['RF', 'Método', 'Ruta'],
            RUTAS_FIFA, [900, 1900, 5704])
    d.paso_()
    d.p('Todos los recursos están protegidos por FiltroClaveApi, un ContainerRequestFilter que compara la cabecera '
        'X-Clave-Api con la clave api.clave de db.properties y responde 401 con API-001 si falta o no coincide. La '
        'comparación se hace en tiempo constante, y si la clave no está configurada el servicio no atiende (SYS-001).')
    cod(d, 'FiltroClaveApi.java (FIFA)', s / J / 'seguridad/FiltroClaveApi.java')
    d.paso_()
    d.p('PartidoRecurso expone la consulta de partidos con sus localidades y las operaciones con las que TicketPremium '
        'sincroniza un partido que el administrador crea, modifica o elimina. Un POST o PUT sin cuerpo responde 415 '
        'si no trae Content-Type y DATA-001 si trae un JSON vacío, igual que el servidor original.')
    cod(d, 'PartidoRecurso.java', s / J / 'controladores/recursos/PartidoRecurso.java')
    d.paso_()
    d.p('LocalidadRecurso expone la consulta de una localidad y las operaciones decrementar y reintegrar, que reciben '
        'la cantidad de asientos y la referencia de la venta (el número de factura). ServicioDisponibilidad las '
        'ejecuta de forma idempotente: cada movimiento se registra con su referencia en MovimientosDisponibilidad, de '
        'modo que repetir la misma petición no descuenta dos veces (la respuesta trae repetida = true), usar la referencia '
        'con otra cantidad responde FIFA-004 y reintegrar una venta que no existe responde FIFA-005.')
    cod(d, 'LocalidadRecurso.java', s / J / 'controladores/recursos/LocalidadRecurso.java')
    cod(d, 'ServicioDisponibilidad.java', s / J / 'servicios/ServicioDisponibilidad.java')
    d.p('LocalidadDao descuenta la disponibilidad con un UPDATE condicionado a que la capacidad alcance: si dos ventas '
        'llegan a la vez y solo queda espacio para una, la otra no actualiza ninguna fila y responde FIFA-003, sin que '
        'la disponibilidad quede negativa.')
    cod(d, 'LocalidadDao.java', s / J / 'datos/LocalidadDao.java')


def servidor_banco(d):
    s = BANCO
    d.h2('Servidor del Core Bancario')
    d.paso_()
    d.p('WS_BANCO_JAVA_REST evalúa al sujeto de crédito (RF-13), otorga créditos con su tabla de amortización (RF-14) y '
        'cobra con código QR (RF-15). Usa la base banco_pg21 con el usuario pg21_banco y su URL base es '
        'http://localhost:8080/WS_BANCO_JAVA_REST/api. Como la Federación, exige la cabecera X-Clave-Api en todas sus '
        'rutas con la misma clase FiltroClaveApi.')
    d.datos('Rutas de la API REST del Core bancario (base /api)', ['RF', 'Método', 'Ruta'],
            RUTAS_BANCO, [900, 1500, 6104])
    d.paso_()
    d.p('ServicioCredito aplica las reglas del módulo de crédito. Un cliente es sujeto de crédito si está activo en el '
        'banco, tiene al menos un depósito en el último mes, no es hombre menor de 25 años y no tiene un crédito '
        'ACTIVO; si no cumple alguna, la respuesta lista los motivos. El monto máximo es ((promedio de depósitos − '
        'promedio de retiros de los últimos tres meses) × 30 %) × 6. Un crédito se otorga con un plazo de 3 a 18 meses '
        'y la tasa anual de 16.5 %, y su referencia es la factura de TicketPremium: repetir la petición devuelve el '
        'mismo crédito (CRE-005 si se usa con otros datos). Las cuotas se pagan en orden (CRE-008) desde una cuenta '
        'del cliente.')
    cod(d, 'CreditoRecurso.java (Banco)', s / J / 'controladores/recursos/CreditoRecurso.java')
    cod(d, 'ServicioCredito.java', s / J / 'servicios/ServicioCredito.java')
    d.p('CalculadoraAmortizacion arma la tabla de cuota fija: cuota = monto / ((1 − (1 + i)^−n) / i), con i igual a la '
        'tasa anual dividida para 12. Cada fila redondea el interés a centavos y la última cuota paga todo el saldo '
        'restante, de modo que el saldo termina en 0.00.')
    cod(d, 'CalculadoraAmortizacion.java', s / J / 'servicios/CalculadoraAmortizacion.java')
    d.paso_()
    d.p('ServicioCobroQr atiende los cobros con código QR dinámico. TicketPremium crea el cobro con la cuenta destino, '
        'el importe, el concepto, la referencia de la factura y los minutos de vigencia (60 como máximo); el banco '
        'devuelve un token aleatorio y el contenido del QR, que es la dirección de la página de pago del cliente web '
        '(qr.url-base) seguida del token. El pago no recibe importe: se cobra el guardado. Se ejecuta en una '
        'transacción que bloquea el cobro y las dos cuentas en orden, comprueba que el cobro no esté vencido (QR-002), '
        'pagado o anulado (QR-003), que la cuenta sea del cliente (CTA-001), que no sea la misma cuenta que recibe '
        '(QR-005) y que tenga saldo (CTA-002), y registra el débito, el crédito y el pago con su clave de idempotencia. '
        'GeneradorQR dibuja con ZXing la imagen PNG de 300×300 del contenido.')
    cod(d, 'CobroQrRecurso.java', s / J / 'controladores/recursos/CobroQrRecurso.java')
    cod(d, 'ServicioCobroQr.java', s / J / 'servicios/ServicioCobroQr.java')
    cod(d, 'GeneradorQR.java', s / J / 'servicios/GeneradorQR.java')
    d.p('Los parámetros del banco se leen de microprofile-config.properties: la tasa anual, el plazo mínimo y máximo, '
        'la dirección base del QR y la vigencia máxima de un cobro. Si el cliente web se publica en otro equipo, se '
        'cambia qr.url-base para que el código apunte a esa dirección.')
    cod(d, 'microprofile-config.properties (Banco)', s / 'src/main/resources/META-INF/microprofile-config.properties')


def servidor_ticketpremium(d):
    s = TP
    d.h2('Servidor TicketPremium')
    d.paso_()
    d.p('WS_TICKETPREMIUM_JAVA_REST es el único servidor que consumen los clientes. Usa la base ticketpremium_pg21 con '
        'el usuario pg21_ticket, su URL base es http://localhost:8080/WS_TICKETPREMIUM_JAVA_REST/api y cubre los '
        'requisitos RF-01 a RF-10. Todas sus rutas, salvo el inicio de sesión y el registro, exigen la cabecera '
        'Authorization: Bearer <token>; la columna Rol indica qué rol puede invocarlas (Ambos: ADMIN y CLIENTE).')
    d.datos('Rutas de la API REST de TicketPremium (base /api)', ['RF', 'Método', 'Ruta', 'Rol'],
            RUTAS_TP, [800, 1900, 4604, 1200])
    d.p('Los parámetros del negocio se leen de microprofile-config.properties: la duración de la sesión (30 minutos), '
        'la reserva del carrito (10 minutos y hasta 20 asientos), el IVA (15 %), el descuento por pago en efectivo '
        '(12 %), las direcciones de la Federación y el banco con el tiempo máximo de espera (40 segundos), la cuenta '
        'del banco que recibe los cobros, la vigencia del QR y el intervalo de conciliación, y la configuración de la '
        'conversión de moneda.')
    cod(d, 'microprofile-config.properties (TicketPremium)', s / 'src/main/resources/META-INF/microprofile-config.properties')
    d.paso_()
    d.p('AutenticacionRecurso es público para el inicio de sesión y el registro: POST /autenticacion/login recibe la '
        'cédula o el correo y la clave, y devuelve el token, su vencimiento, el rol y los datos del usuario. '
        'ServicioAutenticacion compara la clave con el hash BCrypt de la tabla Clientes; un usuario inactivo responde '
        'AUTH-002. GestorToken emite tokens UUID y guarda en memoria la Sesion con la cédula y el rol; cada validación '
        'correcta renueva los 30 minutos de inactividad y, al reiniciar el servidor, las sesiones se pierden.')
    cod(d, 'AutenticacionRecurso.java', s / J / 'controladores/recursos/AutenticacionRecurso.java')
    cod(d, 'ServicioAutenticacion.java', s / J / 'servicios/ServicioAutenticacion.java')
    cod(d, 'GestorToken.java', s / J / 'seguridad/GestorToken.java')
    d.paso_()
    d.p('Una clase importante es ManejadorAutenticacion (paquete seguridad), que actúa como middleware de los recursos: '
        'es un ContainerRequestFilter con prioridad AUTHENTICATION que lee la cabecera Authorization: Bearer, valida el '
        'token y deja la sesión en la petición; si no es válido, corta la petición con abortWith y responde 401 con '
        'AUTH-003. La anotación @Protegido es un @NameBinding que lleva los roles permitidos: el filtro solo se ejecuta '
        'sobre los recursos que la llevan y responde 403 con AUTH-005 si el rol de la sesión no está entre ellos. Así, '
        'en un mismo recurso las consultas quedan para los dos roles y las escrituras solo para ADMIN.')
    cod(d, 'Protegido.java', s / J / 'seguridad/Protegido.java')
    cod(d, 'ManejadorAutenticacion.java', s / J / 'seguridad/ManejadorAutenticacion.java')
    d.paso_()
    d.p('Los errores de TicketPremium y su estado HTTP se resumen en la tabla siguiente; el detalle de cada código está '
        'en la enumeración CodigoError. Cuando la Federación o el banco responden un error de negocio, TicketPremium lo '
        'devuelve con su propio código (por ejemplo FIFA-003 o CRE-002) y su estado HTTP; si no responden, responde '
        'INT-001 o INT-002 con HTTP 503.')
    d.datos('Códigos de error y estado HTTP de TicketPremium', ['Código', 'Situación', 'HTTP'],
            ERRORES_TP, [2600, 4904, 1000])
    cod(d, 'CodigoError.java (TicketPremium)', s / J / 'modelo/CodigoError.java')
    d.paso_()
    d.p('ServicioCatalogo implementa el CRUD del administrador sobre países, estadios, localidades, partidos y clientes '
        '(RF-03 y RF-04). Crear un partido genera sus asientos con la misma distribución de los datos iniciales y lo '
        'sincroniza con la Federación; no se elimina un registro del que dependen otros (REC-003). Los recursos '
        'PaisRecurso, EstadioRecurso, LocalidadRecurso, PartidoRecurso y ClienteRecurso siguen la misma estructura; se '
        'muestra PartidoRecurso.')
    cod(d, 'PartidoRecurso.java (TicketPremium)', s / J / 'controladores/recursos/PartidoRecurso.java')
    d.paso_()
    d.p('CatalogoRecurso y CarritoRecurso atienden la consulta de partidos y asientos (RF-05) y el carrito (RF-06). '
        'ServicioCarrito toma los precios y la disponibilidad de la Federación, y reserva un asiento solo si está LIBRE '
        'y su partido no empezó (PAR-002), por 10 minutos y hasta 20 asientos (CAR-002). AsientoDao cambia cada estado '
        'con un UPDATE condicionado al estado anterior: si dos personas toman el mismo asiento a la vez, solo una lo '
        'consigue y la otra recibe ASI-002. La hora de referencia es siempre la de la base de datos.')
    cod(d, 'CarritoRecurso.java', s / J / 'controladores/recursos/CarritoRecurso.java')
    cod(d, 'ServicioCarrito.java', s / J / 'servicios/ServicioCarrito.java')
    cod(d, 'AsientoDao.java', s / J / 'datos/AsientoDao.java')
    d.paso_()
    d.p('FacturaRecurso atiende la simulación y la compra (RF-07) y la consulta de facturas (RF-09). ServicioVenta '
        'implementa la compra como una saga con compensación de cuatro pasos: (1) los asientos del carrito pasan a la '
        'factura y la compra se anota en ComprasEnCurso; (2) la Federación baja la disponibilidad de cada localidad con '
        'el número de factura como referencia; (3) el banco aprueba el crédito o genera el cobro QR con la misma '
        'referencia; y (4) una transacción guarda la factura y vende los asientos. Si un paso falla se deshacen los '
        'anteriores: el banco anula, la Federación reintegra y los asientos vuelven al carrito. El total aplica el '
        'descuento del 12 % solo en efectivo y el IVA del 15 % sobre el subtotal con descuento.')
    cod(d, 'FacturaRecurso.java', s / J / 'controladores/recursos/FacturaRecurso.java')
    cod(d, 'ServicioVenta.java', s / J / 'servicios/ServicioVenta.java')
    cod(d, 'CalculadoraFactura.java', s / J / 'servicios/CalculadoraFactura.java')
    d.paso_()
    d.p('Cada asiento facturado registra el nombre y la cédula de su ocupante; los asientos sin ocupante quedan a nombre '
        'del comprador. El nombre solo admite letras, espacios, punto, guion y apóstrofo (FAC-003). ReglaOcupantes '
        'aplica la regla de que una persona no puede ocupar dos asientos a la vez: en una compra se pueden facturar '
        'varios asientos, pero cada cédula ocupa uno solo por partido o entre partidos que se juegan a la misma hora; '
        'cuentan la compra actual y las facturas pagadas o pendientes de QR. Si se incumple responde FAC-007 con el '
        'detalle de cada conflicto. Al guardar la factura repite la comprobación con las cédulas bloqueadas en la tabla '
        'BloqueosOcupante, siempre en el mismo orden, para que dos compras simultáneas no asignen a la misma persona.')
    cod(d, 'ReglaOcupantes.java', s / J / 'servicios/ReglaOcupantes.java')
    d.paso_()
    d.p('El paquete integracion contiene los clientes HTTP de los otros sistemas. ClienteRest envía la clave en '
        'X-Clave-Api, lee el sobre {estado, codigo, mensaje, datos} y convierte un error de negocio del otro sistema en '
        'ExcepcionRemota; si el sistema no responde, no está desplegado o no acepta la clave, lanza INT-001 o INT-002. '
        'ClienteFifaRest y ClienteBancoRest arman la ruta y el cuerpo de cada operación.')
    cod(d, 'ClienteRest.java', s / J / 'integracion/ClienteRest.java')
    cod(d, 'ClienteBancoRest.java', s / J / 'integracion/ClienteBancoRest.java')
    d.p('Como los tres servidores pueden estar en el mismo Payara, cuyo pool HTTP tiene 5 hilos por defecto, las '
        'peticiones que esperan a la Federación o al banco se atienden con EjecutorPeticiones, un grupo de hilos propio '
        'creado con ManagedThreadFactory: si cinco compras simultáneas ocuparan los hilos HTTP, no quedaría ninguno '
        'para que la Federación y el banco les respondan.')
    cod(d, 'EjecutorPeticiones.java', s / J / 'controladores/recursos/EjecutorPeticiones.java')
    d.paso_()
    d.p('PagoQrRecurso y ServicioPagoQr atienden el pago de una factura con QR (RF-08): muestran el cobro, su imagen y '
        'el comprobante, pagan desde una cuenta del cliente en el banco y cancelan un cobro pendiente. ConciliadorQr es '
        'una tarea de fondo programada con ManagedScheduledExecutorService que, cada 30 segundos, pone al día las '
        'facturas PENDIENTE_QR (pagadas, vencidas o anuladas en el banco) y termina de deshacer las compras que quedaron '
        'en ComprasEnCurso; se detiene al replegar la aplicación.')
    cod(d, 'ServicioPagoQr.java', s / J / 'servicios/ServicioPagoQr.java')
    cod(d, 'ConciliadorQr.java', s / J / 'servicios/ConciliadorQr.java')
    d.paso_()
    d.p('ServicioConversion consulta la tasa en https://api.frankfurter.dev/v2/rate/{origen}/{destino}, la guarda en '
        'caché durante 30 minutos y, si la API falla, usa la última tasa conocida con un aviso; una moneda fuera de la '
        'lista conversion.monedas responde CNV-001. ServicioMapaEstadios devuelve los estadios con sus coordenadas y el '
        'aeropuerto de referencia, y pide a OSRM la ruta en auto con alternativas, señalando la más rápida y la más '
        'corta (EXT-004 si OSRM no responde).')
    cod(d, 'ServicioConversion.java', s / J / 'servicios/ServicioConversion.java')
    cod(d, 'OsrmClient.java', s / J / 'integracion/OsrmClient.java')
    d.paso_()
    d.p('Con el túnel SSM abierto se compilan los tres proyectos con Clean and Build y se despliegan en Payara en el '
        'orden Federación, banco y TicketPremium, desde NetBeans o con asadmin deploy --force=true '
        'target\\<proyecto>.war. Las tres aplicaciones arrancan solas al reiniciar Payara. En la raíz de cada contexto '
        'se muestra una página de bienvenida y la API está en /api. Para comprobar el servicio sin un cliente se inicia '
        'sesión con curl o Postman enviando POST /api/autenticacion/login con el cuerpo {"usuario":"1712345678",'
        '"clave":"cliente123"} y, con el token recibido, se consulta GET /api/catalogo/partidos con la cabecera '
        'Authorization: Bearer <token>; sin la cabecera, la misma ruta responde 401 con AUTH-003.')
    d.p('Las clases del paquete pruebas se ejecutan con Run File contra los servidores desplegados, comprueban el código '
        'de error y el estado HTTP de cada respuesta y terminan con el mensaje PRUEBA APROBADA. TicketPremium tiene '
        'PruebaConexion, PruebaFacturacion, PruebaVentaEfectivo, PruebaVentaCredito, PruebaVentaQR, '
        'PruebaConcurrenciaAsiento, PruebaOcupantes, PruebaPartidoJugado, PruebaPermisos, PruebaReporte, '
        'PruebaConversion y PruebaCompensacion (esta última se ejecuta con el banco deshabilitado en Payara para '
        'comprobar que la Federación reintegra y los asientos vuelven al carrito). La Federación tiene PruebaConexion y '
        'PruebaFifa, y el banco PruebaConexion, PruebaAmortizacion, PruebaSujetoCredito, PruebaMontoMaximo y '
        'PruebaPagoQR.')
    cod(d, 'PruebaOcupantes.java', s / J / 'pruebas/PruebaOcupantes.java')


# =============================================================================================
def consola(d):
    c = CON
    d.h2('Cliente Consola')
    d.paso_()
    d.p('Para el cliente consola se usó NetBeans. Se crea un nuevo proyecto con la categoría Java with Maven y el tipo '
        'de proyecto Java Application.')
    d.reusar_('Creación del proyecto Java Application con Maven', JAVA_APP)
    d.paso_()
    d.p('Se asigna el nombre WS_TICKETPREMIUM_JAVA_REST_CLICON, se selecciona como ubicación la carpeta 04. CLICON y '
        'se configura el Group Id ec.edu.monster. Una vez creado el proyecto se generan los paquetes del patrón MVC: '
        'ec.edu.monster.servicio (consumo de la API REST), ec.edu.monster.modelo, ec.edu.monster.vista, '
        'ec.edu.monster.controlador, ec.edu.monster.util y ec.edu.monster.pruebas.')
    d.paso_()
    d.p('En el archivo pom.xml se agregan Gson 2.13.1, que lee y escribe el JSON, y javase 3.5.3 de ZXing, que lee el '
        'código QR desde una imagen para pagarlo. Las peticiones HTTP se hacen con java.net.http.HttpClient, incluido '
        'en el JDK. El plugin exec-maven-plugin permite ejecutar la consola con mvn compile exec:java, y la clase '
        'principal es ec.edu.monster.WS_TICKETPREMIUM_JAVA_REST_CLICON.')
    cod(d, 'pom.xml del cliente consola', c / 'pom.xml')
    d.paso_()
    d.p('La URL base de la API se toma de la propiedad -Dservidor.url o, si no se indica, del archivo '
        'src/main/resources/servidor.properties, siempre con /api al final. Para usar un servidor en otro equipo de la '
        'red se cambia localhost por su dirección IP.')
    cod(d, 'servidor.properties', c / 'src/main/resources/servidor.properties')
    d.paso_()
    d.p('El paquete servicio contiene ContratoRESTTicketPremium, el espejo del JSON que devuelve la API (las clases que '
        'Gson llena por nombre de campo), y ClienteRESTTicketPremium, la única clase que conoce HTTP, JSON y las rutas: '
        'arma cada petición, envía el token en la cabecera Authorization: Bearer, guarda la sesión activa con el rol y '
        'convierte las respuestas en objetos del modelo y los errores JSON {estado, codigo, mensaje, detalles} en '
        'ErrorServicioModelo. Nunca se conecta a la base de datos, a la Federación ni al banco. La misma clase se usa, '
        'copiada, en los clientes de escritorio y web.')
    cod(d, 'ClienteRESTTicketPremium.java', c / J / 'servicio/ClienteRESTTicketPremium.java')
    d.paso_()
    d.p('El paquete modelo contiene clases simples con los datos que maneja la consola: sesión, países, estadios, '
        'localidades, partidos con su plano por sectores y filas, asientos, carrito, cotización, facturas con su '
        'detalle, créditos con sus cuotas, cobros y pagos QR, conversiones y rutas. El paquete util contiene EntradaUtil, '
        'que valida los datos ingresados por teclado.')
    d.paso_()
    d.p('Los controladores coordinan los menús según el rol: MenuControlador atiende el inicio de sesión, el registro y '
        'el menú principal; CompraControlador la reserva de asientos de distintos partidos, el carrito, la cotización, '
        'la compra en efectivo, a crédito o con QR con los ocupantes de cada asiento, las facturas y los créditos; '
        'AdministracionControlador el CRUD del administrador, el plano detallado y el resumen de ventas; y '
        'MashupControlador la conversión de moneda y la ruta al estadio. VistaConsola presenta los menús, las tablas y '
        'los errores. Las operaciones que escriben datos piden confirmación, y una respuesta vacía en [s/N] cancela.')
    cod(d, 'CompraControlador.java (consola)', c / J / 'controlador/CompraControlador.java')
    cod(d, 'MashupControlador.java (consola)', c / J / 'controlador/MashupControlador.java')
    d.paso_()
    d.p('Con los servidores desplegados se ejecuta la consola desde su carpeta con .\\ejecutar.ps1 o con mvn compile '
        'exec:java. La clase ec.edu.monster.pruebas.PruebaConsolaREST comprueba el inicio de sesión y las consultas del '
        'catálogo sin modificar datos: se ejecuta con .\\ejecutar.ps1 -Verificar seguido de la cédula y la clave.')


def escritorio(d):
    e = ESC
    d.h2('Cliente de Escritorio')
    d.p('El cliente de escritorio se desarrolló en Java Swing y consume la API REST con HttpClient y Gson. Su '
        'estructura separa las pantallas, los controladores, el acceso a la API y los datos, y ofrece las mismas '
        'funciones que la consola: el cliente elige partidos, marca los asientos en el plano del estadio, revisa el '
        'carrito, compra en efectivo, a crédito o con QR, paga el QR, consulta sus facturas y créditos, convierte '
        'importes y ve el mapa de estadios con la ruta; el administrador mantiene los catálogos y los clientes, ve el '
        'plano de ventas y el reporte por partido.')
    d.paso_()
    d.p('En NetBeans se selecciona File > New Project > Java with Maven > Java Application con los siguientes valores:')
    d.reusar_('Creación del proyecto Java Application con Maven para el cliente de escritorio', JAVA_APP)
    for v in ('Project Name: WS_TICKETPREMIUM_JAVA_REST_CLIESC', 'Group Id: ec.edu.monster',
              'Artifact Id: WS_TICKETPREMIUM_JAVA_REST_CLIESC', 'Package: ec.edu.monster'):
        d.vineta(v)
    d.paso_()
    d.p('En el pom.xml se agregan Gson 2.13.1, jxmapviewer2 2.8, que dibuja el mapa de estadios con las teselas de '
        'OpenStreetMap, y javase 3.5.3 de ZXing, que lee el código QR desde una imagen. La URL de la API se configura '
        'en src/main/resources/servidor.properties, con /api al final, que junto a las carpetas fuentes (tipografía '
        'Plus Jakarta Sans) e imagenes (fotoLogin.jpg de la pantalla de acceso) forma los recursos del proyecto.')
    cod(d, 'pom.xml del cliente de escritorio', e / 'pom.xml')
    d.paso_()
    d.p('Se crean los paquetes ec.edu.monster.servicio (la misma ClienteRESTTicketPremium de la consola), modelo, vista '
        'y controlador. Cada pantalla de la vista tiene su controlador; ControladorBase reúne la ejecución de las '
        'peticiones en segundo plano, para que la ventana no se bloquee mientras espera al servidor, y la lectura de '
        'los errores de la API: si el código es AUTH-003, la sesión venció y se vuelve al inicio de sesión.')
    cod(d, 'ControladorBase.java (escritorio)', e / J / 'controlador/ControladorBase.java')
    cod(d, 'LoginControlador.java (escritorio)', e / J / 'controlador/LoginControlador.java')
    d.paso_()
    d.p('AsientosVista dibuja el plano del estadio por sectores y filas con el estado de cada asiento, y CompraControlador '
        'envía la compra con la forma de pago, el plazo y los ocupantes; si el servidor la rechaza, por ejemplo con FAC-007 o '
        'PAR-002, la pantalla muestra el mensaje del error. MapaEstadios dibuja con JXMapViewer2 '
        'los estadios y la ruta que devuelve el servidor, sin llamar a OSRM desde el cliente.')
    cod(d, 'CompraControlador.java (escritorio)', e / J / 'controlador/CompraControlador.java')
    cod(d, 'MapaEstadios.java', e / J / 'vista/MapaEstadios.java')
    d.paso_()
    d.p('Se ejecuta Clean and Build desde NetBeans o mvn clean compile en la terminal del proyecto, y después Run '
        'Project con los servidores desplegados. La ventana se abre con el inicio de sesión; se ingresa con la cédula o '
        'el correo y la clave de uno de los usuarios de prueba.')


def web(d):
    w = WEB
    d.h2('Cliente Web')
    d.p('El cliente web es una aplicación Jakarta EE que se despliega en el mismo Payara. Sigue el patrón MVC: los '
        'servlets del paquete controlador atienden las peticiones, las páginas JSP de WEB-INF/vista muestran la '
        'información y el paquete servicio consume la API REST con ClienteRESTTicketPremium. Además de las funciones de '
        'los otros clientes, contiene la página /PagoQR/{token}, que es la dirección a la que apunta el código QR del '
        'banco: al escanearlo con el celular se abre el cobro para pagarlo después de iniciar sesión.')
    d.paso_()
    d.p('En NetBeans se selecciona File > New Project > Java with Maven > Web Application.')
    d.reusar_('Creación del proyecto web', WEB_NUEVO)
    d.paso_()
    d.p('Se asigna el nombre WS_TICKETPREMIUM_JAVA_REST_CLIWEB con el Group Id ec.edu.monster y se selecciona el '
        'servidor Payara con Jakarta EE 11. El pom.xml declara jakartaee-api 11.0.0 (Servlets, JSP y JSTL) con alcance '
        'provided porque Payara ya lo incluye, y empaqueta Gson 2.13.1 para el JSON de la API.')
    cod(d, 'pom.xml del cliente web', w / 'pom.xml')
    d.p('En web.xml se fija la codificación UTF-8 y la duración de la sesión, igual a la del token del servidor; la '
        'cookie de sesión es http-only.')
    cod(d, 'web.xml', w / 'src/main/webapp/WEB-INF/web.xml')
    d.paso_()
    d.p('Se crean los paquetes ec.edu.monster.controlador, modelo, servicio y vista, la carpeta WEB-INF/vista para las '
        'páginas JSP, WEB-INF/tags para los componentes reutilizables (plano, sector, asiento, tablas de facturas y de '
        'amortización, comprobante QR) y las carpetas css, js, fuentes e img para los recursos. Cada sesión del '
        'navegador guarda su propio ClienteRESTTicketPremium en la sesión HTTP, de modo que el token del servidor nunca '
        'llega al HTML. La URL de la API se configura en servidor.properties o al iniciar Payara con -Dservidor.url.')
    d.paso_()
    d.p('Cada controlador es un servlet que extiende ControladorBase, que reúne la navegación a las vistas JSP, los '
        'avisos entre redirecciones y la lectura de los errores de la API. FiltroSesion redirige al inicio de sesión '
        'cuando se intenta abrir una página protegida sin haber ingresado; si lo que se abrió es el enlace de un código QR, después de iniciar sesión vuelve al cobro. '
        'FiltroCsrf exige un token CSRF en todos los formularios POST, y EscuchaSesion cierra la sesión en el servidor '
        'REST cuando termina la sesión web.')
    cod(d, 'ControladorBase.java (web)', w / J / 'controlador/ControladorBase.java')
    cod(d, 'FiltroSesion.java', w / J / 'controlador/FiltroSesion.java')
    cod(d, 'FiltroCsrf.java', w / J / 'controlador/FiltroCsrf.java')
    cod(d, 'CompraControlador.java (web)', w / J / 'controlador/CompraControlador.java')
    d.paso_()
    d.p('Las páginas JSP están en WEB-INF/vista, por lo que solo se muestran a través de los controladores. Usan las '
        'etiquetas JSTL, los componentes de WEB-INF/tags y la hoja de estilos css/ticketpremium.css. Se muestran '
        'asientos.jsp, que dibuja el plano del estadio, y pago.jsp, que pide la forma de pago y los ocupantes; las demás '
        'siguen la misma estructura. El script js/mapa.js dibuja con Leaflet los estadios y la ruta recibidos del '
        'servidor, y js/lectorqr.js lee el código QR con la cámara del navegador.')
    cod(d, 'asientos.jsp', w / 'src/main/webapp/WEB-INF/vista/asientos.jsp')
    cod(d, 'pago.jsp', w / 'src/main/webapp/WEB-INF/vista/pago.jsp')
    cod(d, 'js/mapa.js', w / 'src/main/webapp/js/mapa.js')
    d.paso_()
    d.p('Con los servidores desplegados se ejecuta Clean and Build y se despliega el WAR en Payara. La aplicación se abre '
        'en http://localhost:8080/WS_TICKETPREMIUM_JAVA_REST_CLIWEB/login; desde otro equipo de la red se reemplaza '
        'localhost por la dirección IP del servidor.')


def movil(d):
    m = MOV
    d.h2('Cliente Móvil')
    d.p('El cliente móvil es una aplicación Android nativa desarrollada en Android Studio. Sigue el mismo patrón MVC '
        'que los demás clientes: las clases de modelo, servicio y controlador están en Java y las pantallas en Kotlin '
        'con Jetpack Compose. Ofrece el catálogo de partidos, el plano de asientos, el carrito, la compra con las tres '
        'formas de pago, el pago con QR leyendo el código con la cámara, las facturas y los créditos, la conversión, el '
        'mapa de estadios con la ruta desde la ubicación GPS y, para el administrador, los catálogos y el reporte.')
    d.paso_()
    d.p('En Android Studio se selecciona File > New > New Project y la plantilla Empty Activity, que utiliza Jetpack Compose.')
    d.reusar_('Creación del proyecto en Android Studio', ANDROID_NUEVO)
    d.paso_()
    d.p('Se configura el proyecto con los siguientes valores:')
    for v in ('Nombre: el de la carpeta 04. CLIMOV del proyecto', 'Paquete (namespace): ec.edu.monster',
              'Identificador de la aplicación (applicationId): ec.edu.monster.ticketpremium.pg21',
              'SDK mínimo: API 26; targetSdk: 37',
              'Lenguaje de configuración de compilación: Kotlin DSL (build.gradle.kts)'):
        d.vineta(v)
    d.paso_()
    d.p('En el archivo app/build.gradle.kts se habilitan Compose y BuildConfig, se crea el campo URL_SERVIDOR con la '
        'dirección de la API y se agregan las librerías Gson (JSON), osmdroid (mapa de estadios) y ZXing Android '
        'Embedded (lectura del QR con la cámara). El valor de URL_SERVIDOR se toma de la propiedad servidor.url del '
        'archivo gradle.properties; si no existe se usa la dirección 10.0.2.2, con la que el emulador de Android llega '
        'al localhost del computador. Las versiones de las librerías se centralizan en gradle/libs.versions.toml.')
    cod(d, 'app/build.gradle.kts', m / 'app/build.gradle.kts')
    cod(d, 'gradle/libs.versions.toml', m / 'gradle/libs.versions.toml')
    d.paso_()
    d.p('En AndroidManifest.xml se declaran los permisos de red, cámara y ubicación, la configuración de seguridad de '
        'red y las actividades de la aplicación, con LoginActivity como pantalla inicial. Como la API se publica por '
        'HTTP, el archivo res/xml/network_security_config.xml permite el tráfico sin cifrar solo hacia 10.0.2.2, localhost y '
        'la IP del servidor en la red, y la compilación debug usa '
        'src/debug/res/xml/network_security_config.xml, que permite HTTP hacia cualquier dirección para probar con el '
        'emulador o con un celular físico en la misma red.')
    cod(d, 'AndroidManifest.xml', m / 'app/src/main/AndroidManifest.xml')
    cod(d, 'network_security_config.xml (debug)', m / 'app/src/debug/res/xml/network_security_config.xml')
    d.paso_()
    d.p('El paquete servicio contiene el acceso al servidor. ClienteRest centraliza el transporte: abre la conexión con '
        'HttpURLConnection, agrega la cabecera Authorization: Bearer cuando hay sesión, envía el cuerpo en JSON con Gson '
        'y convierte las respuestas de error en ErrorServicioModelo con su código y sus detalles. '
        'AutenticacionRestService, PartidoRestService, CompraRestService, AdministracionRestService, '
        'ConversionRestService y MapaRestService arman la ruta y el cuerpo de cada operación, y MapeoRest convierte el '
        'JSON de la respuesta en objetos del modelo.')
    cod(d, 'ClienteRest.java', m / JM / 'servicio/ClienteRest.java')
    cod(d, 'CompraRestService.java', m / JM / 'servicio/CompraRestService.java')
    d.paso_()
    d.p('Las pantallas están en el paquete vista. Cada actividad extiende ActividadBase y dibuja su contenido con '
        'Compose; los controladores ejecutan las peticiones fuera del hilo principal y devuelven el resultado a la '
        'pantalla. AsientosActivity muestra el plano del estadio con el estado de cada asiento y permite agregarlos al '
        'carrito.')
    cod(d, 'AsientosActivity.kt', m / JM / 'vista/AsientosActivity.kt')
    d.paso_()
    d.p('Se sincroniza el proyecto con Gradle y se ejecuta en un emulador o en un celular. En el emulador se usa la '
        'dirección por defecto; en un celular físico se coloca en gradle.properties la propiedad '
        'servidor.url=http://<IP del servidor>:8080/WS_TICKETPREMIUM_JAVA_REST/api, y el celular debe estar en la '
        'misma red que el servidor.')


# =============================================================================================
def cierre(d):
    d.h1('CONCLUSIONES')
    for c in (
            'La ERS establece el alcance funcional y tecnológico que organiza este manual: tres servidores RESTful Java, '
            'cada uno con su base MySQL en AWS RDS, y cuatro clientes. El sistema cubre los requisitos RF-01 a RF-15: la '
            'venta de boletos de TicketPremium con sus catálogos, el carrito y las tres formas de pago, la disponibilidad '
            'de la Federación y el crédito y los cobros QR del banco.',
            'Separar el sistema en tres servicios con su propia base, comunicados solo por sus API REST, refleja que la '
            'información tiene dueños distintos. La saga con compensación y las llamadas idempotentes por número de '
            'factura evitan las ventas a medias sin necesidad de una transacción que abarque las tres bases, y la tabla '
            'ComprasEnCurso con la conciliación periódica cubre el caso en que el servidor se detiene a la mitad.',
            'Las reglas de concurrencia se resuelven en la base de datos: los UPDATE condicionados impiden vender dos '
            'veces un asiento o dejar negativa una disponibilidad, y el bloqueo por cédula impide que dos compras '
            'simultáneas asignen dos asientos a la misma persona. Las reglas se validan siempre en el servidor, por lo '
            'que los cuatro clientes obtienen el mismo resultado.',
            'Migrar los servidores de .NET a Java conservando las rutas, los códigos de error y el formato JSON permitió '
            'que los clientes se desarrollaran contra un contrato estable. Los códigos de estado HTTP junto con el cuerpo '
            '{estado, codigo, mensaje, detalles} hacen que cada error sea fácil de interpretar en cualquier cliente y de '
            'probar con curl o Postman.'):
        d.conclusion(c)
    d.h1('RECOMENDACIONES')
    for r in (
            'Verificar la dirección de la API configurada en cada cliente antes de ejecutarlo, siempre con /api al final: '
            'servidor.url en servidor.properties (o -Dservidor.url) en la consola, el escritorio y la web, y servidor.url '
            'en gradle.properties en el cliente móvil.',
            'Desplegar los servidores en el orden Federación, banco y TicketPremium, y comprobar que las claves de API de '
            'db.properties coinciden entre TicketPremium y los otros dos sistemas.',
            'Cambiar qr.url-base del banco cuando el cliente web se publique en otro equipo, para que el código QR abra la '
            'página de pago correcta desde el celular.',
            'Abrir el túnel SSM antes de desplegar los servidores y apagar la base con .\\aws-bdd.ps1 apagar mysql al '
            'terminar, para no consumir los créditos de AWS.',
            'Cambiar las claves de los usuarios pg21_ en 00_usuarios.sql y en db.properties, y no subir los archivos '
            'db.properties al repositorio.',
            'Recargar los scripts del banco antes de presentar, porque las reglas de crédito dependen de las fechas de los '
            'movimientos, y avisar al grupo antes de recargar cualquier base de la instancia compartida.',
            'Publicar las API mediante HTTPS en un entorno productivo, porque el token Bearer y la clave de API viajan en '
            'cabeceras; el cliente móvil solo admite HTTP en la compilación de desarrollo.'):
        d.vineta(r, num=11)
    d.h1('REFERENCIAS BIBLIOGRÁFICAS')
    for ref in (
            'MVC: Oracle. (s. f.). Developing with EJB and JPA Components. https://docs.oracle.com/middleware/12213/jdev/user-guide/developing-ejb-and-jpa-components1.htm',
            'REST: Fielding, R. T. (2000). Architectural Styles and the Design of Network-based Software Architectures [Tesis doctoral, University of California, Irvine]. https://ics.uci.edu/~fielding/pubs/dissertation/top.htm',
            'HTTP: Fielding, R., Nottingham, M., & Reschke, J. (2022). HTTP Semantics (RFC 9110). IETF. https://www.rfc-editor.org/rfc/rfc9110',
            'JSON: Bray, T. (2017). The JavaScript Object Notation (JSON) Data Interchange Format (RFC 8259). IETF. https://www.rfc-editor.org/rfc/rfc8259',
            'Token Bearer: Jones, M., & Hardt, D. (2012). The OAuth 2.0 Authorization Framework: Bearer Token Usage (RFC 6750). IETF. https://www.rfc-editor.org/rfc/rfc6750',
            'Saga: Richardson, C. (s. f.). Pattern: Saga. Microservices.io. https://microservices.io/patterns/data/saga.html',
            'JAX-RS: Eclipse Foundation. (s. f.). Jakarta RESTful Web Services. https://jakarta.ee/specifications/restful-ws/',
            'Jakarta Concurrency: Eclipse Foundation. (s. f.). Jakarta Concurrency. https://jakarta.ee/specifications/concurrency/',
            'MicroProfile Config: Eclipse Foundation. (s. f.). MicroProfile Config. https://microprofile.io/specifications/config/',
            'Payara: Payara Services Ltd. (s. f.). Payara Server Documentation. https://docs.payara.fish/',
            'HttpClient: Oracle. (s. f.). java.net.http.HttpClient. Java SE 21 API. https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.html',
            'Gson: Google. (s. f.). Gson. https://github.com/google/gson',
            'MySQL: Oracle Corporation. (s. f.). MySQL 8.4 Reference Manual. https://dev.mysql.com/doc/refman/8.4/en/',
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
            'Android: Google. (s. f.). Jetpack Compose. Android Developers. https://developer.android.com/develop/ui/compose',
            'osmdroid: osmdroid. (s. f.). osmdroid. https://github.com/osmdroid/osmdroid'):
        d.referencia(ref)


def construir(d):
    introduccion(d)
    objetivos(d)
    marco_teorico(d)
    requisitos(d)
    base_datos(d)
    servidor_comun(d)
    servidor_fifa(d)
    servidor_banco(d)
    servidor_ticketpremium(d)
    consola(d)
    escritorio(d)
    web(d)
    movil(d)
    cierre(d)
