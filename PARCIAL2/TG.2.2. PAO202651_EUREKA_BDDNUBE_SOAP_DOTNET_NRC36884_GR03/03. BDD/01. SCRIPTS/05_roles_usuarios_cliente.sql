-- =====================================================================================
-- EurekaBank v2 .NET (TG.2.2 SOAP / TG.2.4 REST, BD en la nube) - Script 05
-- Roles de los empleados, banca en línea del cliente y datos de prueba.
--
-- Se ejecuta en AWS RDS SQL Server (grupo03-mssql, túnel 127.0.0.1,1434) con el usuario admin,
-- DESPUÉS de 01, 02 y 03. Es idempotente: no borra nada y se puede volver a correr.
--
--   * usuario.rol: ADMINISTRADOR o CAJERO (los empleados que ya existen quedan como CAJERO).
--   * Empleado 0016 con usuario ADMIN / MONSTER9 (rol ADMINISTRADOR), asignado a la sucursal 001.
--   * cliente.chr_cliedni pasa de CHAR(8) a VARCHAR(10) para la cédula ecuatoriana de los
--     clientes nuevos (RF-14); los DNI de 8 dígitos que ya existen se conservan.
--   * Tabla usuario_cliente: banca en línea, clave BCrypt, bloqueo tras 5 intentos fallidos.
--   * Cliente JUAN PEREZ (00023) con 4 cuentas y los usuarios de prueba. Clave de todos: MONSTER9.
-- =====================================================================================
USE eurekabank;
GO

-- -------------------------------------------------------------------------------------
-- Rol de los empleados
-- -------------------------------------------------------------------------------------
IF COL_LENGTH('usuario', 'rol') IS NULL
    ALTER TABLE usuario ADD rol VARCHAR(15) NOT NULL
        CONSTRAINT df_usuario_rol DEFAULT 'CAJERO' WITH VALUES;
GO

IF OBJECT_ID('chk_usuario_rol', 'C') IS NULL
    ALTER TABLE usuario ADD CONSTRAINT chk_usuario_rol CHECK (rol IN ('ADMINISTRADOR', 'CAJERO'));
GO

IF NOT EXISTS (SELECT 1 FROM empleado WHERE chr_emplcodigo = '0016')
    INSERT INTO empleado VALUES ('0016', 'Monster', 'Grupo03', 'Administrador', 'Quito', 'Av. General Rumiñahui s/n');

IF NOT EXISTS (SELECT 1 FROM usuario WHERE chr_emplcodigo = '0016')
    INSERT INTO usuario (chr_emplcodigo, vch_emplusuario, vch_emplclave, vch_emplestado, rol)
    VALUES ('0016', 'ADMIN', LOWER(CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'MONSTER9'), 2)), 'ACTIVO', 'ADMINISTRADOR');

IF NOT EXISTS (SELECT 1 FROM asignado WHERE chr_asigcodigo = '000013')
    INSERT INTO asignado VALUES ('000013', '001', '0016', '2026-12-01', NULL);
GO

-- -------------------------------------------------------------------------------------
-- Cédula ecuatoriana (10 dígitos) para los clientes que registre el administrador
-- -------------------------------------------------------------------------------------
IF EXISTS (SELECT 1 FROM sys.columns
           WHERE object_id = OBJECT_ID('cliente') AND name = 'chr_cliedni' AND max_length < 10)
    ALTER TABLE cliente ALTER COLUMN chr_cliedni VARCHAR(10) NOT NULL;
GO

-- -------------------------------------------------------------------------------------
-- Banca en línea: un usuario por cliente
-- -------------------------------------------------------------------------------------
IF OBJECT_ID('usuario_cliente', 'U') IS NULL
CREATE TABLE usuario_cliente (
    id_usuario         BIGINT        IDENTITY(1,1) NOT NULL,
    codigo_cliente     CHAR(5)       NOT NULL,
    username           VARCHAR(50)   NOT NULL,
    password_hash      VARCHAR(255)  NOT NULL,          -- BCrypt ($2a$10$...)
    activo             BIT           NOT NULL CONSTRAINT df_usuario_cliente_activo DEFAULT 1,
    intentos_fallidos  INT           NOT NULL CONSTRAINT df_usuario_cliente_intentos DEFAULT 0,
    bloqueado_hasta    DATETIME      NULL,              -- 5 fallos: 5 minutos sin poder entrar
    ultimo_acceso      DATETIME      NULL,
    fecha_registro     DATETIME      NOT NULL CONSTRAINT df_usuario_cliente_registro DEFAULT GETDATE(),
    CONSTRAINT pk_usuario_cliente PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_cliente_cliente UNIQUE (codigo_cliente),
    CONSTRAINT uq_usuario_cliente_username UNIQUE (username),
    CONSTRAINT chk_usuario_cliente_intentos CHECK (intentos_fallidos >= 0),
    CONSTRAINT fk_usuario_cliente_cliente FOREIGN KEY (codigo_cliente) REFERENCES cliente (chr_cliecodigo)
);
GO

