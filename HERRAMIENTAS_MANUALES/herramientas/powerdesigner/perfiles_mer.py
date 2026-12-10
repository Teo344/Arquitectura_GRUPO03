"""Datos de cada base de datos para generar_specs_mer.py: los que el script SQL no tiene.
  TABLAS:     tabla -> (nombre legible, comentario, columna, fila) para el comentario y la posición en el diagrama
  COLUMNAS:   'TABLA.COLUMNA' o 'COLUMNA' -> descripción (comentario de la columna)
  RELACIONES: FK -> (verbo leído del padre a la hija, cardinalidad del lado hijo)"""

PERFILES = {
    # EurekaBank (TG.1.1 a TG.1.4)
    'eureka': {
        'TABLAS': {
            'usuario':        ('Usuario', 'Credenciales de acceso del empleado (clave SHA-256).', 0, 0),
            'empleado':       ('Empleado', 'Empleado (cajero) que opera en ventanilla.', 1, 0),
            'asignado':       ('Asignado', 'Asignación vigente o histórica del empleado a una sucursal.', 2, 0),
            'sucursal':       ('Sucursal', 'Sucursal del banco.', 3, 0),
            'logsession':     ('Sesión', 'Registro de ingreso (RF-01) y salida (RF-02) de cada sesión.', 0, 1),
            'movimiento':     ('Movimiento', 'Movimiento de una cuenta: depósito, retiro o transferencia.', 1, 1),
            'cuenta':         ('Cuenta', 'Cuenta bancaria del cliente.', 2, 1),
            'moneda':         ('Moneda', 'Catálogo de monedas.', 3, 1),
            'tipomovimiento': ('Tipo de movimiento', 'Catálogo de tipos de movimiento (INGRESO o SALIDA).', 1, 2),
            'cliente':        ('Cliente', 'Titular de las cuentas.', 2, 2),
        },
        'COLUMNAS': {
            'chr_monecodigo': 'Código de moneda', 'vch_monedescripcion': 'Descripción de moneda',
            'chr_tipocodigo': 'Código de tipo', 'vch_tipodescripcion': 'Descripción de tipo', 'vch_tipoaccion': 'Acción',
            'vch_tipoestado': 'Estado de tipo',
            'chr_sucucodigo': 'Código de sucursal', 'vch_sucunombre': 'Nombre de sucursal',
            'vch_sucuciudad': 'Ciudad de sucursal', 'vch_sucudireccion': 'Dirección de sucursal',
            'int_sucucontcuenta': 'Contador de cuentas',
            'chr_emplcodigo': 'Código de empleado', 'vch_emplpaterno': 'Apellido paterno de empleado',
            'vch_emplmaterno': 'Apellido materno de empleado', 'vch_emplnombre': 'Nombre de empleado',
            'vch_emplciudad': 'Ciudad de empleado', 'vch_empldireccion': 'Dirección de empleado',
            'vch_emplusuario': 'Usuario', 'vch_emplclave': 'Clave', 'vch_emplestado': 'Estado de usuario',
            'chr_asigcodigo': 'Código de asignación', 'dtt_asigfechaalta': 'Fecha de alta',
            'dtt_asigfechabaja': 'Fecha de baja',
            'int_logid': 'Id de sesión', 'dtt_logingreso': 'Fecha de ingreso', 'dtt_logsalida': 'Fecha de salida',
            'vch_logip': 'Dirección IP', 'vch_loghostname': 'Nombre del equipo',
            'chr_cliecodigo': 'Código de cliente', 'vch_cliepaterno': 'Apellido paterno de cliente',
            'vch_cliematerno': 'Apellido materno de cliente', 'vch_clienombre': 'Nombre de cliente', 'chr_cliedni': 'DNI',
            'vch_clieciudad': 'Ciudad de cliente', 'vch_cliedireccion': 'Dirección de cliente',
            'vch_clietelefono': 'Teléfono', 'vch_clieemail': 'Correo electrónico',
            'chr_cuencodigo': 'Número de cuenta', 'chr_emplcreacuenta': 'Empleado que crea la cuenta',
            'dec_cuensaldo': 'Saldo', 'dtt_cuenfechacreacion': 'Fecha de creación', 'vch_cuenestado': 'Estado de cuenta',
            'int_cuencontmov': 'Contador de movimientos', 'chr_cuenclave': 'Clave de cuenta',
            'int_movinumero': 'Número de movimiento', 'dtt_movifecha': 'Fecha de movimiento', 'dec_moviimporte': 'Importe',
            'chr_cuenreferencia': 'Cuenta de referencia',
        },
        'RELACIONES': {
            'fk_usuario_empleado':      ('Tiene', '0..1'),
            'fk_asignado_empleado':     ('Es asignado', '0..*'),
            'fk_asignado_sucursal':     ('Recibe', '0..*'),
            'fk_logsession_empleado':   ('Inicia', '0..*'),
            'fk_cuenta_moneda':         ('Denomina', '0..*'),
            'fk_cuenta_sucursal':       ('Administra', '0..*'),
            'fk_cuenta_empleado':       ('Crea', '0..*'),
            'fk_cuenta_cliente':        ('Posee', '0..*'),
            'fk_movimiento_cuenta':     ('Registra', '0..*'),
            'fk_movimiento_empleado':   ('Realiza', '0..*'),
            'fk_movimiento_tipo':       ('Clasifica', '0..*'),
            'fk_movimiento_referencia': ('Es referencia de', '0..*'),
        },
    },

    # BanQuito, Core bancario y módulo de crédito (EX.1.1)
    'banquito': {
        'TABLAS': {
            'CUENTA':     ('Cuenta', 'Cuenta de ahorros del cliente.', 0, 0),
            'CLIENTE':    ('Cliente', 'Cliente del banco; la cédula es única.', 1, 0),
            'CREDITO':    ('Crédito', 'Crédito de cuota fija otorgado al cliente (tasa anual 16.5 %).', 2, 0),
            'MOVIMIENTO': ('Movimiento', 'Depósito (DEP) o retiro (RET) de una cuenta.', 0, 1),
            'CUOTA':      ('Cuota', 'Fila de la tabla de amortización del crédito.', 2, 1),
        },
        'COLUMNAS': {
            'COD_CLIENTE': 'Código de cliente', 'CEDULA': 'Cédula', 'NOMBRE': 'Nombre del cliente',
            'GENERO': 'Género (M o F)', 'FECHA_NACIMIENTO': 'Fecha de nacimiento',
            'NUM_CUENTA': 'Número de cuenta', 'CUENTA.SALDO': 'Saldo de la cuenta',
            'COD_MOVIMIENTO': 'Código de movimiento', 'TIPO': 'Tipo (DEP o RET)', 'VALOR': 'Valor del movimiento',
            'MOVIMIENTO.FECHA': 'Fecha del movimiento',
            'COD_CREDITO': 'Código de crédito', 'CREDITO.FECHA': 'Fecha de otorgamiento', 'MONTO': 'Monto del crédito',
            'NUM_CUOTAS': 'Número de cuotas (3 a 18)', 'TASA_ANUAL': 'Tasa de interés anual',
            'CREDITO.VALOR_CUOTA': 'Valor de la cuota fija', 'ESTADO': 'Estado del crédito',
            'NUM_CUOTA': 'Número de cuota', 'CUOTA.VALOR_CUOTA': 'Valor de la cuota',
            'INTERES_PAGADO': 'Interés pagado', 'CAPITAL_PAGADO': 'Capital pagado',
            'CUOTA.SALDO': 'Saldo del crédito después de la cuota',
        },
        'RELACIONES': {
            'FK_CUENTA_CLIENTE':    ('Posee', '0..*'),
            'FK_MOVIMIENTO_CUENTA': ('Registra', '0..*'),
            'FK_CREDITO_CLIENTE':   ('Obtiene', '0..*'),
            'FK_CUOTA_CREDITO':     ('Se amortiza en', '0..*'),
        },
    },

    # Comercializadora de celulares, facturación (EX.1.1)
    'comercializadora': {
        'TABLAS': {
            'USUARIO':         ('Usuario', 'Empleado que inicia sesión (clave SHA-256).', 0, 0),
            'FACTURA':         ('Factura', 'Venta en efectivo (42 % de descuento) o a crédito del banco.', 1, 0),
            'DETALLE_FACTURA': ('Detalle de factura', 'Teléfono vendido en la factura.', 1, 1),
            'TELEFONO':        ('Teléfono', 'Catálogo de teléfonos; eliminar lo deja INACTIVO.', 2, 1),
        },
        'COLUMNAS': {
            'COD_USUARIO': 'Código de usuario', 'USUARIO': 'Usuario (login)', 'CLAVE': 'Clave', 'NOMBRE': 'Nombre',
            'USUARIO.ESTADO': 'Estado del usuario',
            'COD_TELEFONO': 'Código de teléfono', 'MARCA': 'Marca', 'MODELO': 'Modelo', 'PRECIO': 'Precio',
            'TELEFONO.ESTADO': 'Estado en el catálogo',
            'NUM_FACTURA': 'Número de factura', 'FECHA': 'Fecha y hora de la venta',
            'CEDULA_CLIENTE': 'Cédula del comprador', 'COD_CLIENTE_BANCO': 'Código del comprador en el banco',
            'NOMBRE_CLIENTE': 'Nombre del comprador', 'FORMA_PAGO': 'Forma de pago (EFECTIVO o CREDITO)',
            'FACTURA.SUBTOTAL': 'Subtotal de la factura', 'DESCUENTO': 'Descuento', 'TOTAL': 'Total',
            'COD_CREDITO_BANCO': 'Crédito otorgado por el banco', 'NUM_CUOTAS': 'Número de cuotas del crédito',
            'CANTIDAD': 'Cantidad', 'PRECIO_UNITARIO': 'Precio unitario',
            'DETALLE_FACTURA.SUBTOTAL': 'Subtotal de la línea',
        },
        'RELACIONES': {
            'FK_FACTURA_USUARIO':  ('Emite', '0..*'),
            'FK_DETALLE_FACTURA':  ('Contiene', '0..*'),
            'FK_DETALLE_TELEFONO': ('Se vende en', '0..*'),
        },
    },
}

