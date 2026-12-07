"""Genera el ECUD de EurekaBank v2 (BDD en la nube) para TG.2.1 (SOAP) y TG.2.3 (REST).

Uso:  python -X utf8 ecud_tg2.py            (genera los dos)
      python -X utf8 ecud_tg2.py SOAP|REST

Plantilla de formato: el ECUD de TG.1.1. Orden acordado:
  1) plataforma de BDD en la nube (ECUD_RC01..RC07), 2) funciones anteriores (ECUD1..7),
  3) funciones nuevas con APIs y mashup (ECUD8..19), 4) incluidos (ECUD20..23), 5) extendidos (ECUD24..31).
Los códigos de RF, errores y operaciones salen del ERS (ers_tg2.py).
"""
import copy
import sys
import unicodedata
from pathlib import Path

import docx
from docx.oxml.ns import qn

sys.path.insert(0, str(Path(__file__).parent))
from docclon import (_limpiar_ids, poner_celda, poner_imagen, poner_seq, poner_texto,  # noqa: E402
                     reemplazar_en_parrafos, texto)
from docclon import REVISION  # noqa: E402
from ers_tg2 import CODIGOS, OPERACIONES  # noqa: E402

REPO = Path(__file__).resolve().parents[3]
PLANTILLA = REPO / 'PARCIAL1/TG.1.1. PAO202651_EUREKA_BDDLOCAL_SOAP_JAVA_NRC36884_GR03/01. UML/02 ECUD/ECUD_EUREKA_SOAP_JAVA_BDDLOCAL_GR03.docx'
DESTINO = {
    'SOAP': REPO / 'PARCIAL2/TG.2.1. PAO202651_EUREKA_BDDNUBE_SOAP_JAVA_NRC36884_GR03/01. UML/02 ECUD/ECUD_EUREKA_SOAP_JAVA_BDDNUBE_GR03.docx',
    'REST': REPO / 'PARCIAL2/TG.2.3. PAO202651_EUREKA_BDDNUBE_RESTFUL_JAVA_NRC36884_GR03/01. UML/02 ECUD/ECUD_EUREKA_RESTFUL_JAVA_BDDNUBE_GR03.docx',
}
FECHA = '06/12/2026'
AUTORES = 'Mateo Criollo, Carlos Hernández, Antonio Revilla'


def sin_tildes(s):
    return ''.join(c for c in unicodedata.normalize('NFD', s) if unicodedata.category(c) != 'Mn')


def clave(nombre):
    """'Iniciar sesión en AWS' -> 'INICIAR_SESION_EN_AWS'."""
    return '_'.join(sin_tildes(nombre).upper().replace(',', '').split())


def diagrama(ident, nombre):
    pref = ident.replace('ECUD_', '').replace('ECUD', '')
    pref = pref if pref.startswith('RC') else pref.zfill(2)
    return 'CU_%s_%s' % (pref, '_'.join(w.capitalize() for w in sin_tildes(nombre).replace(',', '').split()))


