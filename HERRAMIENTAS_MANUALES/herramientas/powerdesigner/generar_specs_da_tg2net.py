"""Genera specs/actividad/<TG22|TG24>/DA_*.txt (UTF-8) para da_detalle.vbs: los diagramas de actividad de EurekaBank v2
.NET con BDD en la nube (TG.2.2 SOAP CoreWCF y TG.2.4 REST Web API), uno por caso principal del ECUD .NET:
ECUD1-ECUD23 y la plataforma en la nube y el despliegue ECUD_RC01-RC08. Los incluidos (ECUD24 token y rol, ECUD25
datos, ECUD26 transacción, ECUD27 servicio externo) aparecen dentro de cada flujo como decisiones y los extendidos
(ECUD28-ECUD36, ECUD_RC09) como ramas de error.

Los flujos siguen el ECUD (uml_tg2/ecud_tg2net.py); las operaciones y los códigos de error, con su estado HTTP, salen
del ERS (uml_tg2/ers_tg2net.py). En SOAP el error es un FaultException<ErrorServicio>; en REST, un JSON con su estado
HTTP. El formato de los pasos y la ubicación en la cuadrícula son los de generar_specs_da_tg2.py (construir).

uso: python -X utf8 generar_specs_da_tg2net.py            (TG22 y TG24)
"""
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI))
sys.path.insert(0, str(AQUI.parent / 'uml_tg2'))
from ecud_tg2 import diagrama  # noqa: E402
from ecud_tg2net import casos  # noqa: E402
from ers_tg2net import CODIGOS, OPERACIONES, OPERADOR  # noqa: E402
from generar_specs_da_tg2 import construir  # noqa: E402

ESTILOS = {'TG22': 'SOAP', 'TG24': 'REST'}
HTTP = {c[0]: c[2] for c in CODIGOS}


