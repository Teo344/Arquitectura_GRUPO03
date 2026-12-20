"""Genera specs/actividad/PG21/DA_*.txt para da_detalle.vbs: un diagrama de actividad por caso principal del ECUD de
pg2.1 TicketPremium FIFA 2026 (ECUD1-ECUD15). Los incluidos (ECUD16 token y rol, ECUD17 clave de API) y los extendidos
(ECUD18-ECUD21) aparecen como decisiones y ramas de error dentro de cada flujo, con su código y estado HTTP.

Reutiliza construir() de generar_specs_da_tg2.py (mismo formato de pasos: C cliente, S servidor, R respuesta,
D decisión, B base de datos, K sistema externo). Como construir() tiene un solo carril externo, ese carril nombra los
sistemas que usa cada caso. En ECUD11-15 el "cliente" es el servidor de TicketPremium y el servidor es la FIFA o el
banco. Flujos: uml_pg21/ecud_pg21.py; códigos: uml_pg21/ers_pg21.py; clases: pg2.1/04. SERVIDOR.

uso: py -3.15 -X utf8 generar_specs_da_pg21.py
"""
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI.parent / 'uml_pg21'))
from ecud_pg21 import casos, diagrama  # noqa: E402
from ers_pg21 import CODIGOS  # noqa: E402
from generar_specs_da_tg2 import construir  # noqa: E402

HTTP = {c[0]: c[2] for c in CODIGOS}


def E(*cods):
    """'No: FAC-002/006 · 400': compacto, porque una etiqueta 'No:' larga tapa el rombo."""
    grupos = {}
    for c in cods:
        pre, num = c.rsplit('-', 1)
        grupos.setdefault(pre, []).append(num)
    http = '/'.join(dict.fromkeys(HTTP[c] for c in cods))
    return 'No: %s · %s' % (', '.join('%s-%s' % (k, '/'.join(v)) for k, v in grupos.items()), http)


def OK(txt):
    return ('R', 'Responder 200 con RespuestaDto OK-000 y ' + txt)


TOKEN = [('S', 'ManejadorAutenticacion (@Protegido) lee Authorization: Bearer'),
         ('D', '¿Token válido y vigente (30 min)? (ECUD16)', E('AUTH-003'))]
ADMIN = ('D', '¿El rol de la sesión es ADMIN? (ECUD16)', E('AUTH-005'))
CLAVE_API = [('S', 'FiltroClaveApi lee la cabecera X-Clave-Api'),
             ('D', '¿Clave de API correcta? (ECUD17)', E('API-001'))]
BDD = ('D', '¿Base de datos disponible?', E('SYS-001'))


