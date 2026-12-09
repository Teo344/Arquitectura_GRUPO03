-- =====================================================================================
-- EurekaBank v2 .NET (TG.2.2 SOAP / TG.2.4 REST, BD en la nube) - Script 07
-- Agencias de Quito con su ubicación (RF-11, RF-12 y RF-13). Mismos datos que la versión Java.
--
-- Se ejecuta con el usuario admin DESPUÉS de 01, 02 y 03. Idempotente, sin DROP ni DELETE.
--   6 agencias ACTIVAS, 1 INACTIVA (AGE007) y 2 activas con coordenadas inválidas (AGE008 con
--   latitud 999 y AGE009 en 0,0): el servidor las excluye del mapa, de las rutas y de la
--   agencia más conveniente, y lo registra en el log.
-- =====================================================================================
USE eurekabank;
GO

IF OBJECT_ID('agencias', 'U') IS NULL
CREATE TABLE agencias (
    id_agencia      BIGINT         IDENTITY(1,1) NOT NULL,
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
    estado          VARCHAR(10)    NOT NULL CONSTRAINT df_agencia_estado DEFAULT 'ACTIVA',
    fecha_registro  DATETIME       NOT NULL CONSTRAINT df_agencia_registro DEFAULT GETDATE(),
    CONSTRAINT pk_agencias PRIMARY KEY (id_agencia),
    CONSTRAINT uq_agencia_codigo UNIQUE (codigo),
    CONSTRAINT chk_agencia_estado CHECK (estado IN ('ACTIVA', 'INACTIVA'))
);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_agencia_estado' AND object_id = OBJECT_ID('agencias'))
    CREATE INDEX idx_agencia_estado ON agencias (estado);
GO

INSERT INTO agencias (codigo, nombre, direccion, ciudad, provincia, telefono, correo,
                      latitud, longitud, horario, servicios, estado)
SELECT v.codigo, v.nombre, v.direccion, 'Quito', 'Pichincha', v.telefono, v.correo,
       v.latitud, v.longitud, v.horario, v.servicios, v.estado
FROM (VALUES
    ('AGE001', 'Agencia EurekaBank Centro',    'García Moreno y Chile (Plaza Grande)',     '022345678', 'centro@eurekabank.com',
        -0.2201640, -78.5123270, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
    ('AGE002', 'Agencia EurekaBank Norte',     'Av. Amazonas y Av. Naciones Unidas',       '022345679', 'norte@eurekabank.com',
        -0.1765000, -78.4845000, 'Lunes a viernes 09:00-17:00', 'Cajeros, depósitos, retiros, atención al cliente', 'ACTIVA'),
    ('AGE003', 'Agencia EurekaBank Valle',     'Av. Interoceánica y Pampite, Cumbayá',     '022345680', 'valle@eurekabank.com',
        -0.1984000, -78.4354000, 'Lunes a sábado 09:00-18:00', 'Cajeros, depósitos, retiros', 'ACTIVA'),
    ('AGE004', 'Agencia EurekaBank Mariscal',  'Av. Amazonas y Av. Colón',                 '022345681', 'mariscal@eurekabank.com',
        -0.2008000, -78.4934000, 'Lunes a viernes 08:30-17:00', 'Depósitos, retiros, atención al cliente', 'ACTIVA'),
    ('AGE005', 'Agencia EurekaBank Sur',       'Av. Morán Valverde y Av. Quitumbe Ñan',    '022345682', 'sur@eurekabank.com',
        -0.2843000, -78.5432000, 'Lunes a domingo 10:00-20:00', 'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
    ('AGE006', 'Agencia EurekaBank Condado',   'Av. La Prensa y Av. John F. Kennedy',      '022345683', 'condado@eurekabank.com',
        -0.1028000, -78.4900000, 'Lunes a domingo 10:00-20:00', 'Cajeros, depósitos, retiros', 'ACTIVA'),
    ('AGE007', 'Agencia EurekaBank El Recreo', 'Av. Pedro Vicente Maldonado (El Recreo)',  '022345684', 'recreo@eurekabank.com',
        -0.2532000, -78.5223000, 'Cerrada por remodelación', 'Sin servicio', 'INACTIVA'),
    ('AGE008', 'Agencia EurekaBank Tumbaco (latitud inválida)', 'Av. Interoceánica, Tumbaco', '022345685', 'tumbaco@eurekabank.com',
        999.0000000, -78.4000000, 'Lunes a viernes 09:00-17:00', 'Cajeros', 'ACTIVA'),
    ('AGE009', 'Agencia EurekaBank Carapungo (sin coordenadas)', 'Av. Simón Bolívar, Carapungo', '022345686', 'carapungo@eurekabank.com',
        0.0000000, 0.0000000, 'Lunes a viernes 09:00-17:00', 'Cajeros', 'ACTIVA')
) AS v (codigo, nombre, direccion, telefono, correo, latitud, longitud, horario, servicios, estado)
WHERE NOT EXISTS (SELECT 1 FROM agencias a WHERE a.codigo = v.codigo);
GO

SELECT codigo, nombre, latitud, longitud, estado FROM agencias ORDER BY codigo;
GO
