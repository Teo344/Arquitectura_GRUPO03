# Contenido del informe del Laboratorio Cisco DevNet 8.8.2 (CLI vs. controlador SDN en Packet Tracer) - GR03
# Formato: plantilla_gr03.docx. Las capturas se incrustan.
# Uso: python build.py "<salida>.docx" contenido_lab_8_8_2_sdn
from pathlib import Path

from docxlib import Doc

REPO = Path(__file__).resolve().parents[3]
LAB = REPO / 'PARCIAL2/TI.2.3. APIs_CISCO_DEVNET_NRC36884_GR03/02. LAB_8.8.2_SDN_CLI'
DOC = LAB / '01. DOCUMENTACION'
CAP = DOC / 'capturas'

TEMA = 'INFORME DEL LABORATORIO 8.8.2: ADMINISTRACIÓN DE RED POR CLI Y CON CONTROLADOR SDN EN '
PORTADA = [
    ('MANUAL DE CONFIGURACIÓN SISTEMA CONVERSIÓN UNIDADES MONSTER CON SOAP SIN BDD EN ', TEMA),
    ('MANUAL DE CONFIGURACIÓN SISTEMA CONVERSIÓN DE UNIDADES CON SOAP SIN BDD EN ', TEMA),
    ('DOTNET', 'PACKET TRACER'),
    ('24/', '23/'),
    ('10', '11'),
]


def leer(ruta):
    with open(ruta, encoding='utf-8-sig') as f:
        return f.read()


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
    d.p('Tradicionalmente, una red se administra equipo por equipo: el administrador se conecta por consola o por SSH a '
        'cada router o switch y escribe los comandos de la interfaz de línea de comandos (CLI). Este método funciona, pero '
        'crece mal: consultar o cambiar un mismo dato en muchos equipos exige repetir la misma tarea en cada uno, con el '
        'riesgo de olvidar alguno o de cometer errores de escritura.')
    d.p('Las redes definidas por software (SDN) separan el plano de control del plano de datos y concentran la '
        'administración en un controlador. Desde ese punto central se descubre la topología, se consulta el estado de todos '
        'los equipos y se aplican políticas a la red completa con una sola acción. Además, el controlador expone una API '
        'REST que permite automatizar esas mismas tareas desde programas.')
    d.p('El Laboratorio 8.8.2 del curso Cisco DevNet Associate, "Comparar la administración de red por CLI y con un '
        'controlador SDN", se desarrolla en Cisco Packet Tracer sobre una red de tres routers, seis switches y seis hosts. '
        'Este informe documenta su ejecución por el Grupo 03: primero se recopila la versión de software de los nueve '
        'equipos de red por SSH y después se agrega el controlador PT-Controller0, que descubre la red, presenta la misma '
        'información desde un único panel y configura DNS, NTP y Syslog en los routers con un solo clic. El controlador y '
        'su API REST, habilitada en el puerto 58000, son también la base del Laboratorio 8.8.3.')


# ---------------------------------------------------------------------- OBJETIVOS
def objetivos(d):
    d.h1_('OBJETIVOS')
    d.h2('Objetivo General')
    d.p('Comparar la administración de una red mediante la CLI de cada dispositivo con la administración centralizada desde '
        'un controlador SDN en Cisco Packet Tracer, recopilando información y aplicando configuraciones con ambos métodos.')
    d.h2('Objetivos Específicos')
    d.vineta('Explorar la topología de la red y verificar la conectividad entre todos los dispositivos.')
    d.vineta('Recopilar por SSH la versión de software de los nueve dispositivos de red.')
    d.vineta('Agregar y configurar el controlador PT-Controller0 y habilitar su API REST en el puerto 58000.')
    d.vineta('Descubrir automáticamente la topología con el protocolo CDP desde el controlador.')
    d.vineta('Consultar desde el controlador los dispositivos, los hosts, la topología y la ruta entre dos equipos.')
    d.vineta('Configurar de forma centralizada DNS, NTP y Syslog y verificar su aplicación en los routers.')


