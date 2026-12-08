-- -------------------------------------------------------------------------------------
-- EurekaBank v2 (TG.2.1 SOAP / TG.2.3 REST, BD en la nube) - copia del script 11 del Taller 2.3
-- (PARCIAL2/Taller2_3/bdd/mysql/11_pagos_qr.sql) con el MISMO contenido.
-- Orden de carga: 01 -> 02 -> 03 -> 05 -> 06 -> 07. Idempotente: se puede volver a correr.
-- En AWS RDS ya está cargado (como 11_pagos_qr.sql); NO volver a correr el 01 en RDS: borra la base
-- de todo el grupo.
-- -------------------------------------------------------------------------------------
-- =====================================================================================
-- Taller 2.3 - EurekaBank Mashup | Script 11: pagos con código QR
-- Dueña: PERSONA C (datos de prueba ampliados por A para cubrir todos los casos).
--
-- Tablas establecimientos, codigos_qr y pagos con las MISMAS columnas del taller (así
-- funcionan sus consultas de comprobación), pero con las claves foráneas apuntando a las
-- tablas existentes de EurekaBank:
--     taller id_cliente  BIGINT  ->  codigo_cliente  CHAR(5)  (cliente.chr_cliecodigo)
--     taller id_cuenta   BIGINT  ->  codigo_cuenta   CHAR(8)  (cuenta.chr_cuencodigo)
--     taller moneda      'USD'   ->  moneda CHAR(3) con el ISO; la cuenta usa 01=PEN, 02=USD
--
-- Se corre DESPUÉS de los scripts 01, 02 y 03 de TG.2.1 y del 10. Idempotente y sin
-- DROP/DELETE (el usuario eureka tampoco tiene permiso de DELETE).
--
-- Datos de prueba (clave de todos los usuarios: MONSTER9):
--   Comercio 1  Supermercado Los Andes   ACTIVO    cuenta USD 00200004 (1 000.00)  usuario losandes
--               -> sin cobros previos: es el comercio de la prueba integral del PDF (1 000 -> 1 045.50)
--   Comercio 2  Ferretería El Perno      INACTIVO  cuenta USD 00200005            usuario elperno  (QR11)
--   Comercio 3  Cafetería La Ronda       ACTIVO    cuenta USD 00200006            usuario laronda
--               -> ya tiene 4 cobros de maria (pantalla "Cobros recibidos" con datos)
--   maria (00025) cliente que pagó en La Ronda: USD 00400005
--
--   QR 1  11111111-1111-4111-8111-111111111111  Los Andes   ACTIVO               QR01, QR05-QR10, QR13-QR16
--   QR 2  22222222-2222-4222-8222-222222222222  Los Andes   INACTIVO             QR03
--   QR 3  33333333-3333-4333-8333-333333333333  Los Andes   expiró el 01/01/2025 QR04
--   QR 4  44444444-4444-4444-8444-444444444444  El Perno    comercio INACTIVO    QR11
--   QR 5  55555555-5555-4555-8555-555555555555  La Ronda    ACTIVO (caja 1)
--   QR 6  66666666-6666-4666-8666-666666666666  La Ronda    ACTIVO hasta 31/12/2027 (caja 2)
--   Cualquier otro UUID -> QR02 (no registrado). QR12: pagar desde una cuenta en PEN.
-- =====================================================================================
USE eurekabank;

-- ---- Tipos de movimiento del pago -----------------------------------------------------------
INSERT IGNORE INTO tipomovimiento (chr_tipocodigo, vch_tipodescripcion, vch_tipoaccion, vch_tipoestado) VALUES
    ('011', 'Pago QR',  'SALIDA',  'ACTIVO'),   -- débito en la cuenta del cliente
    ('012', 'Cobro QR', 'INGRESO', 'ACTIVO');   -- crédito en la cuenta del comercio

