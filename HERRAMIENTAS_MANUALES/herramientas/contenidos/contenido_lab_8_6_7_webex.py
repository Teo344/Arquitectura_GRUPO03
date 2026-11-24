# Contenido del informe del Laboratorio Cisco DevNet 8.6.7 (Webex con Python) - GR03
# Formato: plantilla_gr03.docx (el mismo de los manuales del parcial 1). Las capturas se incrustan.
# Uso: python build.py "<salida>.docx" contenido_lab_8_6_7_webex
from pathlib import Path

from PIL import Image

from docxlib import Doc

REPO = Path(__file__).resolve().parents[3]
LAB = REPO / 'PARCIAL2/TI.2.3. APIs_CISCO_DEVNET_NRC36884_GR03/01. LAB_8.6.7_WEBEX'
SCRIPTS = LAB / '02. SCRIPTS PYTHON'
CAP = LAB / '01. DOCUMENTACION/capturas'
TMP = REPO / 'HERRAMIENTAS_MANUALES/tmp'

TEMA = 'INFORME DEL LABORATORIO 8.6.7: ADMINISTRACIÓN DE EQUIPOS DE WEBEX CON API REST EN '
PORTADA = [
    ('MANUAL DE CONFIGURACIÓN SISTEMA CONVERSIÓN UNIDADES MONSTER CON SOAP SIN BDD EN ', TEMA),
    ('MANUAL DE CONFIGURACIÓN SISTEMA CONVERSIÓN DE UNIDADES CON SOAP SIN BDD EN ', TEMA),
    ('DOTNET', 'PYTHON'),
    ('24/', '23/'),
    ('10', '11'),
]


def leer(nombre):
    with open(SCRIPTS / nombre, encoding='utf-8-sig') as f:
        return f.read()


def captura_parte3_sin_401():
    """Parte3.1.png termina con un primer intento (Response: 401); se corta bajo el botón Run."""
    TMP.mkdir(parents=True, exist_ok=True)
    destino = TMP / 'Parte3.1_recortada.png'
    with Image.open(CAP / 'Parte3.1.png') as im:
        w, h = im.size
        ultimo = 0
        for y in range(h):
            azules = sum(1 for x in range(int(w * 0.62), int(w * 0.95), 4)
                         if (lambda p: p[2] > 180 and p[1] > 130 and p[0] < 60)(im.getpixel((x, y))))
            if azules > 40:
                ultimo = y
        im.crop((0, 0, w, ultimo + 12)).save(destino)
    return destino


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
    parte7(d)
    resultados(d)
    conclusiones(d)
    recomendaciones(d)
    referencias(d)
    return d


# ---------------------------------------------------------------------- INTRODUCCIÓN
def introduccion(d):
    d.h1_('INTRODUCCIÓN')
    d.p('Webex es la plataforma de colaboración de Cisco para mensajería, reuniones y llamadas. Además de sus aplicaciones '
        'de escritorio, web y móvil, ofrece un conjunto de API REST públicas en https://webexapis.com/v1 que permiten '
        'automatizar desde un programa las mismas tareas que un usuario realiza a mano: consultar personas, crear espacios '
        'de trabajo (salas), invitar participantes y publicar mensajes.')
    d.p('El Laboratorio 8.6.7 del curso Cisco DevNet Associate, "Construir un script de Python para administrar equipos de '
        'Webex", propone consumir esas API con scripts cortos escritos en Python con la librería requests. Cada script '
        'resuelve una sola operación y todos comparten el mismo patrón: una URL del recurso, el encabezado '
        '`Authorization: Bearer` con el token de acceso personal, los parámetros de la consulta o el cuerpo JSON y la '
        'impresión de la respuesta.')
    d.p('Este informe documenta la ejecución del laboratorio por el Grupo 03. El trabajo se realizó en Windows 11 con '
        'Python 3.15 y Visual Studio Code en lugar de la máquina virtual DEVASC, ya que los scripts solo necesitan Python, '
        'la librería requests y acceso a Internet. Para cada parte se muestran la documentación de la API en '
        'developer.webex.com, el código del script y el resultado obtenido, además de la verificación en la aplicación '
        'Webex. También se describen las mejoras aplicadas respecto de los scripts de referencia: el token y los demás datos '
        'personales se leen de un archivo de configuración excluido del repositorio, los errores HTTP se explican al usuario '
        'y se corrigió el nombre de un parámetro que impedía filtrar las membresías por sala.')


