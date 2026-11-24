# Contenido del informe del Laboratorio Cisco DevNet 8.8.3 (API REST del controlador SDN de Packet Tracer) - GR03
# Formato: plantilla_gr03.docx. Las capturas se incrustan.
# Uso: python build.py "<salida>.docx" contenido_lab_8_8_3_rest
from pathlib import Path

from docxlib import Doc

REPO = Path(__file__).resolve().parents[3]
LAB = REPO / 'PARCIAL2/TI.2.3. APIs_CISCO_DEVNET_NRC36884_GR03/03. LAB_8.8.3_SDN_REST'
CAP = LAB / '01. DOCUMENTACION/capturas'
PY = LAB / '03. SCRIPTS PYTHON'

TEMA = 'INFORME DEL LABORATORIO 8.8.3: IMPLEMENTAR API REST CON UN CONTROLADOR SDN EN '
PORTADA = [
    ('MANUAL DE CONFIGURACIÓN SISTEMA CONVERSIÓN UNIDADES MONSTER CON SOAP SIN BDD EN ', TEMA),
    ('MANUAL DE CONFIGURACIÓN SISTEMA CONVERSIÓN DE UNIDADES CON SOAP SIN BDD EN ', TEMA),
    ('DOTNET', 'POSTMAN Y PYTHON'),
    ('24/', '23/'),
    ('10', '11'),
]


def leer(ruta):
    with open(ruta, encoding='utf-8-sig') as f:
        return f.read()


def captura(d, titulo, nombre, faltante, **kw):
    """Incrusta la captura si existe; si no, deja el recuadro para pegarla."""
    ruta = CAP / nombre
    if ruta.exists():
        d.imagen_(titulo, ruta, **kw)
    else:
        d.figura_(titulo, faltante)


def construir():
    d = Doc()
    introduccion(d)
    objetivos(d)
    marco_teorico(d)
    d.h1_('DESARROLLO DEL LABORATORIO')
    parte1(d)
    parte2(d)
    parte3(d)
    parte4(d)
    parte5(d)
    parte6(d)
    resultados(d)
    conclusiones(d)
    recomendaciones(d)
    referencias(d)
    return d


# ---------------------------------------------------------------------- INTRODUCCIÓN
def introduccion(d):
    d.h1_('INTRODUCCIÓN')
    d.p('En el Laboratorio 8.8.2 se administró la red desde la interfaz web del controlador SDN PT-Controller0. Esa interfaz '
        'es cómoda para una persona, pero no sirve para integrar el controlador con otros sistemas ni para automatizar tareas. '
        'Para eso los controladores exponen una interfaz hacia el norte (northbound): una API REST que entrega en JSON la misma '
        'información que se ve en el panel.')
    d.p('El Laboratorio 8.8.3 del curso Cisco DevNet Associate, "Implementar API REST con un controlador SDN", consume esa API '
        'desde fuera de Packet Tracer. El acceso sigue un esquema de autenticación por ticket: primero se envían el usuario y la '
        'contraseña a POST /api/v1/ticket, que devuelve un serviceTicket, y luego cada consulta lo presenta en el encabezado '
        'X-Auth-Token.')
    d.p('Este informe documenta la ejecución por el Grupo 03 en Windows: la verificación del acceso externo, la obtención del '
        'ticket y las consultas de dispositivos de red y de hosts con Postman, los mismos pasos con scripts de Python en Visual '
        'Studio Code y, finalmente, su ejecución dentro de Packet Tracer desde la pestaña Programming del Administrador. Respecto '
        'del material de referencia, los scripts solicitan su propio ticket en lugar de tenerlo escrito en el código, muestran '
        'los resultados en forma de tabla e informan con claridad cuando el controlador no está disponible.')


# ---------------------------------------------------------------------- OBJETIVOS
def objetivos(d):
    d.h1_('OBJETIVOS')
    d.h2('Objetivo General')
    d.p('Consumir la API REST del controlador SDN de Packet Tracer desde Postman, desde Python y desde el entorno de '
        'programación de Packet Tracer, comprendiendo la autenticación por ticket y la estructura de las respuestas JSON.')
    d.h2('Objetivos Específicos')
    d.vineta('Habilitar y verificar el acceso externo a la API REST del controlador en el puerto 58000.')
    d.vineta('Consultar la documentación de la API en el propio controlador.')
    d.vineta('Solicitar un ticket de servicio con Postman y usarlo para consultar dispositivos de red y hosts.')
    d.vineta('Automatizar las mismas consultas con scripts de Python que procesan el JSON y muestran solo los datos útiles.')
    d.vineta('Ejecutar las consultas desde un equipo de la red simulada con el entorno de Python de Packet Tracer.')