# ---------------------------------------------------------------------- MARCO TEÓRICO
def marco_teorico(d):
    d.h1_('MARCO TEÓRICO')
    d.h2('Cisco Packet Tracer')
    d.p('Cisco Packet Tracer es un simulador de redes gratuito de Cisco Networking Academy. Permite construir topologías con '
        'routers, switches, servidores y equipos finales, configurarlos con la misma CLI de Cisco IOS y observar el tráfico en '
        'tiempo real o paso a paso. Las actividades del curso se distribuyen como archivos .pka, que incluyen las '
        'instrucciones y una evaluación automática con el botón Check Results. Desde la versión 8, Packet Tracer incorpora un '
        'controlador de red (Network Controller) que simula un controlador SDN y puede exponer su API REST hacia el exterior.')
    d.h2('Administración tradicional por CLI y SSH')
    d.p('En el modelo tradicional, cada dispositivo de red se administra de forma individual. SSH (Secure Shell) permite '
        'abrir una sesión remota cifrada con la CLI del equipo, autenticada con usuario y contraseña. Para obtener o cambiar '
        'un dato en toda la red, el administrador repite la conexión y los comandos en cada dispositivo. Comandos como '
        '`show version | include RELEASE` filtran la salida para mostrar solo las líneas que interesan.')
    d.h2('Redes definidas por software (SDN)')
    d.p('SDN es un enfoque de arquitectura que separa el plano de control, que decide cómo se comporta la red, del plano de '
        'datos, que reenvía el tráfico. El control se concentra en un controlador que tiene una vista global de la red y se '
        'comunica con los dispositivos mediante interfaces hacia el sur (southbound), como la CLI, SNMP o NETCONF, y con las '
        'aplicaciones mediante interfaces hacia el norte (northbound), normalmente una API REST.')
    d.p('Sus beneficios son la administración centralizada, la automatización de tareas repetitivas, la aplicación uniforme '
        'de políticas y la posibilidad de programar la red. El PT-Controller0 de Packet Tracer reproduce, de forma '
        'simplificada, las funciones de controladores reales como Cisco DNA Center: descubrimiento, inventario, topología, '
        'trazado de rutas y políticas de red.')
    d.h2('Protocolos utilizados')
    d.datos('Protocolos que intervienen en el laboratorio',
            ['Protocolo', 'Función en el laboratorio'],
            [['OSPFv2', 'Protocolo de enrutamiento dinámico que ejecutan los tres routers'],
             ['DHCPv4', 'R3 asigna las direcciones IP de los hosts de LAN1 y LAN2'],
             ['SSH', 'Acceso remoto cifrado a la CLI de los dispositivos (Parte 2)'],
             ['CDP', 'Cisco Discovery Protocol: el controlador lo usa para encontrar a los vecinos de cada equipo'],
             ['DNS', 'Resolución de nombres; el servidor 192.168.101.100 tiene el registro www.example.com'],
             ['NTP', 'Sincronización de la hora de los equipos con el servidor'],
             ['Syslog', 'Envío de los mensajes de eventos de los equipos a un servidor central'],
             ['HTTP / REST', 'Interfaz web y API del controlador en el puerto 58000']],
            [1700, 6804])


# ---------------------------------------------------------------------- DESARROLLO
def parte1(d):
    d.h2('Parte 1: Explorar la topología de red')
    d.paso_('Revisar la topología')
    d.p('La red tiene tres routers ISR4331 que ejecutan OSPFv2, seis switches 3650-24PS de capa 2 y seis hosts. R1 conecta '
        'la red del Servidor de ejemplo, R2 la LAN de PC4, que está configurada de forma estática, y R3 actúa como servidor '
        'DHCPv4 de LAN1 y LAN2. Todos los dispositivos aceptan SSH con el usuario cisco y la contraseña cisco123!.')
    d.imagen_('Topología de la red del laboratorio', CAP / 'topologia.png')
    d.datos('Direcciones de los dispositivos (verificadas en el controlador)',
            ['Dispositivo', 'Dirección IP', 'Dispositivo', 'Dirección IP'],
            [['R1', '192.168.1.2 / 192.168.101.1', 'Servidor de ejemplo', '192.168.101.100'],
             ['R2', '192.168.2.2 / 192.168.102.1', 'Administrador', '10.0.1.130 (DHCP)'],
             ['R3', '192.168.2.1 / 10.0.1.1 / 10.0.2.1', 'PC1', '10.0.1.129 (DHCP)'],
             ['SWL1', '192.168.101.2', 'PC2', '10.0.2.129 (DHCP)'],
             ['SWL2', '192.168.102.2', 'PC3', '10.0.2.130 (DHCP)'],
             ['SWR1 / SWR2', '10.0.1.2 / 10.0.1.3', 'PC4', '192.168.102.3 (estática)'],
             ['SWR3 / SWR4', '10.0.1.4 / 10.0.1.5', 'PT-Controller0', '192.168.101.254']],
            [1500, 2752, 1900, 2352])
    d.paso_('Corregir la asignación de direcciones de los hosts')
    d.p('Al abrir la actividad, los hosts de LAN1 y LAN2 tenían direcciones del rango 169.254.0.0/16 (APIPA), que el sistema '
        'asigna cuando no obtiene respuesta del servidor DHCP: los equipos pidieron su dirección antes de que R3 terminara de '
        'iniciar. Se adelantó el tiempo de la simulación con Fast Forward Time y se volvió a seleccionar DHCP en Desktop > IP '
        'Configuration de cada host. El Administrador obtuvo 10.0.1.130 con la puerta de enlace 10.0.1.1 y el DNS '
        '192.168.101.100. PC4 no usa DHCP: su LAN tiene direccionamiento estático.')
    d.imagen_('Administrador sin dirección válida (169.254.176.149)', CAP / 'P1_dhcp_antes.png', alto_max_cm=11)
    d.imagen_('Administrador con la dirección obtenida por DHCP', CAP / 'P1_dhcp_despues.png', alto_max_cm=11)
    d.paso_('Verificar la conectividad')
    d.p('Con la herramienta Add Simple PDU se enviaron mensajes ICMP entre hosts de redes distintas: Servidor de ejemplo a '
        'PC4, PC4 a PC2, PC4 a PC3 y Servidor de ejemplo a PC3. Todos terminaron en Successful.')
    d.imagen_('Pruebas de conectividad con Add Simple PDU', CAP / 'pings.png', alto_max_cm=4)


