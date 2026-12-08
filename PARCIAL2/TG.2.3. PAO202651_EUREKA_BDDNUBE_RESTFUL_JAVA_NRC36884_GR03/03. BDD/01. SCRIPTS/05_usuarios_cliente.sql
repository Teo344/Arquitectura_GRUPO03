-- -------------------------------------------------------------------------------------
-- EurekaBank v2 (TG.2.1 SOAP / TG.2.3 REST, BD en la nube) - copia del script 10 del Taller 2.3
-- (PARCIAL2/Taller2_3/bdd/mysql/10_usuarios_cliente.sql) con el MISMO contenido.
-- Orden de carga: 01 -> 02 -> 03 -> 05 -> 06 -> 07. Idempotente: se puede volver a correr.
-- En AWS RDS ya está cargado (como 10_usuarios_cliente.sql); NO volver a correr el 01 en RDS: borra la base
-- de todo el grupo.
-- -------------------------------------------------------------------------------------
-- =====================================================================================
-- Taller 2.3 - EurekaBank Mashup | Script 10: usuarios de la banca en línea y datos del núcleo
-- Dueña: PERSONA A.
--
-- Columnas como la tabla "usuarios" del taller, pero enlazada al cliente EXISTENTE
-- (cliente.chr_cliecodigo CHAR(5)). Se llama usuario_cliente para no confundirla con la
-- tabla "usuario" (empleados, SHA-256) que usan los TG.2.x y que NO se toca.
--
-- Se corre DESPUÉS de los scripts 01, 02 y 03 de TG.2.3 (03. BDD/01. SCRIPTS).
-- Idempotente (IF NOT EXISTS / INSERT IGNORE), sin DROP ni DELETE. El usuario eureka ya
-- tiene SELECT, INSERT, UPDATE sobre eurekabank.* (script 03): no hace falta otro GRANT.
--
-- CLAVE DE TODOS LOS USUARIOS DE PRUEBA: MONSTER9 (hash BCrypt de costo 10).
--
-- Qué caso prueba cada usuario (los de comercios están en el script 11):
--   alan   00005  PEN 00100001 + USD 00100002   cliente principal de las pruebas automáticas
--   eric   00001  PEN 00200002                  "otro cliente" (QR16, cuentas ajenas)
--   edgar  00007  USD 00200003                  dueño de la cuenta ajena 00200003 (CP, QR08)
--   juan   00023  USD 00400001 (2 500.00)       ejemplos del PDF: CP01-CP03 (2 500 -> 2 700),
--                 USD 00400002 (  500.00)       prueba integral del pago QR (500 -> 454.50),
--                 PEN 00400003 (1 200.00)       QR12 (moneda distinta) y saldos en otra moneda,
--                 USD 00400004 CANCELADA        CP08 (operar una cuenta inactiva)
--   pedro  00002  sin cuentas, usuario INACTIVO AUTH-002
--   admin  00008  PEN 00200001, rol ADMIN       /admin/qr y /admin/cobros
-- =====================================================================================
USE eurekabank;

