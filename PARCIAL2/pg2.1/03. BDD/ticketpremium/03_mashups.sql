-- =============================================================
-- TicketPremium (comercializadora de localidades) - Grupo 03 (NRC 36884)
-- Script 03: mashups
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
--
--  1. Mapa y mejor ruta: ubicación de cada estadio y un punto de partida conocido (el aeropuerto).
--     La ruta la calcula el servidor con OSRM; el mapa lo dibuja cada cliente con OpenStreetMap.
--  2. Pago con QR: la factura guarda el token del cobro del banco y cuándo vence.
--  3. Conversión de moneda: no necesita tablas (API Frankfurter).
-- =============================================================

USE ticketpremium_pg21;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_as_ci;
SET time_zone = '-05:00';

-- ---- 1. Mapa ------------------------------------------------------------------------------
ALTER TABLE Estadios ADD COLUMN Latitud DECIMAL(9,6) NULL, ADD COLUMN Longitud DECIMAL(9,6) NULL;
ALTER TABLE Estadios ADD CONSTRAINT CK_Estadios_Coordenadas CHECK (
    (Latitud IS NULL AND Longitud IS NULL)
    OR (Latitud IS NOT NULL AND Longitud IS NOT NULL AND Latitud BETWEEN -90 AND 90 AND Longitud BETWEEN -180 AND 180));

UPDATE Estadios e
JOIN (VALUES
    ROW('EST-001', 40.813500, -74.074500),
    ROW('EST-002', 32.747300, -97.094500),
    ROW('EST-003', 39.048900, -94.483900),
    ROW('EST-004', 29.684700, -95.410700),
    ROW('EST-005', 33.755400, -84.400800),
    ROW('EST-006', 33.953500, -118.339200),
    ROW('EST-007', 39.900800, -75.167500),
    ROW('EST-008', 47.595200, -122.331600),
    ROW('EST-009', 37.403000, -121.970000),
    ROW('EST-010', 42.090900, -71.264300),
    ROW('EST-011', 25.958000, -80.238900),
    ROW('EST-012', 19.302900, -99.150500),
    ROW('EST-013', 25.669000, -100.244500),
    ROW('EST-014', 20.681700, -103.462700),
    ROW('EST-015', 49.276800, -123.112000),
    ROW('EST-016', 43.633200, -79.418600)
) AS c (Codigo, Latitud, Longitud) ON c.Codigo = e.Codigo
SET e.Latitud = c.Latitud, e.Longitud = c.Longitud;

CREATE TABLE PuntosPartida (
    Codigo            VARCHAR(10)    NOT NULL,
    EstadioCodigo     VARCHAR(10)    NOT NULL,
    Nombre            VARCHAR(100)   NOT NULL,
    Latitud           DECIMAL(9,6)    NOT NULL,
    Longitud          DECIMAL(9,6)    NOT NULL,
    CONSTRAINT PK_PuntosPartida PRIMARY KEY (Codigo),
    CONSTRAINT CK_PuntosPartida_Coordenadas CHECK (Latitud BETWEEN -90 AND 90 AND Longitud BETWEEN -180 AND 180),
    CONSTRAINT FK_PuntosPartida_Estadios FOREIGN KEY (EstadioCodigo) REFERENCES Estadios (Codigo) ON DELETE CASCADE
) ENGINE = InnoDB;
INSERT INTO PuntosPartida (Codigo, EstadioCodigo, Nombre, Latitud, Longitud) VALUES
('PP-001', 'EST-001', 'Aeropuerto Newark Liberty (EWR)', 40.689500, -74.174500),
('PP-002', 'EST-002', 'Aeropuerto Dallas/Fort Worth (DFW)', 32.899800, -97.040300),
('PP-003', 'EST-003', 'Aeropuerto de Kansas City (MCI)', 39.297600, -94.713900),
('PP-004', 'EST-004', 'Aeropuerto George Bush de Houston (IAH)', 29.990200, -95.336800),
('PP-005', 'EST-005', 'Aeropuerto Hartsfield-Jackson de Atlanta (ATL)', 33.640700, -84.427700),
('PP-006', 'EST-006', 'Aeropuerto de Los Ángeles (LAX)', 33.941600, -118.408500),
('PP-007', 'EST-007', 'Aeropuerto de Filadelfia (PHL)', 39.874400, -75.242400),
('PP-008', 'EST-008', 'Aeropuerto Seattle-Tacoma (SEA)', 47.450200, -122.308800),
('PP-009', 'EST-009', 'Aeropuerto de San José (SJC)', 37.363900, -121.928900),
('PP-010', 'EST-010', 'Aeropuerto Logan de Boston (BOS)', 42.365600, -71.009600),
('PP-011', 'EST-011', 'Aeropuerto de Miami (MIA)', 25.795900, -80.287000),
('PP-012', 'EST-012', 'Aeropuerto de la Ciudad de México (MEX)', 19.436100, -99.071900),
('PP-013', 'EST-013', 'Aeropuerto de Monterrey (MTY)', 25.778500, -100.106900),
('PP-014', 'EST-014', 'Aeropuerto de Guadalajara (GDL)', 20.521800, -103.311100),
('PP-015', 'EST-015', 'Aeropuerto de Vancouver (YVR)', 49.196700, -123.181500),
('PP-016', 'EST-016', 'Aeropuerto Pearson de Toronto (YYZ)', 43.677700, -79.624800);

-- ---- 2. Pago con QR -----------------------------------------------------------------------
ALTER TABLE Facturas ADD COLUMN TokenQr VARCHAR(64) NULL, ADD COLUMN VenceQr DATETIME(6) NULL;
CREATE UNIQUE INDEX UQ_Facturas_TokenQr ON Facturas (TokenQr);

-- Comprobación
SELECT e.Codigo, e.Nombre, e.Latitud, e.Longitud, p.Nombre AS PuntoPartida
FROM Estadios e LEFT JOIN PuntosPartida p ON p.EstadioCodigo = e.Codigo ORDER BY e.Codigo;
