"""Genera el ECUD de EurekaBank v2 .NET (BDD en la nube) para TG.2.2 (SOAP) y TG.2.4 (REST).

Uso:  python -X utf8 ecud_tg2net.py            (genera los dos)
      python -X utf8 ecud_tg2net.py SOAP|REST

Plantilla de formato: el ECUD de TG.1.2 (misma estructura que la de TG.1.1 que usa ecud_tg2.py). Orden acordado:
  1) plataforma de BDD en la nube y despliegue (ECUD_RC01..RC09), 2) funciones anteriores (ECUD1..7),
  3) funciones nuevas del taller Mashup .NET (ECUD8..23, una por RF), 4) incluidos (ECUD24..27),
  5) extendidos (ECUD28..36).
Los códigos de RF, errores, operaciones y reglas salen del ERS .NET (ers_tg2net.py). Actores: Operador de la nube,
Administrador, Cajero y Cliente (el dueño del comercio es una condición del Cliente).
"""
import copy
import sys
from pathlib import Path

import docx
from docx.oxml.ns import qn

sys.path.insert(0, str(Path(__file__).parent))
from docclon import (_limpiar_ids, poner_celda, poner_imagen, poner_seq, poner_texto,  # noqa: E402
                     reemplazar_en_parrafos, texto)
from ecud_tg2 import AUTORES, clave, diagrama  # noqa: E402
from ers_tg2net import CODIGOS, OPERACIONES, OPERADOR, REVISION_NET  # noqa: E402

REPO = Path(__file__).resolve().parents[3]
PLANTILLA = REPO / 'PARCIAL1/TG.1.2. PAO202651_EUREKA_BDDLOCAL_SOAP_DOTNET_NRC36884_GR03/01. UML/02 ECUD/ECUD_EUREKA_SOAP_DOTNET_BDDLOCAL_GR03.docx'
DESTINO = {
    'SOAP': REPO / 'PARCIAL2/TG.2.2. PAO202651_EUREKA_BDDNUBE_SOAP_DOTNET_NRC36884_GR03/01. UML/02 ECUD/ECUD_EUREKA_SOAP_DOTNET_BDDNUBE_GR03.docx',
    'REST': REPO / 'PARCIAL2/TG.2.4. PAO202651_EUREKA_BDDNUBE_RESTFUL_DOTNET_NRC36884_GR03/01. UML/02 ECUD/ECUD_EUREKA_RESTFUL_DOTNET_BDDNUBE_GR03.docx',
}
FECHA = '08/12/2026'
TODOS = 'Administrador / Cajero / Cliente'
DUENO = 'Cliente (dueño del comercio) / Administrador'