def definir():
    D = {}
    # ---------------- TicketPremium (RF-01 a RF-10)
    D['ECUD1'] = [
        ('C', 'Escribir usuario (cédula o correo) y clave'),
        ('C', 'Enviar POST /api/autenticacion/login'),
        ('S', 'AutenticacionRecurso pasa la solicitud a ServicioAutenticacion'),
        ('D', '¿Usuario y clave completos?', E('DATA-001')),
        ('S', 'ClienteDao busca por cédula o correo'),
        ('B', 'SELECT Clientes'), BDD,
        ('D', '¿Existe y la clave coincide con el hash BCrypt? (ECUD18)', E('AUTH-001')),
        ('S', 'GestorToken genera el token con la cédula y el rol'),
        OK('token, vencimiento, cédula, nombre, correo y rol'),
        ('C', 'Guardar el token y mostrar el menú del rol')]
    D['ECUD2'] = [
        ('C', 'Elegir Cerrar sesión'),
        ('C', 'Enviar POST /api/autenticacion/logout con Authorization: Bearer')] + TOKEN + [
        ('S', 'GestorToken elimina la sesión del token'),
        OK('la confirmación'),
        ('C', 'Borrar el token y mostrar el inicio de sesión')]
    D['ECUD3'] = [
        ('C', 'Elegir el catálogo y escribir los datos (partido: equipos, fecha, estadio y precios)'),
        ('C', 'Enviar POST, PUT o DELETE /api/<catálogo> con Authorization: Bearer')] + TOKEN + [ADMIN,
        ('D', '¿Datos completos y con formato válido?', E('DATA-001')),
        ('S', 'ServicioCatalogo valida código único, relacionados y dependientes'),
        ('B', 'SELECT del registro y sus relacionados'), BDD,
        ('D', '¿Código libre y registro relacionado existente?', E('REC-002', 'REC-004')),
        ('D', '¿Nada depende del registro que se elimina?', E('REC-003')),
        ('S', 'Guardar el registro y, si es partido nuevo, sus 230 asientos'),
        ('B', 'INSERT, UPDATE o DELETE (Partidos, Asientos…); commit'),
        ('D', '¿Es un partido?', 'No: sin sincronizar', 'RESP'),
        ('S', 'ClienteFifaRest sincroniza el partido y sus cinco localidades'),
        ('K', 'FIFA: POST, PUT o DELETE /api/partidos'),
        ('D', '¿La Federación respondió? (ECUD21)', E('INT-001')),
        ('R', 'Responder 200 con RespuestaDto OK-000 y el registro guardado', {'id': 'RESP'}),
        ('C', 'Actualizar la lista del catálogo')]
    D['ECUD4'] = [
        ('C', 'Escribir los datos del cliente (cédula, nombre, correo, rol y clave)'),
        ('C', 'Enviar POST /api/clientes, PUT o DELETE /api/clientes/{cedula}')] + TOKEN + [ADMIN,
        ('D', '¿Datos completos y con formato válido?', E('DATA-001')),
        ('S', 'ClienteDao verifica la cédula y el correo'),
        ('B', 'SELECT Clientes'), BDD,
        ('D', '¿Cédula y correo no usados por otro cliente?', E('CLI-002')),
        ('D', '¿Al eliminar: el cliente no tiene facturas?', E('REC-003')),
        ('S', 'Guardar la clave con BCrypt (vacía conserva la anterior)'),
        ('B', 'INSERT, UPDATE o DELETE Clientes'),
        OK('el cliente guardado'),
        ('C', 'Actualizar la lista de clientes')]
    D['ECUD5'] = [
        ('C', 'Abrir el catálogo de partidos'),
        ('C', 'Enviar GET /api/catalogo/partidos con Authorization: Bearer')] + TOKEN + [
        ('S', 'ServicioCatalogo obtiene los partidos que aún no empiezan'),
        ('B', 'SELECT Partidos, Estadios'), BDD,
        ('S', 'ClienteFifaRest consulta precio y disponibilidad (ECUD11)'),
        ('K', 'FIFA: GET /api/partidos/{codigo}/localidades'),
        ('D', '¿La Federación respondió? (ECUD21)', E('INT-001')),
        OK('partidos y localidades con precio y disponibilidad'),
        ('C', 'Elegir un partido y enviar GET /api/catalogo/partidos/{codigo}/asientos'),
        ('D', '¿El partido existe y está a la venta?', E('PAR-001')),
        ('S', 'AsientoDao obtiene el mapa de asientos por localidad'),
        ('B', 'SELECT Asientos (y factura y ocupante si es ADMIN)'),
        OK('los asientos con su estado LIBRE, RESERVADO o VENDIDO'),
        ('C', 'Mostrar el mapa de asientos')]
    D['ECUD6'] = [
        ('C', 'Pulsar un asiento libre del mapa'),
        ('C', 'Enviar POST /api/carrito/asientos/{codigo} con Authorization: Bearer')] + TOKEN + [
        ('S', 'ServicioCarrito libera las reservas vencidas y busca el asiento'),
        ('B', 'UPDATE Asientos vencidos a LIBRE; SELECT Asientos'), BDD,
        ('D', '¿El asiento existe?', E('ASI-001')),
        ('D', '¿El partido aún no empieza? (ECUD19)', E('PAR-002')),
        ('S', 'Reservarlo por 10 minutos solo si sigue LIBRE (UPDATE condicional)'),
        ('B', 'UPDATE Asientos SET RESERVADO, ReservadoPor WHERE libre'),
        ('D', '¿Se reservó (estaba libre)? (ECUD19)', E('ASI-002')),
        ('D', '¿El carrito tiene 20 asientos o menos? (ECUD19)', E('CAR-002')),
        OK('el carrito con precios y vencimiento'),
        ('C', 'Mostrar el carrito; quitar un asiento o vaciarlo libera la reserva')]
    D['ECUD7'] = [
        ('C', 'Elegir forma de pago (EFECTIVO, CREDITO o QR), plazo y moneda'),
        ('C', 'Enviar POST /api/facturas/simulacion con Authorization: Bearer')] + TOKEN + [
        ('D', '¿Forma de pago válida y plazo de 3 a 18 meses?', E('FAC-002', 'FAC-006')),
        ('S', 'CalculadoraFactura: subtotal, 12 % EFECTIVO, IVA 15 % y total'),
        ('K', 'Banco: simular cuotas · Frankfurter: tasa de la moneda'),
        OK('la simulación con totales, cuotas y total convertido'),
        ('C', 'Escribir los ocupantes y enviar POST /api/facturas'),
        ('D', '¿Carrito con asientos, ocupantes válidos y sin repetir? (ECUD19)', E('CAR-001', 'FAC-003', 'FAC-007')),
        ('S', 'Saga 1: pasar los asientos del carrito a la factura'),
        ('B', 'UPDATE Asientos SET ReservadoPor = FAC-…'),
        ('S', 'Saga 2: bajar la disponibilidad por localidad (ECUD12)'),
        ('K', 'FIFA: POST /api/localidades/{codigo}/decrementar'),
        ('D', '¿Hay disponibilidad en la Federación? (ECUD19)', E('FIFA-003')),
        ('S', 'Saga 3: crédito (ECUD13-14) o cobro QR de 15 min (ECUD15)'),
        ('K', 'Banco: POST /api/creditos o POST /api/cobros-qr'),
        ('D', '¿El banco aprobó el crédito o creó el cobro? (ECUD20)', E('CRE-001', 'CRE-002')),
        ('S', 'Saga 4: guardar la factura y sus detalles con los ocupantes'),
        ('B', 'INSERT Facturas, DetallesFactura; UPDATE Asientos VENDIDO'),
        ('D', '¿La transacción se confirmó? (si no, compensar)', E('CAR-003')),
        OK('la factura PAGADA o PENDIENTE_QR, el crédito o el cobro QR'),
        ('C', 'Mostrar la factura; con QR continuar en ECUD8')]
    D['ECUD8'] = [
        ('C', 'Abrir el cobro de la factura pendiente (o leer el QR)'),
        ('C', 'Enviar GET /api/pagos-qr/{token} con Authorization: Bearer')] + TOKEN + [
        ('S', 'ServicioPagoQr busca la factura por el token'),
        ('B', 'SELECT Facturas WHERE TokenQr'), BDD,
        ('D', '¿Es una factura PENDIENTE_QR?', E('FAC-005')),
        ('S', 'ClienteBancoRest consulta el cobro y las cuentas del cliente'),
        ('K', 'Banco: GET /api/cobros-qr/{token} y /clientes/{cedula}/cuentas'),
        OK('importe, vencimiento, imagen QR y cuentas'),
        ('C', 'Elegir la cuenta y enviar POST /api/pagos-qr/{token}/pagar'),
        ('S', 'ClienteBancoRest paga el cobro con la claveIdempotencia (ECUD15)'),
        ('K', 'Banco: POST /api/cobros-qr/{token}/pagar'),
        ('D', '¿El banco respondió? (ECUD21)', E('INT-002')),
        ('D', '¿Cobro vigente, cuenta propia y saldo suficiente? (ECUD20)', E('QR-002', 'QR-003', 'CTA-002')),
        ('S', 'Conciliar: la factura pasa a PAGADA y los asientos a VENDIDO'),
        ('B', 'UPDATE Facturas PAGADA; UPDATE Asientos VENDIDO'),
        OK('el comprobante del pago y la factura PAGADA'),
        ('C', 'Mostrar el comprobante'),
        ('S', 'ConciliadorQr (cada 30 s): pagadas a PAGADA, vencidas a ANULADA y reintegrar a la FIFA')]
    D['ECUD9'] = [
        ('C', 'Abrir Mis facturas (el ADMIN, todas)'),
        ('C', 'Enviar GET /api/facturas con Authorization: Bearer')] + TOKEN + [
        ('S', 'ServicioVenta lista las facturas del usuario (todas si es ADMIN)'),
        ('B', 'SELECT Facturas'), BDD,
        OK('la lista de facturas'),
        ('C', 'Elegir una factura y enviar GET /api/facturas/{numero}?moneda='),
        ('D', '¿La factura existe y es del usuario (o es ADMIN)?', E('FAC-001')),
        ('D', '¿Moneda USD, MXN, CAD o EUR?', E('CNV-001')),
        ('S', 'ServicioConversion convierte el total (caché de 30 min)'),
        ('K', 'Frankfurter: GET /latest?base=USD'),
        ('D', '¿Frankfurter respondió? (ECUD21)', E('EXT-001')),
        OK('asientos, ocupantes, totales y total convertido'),
        ('C', 'Si fue a crédito, enviar GET /api/facturas/{numero}/amortizacion'),
        ('D', '¿La factura se pagó con crédito?', E('FAC-004')),
        ('S', 'ClienteBancoRest consulta el crédito (ECUD14)'),
        ('K', 'Banco: GET /api/creditos/{codigo}/amortizacion'),
        OK('la tabla de amortización'),
        ('C', 'Mostrar el detalle y la tabla de amortización')]
    D['ECUD10'] = [
        ('C', 'Abrir Mapa de estadios'),
        ('C', 'Enviar GET /api/mapa-estadios/estadios con Authorization: Bearer')] + TOKEN + [
        ('S', 'ServicioMapaEstadios obtiene estadios y puntos de partida'),
        ('B', 'SELECT Estadios, PuntosPartida'), BDD,
        OK('los estadios con coordenadas y punto sugerido'),
        ('C', 'Elegir estadio y punto de partida; enviar GET /api/mapa-estadios/ruta'),
        ('D', '¿Latitud y longitud dentro de rango?', E('DATA-001')),
        ('D', '¿El estadio tiene ubicación registrada?', E('EST-001')),
        ('S', 'OsrmClient pide la ruta en vehículo'),
        ('K', 'OSRM: GET /route/v1/driving'),
        ('D', '¿OSRM respondió? (ECUD21)', E('EXT-004')),
        OK('distancia, duración, geometría y pasos'),
        ('C', 'Dibujar la ruta en el mapa (la consola lista los pasos)')]

    # ---------------- Federación FIFA (RF-11, RF-12): el "cliente" es TicketPremium
    D['ECUD11'] = [
        ('C', 'Necesitar precios y disponibilidad (ECUD5 o ECUD7)'),
        ('C', 'Enviar GET /api/partidos/{codigo}/localidades con X-Clave-Api')] + CLAVE_API + [
        ('S', 'ServicioPartido busca el partido y sus localidades'),
        ('B', 'SELECT PartidosFutbol, LocalidadesPartido'), BDD,
        ('D', '¿El partido existe?', E('FIFA-001')),
        OK('las localidades con precio base y disponibles'),
        ('C', 'Combinar los datos con los de TicketPremium')]
    D['ECUD12'] = [
        ('C', 'En una compra, enviar POST /api/localidades/{codigo}/decrementar'),
        ('C', 'Adjuntar cantidad, referencia (n.º de factura) y X-Clave-Api')] + CLAVE_API + [
        ('D', '¿Cantidad y referencia válidas?', E('DATA-001')),
        ('S', 'ServicioDisponibilidad bloquea la localidad (FOR UPDATE) en una transacción'),
        ('B', 'SELECT LocalidadesPartido FOR UPDATE'), BDD,
        ('D', '¿La localidad existe?', E('FIFA-002')),
        ('S', 'Buscar un movimiento DEC con la misma referencia'),
        ('B', 'SELECT MovimientosDisponibilidad'),
        ('D', '¿Referencia nueva? (si ya existe, devuelve el resultado anterior)', 'No: misma respuesta', 'RESP'),
        ('D', '¿La disponibilidad alcanza? (ECUD19)', E('FIFA-003')),
        ('S', 'Restar la cantidad y registrar el movimiento DEC'),
        ('B', 'UPDATE LocalidadesPartido; INSERT movimiento DEC'),
        ('R', 'Responder 200 con la disponibilidad resultante', {'id': 'RESP'}),
        ('C', 'Si la compra se anula: POST /reintegrar con la misma referencia'),
        ('D', '¿Existe una venta con esa referencia?', E('FIFA-005')),
        ('S', 'Sumar la cantidad y registrar el movimiento REI'),
        ('B', 'UPDATE LocalidadesPartido; INSERT movimiento REI'),
        OK('la disponibilidad reintegrada'),
        ('C', 'Continuar la compensación de la saga')]

    # ---------------- Core bancario (RF-13 a RF-15)
    D['ECUD13'] = [
        ('C', 'Antes de un crédito, necesitar la evaluación del comprador'),
        ('C', 'Enviar GET /api/clientes/{cedula}/sujeto-credito con X-Clave-Api')] + CLAVE_API + [
        ('S', 'ServicioCredito busca al cliente y sus movimientos'),
        ('B', 'SELECT Clientes, Movimientos, Creditos'), BDD,
        ('D', '¿La cédula es de un cliente del banco?', E('CLI-001')),
        ('S', 'Comprobar ACTIVO, depósito en el último mes, no hombre < 25 y sin crédito ACTIVO'),
        ('S', 'Monto máximo = (prom. depósitos − prom. retiros, 3 meses) × 30 % × 6'),
        OK('si es sujeto de crédito, los motivos y el monto máximo'),
        ('C', 'Decidir si pide el crédito (ECUD14)')]
    D['ECUD14'] = [
        ('C', 'Enviar POST /api/creditos con cédula, monto, plazo y referencia'),
        ('C', 'Adjuntar la cabecera X-Clave-Api')] + CLAVE_API + [
        ('D', '¿Plazo de 3 a 18 meses e importe válido?', E('CRE-003', 'MOV-001')),
        ('S', 'Buscar un crédito con la misma referencia'),
        ('B', 'SELECT Creditos WHERE Referencia'), BDD,
        ('D', '¿Referencia nueva? (si ya existe, devuelve el mismo crédito)', 'No: mismo crédito', 'RESP'),
        ('S', 'Evaluar al cliente como en ECUD13'),
        ('D', '¿Es sujeto de crédito? (ECUD20)', E('CRE-001')),
        ('D', '¿El monto no supera el máximo? (ECUD20)', E('CRE-002')),
        ('S', 'CalculadoraAmortizacion: cuota fija, tasa anual 16.5 %'),
        ('B', 'INSERT Creditos ACTIVO e INSERT Amortizaciones'),
        ('R', 'Responder 200 con el crédito y su tabla de amortización', {'id': 'RESP'}),
        ('C', 'Si la compra falla: PUT /api/creditos/{codigo}/anular'),
        ('D', '¿El crédito existe y está ACTIVO?', E('CRE-004', 'CRE-006')),
        ('S', 'Pasar el crédito a ANULADO'),
        ('B', 'UPDATE Creditos SET ANULADO'),
        OK('el crédito anulado'),
        ('C', 'Continuar la compensación de la saga')]
    D['ECUD15'] = [
        ('C', 'En una compra con QR, enviar POST /api/cobros-qr'),
        ('C', 'Adjuntar cuenta destino, importe, referencia, vigencia y X-Clave-Api')] + CLAVE_API + [
        ('D', '¿Importe mayor que cero con 2 decimales?', E('MOV-001')),
        ('S', 'ServicioCobroQr guarda el cobro PENDIENTE con token aleatorio'),
        ('B', 'INSERT CobrosQr (o el mismo si la referencia ya existe)'), BDD,
        OK('el token, el vencimiento y la imagen (GeneradorQR, ZXing)'),
        ('C', 'Al pagar el cliente: POST /api/cobros-qr/{token}/pagar'),
        ('S', 'Buscar un pago con la misma claveIdempotencia'),
        ('B', 'SELECT PagosQr WHERE ClaveIdempotencia'),
        ('D', '¿Clave nueva? (si ya existe, devuelve el mismo pago)', 'No: mismo pago', 'PAGO'),
        ('S', 'Transacción: bloquear el cobro y las dos cuentas'),
        ('B', 'SELECT CobrosQr, Cuentas FOR UPDATE'),
        ('D', '¿Cobro PENDIENTE y vigente? (ECUD20)', E('QR-002', 'QR-003')),
        ('D', '¿Cuenta del cliente y distinta de la que cobra?', E('CTA-001', 'QR-005')),
        ('D', '¿Saldo suficiente? (ECUD20)', E('CTA-002')),
        ('S', 'Débito PQR, crédito CQR, saldos, pago y cobro PAGADO; commit'),
        ('B', 'INSERT Movimientos, PagosQr; UPDATE Cuentas, CobrosQr'),
        ('R', 'Responder 200 con el pago, los movimientos y el saldo', {'id': 'PAGO'}),
        ('C', 'Conciliar la factura (ECUD8); si vence o falla: PUT …/anular')]
    return D