-- ---- Clientes comerciales, cliente pagador y sus cuentas en dólares --------------------------
-- Cada cuenta nace con su movimiento de apertura (001); las de La Ronda y María incluyen además
-- los movimientos de los cobros de prueba (más abajo), con saldo y contador ya cuadrados.
INSERT IGNORE INTO cliente (chr_cliecodigo, vch_cliepaterno, vch_cliematerno, vch_clienombre, chr_cliedni,
                            vch_clieciudad, vch_cliedireccion, vch_clietelefono, vch_clieemail) VALUES
    ('00021', 'LOS ANDES', 'S.A.',  'SUPERMERCADO', '99000021', 'Quito', 'Av. Principal y Calle Central',
     '022345678', 'pagos@losandes.example'),
    ('00022', 'EL PERNO',  'CIA.',  'FERRETERIA',   '99000022', 'Quito', 'Av. Maldonado S10-45',
     '022345600', 'caja@elperno.example'),
    ('00024', 'LA RONDA',  'CIA.',  'CAFETERIA',    '99000024', 'Quito', 'Calle La Ronda Oe3-120, Centro Histórico',
     '022951234', 'caja@laronda.example'),
    ('00025', 'LOPEZ',     'VERA',  'MARIA',        '17654321', 'Quito', 'Av. Shyris N35-52',
     '0987654321', 'maria.lopez@correo.ec');

INSERT IGNORE INTO cuenta (chr_cuencodigo, chr_monecodigo, chr_sucucodigo, chr_emplcreacuenta, chr_cliecodigo,
                           dec_cuensaldo, dtt_cuenfechacreacion, vch_cuenestado, int_cuencontmov, chr_cuenclave) VALUES
    ('00200004', '02', '002', '9999', '00021', 1000.00, CURDATE(),    'ACTIVO', 1, '123456'),
    ('00200005', '02', '002', '9999', '00022',  100.00, CURDATE(),    'ACTIVO', 1, '123456'),
    ('00200006', '02', '002', '9999', '00024',   82.75, '2026-11-20', 'ACTIVO', 5, '123456'),
    ('00400005', '02', '004', '9999', '00025',  267.25, '2026-11-20', 'ACTIVO', 5, '123456');

INSERT IGNORE INTO movimiento (chr_cuencodigo, int_movinumero, dtt_movifecha, chr_emplcodigo, chr_tipocodigo,
                               dec_moviimporte, chr_cuenreferencia) VALUES
    ('00200004', 1, CURDATE(),    '9999', '001', 1000.00, NULL),
    ('00200005', 1, CURDATE(),    '9999', '001',  100.00, NULL),
    -- La Ronda: apertura 50.00 + 4 cobros (12.00 + 4.50 + 8.75 + 7.50) = 82.75
    ('00200006', 1, '2026-11-20', '9999', '001',   50.00, NULL),
    ('00200006', 2, '2026-11-24', '9999', '012',   12.00, '00400005'),
    ('00200006', 3, '2026-11-26', '9999', '012',    4.50, '00400005'),
    ('00200006', 4, '2026-11-28', '9999', '012',    8.75, '00400005'),
    ('00200006', 5, '2026-11-29', '9999', '012',    7.50, '00400005'),
    -- María: apertura 300.00 - 4 pagos (32.75) = 267.25
    ('00400005', 1, '2026-11-20', '9999', '001',  300.00, NULL),
    ('00400005', 2, '2026-11-24', '9999', '011',   12.00, '00200006'),
    ('00400005', 3, '2026-11-26', '9999', '011',    4.50, '00200006'),
    ('00400005', 4, '2026-11-28', '9999', '011',    8.75, '00200006'),
    ('00400005', 5, '2026-11-29', '9999', '011',    7.50, '00200006');

-- Contadores de cuentas por sucursal: 002 llega a 00200006 y 004 a 00400005.
UPDATE sucursal SET int_sucucontcuenta = GREATEST(int_sucucontcuenta, 6) WHERE chr_sucucodigo = '002';
UPDATE sucursal SET int_sucucontcuenta = GREATEST(int_sucucontcuenta, 5) WHERE chr_sucucodigo = '004';

