-- =====================================================================================
-- EurekaBank v2 .NET (TG.2.2 SOAP / TG.2.4 REST, BD en la nube) - Script 06
-- Comercios, cobros QR dinámicos y pagos (taller "Mashup EurekaBank .NET / SQL Server").
--
-- Se ejecuta con el usuario admin DESPUÉS de 01, 02, 03 y 05. Idempotente, sin DROP ni DELETE.
--
-- Diferencia con Java: el QR NO es fijo por comercio. El dueño del comercio genera un COBRO
-- (solicitudes_qr) con importe, moneda, vencimiento y un token aleatorio; el cobro se paga UNA
-- sola vez (pagos_qr.id_solicitud es único) y el importe sale de la base, nunca del cliente.
--   Estados guardados: PENDIENTE, PAGADO, CANCELADO. EXPIRADO no se guarda: es un PENDIENTE
--   con fecha_expiracion pasada (lo calcula el servidor al leer).
--   Contenido del QR: <Qr:UrlBase>/PagosQR/Resolver/<token_qr>
-- =====================================================================================
USE eurekabank;
GO

-- -------------------------------------------------------------------------------------
-- Tipos de movimiento del pago con QR
-- -------------------------------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM tipomovimiento WHERE chr_tipocodigo = '011')
    INSERT INTO tipomovimiento VALUES ('011', 'Pago QR',  'SALIDA',  'ACTIVO');   -- débito al cliente
IF NOT EXISTS (SELECT 1 FROM tipomovimiento WHERE chr_tipocodigo = '012')
    INSERT INTO tipomovimiento VALUES ('012', 'Cobro QR', 'INGRESO', 'ACTIVO');   -- crédito al comercio
GO

-- -------------------------------------------------------------------------------------
-- Clientes dueños de comercio, su cuenta receptora (USD) y una clienta que ya pagó cobros
-- -------------------------------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM cliente WHERE chr_cliecodigo = '00021')
BEGIN
    INSERT INTO cliente VALUES ('00021', 'LOS ANDES', 'S.A.', 'SUPERMERCADO', '1790000021', 'Quito',
                                'Av. Principal y Calle Central', '022345678', 'pagos@losandes.example');
    INSERT INTO cliente VALUES ('00022', 'EL PERNO',  'CIA.', 'FERRETERIA',   '1790000022', 'Quito',
                                'Av. Maldonado S10-45', '022345600', 'caja@elperno.example');
    INSERT INTO cliente VALUES ('00024', 'LA RONDA',  'CIA.', 'CAFETERIA',    '1790000024', 'Quito',
                                'Calle La Ronda Oe3-120, Centro Histórico', '022951234', 'caja@laronda.example');
    INSERT INTO cliente VALUES ('00025', 'LOPEZ',     'VERA', 'MARIA',        '1765432109', 'Quito',
                                'Av. Shyris N35-52', '0987654321', 'maria.lopez@correo.ec');
END
GO

IF NOT EXISTS (SELECT 1 FROM cuenta WHERE chr_cuencodigo = '00200004')
BEGIN
    INSERT INTO cuenta VALUES ('00200004', '02', '002', '9999', '00021', 1000.00, '2026-11-20', 'ACTIVO', 1, '123456');
    INSERT INTO cuenta VALUES ('00200005', '02', '002', '9999', '00022',  100.00, '2026-11-20', 'ACTIVO', 1, '123456');
    INSERT INTO cuenta VALUES ('00200006', '02', '002', '9999', '00024',   82.75, '2026-11-20', 'ACTIVO', 5, '123456');
    INSERT INTO cuenta VALUES ('00400005', '02', '004', '9999', '00025',  267.25, '2026-11-20', 'ACTIVO', 5, '123456');
    INSERT INTO movimiento VALUES ('00200004', 1, '2026-11-20', '9999', '001', 1000.00, NULL);
    INSERT INTO movimiento VALUES ('00200005', 1, '2026-11-20', '9999', '001',  100.00, NULL);
    -- La Ronda: apertura 50.00 + 4 cobros (12.00 + 4.50 + 8.75 + 7.50) = 82.75
    INSERT INTO movimiento VALUES ('00200006', 1, '2026-11-20', '9999', '001',   50.00, NULL);
    INSERT INTO movimiento VALUES ('00200006', 2, '2026-11-24', '9999', '012',   12.00, '00400005');
    INSERT INTO movimiento VALUES ('00200006', 3, '2026-11-26', '9999', '012',    4.50, '00400005');
    INSERT INTO movimiento VALUES ('00200006', 4, '2026-11-28', '9999', '012',    8.75, '00400005');
    INSERT INTO movimiento VALUES ('00200006', 5, '2026-11-29', '9999', '012',    7.50, '00400005');
    -- María: apertura 300.00 - 4 pagos (32.75) = 267.25
    INSERT INTO movimiento VALUES ('00400005', 1, '2026-11-20', '9999', '001',  300.00, NULL);
    INSERT INTO movimiento VALUES ('00400005', 2, '2026-11-24', '9999', '011',   12.00, '00200006');
    INSERT INTO movimiento VALUES ('00400005', 3, '2026-11-26', '9999', '011',    4.50, '00200006');
    INSERT INTO movimiento VALUES ('00400005', 4, '2026-11-28', '9999', '011',    8.75, '00200006');
    INSERT INTO movimiento VALUES ('00400005', 5, '2026-11-29', '9999', '011',    7.50, '00200006');
    UPDATE sucursal SET int_sucucontcuenta = 6 WHERE chr_sucucodigo = '002' AND int_sucucontcuenta < 6;
    UPDATE sucursal SET int_sucucontcuenta = 5 WHERE chr_sucucodigo = '004' AND int_sucucontcuenta < 5;