# ---------------------------------------------------------------------- OBJETIVOS
def objetivos(d):
    d.h1_('OBJETIVOS')
    d.h2('Objetivo General')
    d.p('Desarrollar el Laboratorio 8.6.7 de Cisco DevNet consumiendo las API REST de Webex con scripts de Python, para '
        'autenticarse, administrar personas, salas y membresías y enviar mensajes, comprendiendo el uso de los métodos HTTP, '
        'los parámetros y el token de acceso en cada solicitud.')
    d.h2('Objetivos Específicos')
    d.vineta('Preparar el entorno de trabajo con Python, la librería requests y Visual Studio Code.')
    d.vineta('Obtener el token de acceso personal en el portal Webex for Developers y probarlo tanto en la documentación '
             'interactiva como desde un script.')
    d.vineta('Consultar los datos de un usuario registrado y listar las salas a las que pertenece el usuario autenticado.')
    d.vineta('Crear una sala, listar sus membresías y agregar a un integrante del grupo como miembro.')
    d.vineta('Enviar un mensaje con formato Markdown a la sala creada y verificar el resultado en la aplicación Webex.')
    d.vineta('Proteger el token de acceso separando los datos personales del código fuente.')


# ---------------------------------------------------------------------- MARCO TEÓRICO
def marco_teorico(d):
    d.h1_('MARCO TEÓRICO')
    d.h2('API REST y JSON')
    d.p('Una API REST (Representational State Transfer) expone la información como recursos identificados por una URL, '
        'sobre los que el cliente opera con los métodos de HTTP: GET para consultar, POST para crear, PUT y PATCH para '
        'modificar y DELETE para eliminar. Cada solicitud es independiente, por lo que debe incluir todo lo necesario para '
        'procesarla, como la credencial de acceso en un encabezado.')
    d.p('Los datos viajan en formato JSON (JavaScript Object Notation): pares nombre-valor fáciles de leer para las personas '
        'y de procesar para los programas. El resultado de cada solicitud se indica con un código de estado HTTP; en este '
        'laboratorio aparecen 200 (operación exitosa), 400 (solicitud inválida), 401 (credencial ausente, inválida o '
        'vencida) y 409 (conflicto, por ejemplo agregar a una persona que ya es miembro de la sala).')
    d.h2('Cisco Webex y Webex Messaging')
    d.p('Cisco Webex es la plataforma de colaboración de Cisco, adquirida en 2007, que reúne reuniones por video, mensajería, '
        'llamadas y pizarras compartidas. El componente de mensajería, conocido antes como Webex Teams, organiza la '
        'conversación en espacios o salas donde los miembros intercambian mensajes y archivos.')
    d.p('Las API de Webex Messaging se documentan en el portal Webex for Developers (developer.webex.com), que para cada '
        'operación muestra su método y ruta, los parámetros de consulta o del cuerpo, el formato de la respuesta y un panel '
        'para probarla en línea. Los cuatro recursos usados en este laboratorio son:')
    d.datos('Recursos de la API de Webex usados en el laboratorio',
            ['Recurso', 'Representa', 'Operaciones usadas'],
            [['/people', 'Usuarios registrados en Webex', 'GET /people/me, GET /people?email='],
             ['/rooms', 'Salas o espacios de conversación', 'GET /rooms, POST /rooms'],
             ['/memberships', 'Pertenencia de una persona a una sala', 'GET /memberships?roomId=, POST /memberships'],
             ['/messages', 'Mensajes publicados en una sala', 'POST /messages']],
            [1700, 3204, 3600])
    d.h2('Autenticación con token de acceso')
    d.p('Todas las llamadas a la API de Webex exigen un token en el encabezado `Authorization: Bearer <token>`, según el '
        'esquema Bearer definido en el RFC 6750: quien presenta el token obtiene acceso, sin otra prueba de identidad. Para '
        'desarrollo, el portal entrega un token de acceso personal asociado a la cuenta del usuario, con una vigencia de 12 '
        'horas. Por eso el token se trata como una contraseña: no se comparte, no se publica en capturas y no se guarda en '
        'el código fuente ni en el repositorio.')
    d.h2('Python y la librería requests')
    d.p('Python es un lenguaje interpretado, multiplataforma y de sintaxis legible, muy usado en automatización de redes y '
        'consumo de API. La librería requests simplifica las solicitudes HTTP: requests.get() y requests.post() reciben la '
        'URL, el diccionario de encabezados (headers), los parámetros de consulta (params) o el cuerpo JSON (json) y '
        'devuelven un objeto Response con el código de estado (status_code) y el método json() para convertir la respuesta '
        'en diccionarios y listas de Python.')
    d.h2('Máquina virtual DEVASC')
    d.p('El curso DevNet Associate distribuye la máquina virtual DEVASC, una distribución Linux para VirtualBox que trae '
        'instalados Python, Visual Studio Code, Postman y los archivos base de los laboratorios. Una máquina virtual emula un '
        'computador completo dentro de otro y lo aísla del sistema anfitrión. En este laboratorio no fue indispensable: '
        'Python y requests funcionan igual en Windows, que fue el entorno utilizado.')


