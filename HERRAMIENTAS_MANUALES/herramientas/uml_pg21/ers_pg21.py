"""Genera el ERS de pg2.1 TicketPremium FIFA 2026 (RESTful Java, SQL Server).

Uso:  py -3.15 -X utf8 ers_pg21.py

Plantilla de formato: el ERS de TG.1.1 (portada, estilos, índices y tablas), con el mismo armado que
uml_tg2/ers_tg2.py. Contenido: PARCIAL2/pg2.1/01. UML/BASE_UML_PG21.md (15 requisitos, acordados con el grupo),
contrastado con el código de los tres servidores de pg2.1/04. SERVIDOR y las bases de pg2.1/03. BDD.
"""
import copy
import sys
from pathlib import Path

import docx
from docx.oxml.ns import qn

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'uml_tg2'))
from docclon import Plantilla, _el, _limpiar_ids, estilo, poner_imagen, poner_texto, reemplazar_en_parrafos, texto  # noqa: E402

REPO = Path(__file__).resolve().parents[3]
PLANTILLA = REPO / 'PARCIAL1/TG.1.1. PAO202651_EUREKA_BDDLOCAL_SOAP_JAVA_NRC36884_GR03/01. UML/01 ERS/ERS_EUREKA_SOAP_JAVA_BDDLOCAL_GR03.docx'
DESTINO = REPO / 'PARCIAL2/pg2.1/01. UML/01 ERS/ERS_TICKETPREMIUM_FIFA_RESTFUL_JAVA_GR03.docx'
REVISION = Path(__file__).resolve().parents[1] / 'powerdesigner/tmp/revision'
FECHA = '19/12/2026'

# ---------------------------------------------------------------------------------------------
# Requisitos (código, caso de uso, requisito, actor), igual que BASE_UML_PG21.md
# ---------------------------------------------------------------------------------------------
RF_TP = [
    ('RF-01', 'Iniciar sesión', 'El sistema debe validar la cédula o el correo y la clave (BCrypt) del usuario y emitir un token de sesión con su rol (ADMIN o CLIENTE).', 'Usuario'),
    ('RF-02', 'Cerrar sesión', 'El sistema debe invalidar el token de la sesión.', 'Usuario'),
    ('RF-03', 'Gestionar catálogos del Mundial', 'El sistema debe registrar, consultar, modificar y eliminar países, estadios, localidades y partidos; al crear un partido genera sus asientos y lo sincroniza con la Federación.', 'Administrador'),
    ('RF-04', 'Gestionar clientes', 'El sistema debe registrar, consultar, modificar y eliminar los clientes de TicketPremium.', 'Administrador'),
    ('RF-05', 'Consultar partidos y asientos', 'El sistema debe listar los partidos a la venta con el precio y la disponibilidad que informa la Federación y mostrar el mapa de asientos de cada partido.', 'Usuario'),
    ('RF-06', 'Gestionar carrito', 'El sistema debe reservar asientos en el carrito del usuario por un tiempo limitado, quitarlos y vaciar el carrito.', 'Usuario'),
    ('RF-07', 'Comprar boletos', 'El sistema debe facturar los asientos del carrito con pago en efectivo, crédito directo del banco o código QR, coordinando la Federación y el banco con compensación si un paso falla.', 'Usuario'),
    ('RF-08', 'Pagar con código QR', 'El sistema debe mostrar el cobro QR de una factura pendiente y pagarlo desde una cuenta bancaria del cliente.', 'Cliente'),
    ('RF-09', 'Consultar facturas y crédito', 'El sistema debe listar las facturas del usuario, mostrar su detalle en otra moneda y la tabla de amortización del crédito.', 'Usuario'),
    ('RF-10', 'Consultar mapa y ruta al estadio', 'El sistema debe mostrar los estadios en un mapa y calcular con OSRM la ruta desde un punto de partida hasta el estadio.', 'Usuario'),
]
RF_FIFA = [
    ('RF-11', 'Consultar partidos y disponibilidad', 'La Federación debe informar sus partidos y, por cada localidad, el precio base y los asientos disponibles.', 'TicketPremium'),
    ('RF-12', 'Actualizar disponibilidad', 'La Federación debe disminuir la disponibilidad de una localidad por cada venta y reintegrarla si la venta se anula, sin aplicar dos veces la misma referencia.', 'TicketPremium'),
]
RF_BANCO = [
    ('RF-13', 'Evaluar sujeto de crédito', 'El banco debe determinar si un cliente es sujeto de crédito y calcular su monto máximo.', 'TicketPremium'),
    ('RF-14', 'Otorgar crédito', 'El banco debe simular, otorgar con su tabla de amortización y anular créditos de cuota fija.', 'TicketPremium'),
    ('RF-15', 'Cobrar con código QR', 'El banco debe generar cobros con código QR, mostrarlos, pagarlos debitando y acreditando las cuentas en una sola transacción y anularlos.', 'TicketPremium'),
]

# (RF, sistema, método, ruta, parámetros)
OPERACIONES = [
    ('RF-01', 'TicketPremium', 'POST', '/autenticacion/login', 'JSON: usuario (cédula o correo), clave'),
    ('RF-02', 'TicketPremium', 'POST', '/autenticacion/logout', '—'),
    ('RF-02', 'TicketPremium', 'GET', '/autenticacion/sesion', '—'),
    ('RF-03', 'TicketPremium', 'GET, POST', '/paises, /estadios, /localidades, /partidos', 'JSON con los datos del registro (POST)'),
    ('RF-03', 'TicketPremium', 'GET, PUT, DELETE', '/paises/{codigo}, /estadios/{codigo}, /localidades/{codigo}, /partidos/{codigo}', 'codigo (ruta); JSON (PUT)'),
    ('RF-04', 'TicketPremium', 'GET, POST', '/clientes', 'JSON: cedula, nombre, apellido, fechaNacimiento, genero, telefono, email, rol, clave'),
    ('RF-04', 'TicketPremium', 'GET, PUT, DELETE', '/clientes/{cedula}', 'cedula (ruta); JSON (PUT)'),
    ('RF-05', 'TicketPremium', 'GET', '/catalogo/partidos, /catalogo/partidos/{codigo}', 'codigo (ruta)'),
    ('RF-05', 'TicketPremium', 'GET', '/catalogo/partidos/{codigo}/asientos', 'codigo (ruta)'),
    ('RF-05', 'TicketPremium', 'GET', '/reportes/ventas/{partido}', 'partido (ruta); solo ADMIN'),
    ('RF-06', 'TicketPremium', 'GET, DELETE', '/carrito', '—'),
    ('RF-06', 'TicketPremium', 'POST, DELETE', '/carrito/asientos/{codigo}', 'codigo del asiento (ruta)'),
    ('RF-07', 'TicketPremium', 'POST', '/facturas/simulacion', 'JSON: clienteCedula, formaPago, plazoMeses, moneda'),
    ('RF-07', 'TicketPremium', 'POST', '/facturas', 'JSON: clienteCedula, formaPago (EFECTIVO, CREDITO o QR), plazoMeses, ocupantes [asiento, nombre, cedula], moneda'),
    ('RF-07', 'TicketPremium', 'GET', '/conversion, /conversion/monedas', 'importe, destino (consulta)'),
    ('RF-08', 'TicketPremium', 'GET', '/pagos-qr/{token}, /pagos-qr/{token}/imagen', 'token (ruta)'),
    ('RF-08', 'TicketPremium', 'POST', '/pagos-qr/{token}/pagar', 'token (ruta); JSON: cuentaOrigen, claveIdempotencia'),
    ('RF-08', 'TicketPremium', 'GET', '/cuentas-bancarias', '—'),
    ('RF-09', 'TicketPremium', 'GET', '/facturas, /facturas/{numero}', 'numero (ruta), moneda (consulta)'),
    ('RF-09', 'TicketPremium', 'GET', '/facturas/{numero}/amortizacion, /creditos', 'numero (ruta), cedula (consulta, solo ADMIN)'),
    ('RF-10', 'TicketPremium', 'GET', '/mapa-estadios/estadios', '—'),
    ('RF-10', 'TicketPremium', 'GET', '/mapa-estadios/ruta', 'estadio, lat, lon (consulta)'),
    ('RF-11', 'Federación FIFA', 'GET', '/partidos, /partidos/{codigo}, /partidos/{codigo}/localidades', 'codigo (ruta)'),
    ('RF-11', 'Federación FIFA', 'GET', '/localidades/{codigo}', 'codigo (ruta)'),
    ('RF-12', 'Federación FIFA', 'POST', '/localidades/{codigo}/decrementar, /localidades/{codigo}/reintegrar', 'codigo (ruta); JSON: cantidad, referencia'),
    ('RF-03', 'Federación FIFA', 'POST, PUT, DELETE', '/partidos, /partidos/{codigo}', 'JSON: codigo, equipoLocal, equipoVisitante, fechaHora, estadioCodigo, localidades'),
    ('RF-13', 'Core bancario', 'GET', '/clientes/{cedula}/sujeto-credito, /clientes/{cedula}/monto-maximo', 'cedula (ruta)'),
    ('RF-08', 'Core bancario', 'GET', '/clientes/{cedula}/cuentas', 'cedula (ruta)'),
    ('RF-14', 'Core bancario', 'GET', '/creditos/simulacion', 'monto, plazo (consulta)'),
    ('RF-14', 'Core bancario', 'POST', '/creditos', 'JSON: cedula, monto, plazoMeses, referencia'),
    ('RF-14', 'Core bancario', 'GET', '/creditos, /creditos/{codigo}, /creditos/{codigo}/amortizacion', 'cedula (consulta), codigo (ruta)'),
    ('RF-14', 'Core bancario', 'PUT', '/creditos/{codigo}/anular', 'codigo (ruta)'),
    ('RF-15', 'Core bancario', 'POST', '/cobros-qr', 'JSON: cuentaDestino, importe, concepto, referencia, minutosVigencia'),
    ('RF-15', 'Core bancario', 'GET', '/cobros-qr/{token}, /cobros-qr/{token}/imagen, /cobros-qr/{token}/pago', 'token (ruta)'),
    ('RF-15', 'Core bancario', 'POST', '/cobros-qr/{token}/pagar', 'token (ruta); JSON: cuentaOrigen, cedula, claveIdempotencia'),
    ('RF-15', 'Core bancario', 'PUT', '/cobros-qr/{token}/anular', 'token (ruta)'),
]

