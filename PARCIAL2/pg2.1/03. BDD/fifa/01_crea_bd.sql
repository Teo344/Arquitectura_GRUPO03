-- =============================================================
-- Federación (FIFA) - Grupo 03 (NRC 36884)
-- Script 01: creación de fifa_pg21
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
-- Borra y vuelve a crear la base.
-- =============================================================

DROP DATABASE IF EXISTS fifa_pg21;

CREATE DATABASE fifa_pg21
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_as_ci;

USE fifa_pg21;

CREATE TABLE PartidosFutbol (
    Codigo            VARCHAR(50)    NOT NULL,
    EquipoLocal       VARCHAR(100)   NOT NULL,
    EquipoVisitante   VARCHAR(100)   NOT NULL,
    FechaHora         DATETIME       NOT NULL,
    EstadioCodigo     VARCHAR(50)    NOT NULL,
    CONSTRAINT PK_PartidosFutbol PRIMARY KEY (Codigo)
) ENGINE = InnoDB;

-- Capacidad es la disponibilidad: las ventas la restan y las anulaciones la devuelven
CREATE TABLE LocalidadesPartido (
    Codigo            VARCHAR(50)    NOT NULL,
    Descripcion       VARCHAR(100)   NOT NULL,
    PartidoCodigo     VARCHAR(50)    NOT NULL,
    Capacidad         INT            NOT NULL,
    PrecioBase        DECIMAL(18,2)  NOT NULL,
    CONSTRAINT PK_LocalidadesPartido PRIMARY KEY (Codigo),
    CONSTRAINT CK_LocalidadesPartido_Capacidad CHECK (Capacidad >= 0),
    CONSTRAINT FK_LocalidadesPartido_PartidosFutbol FOREIGN KEY (PartidoCodigo)
        REFERENCES PartidosFutbol (Codigo) ON DELETE CASCADE
) ENGINE = InnoDB;
CREATE INDEX IX_LocalidadesPartido_Partido ON LocalidadesPartido (PartidoCodigo);

CREATE TABLE Asientos (
    CodigoAsiento             VARCHAR(50)    NOT NULL,
    Fila                      VARCHAR(10)    NOT NULL,
    Numero                    INT            NOT NULL,
    Estado                    VARCHAR(20)    NOT NULL DEFAULT 'LIBRE',
    TimestampReserva          DATETIME(6)    NULL,
    LocalidadPartidoCodigo    VARCHAR(50)    NOT NULL,
    CONSTRAINT PK_Asientos PRIMARY KEY (CodigoAsiento),
    CONSTRAINT FK_Asientos_LocalidadesPartido FOREIGN KEY (LocalidadPartidoCodigo)
        REFERENCES LocalidadesPartido (Codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

-- Cada venta (DEC) o reintegro (REI) se aplica una sola vez por referencia y localidad
CREATE TABLE MovimientosDisponibilidad (
    Id                INT            NOT NULL AUTO_INCREMENT,
    Referencia        VARCHAR(50)    NOT NULL,
    LocalidadCodigo   VARCHAR(50)    NOT NULL,
    Tipo              VARCHAR(3)     NOT NULL,
    Cantidad          INT            NOT NULL,
    Fecha             DATETIME(6)    NOT NULL,
    CONSTRAINT PK_MovimientosDisponibilidad PRIMARY KEY (Id),
    CONSTRAINT UQ_MovimientosDisponibilidad UNIQUE (Referencia, LocalidadCodigo, Tipo),
    CONSTRAINT CK_MovimientosDisponibilidad_Tipo CHECK (Tipo IN ('DEC', 'REI')),
    CONSTRAINT CK_MovimientosDisponibilidad_Cantidad CHECK (Cantidad > 0),
    CONSTRAINT FK_MovimientosDisponibilidad_Localidades FOREIGN KEY (LocalidadCodigo)
        REFERENCES LocalidadesPartido (Codigo)
) ENGINE = InnoDB;