# ---------------------------------------------------------------------- DESARROLLO
def parte1(d):
    d.h2('Parte 1: Preparar el entorno de trabajo')
    d.p('El manual parte de la máquina virtual DEVASC. El grupo trabajó directamente en Windows 11, porque los scripts solo '
        'requieren Python 3, la librería requests y acceso a Internet; el resultado de las llamadas es el mismo.')
    d.paso_('Instalar Python y la librería requests')
    d.p('Con Python 3.15 instalado, se instaló la librería requests desde la terminal de Visual Studio Code, ubicada en la '
        'carpeta 02. SCRIPTS PYTHON del laboratorio. El archivo requirements.txt fija la dependencia.')
    d.codigo('Instalación de la dependencia', 'pip install -r requirements.txt')
    d.paso_('Organizar los scripts del laboratorio')
    d.p('Se creó un script por operación, con los nombres que indica el manual, más el módulo comun.py y la plantilla de '
        'configuración. La tabla siguiente resume qué hace cada script.')
    d.imagen_('Scripts del laboratorio en Visual Studio Code', CAP / 'ListaScripts.png', alto_max_cm=7)
    d.datos('Scripts del laboratorio',
            ['Script', 'Parte', 'Solicitud', 'Función'],
            [['authentication.py', '3', 'GET /people/me', 'Probar el token y mostrar los datos del usuario autenticado'],
             ['list-people.py', '4', 'GET /people?email=', 'Consultar a un usuario registrado por su correo'],
             ['list-rooms.py', '5', 'GET /rooms', 'Listar las salas del usuario autenticado'],
             ['create-rooms.py', '5', 'POST /rooms', 'Crear una sala y guardar su ID'],
             ['list-memberships.py', '6', 'GET /memberships?roomId=', 'Listar los miembros de la sala'],
             ['create-membership.py', '6', 'POST /memberships', 'Agregar a una persona a la sala'],
             ['create-markdown-message.py', '7', 'POST /messages', 'Enviar un mensaje con formato Markdown'],
             ['comun.py', '—', '—', 'Leer config.json, guardar el ID de la sala y mostrar la respuesta']],
            [2500, 850, 2300, 2854])


def parte2(d):
    d.h2('Parte 2: Obtener el token de acceso de Webex')
    d.paso_('Iniciar sesión en Webex for Developers')
    d.p('En el navegador se abrió https://developer.webex.com y se inició sesión con la cuenta institucional. El menú del '
        'perfil, en la esquina superior derecha, muestra el token de acceso personal (Bearer) oculto con asteriscos y un '
        'botón para copiarlo; el portal lo describe como un token de duración limitada.')
    d.imagen_('Portal Webex for Developers con la sesión iniciada y el token de acceso personal', CAP / 'Developer.png')
    d.paso_('Ubicar la documentación de la API')
    d.p('La interfaz actual del portal difiere de la del manual: las API de personas, salas, membresías y mensajes se '
        'encuentran en Documentation > Webex Messaging > API Reference > All APIs. Cada operación tiene su página con el '
        'método, la ruta, los parámetros y un panel para ejecutarla con el token de la sesión.')
    d.paso_('Guardar el token fuera del código')
    d.p('Los scripts de referencia escriben el token directamente en cada archivo. En su lugar, el grupo copió '
        'config.example.json como config.json y pegó allí el token, el correo de la persona que se agregará a la sala y el '
        'texto del mensaje. El archivo config.json está incluido en .gitignore, de modo que el token no llega al '
        'repositorio y cada integrante usa sus propios datos. El campo room_id lo completa automáticamente create-rooms.py.')
    d.codigo('config.example.json', leer('config.example.json'))
    d.p('El módulo comun.py, que importan todos los scripts, lee y valida config.json, guarda el ID de la sala creada e '
        'imprime el código HTTP y la respuesta formateada. Ante un 401 indica que el token es inválido o venció, y ante '
        'otros errores muestra el mensaje que devuelve la API.')
    d.codigo('comun.py', leer('comun.py'))