# código, mensaje, HTTP, sistema, RF (de los enum CodigoError de los tres servidores)
CODIGOS = [
    ('OK-000', 'Operación realizada correctamente.', '200', 'Todos', 'Todos'),
    ('AUTH-001', 'Usuario o contraseña incorrectos.', '401', 'TicketPremium', 'RF-01'),
    ('AUTH-003', 'Sesión ausente, inválida o vencida.', '401', 'TicketPremium', 'RF-02 a RF-10'),
    ('AUTH-005', 'No tiene permiso para esta operación.', '403', 'TicketPremium', 'RF-03, RF-04, RF-05 (reporte)'),
    ('API-001', 'Clave de API ausente o inválida.', '401', 'FIFA, Banco', 'RF-11 a RF-15'),
    ('DATA-001', 'Datos incompletos o con formato inválido.', '400', 'Todos', 'Todos'),
    ('REC-001', 'El registro no existe.', '404', 'TicketPremium', 'RF-03'),
    ('REC-002', 'Ya existe un registro con ese código.', '409', 'TicketPremium', 'RF-03'),
    ('REC-003', 'El registro tiene datos que dependen de él y no se puede eliminar.', '409', 'TicketPremium', 'RF-03, RF-04'),
    ('REC-004', 'El registro relacionado no existe.', '404', 'TicketPremium', 'RF-03'),
    ('CLI-001', 'El cliente no existe.', '404', 'TicketPremium', 'RF-04, RF-07'),
    ('CLI-002', 'Ya existe un cliente con esa cédula o correo.', '409', 'TicketPremium', 'RF-04'),
    ('PAR-001', 'El partido no existe o no está a la venta.', '404', 'TicketPremium', 'RF-05, RF-06'),
    ('PAR-002', 'El partido ya comenzó o ya se jugó.', '409', 'TicketPremium', 'RF-05 a RF-07'),
    ('ASI-001', 'El asiento no existe.', '404', 'TicketPremium', 'RF-06'),
    ('ASI-002', 'El asiento no está disponible.', '409', 'TicketPremium', 'RF-06'),
    ('ASI-003', 'El asiento no está en su carrito.', '409', 'TicketPremium', 'RF-06'),
    ('CAR-001', 'El carrito está vacío.', '400', 'TicketPremium', 'RF-07'),
    ('CAR-002', 'El carrito llegó al máximo de asientos.', '409', 'TicketPremium', 'RF-06'),
    ('CAR-003', 'El carrito cambió mientras se facturaba; revíselo e intente de nuevo.', '409', 'TicketPremium', 'RF-07'),
    ('FAC-001', 'La factura no existe.', '404', 'TicketPremium', 'RF-09'),
    ('FAC-002', 'Forma de pago inválida: EFECTIVO, CREDITO o QR.', '400', 'TicketPremium', 'RF-07'),
    ('FAC-003', 'Cada ocupante debe corresponder a un asiento del carrito, con nombre y cédula válidos.', '400', 'TicketPremium', 'RF-07'),
    ('FAC-004', 'La factura no se pagó con crédito directo.', '404', 'TicketPremium', 'RF-09'),
    ('FAC-005', 'El cobro QR no corresponde a una factura pendiente.', '404', 'TicketPremium', 'RF-08'),
    ('FAC-006', 'El plazo del crédito debe estar entre 3 y 18 meses.', '400', 'TicketPremium', 'RF-07'),
    ('FAC-007', 'Una persona no puede ocupar dos asientos a la vez.', '409', 'TicketPremium', 'RF-07'),
    ('CNV-001', 'Moneda no admitida.', '400', 'TicketPremium', 'RF-07, RF-09'),
    ('EST-001', 'El estadio no tiene ubicación registrada.', '404', 'TicketPremium', 'RF-10'),
    ('INT-001', 'La Federación (FIFA) no está disponible.', '503', 'TicketPremium', 'RF-03, RF-05, RF-07'),
    ('INT-002', 'El Banco no está disponible.', '503', 'TicketPremium', 'RF-07 a RF-09'),
    ('EXT-001', 'El servicio de tasas de cambio no está disponible.', '503', 'TicketPremium', 'RF-07, RF-09'),
    ('EXT-004', 'No se pudo calcular la ruta hasta el estadio con OSRM.', '503', 'TicketPremium', 'RF-10'),
    ('FIFA-001', 'El partido no existe.', '404', 'FIFA', 'RF-11, RF-03'),
    ('FIFA-002', 'La localidad no existe.', '404', 'FIFA', 'RF-11, RF-12'),
    ('FIFA-003', 'No hay disponibilidad suficiente en la localidad.', '409', 'FIFA', 'RF-12'),
    ('FIFA-004', 'La referencia ya se usó con otra cantidad.', '409', 'FIFA', 'RF-12'),
    ('FIFA-005', 'No hay una venta con esa referencia para reintegrar.', '404', 'FIFA', 'RF-12'),
    ('CLI-001 (Banco)', 'La cédula no corresponde a un cliente del banco.', '404', 'Banco', 'RF-13, RF-14'),
    ('CRE-001', 'El cliente no es sujeto de crédito.', '409', 'Banco', 'RF-13, RF-14'),
    ('CRE-002', 'El monto supera el crédito máximo aprobado.', '409', 'Banco', 'RF-14'),
    ('CRE-003', 'El plazo debe estar entre 3 y 18 meses.', '400', 'Banco', 'RF-14'),
    ('CRE-004', 'El crédito no existe.', '404', 'Banco', 'RF-14'),
    ('CRE-005', 'La referencia ya se usó en otro crédito.', '409', 'Banco', 'RF-14'),
    ('CRE-006', 'El crédito no está activo y no se puede anular.', '409', 'Banco', 'RF-14'),
    ('MOV-001', 'El importe debe ser mayor que cero y tener como máximo dos decimales.', '400', 'Banco', 'RF-14, RF-15'),
    ('CTA-001', 'La cuenta no existe o no pertenece al cliente.', '404', 'Banco', 'RF-15'),
    ('CTA-002', 'Saldo insuficiente en la cuenta.', '409', 'Banco', 'RF-15'),
    ('QR-001', 'El cobro QR no existe.', '404', 'Banco', 'RF-15'),
    ('QR-002', 'El cobro QR está vencido.', '409', 'Banco', 'RF-15'),
    ('QR-003', 'El cobro QR ya fue pagado o anulado.', '409', 'Banco', 'RF-15'),
    ('QR-004', 'La referencia o la clave de idempotencia ya se usaron con otros datos.', '409', 'Banco', 'RF-15'),
    ('QR-005', 'La cuenta de origen es la misma cuenta que recibe el cobro.', '400', 'Banco', 'RF-15'),
    ('SYS-001', 'No se pudo completar la operación; servicio o base de datos no disponible.', '500', 'Todos', 'Todos'),
]


def ficha(codigo, nombre, descripcion, objetivo, comentarios, importancia='Alta'):
    return [[codigo, nombre], ['Descripción', descripcion], ['Objetivo', objetivo], ['Importancia', importancia],
            ['Estado', 'Aprobado'], ['Estabilidad', 'Alta'], ['Comentarios', comentarios]]


def rnf(codigo, nombre, descripcion, importancia='Alta'):
    return ('ficha', 'Requerimiento no funcional ' + nombre,
            [[codigo, nombre], ['Descripción', descripcion], ['Importancia', importancia], ['Estado', 'Aprobado']])


def op(rf):
    return '; '.join('%s /api%s' % (o[2], o[3]) for o in OPERACIONES
                     if o[0] == rf and (o[1] == 'TicketPremium' or rf in ('RF-11', 'RF-12', 'RF-13', 'RF-14', 'RF-15')))


def ent(rf, extra, seguridad='token en Authorization: Bearer'):
    if rf == 'RF-01':
        return 'Operación: %s. Entrada: %s.' % (op(rf), extra)
    return 'Operación: %s. Entrada: %s%s.' % (op(rf), seguridad, '' if extra == 'ninguna' else ', ' + extra)