def definir(e):
    soap = e == 'SOAP'

    def op(rf, i=0):
        o = [x for x in OPERACIONES if x[0] == rf][i]
        return '%s.%s' % (o[1], o[2]) if soap else '%s /api%s' % (o[4], o[5])

    def env(rf, i=0, sin_token=False):
        o = [x for x in OPERACIONES if x[0] == rf][i]
        if soap:
            t = 'Invocar %s.%s(%s)' % (o[1], o[2], '' if o[3] == '—' else o[3])
            return t + ('' if sin_token else ' con el <token> SOAP')
        t = 'Enviar %s /api%s' % (o[4], o[5])
        return t + ('' if sin_token else ' con Authorization: Bearer')

    def E(*cods):
        return 'No: ' + ' / '.join(c if soap else '%s · %s' % (c, HTTP[c]) for c in cods)

    TOKEN = [('S', 'IDispatchMessageInspector (CoreWCF) lee el <token> SOAP' if soap else
              'El middleware de autenticación lee Authorization: Bearer'),
             ('D', '¿Token válido y vigente (30 min)? (ECUD24)', E('AUTH-003'))]

    def ROL(r):
        return ('D', '¿El rol de la sesión es %s? (ECUD24)' % r, E('AUTH-005'))
    BDD = ('D', '¿Base de datos disponible (RDS por el túnel o la VPC)?', E('SYS-001'))

    def OK(txt, **kw):
        paso = ('R', ('Responder RespuestaDto OK-000 con ' if soap else 'Responder 200 con RespuestaDto OK-000 y ') + txt)
        return paso + ((kw,) if kw else ())

    D = {}
    # ---------------- funciones anteriores (RF-01 a RF-07)
    D['ECUD1'] = [
        ('C', 'Elegir el tipo (Empleado / Cliente) y escribir usuario y clave'),
        ('C', env('RF-01', sin_token=True)),
        ('S', 'El servicio de autenticación recibe tipo, usuario, clave y equipo'),
        ('D', '¿Datos completos y tipo EMPLEADO o CLIENTE? (ECUD25)', E('DATA-001')),
        ('S', 'Buscar con LINQ según el tipo: usuario (SHA-256) o usuario_cliente (BCrypt)'),
        ('B', 'SELECT usuario o usuario_cliente'), BDD,
        ('D', '¿El cliente no está bloqueado (menos de 5 fallos)?', E('AUTH-004')),
        ('D', '¿Clave correcta? (si no, suma un fallo al cliente)', E('AUTH-001')),
        ('D', '¿Usuario ACTIVO?', E('AUTH-002')),
        ('S', 'Tomar el rol: usuario.rol (ADMINISTRADOR o CAJERO) o CLIENTE'),
        ('S', 'Registrar el acceso y reiniciar el contador de fallos (SaveChanges)'),
        ('B', 'INSERT logsession (empleado) o UPDATE ultimo_acceso (cliente)'),
        ('S', 'Generar el token de 30 minutos con el rol'),
        OK('token, expiración, rol y datos del usuario'),
        ('C', 'Guardar el token (la web en su cookie) y mostrar el menú del rol')]
    D['ECUD2'] = [
        ('C', 'Elegir Cerrar sesión'), ('C', env('RF-02'))] + TOKEN + [
        ('S', 'Eliminar la sesión del token'),
        ('B', 'UPDATE logsession con la fecha de salida (empleado)'),
        OK('la confirmación'),
        ('C', 'Borrar el token (la web cierra su cookie) y mostrar el inicio de sesión')]
    D['ECUD3'] = [
        ('C', 'Escribir la cuenta (el cliente la elige de las suyas)'), ('C', env('RF-03'))] + TOKEN + [
        ('D', '¿Código de cuenta de 8 dígitos? (ECUD25)', E('DATA-001')),
        ('S', 'Buscar la cuenta con titular, moneda y sucursal (LINQ con Include)'),
        ('B', 'SELECT cuenta JOIN cliente, moneda y sucursal'), BDD,
        ('D', '¿La cuenta existe y, si opera un cliente, es suya?', E('CTA-001')),
        OK('titular, moneda, saldo, estado y sucursal'),
        ('C', 'Mostrar los datos de la cuenta')]
    D['ECUD4'] = [
        ('C', 'Indicar la cuenta'), ('C', env('RF-04'))] + TOKEN + [
        ('D', '¿Código de cuenta de 8 dígitos? (ECUD25)', E('DATA-001')),
        ('S', 'Verificar la cuenta (propia si opera un cliente)'),
        ('B', 'SELECT cuenta'), BDD,
        ('D', '¿La cuenta existe y, si opera un cliente, es suya?', E('CTA-001')),
        ('S', 'Obtener los movimientos del más reciente al más antiguo'),
        ('B', 'SELECT movimiento ORDER BY fecha DESC'),
        OK('la lista de movimientos (vacía si no hay)'),
        ('C', 'Mostrar los movimientos con icono, signo y color')]

    def deposito_retiro(rf, tipo_mov, saldo):
        pasos = [
            ('C', 'Escribir la cuenta y el importe y confirmar'), ('C', env(rf))] + TOKEN + [ROL('CAJERO'),
            ('D', '¿Cuenta de 8 dígitos? (ECUD25)', E('DATA-001')),
            ('D', '¿Importe mayor que cero con 2 decimales como máximo?', E('MOV-001')),
            ('S', 'Iniciar la transacción EF Core Serializable y bloquear la cuenta (ECUD26)'),
            ('B', 'SELECT cuenta WITH (UPDLOCK, ROWLOCK)'), BDD,
            ('D', '¿La cuenta existe?', E('CTA-001')),
            ('D', '¿La cuenta está ACTIVA?', E('CTA-002'))]
        if saldo:
            pasos.append(('D', '¿El saldo alcanza para el retiro?', E('MOV-002')))
        return pasos + [
            ('S', 'Actualizar saldo y contador y agregar el movimiento %s con el cajero (SaveChanges)' % tipo_mov),
            ('B', 'UPDATE cuenta e INSERT movimiento %s' % tipo_mov),
            ('S', 'Confirmar la transacción (Commit)'),
            OK('el nuevo saldo y el número de movimiento'),
            ('C', 'Mostrar el comprobante')]
    D['ECUD5'] = deposito_retiro('RF-05', '003', False)
    D['ECUD6'] = deposito_retiro('RF-06', '004', True)
    D['ECUD7'] = [
        ('C', 'Indicar cuenta de origen, cuenta de destino e importe y confirmar'), ('C', env('RF-07'))] + TOKEN + [
        ROL('CAJERO o CLIENTE'),
        ('D', '¿Cuentas de 8 dígitos? (ECUD25)', E('DATA-001')),
        ('D', '¿Importe mayor que cero con 2 decimales como máximo?', E('MOV-001')),
        ('D', '¿Origen distinto del destino?', E('MOV-003')),
        ('S', 'Iniciar la transacción Serializable y bloquear las dos cuentas en orden de código (ECUD26)'),
        ('B', 'SELECT cuenta WITH (UPDLOCK, ROWLOCK) (menor código primero)'), BDD,
        ('D', '¿Las cuentas existen y, si opera un cliente, el origen es suyo?', E('CTA-001')),
        ('D', '¿Las dos cuentas están ACTIVAS?', E('CTA-002')),
        ('D', '¿Las dos cuentas tienen la misma moneda?', E('MOV-004')),
        ('D', '¿El saldo de origen alcanza?', E('MOV-002')),
        ('S', 'Actualizar los dos saldos y agregar 009 (origen) y 008 (destino) con el cajero o el 9999'),
        ('B', 'UPDATE de las dos cuentas e INSERT de los dos movimientos'),
        ('S', 'SaveChanges y Commit; ante cualquier error, Rollback'),
        OK('el saldo de origen y los números de movimiento'),
        ('C', 'Mostrar el comprobante')]
    # ---------------- funciones nuevas (RF-08 a RF-23)
    D['ECUD8'] = [
        ('C', 'Abrir Mis cuentas'), ('C', env('RF-08'))] + TOKEN + [ROL('CLIENTE'),
        ('S', 'Obtener las cuentas del cliente de la sesión'),
        ('B', 'SELECT cuenta WHERE cliente = sesión'), BDD,
        ('S', 'Calcular el total por moneda de las cuentas activas'),
        OK('las cuentas y los totales por moneda'),
        ('C', 'Mostrar las cuentas, los saldos y los totales')]
    D['ECUD9'] = [
        ('C', 'Escribir el importe y elegir las dos monedas'), ('C', env('RF-09'))] + TOKEN + [
        ('D', '¿Importe mayor que cero con 2 decimales como máximo?', E('MOV-001')),
        ('D', '¿Monedas ISO 4217 admitidas? (ECUD25)', E('CNV-001')),
        ('D', '¿Las monedas son distintas?', 'No: mismo importe', 'RESP'),
        ('D', '¿Falta la tasa en IMemoryCache (30 min)? (ECUD27)', 'No: tasa en caché', 'CALC'),
        ('S', 'HttpClient de IHttpClientFactory pide la tasa (10 s para conectar, 15 s por petición)'),
        ('K', 'GET /latest?from=&to= (Frankfurter)'),
        ('D', '¿Frankfurter respondió o hay una tasa anterior (con aviso)?', E('EXT-001')),
        ('S', 'Guardar la tasa en IMemoryCache'),
        ('S', 'Calcular importe × tasa con 2 decimales (MidpointRounding.AwayFromZero)', {'id': 'CALC'}),
        OK('importe convertido, tasa, fecha y aviso', id='RESP'),
        ('C', 'Mostrar el resultado de la conversión')]
    D['ECUD10'] = [
        ('C', 'Elegir la moneda de destino'), ('C', env('RF-10'))] + TOKEN + [ROL('CLIENTE'),
        ('D', '¿Moneda ISO 4217 admitida? (ECUD25)', E('CNV-001')),
        ('S', 'Obtener las cuentas del cliente'),
        ('B', 'SELECT cuenta del cliente'), BDD,
        ('S', 'Por cada moneda distinta, obtener la tasa de IMemoryCache o de Frankfurter (ECUD27)'),
        ('K', 'GET /latest (Frankfurter)'),
        ('D', '¿Se obtuvieron todas las tasas?', 'No: sin convertir (aviso)', 'RESP'),
        ('S', 'Calcular el equivalente de cada saldo'),
        OK('saldos, tasas y equivalentes', id='RESP'),
        ('C', 'Mostrar la tabla de saldos y equivalentes')]
    D['ECUD11'] = [
        ('C', 'Elegir Agencias'), ('C', env('RF-11'))] + TOKEN + [
        ('S', 'Obtener las agencias ACTIVAS'),
        ('B', "SELECT agencias WHERE estado = 'ACTIVA'"), BDD,
        ('S', 'Descartar las agencias con coordenadas inválidas (se registran con ILogger)'),
        OK('la lista de agencias'),
        ('C', 'Dibujar los marcadores con Leaflet sobre OpenStreetMap (la consola muestra una tabla)')]
    D['ECUD12'] = [
        ('C', 'Elegir una agencia e indicar la ubicación (GPS, navegador o a mano)'), ('C', env('RF-12'))] + TOKEN + [
        ('D', '¿Latitud y longitud dentro de rango? (ECUD25)', E('DATA-001')),
        ('S', 'Buscar la agencia'),
        ('B', 'SELECT agencias WHERE codigo'), BDD,
        ('D', '¿La agencia existe y está ACTIVA?', E('AGE-001')),
        ('S', 'El cliente OSRM pide las rutas con alternativas (ECUD27)'),
        ('K', 'GET /route/v1/driving/…?alternatives=true (OSRM)'),
        ('D', '¿OSRM respondió a tiempo?', E('EXT-002')),
        ('S', 'Marcar la más rápida (menor duración) y la más corta (menor distancia)'),
        OK('distancia, duración, geometría y pasos de cada ruta'),
        ('C', 'Dibujar la ruta en el mapa (la consola lista los pasos)')]
    D['ECUD13'] = [
        ('C', 'Elegir Agencia más conveniente e indicar la ubicación'), ('C', env('RF-13'))] + TOKEN + [
        ('D', '¿Latitud y longitud dentro de rango? (ECUD25)', E('DATA-001')),
        ('S', 'Obtener las agencias ACTIVAS con coordenadas válidas'),
        ('B', "SELECT agencias WHERE estado = 'ACTIVA'"), BDD,
        ('D', '¿Hay al menos una agencia activa?', E('AGE-001')),
        ('S', 'El cliente OSRM pide la matriz de duraciones en una sola consulta (ECUD27)'),
        ('K', 'GET /table/v1/driving/…?sources=0 (OSRM)'),
        ('D', '¿OSRM respondió a tiempo?', 'No: Haversine con aviso', 'ELEG'),
        ('S', 'Tomar la duración y la distancia de cada agencia (método OSRM)'),
        ('S', 'Elegir la agencia de menor duración (o distancia) y ordenar las demás', {'id': 'ELEG'}),
        OK('la agencia recomendada, el método y la comparación'),
        ('C', 'Resaltar la agencia en el mapa y ofrecer la ruta (ECUD12)')]
    D['ECUD14'] = [
        ('C', 'Llenar cédula, nombres, ciudad, dirección, teléfono, correo, usuario y clave'),
        ('C', env('RF-14'))] + TOKEN + [ROL('ADMINISTRADOR'),
        ('D', '¿Datos completos? (ECUD25)', E('DATA-001')),
        ('D', '¿Cédula de 10 dígitos, correo y teléfono válidos?', E('CLI-001')),
        ('S', 'Buscar si ya existen la cédula o el nombre de usuario'),
        ('B', 'SELECT cliente y usuario_cliente'), BDD,
        ('D', '¿Cédula y usuario nuevos?', E('CLI-002')),
        ('S', 'Generar el código del cliente y el hash BCrypt de la clave'),
        ('S', 'En una transacción EF Core agregar el cliente y su usuario_cliente ACTIVO'),
        ('B', 'INSERT cliente e INSERT usuario_cliente'),
        ('S', 'SaveChanges y Commit; ante cualquier error, Rollback'),
        OK('los datos del cliente registrado, sin la clave'),
        ('C', 'Mostrar el cliente registrado')]
    D['ECUD15'] = [
        ('C', 'Escribir un filtro (cédula, código o nombre)'), ('C', env('RF-15', 0))] + TOKEN + [
        ROL('ADMINISTRADOR'),
        ('S', 'Buscar los clientes que coinciden con el filtro'),
        ('B', 'SELECT cliente WHERE cédula, código o nombre LIKE'), BDD,
        OK('la lista de clientes (vacía si no hay coincidencias)'),
        ('C', 'Elegir un cliente de la lista'), ('C', env('RF-15', 1)),
        ('S', 'Buscar el cliente con sus cuentas y su usuario'),
        ('B', 'SELECT cliente JOIN cuenta y usuario_cliente'),
        ('D', '¿El cliente existe?', E('CTA-001')),
        OK('el cliente, sus cuentas y el estado de su usuario'),
        ('C', 'Mostrar el detalle del cliente')]
    D['ECUD16'] = [
        ('C', 'Abrir Comercios'), ('C', env('RF-16', 0))] + TOKEN + [
        ('S', 'Listar los comercios: todos si es administrador; los suyos si es cliente dueño'),
        ('B', 'SELECT establecimientos JOIN cliente y cuenta'), BDD,
        OK('los comercios con dueño, cuenta receptora y estado'),
        ('C', 'Pulsar Nuevo comercio y llenar sus datos, el dueño y la cuenta receptora'),
        ('C', env('RF-16', 1)),
        ROL('ADMINISTRADOR'),
        ('D', '¿Nombre, RUC y datos del comercio completos? (ECUD25)', E('DATA-001')),
        ('S', 'Buscar la cuenta receptora'),
        ('B', 'SELECT cuenta WHERE codigo'),
        ('D', '¿La cuenta existe y es del cliente dueño?', E('CTA-001')),
        ('D', '¿La cuenta receptora está ACTIVA?', E('CTA-002')),
        ('S', 'Agregar el comercio ACTIVO (SaveChanges)'),
        ('B', 'INSERT establecimientos'),
        OK('el comercio registrado'),
        ('C', 'Actualizar la lista (para activar o desactivar: %s)' % op('RF-16', 2))]
    D['ECUD17'] = [
        ('C', 'Elegir su comercio y escribir importe, concepto y vigencia (1 a 60 min)'),
        ('C', env('RF-17', 0))] + TOKEN + [
        ('D', '¿Importe > 0 con 2 decimales y vigencia de 1 a 60 min? (ECUD25)', E('MOV-001', 'DATA-001')),
        ('S', 'Buscar el comercio con su cuenta receptora'),
        ('B', 'SELECT establecimientos JOIN cuenta'), BDD,
        ('D', '¿El usuario es el dueño del comercio o ADMINISTRADOR? (ECUD24)', E('AUTH-005')),
        ('D', '¿El comercio está ACTIVO? (RQ01)', E('QR-003')),
        ('S', 'Generar el tokenQR (32 bytes en Base64Url) y la fecha de expiración'),
        ('S', 'Guardar el cobro PENDIENTE con la moneda de la cuenta receptora'),
        ('B', 'INSERT solicitudes_qr'),
        OK('el cobro y su URL …/PagosQR/Resolver/<tokenQR>'),
        ('C', 'Pedir la imagen del cobro'), ('C', env('RF-17', 1)),
        ('S', 'Buscar el cobro por su tokenQR'),
        ('B', 'SELECT solicitudes_qr WHERE token'),
        ('D', '¿El cobro existe?', E('QR-001')),
        ('S', 'QRCoder genera el PNG de 300 × 300 y lo codifica en base64'),
        OK('la imagen en base64'),
        ('C', 'Mostrar el QR con el importe y el tiempo restante (la consola lo guarda como .png)')]
    D['ECUD18'] = [
        ('C', 'Leer el QR (cámara, imagen o texto pegado)'), ('C', env('RF-18'))] + TOKEN + [ROL('CLIENTE'),
        ('D', '¿El contenido es una URL de EurekaBank o un tokenQR?', E('QR-001')),
        ('S', 'Extraer el tokenQR y buscar el cobro con su comercio'),
        ('B', 'SELECT solicitudes_qr JOIN establecimientos'), BDD,
        ('D', '¿El cobro existe? (RQ02)', E('QR-001')),
        ('D', '¿El comercio está ACTIVO? (RQ01)', E('QR-003')),
        ('D', '¿No venció (fecha_expiracion frente a la hora de la base)? (RQ12)', E('QR-002')),
        ('S', 'Calcular el estado del cobro (PENDIENTE, PAGADO o CANCELADO)'),
        ('S', 'Obtener las cuentas activas del cliente en la moneda del cobro'),
        ('B', "SELECT cuenta del cliente con estado 'ACTIVO'"),
        OK('comercio, importe, moneda, concepto, vencimiento y estado'),
        ('C', 'Mostrar el cobro, permitir pagar solo si está PENDIENTE y generar la claveIdempotencia')]
    D['ECUD19'] = [
        ('C', 'Elegir la cuenta de origen y confirmar (no se envía importe)'), ('C', env('RF-19'))] + TOKEN + [
        ROL('CLIENTE'),
        ('D', '¿Cuenta de 8 dígitos y claveIdempotencia GUID? (ECUD25)', E('DATA-001')),
        ('S', 'Iniciar la transacción EF Core Serializable y buscar la claveIdempotencia'),
        ('B', 'SELECT pagos_qr WHERE clave_idempotencia'), BDD,
        ('D', '¿Es un pago nuevo? (RN-17)', 'No: mismo comprobante', 'RESP'),
        ('S', 'Bloquear el cobro y leer su comercio'),
        ('B', 'SELECT solicitudes_qr WITH (UPDLOCK) JOIN establecimientos'),
        ('D', '¿El cobro existe? (RQ02)', E('QR-001')),
        ('D', '¿El cobro está PENDIENTE? (RQ08)', E('QR-004')),
        ('D', '¿El cobro no venció? (RQ12)', E('QR-002')),
        ('D', '¿El comercio está ACTIVO? (RQ01)', E('QR-003')),
        ('S', 'Bloquear las dos cuentas en orden de código (ECUD26)'),
        ('B', 'SELECT cuenta WITH (UPDLOCK, ROWLOCK) (menor código primero)'),
        ('D', '¿La cuenta de origen es del cliente? (RQ05)', E('CTA-001')),
        ('D', '¿Origen distinto de la cuenta del comercio?', E('MOV-003')),
        ('D', '¿Las dos cuentas están ACTIVAS? (RQ06)', E('CTA-002')),
        ('D', '¿Las dos cuentas tienen la misma moneda?', E('MOV-004')),
        ('D', '¿El saldo alcanza para el importe del cobro? (RQ03, RQ07)', E('MOV-002')),
        ('S', 'Débito 011 en el origen y crédito 012 en el comercio con el empleado 9999 (RQ09)'),
        ('B', 'UPDATE de las dos cuentas e INSERT de los movimientos 011 y 012'),
        ('S', 'Marcar el cobro PAGADO y agregar el pago con referencia GUID (RQ10)'),
        ('B', 'UPDATE solicitudes_qr e INSERT pagos_qr'),
        ('D', '¿SaveChanges y Commit correctos? (si no, Rollback)', E('SYS-001')),
        OK('el comprobante', id='RESP'),
        ('C', 'Mostrar el comprobante (la web redirige después del POST)')]
    D['ECUD20'] = [
        ('C', 'Elegir un cobro PENDIENTE y pulsar Cancelar'), ('C', env('RF-20'))] + TOKEN + [
        ('S', 'Buscar el cobro con su comercio'),
        ('B', 'SELECT solicitudes_qr JOIN establecimientos'), BDD,
        ('D', '¿El cobro existe?', E('QR-001')),
        ('D', '¿El usuario es el dueño del comercio o ADMINISTRADOR? (ECUD24)', E('AUTH-005')),
        ('D', '¿El cobro está PENDIENTE?', E('QR-004')),
        ('S', 'Cambiar el estado a CANCELADO sin borrar el registro (RQ11)'),
        ('B', "UPDATE solicitudes_qr SET estado = 'CANCELADO'"),
        OK('el cobro y su nuevo estado'),
        ('C', 'Actualizar la lista de cobros')]
    D['ECUD21'] = [
        ('C', 'Elegir un pago del historial o de los cobros'), ('C', env('RF-21'))] + TOKEN + [
        ('D', '¿Referencia con formato válido? (ECUD25)', E('DATA-001')),
        ('S', 'Buscar el pago con su cobro y su comercio'),
        ('B', 'SELECT pagos_qr JOIN solicitudes_qr y establecimientos'), BDD,
        ('D', '¿El pago existe y el usuario es el pagador, el dueño o ADMINISTRADOR? (RN-18)', E('CTA-001')),
        OK('el comprobante con la cuenta enmascarada (****0002)'),
        ('C', 'Mostrar o imprimir el comprobante')]
    D['ECUD22'] = [
        ('C', 'Elegir Historial de pagos'), ('C', env('RF-22'))] + TOKEN + [ROL('CLIENTE'),
        ('S', 'Obtener los pagos del cliente con su comercio'),
        ('B', 'SELECT pagos_qr del cliente ORDER BY fecha DESC'), BDD,
        OK('la lista de pagos (vacía si no hay)'),
        ('C', 'Mostrar el historial y abrir un comprobante si lo desea (ECUD21)')]
    D['ECUD23'] = [
        ('C', 'Elegir Cobros del comercio (opcionalmente uno de sus comercios)'), ('C', env('RF-23'))] + TOKEN + [
        ('S', 'Elegir los comercios: los del cliente dueño o, si es administrador, todos o el indicado'),
        ('B', 'SELECT establecimientos (dueño = cliente de la sesión)'), BDD,
        ('D', '¿Es ADMINISTRADOR o dueño de los comercios pedidos? (ECUD24)', E('AUTH-005')),
        ('S', 'Obtener los cobros (calculando EXPIRADO) y los pagos COMPLETADOS y sumar el total'),
        ('B', 'SELECT solicitudes_qr y pagos_qr de esos comercios'),
        OK('cantidad, total, cobros y pagos'),
        ('C', 'Mostrar los cobros y el total (puede cancelar un cobro o abrir un comprobante)')]
    # ---------------- plataforma en la nube y despliegue (RC-01 a RC-08): el actor es el operador de la nube
    RC = 'No: ECUD_RC09'
    D['ECUD_RC01'] = [
        ('C', 'Ejecutar .\\aws-bdd.ps1 login'),
        ('S', 'Ejecutar aws login y abrir el navegador'),
        ('R', 'Mostrar la página de inicio de sesión de AWS'),
        ('C', 'Iniciar sesión con la cuenta del proyecto y autorizar la CLI'),
        ('S', 'Solicitar las credenciales temporales'),
        ('B', 'Emitir credenciales temporales (us-east-2)'),
        ('D', '¿Autorización completada?', RC),
        ('R', 'Mostrar la identidad autenticada'),
        ('C', 'Continuar con los demás comandos')]
    D['ECUD_RC02'] = [
        ('C', 'Ejecutar .\\aws-bdd.ps1 estado'),
        ('S', 'aws ec2 describe-instances'), ('B', 'EC2 grupo03-puente-bdd y grupo03-iis'),
        ('S', 'aws rds describe-db-instances'), ('B', 'RDS grupo03-mssql'),
        ('D', '¿AWS respondió (credenciales y región válidas)?', RC),
        ('R', 'Mostrar cada recurso con su estado y color'),
        ('C', 'Decidir si hay que encender la base')]
    D['ECUD_RC03'] = [
        ('C', 'Ejecutar .\\aws-bdd.ps1 encender sqlserver'),
        ('S', 'Consultar el estado de la RDS'),
        ('B', 'describe-db-instances grupo03-mssql'),
        ('D', '¿La RDS está detenida?', 'No: ya encendida', 'LISTO'),
        ('S', 'Iniciar la EC2 puente y la RDS'),
        ('B', 'start-instances y start-db-instance'),
        ('D', '¿AWS aceptó el inicio?', RC),
        ('S', 'Esperar running y available (5 a 15 minutos) mostrando el avance'),
        ('B', 'EC2 running · RDS available'),
        ('R', 'Informar que la base está disponible', {'id': 'LISTO'}),
        ('C', 'Trabajar con la base (ECUD_RC04 en adelante)'),
        ('C', 'Al terminar, ejecutar .\\aws-bdd.ps1 apagar sqlserver'),
        ('S', 'Detener la RDS y la EC2 puente si no queda otra base encendida'),
        ('B', 'stop-db-instance y stop-instances'),
        ('R', 'Informar el apagado (respaldo: apagado nocturno a las 23:00, incluida grupo03-iis)'),
        ('C', 'Terminar la jornada')]
    D['ECUD_RC04'] = [
        ('C', 'Ejecutar .\\aws-bdd.ps1 tunel sqlserver en otra ventana'),
        ('S', 'Comprobar el estado de la EC2 y la RDS'),
        ('B', 'describe EC2 y RDS'),
        ('D', '¿EC2 running y RDS available?', RC),
        ('D', '¿El puerto 1434 está libre?', 'No: puerto ocupado'),
        ('S', 'Iniciar Session Manager con reenvío de puerto hacia la RDS (1433)'),
        ('B', 'Sesión SSM en la EC2 hacia el endpoint privado de la RDS'),
        ('R', 'Publicar 127.0.0.1,1434 y mostrar Waiting for connections…'),
        ('C', 'Dejar la ventana abierta mientras trabaja')]
    D['ECUD_RC05'] = [
        ('C', 'Abrir la conexión AWS SQL Server (127.0.0.1,1434, administrador)'),
        ('S', 'Conectarse por el túnel y consultar el servidor'),
        ('B', 'SELECT @@SERVERNAME, @@VERSION y GETDATE()'),
        ('D', '¿Conectado a SQL Server 2022 en la RDS?', RC),
        ('D', '¿Faltan los scripts de la versión 2?', 'No: solo verificar', 'VER'),
        ('S', 'Ejecutar 05_roles_usuarios_cliente'),
        ('B', 'usuario.rol, usuario ADMIN, usuario_cliente (BCrypt) y empleado 9999'),
        ('S', 'Ejecutar 06_pagos_qr y 07_agencias'),
        ('B', 'establecimientos, solicitudes_qr, pagos_qr y agencias con datos de prueba'),
        ('S', 'Ejecutar 04_consultas y 08_consultas_v2', {'id': 'VER'}),
        ('B', 'Conteos por tabla y cuadre de cuentas, cobros y pagos'),
        ('D', '¿El cuadre es correcto en cuentas, cobros y pagos?', 'No: avisar al grupo'),
        ('R', 'Mostrar 15 tablas y el cuadre correcto'),
        ('C', 'Dejar la base lista para el servidor')]
    puerto = '8196' if soap else '8197'
    D['ECUD_RC06'] = [
        ('C', 'Copiar conexion.json.example como conexion.json y escribir la clave de eureka'),
        ('C', 'Ejecutar la prueba de conexión'),
        ('S', 'Leer la cadena Data Source=127.0.0.1,1434; Initial Catalog=eurekabank; User ID=eureka'),
        ('S', 'Crear EurekaBankContext (UseSqlServer) y abrir la conexión'),
        ('B', 'Conectar como eureka a la base eurekabank (Encrypt=True)'),
        ('D', '¿Conexión abierta (clave y túnel correctos)?', 'No: SYS-001 / ECUD_RC09'),
        ('S', 'Consultar versión, base y hora'),
        ('B', 'SELECT @@VERSION, DB_NAME(), GETDATE()'),
        ('R', 'Mostrar SQL Server 2022, eurekabank y la hora de Ecuador'),
        ('C', 'Ejecutar el servidor con Kestrel en el puerto %s' % puerto)]
    D['ECUD_RC07'] = [
        ('C', 'Encender la EC2 grupo03-iis y conectarse por RDP'),
        ('S', 'Iniciar la instancia (aws ec2 start-instances)'),
        ('B', 'EC2 grupo03-iis running'),
        ('D', '¿La EC2 inició y responde?', RC),
        ('R', 'Abrir el escritorio remoto de Windows Server (IIS y .NET 10 Hosting Bundle)'),
        ('C', 'Publicar en Release, copiar a la EC2 y crear las aplicaciones en IIS'),
        ('S', 'dotnet publish -c Release genera las carpetas con web.config'),
        ('B', 'IIS crea un grupo de aplicaciones sin código administrado por aplicación'),
        ('S', 'Asociar el certificado al enlace HTTPS (443)'),
        ('S', 'Configurar la conexión de producción (ECUD_RC08)'),
        ('R', 'Informar las aplicaciones creadas e iniciadas en IIS'),
        ('C', 'Abrir el servicio y la web desde otro equipo'),
        ('S', 'Enviar la petición HTTPS a la EC2'),
        ('B', 'IIS inicia la aplicación ASP.NET Core'),
        ('D', '¿Responde sin HTTP 500.19 (Hosting Bundle instalado)?', 'No: HTTP 500.19'),
        ('R', 'Mostrar %s y la página de inicio de sesión de la web' %
         ('el WSDL de cada servicio' if soap else 'Swagger y la API bajo /api')),
        ('C', 'Probar el pago QR desde un celular de otra red')]
    D['ECUD_RC08'] = [
        ('C', 'Definir ConnectionStrings__Eureka en el grupo de aplicaciones de IIS'),
        ('C', 'Configurar Qr:UrlBase con la dirección HTTPS de la web publicada'),
        ('C', 'Reciclar el grupo de aplicaciones y probar el inicio de sesión'),
        ('S', 'Leer la cadena de la variable de entorno (reemplaza a conexion.json)'),
        ('D', '¿La variable existe y está bien escrita?', 'No: SYS-001 (ECUD36)'),
        ('S', 'Conectarse al endpoint privado grupo03-mssql…,1433 con el usuario eureka'),
        ('B', 'El grupo de seguridad admite el 1433 solo desde la EC2'),
        ('D', '¿La conexión no agotó el tiempo?', 'No: corregir regla 1433'),
        ('R', 'Responder OK-000 al inicio de sesión'),
        ('C', 'Cambiar Servidor:Url en la consola, el escritorio y el móvil'),
        ('C', 'Agregar la EC2 al grupo grupo03-apagado-nocturno')]
    return D