# ---------------------------------------------------------------------- MARCO TEÓRICO
def marco_teorico(d):
    d.h1_('MARCO TEÓRICO')
    d.h2('API northbound de un controlador SDN')
    d.p('Un controlador SDN se comunica con los dispositivos de red por interfaces hacia el sur (southbound), como la CLI, SNMP '
        'o NETCONF, y con las aplicaciones por interfaces hacia el norte (northbound). La API northbound suele ser REST: cada '
        'recurso del controlador, como el inventario de dispositivos o la lista de hosts, se identifica con una URL y se consulta '
        'con los métodos de HTTP. Así, un programa puede obtener el estado de toda la red con una sola solicitud, sin conectarse '
        'a cada equipo.')
    d.h2('Autenticación por ticket')
    d.p('La API del PT-Controller0 no recibe el usuario y la contraseña en cada solicitud. El cliente los envía una vez a '
        'POST /api/v1/ticket y recibe un serviceTicket, un identificador temporal de sesión. Las demás solicitudes lo incluyen en '
        'el encabezado X-Auth-Token. El ticket caduca después de 900 segundos sin uso (idleTimeout) o de 3600 segundos en total '
        '(sessionTimeout). Sin ticket, el controlador responde con el error REST_API_EXTERNAL_ACCESS.')
    d.datos('Recursos de la API usados en el laboratorio',
            ['Método y recurso', 'Encabezados', 'Respuesta'],
            [['POST /api/v1/ticket', 'Content-Type: application/json',
              '201 Created con serviceTicket, idleTimeout y sessionTimeout'],
             ['GET /api/v1/network-device', 'X-Auth-Token: <ticket>',
              '200 OK con los dispositivos de red: hostname, platformId, managementIpAddress, softwareVersion, etc.'],
             ['GET /api/v1/host', 'X-Auth-Token: <ticket>',
              '200 OK con los hosts: hostName, hostIp, hostMac, connectedInterfaceName, etc.']],
            [2500, 2400, 3604])
    d.h2('Postman')
    d.p('Postman es una aplicación para construir, enviar y documentar solicitudes HTTP. Permite elegir el método, la URL, los '
        'encabezados y el cuerpo, ver la respuesta con su código de estado y su tiempo, y agrupar las solicitudes en colecciones '
        'con variables y pruebas automáticas. Es la herramienta habitual para explorar una API antes de programarla.')
    d.h2('Python con requests y el entorno de Packet Tracer')
    d.p('Con la librería requests, un script de Python envía las mismas solicitudes que Postman y procesa la respuesta: '
        'resp.json() convierte el JSON en listas y diccionarios, que se recorren con un bucle para mostrar solo los campos de '
        'interés. Packet Tracer incluye además un entorno de programación propio (pestaña Programming de los equipos finales) '
        'con un intérprete de Python que puede enviar solicitudes HTTP dentro de la red simulada.')


# ---------------------------------------------------------------------- DESARROLLO
def parte1(d):
    d.h2('Parte 1: Preparar el entorno de trabajo')
    d.p('El manual usa la máquina virtual DEVASC. El grupo trabajó en Windows 11 con Cisco Packet Tracer 8.2.2, Postman '
        '(aplicación de escritorio), Visual Studio Code y Python 3.15 con la librería requests, el mismo entorno del Laboratorio '
        '8.6.7. La actividad se abrió desde el archivo LAB_8.8.3_SDN_REST_GR03.pka, con el resto de actividades cerradas para que '
        'solo un controlador use el puerto 58000.')
    d.imagen_('Archivos del laboratorio en Visual Studio Code', CAP / 'P1_scripts_vscode.png', alto_max_cm=7)
    d.datos('Archivos del laboratorio',
            ['Archivo', 'Función'],
            [['01_get-ticket.py', 'Solicitar un ticket de servicio y mostrarlo'],
             ['02_get-network-device.py', 'Listar los dispositivos de red: hostname, plataforma e IP de administración'],
             ['03_get-host.py', 'Listar los hosts: nombre, IP, MAC e interfaz del switch'],
             ['comun.py', 'URL base, credenciales, obtención del ticket y consulta con X-Auth-Token'],
             ['packet_tracer/main_get-host.py', 'Versión para Admin > Programming: hosts'],
             ['packet_tracer/main_get-network-device.py', 'Versión para Admin > Programming: dispositivos de red'],
             ['LAB_8.8.3_PT_Controller_GR03.postman_collection.json', 'Colección de Postman con las cuatro solicitudes']],
            [3600, 4904])