# ---------------------------------------------------------------------------------------------
def contenido():
    API = 'clave de API en la cabecera X-Clave-Api'
    caso = [
        ('p', 'La empresa TicketPremium S.A. comercializa los boletos del Mundial de Fútbol FIFA 2026, que se juega en dieciséis estadios de Estados Unidos, México y Canadá. Para vender necesita integrarse con dos sistemas externos: el de la Federación Internacional de Fútbol (FIFA), dueño de los partidos y de la disponibilidad de cada localidad, y el Core de un banco, que otorga crédito directo a los compradores y procesa los pagos con código QR.'),
        ('p', 'Se desea implementar un sistema de servicios de software basado en una Arquitectura Orientada a Servicios (SOA), la cual se atiene a las siguientes características:'),
        ('li_caso', '**Tres sistemas independientes:** TicketPremium (comercializadora), la Federación FIFA y el Core bancario son tres servicios web RESTful, cada uno con su propia base de datos en SQL Server (TicketPremiumDB, FifaDB y BancoDB). Ningún sistema accede a la base de otro: se comunican solo por sus API REST, protegidas con una clave de API.'),
        ('li_caso', '**Dos roles de usuario:** el administrador mantiene los catálogos (países, estadios, localidades y partidos) y los clientes, vende a cualquier cliente y consulta el reporte de ventas; el cliente compra para sí mismo, paga con código QR y consulta sus facturas. Ambos inician sesión con su cédula o correo y reciben un token con su rol.'),
        ('li_caso', '**Venta de boletos:** el usuario reserva asientos en un carrito (10 minutos, hasta 20 asientos) y los factura con una de tres formas de pago: efectivo (12 % de descuento), crédito directo del banco (3 a 18 meses) o código QR del banco. La factura aplica IVA del 15 % y registra el nombre y la cédula del ocupante de cada asiento.'),
        ('li_caso', '**Integración entre sistemas (saga):** cada compra baja la disponibilidad en la Federación y, según la forma de pago, aprueba un crédito o genera un cobro QR en el banco; si un paso falla, los anteriores se compensan (el banco anula, la Federación reintegra y los asientos vuelven al carrito).'),
        ('li_caso', '**Servicios externos (mashup):** TicketPremium convierte los importes a USD, MXN, CAD o EUR con la API Frankfurter y calcula la ruta hasta el estadio con OSRM; el banco dibuja el código QR con ZXing. Los clientes reciben todo por la misma API REST.'),
        ('li_caso', '**Multicanal:** la aplicación se despliega como cliente de consola, cliente de escritorio (Java Swing), aplicación web y aplicación móvil (Android con Java (modelo, controlador y servicio) y Kotlin con Jetpack Compose (vista)); todos consumen la API de TicketPremium y aplican el patrón MVC.'),
        ('li_caso', 'Las reglas de negocio se validan siempre en el servidor y toda respuesta es estructurada: estado, código, mensaje y datos.'),
        ('li_caso', 'El sistema será desarrollado con Java 21, Jakarta EE 11 y Payara Server 7, con una API REST (Jakarta RESTful Web Services) en JSON y bases de datos SQL Server.'),
    ]

    lista = lambda filas: [['Código', 'Requerimiento', 'Caso de uso', 'Actor']] + filas
    B = []
    B += [('h1', 'Introducción'),
          ('p', 'Este documento de Especificación de Requerimientos de Software (ERS) sigue la norma IEEE 830 y forma parte de la documentación previa al desarrollo del sistema “TicketPremium FIFA 2026” (pg2.1). Detalla la arquitectura, las interfaces y los comportamientos funcionales de una solución de venta de boletos basada en servicios web RESTful en Java, compuesta por tres sistemas —TicketPremium, la Federación FIFA y el Core bancario— con bases de datos SQL Server, que integra servicios externos y es consumida por cuatro clientes: consola, escritorio Java Swing, web y móvil Android.'),
          ('h1', 'Propósito'),
          ('p', 'El propósito del presente documento es listar, definir y detallar los requerimientos funcionales y no funcionales de los tres sistemas, de manera que sirva como referencia única para el diseño, la implementación y las pruebas de los servidores, de las bases de datos y de los cuatro clientes.'),
          ('p', 'Está dirigido a los integrantes del equipo de desarrollo y al docente tutor, y establece el escenario para la fase de diseño (casos de uso detallados, diagramas UML y modelo de datos).'),
          ('h1', 'Alcance'),
          ('p', 'El sistema automatiza la venta de boletos del Mundial y su integración con la Federación y el banco. Sus requisitos se organizan por sistema, en este orden:'),
          ('li', 'TicketPremium (RF-01 a RF-10): sesión, catálogos, clientes, partidos y asientos, carrito, compra con tres formas de pago, pago QR, facturas y crédito, y mapa con ruta al estadio.'),
          ('li', 'Federación FIFA (RF-11 y RF-12): partidos, disponibilidad por localidad y su actualización por cada venta.'),
          ('li', 'Core bancario (RF-13 a RF-15): evaluación de sujeto de crédito, otorgamiento de crédito con tabla de amortización y cobro con código QR.'),
          ('p', 'Fuera del alcance. No forman parte de esta versión: la apertura de cuentas y el registro de clientes del banco (se cargan con los scripts), el pago de las cuotas del crédito, la devolución de boletos ya pagados, la impresión física del boleto y el despliegue de los servidores en la nube.'),
          ('p', 'Con este enfoque, cada sistema conserva sus datos y sus reglas; TicketPremium orquesta la venta y los cuatro clientes la consumen de la misma forma.'),
          ('h1', 'Definiciones, Acrónimos y Abreviaturas'),
          ('h2', 'Definiciones'),
          ('tabla', 'Definiciones', [
              ['TÉRMINO', 'DEFINICIÓN'],
              ['Arquitectura Orientada a Servicios (SOA)', 'Estilo arquitectónico en el que los componentes de software se exponen como servicios reutilizables que se comunican mediante protocolos estándar.'],
              ['REST', 'Estilo arquitectónico que expone recursos identificados por URL y manipulados con los métodos de HTTP.'],
              ['Jakarta REST / JSON', 'API de Java para publicar recursos REST y formato de texto en que viajan los datos.'],
              ['Localidad', 'Zona de un estadio con su precio base (palco VIP norte y sur, tribuna lateral, general cabecera norte y sur).'],
              ['Disponibilidad', 'Cantidad de asientos que la Federación todavía permite vender en una localidad de un partido.'],
              ['Carrito', 'Conjunto de asientos reservados temporalmente por un usuario antes de facturarlos.'],
              ['Ocupante', 'Persona (nombre y cédula) que se sentará en un asiento; puede ser distinta del comprador.'],
              ['Sujeto de crédito', 'Cliente del banco que cumple las condiciones para recibir un crédito directo.'],
              ['Tabla de amortización', 'Plan de pagos de un crédito: por cada cuota, su valor, interés, capital y saldo.'],
              ['Cobro QR', 'Solicitud de pago del banco identificada por un token que se muestra como código QR y vence en minutos.'],
              ['Saga con compensación', 'Secuencia de pasos en varios sistemas en la que, si un paso falla, se deshacen los anteriores con operaciones inversas.'],
              ['Idempotencia', 'Propiedad por la cual repetir la misma petición (misma referencia o clave) produce el mismo resultado sin efectos adicionales.'],
              ['Clave de API', 'Secreto compartido con el que TicketPremium se identifica ante la Federación y el banco.'],
              ['Token y rol', 'Cadena emitida al iniciar sesión que identifica al usuario y su rol (ADMIN o CLIENTE); vence tras 30 minutos sin uso.'],
              ['Mashup', 'Aplicación que combina datos propios con los de servicios externos; aquí TicketPremium combina sus datos con la Federación, el banco, Frankfurter y OSRM.'],
              ['MVC', 'Patrón Modelo-Vista-Controlador que separa los datos, la presentación y la lógica de control de una aplicación.'],
          ]),
          ('h2', 'Acrónimos y abreviaturas'),
          ('tabla', 'Acrónimos y abreviaturas', [
              ['Acrónimo/ Abreviatura', 'Significado'],
              ['SOA', 'Arquitectura Orientada a Servicios (Service-Oriented Architecture).'],
              ['REST', 'Representational State Transfer.'],
              ['JSON', 'JavaScript Object Notation.'],
              ['HTTP', 'Protocolo de Transferencia de Hipertexto.'],
              ['API', 'Interfaz de Programación de Aplicaciones.'],
              ['FIFA', 'Federación Internacional de Fútbol Asociado.'],
              ['IVA', 'Impuesto al Valor Agregado.'],
              ['QR', 'Código de respuesta rápida (Quick Response).'],
              ['OSRM', 'Open Source Routing Machine.'],
              ['OSM', 'OpenStreetMap.'],
              ['BCrypt', 'Función de hash de contraseñas con sal y costo configurable.'],
              ['JDBC / DAO', 'Java Database Connectivity / Objeto de Acceso a Datos.'],
              ['ACID', 'Atomicidad, Consistencia, Aislamiento y Durabilidad.'],
              ['MVC', 'Modelo-Vista-Controlador.'],
              ['ERS / ECUD', 'Especificación de Requisitos de Software / Especificación de Casos de Uso Detallada.'],
              ['RF / RNF / RN', 'Requisito Funcional / No Funcional / Regla de Negocio.'],
          ]),
          ('h1', 'Referencias'),
          ('tabla', 'Referencias', [
              ['Referencia', 'Titulo', 'Ruta', 'Fecha', 'Autor'],
              ['1.', 'Standard IEEE 830', 'De la plantilla de formato del documento © & Coloriuris http://www.qualitatis.org', '1998', 'IEEE'],
              ['2.', 'Caso de estudio TicketPremium FIFA 2026 y scripts de las bases', 'PARCIAL2/pg2.1/03. BDD/originales', '2026', 'Docente de la asignatura'],
              ['3.', 'Base de información UML de pg2.1', 'PARCIAL2/pg2.1/01. UML/BASE_UML_PG21.md', '19/12/2026', 'Grupo 03 – NRC 36884'],
              ['4.', 'Taller 2.3 Mashup (conversión de monedas, mapas y pago QR)', 'PARCIAL2/Taller2_3', '30/11/2026', 'Grupo 03 – NRC 36884'],
              ['5.', 'ERS EX.1.1 BanQuito y Comercializadora de celulares', 'ERS_BANQUITO_CELULARES_RESTFUL_JAVA_GR03.docx', '2026', 'Grupo 03 – NRC 36884'],
              ['6.', 'Frankfurter API', 'https://frankfurter.dev/', '2026', 'Frankfurter'],
              ['7.', 'OSRM API Documentation', 'https://project-osrm.org/docs/v5.24.0/api/', '2026', 'Project OSRM'],
              ['8.', 'Jakarta EE 11 Platform', 'https://jakarta.ee/specifications/platform/11/', '2025', 'Eclipse Foundation'],
              ['9.', 'Microsoft SQL Server documentation', 'https://learn.microsoft.com/sql/sql-server/', '2026', 'Microsoft'],
          ]),
          ('h1', 'Visión General del Documento'),
          ('p', 'Este documento consta de tres módulos. El primero contiene la introducción y una visión general de la ERS. El segundo describe el sistema: su perspectiva, funciones, entorno, usuarios, restricciones y dependencias. El tercero define, por sistema (TicketPremium, Federación FIFA y Core bancario), los requisitos, las reglas de negocio, los códigos de respuesta y los requisitos no funcionales.'),
          ('h1', 'Descripción General'),
          ('p', 'El sistema se compone de tres servicios web RESTful publicados en Payara Server 7, cada uno con su base de datos SQL Server. TicketPremium es el único que atiende a los usuarios: orquesta la venta e integra, desde el servidor, la Federación FIFA, el Core bancario, Frankfurter y OSRM.'),
          ('h2', 'Perspectiva del Producto'),
          ('p', 'Los tres servidores (WS_TICKETPREMIUM_JAVA_REST, WS_FIFA_JAVA_REST y WS_BANCO_JAVA_REST) se organizan en las mismas capas: recursos JAX-RS (controladores), servicios con las reglas de negocio, acceso a datos (DAO con JDBC y HikariCP), modelo, seguridad y vista (DTO). TicketPremium agrega la capa de integración con los clientes REST de la Federación y del banco y con Frankfurter y OSRM. Los cuatro clientes consumen solo la API de TicketPremium y aplican internamente el patrón MVC.'),
          ('figura', 'Diagrama de arquitectura del sistema', 'arquitectura con los 4 clientes, Payara con los 3 servicios por capas, SQL Server con las 3 bases, Frankfurter y OSRM (05_ARQUITECTURA)'),
          ('h2', 'Funciones del Producto (software)'),
          ('p', 'Las funciones del sistema se agrupan por sistema:'),
          ('li', 'TicketPremium: autenticar al usuario y emitir un token con su rol, mantener catálogos y clientes, mostrar partidos y asientos, reservar en el carrito, facturar con efectivo, crédito o QR, pagar el QR, consultar facturas, convertir monedas y calcular la ruta al estadio.'),
          ('li', 'Federación FIFA: publicar los partidos y la disponibilidad de cada localidad y actualizarla por cada venta o anulación.'),
          ('li', 'Core bancario: evaluar al cliente, otorgar y anular créditos con su tabla de amortización y procesar los cobros con código QR.'),
          ('li', 'Transversal: validar en el servidor todas las reglas de negocio, proteger cada API (token o clave de API) y responder siempre de forma estructurada.'),
          ('figura', 'Diagrama de casos de uso general del sistema', 'CU general de TicketPremium con el actor abstracto Usuario, que especializan Administrador, Cliente y las cuatro aplicaciones cliente (01_CASOS_USO)'),
          ('h2', 'Condiciones del Entorno'),
          ('p', 'Los tres servidores se despliegan en el mismo dominio de Payara Server 7 (puerto 8080) y cada uno se conecta por JDBC a su base en SQL Server (instancia local SQL Server 2022 Express o la instancia del grupo en AWS RDS por el túnel SSM). TicketPremium llama a la Federación y al banco por HTTP con su clave de API, y a Frankfurter y OSRM por HTTPS. Se definen los siguientes ambientes:'),
          ('tabla', 'Ambientes de ejecución', [
              ['Ambiente', 'Base de datos', 'Configuración', 'Uso'],
              ['Desarrollo', 'SQL Server Express local con TCP/IP en el puerto 1433.', 'db.properties de cada servidor con su base, usuario (usr_ticket, usr_fifa, usr_banco) y claves de API.', 'Construcción y pruebas de cada integrante.'],
              ['Integración y pruebas', 'SQL Server local o AWS RDS SQL Server por el túnel (127.0.0.1:1434).', 'Las tres bases cargadas con los scripts 01, 02 y 00 de 03. BDD.', 'Pruebas con los cuatro clientes y las compras de punta a punta.'],
              ['Presentación', 'Igual que integración, con los datos recargados el día de la demostración.', 'Los scripts del banco se recargan porque las reglas de crédito dependen de la fecha.', 'Demostración con los cuatro clientes conectados.'],
          ]),
          ('h2', 'Características de los Usuarios'),
          ('p', 'TicketPremium tiene dos tipos de usuario final. La Federación y el banco no tienen usuarios humanos: su único consumidor es TicketPremium.'),
          ('ficha', 'Usuario administrador', [['Tipo de usuario', 'Administrador (rol ADMIN)'], ['Formación', 'Personal de TicketPremium que conoce el calendario del Mundial y la venta de boletos.'], ['Habilidades', 'Manejo de interfaces gráficas y de consola.'], ['Actividades', 'Mantener países, estadios, localidades, partidos y clientes, vender boletos a cualquier cliente y consultar el reporte de ventas por partido.']]),
          ('ficha', 'Usuario cliente', [['Tipo de usuario', 'Cliente (rol CLIENTE)'], ['Formación', 'No requerida.'], ['Habilidades', 'Uso de aplicaciones web o móviles; cámara del celular para leer el código QR.'], ['Actividades', 'Consultar partidos y asientos, comprar boletos para sí mismo, pagar con QR, consultar sus facturas y créditos y ver la ruta al estadio.']]),
          ('h2', 'Interfaces Externas'),
          ('p', 'Las interfaces externas son: las tres bases SQL Server, a las que cada servidor accede solo a la suya (TicketPremiumDB con 9 tablas, FifaDB con 4 y BancoDB con 7); las API REST de la Federación y del banco, que consume TicketPremium; la API Frankfurter (tipos de cambio); el servicio OSRM (rutas); y las teselas de OpenStreetMap, que solo usan los clientes con mapa. Los clientes nunca acceden a las bases, a la Federación, al banco ni a Frankfurter u OSRM.'),
          ('figura', 'Modelo entidad-relación de TicketPremiumDB', 'MER físico de TicketPremiumDB (02. MER)'),
          ('figura', 'Modelo entidad-relación de FifaDB', 'MER físico de FifaDB (02. MER)'),
          ('figura', 'Modelo entidad-relación de BancoDB', 'MER físico de BancoDB (02. MER)'),
          ('h2', 'Restricciones'),
          ('li', 'Cada sistema tiene su propia base SQL Server y su propio usuario de base con permisos mínimos; ningún sistema lee la base de otro.'),
          ('li', 'La comunicación entre sistemas es solo por REST con clave de API; la de los clientes con TicketPremium, solo con token de sesión.'),
          ('li', 'El backend se programa en Java 21 con Jakarta EE 11 (Jakarta REST, CDI y MicroProfile Config) sobre Payara Server 7.'),
          ('li', 'Los servicios externos son gratuitos y sin clave (Frankfurter, servidor público de OSRM y teselas de OSM); se deben respetar sus límites de uso.'),
          ('li', 'Los clientes y las cuentas del banco se cargan con los scripts SQL; el banco solo modifica saldos e inserta movimientos, créditos, cuotas, cobros y pagos.'),
          ('li', 'Los diagramas se elaboran con PowerDesigner y los clientes con las tecnologías indicadas: consola en Java, escritorio en Java Swing, web con Servlets y JSP, y móvil en Android con Java (modelo, controlador y servicio) y Kotlin con Jetpack Compose (vista).'),
          ('h2', 'Suposiciones y Dependencias'),
          ('p', 'Se depende de que los tres servidores estén desplegados y de que las claves de API configuradas en TicketPremium coincidan con las de la Federación y el banco.'),
          ('p', 'Se depende de los servicios externos Frankfurter y OSRM; si no responden, TicketPremium informa el error (EXT-001 o EXT-004) sin afectar a las ventas en dólares.'),
          ('p', 'Se depende del controlador JDBC mssql-jdbc, de HikariCP, de Gson, de jbcrypt, de ZXing y de la implementación de Jakarta REST incluida en Payara.'),
          ('p', 'Si el cliente necesita cambiar algún requisito, se realiza con 7 días laborales de anticipación; el requisito afectado cambia tanto en el desarrollo como en el documento.'),
          ]

    B += [('h1', 'Especificación de Requerimientos'),
          ('h2', 'Requisitos comunes de las interfaces'),
          ('h3', 'Interfaces de usuario'),
          ('p', 'Los clientes gráficos (escritorio Java Swing, web y móvil Android) comparten la misma identidad visual y las mismas pantallas: inicio de sesión, menú según el rol, mantenimiento de catálogos y clientes (solo ADMIN), catálogo de partidos con el mapa de asientos, carrito, compra con simulación de la factura, pago QR con la imagen del código, facturas con conversión de moneda y tabla de amortización, y mapa de estadios con la ruta. El cliente de consola presenta menús numéricos y muestra los asientos y la ruta como tablas.'),
          ('h3', 'Interfaces de hardware'),
          ('tablacopia', 'Requisitos de interfaces de hardware', 'hardware'),
          ('li', 'Cámara del dispositivo móvil para leer el código QR y GPS del celular como punto de partida de la ruta.'),
          ('h3', 'Interfaces de software'),
          ('tabla', 'Interfaces de software', [
              ['Componente', 'Detalles', 'Definición', 'Propósito'],
              ['Sistema operativo', 'Windows 11 / Android 7 (API 24) o superior', 'Sistemas operativos de los equipos y celulares.', 'Ejecutar los servidores y los clientes.'],
              ['Lenguaje y plataforma', 'Java SE 21 (LTS), Jakarta EE 11, Maven', 'Lenguaje y APIs empresariales de Java.', 'Construir los servidores y los clientes Java.'],
              ['Servidor de aplicaciones', 'Payara Server 7 Community', 'Servidor compatible con Jakarta EE.', 'Alojar los tres servidores y el cliente web.'],
              ['Base de datos', 'Microsoft SQL Server 2022 (Express local o AWS RDS)', 'Gestor de base de datos relacional.', 'Almacenar TicketPremiumDB, FifaDB y BancoDB.'],
              ['Cliente de base de datos', 'SQL Server Management Studio, DBeaver o sqlcmd', 'Herramientas para ejecutar scripts.', 'Cargar y verificar las bases.'],
              ['Tipos de cambio', 'Frankfurter API (HTTPS, JSON, sin clave)', 'Servicio público de tasas de referencia del BCE.', 'Convertir importes (RF-07, RF-09).'],
              ['Rutas', 'OSRM (HTTPS, JSON)', 'Motor de rutas sobre datos de OpenStreetMap.', 'Calcular la ruta al estadio (RF-10).'],
              ['Mapas', 'Teselas de OpenStreetMap; Leaflet, osmdroid y JXMapViewer2', 'Mapas libres y librerías que los dibujan.', 'Mostrar estadios y rutas en web, móvil y escritorio.'],
              ['Códigos QR', 'ZXing (banco)', 'Librería para generar QR.', 'Dibujar el cobro QR (RF-15).'],
              ['Diseño de diagramas UML', 'SAP PowerDesigner 16.5', 'Herramienta de modelado.', 'Elaborar los diagramas UML y el MER.'],
          ]),
          ('h3', 'Interfaces de comunicación'),
          ('p', 'Los clientes se comunican con TicketPremium por HTTP; TicketPremium con la Federación y el banco por HTTP y con Frankfurter y OSRM por HTTPS. Cada servidor se comunica con su base por JDBC.'),
          ('li', 'Intercambio de datos: cada sistema publica su API REST bajo /api con los métodos HTTP GET, POST, PUT y DELETE.'),
          ('li', 'Formato de datos: las peticiones y respuestas se estructuran en JSON (application/json); la imagen del código QR se entrega como PNG.'),
          ('li', 'Autenticación: en TicketPremium, salvo /autenticacion/login, toda petición envía el token en la cabecera Authorization: Bearer; un filtro (@Protegido) lo valida y comprueba el rol. La Federación y el banco exigen la clave de API en la cabecera X-Clave-Api (FiltroClaveApi).'),
          ('li', 'Errores: se devuelven en JSON {estado, codigo, mensaje} con el estado HTTP correspondiente: 401 (AUTH, API), 403 (AUTH-005), 404 (recurso inexistente), 409 (conflicto de negocio), 503 (sistema externo no disponible), 500 (SYS) y 400 (datos).'),
          ('p', 'Los tres servidores publican las siguientes operaciones:'),
          ('tabla', 'Recursos de las API REST', [['Sistema', 'Método', 'Ruta (/api)', 'Parámetros', 'RF']] + [[o[1], o[2], o[3], o[4], o[0]] for o in OPERACIONES]),
          ]

    B += [('h2', 'Requisitos Funcionales'),
          ('h3', 'Objetivo General'),
          ('p', 'El sistema “TicketPremium FIFA 2026” permite vender de forma centralizada y segura los boletos del Mundial, integrando la disponibilidad de la Federación y el crédito y los pagos del banco, sin vender dos veces un asiento ni dejar ventas a medias entre los tres sistemas.'),
          ('h3', 'Objetivos Específicos'),
          ('p', 'A continuación, se muestran los objetivos específicos en los que se sustenta el proyecto.'),
          ('ficha', 'Autenticar y controlar el acceso', [['OBJ-001', 'Autenticar y controlar el acceso'], ['Descripción', 'Validar las credenciales de los usuarios, emitir un token con su rol y exigirlo en cada operación; proteger las API de la Federación y del banco con clave de API.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-01, RF-02 y la regla de roles en todas las operaciones.']]),
          ('ficha', 'Mantener la información del Mundial', [['OBJ-002', 'Mantener la información del Mundial'], ['Descripción', 'Registrar los catálogos y los clientes de TicketPremium y mantener los partidos sincronizados con la Federación.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-03 y RF-04.']]),
          ('ficha', 'Vender boletos con tres formas de pago', [['OBJ-003', 'Vender boletos con tres formas de pago'], ['Descripción', 'Reservar asientos, facturarlos en efectivo, a crédito o con QR y coordinar la Federación y el banco con compensación.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-05 a RF-09.']]),
          ('ficha', 'Integrar servicios externos (mashup)', [['OBJ-004', 'Integrar servicios externos (mashup)'], ['Descripción', 'Combinar en el servidor los datos propios con Frankfurter y OSRM.'], ['Importancia', 'Media'], ['Comentarios', 'Conversión de moneda en RF-07 y RF-09; ruta al estadio en RF-10.']]),
          ('ficha', 'Controlar la disponibilidad de la Federación', [['OBJ-005', 'Controlar la disponibilidad de la Federación'], ['Descripción', 'Publicar los partidos y descontar o reintegrar la disponibilidad de cada localidad de forma idempotente.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-11 y RF-12.']]),
          ('ficha', 'Otorgar crédito y procesar pagos QR', [['OBJ-006', 'Otorgar crédito y procesar pagos QR en el banco'], ['Descripción', 'Evaluar al cliente, otorgar créditos con su tabla de amortización y cobrar con código QR en transacciones ACID e idempotentes.'], ['Importancia', 'Alta'], ['Comentarios', 'RF-13 a RF-15.']]),
          ('h3', 'Actores'),
          ('ficha', 'Actor Usuario', [['ACT-001', 'Usuario (actor abstracto)'], ['Descripción', 'Generalización del Administrador y del Cliente: reúne los casos de uso que los dos roles realizan igual. No inicia sesión por sí mismo; siempre actúa como uno de ellos.'], ['Comentarios', 'RF-01, RF-02, RF-05 a RF-07, RF-09 y RF-10.']]),
          ('ficha', 'Actor Administrador', [['ACT-002', 'Administrador'], ['Descripción', 'Usuario de TicketPremium con rol ADMIN (tabla Clientes, clave BCrypt).'], ['Comentarios', 'Además de los casos de Usuario: RF-03, RF-04, el reporte de ventas y la venta a otro cliente.']]),
          ('ficha', 'Actor Cliente', [['ACT-003', 'Cliente'], ['Descripción', 'Usuario de TicketPremium con rol CLIENTE; compra solo para sí mismo.'], ['Comentarios', 'Además de los casos de Usuario: RF-08 (pago QR desde sus cuentas del banco).']]),
          ('ficha', 'Actores aplicaciones cliente', [['ACT-004 a ACT-007', 'Cliente Consola, Escritorio, Web y Móvil Android'], ['Descripción', 'Aplicaciones por las que los usuarios usan el sistema: consola Java, escritorio Java Swing, web con Servlets y JSP, y Android con Java (modelo, controlador y servicio) y Kotlin con Jetpack Compose (vista).'], ['Comentarios', 'Especializan al actor abstracto Usuario. Consumen solo la API de TicketPremium; nunca acceden a las bases ni a los otros sistemas.']]),
          ('ficha', 'Actor TicketPremium', [['ACT-008', 'TicketPremium (sistema)'], ['Descripción', 'Servidor de TicketPremium cuando consume las API de la Federación y del banco con su clave de API.'], ['Comentarios', 'Único actor de RF-11 a RF-15.']]),
          ('ficha', 'Actores sistemas externos', [['ACT-009', 'Federación FIFA, Core bancario, Frankfurter y OSRM'], ['Descripción', 'Sistemas con los que interactúa TicketPremium: disponibilidad de los partidos, crédito y pagos, tipos de cambio y rutas.'], ['Comentarios', 'Actores secundarios de RF-03, RF-05, RF-07 a RF-10. Los invoca solo el servidor de TicketPremium.']]),
          ('h3', 'Lista de requisitos'),
          ('p', 'Los requisitos se presentan por sistema.'),
          ('tabla', 'Lista de requisitos funcionales de TicketPremium', lista([[c, r, n, a] for c, n, r, a in RF_TP])),
          ('tabla', 'Lista de requisitos funcionales de la Federación FIFA', lista([[c, r, n, a] for c, n, r, a in RF_FIFA])),
          ('tabla', 'Lista de requisitos funcionales del Core bancario', lista([[c, r, n, a] for c, n, r, a in RF_BANCO])),
          ]

    B += [('h3', 'Requisitos funcionales de TicketPremium'),
          ('ficha', 'Iniciar sesión', ficha('RQF-001', 'Iniciar sesión', ent('RF-01', 'usuario (cédula o correo) y clave') + '\nEl sistema busca al usuario en la tabla Clientes por cédula o correo y compara la clave con el hash BCrypt.\nSalida: token, vencimiento, cédula, nombre, correo y rol (ADMIN o CLIENTE).', 'OBJ-001', 'Regla: RN-01. Errores: AUTH-001 (no indica si falló el usuario o la clave), DATA-001, SYS-001.')),
          ('ficha', 'Cerrar sesión', ficha('RQF-002', 'Cerrar sesión', ent('RF-02', 'ninguna') + '\nEl sistema invalida el token. GET /api/autenticacion/sesion devuelve los datos de la sesión vigente.\nSalida: confirmación de cierre.', 'OBJ-001', 'Error: AUTH-003 si el token ya no es válido; el cliente igualmente vuelve al inicio de sesión.')),
          ('ficha', 'Gestionar catálogos del Mundial', ficha('RQF-003', 'Gestionar catálogos del Mundial', ent('RF-03', 'datos del país, estadio (con latitud y longitud), localidad o partido') + '\nSolo ADMIN para registrar, modificar y eliminar; la consulta es para todo usuario. Al registrar un partido crea sus 230 asientos (10 + 10 + 70 + 70 + 70) y lo sincroniza con la Federación junto con sus cinco localidades; al modificarlo o eliminarlo también actualiza la Federación.\nSalida: el registro guardado o la lista.', 'OBJ-002', 'Reglas: RN-02, RN-03. Errores: AUTH-003, AUTH-005, DATA-001, REC-001 a REC-004, FIFA-001, INT-001, SYS-001.')),
          ('ficha', 'Gestionar clientes', ficha('RQF-004', 'Gestionar clientes', ent('RF-04', 'cédula, nombre, apellido, fecha de nacimiento, género, teléfono, correo, rol y clave') + '\nSolo ADMIN. La clave se guarda con BCrypt; al modificar, una clave vacía conserva la anterior.\nSalida: el cliente guardado o la lista.', 'OBJ-002', 'Reglas: RN-02, RN-03. Errores: AUTH-003, AUTH-005, DATA-001, CLI-001, CLI-002, REC-003, SYS-001.')),
          ('ficha', 'Consultar partidos y asientos', ficha('RQF-005', 'Consultar partidos y asientos', ent('RF-05', 'código del partido') + '\nEl sistema lista los partidos que aún no empiezan con el precio y la disponibilidad que informa la Federación, y el mapa de asientos de un partido (libre, reservado o vendido). El ADMIN ve en cada asiento ocupado la factura, el comprador y el ocupante, y puede consultar el reporte de ventas del partido por localidad.\nSalida: partidos, localidades con precio y disponibilidad, y asientos.', 'OBJ-003', 'Reglas: RN-02, RN-05. Errores: AUTH-003, AUTH-005 (reporte), PAR-001, PAR-002, INT-001, SYS-001.')),
          ('ficha', 'Gestionar carrito', ficha('RQF-006', 'Gestionar carrito', ent('RF-06', 'código del asiento') + '\nEl sistema reserva el asiento LIBRE a nombre del usuario por 10 minutos (hasta 20 asientos), lo quita del carrito o vacía el carrito. Los asientos cuya reserva venció vuelven a estar libres.\nSalida: el carrito con sus asientos, partido, localidad, precio y vencimiento de la reserva.', 'OBJ-003', 'Regla: RN-04. Errores: AUTH-003, ASI-001, ASI-002, ASI-003, CAR-002, PAR-002, SYS-001.')),
          ('ficha', 'Comprar boletos', ficha('RQF-007', 'Comprar boletos', ent('RF-07', 'cédula del comprador (solo ADMIN puede facturar a otro), forma de pago, plazo (crédito), ocupantes y moneda') + '\nPrimero simula la factura (totales, cuotas del crédito y conversión). Luego, en una saga: pasa los asientos a la factura, baja la disponibilidad en la Federación, aprueba el crédito o genera el cobro QR en el banco y guarda la factura con sus detalles. EFECTIVO y CREDITO quedan PAGADA; QR queda PENDIENTE_QR con su token y vencimiento.\nSalida: factura con subtotal, descuento, IVA, total, ocupantes, crédito con su tabla o cobro QR, y el total en la moneda pedida.', 'OBJ-003', 'Reglas: RN-05 a RN-10. Errores: AUTH-003, CAR-001, CAR-003, CLI-001, FAC-002, FAC-003, FAC-006, FAC-007, CNV-001, CRE-001, CRE-002, FIFA-003, INT-001, INT-002, EXT-001, SYS-001. Si un paso falla, se compensan los anteriores.')),
          ('ficha', 'Pagar con código QR', ficha('RQF-008', 'Pagar con código QR', ent('RF-08', 'token del cobro, cuenta de origen y claveIdempotencia') + '\nEl sistema muestra el cobro de una factura PENDIENTE_QR (importe, vencimiento e imagen del QR) y las cuentas del cliente en el banco; el banco debita la cuenta del cliente y acredita la de TicketPremium. Una tarea de fondo concilia cada 30 segundos las facturas pendientes: las pagadas pasan a PAGADA y las vencidas o anuladas a ANULADA, liberando sus asientos y reintegrando la disponibilidad.\nSalida: comprobante del pago y factura PAGADA.', 'OBJ-006', 'Reglas: RN-09, RN-10. Errores: AUTH-003, FAC-005, QR-002, QR-003, QR-005, CTA-001, CTA-002, INT-002, SYS-001.')),
          ('ficha', 'Consultar facturas y crédito', ficha('RQF-009', 'Consultar facturas y crédito', ent('RF-09', 'número de factura y moneda') + '\nEl cliente ve solo sus facturas; el ADMIN ve todas y los créditos de cualquier cliente. El detalle muestra los asientos, los ocupantes, el total convertido a la moneda pedida y, si se pagó a crédito, la tabla de amortización que informa el banco.\nSalida: facturas, detalle y tabla de amortización.', 'OBJ-003', 'Reglas: RN-11, RN-12. Errores: AUTH-003, FAC-001 (también para una factura ajena), FAC-004, CNV-001, EXT-001, INT-002, SYS-001.')),
          ('ficha', 'Consultar mapa y ruta al estadio', ficha('RQF-010', 'Consultar mapa y ruta al estadio', ent('RF-10', 'código del estadio, latitud y longitud de partida') + '\nEl sistema lista los estadios con sus coordenadas y un punto de partida sugerido (aeropuerto de la sede), y consulta OSRM para la ruta en vehículo.\nSalida: distancia, duración, geometría y pasos de la ruta.', 'OBJ-004', 'Regla: RN-13. Errores: AUTH-003, DATA-001 (coordenadas fuera de rango), EST-001, EXT-004.')),
          ]

    B += [('h3', 'Requisitos funcionales de la Federación FIFA'),
          ('p', 'Su único consumidor es TicketPremium, que se identifica con la clave de API.'),
          ('ficha', 'Consultar partidos y disponibilidad', ficha('RQF-011', 'Consultar partidos y disponibilidad', ent('RF-11', 'código del partido o de la localidad', API) + '\nLa Federación lista los partidos desde la fecha de referencia y, por cada localidad, la descripción, el precio base y los asientos disponibles.\nSalida: partidos y localidades con su disponibilidad.', 'OBJ-005', 'Errores: API-001, FIFA-001, FIFA-002, SYS-001.')),
          ('ficha', 'Actualizar disponibilidad', ficha('RQF-012', 'Actualizar disponibilidad', ent('RF-12', 'código de la localidad, cantidad y referencia (número de factura)', API) + '\nEn una transacción, el decremento resta la cantidad si alcanza y registra el movimiento DEC; el reintegro suma la cantidad de una venta previa y registra el movimiento REI. Repetir la misma referencia devuelve el resultado anterior sin aplicarlo otra vez.\nSalida: disponibilidad resultante de la localidad.', 'OBJ-005', 'Regla: RN-14. Errores: API-001, DATA-001, FIFA-002 a FIFA-005, SYS-001.')),
          ]

    B += [('h3', 'Requisitos funcionales del Core bancario'),
          ('p', 'Su único consumidor es TicketPremium, que se identifica con la clave de API.'),
          ('ficha', 'Evaluar sujeto de crédito', ficha('RQF-013', 'Evaluar sujeto de crédito', ent('RF-13', 'cédula del cliente', API) + '\nEl banco verifica que el cliente esté ACTIVO, tenga al menos un depósito en el último mes, no sea hombre menor de 25 años y no tenga un crédito ACTIVO, y calcula el monto máximo.\nSalida: si es sujeto de crédito, los motivos de rechazo y el monto máximo.', 'OBJ-006', 'Regla: RN-08. Errores: API-001, CLI-001, SYS-001.')),
          ('ficha', 'Otorgar crédito', ficha('RQF-014', 'Otorgar crédito', ent('RF-14', 'cédula, monto, plazo en meses y referencia', API) + '\nEl banco simula la cuota fija (tasa anual 16.5 %), otorga el crédito si el cliente es sujeto y el monto no supera el máximo, y guarda su tabla de amortización; una referencia repetida devuelve el mismo crédito. La anulación (compensación de la saga) lo pasa a ANULADO.\nSalida: crédito con su tabla de amortización.', 'OBJ-006', 'Reglas: RN-08, RN-10. Errores: API-001, DATA-001, CLI-001, CRE-001 a CRE-006, SYS-001.')),
          ('ficha', 'Cobrar con código QR', ficha('RQF-015', 'Cobrar con código QR', ent('RF-15', 'cuenta destino, importe, concepto, referencia y vigencia; o token, cuenta de origen, cédula y claveIdempotencia', API) + '\nEl banco genera un cobro PENDIENTE con un token aleatorio y su imagen QR (PNG de 300 px). Al pagar, en una sola transacción verifica el cobro, la propiedad y el saldo de la cuenta de origen, registra el débito PQR y el crédito CQR, actualiza los saldos y guarda el pago. También anula cobros pendientes.\nSalida: cobro con su estado, o pago con los movimientos y el saldo.', 'OBJ-006', 'Reglas: RN-09, RN-15. Errores: API-001, DATA-001, MOV-001, CTA-001, CTA-002, QR-001 a QR-005, SYS-001. Cualquier error después del débito revierte todo.')),
          ]

    B += [('h3', 'Reglas de negocio'),
          ('p', 'Las siguientes reglas se validan obligatoriamente en el servidor de cada sistema. Los clientes pueden validar los mismos datos para orientar al usuario, pero esa validación no reemplaza a la del servidor.'),
          ('tabla', 'Reglas de negocio', [
              ['Código', 'Regla', 'Error', 'RF'],
              ['RN-01', 'Toda operación de TicketPremium, salvo el inicio de sesión, requiere un token válido; la sesión vence tras 30 minutos sin uso. La clave se verifica con BCrypt.', 'AUTH-001 / AUTH-003', 'RF-01 a RF-10'],
              ['RN-02', 'Registrar, modificar y eliminar catálogos y clientes, vender a otro cliente y ver el reporte de ventas son solo del ADMIN; el cliente solo ve sus propias facturas y créditos.', 'AUTH-005 / FAC-001', 'RF-03 a RF-05, RF-07, RF-09'],
              ['RN-03', 'Los códigos y la cédula o el correo son únicos; no se elimina un registro del que dependen otros (un estadio con partidos, un partido con asientos vendidos o reservados).', 'REC-002 / REC-003 / CLI-002', 'RF-03, RF-04'],
              ['RN-04', 'Un asiento se reserva solo si está LIBRE, por 10 minutos y hasta 20 asientos por carrito; al vencer la reserva el asiento vuelve a estar libre.', 'ASI-002 / CAR-002', 'RF-06'],
              ['RN-05', 'No se reservan ni se venden asientos de partidos que ya empezaron.', 'PAR-002', 'RF-05 a RF-07'],
              ['RN-06', 'Subtotal = suma de los precios de los asientos; descuento del 12 % solo si se paga en EFECTIVO; IVA = 15 % de (subtotal − descuento); total = subtotal − descuento + IVA, con 2 decimales.', '—', 'RF-07'],
              ['RN-07', 'Cada asiento facturado tiene un ocupante con nombre y cédula válidos, y una persona no puede ocupar dos asientos del mismo partido ni de partidos a la misma hora (cuentan las facturas PAGADA y PENDIENTE_QR).', 'FAC-003 / FAC-007', 'RF-07'],
              ['RN-08', 'Sujeto de crédito: cliente ACTIVO, con un depósito en el último mes, que no sea hombre menor de 25 años y sin crédito ACTIVO. Monto máximo = (promedio de depósitos − promedio de retiros de los últimos 3 meses) × 30 % × 6. Plazo de 3 a 18 meses, tasa anual 16.5 %, cuota fija.', 'CRE-001 a CRE-003', 'RF-07, RF-13, RF-14'],
              ['RN-09', 'El cobro QR de una factura vence a los 15 minutos (máximo 60 en el banco); se paga una sola vez desde una cuenta del cliente distinta de la que cobra y con saldo suficiente. Las facturas pendientes se concilian cada 30 segundos.', 'QR-002 / QR-003 / QR-005 / CTA-002', 'RF-07, RF-08, RF-15'],
              ['RN-10', 'Una compra es una saga: asientos a la factura, decremento en la Federación, crédito o cobro en el banco y factura guardada. Si un paso falla, se compensan los anteriores (anular en el banco, reintegrar en la Federación, devolver los asientos al carrito).', 'SYS-001 / INT-001 / INT-002', 'RF-07, RF-08'],
              ['RN-11', 'La conversión de moneda es informativa (USD, MXN, CAD o EUR, base USD) y usa las tasas de Frankfurter guardadas en caché 30 minutos; no cambia el total facturado en dólares.', 'CNV-001 / EXT-001', 'RF-07, RF-09'],
              ['RN-12', 'Las llamadas a la Federación y al banco esperan hasta 40 segundos; si no responden, la operación termina con el error del sistema caído.', 'INT-001 / INT-002', 'RF-03, RF-05, RF-07 a RF-09'],
              ['RN-13', 'La ruta se pide a OSRM con coordenadas válidas (latitud −90 a 90, longitud −180 a 180) hacia un estadio con ubicación registrada.', 'DATA-001 / EST-001 / EXT-004', 'RF-10'],
              ['RN-14', 'La disponibilidad de una localidad nunca queda negativa; el decremento y el reintegro son idempotentes por referencia y el reintegro exige una venta previa con esa referencia.', 'FIFA-003 a FIFA-005', 'RF-12'],
              ['RN-15', 'Las operaciones monetarias del banco son atómicas (débito, crédito, saldos y pago en una transacción, con rollback ante cualquier fallo) e idempotentes por referencia o clave de idempotencia.', 'QR-004 / CRE-005 / SYS-001', 'RF-14, RF-15'],
              ['RN-16', 'La Federación y el banco solo atienden peticiones con la clave de API configurada; cada servidor usa un usuario de base con permisos mínimos y las claves nunca se guardan en el repositorio.', 'API-001', 'RF-11 a RF-15'],
          ]),
          ('h3', 'Códigos de respuesta'),
          ('p', 'Las respuestas correctas contienen estado (OK), codigo (OK-000), mensaje y los datos de la operación con HTTP 200. Los errores se devuelven en JSON {estado, codigo, mensaje} con el estado HTTP indicado. Los errores de negocio de la Federación y del banco llegan a los clientes con su propio código, reenviados por TicketPremium.'),
          ('tabla', 'Códigos de respuesta', [['Código', 'HTTP', 'Mensaje', 'Sistema', 'RF']] + [[c, h, m, s, rf] for c, m, h, s, rf in CODIGOS]),
          ]

    B += [('h2', 'Requisitos No Funcionales'),
          ('h3', 'Objetivo General'),
          ('p', 'Para el sistema “TicketPremium FIFA 2026” se han identificado los siguientes requerimientos no funcionales sobre la tecnología, la arquitectura, la integración entre sistemas, la seguridad y la calidad del software.'),
          rnf('RNF-001', 'Arquitectura SOA con REST', 'Tres servicios RESTful independientes (TicketPremium, Federación FIFA y Core bancario) con recursos bajo /api, JSON y estados HTTP coherentes. Cada uno separa recursos, servicios, datos, modelo, seguridad y vista.'),
          rnf('RNF-002', 'Base de datos por sistema', 'Cada sistema guarda sus datos en su propia base SQL Server (TicketPremiumDB, FifaDB y BancoDB), con claves primarias, foráneas, restricciones CHECK y un usuario de aplicación con permisos mínimos.'),
          rnf('RNF-003', 'Integración entre sistemas', 'TicketPremium consume la Federación y el banco con java.net.http.HttpClient y clave de API, con 40 segundos de espera; todas las operaciones que cambian datos son idempotentes por referencia para poder reintentarse y compensarse sin duplicar efectos.'),
          rnf('RNF-004', 'Servicios externos', 'Frankfurter y OSRM se consumen solo desde el servidor de TicketPremium, con caché de tasas de 30 minutos; su falla se informa con EXT-001 o EXT-004 sin afectar a las ventas.'),
          rnf('RNF-005', 'Especificación de software', 'Los servidores y los clientes Java se desarrollan con Java SE 21 (LTS) y Jakarta EE 11 y se construyen con Maven; el móvil con Gradle (minSdk 24).'),
          rnf('RNF-006', 'Servidor de aplicaciones', 'Los tres servidores (WS_TICKETPREMIUM_JAVA_REST, WS_FIFA_JAVA_REST y WS_BANCO_JAVA_REST) y el cliente web se despliegan en Payara Server 7 Community en el puerto 8080.'),
          rnf('RNF-007', 'Patrón MVC en los clientes', 'Los cuatro clientes separan vista, controlador y servicio. La vista solo captura datos y muestra resultados; nunca calcula totales, valida credenciales ni llama a otros sistemas.'),
          rnf('RNF-008', 'Seguridad', 'Claves con BCrypt; token con rol que vence tras 30 minutos sin uso, validado en cada operación; clave de API entre sistemas; control de propiedad de facturas y cuentas; credenciales y claves fuera del repositorio.'),
          rnf('RNF-009', 'Integridad y concurrencia', 'Las operaciones de cada base son transaccionales (commit o rollback) con bloqueo de filas (UPDLOCK); un asiento no se vende dos veces y la saga deja los tres sistemas consistentes ante una falla.'),
          rnf('RNF-010', 'Manejo de errores', 'Cada servidor captura todas las excepciones y responde en JSON con el código y el mensaje de la tabla de códigos y el estado HTTP correspondiente; nunca devuelve trazas de error.'),
          rnf('RNF-011', 'Configuración externa', 'La conexión a la base y las claves de API se leen de db.properties; los porcentajes, tiempos y URL, de microprofile-config.properties. Cambiar de ambiente solo requiere editar esos archivos.'),
          rnf('RNF-012', 'Usabilidad', 'Los clientes gráficos comparten la identidad visual y muestran mensajes claros en español; un estado nunca se comunica solo con color.', 'Media'),
          rnf('RNF-013', 'Rendimiento', 'Las consultas responden en menos de 3 segundos y una compra en menos de 10 segundos con los tres sistemas disponibles; cada servidor usa un pool de 10 conexiones HikariCP.', 'Media'),
          rnf('RNF-014', 'Mantenimiento', 'El sistema cuenta con manual técnico, diagramas UML y MER actualizados con el código, y scripts SQL documentados para recrear las tres bases.', 'Media'),
          ('p', 'Reglas de operación'),
          ('li', 'Antes de usar el sistema se verifica que las tres bases y los tres servidores estén disponibles y que las claves de API coincidan.'),
          ('li', 'El sistema contará con control de acceso por usuario, contraseña, rol y token de sesión.'),
          ('li', 'Emitirá mensajes de alerta ante datos erróneos, reglas incumplidas o sistemas no disponibles.'),
          ('li', 'Emitirá la factura con sus totales, ocupantes y forma de pago al completar una compra.'),
          ('h2', 'Otros Requerimientos'),
          ('h3', 'Restricciones de Diseño'),
          ('li', 'Se mantiene la misma línea gráfica, paleta de colores y distribución visual en todos los clientes con interfaz gráfica.'),
          ('li', 'El cliente de consola opera en modo texto; los asientos, las facturas y la ruta se presentan como tablas.'),
          ('li', 'La lógica de venta, crédito y disponibilidad reside solo en los servidores; los clientes nunca la reimplementan.'),
          ('h3', 'Restricciones de Hardware'),
          ('li', 'Procesador Intel Core i3 o superior, 8 GB de RAM en el equipo servidor y 4 GB en los clientes.'),
          ('li', 'Celular Android 7 o superior con cámara y GPS para el pago QR y la ruta.'),
          ('li', 'Conexión a internet estable para Frankfurter, OSRM y los mapas.'),
          ('h3', 'Atributos de calidad'),
          ('li', 'Fiabilidad. – Transacciones, idempotencia y compensación garantizan que no se vendan asientos dos veces ni queden ventas a medias.'),
          ('li', 'Disponibilidad. – La falla de un sistema o servicio externo se informa con un código claro y deshace lo hecho.'),
          ('li', 'Portabilidad. – Cualquier cliente puede consumir la API REST sin importar su lenguaje.'),
          ('li', 'Seguridad. – Roles, token, clave de API, hashing de claves y permisos mínimos en las bases.'),
          ('li', 'Mantenibilidad. – Las mismas capas en los tres servidores y MVC en los clientes.'),
          ('h1', 'Requisitos de Rendimiento'),
          ('h2', 'Requisitos de Interfaces Externas'),
          ('h3', 'Interfaces de Usuario'),
          ('p', 'Los cuatro clientes tienen interfaces distintas según su entorno de ejecución:'),
          ('li', 'Clientes con interfaz gráfica (web, móvil, escritorio): formularios con validación, mapa de asientos por localidad, carrito con tiempo restante, simulación de la factura, imagen del QR, tabla de amortización y mapa de estadios con la ruta.'),
          ('li', 'Cliente de consola: menús numéricos y tablas de texto.'),
          ('h3', 'Interfaces de Hardware'),
          ('p', 'Pantalla, teclado, ratón o pantalla táctil; cámara y GPS en el móvil.'),
          ('h3', 'Interfaces de Software'),
          ('li', 'Sistema operativo: Windows 11 y Android.'),
          ('li', 'Navegador web: Chrome, Firefox o Edge.'),
          ('li', 'SQL Server 2022 y una herramienta para ejecutar los scripts (SSMS, DBeaver o sqlcmd).'),
          ('h3', 'Interfaces de Comunicación'),
          ('p', 'Los clientes y TicketPremium se comunican por HTTP con JSON y token Bearer; TicketPremium con la Federación y el banco por HTTP con JSON y clave de API, y con Frankfurter y OSRM por HTTPS. Cada servidor llega a su base por JDBC.'),
          ('h3', 'Base de Datos'),
          ('p', 'El sistema utiliza tres bases SQL Server: TicketPremiumDB (9 tablas: Paises, Estadios, PuntosPartida, Localidades, Partidos, Clientes, Asientos, Facturas y DetallesFactura), FifaDB (4 tablas: PartidosFutbol, LocalidadesPartido, Asientos y MovimientosDisponibilidad) y BancoDB (7 tablas: Clientes, Cuentas, Movimientos, Creditos, Amortizaciones, CobrosQr y PagosQr). Cada servidor es el único componente que accede a su base.'),
          ('toc', 'RECOMENDACIONES'),
          ('li', 'Recargar los datos del banco el día de la demostración: las reglas de crédito dependen de la fecha de los movimientos.'),
          ('li', 'Mantener iguales las claves de API de TicketPremium y de los otros dos sistemas en cada ambiente.'),
          ('li', 'Controlar el versionamiento de las tres API: cualquier cambio de TicketPremium exige actualizar los cuatro clientes.'),
          ('li', 'En una siguiente fase, desplegar los tres servidores en la nube junto a sus bases.'),
          ('toc', 'CONCLUSIONES'),
          ('li', 'Separar TicketPremium, la Federación y el banco en tres servicios con su propia base reproduce la integración real entre empresas.'),
          ('li', 'La saga con compensación y la idempotencia por referencia mantienen consistentes los tres sistemas aunque uno falle a mitad de una compra.'),
          ('li', 'Concentrar la integración en el servidor de TicketPremium mantiene a los cuatro clientes ligeros y con el mismo comportamiento.'),
          ('toc', 'BIBLIOGRAFÍA'),
          ('p', 'Eclipse Foundation. (2025). Jakarta EE Platform 11. https://jakarta.ee/specifications/platform/11/'),
          ('p', 'Frankfurter. (2026). Frankfurter API documentation. https://frankfurter.dev/'),
          ('p', 'IEEE. (1998). IEEE Recommended Practice for Software Requirements Specifications (IEEE Std 830-1998).'),
          ('p', 'Microsoft. (2026). SQL Server technical documentation. https://learn.microsoft.com/sql/sql-server/'),
          ('p', 'Project OSRM. (2026). OSRM API documentation. https://project-osrm.org/docs/v5.24.0/api/'),
          ]
    return caso, B