# ---------------------------------------------------------------------------------------------
def casos(e):
    soap = e == 'SOAP'
    art = 'WS_EUREKA_NUBE_DOTNET_SOAP' if soap else 'WS_EUREKA_NUBE_DOTNET_REST'

    def op(rf, i=0):
        o = [x for x in OPERACIONES if x[0] == rf][i]
        return '%s.%s' % (o[1], o[2]) if soap else '%s /api%s' % (o[4], o[5])

    def inv(rf, datos, i=0):
        if soap:
            return 'El controlador del cliente invoca %s con %s y el token en la cabecera SOAP.' % (op(rf, i), datos)
        return 'El controlador del cliente envía %s con %s y el token en Authorization: Bearer.' % (op(rf, i), datos)

    def err(cod):
        if soap:
            return 'un FaultException<ErrorServicio> con %s' % cod
        http = [x[2] for x in CODIGOS if x[0] == cod]
        return 'una respuesta JSON con %s (HTTP %s)' % (cod, http[0] if http else '400')

    TOKEN = 'la cabecera SOAP' if soap else 'la cabecera Authorization'
    VAL = 'Ejecuta ECUD24 Validar token y rol de sesión.'
    DAT = 'Ejecuta ECUD25 Validar datos de la operación.'
    I_TD = 'ECUD24 Validar token y rol de sesión; ECUD25 Validar datos de la operación.'
    I_T = 'ECUD24 Validar token y rol de sesión.'
    I_TDM = I_TD[:-1] + '; ECUD26 Registrar movimiento transaccional.'
    I_TDE = I_TD[:-1] + '; ECUD27 Consultar servicio externo.'

    C = []

    def caso(grupo, ident, nombre, desc, meta, pre, post, pasos, alt, inc='N/A', ext='N/A', actor='Actor'):
        C.append(dict(grupo=grupo, id=ident, nombre=nombre, desc=desc, meta=meta, pre=pre, post=post,
                      pasos=pasos, alt=alt, inc=inc, ext=ext, actor=actor))

    FALLA_NUBE = 'ECUD_RC09 Gestionar falla de la infraestructura en la nube.'

    # ---- 1. Plataforma en la nube y despliegue ------------------------------------------------
    G1 = 'nube'
    caso(G1, 'ECUD_RC01', 'Iniciar sesión en AWS',
         'Autenticar al operador de la nube en la cuenta AWS del grupo para poder operar la base de datos y la publicación (RC-01).',
         'Que la AWS CLI del equipo quede con credenciales temporales válidas en la región us-east-2.',
         'El operador fue invitado al proyecto AWS del grupo.\nEl equipo tiene AWS CLI v2, el Session Manager plugin y el repositorio con PARCIAL2/BDD_NUBE_AWS.',
         'Éxito: la CLI queda autenticada y los demás comandos de aws-bdd.ps1 funcionan.\nFallo: la CLI no tiene credenciales y los comandos se rechazan.',
         [('Abre PowerShell en PARCIAL2/BDD_NUBE_AWS y ejecuta .\\aws-bdd.ps1 login.', 'Ejecuta aws login y abre el navegador con la página de inicio de sesión de AWS.'),
          ('Inicia sesión con su cuenta del proyecto y autoriza el acceso de la CLI.', 'AWS emite credenciales temporales y la CLI las guarda para la región us-east-2.'),
          ('Revisa el mensaje del script.', 'Muestra la identidad autenticada y queda listo para los demás comandos.')],
         '1. El navegador no se abre o se cancela la autorización: la CLI queda sin credenciales; se ejecuta ECUD_RC09.\n2. Las credenciales temporales vencen durante la jornada: se vuelve a ejecutar este caso de uso.\n3. No se usan claves de acceso permanentes.',
         ext=FALLA_NUBE, actor=OPERADOR)
    caso(G1, 'ECUD_RC02', 'Consultar estado de la infraestructura',
         'Informar si la EC2 puente, la RDS de SQL Server y la EC2 de publicación están encendidas, apagadas o en transición (RC-02).',
         'Que el operador sepa si debe encender la infraestructura o si otro integrante ya la está usando.',
         'ECUD_RC01 completado (CLI autenticada).',
         'Se muestra el estado de grupo03-puente-bdd, grupo03-mssql y grupo03-iis; no se modifica ningún recurso.',
         [('Ejecuta .\\aws-bdd.ps1 estado.', 'Consulta a EC2 el estado de las instancias grupo03-puente-bdd y grupo03-iis.'),
          ('', 'Consulta a RDS el estado de la instancia grupo03-mssql.'),
          ('Lee el resultado.', 'Muestra cada recurso con su estado (running/available en verde, stopped en gris, starting/stopping en amarillo).')],
         '1. Credenciales vencidas o región incorrecta: se ejecuta ECUD_RC09.\n2. Un recurso está en transición: el operador espera y vuelve a consultar.\n3. La EC2 grupo03-iis aún no existe (antes de la fase de despliegue): solo se muestran la EC2 puente y la RDS.',
         ext=FALLA_NUBE, actor=OPERADOR)
    caso(G1, 'ECUD_RC03', 'Encender y apagar la base de datos',
         'Encender bajo demanda la RDS de SQL Server y la EC2 puente y apagarlas al terminar; como respaldo, EventBridge Scheduler las apaga cada noche (RC-03).',
         'Que la base esté disponible solo mientras se usa, sin consumir créditos de más.',
         'ECUD_RC01 completado.\nSe avisó en el grupo qué base se va a usar.',
         'Encender: EC2 en running y RDS en available.\nApagar: RDS en stopped y EC2 puente en stopped si no queda otra base encendida.',
         [('Ejecuta .\\aws-bdd.ps1 encender sqlserver.', 'Inicia la EC2 grupo03-puente-bdd y la RDS grupo03-mssql si están detenidas.'),
          ('', 'Espera a que la EC2 esté running y la RDS available (5 a 15 minutos) mostrando el avance.'),
          ('Trabaja con la base (ECUD_RC04 y siguientes).', ''),
          ('Al terminar, ejecuta .\\aws-bdd.ps1 apagar sqlserver.', 'Detiene la RDS y, si no queda otra base encendida, también la EC2 puente.'),
          ('', 'A las 23:00, hora de Ecuador, las tareas del grupo grupo03-apagado-nocturno detienen la RDS y después las EC2 que hayan quedado encendidas (incluida grupo03-iis).')],
         '1. La RDS ya está encendida por otro integrante: el script lo informa y no hace nada más.\n2. Una RDS detenida 7 días se enciende sola por mantenimiento: el apagado nocturno la vuelve a detener.\n3. Falla al iniciar un recurso: se ejecuta ECUD_RC09.',
         ext=FALLA_NUBE, actor=OPERADOR)
    caso(G1, 'ECUD_RC04', 'Abrir el túnel SSM',
         'Publicar la RDS privada en 127.0.0.1,1434 mediante un túnel cifrado de AWS Systems Manager a través de la EC2 puente (RC-04).',
         'Que el servidor de desarrollo y SQL Server Management Studio o DBeaver lleguen a la base sin exponerla a internet.',
         'ECUD_RC03 completado (EC2 running y RDS available).\nEl puerto 1434 está libre en el equipo.',
         'Éxito: el túnel queda escuchando en 127.0.0.1,1434 mientras la ventana siga abierta.\nFallo: no hay conexión con la base.',
         [('Abre otra ventana de PowerShell y ejecuta .\\aws-bdd.ps1 tunel sqlserver.', 'Inicia una sesión de Session Manager hacia la EC2 puente con reenvío de puerto al endpoint privado de la RDS (1433).'),
          ('', 'Publica la conexión en 127.0.0.1,1434 (en SQL Server el puerto va después de una coma); el tráfico viaja cifrado y la EC2 no abre puertos de entrada.'),
          ('Deja la ventana abierta mientras trabaja.', 'Muestra “Waiting for connections…” y atiende las conexiones entrantes.')],
         '1. La EC2 o la RDS no están encendidas: se ejecuta ECUD_RC09 y luego ECUD_RC03.\n2. El puerto 1434 está ocupado (por ejemplo, por SQL Browser local): el script lo informa.\n3. Se cierra la ventana o se corta la red: el servidor de desarrollo responde SYS-001 (ECUD36) hasta reabrir el túnel.',
         ext=FALLA_NUBE, actor=OPERADOR)
    caso(G1, 'ECUD_RC05', 'Cargar y verificar la base de datos',
         'Ampliar la base eurekabank con los scripts de la versión 2 y verificar que quedó consistente (RC-05).',
         'Que la base en la nube tenga las 15 tablas, los roles, los datos de prueba y el cuadre de saldos, cobros y pagos correcto.',
         'ECUD_RC04 completado.\nSQL Server Management Studio o DBeaver tiene la conexión AWS SQL Server (127.0.0.1,1434, usuario administrador).\nLos scripts 01 a 03 ya están cargados desde el 30/11/2026.\nSe avisó al grupo antes de ejecutar.',
         'La base eurekabank queda con la columna usuario.rol, el usuario ADMIN, el empleado 9999 y las tablas usuario_cliente, establecimientos, solicitudes_qr, pagos_qr y agencias; el usuario eureka conserva solo SELECT, INSERT y UPDATE.',
         [('Abre la conexión AWS SQL Server.', 'Se conecta a la RDS por el túnel y comprueba @@SERVERNAME, la versión 2022 y la hora de Ecuador con GETDATE().'),
          ('Ejecuta 05_roles_usuarios_cliente.', 'Agrega usuario.rol (ADMINISTRADOR o CAJERO), crea el usuario ADMIN, la tabla usuario_cliente con claves BCrypt y el empleado 9999 (internet).'),
          ('Ejecuta 06_pagos_qr y 07_agencias.', 'Crea establecimientos, solicitudes_qr, pagos_qr y agencias y carga sus datos de prueba.'),
          ('Ejecuta 04_consultas y 08_consultas_v2.', 'Muestra los conteos por tabla y el cuadre de cada cuenta, de los cobros y de los pagos.')],
         '1. Los scripts ya se ejecutaron: solo se ejecutan 04_consultas y 08_consultas_v2.\n2. Un script falla: se corrige y se vuelve a ejecutar desde ese script (usan GO y la misma collation que el 01).\n3. El cuadre no da: se avisa al grupo antes de reiniciar; el script 01 borra la base de todos y no se ejecuta sin acuerdo.',
         ext=FALLA_NUBE, actor=OPERADOR)
    caso(G1, 'ECUD_RC06', 'Configurar la conexión del servidor',
         'Configurar el servidor para que se conecte a la RDS por el túnel con Entity Framework Core y el usuario de la aplicación, y comprobar la conexión (RC-06).',
         'Que el servidor quede listo para atender a los cuatro clientes con la base en la nube.',
         'ECUD_RC04 y ECUD_RC05 completados.\nLa solución compila y EurekaBankContext ya se generó con Scaffold-DbContext (Database First).',
         'Éxito: la prueba de conexión pasa y el servidor puede ejecutarse con Kestrel.\nFallo: el servidor responde SYS-001.',
         [('Copia conexion.json.example como conexion.json y escribe la clave del usuario eureka.', 'Toma la cadena Data Source=127.0.0.1,1434; Initial Catalog=eurekabank; User ID=eureka; Encrypt=True del archivo, que no se sube al repositorio.'),
          ('Ejecuta la prueba de conexión.', 'Crea EurekaBankContext con el proveedor de SQL Server, abre la conexión y consulta versión, base y hora.'),
          ('Revisa el resultado.', 'Muestra SQL Server 2022, la base eurekabank y la hora de Ecuador; el servidor %s queda listo en el puerto %s.' % (art, '8196' if soap else '8197'))],
         '1. Clave incorrecta o túnel cerrado: la prueba muestra el error de conexión; se revisa conexion.json o se ejecuta ECUD_RC04.\n2. Cambió una tabla: se vuelve a ejecutar Scaffold-DbContext sin tocar los archivos generados; nunca se ejecutan migraciones contra la RDS.\n3. Se quiere desarrollar sin AWS: la cadena apunta a una instancia local de SQL Server.',
         ext=FALLA_NUBE[:-1] + '; ECUD36 Gestionar falla de la base de datos.', actor=OPERADOR)
    caso(G1, 'ECUD_RC07', 'Publicar en EC2 con IIS',
         'Publicar el servidor %s y la web MVC en la EC2 Windows grupo03-iis con IIS y el .NET 10 Hosting Bundle, accesibles por HTTPS (RC-07).' % art,
         'Que la solución pueda usarse desde otra red, incluido el pago QR desde un celular.',
         'ECUD_RC01 completado.\nExiste la EC2 Windows Server grupo03-iis en la misma VPC que la RDS, con su grupo de seguridad (80/443 desde internet y RDP solo desde la IP de quien la configura).\nLa solución compila en Release.',
         'Éxito: el servicio %s y la web responden por HTTPS desde otra red.\nFallo: IIS devuelve un error y nada cambia en la base.' % ('SOAP' if soap else 'REST'),
         [('Enciende la EC2 grupo03-iis y se conecta por RDP.', 'AWS inicia la instancia; Windows Server queda disponible con IIS y el .NET 10 Hosting Bundle instalados.'),
          ('Ejecuta dotnet publish -c Release del servidor y de la web.', 'Genera las carpetas de publicación con el módulo ASP.NET Core para IIS (web.config).'),
          ('Copia las publicaciones y crea las aplicaciones del sitio en el Administrador de IIS.', 'IIS crea un grupo de aplicaciones sin código administrado para cada aplicación y las inicia.'),
          ('Asocia el certificado al enlace HTTPS (443).', 'IIS sirve el sitio por HTTPS, requisito para que la cámara del celular lea el QR.'),
          ('Abre el servicio y la web desde otro equipo.', 'Responde %s y la página de inicio de sesión de la web.' % ('el WSDL de cada servicio' if soap else 'Swagger y la API bajo /api'))],
         '1. Falta el Hosting Bundle: IIS responde HTTP 500.19; se instala y se reinicia IIS.\n2. La aplicación no conecta con la base: se ejecuta ECUD_RC08.\n3. La EC2 no inicia o no responde: se ejecuta ECUD_RC09.\n4. No se suben publicaciones, la clave .pem ni contraseñas de la EC2 al repositorio.',
         inc='ECUD_RC08 Configurar la conexión de producción.', ext=FALLA_NUBE, actor=OPERADOR)
    caso(G1, 'ECUD_RC08', 'Configurar la conexión de producción',
         'Conectar la aplicación publicada al endpoint privado de la RDS con la cadena en una variable de entorno, sin túnel (RC-08).',
         'Que la solución publicada use la base en la nube sin que la base sea pública ni haya claves en el repositorio.',
         'ECUD_RC07 en curso: las aplicaciones están creadas en IIS.\nEl grupo de seguridad de la RDS acepta el puerto 1433 solo desde el grupo de seguridad de la EC2.',
         'La aplicación publicada lee la cadena de producción y opera sobre la RDS; la EC2 queda en el apagado nocturno.',
         [('Define en el grupo de aplicaciones de IIS la variable de entorno ConnectionStrings__Eureka.', 'La cadena apunta al endpoint privado grupo03-mssql…rds.amazonaws.com,1433 con el usuario eureka y Encrypt=True; reemplaza a conexion.json.'),
          ('Configura Qr:UrlBase con la dirección HTTPS de la web publicada.', 'Los cobros QR nuevos contienen https://<host-web>/PagosQR/Resolver/<tokenQR>.'),
          ('Recicla el grupo de aplicaciones y prueba el inicio de sesión.', 'Se conecta a la RDS por la red privada de la VPC y responde OK-000.'),
          ('Cambia Servidor:Url en el appsettings.json de la consola, el escritorio y el móvil.', 'Los clientes apuntan a la EC2 sin recompilar.'),
          ('Agrega la EC2 al grupo grupo03-apagado-nocturno.', 'EventBridge Scheduler la detiene cada noche; se enciende solo para probar y para la defensa.')],
         '1. El grupo de seguridad de la RDS no admite a la EC2: la conexión agota el tiempo; se corrige la regla de entrada 1433.\n2. Variable mal escrita: la aplicación no encuentra la cadena y responde SYS-001 (ECUD36).',
         ext=FALLA_NUBE[:-1] + '; ECUD36 Gestionar falla de la base de datos.', actor=OPERADOR)
    caso(G1, 'ECUD_RC09', 'Gestionar falla de la infraestructura en la nube',
         'Atender los errores al operar AWS: credenciales vencidas, región incorrecta, recursos detenidos o en transición, túnel que no abre y EC2 que no responde.',
         'Que el operador identifique la causa y recupere el acceso sin crear ni borrar recursos.',
         'Uno de los casos ECUD_RC01 a ECUD_RC08 falló.',
         'Se informa la causa y la acción a seguir; ningún recurso de AWS se crea ni se borra por este caso.',
         [('Ejecuta un comando de aws-bdd.ps1 o una acción sobre la EC2.', 'Detecta el error devuelto por AWS (credenciales, región, estado del recurso, Session Manager o grupo de seguridad).'),
          ('', 'Muestra un mensaje claro con la causa y el comando que la resuelve (login, encender o esperar).'),
          ('Aplica la acción indicada.', 'Al repetir el comando, continúa el caso de uso original.')],
         '1. Credenciales vencidas: ejecutar ECUD_RC01.\n2. Recurso detenido: ejecutar ECUD_RC03 o encender la EC2 grupo03-iis.\n3. Recurso en transición: esperar y consultar con ECUD_RC02.\n4. Error persistente: consultar la sección de problemas comunes de BDD_NUBE_AWS/GUIA.md.',
         ext='ECUD_RC01 a ECUD_RC08, cuando una operación sobre AWS falla.', actor=OPERADOR)

    # ---- 2. Funciones anteriores -------------------------------------------------------------
    G2 = 'anteriores'
    if soap:
        login_paso = 'El controlador del cliente invoca %s con tipo, usuario, clave y nombre del equipo.' % op('RF-01')
    else:
        login_paso = 'El controlador del cliente envía %s con tipo, usuario, clave y equipo en JSON.' % op('RF-01')
    caso(G2, 'ECUD1', 'Iniciar sesión',
         'Validar las credenciales del empleado (administrador o cajero) o del cliente según el tipo de usuario y emitir un token con el rol que autorice las demás operaciones (RF-01).',
         'Que el usuario obtenga un token válido y vea el menú que corresponde a su rol.',
         'El servidor está en ejecución y conectado a la RDS (ECUD_RC06 o ECUD_RC08).\nEl usuario está registrado en la tabla usuario (empleado) o usuario_cliente (cliente).',
         'Éxito: se emite un token de 30 minutos con el rol; para el empleado se registra el ingreso en logsession y para el cliente se actualiza ultimo_acceso.\nFallo: no se emite token y el cliente recibe %s.' % err('AUTH-001'),
         [('Abre el cliente (consola, escritorio, web o móvil).', 'Muestra el inicio de sesión con el selector Empleado / Cliente y los campos usuario y contraseña.'),
          ('Elige el tipo de usuario, escribe sus credenciales y confirma.', login_paso),
          ('', 'Verifica que tipo, usuario y clave no estén vacíos y que el tipo sea EMPLEADO o CLIENTE.'),
          ('', 'Empleado: busca en usuario con el hash SHA-256 de la clave, verifica el estado ACTIVO y toma el rol (ADMINISTRADOR o CAJERO) de usuario.rol. Cliente: busca en usuario_cliente, verifica la clave con BCrypt, el estado y que no esté bloqueado.'),
          ('', 'Registra el acceso (logsession o ultimo_acceso), reinicia el contador de fallos y genera el token con el rol.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con token, expiración, rol y datos del usuario; el cliente guarda el token (la web en su cookie de autenticación) y muestra el menú del rol.')],
         '1. Datos vacíos o tipo inválido: DATA-001 sin consultar la base.\n2. Credenciales incorrectas, usuario no activo o cliente bloqueado: se ejecuta ECUD28.\n3. Base de datos no disponible: se ejecuta ECUD36.',
         ext='ECUD28 Gestionar credenciales incorrectas; ECUD36 Gestionar falla de la base de datos.', actor=TODOS)
    caso(G2, 'ECUD2', 'Cerrar sesión',
         'Invalidar el token del usuario y terminar su sesión en el cliente (RF-02).',
         'Que el token deje de servir y el cliente vuelva al inicio de sesión.',
         'El usuario tiene una sesión iniciada.',
         'El token queda invalidado; para el empleado se registra la salida en logsession. El cliente borra la sesión local.',
         [('Elige Cerrar sesión en el menú.', inv('RF-02', 'ningún dato adicional')),
          ('', 'Busca la sesión del token y la elimina; si es un empleado registra la fecha de salida en logsession.'),
          ('Ve la pantalla de inicio de sesión.', 'Devuelve OK-000; el cliente elimina el token (la web cierra su cookie de autenticación) y muestra el inicio de sesión.')],
         '1. El token ya no es válido: se ejecuta ECUD29 y el cliente igualmente vuelve al inicio de sesión.',
         ext='ECUD29 Gestionar sesión inválida o rol no autorizado.', actor=TODOS)
    caso(G2, 'ECUD3', 'Consultar cuenta',
         'Mostrar los datos de una cuenta; el cliente solo puede consultar las suyas (RF-03).',
         'Que el usuario conozca titular, moneda, saldo y estado de la cuenta.',
         'El usuario tiene una sesión válida.',
         'Se muestran los datos de la cuenta; la base no se modifica.',
         [('Elige Consultar cuenta y escribe el código de 8 dígitos (el cliente lo elige de sus cuentas).', inv('RF-03', 'el código de cuenta')),
          ('', VAL), ('', DAT),
          ('', 'Busca la cuenta con su titular, moneda y sucursal con una consulta LINQ; si el usuario es cliente, verifica que sea el titular.'),
          ('Revisa los datos.', 'Devuelve OK-000 con código, titular, moneda, saldo, estado, sucursal y fecha de creación.')],
         '1. Cuenta inexistente o ajena (cliente): se ejecuta ECUD30.\n2. Una cuenta no activa se muestra con su estado.\n3. Base no disponible: ECUD36.',
         inc=I_TD, ext='ECUD30 Gestionar cuenta inexistente, ajena o inactiva; ECUD36 Gestionar falla de la base de datos.', actor=TODOS)
    caso(G2, 'ECUD4', 'Consultar movimientos',
         'Mostrar el historial de movimientos de una cuenta, incluidos los pagos y cobros QR (RF-04).',
         'Que el usuario revise las operaciones de la cuenta.',
         'El usuario tiene una sesión válida.',
         'Se muestran los movimientos; la base no se modifica.',
         [('Elige Consultar movimientos e indica la cuenta.', inv('RF-04', 'el código de cuenta')),
          ('', VAL), ('', DAT),
          ('', 'Verifica la cuenta (y que sea propia si opera un cliente) y obtiene sus movimientos del más reciente al más antiguo.'),
          ('Revisa la lista.', 'Devuelve OK-000 con número, fecha, tipo, acción, importe y cuenta de referencia (incluidos 011 y 012); el cliente distingue ingresos y salidas con icono, signo y color.')],
         '1. La cuenta no tiene movimientos: OK-000 con lista vacía y el mensaje “La cuenta no registra movimientos”.\n2. Cuenta inexistente o ajena: ECUD30.\n3. Base no disponible: ECUD36.',
         inc=I_TD, ext='ECUD30 Gestionar cuenta inexistente, ajena o inactiva; ECUD36 Gestionar falla de la base de datos.', actor=TODOS)
    caso(G2, 'ECUD5', 'Registrar depósito',
         'Registrar en ventanilla un depósito en una cuenta activa (RF-05).',
         'Que el saldo aumente y quede el movimiento con el cajero que lo hizo.',
         'El cajero tiene una sesión válida.',
         'Éxito: saldo y contador actualizados y movimiento 003 registrado.\nFallo: no cambia nada.',
         [('Elige Depósito, escribe la cuenta y el importe y confirma.', inv('RF-05', 'cuenta e importe')),
          ('', VAL + ' El rol debe ser CAJERO.'), ('', DAT),
          ('', 'Ejecuta ECUD26 Registrar movimiento transaccional con el tipo 003 (Depósito) y el empleado autenticado.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el nuevo saldo y el número de movimiento; el cliente muestra el comprobante.')],
         '1. El usuario es administrador o cliente: ECUD29 (AUTH-005).\n2. Importe inválido: ECUD25 (MOV-001).\n3. Cuenta inexistente o inactiva: ECUD30.\n4. Falla de la base: ECUD36 y se revierte todo.',
         inc=I_TDM,
         ext='ECUD29 Gestionar sesión inválida o rol no autorizado; ECUD30 Gestionar cuenta inexistente, ajena o inactiva; ECUD36 Gestionar falla de la base de datos.', actor='Cajero')
    caso(G2, 'ECUD6', 'Registrar retiro',
         'Registrar en ventanilla un retiro de una cuenta activa con saldo suficiente (RF-06).',
         'Que el saldo disminuya y quede el movimiento con el cajero que lo hizo.',
         'El cajero tiene una sesión válida.',
         'Éxito: saldo y contador actualizados y movimiento 004 registrado.\nFallo: no cambia nada.',
         [('Elige Retiro, escribe la cuenta y el importe y confirma.', inv('RF-06', 'cuenta e importe')),
          ('', VAL + ' El rol debe ser CAJERO.'), ('', DAT),
          ('', 'Ejecuta ECUD26 con el tipo 004 (Retiro); con la fila bloqueada verifica que el saldo alcance.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el nuevo saldo y el número de movimiento.')],
         '1. El usuario es administrador o cliente: ECUD29.\n2. Saldo insuficiente: ECUD31.\n3. Cuenta inexistente o inactiva: ECUD30.\n4. Falla de la base: ECUD36.',
         inc=I_TDM, ext='ECUD29; ECUD30; ECUD31 Gestionar fondos insuficientes; ECUD36.', actor='Cajero')
    caso(G2, 'ECUD7', 'Registrar transferencia',
         'Transferir un importe entre dos cuentas de la misma moneda en una sola transacción; el cliente solo desde una cuenta propia (RF-07).',
         'Que el dinero pase del origen al destino sin estados intermedios.',
         'El cajero o el cliente tiene una sesión válida.',
         'Éxito: dos saldos actualizados y movimientos 009 (origen) y 008 (destino).\nFallo: no cambia ninguna cuenta.',
         [('Elige Transferencia, indica cuenta de origen (el cliente la elige de las suyas), cuenta de destino e importe, y confirma.', inv('RF-07', 'cuentaOrigen, cuentaDestino e importe')),
          ('', VAL + ' El rol debe ser CAJERO o CLIENTE.'), ('', DAT + ' Verifica que origen y destino sean distintos.'),
          ('', 'Si opera un cliente, verifica que la cuenta de origen sea suya.'),
          ('', 'Ejecuta ECUD26 con las dos cuentas bloqueadas en orden de código: verifica estado, moneda y saldo y registra 009 y 008 con el empleado autenticado o el 9999.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el nuevo saldo de origen y los números de movimiento.')],
         '1. El usuario es administrador: ECUD29 (AUTH-005).\n2. Origen igual al destino o monedas distintas: ECUD32.\n3. Saldo insuficiente: ECUD31.\n4. Cuenta inexistente, ajena o inactiva: ECUD30.\n5. Falla en el segundo movimiento: ECUD36 y se revierte todo.',
         inc=I_TDM, ext='ECUD29; ECUD30; ECUD31; ECUD32 Gestionar transferencia o pago inválido; ECUD36.', actor='Cajero / Cliente')

    # ---- 3. Funciones nuevas -----------------------------------------------------------------
    G3 = 'nuevas'
    caso(G3, 'ECUD8', 'Consultar mis cuentas',
         'Listar las cuentas del cliente autenticado con sus saldos y el total por moneda (RF-08).',
         'Que el cliente vea de un vistazo todo su dinero en el banco.',
         'El cliente tiene una sesión válida.',
         'Se muestran las cuentas y los totales; la base no se modifica.',
         [('Abre Mis cuentas (es la pantalla inicial del cliente).', inv('RF-08', 'ningún dato adicional')),
          ('', VAL + ' El rol debe ser CLIENTE.'),
          ('', 'Obtiene todas las cuentas del cliente de la sesión, también las canceladas, con moneda y estado.'),
          ('', 'Calcula el total por moneda de las cuentas activas.'),
          ('Revisa sus cuentas.', 'Devuelve OK-000 con la lista y los totales; el cliente muestra los saldos con 2 decimales y el código ISO.')],
         '1. El usuario es empleado: ECUD29 (AUTH-005).\n2. El cliente no tiene cuentas (cliente recién registrado): lista vacía.\n3. Falla de la base: ECUD36.',
         inc=I_T, ext='ECUD29; ECUD36.', actor='Cliente')
    caso(G3, 'ECUD9', 'Convertir moneda',
         'Convertir un importe entre dos monedas consultando desde el servidor la API Frankfurter (RF-09).',
         'Que el usuario conozca el equivalente de un importe con la tasa vigente.',
         'El usuario tiene una sesión válida.',
         'Se muestra el resultado de la conversión; la conversión no modifica saldos.',
         [('Elige Conversión, escribe el importe y elige las dos monedas.', inv('RF-09', 'importe, moneda de origen y moneda de destino')),
          ('', VAL), ('', DAT + ' Verifica que las monedas sean códigos ISO 4217 admitidos.'),
          ('', 'Si las monedas son iguales, devuelve el mismo importe sin llamar a la API.'),
          ('', 'Ejecuta ECUD27 Consultar servicio externo para obtener la tasa (de IMemoryCache, 30 minutos, o de Frankfurter).'),
          ('', 'Calcula importe × tasa con 2 decimales y MidpointRounding.AwayFromZero.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con importe convertido, tasa (4 decimales), fecha de referencia, proveedor y, si se usó una tasa anterior, el aviso con su fecha.')],
         '1. Moneda desconocida o mal escrita: ECUD25 (CNV-001).\n2. Importe negativo o no numérico: ECUD25 (MOV-001).\n3. Frankfurter no responde y no hay tasa previa: ECUD35.',
         inc=I_TDE, ext='ECUD35 Gestionar servicio externo no disponible.', actor=TODOS)
    caso(G3, 'ECUD10', 'Convertir saldos',
         'Mostrar el equivalente de los saldos del cliente en la moneda elegida (RF-10).',
         'Que el cliente compare sus cuentas en una sola moneda.',
         'El cliente tiene una sesión válida.',
         'Se muestran los saldos y sus equivalentes; los saldos no cambian.',
         [('En Mis saldos elige la moneda de destino.', inv('RF-10', 'la moneda de destino')),
          ('', VAL + ' El rol debe ser CLIENTE.'), ('', DAT),
          ('', 'Obtiene las cuentas del cliente y, por cada moneda distinta, ejecuta ECUD27 para obtener la tasa.'),
          ('Revisa la tabla.', 'Devuelve OK-000 con cada cuenta, su saldo, la tasa con su fecha y el equivalente.')],
         '1. Frankfurter no responde: los saldos se devuelven sin convertir con el aviso de ECUD35.\n2. Moneda no admitida: ECUD25 (CNV-001).\n3. El usuario es empleado: ECUD29.',
         inc=I_TDE, ext='ECUD29; ECUD35.', actor='Cliente')
    caso(G3, 'ECUD11', 'Consultar agencias',
         'Listar las agencias activas con su ubicación, horario y servicios (RF-11).',
         'Que el usuario ubique las agencias del banco en el mapa o en la lista.',
         'El usuario tiene una sesión válida.',
         'Se muestran las agencias activas; la base no se modifica.',
         [('Elige Agencias.', inv('RF-11', 'ningún dato adicional')),
          ('', VAL),
          ('', 'Obtiene las agencias ACTIVAS y descarta las de coordenadas inválidas, registrándolas en el log (sin datos del usuario).'),
          ('Ve las agencias.', 'Devuelve OK-000 con la lista; la web, el escritorio y el móvil dibujan los marcadores con Leaflet sobre las teselas de OpenStreetMap y la consola muestra una tabla.')],
         '1. No hay agencias activas: OK-000 con lista vacía.\n2. Falla de la base: ECUD36.',
         inc=I_T, ext='ECUD36.', actor=TODOS)
    caso(G3, 'ECUD12', 'Calcular ruta a una agencia',
         'Calcular con OSRM las rutas desde un punto de origen hasta una agencia y marcar la más rápida y la más corta (RF-12).',
         'Que el usuario elija cómo llegar a la agencia.',
         'El usuario tiene una sesión válida y consultó las agencias (ECUD11).',
         'Se muestran las alternativas de ruta; la base no se modifica.',
         [('Elige una agencia e indica su ubicación (GPS en el móvil, geolocalización del navegador en la web o escrita a mano en escritorio y consola).', inv('RF-12', 'código de agencia, latitud y longitud')),
          ('', VAL), ('', DAT + ' Verifica latitud entre -90 y 90 y longitud entre -180 y 180.'),
          ('', 'Verifica que la agencia exista y esté activa.'),
          ('', 'Ejecuta ECUD27 para pedir a OSRM route las rutas con alternativas.'),
          ('', 'Marca la de menor duración como la más rápida y la de menor distancia como la más corta.'),
          ('Elige una alternativa.', 'Devuelve OK-000 con distancia (km), duración (min), geometría y pasos; los clientes con mapa dibujan la ruta y la consola lista los pasos.')],
         '1. El usuario no comparte su ubicación: la escribe a mano y el mapa sigue funcionando.\n2. Agencia inexistente o inactiva: AGE-001.\n3. OSRM no responde: ECUD35; las agencias siguen visibles.',
         inc=I_TDE, ext='ECUD35 Gestionar servicio externo no disponible.', actor=TODOS)
    caso(G3, 'ECUD13', 'Recomendar agencia más conveniente',
         'Recomendar la agencia activa de menor tiempo de viaje desde la ubicación del usuario con la matriz de OSRM (RF-13).',
         'Que el usuario sepa a qué agencia le conviene ir sin comparar las rutas una por una.',
         'El usuario tiene una sesión válida.',
         'Se muestra la agencia recomendada y la comparación; la base no se modifica.',
         [('Elige Agencia más conveniente e indica su ubicación.', inv('RF-13', 'latitud y longitud')),
          ('', VAL), ('', DAT + ' Verifica que las coordenadas estén dentro de rango.'),
          ('', 'Obtiene las agencias ACTIVAS con coordenadas válidas.'),
          ('', 'Ejecuta ECUD27 para pedir a OSRM table la duración y la distancia desde el origen hasta cada agencia en una sola consulta.'),
          ('', 'Elige la agencia de menor duración y ordena las demás por duración.'),
          ('Revisa la recomendación.', 'Devuelve OK-000 con la agencia recomendada, su distancia, duración y método (OSRM), y la comparación de todas; los clientes con mapa resaltan el marcador y pueden pedir la ruta (ECUD12).')],
         '1. OSRM no responde: calcula la distancia en línea recta (Haversine), elige la menor y devuelve el método LINEA_RECTA con una advertencia (RN-20).\n2. No hay agencias activas: AGE-001.\n3. Coordenadas fuera de rango: ECUD25 (DATA-001).',
         inc=I_TDE, ext='ECUD35 Gestionar servicio externo no disponible.', actor=TODOS)
    caso(G3, 'ECUD14', 'Registrar cliente',
         'Registrar un cliente con sus datos personales y su usuario de banca en línea (RF-14).',
         'Que el cliente nuevo pueda iniciar sesión en la banca en línea.',
         'El administrador tiene una sesión válida.',
         'Éxito: cliente y usuario_cliente insertados en una sola transacción, con la clave en BCrypt.\nFallo: no se inserta nada.',
         [('Elige Registrar cliente y llena cédula, nombres, apellidos, ciudad, dirección, teléfono, correo, usuario y clave.', inv('RF-14', 'los datos del cliente, el usuario y la clave')),
          ('', VAL + ' El rol debe ser ADMINISTRADOR.'), ('', DAT + ' Verifica la cédula de 10 dígitos y el formato del correo y del teléfono.'),
          ('', 'Verifica que no exista un cliente con esa cédula ni un usuario con ese nombre.'),
          ('', 'Genera el código del cliente y calcula el hash BCrypt de la clave.'),
          ('', 'En una transacción de EF Core inserta el cliente y su usuario_cliente ACTIVO y confirma.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con los datos del cliente registrado, sin la clave.')],
         '1. Cédula, correo o teléfono inválidos: ECUD34 (CLI-001).\n2. Cédula o usuario repetidos: ECUD34 (CLI-002).\n3. El usuario no es administrador: ECUD29.\n4. Falla de la base: ECUD36 y se revierte todo.\n5. El cliente nuevo no tiene cuentas (la apertura está fuera del alcance).',
         inc=I_TD, ext='ECUD29; ECUD34 Gestionar datos de cliente inválidos; ECUD36.', actor='Administrador')
    caso(G3, 'ECUD15', 'Consultar clientes',
         'Buscar clientes con un filtro y mostrar el detalle de uno con sus cuentas (RF-15).',
         'Que el administrador encuentre a un cliente y revise sus cuentas y su usuario de banca en línea.',
         'El administrador tiene una sesión válida.',
         'Se muestra la lista o el detalle; la base no se modifica.',
         [('Elige Clientes y escribe un filtro (cédula, código o nombre).', inv('RF-15', 'el filtro', 0)),
          ('', VAL + ' El rol debe ser ADMINISTRADOR.'),
          ('', 'Busca los clientes que coinciden con el filtro.'),
          ('Elige un cliente de la lista.', inv('RF-15', 'el código del cliente', 1)),
          ('', 'Obtiene el cliente con sus cuentas y el estado de su usuario de banca en línea.'),
          ('Revisa el detalle.', 'Devuelve OK-000 con los datos del cliente, sus cuentas con saldo y estado y el estado de su usuario.')],
         '1. Filtro sin coincidencias: OK-000 con lista vacía.\n2. Cliente inexistente: CTA-001.\n3. El usuario no es administrador: ECUD29.',
         inc=I_T, ext='ECUD29; ECUD36.', actor='Administrador')
    caso(G3, 'ECUD16', 'Administrar comercios',
         'Listar, registrar y activar o desactivar los comercios que cobran con QR (RF-16).',
         'Que cada comercio tenga un cliente dueño y una cuenta receptora activa donde recibir los pagos.',
         'El administrador tiene una sesión válida.\nEl cliente dueño y su cuenta receptora existen.',
         'Éxito: el comercio queda registrado o cambia de estado.\nFallo: no se modifica nada.',
         [('Abre Comercios.', inv('RF-16', 'ningún dato adicional', 0)),
          ('', VAL + ' El administrador ve todos los comercios; un cliente dueño solo los suyos.'),
          ('Revisa los comercios con su dueño, cuenta receptora, moneda y estado.', 'Devuelve OK-000 con la lista.'),
          ('Pulsa Nuevo comercio y llena nombre, RUC, dirección, teléfono, correo, cliente dueño y cuenta receptora.', inv('RF-16', 'los datos del comercio', 1)),
          ('', 'Verifica que la cuenta receptora exista, esté ACTIVA y sea del cliente dueño, e inserta el comercio ACTIVO.'),
          ('Si lo necesita, activa o desactiva un comercio.', inv('RF-16', 'id y nuevo estado', 2)),
          ('Ve el resultado.', 'Devuelve OK-000 y el cliente actualiza la lista.')],
         '1. Registrar o cambiar el estado sin ser administrador: ECUD29 (AUTH-005).\n2. Dueño o cuenta inexistente, o cuenta de otro cliente: ECUD30 (CTA-001).\n3. Cuenta receptora no activa: ECUD30 (CTA-002).\n4. Un comercio inactivo no puede generar ni recibir cobros (RQ01).',
         inc=I_TD, ext='ECUD29; ECUD30; ECUD36.', actor='Administrador')
    caso(G3, 'ECUD17', 'Generar cobro QR',
         'Generar un cobro QR dinámico con importe, concepto y vigencia para un comercio activo y su imagen PNG (RF-17).',
         'Que el comercio muestre al cliente un QR de un solo uso con el importe exacto que debe pagar.',
         'El cliente dueño del comercio o el administrador tiene una sesión válida.\nEl comercio está ACTIVO (ECUD16).',
         'Éxito: cobro PENDIENTE guardado en solicitudes_qr con su tokenQR y fecha de expiración, e imagen QR generada.\nFallo: no se crea el cobro.',
         [('Elige Cobrar con QR, selecciona su comercio y escribe importe, concepto y minutos de vigencia (1 a 60, por defecto 15).', inv('RF-17', 'idEstablecimiento, importe, concepto y minutosVigencia', 0)),
          ('', VAL + ' El usuario debe ser el dueño del comercio o ADMINISTRADOR.'), ('', DAT + ' El importe debe ser mayor que cero (RQ03).'),
          ('', 'Verifica que el comercio esté ACTIVO (RQ01) y toma la moneda de su cuenta receptora.'),
          ('', 'Genera un tokenQR de 32 bytes aleatorios en Base64Url, calcula la fecha de expiración y guarda el cobro PENDIENTE.'),
          ('', 'Arma el contenido https://<host-web>/PagosQR/Resolver/<tokenQR>, que no lleva datos sensibles.'),
          ('Pide la imagen del cobro.', inv('RF-17', 'el tokenQR', 1)),
          ('', 'Genera con QRCoder la imagen PNG de 300 × 300 con el contenido del cobro.'),
          ('Muestra el QR al cliente que va a pagar.', 'Devuelve OK-000 con el cobro y la imagen en base64; la web, el escritorio y el móvil la muestran con el importe y el tiempo restante, y la consola la guarda como .png.')],
         '1. Comercio inactivo: ECUD33 (QR-003).\n2. Importe cero, negativo o con más de dos decimales: ECUD25 (MOV-001).\n3. El usuario no es dueño del comercio ni administrador: ECUD29 (AUTH-005).\n4. Se pide la imagen de un cobro inexistente: ECUD33 (QR-001).',
         inc=I_TD, ext='ECUD29; ECUD33 Gestionar cobro QR inválido; ECUD36.', actor=DUENO)
    caso(G3, 'ECUD18', 'Consultar cobro QR',
         'Resolver el contenido leído de un QR y mostrar el comercio, el importe, el vencimiento y el estado del cobro (RF-18).',
         'Que el cliente confirme a quién va a pagar y cuánto antes de autorizar el pago.',
         'El cliente tiene una sesión válida.\nEl comercio le muestra un cobro QR (ECUD17).',
         'Se muestra el cobro y las cuentas propias activas para pagar; la base no se modifica.',
         [('Elige Pagar con QR y lee el código (cámara con html5-qrcode en la web, ZXing.Net.Maui en el móvil, imagen con ZXing.Net en el escritorio o texto pegado en la consola).', 'El cliente obtiene el contenido del QR: la URL completa o solo el token.'),
          ('', inv('RF-18', 'el contenido leído')),
          ('', VAL + ' El rol debe ser CLIENTE (RQ04).'),
          ('', 'Extrae el tokenQR y verifica que la URL sea de EurekaBank.'),
          ('', 'Busca el cobro (RQ02), verifica que el comercio esté ACTIVO (RQ01) y calcula el estado: EXPIRADO si la hora de la base pasó la fecha de expiración (RQ12).'),
          ('Revisa el comercio, el importe y el vencimiento.', 'Devuelve OK-000 con comercio, importe, moneda, concepto, vencimiento y estado; el cliente muestra sus cuentas activas de esa moneda y genera la claveIdempotencia de este intento.')],
         '1. El contenido no es una URL de EurekaBank o el cobro no existe: ECUD33 (QR-001).\n2. El cobro venció: ECUD33 (QR-002).\n3. El comercio no está activo: ECUD33 (QR-003).\n4. El cobro ya fue pagado o cancelado: se muestra con su estado y no se permite pagar.\n5. Si el celular abre la URL del QR con su cámara, la web pide iniciar sesión y continúa en este caso.',
         inc=I_TD, ext='ECUD29; ECUD33 Gestionar cobro QR inválido.', actor='Cliente')
    caso(G3, 'ECUD19', 'Pagar cobro QR',
         'Pagar un cobro pendiente debitando la cuenta del cliente y acreditando la del comercio en una sola transacción ACID, con el importe del servidor, un solo uso e idempotencia (RF-19).',
         'Que el cobro se pague una sola vez, por el importe exacto, y que el cliente obtenga su comprobante.',
         'ECUD18 completado: el cobro está PENDIENTE y vigente y el cliente tiene la claveIdempotencia del intento.',
         'Éxito: débito 011, crédito 012, saldos y contadores actualizados, cobro PAGADO y pago registrado en pagos_qr.\nFallo: rollback; no cambia ninguna cuenta ni el cobro.',
         [('Elige la cuenta de origen y confirma el pago.', inv('RF-19', 'tokenQR, cuenta de origen y claveIdempotencia; no envía importe')),
          ('', VAL + ' El rol debe ser CLIENTE (RQ04).'), ('', DAT + ' Valida el formato GUID de la clave.'),
          ('', 'Inicia una transacción de EF Core Serializable y busca un pago con la misma claveIdempotencia; si existe, devuelve ese comprobante sin cobrar otra vez (RN-17).'),
          ('', 'Bloquea el cobro y verifica que exista (RQ02), esté PENDIENTE (RQ08), no haya vencido (RQ12) y que el comercio esté ACTIVO (RQ01).'),
          ('', 'Verifica que la cuenta de origen sea del cliente (RQ05) y distinta de la del comercio.'),
          ('', 'Ejecuta ECUD26 con las dos cuentas bloqueadas en orden de código: verifica que estén activas (RQ06), misma moneda y saldo suficiente para el importe guardado en el cobro (RQ03, RQ07); registra 011 en el origen y 012 en el comercio con el empleado 9999 (RQ09).'),
          ('', 'Marca el cobro PAGADO, inserta el pago con referencia GUID única (RQ10) y confirma la transacción.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el comprobante; la web redirige después del POST (PRG) para que F5 no repita el pago.')],
         '1. Doble clic, F5 o reintento por red: el segundo envío trae la misma clave y recibe el mismo comprobante.\n2. El cobro ya fue pagado o cancelado: ECUD33 (QR-004); pagos_qr.id_solicitud es único (RQ08).\n3. El cobro venció entre la consulta y el pago: ECUD33 (QR-002).\n4. Saldo insuficiente: ECUD31 (RQ07).\n5. Cuenta ajena o inactiva: ECUD30 (RQ05, RQ06).\n6. Monedas distintas o cuenta del propio comercio: ECUD32.\n7. Error después del débito: ECUD36 y rollback completo (RQ09). Los pagos confirmados nunca se borran (RQ11).',
         inc=I_TDM, ext='ECUD29; ECUD30; ECUD31; ECUD32; ECUD33; ECUD36.', actor='Cliente')
    caso(G3, 'ECUD20', 'Cancelar cobro QR',
         'Cancelar un cobro pendiente para que ya no pueda pagarse (RF-20).',
         'Que el comercio anule un cobro mal hecho o que el cliente ya no pagará.',
         'El cliente dueño del comercio o el administrador tiene una sesión válida.\nEl cobro existe (ECUD17).',
         'Éxito: el cobro pasa a CANCELADO; el registro no se borra.\nFallo: el cobro no cambia.',
         [('En sus cobros elige uno PENDIENTE y pulsa Cancelar.', inv('RF-20', 'el tokenQR')),
          ('', VAL + ' El usuario debe ser el dueño del comercio o ADMINISTRADOR.'),
          ('', 'Busca el cobro y verifica que esté PENDIENTE.'),
          ('', 'Cambia el estado a CANCELADO con un UPDATE; no elimina el registro (RQ11).'),
          ('Ve el resultado.', 'Devuelve OK-000 con el cobro y su nuevo estado; la imagen QR deja de servir para pagar.')],
         '1. Cobro inexistente: ECUD33 (QR-001).\n2. Cobro ya pagado o cancelado: ECUD33 (QR-004).\n3. Cobro de un comercio ajeno: ECUD29 (AUTH-005).',
         inc=I_T, ext='ECUD29; ECUD33 Gestionar cobro QR inválido.', actor=DUENO)
    caso(G3, 'ECUD21', 'Consultar comprobante de pago',
         'Mostrar el comprobante de un pago solo al pagador, al dueño del comercio o al administrador (RF-21).',
         'Que el comprobante pueda verse o imprimirse de nuevo, consultado siempre desde la base.',
         'El usuario tiene una sesión válida.',
         'Se muestra el comprobante; la base no se modifica.',
         [('Elige un pago de su historial o de sus cobros.', inv('RF-21', 'la referencia del pago')),
          ('', VAL),
          ('', 'Busca el pago con su cobro y su comercio y verifica que el usuario sea el pagador, el dueño del comercio o un administrador (RN-18).'),
          ('Revisa o imprime el comprobante.', 'Devuelve OK-000 con referencia, fecha, comercio, concepto, cuenta de origen enmascarada (****0002), importe, moneda, estado y movimientos.')],
         '1. Pago inexistente o ajeno: se responde como inexistente, ECUD30 (CTA-001).\n2. Referencia mal formada: ECUD25 (DATA-001).',
         inc=I_T, ext='ECUD29; ECUD30.', actor='Cliente / Administrador')
    caso(G3, 'ECUD22', 'Consultar historial de pagos',
         'Listar los pagos QR del cliente del más reciente al más antiguo (RF-22).',
         'Que el cliente revise sus pagos.',
         'El cliente tiene una sesión válida.',
         'Se muestra la lista de pagos; la base no se modifica.',
         [('Elige Historial de pagos.', inv('RF-22', 'ningún dato adicional')),
          ('', VAL + ' El rol debe ser CLIENTE.'),
          ('', 'Obtiene los pagos del cliente con su comercio, ordenados por fecha descendente.'),
          ('Revisa la lista y abre un comprobante si lo desea (ECUD21).', 'Devuelve OK-000 con referencia, fecha, comercio, importe, moneda y estado.')],
         '1. Sin pagos: OK-000 con lista vacía y un estado vacío en la pantalla.\n2. El usuario es empleado: ECUD29.',
         inc=I_T, ext='ECUD29; ECUD36.', actor='Cliente')
    caso(G3, 'ECUD23', 'Consultar cobros del comercio',
         'Listar los cobros y pagos de los comercios: el cliente dueño ve los suyos y el administrador ve todos o los de un comercio (RF-23).',
         'Que el comercio y el banco controlen lo cobrado.',
         'El cliente dueño del comercio o el administrador tiene una sesión válida.',
         'Se muestran los cobros, los pagos y el total; la base no se modifica.',
         [('Elige Cobros del comercio (opcionalmente uno de sus comercios).', inv('RF-23', 'idEstablecimiento opcional')),
          ('', VAL),
          ('', 'Si es cliente, toma los comercios de los que es dueño; si es administrador, todos o el indicado.'),
          ('', 'Obtiene los cobros con su estado (calculando EXPIRADO) y los pagos COMPLETADOS, y suma el total cobrado.'),
          ('Revisa los cobros.', 'Devuelve OK-000 con cantidad, total, cobros y pagos con la cuenta de origen enmascarada; puede abrir un comprobante (ECUD21) o cancelar un cobro pendiente (ECUD20).')],
         '1. Un cliente sin comercio: ECUD29 (AUTH-005).\n2. El cliente pide un comercio que no es suyo: ECUD29 (AUTH-005).\n3. Falla de la base: ECUD36.',
         inc=I_T, ext='ECUD29; ECUD36.', actor=DUENO)

    # ---- 4. Incluidos ------------------------------------------------------------------------
    G4 = 'incluidos'
    caso(G4, 'ECUD24', 'Validar token y rol de sesión',
         'Comprobar, antes de una operación protegida, que el token existe, está vigente y que su rol permite la operación (RN-06, RN-08).',
         'Impedir que una petición sin sesión válida o con un rol no autorizado consulte o mueva dinero.',
         'Una operación protegida recibió una petición.',
         'Token válido y rol permitido: la operación continúa con la sesión disponible.\nEn otro caso, la operación no se ejecuta.',
         [('Envía una operación protegida con el token en %s.' % TOKEN, ('Un IDispatchMessageInspector de CoreWCF lee el elemento <token> de la cabecera SOAP.' if soap else 'El middleware de autenticación lee la cabecera Authorization: Bearer.')),
          ('', 'El servicio de seguridad del núcleo busca el token entre las sesiones activas y verifica que no hayan pasado 30 minutos desde su último uso; renueva el último acceso.'),
          ('', 'Compara el rol de la sesión (ADMINISTRADOR, CAJERO o CLIENTE) con los roles permitidos para la operación y, en las de comercio, que el cliente sea el dueño.'),
          ('Recibe el resultado de la operación.', 'Deja la sesión (empleado, rol y sucursal, o cliente) disponible para el servicio y permite que la operación continúe.')],
         '1. Token ausente, inexistente o vencido: ECUD29 (AUTH-003).\n2. Rol no permitido o comercio ajeno: ECUD29 (AUTH-005).\n3. En la web MVC, además, [Authorize(Roles = "...")] redirige al inicio de sesión antes de llamar al servidor.',
         ext='ECUD29 Gestionar sesión inválida o rol no autorizado.', actor=TODOS)
    caso(G4, 'ECUD25', 'Validar datos de la operación',
         'Validar en el servidor el formato de los datos de entrada antes de tocar la base o las APIs (RN-01, RN-11, RN-13, RN-21).',
         'Que ninguna operación se procese con datos incompletos o mal formados.',
         'ECUD24 completado.',
         'Datos válidos: la operación continúa.\nDatos inválidos: se responde con el código de error sin consultar la base.',
         [('Envía los datos de la operación.', 'Verifica que los campos obligatorios no estén vacíos.'),
          ('', 'Cuentas: 8 dígitos. Importes: decimal mayor que cero con máximo dos decimales. Monedas: códigos ISO 4217 admitidos. Coordenadas: dentro de rango. Vigencia del cobro: 1 a 60 minutos. claveIdempotencia: GUID. Cliente: cédula de 10 dígitos, correo y teléfono válidos.'),
          ('Recibe el resultado.', 'Si todo es válido, la operación continúa.')],
         '1. Campos vacíos o con formato inválido: DATA-001.\n2. Importe inválido: MOV-001.\n3. Moneda no admitida: CNV-001.\n4. Datos del cliente inválidos: CLI-001 (ECUD34).\nEn todos los casos se responde con %s.' % ('un FaultException<ErrorServicio>' if soap else 'una respuesta JSON con HTTP 400'),
         actor=TODOS)
    caso(G4, 'ECUD26', 'Registrar movimiento transaccional',
         'Aplicar una operación monetaria (depósito, retiro, transferencia o pago QR) de forma atómica (RN-07).',
         'Que nunca quede un saldo sin su movimiento ni un movimiento sin su saldo.',
         'ECUD24 y ECUD25 completados.',
         'Éxito: saldos, contadores, movimientos (y el cobro y el pago, si aplica) confirmados.\nFallo: rollback completo.',
         [('Confirma la operación.', 'Inicia una transacción con EurekaBankContext.Database.BeginTransaction(IsolationLevel.Serializable).'),
          ('', 'Bloquea las filas de las cuentas con FromSql parametrizado y WITH (UPDLOCK, ROWLOCK), en orden de código para evitar interbloqueos.'),
          ('', 'Verifica con las filas bloqueadas el estado ACTIVO, la moneda y el saldo.'),
          ('', 'Actualiza saldos y contadores y agrega los movimientos (003, 004, 008/009 u 011/012) con el empleado de la sesión o el 9999; llama a SaveChanges.'),
          ('Recibe el comprobante.', 'Confirma la transacción (Commit) y devuelve los nuevos saldos y números de movimiento.')],
         '1. Cualquier regla incumplida o excepción: Rollback y se ejecuta el caso extendido que corresponda (ECUD30, ECUD31, ECUD32, ECUD33 o ECUD36).',
         ext='ECUD30; ECUD31; ECUD32; ECUD33; ECUD36.', actor='Cajero / Cliente')
    caso(G4, 'ECUD27', 'Consultar servicio externo',
         'Obtener desde el servidor los datos de Frankfurter (tasas) u OSRM (rutas y matriz de tiempos) con tiempos límite y caché (RN-12, RN-14, RN-20).',
         'Que el mashup se resuelva en el servidor y una falla externa no afecte a las operaciones bancarias.',
         'Un caso de uso de conversión, rutas o agencia más conveniente necesita datos externos.',
         'Se obtiene la respuesta del servicio o una respuesta degradada con aviso.',
         [('Solicita una conversión, una ruta o la agencia más conveniente.', 'Para tasas, busca en IMemoryCache (30 minutos por par de monedas); si hay un valor vigente, lo usa.'),
          ('', 'Si no, llama al servicio con un HttpClient de IHttpClientFactory (10 s para conectar y 15 s por petición).'),
          ('', 'Valida e interpreta el JSON de respuesta: guarda la tasa en la caché, arma las alternativas de ruta o lee la matriz de duraciones.'),
          ('Recibe los datos combinados con los de la base.', 'Devuelve el resultado al caso de uso que lo pidió.')],
         '1. Frankfurter falla y hay una tasa anterior: se usa con un aviso de su fecha.\n2. OSRM table falla: se usa la distancia en línea recta (Haversine) con aviso.\n3. Sin alternativa posible: ECUD35.',
         ext='ECUD35 Gestionar servicio externo no disponible.', actor='Sistema')

    # ---- 5. Extendidos -----------------------------------------------------------------------
    G5 = 'extendidos'

    def ext_caso(ident, nombre, desc, meta, pre, post, deteccion, codigos, alt, extiende, actor=TODOS):
        caso(G5, ident, nombre, desc, meta, pre, post,
             [('Envía la operación.', deteccion),
              ('', 'Deniega la operación y genera %s.' % codigos),
              ('Lee el mensaje.', 'El cliente muestra el mensaje con su código y conserva los datos escritos.')],
             alt, ext=extiende, actor=actor)

    ext_caso('ECUD28', 'Gestionar credenciales incorrectas',
             'Rechazar un inicio de sesión con credenciales incorrectas, de un usuario no activo o de un cliente bloqueado.',
             'Negar el acceso sin revelar si falló el usuario o la contraseña.',
             'ECUD1 está en curso y la validación de credenciales falló.',
             'No se emite token; para el cliente se suma un intento fallido.',
             'Detecta que el usuario no existe, la clave no coincide, el usuario no está ACTIVO o el cliente tiene 5 fallos seguidos.',
             err('AUTH-001') + ', AUTH-002 o AUTH-004',
             '1. Al quinto fallo seguido el cliente queda bloqueado 5 minutos (AUTH-004).\n2. El mensaje de AUTH-001 no indica cuál de los dos datos es incorrecto.',
             'ECUD1 Iniciar sesión, cuando las credenciales no son válidas.')
    ext_caso('ECUD29', 'Gestionar sesión inválida o rol no autorizado',
             'Rechazar una operación con token ausente, inexistente o vencido, o cuyo rol no la permite.',
             'Que el usuario vuelva a iniciar sesión o use solo las opciones de su rol.',
             'ECUD24 falló.',
             'La operación no se ejecuta; con AUTH-003 el cliente borra la sesión local.',
             'Detecta que el token no es válido, que el rol de la sesión no está permitido o que el cliente no es dueño del comercio.',
             err('AUTH-003') + ' o AUTH-005',
             '1. AUTH-003: el cliente vuelve al inicio de sesión.\n2. AUTH-005: el cliente permanece en el menú; los menús ya ocultan las opciones de otro rol, así que solo ocurre con peticiones manipuladas.',
             'ECUD24 y todas las operaciones protegidas.')
    ext_caso('ECUD30', 'Gestionar cuenta inexistente, ajena o inactiva',
             'Rechazar una operación sobre una cuenta, un cliente o un comprobante que no existe o no es del usuario, o sobre una cuenta no activa.',
             'No revelar datos ajenos ni mover dinero de cuentas no activas (prevención de IDOR).',
             'Una consulta o transacción no encontró el recurso, el recurso es ajeno o la cuenta no está ACTIVA.',
             'No se modifica ninguna cuenta.',
             'Detecta que la cuenta no existe o no pertenece al cliente (ambos CTA-001) o que no está ACTIVA (CTA-002).',
             err('CTA-001') + ' o CTA-002',
             '1. Una cuenta, un cliente o un comprobante ajeno se responde exactamente igual que uno inexistente.',
             'ECUD3 a ECUD7, ECUD15, ECUD16, ECUD19 y ECUD21.')
    ext_caso('ECUD31', 'Gestionar fondos insuficientes',
             'Rechazar un retiro, transferencia o pago que supera el saldo disponible (RQ07).',
             'Que ninguna cuenta quede con saldo negativo.',
             'ECUD26 verificó el saldo con la fila bloqueada y no alcanza.',
             'Se hace rollback; el saldo no cambia.',
             'Detecta que el importe supera el saldo de la cuenta de origen.',
             err('MOV-002'),
             '1. El cliente muestra el saldo disponible; en el pago QR el importe no se puede cambiar, así que el cliente elige otra cuenta.',
             'ECUD6, ECUD7 y ECUD19.')
    ext_caso('ECUD32', 'Gestionar transferencia o pago inválido',
             'Rechazar una transferencia o pago con origen igual al destino o entre monedas distintas.',
             'Impedir movimientos que no tienen sentido o que mezclan monedas.',
             'ECUD7 o ECUD19 detectó una regla incumplida.',
             'Se hace rollback; no cambia ninguna cuenta.',
             'Detecta que la cuenta de origen es igual a la de destino (o a la del comercio) o que sus monedas son distintas.',
             err('MOV-003') + ' o MOV-004',
             '1. Para conocer el equivalente en otra moneda el usuario puede usar ECUD9, que es solo informativo.',
             'ECUD7 Registrar transferencia y ECUD19 Pagar cobro QR.')
    ext_caso('ECUD33', 'Gestionar cobro QR inválido',
             'Rechazar un cobro inexistente, vencido, ya pagado o cancelado, o de un comercio inactivo (RQ01, RQ02, RQ08, RQ12).',
             'Que solo se pague una vez, a tiempo y a comercios activos.',
             'ECUD17, ECUD18, ECUD19 o ECUD20 encontró un problema con el cobro o el comercio.',
             'No se muestra el cobro como pagable ni se procesa el pago o la cancelación.',
             'Detecta que el contenido no es de EurekaBank o el cobro no existe (QR-001), que venció (QR-002), que el comercio no está activo (QR-003) o que ya fue pagado o cancelado (QR-004).',
             err('QR-001') + ', QR-002, QR-003 o QR-004',
             '1. El comercio puede generar un cobro nuevo (ECUD17).\n2. Si el cobro ya fue pagado por el mismo cliente con la misma clave, no es un error: se devuelve el comprobante (ECUD19).',
             'ECUD17, ECUD18, ECUD19 y ECUD20.')
    ext_caso('ECUD34', 'Gestionar datos de cliente inválidos',
             'Rechazar el registro de un cliente con datos inválidos o repetidos.',
             'Que no existan dos clientes con la misma cédula ni dos usuarios con el mismo nombre.',
             'ECUD14 o ECUD25 encontró un dato inválido o repetido.',
             'No se inserta el cliente ni su usuario.',
             'Detecta una cédula, correo o teléfono con formato inválido (CLI-001) o una cédula o usuario que ya existen (CLI-002).',
             err('CLI-001') + ' o CLI-002',
             '1. El formulario conserva los datos y resalta el campo con error para que el administrador lo corrija.',
             'ECUD14 Registrar cliente.', actor='Administrador')
    ext_caso('ECUD35', 'Gestionar servicio externo no disponible',
             'Informar que Frankfurter u OSRM no respondieron, sin afectar al resto del sistema.',
             'Degradar la función de forma controlada y con un mensaje claro.',
             'ECUD27 no obtuvo respuesta y no hay valor anterior ni alternativa utilizable.',
             'La conversión o la ruta no se calcula; las operaciones bancarias y la lista de agencias siguen disponibles.',
             'Detecta el tiempo agotado, el error HTTP o el 429 del servicio externo.',
             err('EXT-001') + ' (tasas) o EXT-002 (rutas)',
             '1. En la conversión de saldos se devuelven los saldos sin convertir con el aviso.\n2. En rutas, el mapa y las agencias siguen visibles.\n3. La agencia más conveniente se recomienda por línea recta, sin error.',
             'ECUD9, ECUD10, ECUD12, ECUD13 y ECUD27.')
    ext_caso('ECUD36', 'Gestionar falla de la base de datos',
             'Responder de forma controlada cuando la RDS no está disponible o una operación falla en la base.',
             'Que el cliente nunca reciba una excepción sin tratar y que no quede ningún cambio a medias.',
             'Una operación no pudo completarse en la base (túnel cerrado, RDS apagada, cadena de conexión incorrecta o SqlException).',
             'Se hace rollback si había una transacción; el error se registra con ILogger en el log del servidor.',
             'Detecta la SqlException o DbUpdateException de Entity Framework Core.',
             err('SYS-001'),
             '1. Si el túnel o la RDS están caídos, el operador de la nube ejecuta ECUD_RC02, ECUD_RC03 y ECUD_RC04 (o ECUD_RC08 en producción).',
             'Todos los casos de uso que consultan o modifican la base.')
    return C