def parte2(d):
    d.h2('Parte 2: Verificar el acceso externo a Packet Tracer')
    d.paso_('Habilitar el acceso externo')
    d.p('En Options > Preferences > Miscellaneous, en External Network Access, se comprobó que estuviera marcada la opción '
        'Enable External Access for Network Controller REST API. Sin ella, ningún programa fuera de Packet Tracer puede '
        'comunicarse con el controlador.')
    d.imagen_('Acceso externo habilitado en las preferencias de Packet Tracer', CAP / 'P2_preferences.png', alto_max_cm=12)
    d.paso_('Activar la API del controlador')
    d.p('En PT-Controller0 > Config > REAL WORLD > Controller se marcó Access Enabled. El estado del servidor indica Listening '
        'on port 58000: la API queda publicada en http://localhost:58000 del equipo anfitrión.')
    d.imagen_('API del controlador escuchando en el puerto 58000', CAP / 'P2_controller_listening.png', alto_max_cm=6)
    d.paso_('Probar el acceso desde el navegador')
    d.p('Al abrir http://localhost:58000/api/v1/host en el navegador de Windows, el controlador respondió con el error '
        '"Ticket-based authorization: empty ticket." (código REST_API_EXTERNAL_ACCESS). La respuesta confirma que hay acceso '
        'desde fuera de Packet Tracer y que la API exige un ticket.')
    captura(d, 'Respuesta de la API sin ticket en el navegador', 'P2_navegador_sin_ticket.png',
            'navegador en http://localhost:58000/api/v1/host con el mensaje "empty ticket"')


def parte3(d):
    d.h2('Parte 3: Solicitar un ticket con Postman')
    d.paso_('Revisar la documentación de la API')
    d.p('Desde Administrador > Desktop > Web Browser se abrió el controlador (192.168.101.254), se inició sesión con cisco / '
        'cisco123! y se eligió API Docs en el menú. La documentación agrupa las operaciones en Tickets, Inventory, Host '
        'Operation y Global Credentials. La operación addTicket es un POST a /ticket que requiere en el cuerpo los campos '
        'username y password.')
    d.imagen_('Documentación de addTicket en el controlador', CAP / 'P3_api_docs.png')
    d.paso_('Enviar la solicitud POST')
    d.p('En Postman se creó una solicitud POST a http://localhost:58000/api/v1/ticket con el cuerpo en formato raw JSON, que '
        'agrega el encabezado Content-Type: application/json:')
    d.codigo('Cuerpo de la solicitud addTicket', '{\n    "username": "cisco",\n    "password": "cisco123!"\n}')
    d.p('El controlador respondió 201 Created con el serviceTicket y sus tiempos de vida: 900 segundos de inactividad y 3600 '
        'segundos de sesión.')
    d.imagen_('Solicitud POST /ticket en Postman y respuesta 201', CAP / 'P3_postman_ticket.png')


def parte4(d):
    d.h2('Parte 4: Consultar la red con Postman')
    d.paso_('Listar los dispositivos de red')
    d.p('Se creó una solicitud GET a http://localhost:58000/api/v1/network-device con el encabezado X-Auth-Token y el valor del '
        'ticket. La respuesta 200 OK contiene los nueve dispositivos; para cada uno incluye el hostname, el tipo, la plataforma, '
        'la IP de administración, la versión de software, el estado de alcance (Reachable) y los vecinos conectados. El primer '
        'registro corresponde a SWL1, conectado a R1, al controlador y al Servidor de ejemplo.')
    d.imagen_('Solicitud GET /network-device en Postman', CAP / 'P4_postman_network_device.png')
    d.paso_('Listar los hosts')
    d.p('Se duplicó la pestaña y se cambió la URL a /api/v1/host. La respuesta 200 OK describe cada host con su IP, su MAC, el '
        'switch y la interfaz a la que se conecta y el resultado del ping del controlador (pingStatus: SUCCESS).')
    d.imagen_('Solicitud GET /host en Postman', CAP / 'P4_postman_host.png')
    d.p('Como apoyo se preparó la colección LAB_8.8.3_PT_Controller_GR03.postman_collection.json: la solicitud addTicket guarda '
        'el ticket en la variable {{ticket}} mediante un script de prueba, y las consultas la usan en el encabezado, de modo '
        'que no hay que copiar el valor a mano.')


