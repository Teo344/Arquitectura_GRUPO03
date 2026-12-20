"""Genera el ECUD de pg2.1 TicketPremium FIFA 2026 (RESTful Java, SQL Server).

Uso:  py -3.15 -X utf8 ecud_pg21.py

Plantilla de formato: el ECUD de TG.1.1, con el mismo armado que uml_tg2/ecud_tg2.py.
Casos (21): PARCIAL2/pg2.1/01. UML/BASE_UML_PG21.md, sección 3 — TicketPremium ECUD1..10, Federación FIFA
ECUD11..12, Core bancario ECUD13..15, incluidos ECUD16..17 y extendidos ECUD18..21. Las relaciones de los campos
inc/ext son las de BASE (de aquí las leerán los diagramas de casos de uso). Códigos y rutas: ers_pg21.py.
"""
import copy
import sys
import unicodedata
from pathlib import Path

import docx
from docx.oxml.ns import qn

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'uml_tg2'))
sys.path.insert(0, str(Path(__file__).parent))
from docclon import _limpiar_ids, poner_celda, poner_imagen, poner_seq, poner_texto, reemplazar_en_parrafos, texto  # noqa: E402
from ers_pg21 import CODIGOS, FECHA  # noqa: E402

REPO = Path(__file__).resolve().parents[3]
PLANTILLA = REPO / 'PARCIAL1/TG.1.1. PAO202651_EUREKA_BDDLOCAL_SOAP_JAVA_NRC36884_GR03/01. UML/02 ECUD/ECUD_EUREKA_SOAP_JAVA_BDDLOCAL_GR03.docx'
DESTINO = REPO / 'PARCIAL2/pg2.1/01. UML/02 ECUD/ECUD_TICKETPREMIUM_FIFA_RESTFUL_JAVA_GR03.docx'
REVISION = Path(__file__).resolve().parents[1] / 'powerdesigner/tmp/revision/PG21'
AUTORES = 'Mateo Criollo, Carlos Hernández, Antonio Revilla'


def sin_tildes(s):
    return ''.join(c for c in unicodedata.normalize('NFD', s) if unicodedata.category(c) != 'Mn')


def clave(nombre):
    """'Iniciar sesión' -> 'INICIAR_SESION'."""
    return '_'.join(sin_tildes(nombre).upper().replace(',', '').split())


def diagrama(ident, nombre):
    """('ECUD7', 'Comprar boletos') -> 'CU_07_Comprar_Boletos'."""
    return 'CU_%s_%s' % (ident.replace('ECUD', '').zfill(2), '_'.join(w.capitalize() for w in sin_tildes(nombre).replace(',', '').split()))


def err(cod):
    http = [x[2] for x in CODIGOS if x[0] == cod]
    return '%s (HTTP %s)' % (cod, http[0] if http else '400')