def parte2(d):
    d.h2('Parte 2: Recopilar información por CLI')
    d.paso_('Acceder por SSH a SWR3')
    d.p('Se abrió una sesión SSH hacia SWR3 (10.0.1.4) con `ssh -l cisco 10.0.1.4` y la contraseña cisco123!. La opción -l '
        'indica el usuario. Con `show version | include RELEASE` se filtró la salida para ver solo la versión del software: '
        'SWR3 ejecuta Cisco IOS XE 16.3.2 (Denali) y Boot Loader 4.26.')
    d.imagen_('Sesión SSH en SWR3 y versión de software', CAP / 'P2_ssh_swr3.png', alto_max_cm=13)
    d.paso_('Repetir la consulta en los demás dispositivos')
    d.p('Desde una sesión se saltó por SSH al siguiente equipo y se repitió el comando, hasta completar los nueve '
        'dispositivos de red. La figura muestra la consulta a R1 desde R3: los routers ejecutan Cisco IOS 15.5(3)S5.')
    d.imagen_('Sesión SSH de R3 a R1 y versión de software', CAP / 'P2_ssh_otro.png', alto_max_cm=13)
    d.paso_('Documentar las versiones')
    d.p('Las salidas se copiaron en el archivo software-versions.txt. Los seis switches ejecutan la misma versión 16.3.2 y '
        'los tres routers la 15.5(3)S5. Obtener este inventario exigió nueve sesiones SSH y nueve comandos: es el trabajo '
        'manual que el controlador SDN realiza de forma automática en la Parte 5.')
    d.codigo('software-versions.txt', leer(DOC / 'software-versions.txt'))


def parte3(d):
    d.h2('Parte 3: Configurar el controlador SDN')
    d.paso_('Agregar el controlador a la topología')
    d.p('Desde End Devices > Network Controller se agregó PT-Controller0 a la izquierda de SWL1 y se conectó con un cable '
        'de cobre directo desde su interfaz GigabitEthernet0 al primer puerto Gigabit libre del switch.')
    d.imagen_('PT-Controller0 conectado a SWL1', CAP / 'P3_controlador_conectado.png', alto_max_cm=6)
    d.paso_('Configurar la dirección IP')
    d.p('En Config se asignó la puerta de enlace 192.168.101.1 y, en GigabitEthernet0, la dirección estática '
        '192.168.101.254 con la máscara 255.255.255.0.')
    d.imagen_('Configuración IP de GigabitEthernet0 del controlador', CAP / 'P3_config_ip.png', alto_max_cm=11)
    d.paso_('Habilitar la API REST')
    d.p('En REAL WORLD > Controller se marcó Access Enabled con el puerto HTTP 58000. El estado del servidor cambió a '
        'Listening on port 58000: la API REST del controlador queda disponible para herramientas externas a Packet Tracer, '
        'como Postman y los scripts de Python del Laboratorio 8.8.3. Para que esta opción esté disponible debe estar activo '
        'el acceso externo en Options > Preferences > Miscellaneous.')
    d.imagen_('API REST del controlador escuchando en el puerto 58000', CAP / 'P3_api_listening.png', alto_max_cm=6)
    d.paso_('Verificar la conectividad con el controlador')
    d.p('El Administrador alcanzó al controlador con un mensaje ICMP.')
    d.imagen_('Ping del Administrador a PT-Controller0', CAP / 'P3_ping.png', alto_max_cm=3)
    d.paso_('Registrar el usuario e iniciar sesión')
    d.p('Desde Administrador > Desktop > Web Browser se abrió http://192.168.101.254, se registró el usuario cisco con la '
        'contraseña cisco123! y se inició sesión. El panel inicial muestra los indicadores en 0 %, porque el controlador '
        'todavía no conoce ningún dispositivo.')
    d.imagen_('Panel del controlador antes del descubrimiento', CAP / 'P3_panel.png')


