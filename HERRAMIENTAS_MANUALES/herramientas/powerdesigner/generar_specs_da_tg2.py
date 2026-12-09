"""Genera specs/actividad/<TG21|TG23>/DA_*.txt (UTF-8) para da_detalle.vbs: los diagramas de actividad de EurekaBank v2
con BDD en la nube (TG.2.1 SOAP Java y TG.2.3 REST Java), uno por caso principal del ECUD de TG.2: ECUD1-ECUD19 y la
plataforma en la nube ECUD_RC01-RC06. Los incluidos y extendidos no tienen diagrama propio: aparecen dentro de cada
flujo como decisiones (ECUD20 token y rol, ECUD21 datos, ECUD22 transacción, ECUD23 servicio externo) y ramas de error
(ECUD24-ECUD31).

Los flujos siguen el ECUD (uml_tg2/ecud_tg2.py); las operaciones y los códigos de error, con su estado HTTP, salen del
ERS (uml_tg2/ers_tg2.py). En SOAP el error es un SOAP Fault con ErrorServicio; en REST, un JSON con su estado HTTP.

Cada caso es una lista de pasos que se ubican solos en la cuadrícula (la misma técnica que generar_specs_da_ex.py):
  ('C', texto)                     acción del cliente (o del administrador en los RC)
  ('S', texto) / ('R', texto)      acción del servidor / respuesta que recibe el cliente en el paso 'C' siguiente
  ('D', texto, 'No: COD')          decisión; el "No" va al nodo de error
  ('D', texto, etiqueta, id)       decisión cuyo "No" salta al paso con ese id (no es un error)
  ('B', texto) / ('K', texto)      acción en la base de datos (o AWS) / en la API externa, junto al paso de servidor
Un paso puede terminar con {'id': 'X'}. El nombre del archivo es el del caso de uso con DA_ en lugar de CU_.

uso: python -X utf8 generar_specs_da_tg2.py            (TG21 y TG23)
"""
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI.parent / 'uml_tg2'))
from ecud_tg2 import casos, diagrama  # noqa: E402
from ers_tg2 import CODIGOS, OPERACIONES  # noqa: E402

ESTILOS = {'TG21': 'SOAP', 'TG23': 'REST'}
HTTP = {c[0]: c[2] for c in CODIGOS}
ANCHO = {'CLI': 18000, 'SRV': 34000, 'BD': 17000, 'EXT': 17000}
TAM = {'C': (15000, 4400), 'S': (15000, 3600), 'R': (15000, 3600), 'F': (12000, 3600), 'B': (14000, 3600),
       'K': (14000, 3600), 'D': (20000, 4400)}


def y(fila):
    return 12000 - 5300 * fila


