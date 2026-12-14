-- =============================================================
-- Core bancario + módulo de crédito - Examen Parcial 2 - Mateo Criollo
-- Script 01: estructura de bancodb (MySQL 8.4, AWS RDS grupo03-mysql)
-- Traducido de 03_BancoDB_DDL.sql (SQL Server) del enunciado.
-- Cambios:
--   Clientes.Id       UNIQUEIDENTIFIER -> CHAR(36) con UUID()
--   Movimientos.Tipo  DEPOSITO | RETIRO | PAGO_QR | COBRO_QR
--   Amortizaciones    + Interes, Capital, Saldo (formato del caso)
--   Establecimientos y CobrosQr: pago con QR (mismo diseño del Taller 2.3)
--   ON DELETE: RESTRICT; en un banco no se borra historia en cascada.
-- =============================================================

DROP DATABASE IF EXISTS bancodb;
CREATE DATABASE bancodb CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE bancodb;

CREATE TABLE Clientes (
    Id               CHAR(36)     NOT NULL DEFAULT (UUID()),
    Cedula           VARCHAR(50)  NOT NULL,
    Nombre           VARCHAR(200) NOT NULL,
    Apellido         VARCHAR(200) NOT NULL,
    FechaNacimiento  DATE         NOT NULL,
    Genero           VARCHAR(50)  NOT NULL,
    Estado           VARCHAR(50)  NOT NULL,
    CONSTRAINT PK_Clientes PRIMARY KEY (Id),
    CONSTRAINT UQ_Clientes_Cedula UNIQUE (Cedula),
    CONSTRAINT CK_Clientes_Genero CHECK (Genero IN ('MASCULINO', 'FEMENINO', 'EMPRESA')),
    CONSTRAINT CK_Clientes_Estado CHECK (Estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE = InnoDB;

CREATE TABLE Cuentas (
    Numero     VARCHAR(50)   NOT NULL,
    ClienteId  CHAR(36)      NOT NULL,
    Tipo       VARCHAR(50)   NOT NULL,
    Saldo      DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_Cuentas PRIMARY KEY (Numero),
    CONSTRAINT CK_Cuentas_Saldo CHECK (Saldo >= 0),
    CONSTRAINT FK_Cuentas_Clientes FOREIGN KEY (ClienteId) REFERENCES Clientes (Id)
) ENGINE = InnoDB;

CREATE TABLE Movimientos (
    Codigo        INT           NOT NULL AUTO_INCREMENT,
    CuentaNumero  VARCHAR(50)   NOT NULL,
    Tipo          VARCHAR(50)   NOT NULL,
    Monto         DECIMAL(18,2) NOT NULL,
    Fecha         DATETIME      NOT NULL,
    CONSTRAINT PK_Movimientos PRIMARY KEY (Codigo),
    CONSTRAINT CK_Movimientos_Tipo CHECK (Tipo IN ('DEPOSITO', 'RETIRO', 'PAGO_QR', 'COBRO_QR')),
    CONSTRAINT CK_Movimientos_Monto CHECK (Monto > 0),
    CONSTRAINT FK_Movimientos_Cuentas FOREIGN KEY (CuentaNumero) REFERENCES Cuentas (Numero),
    INDEX IX_Movimientos_Cuenta_Fecha (CuentaNumero, Tipo, Fecha)
) ENGINE = InnoDB;

CREATE TABLE Creditos (
    Codigo           INT           NOT NULL AUTO_INCREMENT,
    ClienteId        CHAR(36)      NOT NULL,
    Monto            DECIMAL(18,2) NOT NULL,
    PlazoMeses       INT           NOT NULL,
    TasaAnual        DECIMAL(18,2) NOT NULL,
    FechaAprobacion  DATETIME      NOT NULL,
    Estado           VARCHAR(50)   NOT NULL,
    Referencia       VARCHAR(50)   NULL,      -- número de factura de TicketPremium
    CONSTRAINT PK_Creditos PRIMARY KEY (Codigo),
    CONSTRAINT CK_Creditos_Plazo CHECK (PlazoMeses BETWEEN 3 AND 18),
    CONSTRAINT CK_Creditos_Monto CHECK (Monto > 0),
    CONSTRAINT CK_Creditos_Estado CHECK (Estado IN ('ACTIVO', 'CANCELADO')),
    CONSTRAINT FK_Creditos_Clientes FOREIGN KEY (ClienteId) REFERENCES Clientes (Id),
    INDEX IX_Creditos_Cliente_Estado (ClienteId, Estado)
) ENGINE = InnoDB;

CREATE TABLE Amortizaciones (
    Codigo         INT           NOT NULL AUTO_INCREMENT,
    CreditoCodigo  INT           NOT NULL,
    NumeroCuota    INT           NOT NULL,
    ValorCuota     DECIMAL(18,2) NOT NULL,
    Interes        DECIMAL(18,2) NOT NULL,
    Capital        DECIMAL(18,2) NOT NULL,
    Saldo          DECIMAL(18,2) NOT NULL,
    FechaPago      DATE          NOT NULL,
    CONSTRAINT PK_Amortizaciones PRIMARY KEY (Codigo),
    CONSTRAINT UQ_Amortizaciones_Cuota UNIQUE (CreditoCodigo, NumeroCuota),
    CONSTRAINT FK_Amortizaciones_Creditos FOREIGN KEY (CreditoCodigo) REFERENCES Creditos (Codigo)
) ENGINE = InnoDB;

-- Comercio que cobra con QR (TicketPremium) y la cuenta donde recibe el dinero
CREATE TABLE Establecimientos (
    Codigo        VARCHAR(20)  NOT NULL,
    Nombre        VARCHAR(100) NOT NULL,
    CuentaNumero  VARCHAR(50)  NOT NULL,
    CONSTRAINT PK_Establecimientos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Establecimientos_Cuentas FOREIGN KEY (CuentaNumero) REFERENCES Cuentas (Numero)
) ENGINE = InnoDB;

-- QR dinámico: un cobro por compra. ClaveIdempotencia evita cobrar dos veces (doble clic, reintento)
CREATE TABLE CobrosQr (
    Token               CHAR(36)      NOT NULL,
    EstablecimientoCodigo VARCHAR(20) NOT NULL,
    Referencia          VARCHAR(50)   NOT NULL,   -- número de factura
    Monto               DECIMAL(18,2) NOT NULL,
    Estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    FechaCreacion       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FechaExpiracion     DATETIME      NOT NULL,
    CuentaOrigen        VARCHAR(50)   NULL,
    MovDebito           INT           NULL,
    MovCredito          INT           NULL,
    ClaveIdempotencia   VARCHAR(64)   NULL,
    FechaPago           DATETIME      NULL,
    CONSTRAINT PK_CobrosQr PRIMARY KEY (Token),
    CONSTRAINT UQ_CobrosQr_Referencia UNIQUE (EstablecimientoCodigo, Referencia),
    CONSTRAINT UQ_CobrosQr_Idempotencia UNIQUE (ClaveIdempotencia),
    CONSTRAINT CK_CobrosQr_Monto CHECK (Monto > 0),
    CONSTRAINT CK_CobrosQr_Estado CHECK (Estado IN ('PENDIENTE', 'PAGADO', 'EXPIRADO')),
    CONSTRAINT FK_CobrosQr_Establecimientos FOREIGN KEY (EstablecimientoCodigo) REFERENCES Establecimientos (Codigo),
    CONSTRAINT FK_CobrosQr_Cuentas FOREIGN KEY (CuentaOrigen) REFERENCES Cuentas (Numero),
    CONSTRAINT FK_CobrosQr_MovDebito FOREIGN KEY (MovDebito) REFERENCES Movimientos (Codigo),
    CONSTRAINT FK_CobrosQr_MovCredito FOREIGN KEY (MovCredito) REFERENCES Movimientos (Codigo)
) ENGINE = InnoDB;