def parte4(d):
    d.h2('Parte 4: Descubrir la topología con el controlador')
    d.paso_('Registrar las credenciales de los dispositivos')
    d.p('En Provisioning > CREDENTIALS se agregó la credencial de CLI con el usuario cisco, la contraseña cisco123! y la '
        'descripción admin. El controlador la usa para iniciar sesión en los equipos durante el descubrimiento.')
    d.imagen_('Credencial de CLI registrada en el controlador', CAP / 'P4_credencial.png')
    d.paso_('Descubrir la red con CDP')
    d.p('En DISCOVERY se creó el descubrimiento SWL1 con la dirección 192.168.101.2 y la credencial cisco - admin. A partir '
        'de ese equipo semilla, el controlador consulta a sus vecinos CDP y continúa con cada nuevo equipo encontrado. Se '
        'aceleró el proceso con Fast Forward Time hasta que todas las tareas quedaron en estado Complete.')
    d.imagen_('Descubrimiento completado', CAP / 'P4_discovery.png')


def parte5(d):
    d.h2('Parte 5: Recopilar información con el controlador')
    d.paso_('Ver los dispositivos de red descubiertos')
    d.p('En NETWORK DEVICE aparecen los nueve equipos de la red, con su tipo, su dirección IP, el tiempo en funcionamiento y '
        'el estado Managed. Es la misma información que en la Parte 2 requirió nueve sesiones SSH, obtenida desde una sola '
        'pantalla; el detalle de cada equipo incluye, además, su versión de software.')
    d.imagen_('Dispositivos de red descubiertos por el controlador', CAP / 'P5_network_devices.png')
    d.paso_('Ver los hosts')
    d.p('La pestaña HOSTS lista los seis hosts con su dirección MAC, su dirección IP y su tipo, junto con el switch y el '
        'puerto al que se conecta cada uno.')
    d.imagen_('Hosts descubiertos y dispositivo de red al que se conectan', CAP / 'P5_detalle_dispositivo.png')
    d.imagen_('Lista de hosts del controlador', CAP / 'P5_hosts.png', alto_max_cm=10)
    d.paso_('Ver la topología')
    d.p('La pestaña TOPOLOGY dibuja la red a partir de la información de CDP. Coincide con la topología de la ventana '
        'principal de Packet Tracer.')
    d.imagen_('Topología generada por el controlador', CAP / 'P5_topologia.png', alto_max_cm=8)
    d.paso_('Trazar la ruta entre dos hosts')
    d.p('En PATH TRACE se trazó la ruta desde el Administrador (10.0.1.130) hasta PC4 (192.168.102.3). El informe muestra '
        'cada salto con sus interfaces de entrada y salida: el tráfico pasa por R3 (GigabitEthernet0/0/0 a Serial0/1/1) y '
        'por R2. Los saltos de capa 2 aparecen como UNKNOWN, porque los switches no tienen interfaces de capa 3 en la ruta.')
    d.imagen_('Trazado de ruta del Administrador a PC4', CAP / 'P5_trace_path.png')