# EurekaBank v2 con la BDD en AWS RDS (TG.2.1 y TG.2.3): las 10 tablas de TG.1 más las 5 de banca en línea, pagos QR
# y agencias (scripts 05, 06 y 07). Las tablas de TG.1 se reacomodan para dejar sitio a las nuevas.
_EUREKA = PERFILES['eureka']
PERFILES['eureka_nube'] = {
    'TABLAS': {
        **_EUREKA['TABLAS'],
        'logsession':      ('Sesión', 'Registro de ingreso y salida de cada sesión del cajero.', 0, 1),
        'agencias':        ('Agencia', 'Agencia del banco con sus coordenadas para el mapa y la ruta (OSRM).', 0, 2),
        'usuario_cliente': ('Usuario cliente', 'Acceso del cliente a la banca en línea (clave BCrypt).', 2, 3),
        'pagos':           ('Pago', 'Pago con QR: débito 011 al cliente y crédito 012 al comercio; idempotente.',
                            4, 2),
        'establecimientos': ('Establecimiento', 'Comercio afiliado que cobra con QR en su cuenta receptora.', 3, 3),
        'codigos_qr':      ('Código QR', 'Código QR del comercio; contiene solo el token (UUID).', 4, 3),
    },
    'COLUMNAS': {
        **_EUREKA['COLUMNAS'],
        'id_usuario': 'Id de usuario cliente', 'codigo_cliente': 'Código de cliente', 'username': 'Usuario (login)',
        'password_hash': 'Clave cifrada con BCrypt', 'rol': 'Rol (CLIENTE o ADMIN)', 'activo': 'Usuario activo',
        'ultimo_acceso': 'Último acceso',
        'id_establecimiento': 'Id de establecimiento', 'ruc': 'RUC', 'cuenta_receptora': 'Cuenta que recibe los cobros',
        'establecimientos.nombre': 'Nombre del comercio', 'establecimientos.direccion': 'Dirección del comercio',
        'establecimientos.telefono': 'Teléfono del comercio', 'establecimientos.correo': 'Correo del comercio',
        'establecimientos.estado': 'Estado del comercio', 'establecimientos.fecha_registro': 'Fecha de registro',
        'id_qr': 'Id de código QR', 'token': 'Token del QR (UUID)', 'codigos_qr.estado': 'Estado del QR',
        'codigos_qr.fecha_creacion': 'Fecha de creación', 'fecha_expiracion': 'Fecha de expiración (NULL: no expira)',
        'id_pago': 'Id de pago', 'referencia': 'Referencia del comprobante', 'cuenta_origen': 'Cuenta que paga',
        'importe': 'Importe pagado', 'moneda': 'Moneda (ISO)', 'pagos.estado': 'Estado del pago',
        'clave_idempotencia': 'Clave de idempotencia', 'mov_debito': 'Número del movimiento de débito (011)',
        'mov_credito': 'Número del movimiento de crédito (012)', 'fecha_pago': 'Fecha del pago',
        'pagos.fecha_creacion': 'Fecha de creación',
        'id_agencia': 'Id de agencia', 'codigo': 'Código de agencia', 'agencias.nombre': 'Nombre de agencia',
        'agencias.direccion': 'Dirección de agencia', 'ciudad': 'Ciudad', 'provincia': 'Provincia',
        'agencias.telefono': 'Teléfono de agencia', 'agencias.correo': 'Correo de agencia', 'latitud': 'Latitud',
        'longitud': 'Longitud', 'horario': 'Horario de atención', 'servicios': 'Servicios que ofrece',
        'agencias.estado': 'Estado de agencia', 'agencias.fecha_registro': 'Fecha de registro',
    },
    'RELACIONES': {
        **_EUREKA['RELACIONES'],
        'fk_usuario_cliente_cliente': ('Accede con', '0..1'),
        'fk_establecimiento_cuenta':  ('Recibe los cobros de', '0..1'),
        'fk_qr_establecimiento':      ('Emite', '0..*'),
        'fk_pago_cliente':            ('Realiza', '0..*'),
        'fk_pago_cuenta':             ('Paga', '0..*'),
        'fk_pago_establecimiento':    ('Cobra', '0..*'),
        'fk_pago_qr':                 ('Se usa en', '0..*'),
    },
}