-- -------------------------------------------------------------------------------------
-- Cliente de los ejemplos del PDF: JUAN PEREZ (00023) con 3 cuentas activas y 1 cancelada
-- -------------------------------------------------------------------------------------
IF NOT EXISTS (SELECT 1 FROM cliente WHERE chr_cliecodigo = '00023')
    INSERT INTO cliente VALUES ('00023', 'PEREZ', 'GOMEZ', 'JUAN', '1712345678', 'Quito',
                                'Av. 10 de Agosto N25-14', '0991234567', 'juan.perez@correo.ec');

IF NOT EXISTS (SELECT 1 FROM cuenta WHERE chr_cuencodigo = '00400001')
BEGIN
    INSERT INTO cuenta VALUES ('00400001', '02', '004', '9999', '00023', 2500.00, '2026-11-02', 'ACTIVO',    1, '123456');
    INSERT INTO cuenta VALUES ('00400002', '02', '004', '9999', '00023',  500.00, '2026-11-02', 'ACTIVO',    1, '123456');
    INSERT INTO cuenta VALUES ('00400003', '01', '004', '9999', '00023', 1200.00, '2026-11-02', 'ACTIVO',    1, '123456');
    INSERT INTO cuenta VALUES ('00400004', '02', '004', '9999', '00023',    0.00, '2026-11-02', 'CANCELADO', 2, '123456');
    INSERT INTO movimiento VALUES ('00400001', 1, '2026-11-02', '9999', '001', 2500.00, NULL);
    INSERT INTO movimiento VALUES ('00400002', 1, '2026-11-02', '9999', '001',  500.00, NULL);
    INSERT INTO movimiento VALUES ('00400003', 1, '2026-11-02', '9999', '001', 1200.00, NULL);
    INSERT INTO movimiento VALUES ('00400004', 1, '2026-11-02', '9999', '001',  100.00, NULL);
    INSERT INTO movimiento VALUES ('00400004', 2, '2026-11-10', '9999', '002',  100.00, NULL);   -- cancelación: saldo 0
    UPDATE sucursal SET int_sucucontcuenta = 4 WHERE chr_sucucodigo = '004' AND int_sucucontcuenta < 4;
END
GO

-- -------------------------------------------------------------------------------------
-- Usuarios de la banca en línea. Clave de todos: MONSTER9 (BCrypt, costo 10).
--   alan (00005, 2 cuentas), eric (00001), edgar (00007, sirve para probar el bloqueo),
--   juanperez (00023, ejemplos del PDF) y pedro (00002, INACTIVO).
--   Los dueños de comercio (losandes, laronda, elperno) y maria los crea el script 06.
-- -------------------------------------------------------------------------------------
DECLARE @hash VARCHAR(255) = '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W';

INSERT INTO usuario_cliente (codigo_cliente, username, password_hash, activo)
SELECT v.codigo, v.usuario, @hash, v.activo
FROM (VALUES ('00005', 'alan', 1), ('00001', 'eric', 1), ('00007', 'edgar', 1),
             ('00023', 'juanperez', 1), ('00002', 'pedro', 0)) AS v (codigo, usuario, activo)
WHERE NOT EXISTS (SELECT 1 FROM usuario_cliente u WHERE u.username = v.usuario);

-- Al volver a correr el script se restablecen la clave, el estado y el bloqueo de los usuarios de prueba
UPDATE usuario_cliente SET password_hash = @hash, intentos_fallidos = 0, bloqueado_hasta = NULL
WHERE username IN ('alan', 'eric', 'edgar', 'juanperez', 'pedro');
UPDATE usuario_cliente SET activo = 0 WHERE username = 'pedro';
GO

SELECT u.vch_emplusuario AS usuario, u.rol, u.vch_emplestado AS estado FROM usuario u
WHERE u.vch_emplusuario IN ('ADMIN', 'MONSTER');
SELECT u.username, u.activo, u.codigo_cliente, c.vch_clienombre + ' ' + c.vch_cliepaterno AS nombre
FROM usuario_cliente u JOIN cliente c ON c.chr_cliecodigo = u.codigo_cliente
ORDER BY u.codigo_cliente;
GO