GRUPOS = [
    ('nube', '1. PLATAFORMA DE BASE DE DATOS EN LA NUBE Y DESPLIEGUE', 'Casos de uso del operador de la nube para operar la base eurekabank en AWS RDS SQL Server y publicar la solución en EC2 con IIS (RC-01 a RC-08). Los seis primeros deben cumplirse antes de usar cualquier función del sistema; la publicación se hace para la entrega.'),
    ('anteriores', '2. FUNCIONES ANTERIORES', 'Casos de uso de la primera versión (RF-01 a RF-07), adaptados a los tres roles: administrador, cajero y cliente.'),
    ('nuevas', '3. FUNCIONES NUEVAS: MASHUP Y PAGOS CON QR DINÁMICO', 'Casos de uso de banca en línea, conversión de monedas (Frankfurter), agencias, rutas y agencia más conveniente (OSRM), administración de clientes y comercios y cobros QR dinámicos (RF-08 a RF-23). Los de QR siguen el flujo generar → leer → confirmar → pagar y aplican las reglas RQ01 a RQ12.'),
    ('incluidos', '4. CASOS DE USO INCLUIDOS', 'Comportamiento común que reutilizan los casos de uso principales.'),
    ('extendidos', '5. CASOS DE USO EXTENDIDOS', 'Manejo de errores y situaciones excepcionales.'),
]


