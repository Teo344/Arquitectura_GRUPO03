-- =====================================================================================
-- Taller 2.3 - EurekaBank Mashup | Script 10: usuarios de la banca en línea
-- Dueña: PERSONA A (login con BCrypt). Propuesta inicial: A puede ajustarla.
--
-- Columnas como la tabla "usuarios" del taller, pero enlazada al cliente EXISTENTE
-- (cliente.chr_cliecodigo CHAR(5)). Se llama usuario_cliente para no confundirla con la
-- tabla "usuario" (empleados, SHA-256) que usan los TG.2.x y que NO se toca.
--
-- Se corre DESPUÉS de los scripts 01, 02 y 03 de TG.2.1 (03. BDD/01. SCRIPTS).
-- Idempotente (IF NOT EXISTS / INSERT IGNORE), sin DROP ni DELETE. El usuario eureka ya
-- tiene SELECT, INSERT, UPDATE sobre eurekabank.* (script 03): no hace falta otro GRANT.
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

-- Usuarios de prueba. Clave de TODOS: Eureka123 (hash BCrypt de costo 10).
--   alan  -> cliente 00005 (cuenta en soles 00100001 y en dólares 00100002)
--   eric  -> cliente 00001 (cuenta en soles 00200002)
--   edgar -> cliente 00007 (cuenta en dólares 00200003)
--   admin -> cliente 00008, rol ADMIN (genera los códigos QR)
INSERT IGNORE INTO usuario_cliente (codigo_cliente, username, password_hash, rol) VALUES
    ('00005', 'alan',  '$2a$10$jSn5GprUBTEBaXR8P81FOunSkqg9NArnvf8zq6QMeKUQfyq53YlEi', 'CLIENTE'),
    ('00001', 'eric',  '$2a$10$jSn5GprUBTEBaXR8P81FOunSkqg9NArnvf8zq6QMeKUQfyq53YlEi', 'CLIENTE'),
    ('00007', 'edgar', '$2a$10$jSn5GprUBTEBaXR8P81FOunSkqg9NArnvf8zq6QMeKUQfyq53YlEi', 'CLIENTE'),
    ('00008', 'admin', '$2a$10$jSn5GprUBTEBaXR8P81FOunSkqg9NArnvf8zq6QMeKUQfyq53YlEi', 'ADMIN');

SELECT u.username, u.rol, u.codigo_cliente,
       CONCAT(c.vch_clienombre, ' ', c.vch_cliepaterno) AS nombre
FROM usuario_cliente u JOIN cliente c ON c.chr_cliecodigo = u.codigo_cliente;
