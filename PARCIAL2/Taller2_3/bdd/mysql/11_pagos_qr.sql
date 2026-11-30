-- =====================================================================================
-- Taller 2.3 - EurekaBank Mashup | Script 11: pagos con código QR
-- Dueña: PERSONA C. Propuesta inicial: C puede ajustarla (avisar al grupo si cambia una
-- columna que ya usa una entidad).
--
-- Tablas establecimientos, codigos_qr y pagos con las MISMAS columnas del taller (así
-- funcionan sus consultas de comprobación), pero con las claves foráneas apuntando a las
-- tablas existentes de EurekaBank:
--     taller id_cliente  BIGINT  ->  codigo_cliente  CHAR(5)  (cliente.chr_cliecodigo)
--     taller id_cuenta   BIGINT  ->  codigo_cuenta   CHAR(8)  (cuenta.chr_cuencodigo)
--     taller moneda      'USD'   ->  moneda CHAR(3) con el ISO; la cuenta usa 01=PEN, 02=USD
--
-- Se corre DESPUÉS de los scripts 01, 02 y 03 de TG.2.1. Idempotente y sin DROP/DELETE
-- (el usuario eureka tampoco tiene permiso de DELETE).
-- =====================================================================================
USE eurekabank;

-- ---- Tipos de movimiento del pago -----------------------------------------------------------
INSERT IGNORE INTO tipomovimiento (chr_tipocodigo, vch_tipodescripcion, vch_tipoaccion, vch_tipoestado) VALUES
    ('011', 'Pago QR',  'SALIDA',  'ACTIVO'),   -- débito en la cuenta del cliente
    ('012', 'Cobro QR', 'INGRESO', 'ACTIVO');   -- crédito en la cuenta del comercio

-- ---- Clientes comerciales y sus cuentas en dólares -------------------------------------------
-- 00021 / 00200004: comercio ACTIVO.  00022 / 00200005: comercio INACTIVO (caso QR11).
-- Cada cuenta nace con su movimiento de apertura (001) para que la consulta de cuadre del
-- script 04 (saldo = suma de movimientos, contador = último movimiento) siga dando OK.
INSERT IGNORE INTO cliente (chr_cliecodigo, vch_cliepaterno, vch_cliematerno, vch_clienombre, chr_cliedni,
                            vch_clieciudad, vch_cliedireccion, vch_clietelefono, vch_clieemail) VALUES
    ('00021', 'LOS ANDES', 'S.A.', 'SUPERMERCADO', '99000021', 'Quito', 'Av. Principal y Calle Central',
     '022345678', 'pagos@losandes.example'),
    ('00022', 'EL PERNO',  'CIA.', 'FERRETERIA',   '99000022', 'Quito', 'Av. Maldonado S10-45',
     '022345600', 'caja@elperno.example');

INSERT IGNORE INTO cuenta (chr_cuencodigo, chr_monecodigo, chr_sucucodigo, chr_emplcreacuenta, chr_cliecodigo,
                           dec_cuensaldo, dtt_cuenfechacreacion, vch_cuenestado, int_cuencontmov, chr_cuenclave) VALUES
    ('00200004', '02', '002', '9999', '00021', 1000.00, CURDATE(), 'ACTIVO', 1, '123456'),
    ('00200005', '02', '002', '9999', '00022',  100.00, CURDATE(), 'ACTIVO', 1, '123456');

INSERT IGNORE INTO movimiento (chr_cuencodigo, int_movinumero, dtt_movifecha, chr_emplcodigo, chr_tipocodigo,
                               dec_moviimporte, chr_cuenreferencia) VALUES
    ('00200004', 1, CURDATE(), '9999', '001', 1000.00, NULL),
    ('00200005', 1, CURDATE(), '9999', '001',  100.00, NULL);

-- La sucursal 002 tenía 3 cuentas (00200001..00200003): ahora 5.
UPDATE sucursal SET int_sucucontcuenta = GREATEST(int_sucucontcuenta, 5) WHERE chr_sucucodigo = '002';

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

-- ---- Datos de prueba ------------------------------------------------------------------------
INSERT IGNORE INTO establecimientos (id_establecimiento, nombre, ruc, direccion, telefono, correo, cuenta_receptora, estado) VALUES
    (1, 'Supermercado Los Andes', '1799999999001', 'Av. Principal y Calle Central', '022345678',
        'pagos@losandes.example', '00200004', 'ACTIVO'),
    (2, 'Ferretería El Perno',    '1799999998001', 'Av. Maldonado S10-45',          '022345600',
        'caja@elperno.example',   '00200005', 'INACTIVO');

-- Tokens fijos para probar sin escanear (los nuevos los genera QRService con UUID.randomUUID()):
INSERT IGNORE INTO codigos_qr (id_qr, id_establecimiento, token, estado, fecha_expiracion) VALUES
    (1, 1, '11111111-1111-4111-8111-111111111111', 'ACTIVO',   NULL),                    -- QR01 válido
    (2, 1, '22222222-2222-4222-8222-222222222222', 'INACTIVO', NULL),                    -- QR03 inactivo
    (3, 1, '33333333-3333-4333-8333-333333333333', 'ACTIVO',   '2025-01-01 00:00:00'),   -- QR04 expirado
    (4, 2, '44444444-4444-4444-8444-444444444444', 'ACTIVO',   NULL);                    -- QR11 comercio inactivo

SELECT q.id_qr, q.token, q.estado, q.fecha_expiracion, e.nombre AS establecimiento, e.estado AS estado_comercio
FROM codigos_qr q JOIN establecimientos e ON e.id_establecimiento = q.id_establecimiento;
