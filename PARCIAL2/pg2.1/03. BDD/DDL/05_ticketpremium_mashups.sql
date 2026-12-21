-- =============================================================
-- TicketPremium (comercializadora de localidades) - Grupo 03 (NRC 36884)
-- DDL 05: estructura de los mashups
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
--
--  1. Mapa y mejor ruta: ubicación de cada estadio y un punto de partida conocido (el aeropuerto).
--     La ruta la calcula el servidor con OSRM; el mapa lo dibuja cada cliente con OpenStreetMap.
--     Las coordenadas y los puntos de partida se cargan en DML 05.
--  2. Pago con QR: la factura guarda el token del cobro del banco y cuándo vence.
--  3. Conversión de moneda: no necesita tablas (API Frankfurter).
-- =============================================================

USE ticketpremium_pg21;

-- ---- 1. Mapa ------------------------------------------------------------------------------
ALTER TABLE Estadios ADD COLUMN Latitud DECIMAL(9,6) NULL, ADD COLUMN Longitud DECIMAL(9,6) NULL;
ALTER TABLE Estadios ADD CONSTRAINT CK_Estadios_Coordenadas CHECK (
    (Latitud IS NULL AND Longitud IS NULL)
    OR (Latitud IS NOT NULL AND Longitud IS NOT NULL AND Latitud BETWEEN -90 AND 90 AND Longitud BETWEEN -180 AND 180));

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

-- ---- 2. Pago con QR -----------------------------------------------------------------------
ALTER TABLE Facturas ADD COLUMN TokenQr VARCHAR(64) NULL, ADD COLUMN VenceQr DATETIME(6) NULL;
CREATE UNIQUE INDEX UQ_Facturas_TokenQr ON Facturas (TokenQr);