def generar(clave):
    e = ESTILOS[clave]
    soap = e == 'SOAP'
    C = {c['id']: c for c in casos(e)}
    srv = 'Servidor SOAP (CoreWCF · .NET 10)' if soap else 'Servidor REST (ASP.NET Core Web API · .NET 10)'
    base = {'CLI': 'Cliente (Consola / Escritorio / Web MVC / Móvil)', 'SRV': srv,
            'BD': 'BD eurekabank (AWS RDS SQL Server 2022)'}
    err_srv = ('Rollback (si aplica) y FaultException<ErrorServicio>' if soap else
               'Rollback (si aplica) y JSON ErrorServicio con estado HTTP')
    carpeta = AQUI / 'specs' / 'actividad' / clave
    carpeta.mkdir(parents=True, exist_ok=True)
    for f in carpeta.glob('*.txt'):
        f.unlink()
    rc_srv = {'ECUD_RC05': 'SSMS / DBeaver (cliente SQL)',
              'ECUD_RC06': 'Servidor .NET 10 (EF Core · EurekaBankContext)',
              'ECUD_RC07': 'Equipo del operador (AWS CLI · dotnet · RDP)',
              'ECUD_RC08': 'Aplicación publicada en IIS'}
    rc_bd = {'ECUD_RC05': 'RDS SQL Server 2022 (eurekabank)',
             'ECUD_RC06': 'RDS SQL Server 2022 (túnel 127.0.0.1,1434)',
             'ECUD_RC07': 'EC2 grupo03-iis (Windows Server · IIS)',
             'ECUD_RC08': 'RDS grupo03-mssql (endpoint privado)'}
    rc_err = {'ECUD_RC05': 'El cliente SQL muestra el error (ECUD_RC09)',
              'ECUD_RC06': 'La prueba muestra el error de conexión',
              'ECUD_RC07': 'AWS o IIS muestran el error (ECUD_RC09; 500.19: instalar el Hosting Bundle)',
              'ECUD_RC08': 'La aplicación responde SYS-001 y lo registra con ILogger'}
    for ident, pasos in definir(e).items():
        c = C[ident]
        calles, e_srv, e_cli = dict(base), err_srv, 'Mostrar el mensaje de error con su código'
        if ident == 'ECUD2':
            e_cli = 'Borrar el token local y volver al inicio de sesión'
        if ident in ('ECUD9', 'ECUD10'):
            calles['EXT'] = 'Frankfurter (API de tasas)'
        if ident in ('ECUD12', 'ECUD13'):
            calles['EXT'] = 'OSRM (API de rutas)'
        if ident.startswith('ECUD_RC'):
            calles = {'CLI': OPERADOR,
                      'SRV': rc_srv.get(ident, 'aws-bdd.ps1 · AWS CLI'),
                      'BD': rc_bd.get(ident, 'AWS (EC2 · RDS · SSM)')}
            e_srv = rc_err.get(ident, 'aws-bdd.ps1 muestra la causa y el comando que la resuelve (ECUD_RC09)')
            e_cli = 'Aplicar la acción indicada y repetir el paso'
        titulo = 'DA%s: %s' % (ident.replace('ECUD_', '_').replace('ECUD', ''), c['nombre'])
        nombre = diagrama(ident, c['nombre']).replace('CU_', 'DA_', 1)
        (carpeta / (nombre + '.txt')).write_text(construir(titulo, pasos, calles, e_srv, e_cli), encoding='utf8')
    print(clave, len(list(carpeta.glob('*.txt'))), 'specs en', carpeta)


if __name__ == '__main__':
    for k in ESTILOS:
        generar(k)