def parte3(d):
    d.h2('Parte 3: Probar el token de acceso')
    d.paso_('Probar el token en la documentación')
    d.p('En API Reference > People > Get My Own Details el panel de la derecha ya incluye el encabezado Authorization con '
        'el token de la sesión. La operación corresponde a GET https://webexapis.com/v1/people/me.')
    d.imagen_('Configuración de la solicitud Get My Own Details', captura_parte3_sin_401())
    d.p('Al pulsar Run, la API respondió con el código 200 y los datos de la cuenta autenticada.')
    d.imagen_('Respuesta 200 de Get My Own Details en el portal', CAP / 'Parte3.png')
    d.paso_('Probar el token desde Python')
    d.p('authentication.py envía la misma solicitud GET con el encabezado Authorization y muestra la respuesta. El '
        'resultado coincide con el del portal.')
    d.codigo('authentication.py', leer('authentication.py'))
    d.imagen_('Ejecución de authentication.py', CAP / 'Script1.png')


def parte4(d):
    d.h2('Parte 4: Gestionar personas')
    d.paso_('Revisar la documentación de List People')
    d.p('En Webex, las personas son los usuarios registrados. La operación List People (GET /people) busca usuarios por su '
        'correo con el parámetro de consulta email. Se probó en el portal con el correo del compañero de grupo.')
    d.imagen_('Documentación de List People con el parámetro email', CAP / 'Parte4.1.png')
    d.imagen_('Respuesta 200 de List People en el portal', CAP / 'Parte4.2.png')
    d.paso_('Consultar a un usuario desde Python')
    d.p('list-people.py envía el correo configurado en person_email como parámetro de consulta. La respuesta contiene la '
        'lista items con los datos del usuario encontrado; si el correo no pertenece a un usuario de Webex, la lista llega '
        'vacía.')
    d.codigo('list-people.py', leer('list-people.py'))
    d.imagen_('Ejecución de list-people.py', CAP / 'Script2.png')


def parte5(d):
    d.h2('Parte 5: Administrar salas')
    d.paso_('Revisar la documentación de List Rooms')
    d.p('Las salas, llamadas espacios en la aplicación, agrupan a las personas que colaboran en un tema. List Rooms '
        '(GET /rooms) devuelve las salas del usuario autenticado; el parámetro max limita la cantidad de resultados.')
    d.imagen_('Documentación de List Rooms y respuesta en el portal', CAP / 'Parte5.1.png')
    d.paso_('Listar las salas desde Python')
    d.p('list-rooms.py solicita hasta 100 salas y, además del JSON, imprime un resumen con el título, el tipo y el ID de cada '
        'una. Antes de crear la sala del laboratorio, la cuenta no pertenecía a ninguna, por lo que la lista llegó vacía.')
    d.codigo('list-rooms.py', leer('list-rooms.py'))
    d.imagen_('Ejecución de list-rooms.py antes de crear la sala', CAP / 'Script3.1.png')
    d.paso_('Revisar la documentación de Create a Room')
    d.p('Create a Room (POST /rooms) crea una sala; el único parámetro obligatorio del cuerpo es title. El usuario '
        'autenticado queda agregado automáticamente como miembro.')
    d.imagen_('Documentación de Create a Room con el parámetro title', CAP / 'Parte5.2.png')
    d.paso_('Crear la sala desde Python')
    d.p('create-rooms.py envía el título configurado en room_title. La respuesta incluye el ID de la sala, que el manual '
        'pide copiar a mano para las partes siguientes; el script lo guarda directamente en config.json como room_id. Se '
        'ejecuta una sola vez, porque cada ejecución crea una sala nueva.')
    d.codigo('create-rooms.py', leer('create-rooms.py'))
    d.imagen_('Ejecución de create-rooms.py', CAP / 'Script4.png')
    d.p('Al volver a ejecutar list-rooms.py, la sala DevNet Associate Training GR03 aparece en la lista con su ID.')
    d.imagen_('Ejecución de list-rooms.py con la sala creada', CAP / 'Script3.2.png')
    d.imagen_('Sala DevNet Associate Training GR03 en la aplicación Webex', CAP / 'AppSala.png')