END
GO

-- -------------------------------------------------------------------------------------
-- Comercios: cada uno tiene un cliente dueño y una cuenta receptora de ese mismo cliente
-- -------------------------------------------------------------------------------------
IF OBJECT_ID('establecimientos', 'U') IS NULL
CREATE TABLE establecimientos (
    id_establecimiento    BIGINT        IDENTITY(1,1) NOT NULL,
    nombre                VARCHAR(120)  NOT NULL,
    ruc                   VARCHAR(13)   NOT NULL,
    direccion             VARCHAR(200)  NULL,
    telefono              VARCHAR(20)   NULL,
    correo                VARCHAR(120)  NULL,
    codigo_cliente_dueno  CHAR(5)       NOT NULL,
    cuenta_receptora      CHAR(8)       NOT NULL,
    estado                VARCHAR(10)   NOT NULL CONSTRAINT df_establecimiento_estado DEFAULT 'ACTIVO',
    fecha_registro        DATETIME      NOT NULL CONSTRAINT df_establecimiento_registro DEFAULT GETDATE(),
    CONSTRAINT pk_establecimientos PRIMARY KEY (id_establecimiento),
    CONSTRAINT uq_establecimiento_ruc UNIQUE (ruc),
    CONSTRAINT uq_establecimiento_cuenta UNIQUE (cuenta_receptora),
    CONSTRAINT chk_establecimiento_estado CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    CONSTRAINT fk_establecimiento_dueno FOREIGN KEY (codigo_cliente_dueno) REFERENCES cliente (chr_cliecodigo),
    CONSTRAINT fk_establecimiento_cuenta FOREIGN KEY (cuenta_receptora) REFERENCES cuenta (chr_cuencodigo)
);
GO

-- -------------------------------------------------------------------------------------
-- Cobros QR dinámicos (SolicitudPagoQR del taller)
-- -------------------------------------------------------------------------------------
IF OBJECT_ID('solicitudes_qr', 'U') IS NULL
CREATE TABLE solicitudes_qr (
    id_solicitud          BIGINT        IDENTITY(1,1) NOT NULL,
    id_establecimiento    BIGINT        NOT NULL,
    token_qr              VARCHAR(64)   NOT NULL,          -- 32 bytes aleatorios en Base64Url
    importe               DECIMAL(12,2) NOT NULL,
    moneda                CHAR(3)       NOT NULL,          -- ISO de la cuenta receptora: PEN o USD
    concepto              VARCHAR(150)  NULL,
    fecha_creacion        DATETIME      NOT NULL CONSTRAINT df_solicitud_creacion DEFAULT GETDATE(),
    fecha_expiracion      DATETIME      NOT NULL,
    estado                VARCHAR(10)   NOT NULL CONSTRAINT df_solicitud_estado DEFAULT 'PENDIENTE',
    creado_por            VARCHAR(50)   NOT NULL,          -- usuario que generó el cobro
    CONSTRAINT pk_solicitudes_qr PRIMARY KEY (id_solicitud),
    CONSTRAINT uq_solicitud_token UNIQUE (token_qr),
    CONSTRAINT chk_solicitud_importe CHECK (importe > 0),
    CONSTRAINT chk_solicitud_moneda CHECK (moneda IN ('PEN', 'USD')),
    CONSTRAINT chk_solicitud_estado CHECK (estado IN ('PENDIENTE', 'PAGADO', 'CANCELADO')),
    CONSTRAINT chk_solicitud_vigencia CHECK (fecha_expiracion > fecha_creacion),
    CONSTRAINT fk_solicitud_establecimiento FOREIGN KEY (id_establecimiento)
        REFERENCES establecimientos (id_establecimiento)
);
GO