def parte6(d):
    d.h2('Parte 6: Configurar la red desde el controlador')
    d.paso_('Revisar los servicios del Servidor de ejemplo')
    d.p('En Services del Servidor de ejemplo (192.168.101.100) se comprobó que DNS, con el registro www.example.com, NTP y '
        'Syslog están encendidos.')
    d.imagen_('Servicio Syslog del Servidor de ejemplo', CAP / 'P6_servicios_servidor.png', alto_max_cm=10)
    d.paso_('Definir la política global de red')
    d.p('En Policy > Network Settings se guardaron tres parámetros, todos apuntando al Servidor de ejemplo: DNS con el '
        'dominio example.com y la dirección 192.168.101.100, NTP con el servidor 192.168.101.100 y Syslog con el servidor '
        '192.168.101.100.')
    d.imagen_('Configuración de DNS en Network Settings', CAP / 'P6_dns.png')
    d.imagen_('Configuración de NTP en Network Settings', CAP / 'P6_ntp.png')
    d.imagen_('Configuración de Syslog en Network Settings', CAP / 'P6_syslog.png')
    d.paso_('Enviar la configuración a la red')
    d.p('Con PUSH CONFIG el controlador muestra el resumen de la configuración que aplicará a toda la red y, al aceptar, la '
        'envía a los dispositivos compatibles. En el resumen de esta versión de Packet Tracer los rótulos de DNS aparecen '
        'invertidos (Domain Name muestra la dirección y Ip Address el dominio), aunque el formulario guardado es correcto. '
        'Según la nota del propio controlador, esta función solo se aplica a equipos IOS-XE y a switches 2960-24TT, por lo que '
        'en esta topología llega únicamente a los tres routers.')
    d.imagen_('Resumen de PUSH CONFIG', CAP / 'P6_push.png', alto_max_cm=13)
    d.paso_('Verificar la configuración en R1')
    d.p('En la CLI de R1, `show running-config` incluye ahora las líneas `logging 192.168.101.100` y `ntp server '
        '192.168.101.100`, que nadie escribió en el router: las agregó el controlador. `show ntp associations` muestra la '
        'asociación configurada con el servidor (~192.168.101.100), todavía en estado INIT al momento de la captura, porque '
        'NTP necesita varios intercambios antes de sincronizar.')
    d.imagen_('Verificación de la configuración en la CLI de R1', CAP / 'P6_cli_r1.png', alto_max_cm=13)
    d.paso_('Probar el registro de eventos')
    d.p('Para generar eventos se apagó y se volvió a encender la interfaz Serial0/1/0 de R1 con shutdown y no shutdown. El '
        'Servidor de ejemplo recibió los mensajes de Syslog de R1 (192.168.101.1): el cambio de estado de la interfaz, del '
        'protocolo de línea y de la adyacencia OSPF, además de los mensajes de configuración.')
    d.imagen_('Mensajes de Syslog recibidos en el Servidor de ejemplo', CAP / 'P6_syslog_servidor.png')
    d.paso_('Comprobar la actividad')
    d.p('Al terminar se pulsó Check Results. Packet Tracer indicó que la actividad se completó, con el elemento Network en '
        'estado Correct.')
    d.imagen_('Resultado de Check Results', CAP / 'Fin_check_results.png')


def resultados(d):
    d.h1_('RESULTADOS')
    d.p('La tabla compara cómo se resolvió cada tarea con los dos métodos de administración.')
    d.datos('Comparación entre la administración por CLI y con el controlador SDN',
            ['Tarea', 'Por CLI', 'Con el controlador SDN'],
            [['Conocer los equipos de la red', 'Revisar el diagrama y probar uno por uno',
              'Descubrimiento automático con CDP a partir de un equipo semilla'],
             ['Versión de software de 9 equipos', '9 sesiones SSH y 9 comandos', 'Una pantalla: NETWORK DEVICE'],
             ['Ubicar los hosts', 'Revisar tablas ARP y MAC en cada switch', 'Pestaña HOSTS con IP, MAC, switch y puerto'],
             ['Ver la ruta entre dos equipos', 'traceroute desde el host de origen', 'PATH TRACE con interfaces por salto'],
             ['Configurar DNS, NTP y Syslog', 'Varios comandos en cada router', 'Un formulario y PUSH CONFIG'],
             ['Automatizar', 'Scripts que se conectan a cada equipo', 'API REST del controlador (puerto 58000)']],
            [2300, 2900, 3304])
    d.datos('Resultados por parte',
            ['Parte', 'Resultado'],
            [['1', 'Conectividad completa después de corregir las direcciones DHCP de los hosts'],
             ['2', 'Versión de software de los 9 equipos en software-versions.txt'],
             ['3', 'PT-Controller0 en 192.168.101.254 con la API escuchando en el puerto 58000'],
             ['4', 'Descubrimiento CDP completado desde SWL1'],
             ['5', '9 dispositivos en estado Managed, 6 hosts, topología y trazado de ruta'],
             ['6', 'DNS, NTP y Syslog aplicados a los routers; Syslog verificado en el servidor']],
            [900, 7604])