# EurekaBank v2 .NET con la BDD en AWS RDS SQL Server (TG.2.2 y TG.2.4): las mismas 15 tablas en número, pero el QR es
# dinámico (solicitudes_qr y pagos_qr en lugar de codigos_qr y pagos), el comercio tiene un cliente dueño y el rol del
# empleado va en usuario.rol (ALTER TABLE del script 05). Misma disposición que eureka_nube.
_NUBE = PERFILES['eureka_nube']
PERFILES['eureka_nube_net'] = {
    'TABLAS': {
        **{t: v for t, v in _NUBE['TABLAS'].items() if t not in ('pagos', 'codigos_qr')},
        'usuario':         ('Usuario', 'Credenciales del empleado (clave SHA-256) y su rol: ADMINISTRADOR o CAJERO.', 0, 0),
        'usuario_cliente': ('Usuario cliente', 'Acceso del cliente a la banca en línea (clave BCrypt, bloqueo tras 5 fallos).',
                            2, 3),
        'establecimientos': ('Establecimiento', 'Comercio de un cliente dueño que cobra con QR en su cuenta receptora.',
                             3, 3),
        'solicitudes_qr':  ('Solicitud QR', 'Cobro QR dinámico: importe, vigencia y token de un solo uso.', 4, 3),
        'pagos_qr':        ('Pago QR', 'Pago de un cobro QR: débito 011 al cliente y crédito 012 al comercio; idempotente.',
                            4, 2),
    },
    'COLUMNAS': {
        **_NUBE['COLUMNAS'],
        'usuario.rol': 'Rol del empleado (ADMINISTRADOR o CAJERO)',
        'intentos_fallidos': 'Intentos fallidos de inicio de sesión', 'bloqueado_hasta': 'Bloqueado hasta',
        'usuario_cliente.fecha_registro': 'Fecha de registro',
        'codigo_cliente_dueno': 'Cliente dueño del comercio',
        'id_solicitud': 'Id de solicitud de cobro', 'token_qr': 'Token del cobro (Base64Url)',
        'solicitudes_qr.importe': 'Importe del cobro', 'solicitudes_qr.moneda': 'Moneda de la cuenta receptora (ISO)',
        'concepto': 'Concepto del cobro', 'solicitudes_qr.fecha_creacion': 'Fecha de creación',
        'solicitudes_qr.estado': 'Estado del cobro (PENDIENTE, PAGADO o CANCELADO)',
        'creado_por': 'Usuario que generó el cobro',
        'pagos_qr.codigo_cliente': 'Cliente que paga', 'cuenta_destino': 'Cuenta que recibe el pago',
        'pagos_qr.importe': 'Importe pagado', 'pagos_qr.moneda': 'Moneda (ISO)', 'pagos_qr.estado': 'Estado del pago',
    },
    'RELACIONES': {
        **{k: v for k, v in _EUREKA['RELACIONES'].items()},
        'fk_usuario_cliente_cliente':   ('Accede con', '0..1'),
        'fk_establecimiento_dueno':     ('Es dueño de', '0..*'),
        'fk_establecimiento_cuenta':    ('Recibe los cobros de', '0..1'),
        'fk_solicitud_establecimiento': ('Genera', '0..*'),
        'fk_pago_solicitud':            ('Se paga con', '0..1'),
        'fk_pago_cliente':              ('Realiza', '0..*'),
        'fk_pago_cuenta_origen':        ('Paga', '0..*'),
        'fk_pago_cuenta_destino':       ('Recibe', '0..*'),
        'fk_pago_establecimiento':      ('Cobra', '0..*'),
    },
}