-- -------------------------------------------------------------------------------------
-- Pagos: uno por cobro (id_solicitud único) y uno por clave de idempotencia
-- -------------------------------------------------------------------------------------
IF OBJECT_ID('pagos_qr', 'U') IS NULL
CREATE TABLE pagos_qr (
    id_pago               BIGINT        IDENTITY(1,1) NOT NULL,
    referencia            VARCHAR(40)   NOT NULL,          -- GUID del comprobante
    id_solicitud          BIGINT        NOT NULL,
    codigo_cliente        CHAR(5)       NOT NULL,          -- quien paga
    cuenta_origen         CHAR(8)       NOT NULL,
    id_establecimiento    BIGINT        NOT NULL,
    cuenta_destino        CHAR(8)       NOT NULL,
    importe               DECIMAL(12,2) NOT NULL,
    moneda                CHAR(3)       NOT NULL,
    estado                VARCHAR(12)   NOT NULL CONSTRAINT df_pago_estado DEFAULT 'COMPLETADO',
    clave_idempotencia    VARCHAR(64)   NOT NULL,
    mov_debito            INT           NOT NULL,
    mov_credito           INT           NOT NULL,
    fecha_pago            DATETIME      NOT NULL CONSTRAINT df_pago_fecha DEFAULT GETDATE(),
    CONSTRAINT pk_pagos_qr PRIMARY KEY (id_pago),
    CONSTRAINT uq_pago_referencia UNIQUE (referencia),
    CONSTRAINT uq_pago_solicitud UNIQUE (id_solicitud),
    CONSTRAINT uq_pago_idempotencia UNIQUE (clave_idempotencia),
    CONSTRAINT chk_pago_importe CHECK (importe > 0),
    CONSTRAINT chk_pago_estado CHECK (estado IN ('COMPLETADO')),
    CONSTRAINT fk_pago_solicitud FOREIGN KEY (id_solicitud) REFERENCES solicitudes_qr (id_solicitud),
    CONSTRAINT fk_pago_cliente FOREIGN KEY (codigo_cliente) REFERENCES cliente (chr_cliecodigo),
    CONSTRAINT fk_pago_cuenta_origen FOREIGN KEY (cuenta_origen) REFERENCES cuenta (chr_cuencodigo),
    CONSTRAINT fk_pago_cuenta_destino FOREIGN KEY (cuenta_destino) REFERENCES cuenta (chr_cuencodigo),
    CONSTRAINT fk_pago_establecimiento FOREIGN KEY (id_establecimiento)
        REFERENCES establecimientos (id_establecimiento)
);
GO

-- -------------------------------------------------------------------------------------
-- Datos de prueba
-- -------------------------------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM establecimientos)
BEGIN
    SET IDENTITY_INSERT establecimientos ON;
    INSERT INTO establecimientos (id_establecimiento, nombre, ruc, direccion, telefono, correo,
                                  codigo_cliente_dueno, cuenta_receptora, estado) VALUES
        (1, 'Supermercado Los Andes', '1799999999001', 'Av. Principal y Calle Central', '022345678',
            'pagos@losandes.example', '00021', '00200004', 'ACTIVO'),
        (2, 'Ferretería El Perno',    '1799999998001', 'Av. Maldonado S10-45', '022345600',
            'caja@elperno.example',   '00022', '00200005', 'INACTIVO'),
        (3, 'Cafetería La Ronda',     '1799999997001', 'Calle La Ronda Oe3-120, Centro Histórico', '022951234',
            'caja@laronda.example',   '00024', '00200006', 'ACTIVO');
    SET IDENTITY_INSERT establecimientos OFF;
END
GO