def parte5(d):
    d.h2('Parte 5: Consultar la red con Python')
    d.paso_('Módulo común')
    d.p('comun.py concentra la URL base y las credenciales del laboratorio, la solicitud del ticket y las consultas con '
        'X-Auth-Token. Si el controlador no responde en el puerto 58000, o si la API devuelve un error, el script se detiene con '
        'un mensaje que indica qué revisar.')
    d.codigo('comun.py', leer(PY / 'comun.py'))
    d.paso_('Solicitar un ticket')
    d.p('01_get-ticket.py solicita el ticket y lo muestra. El estado 201 confirma que se creó.')
    d.codigo('01_get-ticket.py', leer(PY / '01_get-ticket.py'))
    d.imagen_('Ejecución de 01_get-ticket.py', CAP / 'P5_get_ticket.png')
    d.paso_('Listar los dispositivos de red')
    d.p('En el manual, los scripts 02 y 03 requieren copiar el ticket en el código, y hay que repetirlo cada vez que caduca. '
        'Los scripts del grupo solicitan su propio ticket al iniciar. 02_get-network-device.py recorre la lista response e '
        'imprime solo el hostname, la plataforma y la IP de administración de los nueve dispositivos.')
    d.codigo('02_get-network-device.py', leer(PY / '02_get-network-device.py'))
    d.imagen_('Ejecución de 02_get-network-device.py', CAP / 'P5_network_device.png')
    d.paso_('Listar los hosts')
    d.p('03_get-host.py imprime el nombre, la IP, la MAC y la interfaz del switch de cada host; el script de referencia solo '
        'imprimía la lista completa. La API devolvió siete registros para los seis hosts de la red: un host aparece dos veces '
        'con la misma MAC. En una segunda ejecución el repetido fue PC3, con sus direcciones 10.0.2.130 y 10.0.2.129: cuando un '
        'host renueva su dirección por DHCP, el controlador conserva el registro anterior junto al nuevo. El script muestra los '
        'datos tal como los entrega la API.')
    d.codigo('03_get-host.py', leer(PY / '03_get-host.py'))
    d.imagen_('Ejecución de 03_get-host.py', CAP / 'P5_host.png')


def parte6(d):
    d.h2('Parte 6: Consultar la red desde Packet Tracer')
    d.paso_('Crear el proyecto de Python')
    d.p('En Administrador > Programming se creó el proyecto REST API con la plantilla Empty - Python. El intérprete de Packet '
        'Tracer no tiene acceso a comun.py, por lo que se usaron versiones independientes de los scripts. Dentro de la red '
        'simulada la URL usa la IP del controlador sin puerto, http://192.168.101.254/api/v1, como se haría en una red real.')
    d.codigo('main_get-host.py (Packet Tracer)', leer(PY / 'packet_tracer/main_get-host.py'))
    d.paso_('Ejecutar las consultas')
    d.p('Al pulsar Run, el script obtuvo el ticket (201) y la lista de hosts (200) desde el propio Administrador. El resultado '
        'coincide con el obtenido desde Windows.')
    d.imagen_('Ejecución de la consulta de hosts en Admin > Programming', CAP / 'P6_programming_host.png')
    d.p('Del mismo modo se ejecutó la consulta de dispositivos de red, que lista los nueve equipos con su plataforma y su IP.')
    captura(d, 'Ejecución de la consulta de dispositivos de red en Admin > Programming',
            'P6_programming_network_device_ok.png',
            'salida de main.py con la lista de los 9 dispositivos de red')
    d.paso_('Comprobar la actividad')
    d.p('Al terminar se pulsó Check Results. Packet Tracer indicó que la actividad se completó.')
    d.imagen_('Resultado de Check Results', CAP / 'Fin_check_results.png')


def resultados(d):
    d.h1_('RESULTADOS')
    d.datos('Resultados por parte',
            ['Parte', 'Cliente', 'Resultado'],
            [['2', 'Navegador', 'Acceso externo confirmado; sin ticket, error REST_API_EXTERNAL_ACCESS'],
             ['3', 'Postman', 'POST /ticket: 201 Created con el serviceTicket'],
             ['4', 'Postman', 'GET /network-device y GET /host: 200 OK con dispositivos y hosts'],
             ['5', 'Python (Windows)', 'Ticket 201; tablas de 9 dispositivos y de los hosts'],
             ['6', 'Python (Packet Tracer)', 'Las mismas consultas desde el Administrador con la IP 192.168.101.254']],
            [900, 2300, 5304])
    d.datos('Mejoras respecto de los scripts de referencia',
            ['Aspecto', 'Scripts de referencia', 'Scripts del grupo'],
            [['Ticket en 02 y 03', 'Escrito en el código; se cambia a mano cuando caduca', 'Se solicita al iniciar cada script'],
             ['Salida de 03_get-host.py', 'Lista JSON completa', 'Tabla con nombre, IP, MAC e interfaz'],
             ['Controlador apagado', 'Excepción de conexión', 'Mensaje que indica activar Access Enabled'],
             ['Errores de la API', 'KeyError al leer la respuesta', 'Se muestra el mensaje de la API'],
             ['Postman', 'Ticket copiado en cada solicitud', 'Colección con la variable {{ticket}}']],
            [2300, 2900, 3304])