# ---------------------------------------------------------------------- CIERRE
def conclusiones(d):
    d.h1_('CONCLUSIONES')
    d.p('La administración por CLI obliga a repetir la misma tarea en cada equipo: obtener la versión de software de nueve '
        'dispositivos requirió nueve sesiones SSH. El controlador SDN entregó esa información, y más, desde una sola '
        'pantalla, lo que reduce el tiempo de trabajo y la posibilidad de errores a medida que la red crece.')
    d.p('El descubrimiento con CDP permitió al controlador construir el inventario y la topología a partir de un único equipo '
        'semilla y de una credencial, sin registrar los dispositivos uno por uno.')
    d.p('La configuración centralizada aplica una política uniforme a toda la red: con un formulario y PUSH CONFIG, los tres '
        'routers recibieron los servidores de DNS, NTP y Syslog, y los mensajes de R1 llegaron al servidor central. El alcance '
        'depende de la compatibilidad de cada equipo, como lo indica la nota del controlador.')
    d.p('Antes de administrar la red hubo que corregir su estado inicial: los hosts con direcciones 169.254.x.x no habían '
        'obtenido su configuración del servidor DHCP. Reconocer ese rango como síntoma de una falla de DHCP permitió resolverlo '
        'sin modificar la configuración de los routers.')
    d.p('La API REST del controlador, habilitada en el puerto 58000, convierte la red en un recurso programable. Es el punto '
        'de partida del Laboratorio 8.8.3, donde la misma información se obtiene desde Postman y desde Python.')


def recomendaciones(d):
    d.h1_('RECOMENDACIONES')
    d.vineta('Al abrir la actividad, adelantar el tiempo con Fast Forward Time y verificar con ipconfig que los hosts tengan '
             'direcciones válidas antes de probar la conectividad.')
    d.vineta('Repetir las pruebas de ping que fallen la primera vez: el primer paquete suele perderse mientras se resuelven las '
             'direcciones MAC con ARP.')
    d.vineta('Habilitar el acceso externo en Options > Preferences > Miscellaneous antes de activar la API del controlador.')
    d.vineta('Revisar los datos del resumen de PUSH CONFIG y verificar el resultado en la CLI de un router, porque el resumen '
             'de esta versión muestra invertidos los rótulos de DNS.')
    d.vineta('Esperar o adelantar el tiempo de la simulación después de configurar NTP, ya que la sincronización no es '
             'inmediata.')
    d.vineta('Guardar el archivo .pka con el controlador configurado: el Laboratorio 8.8.3 lo utiliza.')


def referencias(d):
    d.h1_('REFERENCIAS BIBLIOGRÁFICAS')
    for ref in (
        'Cisco Networking Academy. (2020). Packet Tracer 8.8.2: Compare la administración de red de controladores CLI y SDN. DevNet Associate.',
        'Cisco Networking Academy. (s. f.). Cisco Packet Tracer. https://www.netacad.com/cisco-packet-tracer',
        'Cisco Systems. (s. f.). Software-Defined Networking (SDN). https://www.cisco.com/c/en/us/solutions/software-defined-networking/overview.html',
        'Cisco Systems. (s. f.). Cisco DNA Center. https://www.cisco.com/c/en/us/products/cloud-systems-management/dna-center/index.html',
        'Kreutz, D., Ramos, F. M. V., Veríssimo, P. E., Rothenberg, C. E., Azodolmolky, S. y Uhlig, S. (2015). Software-Defined Networking: A Comprehensive Survey. Proceedings of the IEEE, 103(1), 14-76. https://doi.org/10.1109/JPROC.2014.2371999',
        'Gerhards, R. (2009). The Syslog Protocol (RFC 5424). IETF. https://www.rfc-editor.org/rfc/rfc5424',
        'Mills, D., Martin, J., Burbank, J. y Kasch, W. (2010). Network Time Protocol Version 4 (RFC 5905). IETF. https://www.rfc-editor.org/rfc/rfc5905',
        'Moy, J. (1998). OSPF Version 2 (RFC 2328). IETF. https://www.rfc-editor.org/rfc/rfc2328',
    ):
        d.vineta(ref, num=7, jc='left')
