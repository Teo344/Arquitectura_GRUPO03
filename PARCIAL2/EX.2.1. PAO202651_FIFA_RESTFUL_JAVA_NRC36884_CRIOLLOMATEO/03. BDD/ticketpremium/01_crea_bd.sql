-- =============================================================
-- TicketPremium - Examen Parcial 2 - Mateo Criollo
-- Script 01: estructura de ticketpremiumdb (MySQL 8.4, AWS RDS)
-- Traducido de 01_TicketPremiumDB_DDL.sql (SQL Server) del enunciado.
-- Cambios respecto al original:
--   Estadios         + Latitud/Longitud (mapa de estadios, mashup)
--   Asientos         + ReservadoPor (quién tiene la reserva temporal)
--   Facturas         + Estado, PlazoMeses, CreditoCodigo (Core) y TokenQr (pago QR)
--   DetallesFactura  + NombreOcupante (quién se sienta en el asiento)
--   ON DELETE: RESTRICT donde un borrado en cascada destruiría facturas.
-- =============================================================

DROP DATABASE IF EXISTS ticketpremiumdb;
CREATE DATABASE ticketpremiumdb CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE ticketpremiumdb;

CREATE TABLE Paises (
    Codigo      VARCHAR(10)  NOT NULL,
    Nombre      VARCHAR(100) NOT NULL,
    Continente  VARCHAR(50)  NULL,
    CONSTRAINT PK_Paises PRIMARY KEY (Codigo)
) ENGINE = InnoDB;

CREATE TABLE Estadios (
    Codigo          VARCHAR(10)   NOT NULL,
    Nombre          VARCHAR(100)  NOT NULL,
    Ciudad          VARCHAR(100)  NULL,
    CapacidadTotal  INT           NOT NULL,
    PaisCodigo      VARCHAR(10)   NOT NULL,
    Latitud         DECIMAL(9,6)  NULL,
    Longitud        DECIMAL(9,6)  NULL,
    CONSTRAINT PK_Estadios PRIMARY KEY (Codigo),
    CONSTRAINT CK_Estadios_Capacidad CHECK (CapacidadTotal > 0),
    CONSTRAINT FK_Estadios_Paises FOREIGN KEY (PaisCodigo) REFERENCES Paises (Codigo)
) ENGINE = InnoDB;

CREATE TABLE Localidades (
    Codigo         VARCHAR(10)   NOT NULL,
    Descripcion    VARCHAR(100)  NULL,
    Capacidad      INT           NOT NULL,
    PrecioBase     DECIMAL(18,2) NOT NULL,
    EstadioCodigo  VARCHAR(10)   NOT NULL,
    CONSTRAINT PK_Localidades PRIMARY KEY (Codigo),
    CONSTRAINT CK_Localidades_Precio CHECK (PrecioBase > 0),
    CONSTRAINT FK_Localidades_Estadios FOREIGN KEY (EstadioCodigo) REFERENCES Estadios (Codigo)
) ENGINE = InnoDB;

CREATE TABLE Partidos (
    Codigo           VARCHAR(10)  NOT NULL,
    EquipoLocal      VARCHAR(100) NOT NULL,
    EquipoVisitante  VARCHAR(100) NOT NULL,
    FechaHora        DATETIME     NOT NULL,
    EstadioCodigo    VARCHAR(10)  NOT NULL,
    CONSTRAINT PK_Partidos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Partidos_Estadios FOREIGN KEY (EstadioCodigo) REFERENCES Estadios (Codigo)
) ENGINE = InnoDB;

CREATE TABLE Clientes (
    Cedula           VARCHAR(20)  NOT NULL,
    Nombre           VARCHAR(100) NOT NULL,
    Apellido         VARCHAR(100) NOT NULL,
    FechaNacimiento  DATE         NOT NULL,
    Genero           VARCHAR(20)  NULL,
    Telefono         VARCHAR(20)  NULL,
    Email            VARCHAR(200) NULL,
    PasswordHash     VARCHAR(256) NOT NULL DEFAULT '',
    Rol              VARCHAR(20)  NOT NULL DEFAULT 'CLIENTE',
    CONSTRAINT PK_Clientes PRIMARY KEY (Cedula),
    CONSTRAINT UQ_Clientes_Email UNIQUE (Email),
    CONSTRAINT CK_Clientes_Rol CHECK (Rol IN ('ADMIN', 'CLIENTE'))
) ENGINE = InnoDB;