# ---------------------------------------------------------------------- CIERRE
def conclusiones(d):
    d.h1_('CONCLUSIONES')
    d.p('La API REST del controlador entrega en JSON la misma información del panel web del Laboratorio 8.8.2, lo que permite '
        'consultar el estado de toda la red desde cualquier herramienta o lenguaje: navegador, Postman y Python obtuvieron los '
        'mismos dispositivos y hosts.')
    d.p('Los datos de la API reflejan el inventario del controlador tal como está, incluidos los registros desactualizados de '
        'hosts que cambiaron de dirección por DHCP. Un programa que consume la API debe validar lo que recibe, por ejemplo '
        'agrupando los hosts por su dirección MAC.')
    d.p('La autenticación por ticket separa las credenciales de las consultas: el usuario y la contraseña viajan una sola vez y '
        'el ticket, temporal, autoriza las demás solicitudes en el encabezado X-Auth-Token. Por eso conviene que los programas '
        'soliciten su propio ticket en lugar de guardarlo en el código.')
    d.p('Postman resultó útil para explorar la API y comprender la estructura de las respuestas antes de programar; Python, para '
        'automatizar las consultas y filtrar solo los campos necesarios del JSON.')
    d.p('Las mismas solicitudes funcionaron dentro de la red simulada usando la IP del controlador sin puerto. La diferencia con '
        'localhost:58000 muestra cómo Packet Tracer publica la API hacia el equipo anfitrión y cómo se accedería a un '
        'controlador en una red real.')


def recomendaciones(d):
    d.h1_('RECOMENDACIONES')
    d.vineta('Mantener abierta una sola actividad de Packet Tracer con el controlador activo, porque dos controladores no pueden '
             'usar el puerto 58000 al mismo tiempo.')
    d.vineta('Verificar el acceso con http://localhost:58000/api/v1/host en el navegador antes de usar Postman o los scripts.')
    d.vineta('Solicitar un ticket nuevo si una consulta responde que el ticket es inválido: caduca tras 15 minutos de inactividad '
             'o una hora de sesión.')
    d.vineta('En Postman, guardar el ticket en una variable de colección para no copiarlo en cada solicitud.')
    d.vineta('En la pestaña Programming de Packet Tracer, ejecutar el código desde main.py, que es el archivo que se ejecuta al '
             'pulsar Run, y usar la IP del controlador en lugar de localhost:58000.')
    d.vineta('Validar las respuestas de la API en los scripts, por ejemplo descartando registros duplicados.')


def referencias(d):
    d.h1_('REFERENCIAS BIBLIOGRÁFICAS')
    for ref in (
        'Cisco Networking Academy. (2020). Packet Tracer 8.8.3: Implementar API REST con un controlador SDN. DevNet Associate.',
        'Cisco Networking Academy. (s. f.). Cisco Packet Tracer. https://www.netacad.com/cisco-packet-tracer',
        'Fielding, R. T. (2000). Architectural Styles and the Design of Network-based Software Architectures [Tesis doctoral, University of California, Irvine]. https://ics.uci.edu/~fielding/pubs/dissertation/top.htm',
        'Fielding, R., Nottingham, M. y Reschke, J. (Eds.). (2022). HTTP Semantics (RFC 9110). IETF. https://www.rfc-editor.org/rfc/rfc9110',
        'Bray, T. (Ed.). (2017). The JavaScript Object Notation (JSON) Data Interchange Format (RFC 8259). IETF. https://www.rfc-editor.org/rfc/rfc8259',
        'Kreutz, D., Ramos, F. M. V., Veríssimo, P. E., Rothenberg, C. E., Azodolmolky, S. y Uhlig, S. (2015). Software-Defined Networking: A Comprehensive Survey. Proceedings of the IEEE, 103(1), 14-76. https://doi.org/10.1109/JPROC.2014.2371999',
        'Postman, Inc. (s. f.). Postman Learning Center. https://learning.postman.com/',
        'Python Software Foundation. (s. f.). Python Documentation. https://docs.python.org/3/',
        'Reitz, K. y colaboradores. (s. f.). Requests: HTTP for Humans. https://requests.readthedocs.io/',
    ):
        d.vineta(ref, num=7, jc='left')