def parte6(d):
    d.h2('Parte 6: Gestionar membresías')
    d.paso_('Revisar la documentación de List Memberships')
    d.p('Una membresía relaciona a una persona con una sala. List Memberships (GET /memberships) acepta el parámetro roomId '
        'para devolver solo los miembros de una sala; sin él, devuelve las membresías de todas las salas del usuario.')
    d.imagen_('Documentación de List Memberships y respuesta en el portal', CAP / 'Parte6.png')
    d.paso_('Listar los miembros de la sala desde Python')
    d.p('list-memberships.py usa el room_id guardado en la parte anterior. El parámetro se escribe roomId: el script de '
        'referencia usaba RoomId y, como la API distingue mayúsculas, ignoraba el filtro. Recién creada la sala, el único '
        'miembro es su creador.')
    d.codigo('list-memberships.py', leer('list-memberships.py'))
    d.imagen_('Ejecución de list-memberships.py con un solo miembro', CAP / 'Script5.png')
    d.paso_('Revisar la documentación de Create a Membership')
    d.p('Create a Membership (POST /memberships) agrega a una persona a la sala. El cuerpo requiere roomId y la persona se '
        'identifica con personEmail o personId. La API agrega una persona por solicitud.')
    d.imagen_('Documentación de Create a Membership', CAP / 'Parte6.2.png')
    d.paso_('Agregar a un compañero a la sala desde Python')
    d.p('create-membership.py envía el room_id y el correo configurado en person_email, que debe ser el de otra persona: '
        'el creador ya es miembro y la API respondería 409.')
    d.codigo('create-membership.py', leer('create-membership.py'))
    d.imagen_('Ejecución de create-membership.py', CAP / 'Script6.png')
    d.p('Al volver a ejecutar list-memberships.py, la sala muestra los dos miembros.')
    d.imagen_('Ejecución de list-memberships.py con los dos miembros', CAP / 'Script5.1.png')
    d.imagen_('Miembros de la sala en la aplicación Webex', CAP / 'AppMiembros.png')


def parte7(d):
    d.h2('Parte 7: Administrar mensajes')
    d.paso_('Revisar la documentación de Create a Message')
    d.p('Un mensaje puede contener texto plano (text), texto con formato Markdown (markdown) o un archivo adjunto. Create a '
        'Message (POST /messages) lo publica en la sala indicada por roomId, o como mensaje directo con toPersonEmail.')
    d.imagen_('Documentación de Create a Message', CAP / 'Parte7.png')
    d.paso_('Enviar un mensaje Markdown desde Python')
    d.p('create-markdown-message.py envía el texto configurado en message dentro del parámetro markdown. En la respuesta, '
        'Webex devuelve el texto plano equivalente (text) y la conversión a HTML (html): los dobles asteriscos de Markdown se '
        'transformaron en etiquetas <strong>.')
    d.codigo('create-markdown-message.py', leer('create-markdown-message.py'))
    d.imagen_('Ejecución de create-markdown-message.py', CAP / 'Script7.png')
    d.imagen_('Mensaje con formato Markdown en la sala de la aplicación Webex', CAP / 'AppMensaje.png')


def resultados(d):
    d.h1_('RESULTADOS')
    d.p('Todas las solicitudes del laboratorio respondieron con el código 200. La tabla resume lo obtenido en cada parte.')
    d.datos('Resultados por parte',
            ['Parte', 'Solicitud', 'Resultado'],
            [['3', 'GET /people/me', 'Datos de la cuenta autenticada (Mateo Criollo)'],
             ['4', 'GET /people?email=', 'Datos del compañero consultado (Antonio Revilla)'],
             ['5', 'GET /rooms, POST /rooms', 'Sala DevNet Associate Training GR03 creada y listada'],
             ['6', 'GET /memberships, POST /memberships', 'Compañero agregado; la sala pasó de uno a dos miembros'],
             ['7', 'POST /messages', 'Mensaje publicado y convertido de Markdown a HTML']],
            [900, 3200, 4404])
    d.p('La tabla siguiente compara los scripts del grupo con los del manual de referencia.')
    d.datos('Mejoras respecto de los scripts de referencia',
            ['Aspecto', 'Scripts de referencia', 'Scripts del grupo'],
            [['Token y datos personales', 'Escritos en cada script', 'Leídos de config.json, excluido del repositorio'],
             ['ID de la sala', 'Se copia a mano', 'create-rooms.py lo guarda en config.json'],
             ['Filtro de membresías', 'RoomId (la API lo ignora)', 'roomId: lista solo los miembros de la sala'],
             ['Errores', 'Se imprime el JSON sin explicación', 'Código HTTP y mensaje claro (401, 400, 409)'],
             ['Nombre del script de mensajes', 'creat-markdown-message.py', 'create-markdown-message.py']],
            [2300, 2900, 3304])