-- Cobros con token fijo (para las pruebas y para que los clientes tengan casos listos)
--   COBRO-PRUEBA-PENDIENTE   Los Andes, 15.75 USD, vigente hasta 2030: se puede pagar UNA vez
--   COBRO-PRUEBA-VENCIDO     Los Andes, venció en 2025 (EXPIRADO, QR-002)
--   COBRO-PRUEBA-CANCELADO   Los Andes, cancelado (QR-004)
--   COBRO-PRUEBA-INACTIVO    El Perno, comercio INACTIVO (QR-003)
--   RONDA-PAGADO-1 a 4       La Ronda, los 4 cobros que pagó María (QR-004 si se intenta pagar otra vez)
IF NOT EXISTS (SELECT 1 FROM solicitudes_qr)
BEGIN
    SET IDENTITY_INSERT solicitudes_qr ON;
    INSERT INTO solicitudes_qr (id_solicitud, id_establecimiento, token_qr, importe, moneda, concepto,
                                fecha_creacion, fecha_expiracion, estado, creado_por) VALUES
        (1, 1, 'COBRO-PRUEBA-PENDIENTE', 15.75, 'USD', 'Compra de prueba',
            '2026-12-01 09:00:00', '2030-12-31 23:59:59', 'PENDIENTE', 'losandes'),
        (2, 1, 'COBRO-PRUEBA-VENCIDO',   20.00, 'USD', 'Cobro vencido',
            '2025-01-01 09:00:00', '2025-01-01 09:15:00', 'PENDIENTE', 'losandes'),
        (3, 1, 'COBRO-PRUEBA-CANCELADO',  9.99, 'USD', 'Cobro cancelado',
            '2026-12-01 09:00:00', '2030-12-31 23:59:59', 'CANCELADO', 'losandes'),
        (4, 2, 'COBRO-PRUEBA-INACTIVO',   5.00, 'USD', 'Comercio inactivo',
            '2026-12-01 09:00:00', '2030-12-31 23:59:59', 'PENDIENTE', 'ADMIN'),
        (5, 3, 'RONDA-PAGADO-1', 12.00, 'USD', 'Desayuno',  '2026-11-24 08:10:00', '2026-11-24 08:25:00', 'PAGADO', 'laronda'),
        (6, 3, 'RONDA-PAGADO-2',  4.50, 'USD', 'Café',      '2026-11-26 16:35:00', '2026-11-26 16:50:00', 'PAGADO', 'laronda'),
        (7, 3, 'RONDA-PAGADO-3',  8.75, 'USD', 'Almuerzo',  '2026-11-28 10:00:00', '2026-11-28 10:15:00', 'PAGADO', 'laronda'),
        (8, 3, 'RONDA-PAGADO-4',  7.50, 'USD', 'Merienda',  '2026-11-29 19:25:00', '2026-11-29 19:40:00', 'PAGADO', 'laronda');
    SET IDENTITY_INSERT solicitudes_qr OFF;

    INSERT INTO pagos_qr (referencia, id_solicitud, codigo_cliente, cuenta_origen, id_establecimiento, cuenta_destino,
                          importe, moneda, estado, clave_idempotencia, mov_debito, mov_credito, fecha_pago) VALUES
        ('b2b2b2b2-0000-4000-8000-000000000001', 5, '00025', '00400005', 3, '00200006', 12.00, 'USD', 'COMPLETADO',
            'a1a1a1a1-0000-4000-8000-000000000001', 2, 2, '2026-11-24 08:15:00'),
        ('b2b2b2b2-0000-4000-8000-000000000002', 6, '00025', '00400005', 3, '00200006',  4.50, 'USD', 'COMPLETADO',
            'a1a1a1a1-0000-4000-8000-000000000002', 3, 3, '2026-11-26 16:40:00'),
        ('b2b2b2b2-0000-4000-8000-000000000003', 7, '00025', '00400005', 3, '00200006',  8.75, 'USD', 'COMPLETADO',
            'a1a1a1a1-0000-4000-8000-000000000003', 4, 4, '2026-11-28 10:05:00'),
        ('b2b2b2b2-0000-4000-8000-000000000004', 8, '00025', '00400005', 3, '00200006',  7.50, 'USD', 'COMPLETADO',
            'a1a1a1a1-0000-4000-8000-000000000004', 5, 5, '2026-11-29 19:30:00');
END
GO

-- Usuarios de la banca en línea de los dueños de comercio y de María (clave MONSTER9)
DECLARE @hash VARCHAR(255) = '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W';
INSERT INTO usuario_cliente (codigo_cliente, username, password_hash, activo)
SELECT v.codigo, v.usuario, @hash, 1
FROM (VALUES ('00021', 'losandes'), ('00022', 'elperno'), ('00024', 'laronda'), ('00025', 'maria')) AS v (codigo, usuario)
WHERE NOT EXISTS (SELECT 1 FROM usuario_cliente u WHERE u.username = v.usuario);
UPDATE usuario_cliente SET password_hash = @hash, intentos_fallidos = 0, bloqueado_hasta = NULL
WHERE username IN ('losandes', 'elperno', 'laronda', 'maria');
GO

SELECT s.token_qr, e.nombre AS comercio, e.estado AS estado_comercio, s.importe, s.moneda, s.estado,
       CASE WHEN s.estado = 'PENDIENTE' AND s.fecha_expiracion < GETDATE() THEN 'EXPIRADO' ELSE s.estado END
           AS estado_calculado
FROM solicitudes_qr s JOIN establecimientos e ON e.id_establecimiento = s.id_establecimiento
ORDER BY s.id_solicitud;
GO