def construir(titulo, pasos, calles, error_srv, error_cli):
    """calles: {'CLI', 'SRV', 'BD', 'EXT'} -> nombre del carril; BD y EXT solo si el caso los usa."""
    usados = ['CLI', 'SRV'] + [c for c, t in (('BD', 'B'), ('EXT', 'K')) if any(p[0] == t for p in pasos)]
    x0, lim = -30000, {}
    for c in usados:
        lim[c] = (x0, x0 + ANCHO[c]); x0 += ANCHO[c]
    cx = {'CLI': sum(lim['CLI']) // 2, 'F': lim['SRV'][0] + 7500, 'M': lim['SRV'][0] + 22000}
    for c in ('BD', 'EXT'):
        if c in lim:
            cx[c] = sum(lim[c]) // 2
    desvio = cx['M'] - 11000     # saltos que no son error: por la izquierda, sin cruzar las flechas a la BD o la API
    nodos, flujos, ids, saltos, pendientes = [], [], {}, [], []
    st = {'fila': 0, 'n': 0, 'bloques': 0}

    def nodo(tipo, col, f, txt=''):
        st['n'] += 1
        cod = 'N%d' % st['n']
        nodos.append((tipo, cod, col, f, txt))
        return cod

    def cerrar_bloque():
        if not pendientes:
            return
        st['fila'] += 1; st['bloques'] += 1
        # PowerDesigner no admite dos actividades con el mismo nombre en un modelo
        suf = '' if st['bloques'] == 1 else ' (%d.ª petición)' % st['bloques']
        f = nodo('F', 'F', st['fila'], error_srv + suf)
        ce = nodo('CE', 'CLI', st['fila'], error_cli + suf)
        fin = nodo('FIN', 'CLI', st['fila'] + 1)
        for d, et in pendientes:
            flujos.append((d, f, et, 'h'))
        flujos.extend([(f, ce, "", None), (ce, fin, "", None)])
        pendientes.clear(); st['fila'] += 1

    prev, prev_t = nodo('INI', 'CLI', 0), 'INI'
    for p in pasos:
        tipo, txt = p[0], p[1]
        extra = p[-1] if isinstance(p[-1], dict) else {}
        if tipo == 'C':
            cerrar_bloque(); st['fila'] += 1
            cod = nodo('C', 'CLI', st['fila'], txt)
        elif tipo in ('S', 'R'):
            if prev_t != 'C':
                st['fila'] += 1
            cod = nodo(tipo, 'M', st['fila'], txt)
        elif tipo == 'D':
            st['fila'] += 1
            cod = nodo('D', 'M', st['fila'], txt)
            destino = p[3] if len(p) > 3 and isinstance(p[3], str) else None
            (saltos.append((cod, destino, p[2])) if destino else pendientes.append((cod, p[2])))
        elif tipo in ('B', 'K'):
            assert prev_t in ('S', 'C', 'D', 'R'), 'B/K después de B/K se superponen: %s' % txt
            cod = nodo(tipo, 'BD' if tipo == 'B' else 'EXT', st['fila'], txt)
        if 'id' in extra:
            ids[extra['id']] = cod
        flujos.append((prev, cod, 'Sí' if prev_t == 'D' else '', None))
        prev, prev_t = cod, tipo
    cerrar_bloque()
    st['fila'] += 1
    fin = nodo('FIN', 'CLI', st['fila']); flujos.append((prev, fin, '', None))
    for d, destino, et in saltos:
        flujos.append((d, ids[destino], et, 'salto'))

    fila = st['fila']
    out = ['# ' + titulo, 'AREA|%d|%d' % (y(0) + 3000, y(fila) - 2500)]
    out += ['CALLE|%s|%s|%d|%d' % (c, calles[c], lim[c][0], lim[c][1]) for c in usados]
    pos, calle = {}, {'CLI': 'CLI', 'F': 'SRV', 'M': 'SRV', 'BD': 'BD', 'EXT': 'EXT'}
    for tipo, cod, col, f, txt in nodos:
        pos[cod] = (tipo, cx[col], y(f))
        if tipo in ('INI', 'FIN'):
            out.append('%s|%s|%s|%d|%d' % (tipo, cod, calle[col], cx[col], y(f)))
        else:
            w, h = TAM['C' if tipo == 'CE' else tipo]
            out.append('%s|%s|%s|%d|%d|%d|%d|%s' % ('DEC' if tipo == 'D' else 'ACT', cod, calle[col], cx[col], y(f), w, h, txt))
    filas_srv = {pos[cod][2] for _, cod, col, _, _ in nodos if col == 'M'}
    for o, d, et, modo in flujos:
        to, xo, yo = pos[o]; td, xd, yd = pos[d]; pts = ''
        if modo == 'salto':
            pts = '%d,%d;%d,%d' % (desvio, yo, desvio, yd)
        elif to in ('B', 'K') and xo != xd:
            pts = '%d,%d;%d,%d' % (xo, yo - 2650, xd, yo - 2650)   # regreso de la BD o la API por el hueco entre filas
        elif td == 'C' and to in ('R', 'S') and xo != xd and yd in filas_srv:
            # el paso del cliente tiene al lado la acción del servidor que dispara: bajar por el hueco entre filas
            pts = '%d,%d;%d,%d' % (xo, yd + 2650, xd, yd + 2650)
        elif xo != xd and yo != yd:
            pts = '%d,%d' % (xd, yo) if to == 'D' else '%d,%d' % (xo, yd)
        out.append('FLU|%s|%s|%s|%s' % (o, d, et, pts))
    return '\n'.join(out) + '\n'


# ---------------------------------------------------------------------------------------------------------------
def definir(e):
    soap = e == 'SOAP'

    def env(rf, i=0, sin_token=False):
        o = [x for x in OPERACIONES if x[0] == rf][i]
        if soap:
            t = 'Invocar %s.%s(%s)' % (o[1], o[2], '' if o[3] == '—' else o[3])
            return t + ('' if sin_token else ' con el <token> SOAP')
        t = 'Enviar %s /api%s' % (o[4], o[5])
        return t + ('' if sin_token else ' con Authorization: Bearer')

    def E(*cods):
        return 'No: ' + ' / '.join(c if soap else '%s · %s' % (c, HTTP[c]) for c in cods)

    TOKEN = [('S', 'ManejadorAutenticacion (SOAPHandler) lee el <token>' if soap else
              'Filtro de autenticación (@Protegido) lee Authorization: Bearer'),
             ('D', '¿Token válido y vigente (30 min)? (ECUD20)', E('AUTH-003'))]

    def ROL(r):
        return ('D', '¿El rol de la sesión es %s? (ServicioAutorizacion)' % r, E('AUTH-005'))
    BDD = ('D', '¿Base de datos disponible (RDS por el túnel)?', E('SYS-001'))

    def OK(txt):
        return ('R', ('Responder RespuestaDto OK-000 con ' if soap else 'Responder 200 con RespuestaDto OK-000 y ') + txt)

    D = {}
    # ---------------- funciones anteriores (RF-01 a RF-07)
    D['ECUD1'] = [
        ('C', 'Elegir el tipo (Cajero / Cliente) y escribir usuario y clave'),
        ('C', env('RF-01', sin_token=True)),
        ('S', 'ServicioAutenticacion recibe tipo, usuario, clave y equipo'),
        ('D', '¿Datos completos y tipo CAJERO o CLIENTE?', E('DATA-001')),
        ('S', 'Buscar el usuario según el tipo: usuario (SHA-256) o usuario_cliente (BCrypt)'),
        ('B', 'SELECT usuario o usuario_cliente'), BDD,
        ('D', '¿El cliente no está bloqueado (menos de 5 fallos)?', E('AUTH-004')),
        ('D', '¿Clave correcta? (si no, suma un fallo al cliente)', E('AUTH-001')),
        ('D', '¿Usuario ACTIVO?', E('AUTH-002')),
        ('S', 'Registrar el acceso y reiniciar el contador de fallos'),
        ('B', 'INSERT logsession (cajero) o UPDATE ultimo_acceso (cliente)'),
        ('S', 'Generar el token de 30 minutos con el rol'),
        OK('token, expiración, rol y datos del usuario'),
        ('C', 'Guardar el token y mostrar el menú del rol')]
    D['ECUD2'] = [
        ('C', 'Elegir Cerrar sesión'), ('C', env('RF-02'))] + TOKEN + [
        ('S', 'Eliminar la sesión del token'),
        ('B', 'UPDATE logsession con la fecha de salida (cajero)'),
        OK('la confirmación'),
        ('C', 'Borrar el token y mostrar el inicio de sesión')]
    D['ECUD3'] = [
        ('C', 'Escribir la cuenta (el cliente la elige de las suyas)'), ('C', env('RF-03'))] + TOKEN + [
        ('D', '¿Código de cuenta de 8 dígitos? (ECUD21)', E('DATA-001')),
        ('S', 'ServicioCuenta busca la cuenta con titular, moneda y sucursal'),
        ('B', 'SELECT cuenta JOIN cliente, moneda y sucursal'), BDD,
        ('D', '¿La cuenta existe y, si opera un cliente, es suya?', E('CTA-001')),
        OK('titular, moneda, saldo y estado'),
        ('C', 'Mostrar los datos de la cuenta')]
    D['ECUD4'] = [
        ('C', 'Indicar la cuenta'), ('C', env('RF-04'))] + TOKEN + [
        ('D', '¿Código de cuenta de 8 dígitos? (ECUD21)', E('DATA-001')),
        ('S', 'ServicioCuenta verifica la cuenta (propia si opera un cliente)'),
        ('B', 'SELECT cuenta'), BDD,
        ('D', '¿La cuenta existe y, si opera un cliente, es suya?', E('CTA-001')),
        ('S', 'Obtener los movimientos del más reciente al más antiguo'),
        ('B', 'SELECT movimiento ORDER BY fecha DESC'),
        OK('la lista de movimientos (vacía si no hay)'),
        ('C', 'Mostrar los movimientos con icono, signo y color')]

    def deposito_retiro(rf, tipo_mov, saldo):
        pasos = [
            ('C', 'Escribir la cuenta y el importe y confirmar'), ('C', env(rf))] + TOKEN + [ROL('CAJERO'),
            ('D', '¿Cuenta de 8 dígitos? (ECUD21)', E('DATA-001')),
            ('D', '¿Importe mayor que cero con 2 decimales como máximo?', E('MOV-001')),
            ('S', 'Iniciar la transacción JDBC y bloquear la cuenta (ECUD22)'),
            ('B', 'SELECT cuenta … FOR UPDATE'), BDD,
            ('D', '¿La cuenta existe?', E('CTA-001')),
            ('D', '¿La cuenta está ACTIVA?', E('CTA-002'))]
        if saldo:
            pasos.append(('D', '¿El saldo alcanza para el retiro?', E('MOV-002')))
        return pasos + [
            ('S', 'Actualizar saldo y contador e insertar el movimiento %s con el cajero' % tipo_mov),
            ('B', 'UPDATE cuenta e INSERT movimiento %s' % tipo_mov),
            ('S', 'Confirmar la transacción (commit)'),
            OK('el nuevo saldo y el número de movimiento'),
            ('C', 'Mostrar el comprobante')]
    D['ECUD5'] = deposito_retiro('RF-05', '003', False)
    D['ECUD6'] = deposito_retiro('RF-06', '004', True)
    D['ECUD7'] = [
        ('C', 'Indicar cuenta de origen, cuenta de destino e importe y confirmar'), ('C', env('RF-07'))] + TOKEN + [
        ('D', '¿Cuentas de 8 dígitos? (ECUD21)', E('DATA-001')),
        ('D', '¿Importe mayor que cero con 2 decimales como máximo?', E('MOV-001')),
        ('D', '¿Origen distinto del destino?', E('MOV-003')),
        ('S', 'Iniciar la transacción y bloquear las dos cuentas en orden de código (ECUD22)'),
        ('B', 'SELECT cuenta … FOR UPDATE (menor código primero)'), BDD,
        ('D', '¿Las cuentas existen y, si opera un cliente, el origen es suyo?', E('CTA-001')),
        ('D', '¿Las dos cuentas están ACTIVAS?', E('CTA-002')),
        ('D', '¿Las dos cuentas tienen la misma moneda?', E('MOV-004')),
        ('D', '¿El saldo de origen alcanza?', E('MOV-002')),
        ('S', 'Actualizar los dos saldos e insertar 009 (origen) y 008 (destino) con el cajero o el 9999'),
        ('B', 'UPDATE de las dos cuentas e INSERT de los dos movimientos'),
        ('S', 'Confirmar la transacción (commit); ante cualquier error, rollback'),
        OK('el saldo de origen y los números de movimiento'),
        ('C', 'Mostrar el comprobante')]
    # ---------------- funciones nuevas (RF-08 a RF-19)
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
        ('D', '¿Monedas ISO 4217 admitidas?', E('CNV-001')),
        ('D', '¿Las monedas son distintas?', 'No: mismo importe', 'RESP'),
        ('D', '¿Falta la tasa en la caché de 30 minutos? (ECUD23)', 'No: tasa en caché', 'CALC'),
        ('S', 'FrankfurterClient pide la tasa (10 s para conectar, 15 s por petición)'),
        ('K', 'GET /latest?from=&to= (Frankfurter)'),
        ('D', '¿Frankfurter respondió o hay una tasa anterior (con aviso)?', E('EXT-001')),
        ('S', 'Guardar la tasa en la caché'),
        ('S', 'Calcular importe × tasa con 2 decimales (HALF_UP)', {'id': 'CALC'}),
        ('R', ('Responder RespuestaDto OK-000 con ' if soap else 'Responder 200 con RespuestaDto OK-000 y ') +
         'importe convertido, tasa, fecha y aviso', {'id': 'RESP'}),
        ('C', 'Mostrar el resultado de la conversión')]
    D['ECUD10'] = [
        ('C', 'Elegir la moneda de destino'), ('C', env('RF-10'))] + TOKEN + [ROL('CLIENTE'),
        ('D', '¿Moneda ISO 4217 admitida?', E('CNV-001')),
        ('S', 'Obtener las cuentas del cliente'),
        ('B', 'SELECT cuenta del cliente'), BDD,
        ('S', 'Por cada moneda distinta, FrankfurterClient obtiene la tasa (caché de 30 min)'),
        ('K', 'GET /latest (Frankfurter)'),
        ('D', '¿Se obtuvieron todas las tasas?', 'No: sin convertir (aviso)', 'RESP'),
        ('S', 'Calcular el equivalente de cada saldo'),
        ('R', ('Responder RespuestaDto OK-000 con ' if soap else 'Responder 200 con RespuestaDto OK-000 y ') +
         'saldos, tasas y equivalentes', {'id': 'RESP'}),
        ('C', 'Mostrar la tabla de saldos y equivalentes')]
    D['ECUD11'] = [
        ('C', 'Elegir Agencias'), ('C', env('RF-11'))] + TOKEN + [
        ('S', 'Obtener las agencias ACTIVAS'),
        ('B', "SELECT agencias WHERE estado = 'ACTIVA'"), BDD,
        ('S', 'Descartar las agencias con coordenadas inválidas (se registran en el log)'),
        OK('la lista de agencias'),
        ('C', 'Dibujar los marcadores sobre OpenStreetMap (la consola muestra una tabla)')]
    D['ECUD12'] = [
        ('C', 'Elegir una agencia e indicar la ubicación (GPS, navegador o a mano)'), ('C', env('RF-12'))] + TOKEN + [
        ('D', '¿Latitud y longitud dentro de rango? (ECUD21)', E('DATA-001')),
        ('S', 'Buscar la agencia'),
        ('B', 'SELECT agencias WHERE codigo'), BDD,
        ('D', '¿La agencia existe y está ACTIVA?', E('AGE-001')),
        ('S', 'OsrmClient pide las rutas con alternativas (ECUD23)'),
        ('K', 'GET /route/v1/driving/…?alternatives=true (OSRM)'),
        ('D', '¿OSRM respondió a tiempo?', E('EXT-002')),
        ('S', 'Marcar la más rápida (menor duración) y la más corta (menor distancia)'),
        OK('distancia, duración, geometría y pasos de cada ruta'),
        ('C', 'Dibujar la ruta en el mapa (la consola lista los pasos)')]
    D['ECUD13'] = [
        ('C', 'Abrir Comercios y QR'), ('C', env('RF-13', 0))] + TOKEN + [ROL('CAJERO'),
        ('S', 'Listar los comercios con su cuenta receptora y sus QR'),
        ('B', 'SELECT establecimientos y codigos_qr'), BDD,
        OK('los comercios y sus QR'),
        ('C', 'Pulsar Generar QR en un comercio'), ('C', env('RF-13', 1)),
        ('S', 'ServicioPagoQR busca el comercio'),
        ('B', 'SELECT establecimientos WHERE id'),
        ('D', '¿El comercio está ACTIVO?', E('QR-003')),
        ('S', 'Generar un token UUID y guardar el QR ACTIVO'),
        ('B', 'INSERT codigos_qr'),
        OK('el QR generado'),
        ('C', 'Actualizar la lista (para activar o desactivar un QR: %s)' %
         ('PagoQRWS.cambiarEstadoQR' if soap else 'PUT /api/qr/{idQr}/estado'))]
    D['ECUD14'] = [
        ('C', 'Elegir Ver QR de un comercio'), ('C', env('RF-14'))] + TOKEN + [ROL('CAJERO'),
        ('S', 'Buscar el código QR'),
        ('B', 'SELECT codigos_qr WHERE id'), BDD,
        ('D', '¿El QR existe y está ACTIVO?', E('QR-001')),
        ('S', 'GeneradorQR (ZXing) crea el PNG de 300 × 300 con EUREKABANK|PAY|<token>'),
        ('S', 'Codificar la imagen en base64'),
        OK('la imagen en base64'),
        ('C', 'Mostrar la imagen (la consola la guarda como .png)')]
    D['ECUD15'] = [
        ('C', 'Leer el QR (cámara, imagen o token pegado)'), ('C', env('RF-15'))] + TOKEN + [ROL('CLIENTE'),
        ('D', '¿Texto con el formato EUREKABANK|PAY|<uuid> o un UUID?', E('DATA-001')),
        ('S', 'Buscar el QR y su comercio'),
        ('B', 'SELECT codigos_qr JOIN establecimientos'), BDD,
        ('D', '¿El QR existe?', E('QR-001')),
        ('D', '¿El QR está ACTIVO y no expiró?', E('QR-002')),
        ('D', '¿El comercio está ACTIVO?', E('QR-003')),
        ('S', 'Obtener las cuentas propias activas del cliente'),
        ('B', "SELECT cuenta del cliente con estado 'ACTIVO'"),
        OK('comercio, RUC, moneda de cobro y cuentas propias'),
        ('C', 'Mostrar el comercio y generar la claveIdempotencia del intento')]
    D['ECUD16'] = [
        ('C', 'Elegir la cuenta de origen, escribir el importe y confirmar'), ('C', env('RF-16'))] + TOKEN + [
        ROL('CLIENTE'),
        ('D', '¿Importe y claveIdempotencia (UUID) válidos?', E('DATA-001', 'MOV-001')),
        ('S', 'ServicioPagoQR inicia la transacción JDBC y busca la claveIdempotencia'),
        ('B', 'SELECT pagos WHERE clave_idempotencia'), BDD,
        ('D', '¿Es un pago nuevo?', 'No: mismo comprobante', 'RESP'),
        ('S', 'Validar de nuevo el QR y el comercio'),
        ('B', 'SELECT codigos_qr JOIN establecimientos'),
        ('D', '¿QR válido y vigente y comercio ACTIVO?', E('QR-001', 'QR-002', 'QR-003')),
        ('S', 'Bloquear las dos cuentas en orden de código (ECUD22)'),
        ('B', 'SELECT cuenta … FOR UPDATE (menor código primero)'),
        ('D', '¿Origen propio, ACTIVO y distinto del comercio?', E('CTA-001', 'MOV-003')),
        ('D', '¿Las dos cuentas tienen la misma moneda?', E('MOV-004')),
        ('D', '¿El saldo de origen alcanza?', E('MOV-002')),
        ('S', 'Débito 011 en el origen y crédito 012 en el comercio con el empleado 9999'),
        ('B', 'UPDATE de las dos cuentas e INSERT de los movimientos 011 y 012'),
        ('S', 'Insertar el pago COMPLETADO (PQR-aaaammdd-xxxxxx) y confirmar (commit)'),
        ('B', 'INSERT pagos'),
        ('D', '¿Se confirmó la transacción? (si no, rollback)', E('SYS-001')),
        ('R', ('Responder RespuestaDto OK-000 con ' if soap else 'Responder 200 con RespuestaDto OK-000 y ') +
         'el comprobante', {'id': 'RESP'}),
        ('C', 'Mostrar el comprobante (la web redirige después del POST)')]
    D['ECUD17'] = [
        ('C', 'Elegir un pago del historial'), ('C', env('RF-17'))] + TOKEN + [ROL('CLIENTE'),
        ('S', 'Buscar el pago con su comercio'),
        ('B', 'SELECT pagos JOIN establecimientos WHERE referencia'), BDD,
        ('D', '¿El pago existe y es del cliente de la sesión?', E('DATA-001')),
        OK('el comprobante con la cuenta enmascarada (****0002)'),
        ('C', 'Mostrar o imprimir el comprobante')]
    D['ECUD18'] = [
        ('C', 'Elegir Historial de pagos'), ('C', env('RF-18'))] + TOKEN + [ROL('CLIENTE'),
        ('S', 'Obtener los pagos del cliente con su comercio'),
        ('B', 'SELECT pagos del cliente ORDER BY fecha DESC'), BDD,
        OK('la lista de pagos (vacía si no hay)'),
        ('C', 'Mostrar el historial y abrir un comprobante si lo desea')]
    D['ECUD19'] = [
        ('C', 'Elegir Cobros recibidos'), ('C', env('RF-19'))] + TOKEN + [
        ('S', 'Elegir los comercios: todos si es cajero; los del cliente si es dueño'),
        ('B', 'SELECT establecimientos (cuenta receptora del cliente)'), BDD,
        ('S', 'Obtener los pagos COMPLETADOS de esos comercios y sumar el total'),
        ('B', "SELECT pagos WHERE estado = 'COMPLETADO'"),
        OK('los cobros y el total (vacío si no tiene comercio)'),
        ('C', 'Mostrar los cobros y el total por comercio')]
    # ---------------- plataforma en la nube (RC-01 a RC-06): el actor es el administrador
    RC = 'No: ECUD_RC07'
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
        ('S', 'aws ec2 describe-instances'), ('B', 'EC2 grupo03-puente-bdd'),
        ('S', 'aws rds describe-db-instances'), ('B', 'RDS grupo03-mysql'),
        ('D', '¿AWS respondió (credenciales y región válidas)?', RC),
        ('R', 'Mostrar cada recurso con su estado y color'),
        ('C', 'Decidir si hay que encender la base')]
    D['ECUD_RC03'] = [
        ('C', 'Ejecutar .\\aws-bdd.ps1 encender mysql'),
        ('S', 'Consultar el estado de la RDS'),
        ('B', 'describe-db-instances grupo03-mysql'),
        ('D', '¿La RDS está detenida?', 'No: ya encendida', 'LISTO'),
        ('S', 'Iniciar la EC2 puente y la RDS'),
        ('B', 'start-instances y start-db-instance'),
        ('D', '¿AWS aceptó el inicio?', RC),
        ('S', 'Esperar running y available (5 a 15 minutos) mostrando el avance'),
        ('B', 'EC2 running · RDS available'),
        ('R', 'Informar que la base está disponible', {'id': 'LISTO'}),
        ('C', 'Trabajar con la base (ECUD_RC04 en adelante)'),
        ('C', 'Al terminar, ejecutar .\\aws-bdd.ps1 apagar mysql'),
        ('S', 'Detener la RDS y la EC2 si no queda otra base encendida'),
        ('B', 'stop-db-instance y stop-instances'),
        ('R', 'Informar el apagado (respaldo: apagado nocturno a las 23:00)'),
        ('C', 'Terminar la jornada')]
    D['ECUD_RC04'] = [
        ('C', 'Ejecutar .\\aws-bdd.ps1 tunel mysql en otra ventana'),
        ('S', 'Comprobar el estado de la EC2 y la RDS'),
        ('B', 'describe EC2 y RDS'),
        ('D', '¿EC2 running y RDS available?', RC),
        ('D', '¿El puerto 3307 está libre?', 'No: puerto ocupado'),
        ('S', 'Iniciar Session Manager con reenvío de puerto hacia la RDS (3306)'),
        ('B', 'Sesión SSM en la EC2 hacia el endpoint privado de la RDS'),
        ('R', 'Publicar 127.0.0.1:3307 y mostrar Waiting for connections…'),
        ('C', 'Dejar la ventana abierta mientras trabaja')]
    D['ECUD_RC05'] = [
        ('C', 'Abrir la conexión AWS MySQL en DBeaver (127.0.0.1:3307, admin)'),
        ('S', 'Conectarse por el túnel y consultar el servidor'),
        ('B', 'SELECT @@hostname, VERSION() y zona horaria'),
        ('D', '¿Conectado a MySQL 8.4 en la RDS?', RC),
        ('D', '¿Hay que cargar la base (no está cargada)?', 'No: solo verificar', 'VER'),
        ('S', 'Ejecutar 01_crea_bd, 02_carga_datos y 03_usuario_app'),
        ('B', 'CREATE DATABASE, 10 tablas, datos semilla y usuario eureka'),
        ('S', 'Ejecutar 05_usuarios_cliente, 06_pagos_qr y 07_agencias (idempotentes)'),
        ('B', 'usuario_cliente, establecimientos, codigos_qr, pagos y agencias'),
        ('S', 'Ejecutar 04_consultas', {'id': 'VER'}),
        ('B', 'Conteos por tabla y cuadre de saldos y contadores'),
        ('D', '¿ok_saldo = 1 y ok_contador = 1 en todas las cuentas?', 'No: recargar 01–07'),
        ('R', 'Mostrar 15 tablas y el cuadre correcto'),
        ('C', 'Dejar la base lista para el servidor')]
    D['ECUD_RC06'] = [
        ('C', 'Copiar db.properties.example a db.properties y escribir la clave de eureka'),
        ('C', 'Ejecutar la prueba PruebaConexion'),
        ('S', 'Leer db.url (127.0.0.1:3307), db.usuario y db.clave'),
        ('S', 'Crear el pool HikariCP y abrir una conexión'),
        ('B', 'Conectar como eureka a la base eurekabank'),
        ('D', '¿Conexión abierta (clave y túnel correctos)?', 'No: SYS-001 / ECUD_RC07'),
        ('S', 'Consultar versión, base y hora'),
        ('B', 'SELECT VERSION(), DATABASE(), NOW()'),
        ('R', 'Mostrar MySQL 8.4, eurekabank y la hora de Ecuador'),
        ('C', 'Desplegar el servidor en Payara 7')]
    return D