# ---------------------------------------------------------------------------------------------
def casos(e):
    soap = e == 'SOAP'

    def op(rf, i=0):
        o = [x for x in OPERACIONES if x[0] == rf][i]
        return '%s.%s' % (o[1], o[2]) if soap else '%s /api%s' % (o[4], o[5])

    def inv(rf, datos, i=0):
        if soap:
            return 'El controlador del cliente invoca %s con %s y el token en la cabecera SOAP.' % (op(rf, i), datos)
        return 'El controlador del cliente envía %s con %s y el token en Authorization: Bearer.' % (op(rf, i), datos)

    def err(cod):
        if soap:
            return 'un SOAP Fault con %s' % cod
        http = [x[2] for x in CODIGOS if x[0] == cod]
        return 'una respuesta JSON con %s (HTTP %s)' % (cod, http[0] if http else '400')

    TOKEN = 'la cabecera SOAP' if soap else 'la cabecera Authorization'
    VAL = 'Ejecuta ECUD20 Validar token y rol de sesión.'
    DAT = 'Ejecuta ECUD21 Validar datos de la operación.'
    INC_TD = 'ECUD20 Validar token y rol de sesión; ECUD21 Validar datos de la operación.'

    C = []  # cada caso: dict

    def caso(grupo, ident, nombre, desc, meta, pre, post, pasos, alt, inc='N/A', ext='N/A', actor='Actor'):
        C.append(dict(grupo=grupo, id=ident, nombre=nombre, desc=desc, meta=meta, pre=pre, post=post,
                      pasos=pasos, alt=alt, inc=inc, ext=ext, actor=actor))

    # ---- 1. Plataforma en la nube ------------------------------------------------------------
    G1 = 'nube'
    caso(G1, 'ECUD_RC01', 'Iniciar sesión en AWS',
         'Autenticar al administrador de la plataforma en la cuenta AWS del grupo para poder operar la infraestructura de la base de datos (RC-01).',
         'Que la AWS CLI del equipo quede con credenciales temporales válidas en la región us-east-2.',
         'El administrador fue invitado al proyecto AWS del grupo.\nEl equipo tiene AWS CLI v2, el Session Manager plugin y el repositorio con PARCIAL2/BDD_NUBE_AWS.',
         'Éxito: la CLI queda autenticada y los demás comandos de aws-bdd.ps1 funcionan.\nFallo: la CLI no tiene credenciales y los comandos se rechazan.',
         [('Abre PowerShell en PARCIAL2/BDD_NUBE_AWS y ejecuta .\\aws-bdd.ps1 login.', 'Ejecuta aws login y abre el navegador con la página de inicio de sesión de AWS.'),
          ('Inicia sesión con su cuenta del proyecto y autoriza el acceso de la CLI.', 'AWS emite credenciales temporales y la CLI las guarda para la región us-east-2.'),
          ('Revisa el mensaje del script.', 'Muestra la identidad autenticada y queda listo para los demás comandos.')],
         '1. El navegador no se abre o se cancela la autorización: la CLI queda sin credenciales; se ejecuta ECUD_RC07.\n2. Las credenciales temporales vencen durante la jornada: se vuelve a ejecutar este caso de uso.',
         ext='ECUD_RC07 Gestionar falla de la infraestructura en la nube.', actor='Administrador de la plataforma')
    caso(G1, 'ECUD_RC02', 'Consultar estado de la infraestructura',
         'Informar si la EC2 puente y la instancia RDS de MySQL están encendidas, apagadas o en transición (RC-02).',
         'Que el administrador sepa si debe encender la infraestructura o si otro integrante ya la está usando.',
         'ECUD_RC01 completado (CLI autenticada).',
         'Se muestra el estado de grupo03-puente-bdd y de grupo03-mysql; no se modifica ningún recurso.',
         [('Ejecuta .\\aws-bdd.ps1 estado.', 'Consulta a EC2 el estado de la instancia grupo03-puente-bdd.'),
          ('', 'Consulta a RDS el estado de la instancia grupo03-mysql.'),
          ('Lee el resultado.', 'Muestra cada recurso con su estado (running/available en verde, stopped en gris, starting/stopping en amarillo).')],
         '1. Credenciales vencidas o región incorrecta: se ejecuta ECUD_RC07.\n2. Un recurso está en transición: el administrador espera y vuelve a consultar.',
         ext='ECUD_RC07 Gestionar falla de la infraestructura en la nube.', actor='Administrador de la plataforma')
    caso(G1, 'ECUD_RC03', 'Encender y apagar la base de datos',
         'Encender bajo demanda la RDS y la EC2 puente y apagarlas al terminar; como respaldo, EventBridge Scheduler las apaga cada noche (RC-03).',
         'Que la base esté disponible solo mientras se usa, sin consumir créditos de más.',
         'ECUD_RC01 completado.\nSe avisó en el grupo qué base se va a usar.',
         'Encender: EC2 en running y RDS en available.\nApagar: RDS en stopped y EC2 en stopped si no queda otra base encendida.',
         [('Ejecuta .\\aws-bdd.ps1 encender mysql.', 'Inicia la EC2 grupo03-puente-bdd y la RDS grupo03-mysql si están detenidas.'),
          ('', 'Espera a que la EC2 esté running y la RDS available (5 a 15 minutos) mostrando el avance.'),
          ('Trabaja con la base (ECUD_RC04 y siguientes).', ''),
          ('Al terminar, ejecuta .\\aws-bdd.ps1 apagar mysql.', 'Detiene la RDS y, si no queda otra base encendida, también la EC2.'),
          ('', 'A las 23:00 (RDS) y 23:05 (EC2), hora de Ecuador, las tareas del grupo grupo03-apagado-nocturno detienen lo que haya quedado encendido.')],
         '1. La RDS ya está encendida por otro integrante: el script lo informa y no hace nada más.\n2. Una RDS detenida 7 días se enciende sola por mantenimiento: el apagado nocturno la vuelve a detener.\n3. Falla al iniciar un recurso: se ejecuta ECUD_RC07.',
         ext='ECUD_RC07 Gestionar falla de la infraestructura en la nube.', actor='Administrador de la plataforma')
    caso(G1, 'ECUD_RC04', 'Abrir el túnel SSM',
         'Publicar la RDS privada en 127.0.0.1:3307 mediante un túnel cifrado de AWS Systems Manager a través de la EC2 puente (RC-04).',
         'Que el servidor y DBeaver lleguen a la base sin exponerla a internet.',
         'ECUD_RC03 completado (EC2 running y RDS available).\nEl puerto 3307 está libre en el equipo.',
         'Éxito: el túnel queda escuchando en 127.0.0.1:3307 mientras la ventana siga abierta.\nFallo: no hay conexión con la base.',
         [('Abre otra ventana de PowerShell y ejecuta .\\aws-bdd.ps1 tunel mysql.', 'Inicia una sesión de Session Manager hacia la EC2 con reenvío de puerto al endpoint privado de la RDS (3306).'),
          ('', 'Publica la conexión en 127.0.0.1:3307; el tráfico viaja cifrado y la EC2 no abre puertos de entrada.'),
          ('Deja la ventana abierta mientras trabaja.', 'Muestra “Waiting for connections…” y atiende las conexiones entrantes.')],
         '1. La EC2 o la RDS no están encendidas: se ejecuta ECUD_RC07 y luego ECUD_RC03.\n2. El puerto 3307 está ocupado: el script lo informa.\n3. Se cierra la ventana o se corta la red: el servidor responde SYS-001 (ECUD31) hasta reabrir el túnel.',
         ext='ECUD_RC07 Gestionar falla de la infraestructura en la nube.', actor='Administrador de la plataforma')
    caso(G1, 'ECUD_RC05', 'Cargar y verificar la base de datos',
         'Crear y cargar la base eurekabank con los scripts del proyecto y verificar que quedó consistente (RC-05).',
         'Que la base en la nube tenga las 15 tablas, los datos de prueba y el cuadre de saldos correcto.',
         'ECUD_RC04 completado.\nDBeaver tiene la conexión AWS MySQL (127.0.0.1:3307, usuario admin).\nSe avisó al grupo si se va a ejecutar el script 01.',
         'La base eurekabank queda cargada y el usuario eureka creado con SELECT, INSERT y UPDATE.',
         [('Abre la conexión AWS MySQL en DBeaver.', 'Se conecta a la RDS por el túnel y comprueba @@hostname, versión 8.4 y zona America/Bogota.'),
          ('Ejecuta, en orden, 01_crea_bd, 02_carga_datos y 03_usuario_app (con la clave acordada).', 'Crea la base y las 10 tablas del esquema base, carga los datos semilla y crea el usuario eureka.'),
          ('Ejecuta 05_usuarios_cliente, 06_pagos_qr y 07_agencias.', 'Crea usuario_cliente, establecimientos, codigos_qr, pagos y agencias y carga sus datos de prueba (scripts idempotentes).'),
          ('Ejecuta 04_consultas.', 'Muestra los conteos por tabla y el cuadre de cada cuenta (ok_saldo = 1 y ok_contador = 1).')],
         '1. La base ya está cargada (estado actual desde el 30/11/2026): solo se ejecuta 04_consultas.\n2. Un script falla: se corrige y se vuelve a ejecutar desde ese script; 05 a 07 pueden repetirse sin efectos.\n3. El cuadre no da 1: se reinicia con 01, 02, 03 y 05 a 07, avisando al grupo.',
         ext='ECUD_RC07 Gestionar falla de la infraestructura en la nube.', actor='Administrador de la plataforma')
    caso(G1, 'ECUD_RC06', 'Configurar la conexión del servidor',
         'Configurar el servidor para que se conecte a la RDS por el túnel con el usuario de la aplicación y comprobar la conexión (RC-06).',
         'Que el servidor quede listo para atender a los cuatro clientes con la base en la nube.',
         'ECUD_RC04 y ECUD_RC05 completados.\nEl servidor está compilado.',
         'Éxito: la prueba de conexión pasa y el servidor puede desplegarse.\nFallo: el servidor no arranca su pool y responde SYS-001.',
         [('Copia db.properties.example como db.properties y escribe la clave del usuario eureka.', 'Toma db.url = jdbc:mysql://127.0.0.1:3307/eurekabank, db.usuario = eureka y db.clave del archivo (que no se sube al repositorio).'),
          ('Ejecuta la prueba PruebaConexion.', 'Crea el pool HikariCP, abre una conexión y consulta versión, base y hora.'),
          ('Revisa el resultado.', 'Muestra MySQL 8.4, la base eurekabank y la hora de Ecuador; el servidor queda listo para desplegarse en Payara.')],
         '1. Clave incorrecta o túnel cerrado: la prueba muestra el error de conexión; se revisa db.properties o se ejecuta ECUD_RC04.\n2. Se quiere desarrollar sin AWS: db.url apunta a 127.0.0.1:3306 (MySQL local).',
         ext='ECUD_RC07 Gestionar falla de la infraestructura en la nube; ECUD31 Gestionar falla de la base de datos.', actor='Administrador de la plataforma')
    caso(G1, 'ECUD_RC07', 'Gestionar falla de la infraestructura en la nube',
         'Atender los errores al operar AWS: credenciales vencidas, región incorrecta, recursos detenidos o en transición y túnel que no abre.',
         'Que el administrador identifique la causa y recupere el acceso a la base sin crear ni borrar recursos.',
         'Uno de los casos ECUD_RC01 a ECUD_RC06 falló.',
         'Se informa la causa y la acción a seguir; ningún recurso de AWS se modifica por este caso.',
         [('Ejecuta un comando de aws-bdd.ps1.', 'Detecta el error devuelto por AWS (credenciales, región, estado del recurso o Session Manager).'),
          ('', 'Muestra un mensaje claro con la causa y el comando que la resuelve (login, encender o esperar).'),
          ('Aplica la acción indicada.', 'Al repetir el comando, continúa el caso de uso original.')],
         '1. Credenciales vencidas: ejecutar ECUD_RC01.\n2. Recurso detenido: ejecutar ECUD_RC03.\n3. Recurso en transición: esperar y consultar con ECUD_RC02.\n4. Error persistente: consultar la sección de problemas comunes de BDD_NUBE_AWS/GUIA.md.',
         ext='ECUD_RC01 a ECUD_RC06, cuando una operación sobre AWS falla.', actor='Administrador de la plataforma')

    # ---- 2. Funciones anteriores -------------------------------------------------------------
    G2 = 'anteriores'
    if soap:
        login_paso = 'El controlador del cliente invoca %s con tipo, usuario, clave y nombre del equipo.' % op('RF-01')
    else:
        login_paso = 'El controlador del cliente envía %s con tipo, usuario, clave y equipo en JSON.' % op('RF-01')
    caso(G2, 'ECUD1', 'Iniciar sesión',
         'Validar las credenciales del cajero o del cliente según el tipo de usuario y emitir un token con el rol que autorice las demás operaciones (RF-01).',
         'Que el usuario obtenga un token válido y vea el menú que corresponde a su rol.',
         'El servidor está desplegado y conectado a la RDS (ECUD_RC06).\nEl usuario está registrado en la tabla usuario (cajero) o usuario_cliente (cliente).',
         'Éxito: se emite un token de 30 minutos con el rol; para el cajero se registra el ingreso en logsession y para el cliente se actualiza ultimo_acceso.\nFallo: no se emite token y el cliente recibe %s.' % err('AUTH-001'),
         [('Abre el cliente (consola, escritorio, web o móvil).', 'Muestra el inicio de sesión con el selector Cajero / Cliente y los campos usuario y contraseña.'),
          ('Elige el tipo de usuario, escribe sus credenciales y confirma.', login_paso),
          ('', 'Verifica que tipo, usuario y clave no estén vacíos y que el tipo sea CAJERO o CLIENTE.'),
          ('', 'Cajero: busca en usuario con el hash SHA-256 de la clave y verifica el estado ACTIVO y la sucursal asignada. Cliente: busca en usuario_cliente, verifica la clave BCrypt, el estado y que no esté bloqueado.'),
          ('', 'Registra el acceso (logsession o ultimo_acceso), reinicia el contador de fallos y genera el token con el rol.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con token, expiración, rol y datos del usuario; el cliente guarda el token y muestra el menú del rol.')],
         '1. Datos vacíos o tipo inválido: DATA-001 sin consultar la base.\n2. Credenciales incorrectas, usuario no activo o cliente bloqueado: se ejecuta ECUD24.\n3. Base de datos no disponible: se ejecuta ECUD31.',
         ext='ECUD24 Gestionar credenciales incorrectas; ECUD31 Gestionar falla de la base de datos.', actor='Cajero / Cliente')
    caso(G2, 'ECUD2', 'Cerrar sesión',
         'Invalidar el token del usuario y terminar su sesión en el cliente (RF-02).',
         'Que el token deje de servir y el cliente vuelva al inicio de sesión.',
         'El usuario tiene una sesión iniciada.',
         'El token queda invalidado; para el cajero se registra la salida en logsession. El cliente borra la sesión local.',
         [('Elige Cerrar sesión en el menú.', inv('RF-02', 'ningún dato adicional')),
          ('', 'Busca la sesión del token y la elimina; si es un cajero registra la fecha de salida en logsession.'),
          ('Ve la pantalla de inicio de sesión.', 'Devuelve OK-000; el cliente elimina el token (y la sesión HTTP en la web) y muestra el inicio de sesión.')],
         '1. El token ya no es válido: se ejecuta ECUD25 y el cliente igualmente vuelve al inicio de sesión.',
         ext='ECUD25 Gestionar sesión inválida o rol no autorizado.', actor='Cajero / Cliente')
    caso(G2, 'ECUD3', 'Consultar cuenta',
         'Mostrar los datos de una cuenta; el cliente solo puede consultar las suyas (RF-03).',
         'Que el usuario conozca titular, moneda, saldo y estado de la cuenta.',
         'El usuario tiene una sesión válida.',
         'Se muestran los datos de la cuenta; la base no se modifica.',
         [('Elige Consultar cuenta y escribe el código de 8 dígitos (el cliente lo elige de sus cuentas).', inv('RF-03', 'el código de cuenta')),
          ('', VAL), ('', DAT),
          ('', 'Busca la cuenta con su titular, moneda y sucursal; si el usuario es cliente, verifica que sea el titular.'),
          ('Revisa los datos.', 'Devuelve OK-000 con código, titular, moneda, saldo, estado, sucursal y fecha de creación.')],
         '1. Cuenta inexistente o ajena (cliente): se ejecuta ECUD26.\n2. Una cuenta no activa se muestra con su estado.\n3. Base no disponible: ECUD31.',
         inc=INC_TD, ext='ECUD26 Gestionar cuenta inexistente, ajena o inactiva; ECUD31 Gestionar falla de la base de datos.', actor='Cajero / Cliente')
    caso(G2, 'ECUD4', 'Consultar movimientos',
         'Mostrar el historial de movimientos de una cuenta, incluidos los pagos y cobros QR (RF-04).',
         'Que el usuario revise las operaciones de la cuenta.',
         'El usuario tiene una sesión válida.',
         'Se muestran los movimientos; la base no se modifica.',
         [('Elige Consultar movimientos e indica la cuenta.', inv('RF-04', 'el código de cuenta')),
          ('', VAL), ('', DAT),
          ('', 'Verifica la cuenta (y que sea propia si opera un cliente) y obtiene sus movimientos del más reciente al más antiguo.'),
          ('Revisa la lista.', 'Devuelve OK-000 con número, fecha, tipo, acción, importe y cuenta de referencia; el cliente distingue ingresos y salidas con icono, signo y color.')],
         '1. La cuenta no tiene movimientos: OK-000 con lista vacía y el mensaje “La cuenta no registra movimientos”.\n2. Cuenta inexistente o ajena: ECUD26.\n3. Base no disponible: ECUD31.',
         inc=INC_TD, ext='ECUD26 Gestionar cuenta inexistente, ajena o inactiva; ECUD31 Gestionar falla de la base de datos.', actor='Cajero / Cliente')
    caso(G2, 'ECUD5', 'Registrar depósito',
         'Registrar en ventanilla un depósito en una cuenta activa (RF-05).',
         'Que el saldo aumente y quede el movimiento con el cajero que lo hizo.',
         'El cajero tiene una sesión válida.',
         'Éxito: saldo y contador actualizados y movimiento 003 registrado.\nFallo: no cambia nada.',
         [('Elige Depósito, escribe la cuenta y el importe y confirma.', inv('RF-05', 'cuenta e importe')),
          ('', VAL + ' El rol debe ser CAJERO.'), ('', DAT),
          ('', 'Ejecuta ECUD22 Registrar movimiento transaccional con el tipo 003 (Depósito).'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el nuevo saldo y el número de movimiento; el cliente muestra el comprobante.')],
         '1. El usuario es cliente: ECUD25 (AUTH-005).\n2. Importe inválido: ECUD21 (MOV-001).\n3. Cuenta inexistente o inactiva: ECUD26.\n4. Falla de la base: ECUD31 y se revierte todo.',
         inc='ECUD20 Validar token y rol de sesión; ECUD21 Validar datos de la operación; ECUD22 Registrar movimiento transaccional.',
         ext='ECUD25 Gestionar sesión inválida o rol no autorizado; ECUD26 Gestionar cuenta inexistente, ajena o inactiva; ECUD31 Gestionar falla de la base de datos.', actor='Cajero')
    caso(G2, 'ECUD6', 'Registrar retiro',
         'Registrar en ventanilla un retiro de una cuenta activa con saldo suficiente (RF-06).',
         'Que el saldo disminuya y quede el movimiento con el cajero que lo hizo.',
         'El cajero tiene una sesión válida.',
         'Éxito: saldo y contador actualizados y movimiento 004 registrado.\nFallo: no cambia nada.',
         [('Elige Retiro, escribe la cuenta y el importe y confirma.', inv('RF-06', 'cuenta e importe')),
          ('', VAL + ' El rol debe ser CAJERO.'), ('', DAT),
          ('', 'Ejecuta ECUD22 con el tipo 004 (Retiro); con la fila bloqueada verifica que el saldo alcance.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el nuevo saldo y el número de movimiento.')],
         '1. El usuario es cliente: ECUD25.\n2. Saldo insuficiente: ECUD27.\n3. Cuenta inexistente o inactiva: ECUD26.\n4. Falla de la base: ECUD31.',
         inc='ECUD20 Validar token y rol de sesión; ECUD21 Validar datos de la operación; ECUD22 Registrar movimiento transaccional.',
         ext='ECUD25; ECUD26; ECUD27 Gestionar fondos insuficientes; ECUD31.', actor='Cajero')
    caso(G2, 'ECUD7', 'Registrar transferencia',
         'Transferir un importe entre dos cuentas de la misma moneda en una sola transacción; el cliente solo desde una cuenta propia (RF-07).',
         'Que el dinero pase del origen al destino sin estados intermedios.',
         'El usuario tiene una sesión válida.',
         'Éxito: dos saldos actualizados y movimientos 009 (origen) y 008 (destino).\nFallo: no cambia ninguna cuenta.',
         [('Elige Transferencia, indica cuenta de origen (el cliente la elige de las suyas), cuenta de destino e importe, y confirma.', inv('RF-07', 'cuentaOrigen, cuentaDestino e importe')),
          ('', VAL), ('', DAT + ' Verifica que origen y destino sean distintos.'),
          ('', 'Si opera un cliente, verifica que la cuenta de origen sea suya.'),
          ('', 'Ejecuta ECUD22 con las dos cuentas bloqueadas en orden de código: verifica estado, moneda y saldo y registra 009 y 008 con el empleado autenticado o el 9999.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el nuevo saldo de origen y los números de movimiento.')],
         '1. Origen igual al destino o monedas distintas: ECUD28.\n2. Saldo insuficiente: ECUD27.\n3. Cuenta inexistente, ajena o inactiva: ECUD26.\n4. Falla en el segundo movimiento: ECUD31 y se revierte todo.',
         inc='ECUD20; ECUD21; ECUD22 Registrar movimiento transaccional.',
         ext='ECUD26; ECUD27; ECUD28 Gestionar transferencia o pago inválido; ECUD31.', actor='Cajero / Cliente')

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
         '1. El usuario es cajero: ECUD25 (AUTH-005).\n2. Falla de la base: ECUD31.',
         inc='ECUD20 Validar token y rol de sesión.', ext='ECUD25; ECUD31.', actor='Cliente')
    caso(G3, 'ECUD9', 'Convertir moneda',
         'Convertir un importe entre dos monedas consultando desde el servidor la API Frankfurter (RF-09).',
         'Que el usuario conozca el equivalente de un importe con la tasa vigente.',
         'El usuario tiene una sesión válida.',
         'Se muestra el resultado de la conversión; la conversión no modifica saldos.',
         [('Elige Conversión, escribe el importe y elige las dos monedas.', inv('RF-09', 'importe, moneda de origen y moneda de destino')),
          ('', VAL), ('', DAT + ' Verifica que las monedas sean códigos ISO 4217 admitidos.'),
          ('', 'Si las monedas son iguales, devuelve el mismo importe sin llamar a la API.'),
          ('', 'Ejecuta ECUD23 Consultar servicio externo para obtener la tasa (de la caché de 30 minutos o de Frankfurter).'),
          ('', 'Calcula importe × tasa con 2 decimales y redondeo HALF_UP.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con importe convertido, tasa (4 decimales), fecha de referencia, proveedor y, si se usó una tasa anterior, el aviso con su fecha.')],
         '1. Moneda desconocida o mal escrita: ECUD21 (CNV-001).\n2. Importe negativo o no numérico: ECUD21 (MOV-001).\n3. Frankfurter no responde y no hay tasa previa: ECUD30.',
         inc='ECUD20; ECUD21; ECUD23 Consultar servicio externo.', ext='ECUD30 Gestionar servicio externo no disponible.', actor='Cajero / Cliente')
    caso(G3, 'ECUD10', 'Convertir saldos',
         'Mostrar el equivalente de los saldos del cliente en la moneda elegida (RF-10).',
         'Que el cliente compare sus cuentas en una sola moneda.',
         'El cliente tiene una sesión válida.',
         'Se muestran los saldos y sus equivalentes; los saldos no cambian.',
         [('En Mis saldos elige la moneda de destino.', inv('RF-10', 'la moneda de destino')),
          ('', VAL + ' El rol debe ser CLIENTE.'), ('', DAT),
          ('', 'Obtiene las cuentas del cliente y, por cada moneda distinta, ejecuta ECUD23 para obtener la tasa.'),
          ('Revisa la tabla.', 'Devuelve OK-000 con cada cuenta, su saldo, la tasa con su fecha y el equivalente.')],
         '1. Frankfurter no responde: los saldos se devuelven sin convertir con el aviso de ECUD30.\n2. Moneda no admitida: ECUD21 (CNV-001).',
         inc='ECUD20; ECUD21; ECUD23.', ext='ECUD25; ECUD30.', actor='Cliente')
    caso(G3, 'ECUD11', 'Consultar agencias',
         'Listar las agencias activas con su ubicación, horario y servicios (RF-11).',
         'Que el usuario ubique las agencias del banco en el mapa o en la lista.',
         'El usuario tiene una sesión válida.',
         'Se muestran las agencias activas; la base no se modifica.',
         [('Elige Agencias.', inv('RF-11', 'ningún dato adicional')),
          ('', VAL),
          ('', 'Obtiene las agencias ACTIVAS y descarta las de coordenadas inválidas, registrándolas en el log (sin datos del usuario).'),
          ('Ve las agencias.', 'Devuelve OK-000 con la lista; la web, el móvil y el escritorio dibujan los marcadores sobre las teselas de OpenStreetMap y la consola muestra una tabla.')],
         '1. No hay agencias activas: OK-000 con lista vacía.\n2. Falla de la base: ECUD31.',
         inc='ECUD20 Validar token y rol de sesión.', ext='ECUD31.', actor='Cajero / Cliente')
    caso(G3, 'ECUD12', 'Calcular ruta a una agencia',
         'Calcular con OSRM las rutas desde un punto de origen hasta una agencia y marcar la más rápida y la más corta (RF-12).',
         'Que el usuario elija cómo llegar a la agencia.',
         'El usuario tiene una sesión válida y consultó las agencias (ECUD11).',
         'Se muestran las alternativas de ruta; la base no se modifica.',
         [('Elige una agencia e indica su ubicación (GPS en el móvil, navegador en la web o escrita a mano en escritorio y consola).', inv('RF-12', 'código de agencia, latitud y longitud')),
          ('', VAL), ('', DAT + ' Verifica latitud entre -90 y 90 y longitud entre -180 y 180.'),
          ('', 'Verifica que la agencia exista y esté activa.'),
          ('', 'Ejecuta ECUD23 para pedir a OSRM las rutas con alternativas.'),
          ('', 'Marca la de menor duración como la más rápida y la de menor distancia como la más corta.'),
          ('Elige una alternativa.', 'Devuelve OK-000 con distancia (km), duración (min), geometría y pasos; los clientes con mapa dibujan la ruta y la consola lista los pasos.')],
         '1. El usuario no comparte su ubicación: la escribe a mano y el mapa sigue funcionando.\n2. Agencia inexistente o inactiva: AGE-001.\n3. OSRM no responde: ECUD30; las agencias siguen visibles.',
         inc='ECUD20; ECUD21; ECUD23.', ext='ECUD30 Gestionar servicio externo no disponible.', actor='Cajero / Cliente')
    caso(G3, 'ECUD13', 'Administrar comercios y códigos QR',
         'Listar los comercios, generar códigos QR de cobro para los activos y activarlos o desactivarlos (RF-13).',
         'Que cada comercio activo tenga un QR válido para cobrar.',
         'El cajero tiene una sesión válida.',
         'Éxito: el QR nuevo queda ACTIVO, o el QR cambia de estado.\nFallo: no se modifica nada.',
         [('Abre Comercios y QR.', inv('RF-13', 'ningún dato adicional', 0)),
          ('', VAL + ' El rol debe ser CAJERO.'),
          ('Revisa los comercios con su cuenta receptora y sus QR.', 'Devuelve la lista de establecimientos con sus códigos QR y estados.'),
          ('Pulsa Generar QR en un comercio.', inv('RF-13', 'idEstablecimiento', 1)),
          ('', 'Verifica que el comercio esté ACTIVO, genera un token UUID y guarda el QR como ACTIVO.'),
          ('Si lo necesita, activa o desactiva un QR.', inv('RF-13', 'idQr y el nuevo estado', 2)),
          ('Ve el resultado.', 'Devuelve OK-000 y el cliente actualiza la lista; para ver la imagen se ejecuta ECUD14.')],
         '1. El usuario es cliente: ECUD25 (AUTH-005).\n2. Comercio inactivo: ECUD29 (QR-003).\n3. QR inexistente: ECUD29 (QR-001).',
         inc='ECUD20 Validar token y rol de sesión.', ext='ECUD25; ECUD29 Gestionar código QR inválido.', actor='Cajero')
    caso(G3, 'ECUD14', 'Obtener imagen del código QR',
         'Generar la imagen PNG del código QR con ZXing para mostrarla o imprimirla (RF-14).',
         'Que el comercio pueda exhibir su QR de cobro.',
         'El cajero tiene una sesión válida y el QR existe (ECUD13).',
         'Se entrega la imagen; la base no se modifica.',
         [('Elige Ver QR de un comercio.', inv('RF-14', 'idQr')),
          ('', VAL + ' El rol debe ser CAJERO.'),
          ('', 'Busca el QR activo y genera con ZXing una imagen PNG de 300 × 300 con el texto EUREKABANK|PAY|<token>.'),
          ('Ve o guarda la imagen.', 'Devuelve OK-000 con la imagen en base64; la web y el móvil la muestran, el escritorio la pone en un JLabel y la consola la guarda como .png.')],
         '1. QR inexistente o inactivo: ECUD29 (QR-001).',
         inc='ECUD20 Validar token y rol de sesión.', ext='ECUD25; ECUD29.', actor='Cajero')
    caso(G3, 'ECUD15', 'Validar código QR',
         'Validar el contenido leído de un QR y mostrar el comercio que cobra (RF-15).',
         'Que el cliente confirme a quién va a pagar antes de escribir el importe.',
         'El cliente tiene una sesión válida.',
         'Se muestra el comercio y las cuentas propias activas para pagar; la base no se modifica.',
         [('Elige Pagar con QR y lee el código (cámara en web y móvil, imagen en escritorio o token pegado en consola).', 'El cliente extrae el texto EUREKABANK|PAY|<token> del QR.'),
          ('', inv('RF-15', 'el contenido leído')),
          ('', VAL + ' El rol debe ser CLIENTE.'),
          ('', 'Verifica el formato del token y que el QR exista, esté ACTIVO y no haya expirado, y que el comercio esté ACTIVO.'),
          ('Revisa el comercio.', 'Devuelve OK-000 con nombre del comercio, RUC, moneda de cobro y las cuentas propias activas del cliente; el cliente genera la claveIdempotencia de este intento.')],
         '1. Texto que no es un QR de EurekaBank: DATA-001.\n2. QR inexistente, inactivo o expirado, o comercio inactivo: ECUD29.',
         inc='ECUD20; ECUD21.', ext='ECUD25; ECUD29 Gestionar código QR inválido.', actor='Cliente')
    caso(G3, 'ECUD16', 'Pagar con código QR',
         'Debitar la cuenta del cliente y acreditar la del comercio en una sola transacción ACID e idempotente (RF-16).',
         'Que el pago se complete una sola vez y el cliente obtenga su comprobante.',
         'ECUD15 completado: el QR es válido y el cliente tiene la claveIdempotencia del intento.',
         'Éxito: débito 011, crédito 012, saldos y contadores actualizados y pago COMPLETADO.\nFallo: no cambia ninguna cuenta y no queda pago.',
         [('Elige la cuenta de origen, escribe el importe y confirma.', inv('RF-16', 'token del QR, cuenta de origen, importe y claveIdempotencia')),
          ('', VAL + ' El rol debe ser CLIENTE.'), ('', DAT + ' Valida el formato UUID de la clave.'),
          ('', 'Busca un pago con la misma claveIdempotencia; si existe, devuelve ese comprobante sin cobrar otra vez.'),
          ('', 'Valida de nuevo el QR y el comercio y verifica que la cuenta de origen sea del cliente, esté activa y sea distinta de la del comercio.'),
          ('', 'Ejecuta ECUD22 bloqueando las dos cuentas en orden de código: verifica misma moneda y saldo, registra 011 en el origen y 012 en el comercio con el empleado 9999.'),
          ('', 'Inserta el pago COMPLETADO con referencia PQR-aaaammdd-xxxxxx y confirma la transacción.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con el comprobante; el cliente lo muestra (en la web redirige después del POST para que F5 no repita el pago).')],
         '1. Doble clic, F5 o reintento por red: el segundo envío trae la misma clave y recibe el mismo comprobante.\n2. Saldo insuficiente: ECUD27.\n3. Monedas distintas o cuenta del comercio: ECUD28.\n4. QR o comercio inválido: ECUD29.\n5. Error después del débito: ECUD31 y se revierte todo.',
         inc='ECUD20; ECUD21; ECUD22 Registrar movimiento transaccional.', ext='ECUD26; ECUD27; ECUD28; ECUD29; ECUD31.', actor='Cliente')
    caso(G3, 'ECUD17', 'Consultar comprobante de pago',
         'Mostrar el comprobante de un pago solo a su dueño (RF-17).',
         'Que el cliente pueda volver a ver o imprimir su comprobante.',
         'El cliente tiene una sesión válida.',
         'Se muestra el comprobante; la base no se modifica.',
         [('Elige un pago de su historial.', inv('RF-17', 'la referencia del pago')),
          ('', VAL + ' El rol debe ser CLIENTE.'),
          ('', 'Busca el pago con su comercio y verifica que sea del cliente de la sesión.'),
          ('Revisa o imprime el comprobante.', 'Devuelve OK-000 con referencia, fecha, comercio, cuenta de origen enmascarada (****0002), importe, moneda y estado.')],
         '1. Pago inexistente o de otro cliente: se responde como inexistente (DATA-001).',
         inc='ECUD20 Validar token y rol de sesión.', ext='ECUD25.', actor='Cliente')
    caso(G3, 'ECUD18', 'Consultar historial de pagos',
         'Listar los pagos QR del cliente del más reciente al más antiguo (RF-18).',
         'Que el cliente revise sus pagos.',
         'El cliente tiene una sesión válida.',
         'Se muestra la lista de pagos; la base no se modifica.',
         [('Elige Historial de pagos.', inv('RF-18', 'ningún dato adicional')),
          ('', VAL + ' El rol debe ser CLIENTE.'),
          ('', 'Obtiene los pagos del cliente con su comercio, ordenados por fecha descendente.'),
          ('Revisa la lista y abre un comprobante si lo desea (ECUD17).', 'Devuelve OK-000 con referencia, fecha, comercio, importe, moneda y estado.')],
         '1. Sin pagos: OK-000 con lista vacía y un estado vacío en la pantalla.',
         inc='ECUD20 Validar token y rol de sesión.', ext='ECUD25; ECUD31.', actor='Cliente')
    caso(G3, 'ECUD19', 'Consultar cobros recibidos',
         'Listar los cobros QR de los comercios: el cliente dueño ve los suyos y el cajero ve todos (RF-19).',
         'Que el comercio y el banco controlen lo cobrado.',
         'El usuario tiene una sesión válida.',
         'Se muestran los cobros y el total; la base no se modifica.',
         [('Elige Cobros recibidos.', inv('RF-19', 'ningún dato adicional')),
          ('', VAL),
          ('', 'Si es cliente, busca el comercio cuya cuenta receptora es suya; si es cajero, toma todos los comercios.'),
          ('', 'Obtiene los pagos COMPLETADOS de esos comercios y suma el total por comercio.'),
          ('Revisa los cobros.', 'Devuelve OK-000 con referencia, fecha, comercio, cuenta de origen enmascarada, importe y total.')],
         '1. Un cliente sin comercio: lista vacía.\n2. Falla de la base: ECUD31.',
         inc='ECUD20 Validar token y rol de sesión.', ext='ECUD31.', actor='Cajero / Cliente')

    # ---- 4. Incluidos ------------------------------------------------------------------------
    G4 = 'incluidos'
    caso(G4, 'ECUD20', 'Validar token y rol de sesión',
         'Comprobar, antes de una operación protegida, que el token existe, está vigente y que su rol permite la operación (RN-06, RN-08).',
         'Impedir que una petición sin sesión válida o con un rol no autorizado consulte o mueva dinero.',
         'Una operación protegida recibió una petición.',
         'Token válido y rol permitido: la operación continúa con la sesión disponible.\nEn otro caso, la operación no se ejecuta.',
         [('Envía una operación protegida con el token en %s.' % TOKEN, ('El manejador SOAP (SOAPHandler) intercepta la petición y lee el elemento <token>.' if soap else 'El filtro de autenticación lee la cabecera Authorization: Bearer.')),
          ('', 'Busca el token entre las sesiones activas y verifica que no hayan pasado 30 minutos desde su último uso; renueva el último acceso.'),
          ('', 'Compara el rol de la sesión (CAJERO o CLIENTE) con los roles permitidos para la operación.'),
          ('Recibe el resultado de la operación.', 'Deja la sesión (empleado y sucursal, o cliente) disponible para el servicio y permite que la operación continúe.')],
         '1. Token ausente, inexistente o vencido: ECUD25 (AUTH-003).\n2. Rol no permitido: ECUD25 (AUTH-005).',
         ext='ECUD25 Gestionar sesión inválida o rol no autorizado.', actor='Cajero / Cliente')
    caso(G4, 'ECUD21', 'Validar datos de la operación',
         'Validar en el servidor el formato de los datos de entrada antes de tocar la base o las APIs (RN-01, RN-11, RN-13).',
         'Que ninguna operación se procese con datos incompletos o mal formados.',
         'ECUD20 completado.',
         'Datos válidos: la operación continúa.\nDatos inválidos: se responde con el código de error sin consultar la base.',
         [('Envía los datos de la operación.', 'Verifica que los campos obligatorios no estén vacíos.'),
          ('', 'Cuentas: 8 dígitos. Importes: numéricos, mayores que cero y con máximo dos decimales. Monedas: códigos ISO 4217 admitidos. Coordenadas: dentro de rango. Token QR y claveIdempotencia: formato UUID.'),
          ('Recibe el resultado.', 'Si todo es válido, la operación continúa.')],
         '1. Campos vacíos o con formato inválido: DATA-001.\n2. Importe inválido: MOV-001.\n3. Moneda no admitida: CNV-001.\nEn todos los casos se responde con %s.' % ('un SOAP Fault' if soap else 'una respuesta JSON con HTTP 400'),
         actor='Cajero / Cliente')
    caso(G4, 'ECUD22', 'Registrar movimiento transaccional',
         'Aplicar una operación monetaria (depósito, retiro, transferencia o pago QR) de forma atómica (RN-07).',
         'Que nunca quede un saldo sin su movimiento ni un movimiento sin su saldo.',
         'ECUD20 y ECUD21 completados.',
         'Éxito: saldos, contadores, movimientos (y el pago, si aplica) confirmados.\nFallo: rollback completo.',
         [('Confirma la operación.', 'Inicia una transacción JDBC (autocommit desactivado).'),
          ('', 'Bloquea las filas de las cuentas con SELECT … FOR UPDATE, en orden de código para evitar interbloqueos.'),
          ('', 'Verifica con las filas bloqueadas el estado ACTIVO, la moneda y el saldo.'),
          ('', 'Actualiza saldos y contadores e inserta los movimientos (003, 004, 008/009 u 011/012) con el empleado de la sesión o el 9999.'),
          ('Recibe el comprobante.', 'Confirma la transacción (commit) y devuelve los nuevos saldos y números de movimiento.')],
         '1. Cualquier regla incumplida o error: rollback y se ejecuta el caso extendido que corresponda (ECUD26, ECUD27, ECUD28 o ECUD31).',
         ext='ECUD26; ECUD27; ECUD28; ECUD31.', actor='Cajero / Cliente')
    caso(G4, 'ECUD23', 'Consultar servicio externo',
         'Obtener del servidor los datos de Frankfurter (tasas) u OSRM (rutas) con tiempos límite y caché (RN-12, RN-14).',
         'Que el mashup se resuelva en el servidor y una falla externa no afecte a las operaciones bancarias.',
         'Un caso de uso de conversión o de rutas necesita datos externos.',
         'Se obtiene la respuesta del servicio o una respuesta degradada con aviso.',
         [('Solicita una conversión o una ruta.', 'Busca en la caché (tasas por par de monedas, 30 minutos); si hay un valor vigente, lo usa.'),
          ('', 'Si no, llama al servicio con java.net.http.HttpClient (10 s para conectar y 15 s por petición).'),
          ('', 'Interpreta el JSON de respuesta, guarda la tasa en la caché o arma las alternativas de ruta.'),
          ('Recibe los datos combinados con los de la base.', 'Devuelve el resultado al caso de uso que lo pidió.')],
         '1. El servicio no responde, devuelve error o 429: si hay una tasa anterior se usa con un aviso de su fecha; si no, ECUD30.',
         ext='ECUD30 Gestionar servicio externo no disponible.', actor='Sistema')

    # ---- 5. Extendidos -----------------------------------------------------------------------
    G5 = 'extendidos'

    def ext_caso(ident, nombre, desc, meta, pre, post, deteccion, codigos, alt, extiende, actor='Cajero / Cliente'):
        caso(G5, ident, nombre, desc, meta, pre, post,
             [('Envía la operación.', deteccion),
              ('', 'Deniega la operación y genera %s.' % codigos),
              ('Lee el mensaje.', 'El cliente muestra el mensaje con su código y conserva los datos escritos.')],
             alt, ext=extiende, actor=actor)

    ext_caso('ECUD24', 'Gestionar credenciales incorrectas',
             'Rechazar un inicio de sesión con credenciales incorrectas, de un usuario no activo o de un cliente bloqueado.',
             'Negar el acceso sin revelar si falló el usuario o la contraseña.',
             'ECUD1 está en curso y la validación de credenciales falló.',
             'No se emite token; para el cliente se suma un intento fallido.',
             'Detecta que el usuario no existe, la clave no coincide, el usuario no está ACTIVO o el cliente tiene 5 fallos seguidos.',
             err('AUTH-001') + ', AUTH-002 o AUTH-004',
             '1. Al quinto fallo seguido el cliente queda bloqueado 5 minutos (AUTH-004).\n2. El mensaje de AUTH-001 no indica cuál de los dos datos es incorrecto.',
             'ECUD1 Iniciar sesión, cuando las credenciales no son válidas.')
    ext_caso('ECUD25', 'Gestionar sesión inválida o rol no autorizado',
             'Rechazar una operación con token ausente, inexistente o vencido, o cuyo rol no la permite.',
             'Que el usuario vuelva a iniciar sesión o use solo las opciones de su rol.',
             'ECUD20 falló.',
             'La operación no se ejecuta; con AUTH-003 el cliente borra la sesión local.',
             'Detecta que el token no es válido o que el rol de la sesión no está permitido.',
             err('AUTH-003') + ' o AUTH-005',
             '1. AUTH-003: el cliente vuelve al inicio de sesión.\n2. AUTH-005: el cliente permanece en el menú; los menús ya ocultan las opciones de otro rol, así que solo ocurre con peticiones manipuladas.',
             'ECUD20 y todas las operaciones protegidas.')
    ext_caso('ECUD26', 'Gestionar cuenta inexistente, ajena o inactiva',
             'Rechazar una operación sobre una cuenta que no existe, no es del cliente o no está activa.',
             'No revelar cuentas ajenas ni mover dinero de cuentas no activas.',
             'Una consulta o transacción no encontró la cuenta, la cuenta es ajena o no está ACTIVA.',
             'No se modifica ninguna cuenta.',
             'Detecta que la cuenta no existe o que no pertenece al cliente (ambos CTA-001) o que no está ACTIVA (CTA-002).',
             err('CTA-001') + ' o CTA-002',
             '1. Una cuenta ajena se responde exactamente igual que una inexistente.',
             'ECUD3, ECUD4, ECUD5, ECUD6, ECUD7 y ECUD16.')
    ext_caso('ECUD27', 'Gestionar fondos insuficientes',
             'Rechazar un retiro, transferencia o pago que supera el saldo disponible.',
             'Que ninguna cuenta quede con saldo negativo.',
             'ECUD22 verificó el saldo con la fila bloqueada y no alcanza.',
             'Se hace rollback; el saldo no cambia.',
             'Detecta que el importe supera el saldo de la cuenta de origen.',
             err('MOV-002'),
             '1. El cliente muestra el saldo disponible para que el usuario corrija el importe.',
             'ECUD6, ECUD7 y ECUD16.')
    ext_caso('ECUD28', 'Gestionar transferencia o pago inválido',
             'Rechazar una transferencia o pago con origen igual al destino o entre monedas distintas.',
             'Impedir movimientos que no tienen sentido o que mezclan monedas.',
             'ECUD7 o ECUD16 detectó una regla incumplida.',
             'Se hace rollback; no cambia ninguna cuenta.',
             'Detecta que la cuenta de origen es igual a la de destino (o a la del comercio) o que sus monedas son distintas.',
             err('MOV-003') + ' o MOV-004',
             '1. Para convertir entre monedas el usuario puede usar ECUD9, que es solo informativo.',
             'ECUD7 Registrar transferencia y ECUD16 Pagar con código QR.')
    ext_caso('ECUD29', 'Gestionar código QR inválido',
             'Rechazar un QR inexistente, inactivo o expirado, o de un comercio inactivo.',
             'Que solo se pague a comercios activos con QR vigentes.',
             'ECUD13, ECUD14, ECUD15 o ECUD16 encontró un problema con el QR o el comercio.',
             'No se muestra el comercio ni se procesa el pago.',
             'Detecta que el token no existe (QR-001), que el QR está inactivo o expiró (QR-002) o que el comercio no está activo (QR-003).',
             err('QR-001') + ', QR-002 o QR-003',
             '1. El cajero puede generar un QR nuevo para el comercio activo (ECUD13).',
             'ECUD13, ECUD14, ECUD15 y ECUD16.', actor='Cajero / Cliente')
    ext_caso('ECUD30', 'Gestionar servicio externo no disponible',
             'Informar que Frankfurter u OSRM no respondieron, sin afectar al resto del sistema.',
             'Degradar la función de forma controlada y con un mensaje claro.',
             'ECUD23 no obtuvo respuesta y no hay valor anterior utilizable.',
             'La conversión o la ruta no se calcula; las operaciones bancarias y la lista de agencias siguen disponibles.',
             'Detecta el tiempo agotado, el error HTTP o el 429 del servicio externo.',
             err('EXT-001') + ' (tasas) o EXT-002 (rutas)',
             '1. En la conversión de saldos se devuelven los saldos sin convertir con el aviso.\n2. En rutas, el mapa y las agencias siguen visibles.',
             'ECUD9, ECUD10, ECUD12 y ECUD23.')
    ext_caso('ECUD31', 'Gestionar falla de la base de datos',
             'Responder de forma controlada cuando la RDS no está disponible o una operación falla en la base.',
             'Que el cliente nunca reciba una excepción sin tratar y que no quede ningún cambio a medias.',
             'Una operación no pudo completarse en la base (túnel cerrado, RDS apagada o error SQL).',
             'Se hace rollback si había una transacción; el error se registra en el log del servidor.',
             'Detecta la excepción de conexión o de SQL al usar el pool de conexiones.',
             err('SYS-001'),
             '1. Si el túnel o la RDS están caídos, el administrador ejecuta ECUD_RC02, ECUD_RC03 y ECUD_RC04.',
             'Todos los casos de uso que consultan o modifican la base.')
    return C


GRUPOS = [
    ('nube', '1. PLATAFORMA DE BASE DE DATOS EN LA NUBE', 'Casos de uso del administrador de la plataforma para operar la base eurekabank en AWS (RC-01 a RC-06). Deben cumplirse antes de usar cualquier función del sistema.'),
    ('anteriores', '2. FUNCIONES ANTERIORES', 'Casos de uso de la primera versión (RF-01 a RF-07), adaptados al cajero y al cliente.'),
    ('nuevas', '3. FUNCIONES NUEVAS: APIs EXTERNAS Y MASHUP', 'Casos de uso de banca en línea, conversión de monedas (Frankfurter), agencias y rutas (OSRM) y pagos con código QR (RF-08 a RF-19).'),
    ('incluidos', '4. CASOS DE USO INCLUIDOS', 'Comportamiento común que reutilizan los casos de uso principales.'),
    ('extendidos', '5. CASOS DE USO EXTENDIDOS', 'Manejo de errores y situaciones excepcionales.'),
]


# ---------------------------------------------------------------------------------------------
def generar(e):
    doc = docx.Document(str(PLANTILLA))
    body = doc.element.body
    hijos = list(body)
    P, T = qn('w:p'), qn('w:tbl')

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

    # Intro y figura general
    soap = e == 'SOAP'
    est = 'SOAP' if soap else 'REST'
    p_imagen = next(copy.deepcopy(el) for el in hijos[i_intro + 1:i_fig] if el.find('.//' + qn('w:drawing')) is not None)
    p_leyenda_fig = _limpiar_ids(copy.deepcopy(hijos[i_fig]))
    poner_texto(hijos[i_intro], 'A continuación, se muestra la Especificación de Casos de Uso Detallada (ECUD) del sistema “EurekaBank” con %s y base de datos en la nube (AWS RDS MySQL 8.4). Los casos de uso siguen el orden del ERS: primero la plataforma de base de datos en la nube, luego las funciones anteriores y después las funciones nuevas con APIs externas y mashup; al final se detallan los casos de uso incluidos y extendidos. Los actores son el Administrador de la plataforma, el Cajero y el Cliente. En el diagrama general, el Cajero y el Cliente especializan al actor abstracto Usuario, que reúne los casos de uso que tienen en común; los cuatro clientes (consola, escritorio, web y móvil) también especializan a Usuario, porque cualquiera de los dos roles puede operar desde ellos.' % ('servicios web SOAP' if soap else 'una API REST'))
    for el in hijos[i_intro + 1:i_fig]:
        if el.find('.//' + qn('w:drawing')) is not None:
            for hijo in list(el):
                if hijo.tag != qn('w:pPr'):
                    el.remove(hijo)
            nombre = 'CU_General_EurekaBank_%s_Java_Nube' % est
            if not poner_imagen(doc, el, REVISION[e] / (nombre + '.png'), 16, 20):
                poner_texto(el, '[Insertar diagrama: CU general (01_CASOS_USO/%s)]' % nombre)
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

    for g, titulo, intro in GRUPOS:
        agregar(poner_texto(copy.deepcopy(m['h1']), titulo))
        agregar(poner_texto(copy.deepcopy(m['p']), intro))
        if g == 'nube':                       # diagrama general de la plataforma, antes de sus casos
            n_fig += 1
            nombre = 'CU_General_Plataforma_Nube_%s_Java' % est
            img = copy.deepcopy(p_imagen)
            if not poner_imagen(doc, img, REVISION[e] / (nombre + '.png'), 16, 20):
                poner_texto(img, '[Insertar diagrama: 01_CASOS_USO/%s]' % nombre)
            agregar(img)
            agregar(poner_seq(copy.deepcopy(p_leyenda_fig), n_fig, 'Diagrama general de casos de uso de la plataforma en la nube'))
        for c in [x for x in casos(e) if x['grupo'] == g]:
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
            if not poner_imagen(doc, ps[0], REVISION[e] / (diagrama(c['id'], c['nombre']) + '.png'), 11, 18):
                poner_texto(ps[0], '[Insertar diagrama: 01_CASOS_USO/%s]' % diagrama(c['id'], c['nombre']))
            poner_seq(ps[-1], n_fig, 'Caso de uso ' + c['nombre'])
            t.append(gr)
            tr = copy.deepcopy(R['titulo'])
            t.append(tr)
            t.append(fila('flujo', c['nombre']))
            t.append(fila('cab', 'Actor' if c['actor'] != 'Sistema' else 'Caso de uso que lo invoca', 'Sistema'))
            n = 1
            for a, s in c['pasos']:
                ta = ''
                ts = ''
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
    reemplazar_en_parrafos(body, [('CON SOAP Y BDD LOCAL EN JAVA', 'CON %s Y BDD EN LA NUBE EN JAVA' % tec), ('01/11/2026', FECHA)])
    destino = DESTINO[e]
    destino.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(destino))
    print('Generado:', destino, '| ECUD:', n_tabla, '| figuras:', n_fig)


if __name__ == '__main__':
    for est in [a.upper() for a in sys.argv[1:]] or ['SOAP', 'REST']:
        generar(est)