CREATE TABLE IF NOT EXISTS usuario_cliente (
    id_usuario       BIGINT        NOT NULL AUTO_INCREMENT,
    codigo_cliente   CHAR(5)       NOT NULL,
    username         VARCHAR(50)   NOT NULL,
    password_hash    VARCHAR(255)  NOT NULL,          -- BCrypt ($2a$10$...)
    rol              VARCHAR(20)   NOT NULL DEFAULT 'CLIENTE',
    activo           BOOLEAN       NOT NULL DEFAULT TRUE,
    ultimo_acceso    DATETIME      NULL,
    CONSTRAINT pk_usuario_cliente PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_cliente_cliente UNIQUE (codigo_cliente),
    CONSTRAINT uq_usuario_cliente_username UNIQUE (username),
    CONSTRAINT chk_usuario_cliente_rol CHECK (rol IN ('CLIENTE', 'ADMIN')),
    CONSTRAINT fk_usuario_cliente_cliente FOREIGN KEY (codigo_cliente)
        REFERENCES cliente (chr_cliecodigo) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

-- ---- Cliente de los ejemplos del PDF: JUAN PEREZ (00023) -----------------------------------
-- Cuentas en la sucursal 004 (Pardo, que no tenía cuentas). Cada cuenta nace con su movimiento
-- de apertura (001) para que la consulta de cuadre (consulta 5 de 04_consultas.sql) dé OK.
INSERT IGNORE INTO cliente (chr_cliecodigo, vch_cliepaterno, vch_cliematerno, vch_clienombre, chr_cliedni,
                            vch_clieciudad, vch_cliedireccion, vch_clietelefono, vch_clieemail) VALUES
    ('00023', 'PEREZ', 'GOMEZ', 'JUAN', '17123456', 'Quito', 'Av. 10 de Agosto N25-14', '0991234567',
     'juan.perez@correo.ec');

INSERT IGNORE INTO cuenta (chr_cuencodigo, chr_monecodigo, chr_sucucodigo, chr_emplcreacuenta, chr_cliecodigo,
                           dec_cuensaldo, dtt_cuenfechacreacion, vch_cuenestado, int_cuencontmov, chr_cuenclave) VALUES
    ('00400001', '02', '004', '9999', '00023', 2500.00, '2026-11-02', 'ACTIVO',    1, '123456'),
    ('00400002', '02', '004', '9999', '00023',  500.00, '2026-11-02', 'ACTIVO',    1, '123456'),
    ('00400003', '01', '004', '9999', '00023', 1200.00, '2026-11-02', 'ACTIVO',    1, '123456'),
    ('00400004', '02', '004', '9999', '00023',    0.00, '2026-11-02', 'CANCELADO', 2, '123456');

INSERT IGNORE INTO movimiento (chr_cuencodigo, int_movinumero, dtt_movifecha, chr_emplcodigo, chr_tipocodigo,
                               dec_moviimporte, chr_cuenreferencia) VALUES
    ('00400001', 1, '2026-11-02', '9999', '001', 2500.00, NULL),
    ('00400002', 1, '2026-11-02', '9999', '001',  500.00, NULL),
    ('00400003', 1, '2026-11-02', '9999', '001', 1200.00, NULL),
    ('00400004', 1, '2026-11-02', '9999', '001',  100.00, NULL),
    ('00400004', 2, '2026-11-10', '9999', '002',  100.00, NULL);   -- cancelación: saldo 0

UPDATE sucursal SET int_sucucontcuenta = GREATEST(int_sucucontcuenta, 4) WHERE chr_sucucodigo = '004';

-- ---- Usuarios -------------------------------------------------------------------------------
INSERT IGNORE INTO usuario_cliente (codigo_cliente, username, password_hash, rol, activo) VALUES
    ('00005', 'alan',  '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE),
    ('00001', 'eric',  '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE),
    ('00007', 'edgar', '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE),
    ('00023', 'juan',  '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', TRUE),
    ('00002', 'pedro', '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'CLIENTE', FALSE),
    ('00008', 'admin', '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W', 'ADMIN',   TRUE);

-- Si la base ya tenía los usuarios con otra clave (versión anterior del script), se igualan a
-- MONSTER9 y se deja a pedro inactivo. Volver a correrlo no cambia nada.
UPDATE usuario_cliente SET password_hash = '$2a$10$aI1g6fhE0HH9KtNThKnry.isvI7xeUkNUVxF4HaSchLgUP6lmMZ3W'
WHERE username IN ('alan', 'eric', 'edgar', 'juan', 'pedro', 'admin');
UPDATE usuario_cliente SET activo = FALSE WHERE username = 'pedro';

SELECT u.username, u.rol, u.activo, u.codigo_cliente,
       CONCAT(c.vch_clienombre, ' ', c.vch_cliepaterno) AS nombre
FROM usuario_cliente u JOIN cliente c ON c.chr_cliecodigo = u.codigo_cliente
ORDER BY u.codigo_cliente;