def generar(clave):
    e = ESTILOS[clave]
    soap = e == 'SOAP'
    C = {c['id']: c for c in casos(e)}
    srv = 'Servidor SOAP (Payara 7 / JAX-WS)' if soap else 'Servidor REST (Payara 7 / Jakarta REST)'
    base = {'CLI': 'Cliente (Consola / Escritorio / Web / Móvil)', 'SRV': srv,
            'BD': 'BD eurekabank (AWS RDS MySQL 8.4)'}
    err_srv = ('Rollback (si aplica) y SOAP Fault con ErrorServicio' if soap else
               'Rollback (si aplica) y JSON ErrorServicio con estado HTTP')
    carpeta = AQUI / 'specs' / 'actividad' / clave
    carpeta.mkdir(parents=True, exist_ok=True)
    for f in carpeta.glob('*.txt'):
        f.unlink()
    for ident, pasos in definir(e).items():
        c = C[ident]
        calles, e_srv, e_cli = dict(base), err_srv, 'Mostrar el mensaje de error con su código'
        if ident == 'ECUD2':
            e_cli = 'Borrar el token local y volver al inicio de sesión'
        if ident in ('ECUD9', 'ECUD10'):
            calles['EXT'] = 'Frankfurter (API de tasas)'
        if ident == 'ECUD12':
            calles['EXT'] = 'OSRM (API de rutas)'
        if ident.startswith('ECUD_RC'):
            calles = {'CLI': 'Administrador de la plataforma',
                      'SRV': {'ECUD_RC05': 'DBeaver (cliente SQL)',
                              'ECUD_RC06': 'Servidor Java (PruebaConexion · HikariCP)'}.get(ident, 'aws-bdd.ps1 · AWS CLI'),
                      'BD': {'ECUD_RC05': 'RDS MySQL 8.4 (eurekabank)',
                             'ECUD_RC06': 'RDS MySQL 8.4 (túnel 127.0.0.1:3307)'}.get(ident, 'AWS (EC2 · RDS · SSM)')}
            e_srv = {'ECUD_RC05': 'DBeaver muestra el error (ECUD_RC07)',
                     'ECUD_RC06': 'PruebaConexion muestra el error de conexión'}.get(
                         ident, 'aws-bdd.ps1 muestra la causa y el comando que la resuelve (ECUD_RC07)')
            e_cli = 'Aplicar la acción indicada y repetir el comando'
        titulo = 'DA%s: %s' % (ident.replace('ECUD_', '_').replace('ECUD', ''), c['nombre'])
        nombre = diagrama(ident, c['nombre']).replace('CU_', 'DA_', 1)
        (carpeta / (nombre + '.txt')).write_text(construir(titulo, pasos, calles, e_srv, e_cli), encoding='utf8')
    print(clave, len(list(carpeta.glob('*.txt'))), 'specs en', carpeta)


if __name__ == '__main__':
    for k in ESTILOS:
        generar(k)