# ---------------------------------------------------------------------------------------------
def casos():
    USR, ADM, CLI, TP = 'Usuario (Administrador / Cliente)', 'Administrador', 'Cliente', 'TicketPremium (sistema)'
    VAL = 'Ejecuta ECUD16 Validar token y rol de sesión.'
    API = 'Ejecuta ECUD17 Validar clave de API.'
    I16, I17 = 'ECUD16 Validar token y rol de sesión.', 'ECUD17 Validar clave de API.'
    E18 = 'ECUD18 Gestionar acceso denegado.'
    E19, E20, E21 = 'ECUD19 Gestionar compra rechazada', 'ECUD20 Gestionar crédito o pago rechazado', 'ECUD21 Gestionar servicio no disponible'
    PRE_TP = 'Los tres servidores están desplegados en Payara y conectados a sus bases.\nEl usuario tiene una sesión válida (ECUD1).'

    def inv(ruta, datos):
        return 'El controlador del cliente envía %s%s y el token en Authorization: Bearer.' % (ruta, '' if not datos else ' con ' + datos)

    C = []

    def caso(grupo, ident, nombre, desc, meta, pre, post, pasos, alt, inc='N/A', ext='N/A', actor=USR):
        C.append(dict(grupo=grupo, id=ident, nombre=nombre, desc=desc, meta=meta, pre=pre, post=post,
                      pasos=pasos, alt=alt, inc=inc, ext=ext, actor=actor))

    # ---- 1. TicketPremium ----------------------------------------------------------------------
    G = 'ticket'
    caso(G, 'ECUD1', 'Iniciar sesión',
         'Validar la cédula o el correo y la clave del usuario y emitir un token con su rol (ADMIN o CLIENTE) que autorice las demás operaciones (RF-01).',
         'Que el usuario obtenga un token válido y vea el menú que corresponde a su rol.',
         'Los tres servidores están desplegados y TicketPremiumDB está cargada.\nEl usuario está registrado en la tabla Clientes con rol ADMIN o CLIENTE.',
         'Éxito: se emite un token con el rol que vence tras 30 minutos sin uso.\nFallo: no se emite token y el cliente recibe %s.' % err('AUTH-001'),
         [('Abre la aplicación cliente (consola, escritorio, web o móvil).', 'Muestra el inicio de sesión con los campos usuario (cédula o correo) y clave.'),
          ('Escribe sus credenciales y confirma.', 'El controlador del cliente envía POST /api/autenticacion/login con usuario y clave en JSON.'),
          ('', 'Verifica que usuario y clave no estén vacíos.'),
          ('', 'Busca al usuario en la tabla Clientes por cédula o correo y compara la clave con su hash BCrypt.'),
          ('', 'Genera un token aleatorio asociado a la cédula y al rol del usuario.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con token, vencimiento, cédula, nombre, correo y rol; el cliente guarda el token y muestra el menú del rol.')],
         '1. Usuario o clave vacíos: DATA-001 sin consultar la base.\n2. Usuario inexistente o clave incorrecta: se ejecuta ECUD18 (AUTH-001, sin indicar cuál de los dos falló).\n3. Base de datos no disponible: SYS-001 (HTTP 500).',
         ext=E18)
    caso(G, 'ECUD2', 'Cerrar sesión',
         'Invalidar el token del usuario y terminar su sesión en el cliente (RF-02).',
         'Que el token deje de servir y el cliente vuelva al inicio de sesión.',
         'El usuario tiene una sesión iniciada (ECUD1).',
         'El token queda invalidado y el cliente borra la sesión local.',
         [('Elige Cerrar sesión en el menú.', inv('POST /api/autenticacion/logout', '')),
          ('', VAL),
          ('', 'Elimina la sesión del token.'),
          ('Ve la pantalla de inicio de sesión.', 'Devuelve OK-000; el cliente borra el token (y la sesión HTTP en la web) y muestra el inicio de sesión.')],
         '1. El token ya no es válido: ECUD16 responde AUTH-003 y el cliente igualmente vuelve al inicio de sesión.\n2. GET /api/autenticacion/sesion permite al cliente comprobar si su sesión sigue vigente.',
         inc=I16)
    caso(G, 'ECUD3', 'Gestionar catálogos del Mundial',
         'Registrar, consultar, modificar y eliminar países, estadios, localidades y partidos; al crear un partido se generan sus asientos y se sincroniza con la Federación FIFA (RF-03).',
         'Que TicketPremium tenga el calendario del Mundial al día y coherente con la Federación.',
         PRE_TP + '\nPara registrar, modificar o eliminar, el usuario tiene rol ADMIN.',
         'Éxito: el registro queda guardado en TicketPremiumDB y, si es un partido, también en la Federación.\nFallo: no se guarda el cambio.',
         [('Abre Catálogos y elige países, estadios, localidades o partidos.', inv('GET /api/paises, /api/estadios, /api/localidades o /api/partidos', '')),
          ('', VAL + ' Para registrar, modificar o eliminar, el rol debe ser ADMIN.'),
          ('', 'Devuelve OK-000 con la lista del catálogo elegido.'),
          ('Elige Nuevo, Modificar o Eliminar y escribe los datos (el estadio con latitud y longitud; el partido con equipos, fecha y hora, estadio y precios por localidad).', 'El controlador envía POST o PUT /api/<catálogo> con los datos en JSON, o DELETE /api/<catálogo>/{codigo}.'),
          ('', 'Valida los datos obligatorios, que el código sea único, que exista el registro relacionado y que nada dependa del registro que se elimina.'),
          ('', 'Al registrar un partido crea sus 230 asientos (10 + 10 + 70 + 70 + 70) en las cinco localidades y lo sincroniza con la Federación (POST /api/partidos con sus localidades); al modificarlo o eliminarlo también actualiza la Federación.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con el registro guardado y el cliente actualiza la lista.')],
         '1. El usuario es cliente: ECUD16 responde AUTH-005 (ECUD18).\n2. Datos incompletos o con formato inválido: DATA-001.\n3. Código repetido: REC-002; registro inexistente: REC-001; registro relacionado inexistente: REC-004.\n4. Registro con datos que dependen de él (un estadio con partidos, un partido con asientos vendidos o reservados): REC-003.\n5. La Federación no responde o no tiene el partido: se ejecuta ECUD21 (INT-001) o se informa FIFA-001.',
         inc=I16, ext=E21 + '.', actor=ADM)
    caso(G, 'ECUD4', 'Gestionar clientes',
         'Registrar, consultar, modificar y eliminar los clientes de TicketPremium con su rol y su clave (RF-04).',
         'Que el administrador mantenga los usuarios que pueden comprar e iniciar sesión.',
         PRE_TP + '\nEl usuario tiene rol ADMIN.',
         'Éxito: el cliente queda guardado con la clave en BCrypt.\nFallo: no se guarda el cambio.',
         [('Abre Clientes.', inv('GET /api/clientes', '')),
          ('', VAL + ' El rol debe ser ADMIN.'),
          ('', 'Devuelve OK-000 con la lista de clientes.'),
          ('Elige Nuevo o Modificar y escribe cédula, nombre, apellido, fecha de nacimiento, género, teléfono, correo, rol y clave; o elige Eliminar.', 'El controlador envía POST /api/clientes o PUT /api/clientes/{cedula} con los datos en JSON, o DELETE /api/clientes/{cedula}.'),
          ('', 'Valida los datos y que la cédula y el correo no estén registrados por otro cliente.'),
          ('', 'Guarda la clave con BCrypt; al modificar, una clave vacía conserva la anterior.'),
          ('Revisa el resultado.', 'Devuelve OK-000 con el cliente guardado y el cliente actualiza la lista.')],
         '1. El usuario es cliente: ECUD16 responde AUTH-005 (ECUD18).\n2. Datos incompletos o inválidos: DATA-001.\n3. Cédula o correo ya registrados: CLI-002.\n4. Cliente inexistente: CLI-001.\n5. Cliente con facturas: REC-003, no se elimina.',
         inc=I16, actor=ADM)
    caso(G, 'ECUD5', 'Consultar partidos y asientos',
         'Listar los partidos a la venta con el precio y la disponibilidad que informa la Federación y mostrar el mapa de asientos de cada partido (RF-05).',
         'Que el usuario elija el partido y los asientos que desea comprar.',
         PRE_TP,
         'Se muestran los partidos y los asientos; ninguna base se modifica.',
         [('Abre el catálogo de partidos.', inv('GET /api/catalogo/partidos', '')),
          ('', VAL),
          ('', 'Obtiene los partidos que aún no empiezan y consulta a la Federación (ECUD11) el precio base y la disponibilidad de cada localidad.'),
          ('', 'Devuelve OK-000 con los partidos y sus localidades con precio y disponibilidad.'),
          ('Elige un partido.', inv('GET /api/catalogo/partidos/{codigo}/asientos', '')),
          ('', 'Devuelve el mapa de asientos por localidad con su estado (LIBRE, RESERVADO o VENDIDO); al ADMIN le muestra además, en cada asiento ocupado, la factura, el comprador y el ocupante.'),
          ('Revisa los asientos y elige los que desea (ECUD6).', '')],
         '1. Partido inexistente o que no está a la venta: PAR-001.\n2. Partido que ya empezó: PAR-002.\n3. Reporte de ventas: el ADMIN pide GET /api/reportes/ventas/{partido} y recibe las ventas del partido por localidad; un cliente recibe AUTH-005 (ECUD18).\n4. La Federación no responde: se ejecuta ECUD21 (INT-001).',
         inc=I16, ext=E21 + '.')
    caso(G, 'ECUD6', 'Gestionar carrito',
         'Reservar asientos en el carrito del usuario por un tiempo limitado, quitarlos y vaciar el carrito (RF-06).',
         'Que los asientos elegidos queden apartados mientras el usuario completa la compra.',
         PRE_TP + '\nEl usuario consultó los asientos del partido (ECUD5).',
         'Éxito: los asientos quedan RESERVADOS a nombre del usuario por 10 minutos, o se liberan al quitarlos.\nFallo: el asiento no cambia de estado.',
         [('Pulsa un asiento libre del mapa.', inv('POST /api/carrito/asientos/{codigo}', '')),
          ('', VAL),
          ('', 'Con la fila bloqueada verifica que el asiento exista y esté LIBRE, que el partido no haya empezado y que el carrito tenga menos de 20 asientos.'),
          ('', 'Reserva el asiento a nombre del usuario por 10 minutos.'),
          ('Abre el carrito.', 'GET /api/carrito devuelve los asientos con partido, localidad, precio y vencimiento de la reserva.'),
          ('Si lo desea, quita un asiento o vacía el carrito.', 'DELETE /api/carrito/asientos/{codigo} o DELETE /api/carrito libera los asientos.'),
          ('Revisa el carrito y continúa a la compra (ECUD7).', 'Los asientos cuya reserva venció vuelven a estar libres para todos.')],
         '1. Asiento inexistente: ASI-001.\n2. Asiento no disponible, carrito con 20 asientos o partido que ya empezó: se ejecuta ECUD19 (ASI-002, CAR-002 o PAR-002).\n3. Se quita un asiento que no está en el carrito: ASI-003.',
         inc=I16, ext=E19 + '.')
    caso(G, 'ECUD7', 'Comprar boletos',
         'Facturar los asientos del carrito con pago en efectivo, crédito directo del banco o código QR, coordinando la Federación y el banco en una saga con compensación (RF-07).',
         'Que la venta quede completa en los tres sistemas o no quede en ninguno.',
         PRE_TP + '\nEl carrito tiene asientos reservados (ECUD6).\nActores secundarios: Federación FIFA, Core bancario y Frankfurter.',
         'Éxito: factura con sus detalles y ocupantes; EFECTIVO y CREDITO quedan PAGADA con los asientos VENDIDOS, QR queda PENDIENTE_QR; la disponibilidad baja en la Federación y, si aplica, hay crédito o cobro QR en el banco.\nFallo: se compensan los pasos hechos y los asientos vuelven al carrito.',
         [('En el carrito elige Comprar, la forma de pago (EFECTIVO, CREDITO o QR), el plazo si es crédito y la moneda; el ADMIN indica además la cédula del comprador.', inv('POST /api/facturas/simulacion', 'clienteCedula, formaPago, plazoMeses y moneda')),
          ('', VAL),
          ('', 'Calcula subtotal, descuento del 12 % si es EFECTIVO, IVA del 15 % y total; si es CREDITO calcula las cuotas con el banco y, si se pidió otra moneda, convierte el total con Frankfurter.'),
          ('', 'Devuelve OK-000 con la simulación: totales, cuotas del crédito y total convertido.'),
          ('Escribe el nombre y la cédula del ocupante de cada asiento y confirma.', inv('POST /api/facturas', 'la forma de pago, el plazo, los ocupantes [asiento, nombre, cédula] y la moneda')),
          ('', 'Verifica la forma de pago y el plazo (3 a 18 meses), que solo el ADMIN facture a otro cliente, que cada ocupante corresponda a un asiento del carrito con nombre y cédula válidos y que una persona no ocupe dos asientos a la vez.'),
          ('', 'Paso 1 de la saga: pasa los asientos del carrito a la factura, para que no venzan ni se compren dos veces.'),
          ('', 'Paso 2: pide a la Federación bajar la disponibilidad de cada localidad con el número de factura como referencia (ECUD12).'),
          ('', 'Paso 3: si es CREDITO, el banco evalúa al cliente y otorga el crédito (ECUD13 y ECUD14); si es QR, el banco genera el cobro a la cuenta de TicketPremium con 15 minutos de vigencia (ECUD15).'),
          ('', 'Paso 4: en una transacción guarda la factura y sus detalles con los ocupantes; con EFECTIVO o CREDITO marca los asientos como VENDIDOS.'),
          ('Revisa la factura.', 'Devuelve OK-000 con la factura, el crédito con su tabla de amortización o el cobro QR, y el total en la moneda pedida; con QR el cliente continúa en ECUD8.')],
         '1. Carrito vacío o que cambió mientras se facturaba, ocupante inválido o repetido: se ejecuta ECUD19 (CAR-001, CAR-003, FAC-003 o FAC-007).\n2. Forma de pago o plazo inválido: FAC-002 o FAC-006.\n3. Comprador inexistente: CLI-001.\n4. Sin disponibilidad en la Federación: ECUD19 (FIFA-003).\n5. El comprador no es sujeto de crédito o el monto supera el máximo: ECUD20 (CRE-001 o CRE-002).\n6. La Federación, el banco o Frankfurter no responden: ECUD21.\n7. Si cualquier paso falla se compensan los anteriores: el banco anula el crédito o el cobro, la Federación reintegra la disponibilidad y los asientos vuelven al carrito; lo que no se pudo deshacer lo reintenta la conciliación periódica.',
         inc=I16, ext='%s; %s; %s.' % (E19, E20, E21))
    caso(G, 'ECUD8', 'Pagar con código QR',
         'Mostrar el cobro QR de una factura pendiente y pagarlo desde una cuenta bancaria del cliente (RF-08).',
         'Que la factura PENDIENTE_QR quede PAGADA una sola vez y el cliente reciba su comprobante.',
         PRE_TP + '\nEl cliente tiene una factura PENDIENTE_QR (ECUD7) y cuentas en el banco.\nActor secundario: Core bancario.',
         'Éxito: débito en la cuenta del cliente, crédito en la de TicketPremium, factura PAGADA y asientos VENDIDOS.\nFallo: ninguna cuenta cambia y la factura sigue PENDIENTE_QR hasta que venza.',
         [('Abre el cobro de su factura pendiente (desde la factura o leyendo el código QR con la cámara).', inv('GET /api/pagos-qr/{token}', '')),
          ('', VAL),
          ('', 'Verifica que el token corresponda a una factura PENDIENTE_QR y consulta el cobro al banco; GET /api/pagos-qr/{token}/imagen entrega el PNG del código.'),
          ('', 'Devuelve OK-000 con importe, vencimiento e imagen; GET /api/cuentas-bancarias lista las cuentas del cliente en el banco.'),
          ('Elige la cuenta de origen y confirma el pago.', inv('POST /api/pagos-qr/{token}/pagar', 'cuentaOrigen y claveIdempotencia')),
          ('', 'Pide al banco pagar el cobro (ECUD15), que debita la cuenta del cliente y acredita la de TicketPremium en una sola transacción.'),
          ('', 'Concilia la factura: la pasa a PAGADA y marca sus asientos como VENDIDOS.'),
          ('Revisa el comprobante.', 'Devuelve OK-000 con la cuenta de origen, el importe, el saldo, la fecha y la factura PAGADA.'),
          ('', 'Cada 30 segundos una tarea de fondo concilia las facturas PENDIENTE_QR: las pagadas pasan a PAGADA y las vencidas o anuladas a ANULADA, liberando sus asientos y reintegrando la disponibilidad en la Federación.')],
         '1. El token no corresponde a una factura pendiente: FAC-005.\n2. Cobro vencido o ya pagado, o cuenta de origen igual a la que cobra: ECUD20 (QR-002, QR-003 o QR-005).\n3. Cuenta ajena o con saldo insuficiente: ECUD20 (CTA-001 o CTA-002).\n4. Doble clic o reintento con la misma claveIdempotencia: el banco devuelve el mismo pago sin cobrar otra vez.\n5. El banco no responde: ECUD21 (INT-002).',
         inc=I16, ext='%s; %s.' % (E20, E21), actor=CLI)
    caso(G, 'ECUD9', 'Consultar facturas y crédito',
         'Listar las facturas del usuario, mostrar su detalle convertido a otra moneda y la tabla de amortización del crédito (RF-09).',
         'Que el usuario revise sus compras y lo que debe del crédito.',
         PRE_TP + '\nActores secundarios: Core bancario y Frankfurter.',
         'Se muestran las facturas, su detalle y la tabla de amortización; ninguna base se modifica.',
         [('Abre Mis facturas (el ADMIN, Facturas).', inv('GET /api/facturas', '')),
          ('', VAL),
          ('', 'Lista las facturas del cliente de la sesión; al ADMIN, todas.'),
          ('Elige una factura y, si quiere, una moneda (USD, MXN, CAD o EUR).', inv('GET /api/facturas/{numero}?moneda=', '')),
          ('', 'Verifica que la factura sea del usuario (o que sea ADMIN) y devuelve asientos, ocupantes, totales, forma de pago, estado y el total convertido con Frankfurter.'),
          ('Si la pagó a crédito, abre la tabla de amortización.', 'GET /api/facturas/{numero}/amortizacion consulta el crédito al banco (ECUD14) y devuelve cada cuota con su valor, interés, capital y saldo.'),
          ('Revisa la información.', 'El cliente muestra el detalle y la tabla de amortización.')],
         '1. Factura inexistente o de otro cliente: FAC-001 (se responde igual en los dos casos).\n2. La factura no se pagó a crédito: FAC-004.\n3. Moneda no admitida: CNV-001.\n4. El ADMIN consulta los créditos de un cliente con GET /api/creditos?cedula=.\n5. Frankfurter o el banco no responden: ECUD21 (EXT-001 o INT-002).',
         inc=I16, ext=E21 + '.')
    caso(G, 'ECUD10', 'Consultar mapa y ruta al estadio',
         'Mostrar los estadios en un mapa y calcular con OSRM la ruta desde un punto de partida hasta el estadio (RF-10).',
         'Que el usuario sepa cómo llegar al estadio de su partido.',
         PRE_TP + '\nActor secundario: OSRM.',
         'Se muestran los estadios y la ruta; ninguna base se modifica.',
         [('Abre Mapa de estadios.', inv('GET /api/mapa-estadios/estadios', '')),
          ('', VAL),
          ('', 'Devuelve los estadios con sus coordenadas y un punto de partida sugerido (aeropuerto de la sede); la web, el móvil y el escritorio los dibujan sobre teselas de OpenStreetMap y la consola los muestra en una tabla.'),
          ('Elige un estadio y el punto de partida (GPS en el móvil, el sugerido o escrito a mano).', inv('GET /api/mapa-estadios/ruta?estadio=&lat=&lon=', '')),
          ('', 'Verifica que las coordenadas estén en rango y que el estadio tenga ubicación, y pide a OSRM la ruta en vehículo.'),
          ('Revisa la ruta.', 'Devuelve OK-000 con distancia, duración, geometría y pasos; los clientes con mapa dibujan la ruta y la consola lista los pasos.')],
         '1. Coordenadas fuera de rango: DATA-001.\n2. Estadio sin ubicación registrada: EST-001.\n3. OSRM no responde: ECUD21 (EXT-004); los estadios siguen visibles.',
         inc=I16, ext=E21 + '.')

    # ---- 2. Federación FIFA --------------------------------------------------------------------
    G = 'fifa'
    PRE_API = 'WS_FIFA_JAVA_REST está desplegado y conectado a FifaDB.\nTicketPremium tiene configurada la clave de API de la Federación.'
    caso(G, 'ECUD11', 'Consultar partidos y disponibilidad',
         'Informar los partidos de la Federación y, por cada localidad, el precio base y los asientos disponibles (RF-11).',
         'Que TicketPremium venda con el precio y la disponibilidad oficiales.',
         PRE_API,
         'Se devuelven los partidos y sus localidades; FifaDB no se modifica.',
         [('Necesita precios y disponibilidad (ECUD5 o ECUD7) y envía GET /api/partidos, /api/partidos/{codigo}/localidades o /api/localidades/{codigo} con la clave en X-Clave-Api.', API),
          ('', 'Obtiene los partidos desde la fecha de referencia o las localidades del partido con su descripción, precio base y asientos disponibles.'),
          ('Recibe los datos y los combina con los suyos.', 'Devuelve OK-000 con los partidos y las localidades.')],
         '1. Clave de API ausente o inválida: ECUD17 responde API-001 (ECUD18).\n2. Partido inexistente: FIFA-001.\n3. Localidad inexistente: FIFA-002.\n4. FifaDB no disponible: SYS-001.',
         inc=I17, actor=TP)
    caso(G, 'ECUD12', 'Actualizar disponibilidad',
         'Disminuir la disponibilidad de una localidad por cada venta y reintegrarla si la venta se anula, sin aplicar dos veces la misma referencia (RF-12).',
         'Que la Federación nunca venda más asientos de los que hay, aunque TicketPremium reintente.',
         PRE_API + '\nHay una compra en curso o una compra que se compensa (ECUD7, ECUD8).',
         'Éxito: la disponibilidad baja (movimiento DEC) o se reintegra (movimiento REI).\nFallo: la disponibilidad no cambia.',
         [('Durante una compra envía POST /api/localidades/{codigo}/decrementar con cantidad y referencia (número de factura).', API),
          ('', 'Busca un movimiento con la misma referencia; si ya existe con la misma cantidad, devuelve el resultado anterior sin aplicarlo otra vez.'),
          ('', 'En una transacción bloquea la localidad, verifica que la disponibilidad alcance, resta la cantidad y registra el movimiento DEC.'),
          ('Recibe la disponibilidad resultante.', 'Devuelve OK-000 con la disponibilidad de la localidad.'),
          ('Si la compra se anula, envía POST /api/localidades/{codigo}/reintegrar con la misma referencia.', 'Verifica que exista la venta con esa referencia, suma la cantidad y registra el movimiento REI; un reintegro repetido tampoco se aplica dos veces.')],
         '1. No hay disponibilidad suficiente: ECUD19 (FIFA-003).\n2. La referencia ya se usó con otra cantidad: FIFA-004.\n3. No hay venta con esa referencia para reintegrar: FIFA-005.\n4. Localidad inexistente: FIFA-002.\n5. Clave de API inválida: API-001 (ECUD18).',
         inc=I17, ext=E19 + '.', actor=TP)

    # ---- 3. Core bancario ----------------------------------------------------------------------
    G = 'banco'
    PRE_API = 'WS_BANCO_JAVA_REST está desplegado y conectado a BancoDB.\nTicketPremium tiene configurada la clave de API del banco.'
    caso(G, 'ECUD13', 'Evaluar sujeto de crédito',
         'Determinar si un cliente del banco es sujeto de crédito y calcular su monto máximo (RF-13).',
         'Que solo se otorgue crédito a clientes que pueden pagarlo.',
         PRE_API + '\nEl comprador eligió pagar a CREDITO (ECUD7).',
         'Se devuelve la evaluación; BancoDB no se modifica.',
         [('Antes de un crédito envía GET /api/clientes/{cedula}/sujeto-credito (o /monto-maximo) con la clave en X-Clave-Api.', API),
          ('', 'Verifica que la cédula corresponda a un cliente del banco.'),
          ('', 'Comprueba que el cliente esté ACTIVO, tenga al menos un depósito en el último mes, no sea hombre menor de 25 años y no tenga un crédito ACTIVO.'),
          ('', 'Calcula el monto máximo = (promedio de depósitos − promedio de retiros de los últimos 3 meses) × 30 % × 6.'),
          ('Recibe la evaluación.', 'Devuelve OK-000 con si es sujeto de crédito, los motivos de rechazo y el monto máximo.')],
         '1. La cédula no es de un cliente del banco: CLI-001.\n2. El cliente no cumple una condición: la respuesta trae los motivos y, al otorgar, se ejecuta ECUD20 (CRE-001).\n3. Clave de API inválida: API-001 (ECUD18).',
         inc=I17, ext=E20 + '.', actor=TP)
    caso(G, 'ECUD14', 'Otorgar crédito',
         'Simular, otorgar con su tabla de amortización y anular créditos de cuota fija (RF-14).',
         'Que el comprador pague sus boletos en cuotas y que una compra fallida no deje un crédito vivo.',
         PRE_API + '\nEl comprador es sujeto de crédito (ECUD13).',
         'Éxito: crédito ACTIVO con su tabla de amortización, o crédito ANULADO en la compensación.\nFallo: no se crea el crédito.',
         [('Envía GET /api/creditos/simulacion con monto y plazo.', API + ' Calcula la cuota fija con tasa anual de 16.5 % y la tabla de amortización, sin guardar nada.'),
          ('Envía POST /api/creditos con cédula, monto, plazo en meses y referencia (número de factura).', 'Busca un crédito con esa referencia; si ya existe con los mismos datos, devuelve el mismo crédito.'),
          ('', 'Valida el plazo (3 a 18 meses) y el importe, y ejecuta la evaluación de ECUD13: el cliente debe ser sujeto de crédito y el monto no puede superar el máximo.'),
          ('', 'En una transacción guarda el crédito ACTIVO y sus cuotas de amortización.'),
          ('Recibe el crédito.', 'Devuelve OK-000 con el crédito y su tabla de amortización.'),
          ('Si la compra falla, envía PUT /api/creditos/{codigo}/anular (compensación de la saga).', 'Pasa el crédito ACTIVO a ANULADO.')],
         '1. El cliente no es sujeto de crédito o el monto supera el máximo: ECUD20 (CRE-001 o CRE-002).\n2. Plazo fuera de rango: CRE-003. Importe inválido: MOV-001.\n3. La referencia ya se usó en otro crédito: CRE-005.\n4. Crédito inexistente o que no está activo al anular: CRE-004 o CRE-006.\n5. Clave de API inválida: API-001 (ECUD18).',
         inc=I17, ext=E20 + '.', actor=TP)
    caso(G, 'ECUD15', 'Cobrar con código QR',
         'Generar cobros con código QR, mostrarlos, pagarlos debitando y acreditando las cuentas en una sola transacción y anularlos (RF-15).',
         'Que el pago QR se cobre una sola vez y nunca quede a medias.',
         PRE_API + '\nHay una compra con forma de pago QR (ECUD7) o un cliente que paga su factura (ECUD8).',
         'Éxito: cobro PENDIENTE creado; o pago con débito PQR, crédito CQR, saldos actualizados y cobro PAGADO; o cobro ANULADO.\nFallo: rollback completo, ninguna cuenta cambia.',
         [('Durante una compra con QR envía POST /api/cobros-qr con cuenta destino, importe, concepto, referencia y minutos de vigencia.', API + ' Si la referencia ya existe con los mismos datos, devuelve el mismo cobro.'),
          ('', 'Guarda el cobro PENDIENTE con un token aleatorio y su vencimiento (máximo 60 minutos).'),
          ('Pide el cobro o su imagen.', 'GET /api/cobros-qr/{token} devuelve importe, estado y vencimiento; /imagen dibuja con ZXing el PNG de 300 px.'),
          ('Cuando el cliente paga, envía POST /api/cobros-qr/{token}/pagar con cuenta de origen, cédula y claveIdempotencia.', 'Busca un pago con esa clave; si ya existe, devuelve el mismo pago.'),
          ('', 'En una transacción bloquea el cobro y las cuentas y verifica que el cobro esté PENDIENTE y vigente, y que la cuenta de origen sea del cliente, distinta de la que cobra y con saldo suficiente.'),
          ('', 'Registra el débito PQR en la cuenta de origen y el crédito CQR en la de destino, actualiza los saldos, guarda el pago y marca el cobro como PAGADO.'),
          ('Recibe el pago.', 'Devuelve OK-000 con el pago, los movimientos y el saldo de la cuenta de origen.'),
          ('Si la compra falla o el cobro vence, envía PUT /api/cobros-qr/{token}/anular.', 'Pasa el cobro PENDIENTE a ANULADO.')],
         '1. Cobro inexistente: QR-001.\n2. Cobro vencido o ya pagado o anulado, o cuenta de origen igual a la que cobra: ECUD20 (QR-002, QR-003 o QR-005).\n3. Cuenta inexistente, ajena o con saldo insuficiente: ECUD20 (CTA-001 o CTA-002).\n4. Referencia o claveIdempotencia usadas con otros datos: QR-004. Importe inválido: MOV-001.\n5. Cualquier error después del débito: rollback y SYS-001.\n6. Clave de API inválida: API-001 (ECUD18).',
         inc=I17, ext=E20 + '.', actor=TP)

    # ---- 4. Incluidos --------------------------------------------------------------------------
    G = 'incluidos'
    caso(G, 'ECUD16', 'Validar token y rol de sesión',
         'Comprobar, antes de cada operación protegida de TicketPremium, que el token existe y está vigente y que su rol permite la operación (RN-01, RN-02).',
         'Impedir que una petición sin sesión válida o con un rol no autorizado consulte o modifique datos.',
         'Una operación protegida de TicketPremium (ECUD2 a ECUD10) recibió una petición.',
         'Token válido y rol permitido: la operación continúa con la sesión disponible.\nEn otro caso, la operación no se ejecuta.',
         [('Envía una operación protegida con el token en la cabecera Authorization: Bearer.', 'El filtro de seguridad (@Protegido) intercepta la petición y lee el token.'),
          ('', 'Busca el token entre las sesiones activas y verifica que no hayan pasado 30 minutos desde su último uso; renueva el último acceso.'),
          ('', 'Compara el rol de la sesión (ADMIN o CLIENTE) con los roles permitidos para la operación.'),
          ('Recibe el resultado de la operación.', 'Deja la sesión (cédula y rol) disponible para el servicio y permite que la operación continúe.')],
         '1. Token ausente, inexistente o vencido: ECUD18 (AUTH-003).\n2. Rol no permitido: ECUD18 (AUTH-005).',
         ext=E18, actor=USR)
    caso(G, 'ECUD17', 'Validar clave de API',
         'Comprobar que cada petición a la Federación o al banco trae la clave de API configurada (RN-16).',
         'Que solo TicketPremium pueda consultar o modificar los datos de la Federación y del banco.',
         'Una operación de la Federación o del banco (ECUD11 a ECUD15) recibió una petición.',
         'Clave correcta: la operación continúa.\nClave ausente o incorrecta: la operación no se ejecuta.',
         [('Envía la petición con la clave en la cabecera X-Clave-Api.', 'El filtro FiltroClaveApi intercepta la petición y lee la cabecera.'),
          ('', 'Compara la clave con la configurada en db.properties del servidor.'),
          ('Recibe el resultado de la operación.', 'Si coincide, permite que la operación continúe.')],
         '1. Clave ausente o distinta: ECUD18 (API-001).',
         ext=E18, actor=TP)

    # ---- 5. Extendidos -------------------------------------------------------------------------
    G = 'extendidos'

    def ext_caso(ident, nombre, desc, meta, pre, post, deteccion, codigos, alt, extiende, actor=USR):
        caso(G, ident, nombre, desc, meta, pre, post,
             [('Envía la operación.', deteccion),
              ('', 'Deniega la operación y responde en JSON {estado, codigo, mensaje} con %s.' % codigos),
              ('Lee el mensaje.', 'El cliente muestra el mensaje con su código y conserva los datos escritos.')],
             alt, ext=extiende, actor=actor)

    ext_caso('ECUD18', 'Gestionar acceso denegado',
             'Rechazar un inicio de sesión con credenciales incorrectas, una operación con token ausente o vencido, un rol no autorizado o una clave de API inválida.',
             'Negar el acceso sin revelar datos y orientar al usuario a iniciar sesión o a usar solo las opciones de su rol.',
             'ECUD1, ECUD16 o ECUD17 detectaron que las credenciales, el token, el rol o la clave no son válidos.',
             'No se emite token ni se ejecuta la operación; con AUTH-003 el cliente borra la sesión local.',
             'Detecta usuario o clave incorrectos, un token que no es válido, un rol no permitido o una clave de API incorrecta.',
             '%s, %s, %s o %s' % (err('AUTH-001'), err('AUTH-003'), err('AUTH-005'), err('API-001')),
             '1. AUTH-001 no indica si falló el usuario o la clave.\n2. AUTH-003: el cliente vuelve al inicio de sesión.\n3. AUTH-005: el cliente permanece en el menú; los menús ya ocultan las opciones del otro rol.\n4. API-001: TicketPremium lo registra en el log y responde al usuario con INT-001 o INT-002.',
             'ECUD1 Iniciar sesión, ECUD16 Validar token y rol de sesión y ECUD17 Validar clave de API.', actor='Usuario / TicketPremium')
    ext_caso('ECUD19', 'Gestionar compra rechazada',
             'Rechazar una reserva o compra que incumple una regla de venta: asiento no disponible, carrito vacío, lleno o modificado, ocupante inválido, partido iniciado o sin disponibilidad en la Federación.',
             'Que nunca se venda dos veces un asiento ni se venda más de lo disponible.',
             'ECUD6, ECUD7 o ECUD12 detectaron una regla de venta incumplida.',
             'No se reserva ni se vende ningún asiento; en una compra se compensan los pasos ya hechos.',
             'Detecta la regla de venta incumplida.',
             'PAR-002, ASI-002, CAR-001, CAR-002, CAR-003, FAC-003, FAC-007 o FIFA-003 (HTTP 409 o 400)',
             '1. Con CAR-003 el usuario revisa el carrito y vuelve a comprar.\n2. Con FIFA-003 el usuario elige asientos de otra localidad.',
             'ECUD6 Gestionar carrito, ECUD7 Comprar boletos y ECUD12 Actualizar disponibilidad.', actor='Usuario / TicketPremium')
    ext_caso('ECUD20', 'Gestionar crédito o pago rechazado',
             'Rechazar un crédito que el cliente no puede recibir o un pago QR vencido, repetido o sin fondos.',
             'Que no se otorgue crédito sin respaldo ni se cobre un QR inválido.',
             'ECUD7, ECUD8, ECUD13, ECUD14 o ECUD15 detectaron un crédito o un pago no permitido.',
             'No se crea el crédito ni se mueve dinero; en una compra se compensan los pasos ya hechos.',
             'Detecta que el cliente no es sujeto de crédito o pide más del máximo, o que el cobro QR venció, ya se pagó o la cuenta no tiene saldo.',
             '%s, %s, %s, %s o %s' % (err('CRE-001'), err('CRE-002'), err('QR-002'), err('QR-003'), err('CTA-002')),
             '1. Con crédito rechazado el usuario puede comprar en EFECTIVO o con QR.\n2. Con QR vencido la factura pasa a ANULADA en la conciliación y el usuario compra de nuevo.\n3. TicketPremium reenvía al usuario el código del banco.',
             'ECUD7, ECUD8, ECUD13, ECUD14 y ECUD15.', actor='Usuario / TicketPremium')
    ext_caso('ECUD21', 'Gestionar servicio no disponible',
             'Responder de forma controlada cuando la Federación, el banco, Frankfurter, OSRM o una base de datos no responden.',
             'Que el usuario reciba un mensaje claro y que ninguna venta quede a medias.',
             'Una llamada a otro sistema superó los 40 segundos o devolvió error, o la base no respondió.',
             'La operación no se completa; si era una compra se compensa lo hecho. El error se registra en el log del servidor.',
             'Detecta el tiempo agotado, el error HTTP del sistema externo o la excepción de la base.',
             '%s, %s, %s, %s o %s' % (err('INT-001'), err('INT-002'), err('EXT-001'), err('EXT-004'), err('SYS-001')),
             '1. Si falla Frankfurter, las ventas en dólares siguen funcionando.\n2. Si falla OSRM, los estadios siguen visibles en el mapa.\n3. Si falla la Federación o el banco, el usuario reintenta más tarde.',
             'ECUD3, ECUD5, ECUD7, ECUD8, ECUD9 y ECUD10.')
    return C