# ---------------------------------------------------------------------------------------------
def generar(e):
    doc = docx.Document(str(PLANTILLA))
    body = doc.element.body
    hijos = list(body)
    P, T = qn('w:p'), qn('w:tbl')
    revision = REVISION_NET[e]
    faltan = []

    def idx(cond, desde=0):
        for i in range(desde, len(hijos)):
            if cond(hijos[i]):
                return i
        raise LookupError

    i_titulo = idx(lambda el: el.tag == P and texto(el).strip() == 'ESPECIFICACIÓN DE CASOS DE USO DETALLADA'
                   and el.find('.//' + qn('w:pStyle')) is not None)
    i_intro = i_titulo + 1
    i_fig = idx(lambda el: el.tag == P and texto(el).startswith('Ilustración 1.'), i_titulo)
    i_h = idx(lambda el: el.tag == P and texto(el) == 'ECUD_INICIAR_SESION', i_titulo)
    tbl1 = hijos[idx(lambda el: el.tag == T, i_h)]
    fin = hijos[-1]

    m = {k: _limpiar_ids(copy.deepcopy(v)) for k, v in {
        'h1': hijos[i_h], 'p': hijos[i_h + 1], 'leyenda': hijos[i_h + 2], 'tabla': tbl1}.items()}
    filas = m['tabla'].findall(qn('w:tr'))
    R = {'kv': filas[0], 'kv_id': filas[1], 'kv_texto': filas[2], 'kv_meta': filas[3], 'estado': filas[4], 'autores': filas[5], 'fechas': filas[6], 'pre': filas[7],
         'post': filas[8], 'grafico': filas[9], 'titulo': filas[10], 'flujo': filas[11], 'cab': filas[12],
         'paso': filas[13], 'alt_t': filas[20], 'alt': filas[21], 'inc': filas[22], 'ext': filas[23]}
    for tr in filas:
        m['tabla'].remove(tr)

    soap = e == 'SOAP'
    est = 'SOAP' if soap else 'REST'

    def imagen(p, nombre, ancho, alto, marcador):
        if not poner_imagen(doc, p, revision / (nombre + '.png'), ancho, alto):
            poner_texto(p, '[Insertar diagrama: %s]' % marcador)
            faltan.append(nombre)

    p_imagen = next(copy.deepcopy(el) for el in hijos[i_intro + 1:i_fig] if el.find('.//' + qn('w:drawing')) is not None)
    p_leyenda_fig = _limpiar_ids(copy.deepcopy(hijos[i_fig]))
    poner_texto(hijos[i_intro], 'A continuación, se muestra la Especificación de Casos de Uso Detallada (ECUD) del sistema “EurekaBank” en .NET con %s y base de datos en la nube (AWS RDS SQL Server 2022), publicado en AWS EC2 con IIS. Los casos de uso siguen el orden del ERS: primero la plataforma de base de datos en la nube y el despliegue, luego las funciones anteriores y después las funciones nuevas del Mashup con los cobros QR dinámicos; al final se detallan los casos de uso incluidos y extendidos. Los actores son el Operador de la nube, el Administrador, el Cajero y el Cliente; el dueño de un comercio es un Cliente que cumple esa condición. En el diagrama general, el Administrador, el Cajero y el Cliente especializan al actor abstracto Usuario, que reúne los casos de uso que tienen en común; los cuatro clientes (consola, escritorio, web y móvil) también especializan a Usuario, porque cualquier rol puede operar desde ellos.' % ('servicios web SOAP (CoreWCF)' if soap else 'una API REST (ASP.NET Core Web API)'))
    for el in hijos[i_intro + 1:i_fig]:
        if el.find('.//' + qn('w:drawing')) is not None:
            for hijo in list(el):
                if hijo.tag != qn('w:pPr'):
                    el.remove(hijo)
            nombre = 'CU_General_EurekaBank_%s_DotNet_Nube' % est
            imagen(el, nombre, 16, 20, 'CU general (01_CASOS_USO/%s)' % nombre)
    poner_seq(hijos[i_fig], 1, 'Diagrama general de casos de uso del sistema EurekaBank')

    for el in hijos[i_fig + 1:]:
        if el is not fin:
            body.remove(el)

    n_tabla, n_fig = 0, 1

    def fila(nombre, *valores):
        tr = copy.deepcopy(R[nombre])
        tcs = tr.findall(qn('w:tc'))
        celdas = tcs[1:] if nombre in ('kv', 'autores', 'pre', 'post') else tcs
        if nombre in ('estado', 'fechas'):
            celdas = [tcs[1], tcs[3]]
        for tc, v in zip(celdas, valores):
            poner_celda(tc, v)
        return tr

    def kv(etiqueta, valor, muestra='kv_texto'):
        tr = copy.deepcopy(R[muestra])
        tcs = tr.findall(qn('w:tc'))
        poner_celda(tcs[0], etiqueta)
        poner_celda(tcs[1], valor)
        return tr

    def agregar(el):
        fin.addprevious(el)

    todos = casos(e)
    for g, titulo, intro in GRUPOS:
        agregar(poner_texto(copy.deepcopy(m['h1']), titulo))
        agregar(poner_texto(copy.deepcopy(m['p']), intro))
        if g == 'nube':                       # diagrama general de la plataforma, antes de sus casos
            n_fig += 1
            nombre = 'CU_General_Plataforma_Nube_%s_DotNet' % est
            img = copy.deepcopy(p_imagen)
            imagen(img, nombre, 16, 20, '01_CASOS_USO/%s' % nombre)
            agregar(img)
            agregar(poner_seq(copy.deepcopy(p_leyenda_fig), n_fig, 'Diagrama general de casos de uso de la plataforma en la nube'))
        for c in [x for x in todos if x['grupo'] == g]:
            n_tabla += 1
            n_fig += 1
            agregar(poner_texto(copy.deepcopy(m['h1']), 'ECUD_' + clave(c['nombre'])))
            agregar(poner_texto(copy.deepcopy(m['p']), 'A continuación, se muestra ECUD_%s.' % clave(c['nombre'])))
            agregar(poner_seq(copy.deepcopy(m['leyenda']), n_tabla, 'ECUD ' + c['nombre']))
            t = copy.deepcopy(m['tabla'])
            t.append(kv('Nombre Caso de Uso:', c['nombre'], 'kv'))
            t.append(kv('Identificador:', c['id'], 'kv_id'))
            t.append(kv('Descripción:', c['desc']))
            t.append(kv('Meta:', c['meta'], 'kv_meta'))
            t.append(fila('estado', 'Activo', '2.0'))
            t.append(kv('Actor principal:', c['actor'], 'kv_meta'))
            t.append(fila('autores', AUTORES))
            t.append(fila('fechas', FECHA, FECHA))
            t.append(fila('pre', c['pre']))
            t.append(fila('post', c['post']))
            gr = copy.deepcopy(R['grafico'])
            celda = gr.findall(qn('w:tc'))[1]
            ps = celda.findall(qn('w:p'))
            for hijo in list(ps[0]):
                if hijo.tag != qn('w:pPr'):
                    ps[0].remove(hijo)
            nombre = diagrama(c['id'], c['nombre'])
            imagen(ps[0], nombre, 11, 18, '01_CASOS_USO/%s' % nombre)
            poner_seq(ps[-1], n_fig, 'Caso de uso ' + c['nombre'])
            t.append(gr)
            t.append(copy.deepcopy(R['titulo']))
            t.append(fila('flujo', c['nombre']))
            t.append(fila('cab', 'Actor' if c['actor'] != 'Sistema' else 'Caso de uso que lo invoca', 'Sistema'))
            n = 1
            for a, s in c['pasos']:
                ta = ts = ''
                if a:
                    ta = '%d. %s' % (n, a)
                    n += 1
                if s:
                    ts = '%d. %s' % (n, s)
                    n += 1
                t.append(fila('paso', ta, ts))
            t.append(copy.deepcopy(R['alt_t']))
            t.append(fila('alt', c['alt']))
            t.append(fila('inc', 'Casos de uso incluidos: ' + c['inc']))
            t.append(fila('ext', 'Casos de uso extendidos: ' + c['ext']))
            agregar(t)
            agregar(poner_texto(copy.deepcopy(m['p']), ''))

    tec = 'SOAP' if soap else 'RESTFUL'
    reemplazar_en_parrafos(body, [('CON SOAP Y BDD LOCAL EN .NET', 'CON %s Y BDD EN LA NUBE EN .NET' % tec), ('01/11/2026', FECHA)])
    destino = DESTINO[e]
    destino.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(destino))
    print('Generado:', destino, '| ECUD:', n_tabla, '| figuras:', n_fig)
    if faltan:
        print('  Diagramas pendientes (%d) en %s, p. ej.: %s' % (len(faltan), revision, ', '.join(faltan[:3])))


if __name__ == '__main__':
    for est in [a.upper() for a in sys.argv[1:]] or ['SOAP', 'REST']:
        generar(est)