def generar():
    C = {c['id']: c for c in casos()}
    srv_tp = 'TicketPremium (Payara 7 / Jakarta REST)'
    ext = {'ECUD3': 'Federación FIFA', 'ECUD5': 'Federación FIFA', 'ECUD7': 'FIFA · Banco · Frankfurter',
           'ECUD8': 'Core bancario', 'ECUD9': 'Frankfurter · Banco', 'ECUD10': 'OSRM (rutas)'}
    carpeta = AQUI / 'specs' / 'actividad' / 'PG21'
    carpeta.mkdir(parents=True, exist_ok=True)
    for f in carpeta.glob('*.txt'):
        f.unlink()
    for ident, pasos in definir().items():
        c, n = C[ident], int(ident[4:])
        if n <= 10:
            calles = {'CLI': 'Cliente (Consola / Escritorio / Web / Móvil)', 'SRV': srv_tp,
                      'BD': 'TicketPremiumDB (MySQL)', 'EXT': ext.get(ident, '')}
            e_cli = 'Borrar el token local y volver al inicio de sesión' if ident == 'ECUD2' else 'Mostrar el mensaje de error con su código'
            e_srv = ('Compensar la saga y JSON {estado, codigo, mensaje} con estado HTTP' if ident == 'ECUD7'
                     else 'Rollback (si aplica) y JSON {estado, codigo, mensaje} con estado HTTP')
        else:
            fifa = n <= 12
            calles = {'CLI': 'TicketPremium (ClienteFifaRest)' if fifa else 'TicketPremium (ClienteBancoRest)',
                      'SRV': 'Federación FIFA (Payara 7 / Jakarta REST)' if fifa else 'Core bancario (Payara 7 / Jakarta REST)',
                      'BD': 'FifaDB (MySQL)' if fifa else 'BancoDB (MySQL)'}
            e_srv = 'Rollback (si aplica) y JSON {estado, codigo, mensaje} con estado HTTP'
            e_cli = 'Reenviar el código al usuario y compensar la saga si aplica'
        titulo = 'DA%d: %s' % (n, c['nombre'])
        nombre = diagrama(ident, c['nombre']).replace('CU_', 'DA_', 1)
        (carpeta / (nombre + '.txt')).write_text(construir(titulo, pasos, calles, e_srv, e_cli), encoding='utf8')
    print('PG21', len(list(carpeta.glob('*.txt'))), 'specs en', carpeta)


if __name__ == '__main__':
    generar()