-- ---- Establecimientos -----------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS establecimientos (
    id_establecimiento  BIGINT        NOT NULL AUTO_INCREMENT,
    nombre              VARCHAR(120)  NOT NULL,
    ruc                 VARCHAR(20)   NOT NULL,
    direccion           VARCHAR(200)  NULL,
    telefono            VARCHAR(20)   NULL,
    correo              VARCHAR(120)  NULL,
    cuenta_receptora    CHAR(8)       NOT NULL,     -- cuenta.chr_cuencodigo
    estado              VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    fecha_registro      TIMESTAMP     NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_establecimientos PRIMARY KEY (id_establecimiento),
    CONSTRAINT uq_establecimiento_ruc UNIQUE (ruc),
    CONSTRAINT uq_cuenta_comercio UNIQUE (cuenta_receptora),
    CONSTRAINT chk_establecimiento_estado CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    CONSTRAINT fk_establecimiento_cuenta FOREIGN KEY (cuenta_receptora)
        REFERENCES cuenta (chr_cuencodigo) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

-- ---- Códigos QR -----------------------------------------------------------------------------
-- El QR contiene SOLO el token (UUID). El comercio, el estado y la expiración se leen de aquí;
-- el cliente escribe el importe (casos QR05 y QR06).
CREATE TABLE IF NOT EXISTS codigos_qr (
    id_qr               BIGINT        NOT NULL AUTO_INCREMENT,
    id_establecimiento  BIGINT        NOT NULL,
    token               CHAR(36)      NOT NULL,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion      TIMESTAMP     NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion    DATETIME      NULL,           -- NULL = no expira
    CONSTRAINT pk_codigos_qr PRIMARY KEY (id_qr),
    CONSTRAINT uq_qr_token UNIQUE (token),
    CONSTRAINT chk_qr_estado CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    CONSTRAINT fk_qr_establecimiento FOREIGN KEY (id_establecimiento)
        REFERENCES establecimientos (id_establecimiento) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

-- ---- Pagos ----------------------------------------------------------------------------------
-- clave_idempotencia: la genera el formulario de confirmación; si el cliente envía dos veces
-- (doble clic, F5), el segundo intento encuentra el pago y NO cobra otra vez (caso QR13).
-- mov_debito / mov_credito: int_movinumero de los movimientos 011 y 012 que generó el pago.
CREATE TABLE IF NOT EXISTS pagos (
    id_pago             BIGINT        NOT NULL AUTO_INCREMENT,
    referencia          VARCHAR(50)   NOT NULL,       -- número de comprobante, p. ej. PQR-20261130-000001
    codigo_cliente      CHAR(5)       NOT NULL,       -- quien paga
    cuenta_origen       CHAR(8)       NOT NULL,
    id_establecimiento  BIGINT        NOT NULL,
    id_qr               BIGINT        NOT NULL,
    importe             DECIMAL(15,2) NOT NULL,
    moneda              CHAR(3)       NOT NULL DEFAULT 'USD',
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    clave_idempotencia  VARCHAR(64)   NOT NULL,
    mov_debito          INT           NULL,
    mov_credito         INT           NULL,
    fecha_pago          TIMESTAMP     NULL,
    fecha_creacion      TIMESTAMP     NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_pagos PRIMARY KEY (id_pago),
    CONSTRAINT uq_pago_referencia UNIQUE (referencia),
    CONSTRAINT uq_pago_idempotencia UNIQUE (clave_idempotencia),
    CONSTRAINT chk_pago_importe CHECK (importe > 0),
    CONSTRAINT chk_pago_estado CHECK (estado IN ('PENDIENTE', 'COMPLETADO', 'RECHAZADO')),
    CONSTRAINT fk_pago_cliente FOREIGN KEY (codigo_cliente)
        REFERENCES cliente (chr_cliecodigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pago_cuenta FOREIGN KEY (cuenta_origen)
        REFERENCES cuenta (chr_cuencodigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pago_establecimiento FOREIGN KEY (id_establecimiento)
        REFERENCES establecimientos (id_establecimiento) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pago_qr FOREIGN KEY (id_qr)
        REFERENCES codigos_qr (id_qr) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

-- ---- Datos de prueba: establecimientos y QR -------------------------------------------------
INSERT IGNORE INTO establecimientos (id_establecimiento, nombre, ruc, direccion, telefono, correo, cuenta_receptora, estado) VALUES
    (1, 'Supermercado Los Andes', '1799999999001', 'Av. Principal y Calle Central', '022345678',
        'pagos@losandes.example', '00200004', 'ACTIVO'),
    (2, 'Ferretería El Perno',    '1799999998001', 'Av. Maldonado S10-45',          '022345600',
        'caja@elperno.example',   '00200005', 'INACTIVO'),
    (3, 'Cafetería La Ronda',     '1799999997001', 'Calle La Ronda Oe3-120, Centro Histórico', '022951234',
        'caja@laronda.example',   '00200006', 'ACTIVO');

-- Tokens fijos para probar sin escanear (los nuevos los genera QRService con UUID.randomUUID()):
INSERT IGNORE INTO codigos_qr (id_qr, id_establecimiento, token, estado, fecha_expiracion) VALUES
    (1, 1, '11111111-1111-4111-8111-111111111111', 'ACTIVO',   NULL),                    -- QR01 válido
    (2, 1, '22222222-2222-4222-8222-222222222222', 'INACTIVO', NULL),                    -- QR03 inactivo
    (3, 1, '33333333-3333-4333-8333-333333333333', 'ACTIVO',   '2025-01-01 00:00:00'),   -- QR04 expirado
    (4, 2, '44444444-4444-4444-8444-444444444444', 'ACTIVO',   NULL),                    -- QR11 comercio inactivo
    (5, 3, '55555555-5555-4555-8555-555555555555', 'ACTIVO',   NULL),                    -- La Ronda, caja 1
    (6, 3, '66666666-6666-4666-8666-666666666666', 'ACTIVO',   '2027-12-31 23:59:59');   -- La Ronda, caja 2 (con vigencia)

-- ---- Datos de prueba: cobros ya realizados en La Ronda (pantalla "Cobros recibidos") --------
-- Coinciden con los movimientos 011/012 de las cuentas 00400005 y 00200006 de arriba.
INSERT IGNORE INTO pagos (referencia, codigo_cliente, cuenta_origen, id_establecimiento, id_qr, importe, moneda,
                          estado, clave_idempotencia, mov_debito, mov_credito, fecha_pago) VALUES
    ('PQR-20261124-RONDA1', '00025', '00400005', 3, 5, 12.00, 'USD', 'COMPLETADO',
     'a1a1a1a1-0000-4000-8000-000000000001', 2, 2, '2026-11-24 08:15:00'),
    ('PQR-20261126-RONDA2', '00025', '00400005', 3, 5,  4.50, 'USD', 'COMPLETADO',
     'a1a1a1a1-0000-4000-8000-000000000002', 3, 3, '2026-11-26 16:40:00'),
    ('PQR-20261128-RONDA3', '00025', '00400005', 3, 6,  8.75, 'USD', 'COMPLETADO',
     'a1a1a1a1-0000-4000-8000-000000000003', 4, 4, '2026-11-28 10:05:00'),
    ('PQR-20261129-RONDA4', '00025', '00400005', 3, 6,  7.50, 'USD', 'COMPLETADO',
     'a1a1a1a1-0000-4000-8000-000000000004', 5, 5, '2026-11-29 19:30:00');

-- ---- Usuarios de los comercios y de María (clave MONSTER9) -----------------------------------
INSERT IGNORE INTO usuario_cliente (codigo_cliente, username, password_hash, rol, activo) VALUES
    ('00021', 'losandes', '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE),
    ('00022', 'elperno',  '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE),
    ('00024', 'laronda',  '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE),
    ('00025', 'maria',    '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE);

SELECT q.id_qr, q.token, q.estado, q.fecha_expiracion, e.nombre AS establecimiento, e.estado AS estado_comercio
FROM codigos_qr q JOIN establecimientos e ON e.id_establecimiento = q.id_establecimiento;