GRUPOS = [
    ('ticket', '1. TICKETPREMIUM', 'Casos de uso de la comercializadora (RF-01 a RF-10), que el Administrador y el Cliente realizan desde las aplicaciones de consola, escritorio, web y móvil.', None),
    ('fifa', '2. FEDERACIÓN FIFA', 'Casos de uso de la Federación (RF-11 y RF-12). Su único actor es TicketPremium, que se identifica con la clave de API.',
     ('CU_General_Federacion_FIFA_REST_Java', 'Diagrama general de casos de uso de la Federación FIFA')),
    ('banco', '3. CORE BANCARIO', 'Casos de uso del banco (RF-13 a RF-15). Su único actor es TicketPremium, que se identifica con la clave de API.',
     ('CU_General_Core_Bancario_REST_Java', 'Diagrama general de casos de uso del Core bancario')),
    ('incluidos', '4. CASOS DE USO INCLUIDOS', 'Comportamiento común que reutilizan los casos de uso principales.', None),
    ('extendidos', '5. CASOS DE USO EXTENDIDOS', 'Manejo de errores y situaciones excepcionales.', None),
]


# ---------------------------------------------------------------------------------------------
def generar():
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

    p_imagen = next(copy.deepcopy(el) for el in hijos[i_intro + 1:i_fig] if el.find('.//' + qn('w:drawing')) is not None)
    p_leyenda_fig = _limpiar_ids(copy.deepcopy(hijos[i_fig]))
    poner_texto(hijos[i_intro], 'A continuación, se muestra la Especificación de Casos de Uso Detallada (ECUD) del sistema “TicketPremium FIFA 2026”, compuesto por tres servicios web RESTful en Java con bases de datos SQL Server: TicketPremium, la Federación FIFA y el Core bancario. Los casos de uso siguen el orden del ERS: primero los de TicketPremium, luego los de la Federación y los del banco; al final se detallan los casos de uso incluidos y extendidos. En el diagrama general de TicketPremium, el Administrador y el Cliente especializan al actor abstracto Usuario, que reúne los casos de uso que tienen en común; las cuatro aplicaciones cliente (consola, escritorio, web y móvil) también especializan a Usuario, porque cualquiera de los dos roles puede operar desde ellas. La Federación y el banco tienen un solo actor: TicketPremium.')
    for el in hijos[i_intro + 1:i_fig]:
        if el.find('.//' + qn('w:drawing')) is not None:
            for hijo in list(el):
                if hijo.tag != qn('w:pPr'):
                    el.remove(hijo)
            nombre = 'CU_General_TicketPremium_REST_Java'
            if not poner_imagen(doc, el, REVISION / (nombre + '.png'), 16, 20):
                poner_texto(el, '[Insertar diagrama: CU general (01_CASOS_USO/%s)]' % nombre)
    poner_seq(hijos[i_fig], 1, 'Diagrama general de casos de uso de TicketPremium')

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

    todos = casos()
    for g, titulo, intro, general in GRUPOS:
        agregar(poner_texto(copy.deepcopy(m['h1']), titulo))
        agregar(poner_texto(copy.deepcopy(m['p']), intro))
        if general:                          # diagrama general del sistema, antes de sus casos
            n_fig += 1
            img = copy.deepcopy(p_imagen)
            if not poner_imagen(doc, img, REVISION / (general[0] + '.png'), 16, 12):
                poner_texto(img, '[Insertar diagrama: 01_CASOS_USO/%s]' % general[0])
            agregar(img)
            agregar(poner_seq(copy.deepcopy(p_leyenda_fig), n_fig, general[1]))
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
            t.append(fila('estado', 'Activo', '1.0'))
            t.append(kv('Actor principal:', c['actor'], 'kv_meta'))
            t.append(fila('autores', AUTORES))
            t.append(fila('fechas', FECHA, FECHA))
            t.append(fila('pre', c['pre']))
            t.append(fila('post', c['post']))
            gr = copy.deepcopy(R['grafico'])
            ps = gr.findall(qn('w:tc'))[1].findall(qn('w:p'))
            for hijo in list(ps[0]):
                if hijo.tag != qn('w:pPr'):
                    ps[0].remove(hijo)
            if not poner_imagen(doc, ps[0], REVISION / (diagrama(c['id'], c['nombre']) + '.png'), 11, 18):
                poner_texto(ps[0], '[Insertar diagrama: 01_CASOS_USO/%s]' % diagrama(c['id'], c['nombre']))
            poner_seq(ps[-1], n_fig, 'Caso de uso ' + c['nombre'])
            t.append(gr)
            t.append(copy.deepcopy(R['titulo']))
            t.append(fila('flujo', c['nombre']))
            t.append(fila('cab', 'Actor', 'Sistema'))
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

    reemplazar_en_parrafos(body, [('EUREKABANK CON SOAP Y BDD LOCAL EN JAVA', 'TICKETPREMIUM FIFA 2026 CON RESTFUL Y BDD SQL SERVER EN JAVA'),
                                  ('CON SOAP Y BDD LOCAL EN JAVA', 'CON RESTFUL Y BDD SQL SERVER EN JAVA'),
                                  ('EUREKABANK', 'TICKETPREMIUM FIFA 2026'), ('01/11/2026', FECHA)])
    DESTINO.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(DESTINO))
    print('Generado:', DESTINO, '| ECUD:', n_tabla, '| figuras:', n_fig)


if __name__ == '__main__':
    generar()