# ---------------------------------------------------------------------- CIERRE
def conclusiones(d):
    d.h1_('CONCLUSIONES')
    d.p('Las API REST de Webex permiten automatizar desde Python las tareas de colaboración que normalmente se hacen en la '
        'aplicación: con siete scripts breves se consultaron personas, se creó una sala, se agregó un miembro y se publicó '
        'un mensaje, y cada resultado se comprobó en la aplicación Webex.')
    d.p('Todas las solicitudes siguen el mismo patrón: URL del recurso, encabezado Authorization con el token Bearer y '
        'parámetros de consulta (GET) o cuerpo JSON (POST). Una vez comprendido en la Parte 3, el resto del laboratorio '
        'consiste en cambiar el recurso y los parámetros según la documentación.')
    d.p('Las operaciones se encadenan mediante identificadores: el ID que devuelve la creación de la sala es el dato que '
        'necesitan las membresías y los mensajes. Guardarlo automáticamente evita errores de copia entre scripts.')
    d.p('La documentación interactiva de developer.webex.com es la referencia principal: los nombres de los parámetros '
        'distinguen mayúsculas y minúsculas, como lo demostró el filtro RoomId del script de referencia, que la API ignoraba '
        'sin devolver error.')
    d.p('El token de acceso personal da acceso completo a la cuenta durante 12 horas. Mantenerlo fuera del código y del '
        'repositorio, y ocultarlo en las capturas, es una práctica básica de seguridad al trabajar con cualquier API.')


def recomendaciones(d):
    d.h1_('RECOMENDACIONES')
    d.vineta('Generar el token al iniciar la sesión de trabajo y realizar todas las partes en ese periodo; si un script '
             'responde 401, copiar un token nuevo en config.json.')
    d.vineta('No subir config.json al repositorio ni mostrar el token en capturas o mensajes, y verificar que esté incluido '
             'en .gitignore.')
    d.vineta('Ejecutar create-rooms.py una sola vez, porque cada ejecución crea una sala nueva.')
    d.vineta('Usar en person_email el correo de otro usuario registrado en Webex; el creador de la sala ya es miembro.')
    d.vineta('Consultar la documentación de developer.webex.com antes de escribir cada solicitud y respetar exactamente el '
             'nombre de los parámetros.')
    d.vineta('Para integraciones permanentes, usar un bot o una integración OAuth de Webex en lugar del token personal, que '
             'caduca y representa a una persona.')


def referencias(d):
    d.h1_('REFERENCIAS BIBLIOGRÁFICAS')
    for ref in (
        'Bray, T. (Ed.). (2017). The JavaScript Object Notation (JSON) Data Interchange Format (RFC 8259). IETF. https://www.rfc-editor.org/rfc/rfc8259',
        'Cisco Networking Academy. (2020). Laboratorio 8.6.7: Construir un script de Python para administrar equipos de Webex. DevNet Associate.',
        'Cisco Systems. (s. f.). Webex for Developers: API Reference. https://developer.webex.com/',
        'Cisco Systems. (s. f.). Webex. https://www.webex.com/',
        'Fielding, R. T. (2000). Architectural Styles and the Design of Network-based Software Architectures [Tesis doctoral, University of California, Irvine]. https://ics.uci.edu/~fielding/pubs/dissertation/top.htm',
        'Fielding, R., Nottingham, M. y Reschke, J. (Eds.). (2022). HTTP Semantics (RFC 9110). IETF. https://www.rfc-editor.org/rfc/rfc9110',
        'Jones, M. y Hardt, D. (2012). The OAuth 2.0 Authorization Framework: Bearer Token Usage (RFC 6750). IETF. https://www.rfc-editor.org/rfc/rfc6750',
        'Python Software Foundation. (s. f.). Python Documentation. https://docs.python.org/3/',
        'Reitz, K. y colaboradores. (s. f.). Requests: HTTP for Humans. https://requests.readthedocs.io/',
    ):
        d.vineta(ref, num=7, jc='left')