-- Mismo código de asiento que en fifadb (AS-L-PAR-045-2-A6): así se cruzan los dos sistemas
CREATE TABLE Asientos (
    Codigo            VARCHAR(30) NOT NULL,
    Fila              VARCHAR(5)  NULL,
    Numero            INT         NOT NULL,
    Estado            VARCHAR(20) NOT NULL DEFAULT 'LIBRE',
    TimestampReserva  DATETIME    NULL,
    ReservadoPor      VARCHAR(20) NULL,
    LocalidadCodigo   VARCHAR(10) NOT NULL,
    PartidoCodigo     VARCHAR(10) NOT NULL,
    CONSTRAINT PK_Asientos PRIMARY KEY (Codigo),
    CONSTRAINT CK_Asientos_Estado CHECK (Estado IN ('LIBRE', 'RESERVADO', 'VENDIDO')),
    CONSTRAINT FK_Asientos_Localidades FOREIGN KEY (LocalidadCodigo) REFERENCES Localidades (Codigo),
    CONSTRAINT FK_Asientos_Partidos FOREIGN KEY (PartidoCodigo) REFERENCES Partidos (Codigo),
    CONSTRAINT FK_Asientos_Clientes FOREIGN KEY (ReservadoPor) REFERENCES Clientes (Cedula),
    INDEX IX_Asientos_Partido_Estado (PartidoCodigo, Estado)
) ENGINE = InnoDB;

-- Estado: EMITIDA; PENDIENTE mientras espera la confirmación del pago QR; ANULADA si el QR vence
CREATE TABLE Facturas (
    Numero         VARCHAR(30)   NOT NULL,
    Fecha          DATETIME      NOT NULL,
    Subtotal       DECIMAL(18,2) NOT NULL,
    Descuento      DECIMAL(18,2) NOT NULL,
    Iva            DECIMAL(18,2) NOT NULL,
    Total          DECIMAL(18,2) NOT NULL,
    MetodoPago     VARCHAR(30)   NOT NULL,
    Estado         VARCHAR(20)   NOT NULL DEFAULT 'EMITIDA',
    PlazoMeses     INT           NULL,
    CreditoCodigo  INT           NULL,
    TokenQr        CHAR(36)      NULL,
    ClienteCedula  VARCHAR(20)   NOT NULL,
    CONSTRAINT PK_Facturas PRIMARY KEY (Numero),
    CONSTRAINT UQ_Facturas_TokenQr UNIQUE (TokenQr),
    CONSTRAINT CK_Facturas_Metodo CHECK (MetodoPago IN ('EFECTIVO', 'CREDITO', 'QR')),
    CONSTRAINT CK_Facturas_Estado CHECK (Estado IN ('EMITIDA', 'PENDIENTE', 'ANULADA')),
    CONSTRAINT CK_Facturas_Plazo CHECK (PlazoMeses IS NULL OR PlazoMeses BETWEEN 3 AND 18),
    CONSTRAINT CK_Facturas_Total CHECK (Total = Subtotal - Descuento + Iva),
    CONSTRAINT FK_Facturas_Clientes FOREIGN KEY (ClienteCedula) REFERENCES Clientes (Cedula),
    INDEX IX_Facturas_Cliente (ClienteCedula, Fecha)
) ENGINE = InnoDB;

CREATE TABLE DetallesFactura (
    Id              INT           NOT NULL AUTO_INCREMENT,
    FacturaNumero   VARCHAR(30)   NOT NULL,
    AsientoCodigo   VARCHAR(30)   NOT NULL,
    PrecioUnitario  DECIMAL(18,2) NOT NULL,
    NombreOcupante  VARCHAR(150)  NOT NULL,
    CONSTRAINT PK_DetallesFactura PRIMARY KEY (Id),
    CONSTRAINT FK_Detalles_Facturas FOREIGN KEY (FacturaNumero) REFERENCES Facturas (Numero) ON DELETE CASCADE,
    CONSTRAINT FK_Detalles_Asientos FOREIGN KEY (AsientoCodigo) REFERENCES Asientos (Codigo),
    INDEX IX_Detalles_Asiento (AsientoCodigo)
) ENGINE = InnoDB;