# ---------------------------------------------------------------------------------------------
def generar():
    doc = docx.Document(str(PLANTILLA))
    pl = Plantilla(doc)
    body = pl.body
    hijos = list(body)

    def buscar(cond, desde=0):
        for i in range(desde, len(hijos)):
            if cond(hijos[i]):
                return i
        raise LookupError

    P, T = qn('w:p'), qn('w:tbl')
    i_caso = buscar(lambda el: el.tag == P and texto(el).strip() == 'CASO DE ESTUDIO')
    i_corte = buscar(lambda el: el.tag == P and el.find('./' + qn('w:pPr') + '/' + qn('w:sectPr')) is not None, i_caso)
    fin = hijos[-1]
    tablas = [el for el in hijos[i_caso:] if el.tag == T]

    def par(cond):
        return hijos[buscar(lambda el: el.tag == P and cond(el), i_caso)]

    pl.muestra('p', hijos[i_caso + 1])
    pl.muestra('li_caso', par(lambda el: texto(el).startswith('Gestión de acceso')))
    pl.muestra('li', par(lambda el: texto(el).startswith('Permitir el ingreso del empleado')))
    pl.muestra('li2', par(lambda el: texto(el).startswith('Campos de texto para las credenciales')))
    pl.muestra('h1', par(lambda el: texto(el) == 'Introducción'))
    pl.muestra('h2', par(lambda el: texto(el) == 'Definiciones' and estilo(el) == 'Ttulo2'))
    pl.muestra('h3', par(lambda el: texto(el) == 'Interfaces de usuario'))
    pl.muestra('toc', par(lambda el: texto(el) == 'RECOMENDACIONES'))
    pl.muestra('leyenda_tabla', par(lambda el: texto(el) == 'Tabla 1. Definiciones'))
    pl.muestra('leyenda_figura', par(lambda el: estilo(el) == 'Descripcin' and 'SEQ Ilustración' in ''.join(x.text or '' for x in el.iter(qn('w:instrText')))))
    centro = copy.deepcopy(pl.muestras['p'])
    jc = _el('w:jc')
    jc.set(qn('w:val'), 'center')
    centro.find(qn('w:pPr')).append(jc)
    pl.muestras['centro'] = centro
    pl.muestra('tabla2', tablas[0])
    pl.muestra('tabla5', tablas[2])
    pl.muestra('tabla4', tablas[17])
    pl.muestra('ficha', tablas[18])
    hardware = tablas[5]

    caso, cuerpo = contenido()
    for el in hijos[i_caso + 1:i_corte]:
        body.remove(el)
    corte = hijos[i_corte]
    for el in hijos[i_corte + 1:]:
        if el is not fin:
            body.remove(el)
    for b in caso:
        for el in _construir(pl, b, hardware):
            corte.addprevious(el)
    for b in cuerpo:
        for el in _construir(pl, b, hardware):
            fin.addprevious(el)

    # diagramas con PNG de revisión; los que aún no existen quedan con su marcador
    imagenes = [('[Insertar diagrama: CU general', 'PG21/CU_General_TicketPremium_REST_Java', 16, 20),
                ('[Insertar diagrama: arquitectura', 'PG21/Arquitectura_TicketPremium_FIFA_REST_Java', 16, 12),
                ('[Insertar diagrama: MER físico de TicketPremiumDB', 'PG21_TICKET/MER_Fisico_TicketPremiumDB_REST_Java', 16, 12),
                ('[Insertar diagrama: MER físico de FifaDB', 'PG21_FIFA/MER_Fisico_FifaDB_REST_Java', 16, 7),
                ('[Insertar diagrama: MER físico de BancoDB', 'PG21_BANCO/MER_Fisico_BancoDB_REST_Java', 16, 8)]
    for p in list(body.iter(qn('w:p'))):
        for prefijo, nombre, ancho, alto in imagenes:
            if texto(p).startswith(prefijo):
                poner_imagen(doc, p, REVISION / (nombre + '.png'), ancho, alto)
    reemplazar_en_parrafos(body, [('EUREKABANK PARA SOA CON SOAP EN JAVA CON BDD LOCAL', 'TICKETPREMIUM FIFA 2026 PARA SOA CON RESTFUL EN JAVA CON BDD SQL SERVER'),
                                  ('SOA CON SOAP EN JAVA CON BDD LOCAL', 'SOA CON RESTFUL EN JAVA CON BDD SQL SERVER'),
                                  ('EUREKABANK', 'TICKETPREMIUM FIFA 2026'), ('02/11/2026', FECHA)])
    DESTINO.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(DESTINO))
    print('Generado:', DESTINO, '| tablas:', pl.n_tabla, '| figuras:', pl.n_figura)


def _construir(pl, b, hardware):
    if b[0] == 'li_caso':
        return [poner_texto(copy.deepcopy(pl.muestras['li_caso']), b[1])]
    if b[0] == 'tablacopia':
        return [pl.leyenda(b[1]), _limpiar_ids(copy.deepcopy(hardware))]
    return pl.bloque(b)


if __name__ == '__main__':
    generar()
