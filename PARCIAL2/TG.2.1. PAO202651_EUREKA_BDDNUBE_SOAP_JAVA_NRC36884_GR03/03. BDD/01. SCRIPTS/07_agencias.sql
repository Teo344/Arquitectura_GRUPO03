-- -------------------------------------------------------------------------------------
-- EurekaBank v2 (TG.2.1 SOAP / TG.2.3 REST, BD en la nube) - copia del script 12 del Taller 2.3
-- (PARCIAL2/Taller2_3/bdd/mysql/12_agencias.sql) con el MISMO contenido.
-- Orden de carga: 01 -> 02 -> 03 -> 05 -> 06 -> 07. Idempotente: se puede volver a correr.
-- En AWS RDS ya está cargado (como 12_agencias.sql); NO volver a correr el 01 en RDS: borra la base
-- de todo el grupo.
-- -------------------------------------------------------------------------------------
-- =====================================================================================
-- Taller 2.3 - EurekaBank Mashup | Script 12: agencias para el mapa
-- Dueña: PERSONA B. Propuesta inicial: B puede ajustarla.
--
-- Tabla nueva con las columnas del taller ("sucursal" no sirve: sus datos son de Perú y no
-- tiene coordenadas). Diferencia con el taller: estado es VARCHAR + CHECK en vez de ENUM,
-- para que Hibernate (validate) lo acepte como String sin trucos.
-- Sin CHECK de rango en latitud/longitud A PROPÓSITO: el caso MAP12 exige poder guardar una
-- agencia con coordenadas inválidas y que la aplicación la excluya y lo registre en el log.
--
-- Se corre DESPUÉS de los scripts 01, 02 y 03 de TG.2.1. Idempotente y sin DROP/DELETE.
-- Coordenadas aproximadas (WGS84): verificarlas en openstreetmap.org si hace falta.
-- =====================================================================================
USE eurekabank;

CREATE TABLE IF NOT EXISTS agencias (
    id_agencia      BIGINT         NOT NULL AUTO_INCREMENT,
    codigo          VARCHAR(15)    NOT NULL,
    nombre          VARCHAR(100)   NOT NULL,
    direccion       VARCHAR(200)   NOT NULL,
    ciudad          VARCHAR(80)    NOT NULL,
    provincia       VARCHAR(80)    NOT NULL,
    telefono        VARCHAR(20)    NULL,
    correo          VARCHAR(120)   NULL,
    latitud         DECIMAL(10,7)  NOT NULL,
    longitud        DECIMAL(10,7)  NOT NULL,
    horario         VARCHAR(150)   NULL,
    servicios       VARCHAR(500)   NULL,
    estado          VARCHAR(10)    NOT NULL DEFAULT 'ACTIVA',
    fecha_registro  TIMESTAMP      NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_agencias PRIMARY KEY (id_agencia),
    CONSTRAINT uq_agencia_codigo UNIQUE (codigo),
    CONSTRAINT chk_agencia_estado CHECK (estado IN ('ACTIVA', 'INACTIVA')),
    INDEX idx_agencia_estado (estado)
) ENGINE = InnoDB;

-- 6 agencias ACTIVAS en Quito (el taller pide al menos 5) y 1 INACTIVA (caso MAP04).
INSERT IGNORE INTO agencias (codigo, nombre, direccion, ciudad, provincia, telefono, correo,
                             latitud, longitud, horario, servicios, estado) VALUES
    ('AGE001', 'Agencia EurekaBank Centro',    'García Moreno y Chile (Plaza Grande)',   'Quito', 'Pichincha',
     '022345678', 'centro@eurekabank.com',   -0.2201640, -78.5123270, 'Lunes a viernes 09:00-17:00',
     'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
    ('AGE002', 'Agencia EurekaBank Norte',     'Av. Amazonas y Av. Naciones Unidas',     'Quito', 'Pichincha',
     '022345679', 'norte@eurekabank.com',    -0.1765000, -78.4845000, 'Lunes a viernes 09:00-17:00',
     'Cajeros, depósitos, retiros, atención al cliente', 'ACTIVA'),
    ('AGE003', 'Agencia EurekaBank Valle',     'Av. Interoceánica y Pampite, Cumbayá',   'Quito', 'Pichincha',
     '022345680', 'valle@eurekabank.com',    -0.1984000, -78.4354000, 'Lunes a sábado 09:00-18:00',
     'Cajeros, depósitos, retiros', 'ACTIVA'),
    ('AGE004', 'Agencia EurekaBank Mariscal',  'Av. Amazonas y Av. Colón',               'Quito', 'Pichincha',
     '022345681', 'mariscal@eurekabank.com', -0.2008000, -78.4934000, 'Lunes a viernes 08:30-17:00',
     'Depósitos, retiros, atención al cliente', 'ACTIVA'),
    ('AGE005', 'Agencia EurekaBank Sur',       'Av. Morán Valverde y Av. Quitumbe Ñan', 'Quito', 'Pichincha',
     '022345682', 'sur@eurekabank.com',      -0.2843000, -78.5432000, 'Lunes a domingo 10:00-20:00',
     'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
    ('AGE006', 'Agencia EurekaBank Condado',   'Av. La Prensa y Av. John F. Kennedy',   'Quito', 'Pichincha',
     '022345683', 'condado@eurekabank.com',  -0.1028000, -78.4900000, 'Lunes a domingo 10:00-20:00',
     'Cajeros, depósitos, retiros', 'ACTIVA'),
    ('AGE007', 'Agencia EurekaBank El Recreo', 'Av. Pedro Vicente Maldonado (El Recreo)', 'Quito', 'Pichincha',
     '022345684', 'recreo@eurekabank.com',   -0.2532000, -78.5223000, 'Cerrada por remodelación',
     'Sin servicio', 'INACTIVA');

-- Dos agencias ACTIVAS con coordenadas inválidas, para ver el caso MAP12 también en la página:
-- AgenciaService las excluye del mapa y de /api/agencias y deja un aviso en el log de Payara.
INSERT IGNORE INTO agencias (codigo, nombre, direccion, ciudad, provincia, telefono, correo,
                             latitud, longitud, horario, servicios, estado) VALUES
    ('AGE008', 'Agencia EurekaBank Tumbaco (latitud inválida)', 'Av. Interoceánica, Tumbaco', 'Quito', 'Pichincha',
     '022345685', 'tumbaco@eurekabank.com',  999.0000000, -78.4000000, 'Lunes a viernes 09:00-17:00',
     'Cajeros', 'ACTIVA'),
    ('AGE009', 'Agencia EurekaBank Carapungo (sin coordenadas)', 'Av. Simón Bolívar, Carapungo', 'Quito', 'Pichincha',
     '022345686', 'carapungo@eurekabank.com',  0.0000000,   0.0000000, 'Lunes a viernes 09:00-17:00',
     'Cajeros', 'ACTIVA');

SELECT codigo, nombre, latitud, longitud, estado FROM agencias ORDER BY codigo;
