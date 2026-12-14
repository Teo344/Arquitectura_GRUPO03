-- =============================================================
-- Federación de Fútbol (FIFA) - Examen Parcial 2 - Mateo Criollo
-- Script 01: estructura de fifadb (MySQL 8.4, AWS RDS grupo03-mysql)
-- Traducido de 02_FifaDB_DDL.sql (SQL Server) del enunciado.
-- Cambios: columna Disponibilidad (la pide el caso: se decrementa
-- en cada venta) y CHECK para que nunca quede negativa.
-- =============================================================

DROP DATABASE IF EXISTS fifadb;
CREATE DATABASE fifadb CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE fifadb;

-- PARTIDO_FUTBOL del enunciado
CREATE TABLE PartidosFutbol (
    Codigo           VARCHAR(50)  NOT NULL,
    EquipoLocal      VARCHAR(100) NOT NULL,
    EquipoVisitante  VARCHAR(100) NOT NULL,
    FechaHora        DATETIME     NOT NULL,
    EstadioCodigo    VARCHAR(50)  NOT NULL,   -- Lugar: el estadio lo administra TicketPremium
    CONSTRAINT PK_PartidosFutbol PRIMARY KEY (Codigo),
    INDEX IX_PartidosFutbol_Fecha (FechaHora)
) ENGINE = InnoDB;

-- LOCALIDAD_PARTIDO del enunciado
CREATE TABLE LocalidadesPartido (
    Codigo           VARCHAR(50)   NOT NULL,
    Descripcion      VARCHAR(100)  NOT NULL,
    PartidoCodigo    VARCHAR(50)   NOT NULL,
    Capacidad        INT           NOT NULL,
    Disponibilidad   INT           NOT NULL,
    PrecioBase       DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_LocalidadesPartido PRIMARY KEY (Codigo),
    CONSTRAINT CK_LocalidadesPartido_Disp CHECK (Disponibilidad >= 0),
    CONSTRAINT CK_LocalidadesPartido_Precio CHECK (PrecioBase > 0),
    CONSTRAINT FK_LocalidadesPartido_Partido FOREIGN KEY (PartidoCodigo)
        REFERENCES PartidosFutbol (Codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE Asientos (
    CodigoAsiento           VARCHAR(50) NOT NULL,
    Fila                    VARCHAR(10) NOT NULL,
    Numero                  INT         NOT NULL,
    Estado                  VARCHAR(20) NOT NULL DEFAULT 'LIBRE',
    TimestampReserva        DATETIME    NULL,
    LocalidadPartidoCodigo  VARCHAR(50) NOT NULL,
    CONSTRAINT PK_Asientos PRIMARY KEY (CodigoAsiento),
    CONSTRAINT CK_Asientos_Estado CHECK (Estado IN ('LIBRE', 'RESERVADO', 'VENDIDO')),
    CONSTRAINT FK_Asientos_Localidad FOREIGN KEY (LocalidadPartidoCodigo)
        REFERENCES LocalidadesPartido (Codigo) ON DELETE CASCADE
) ENGINE = InnoDB;
