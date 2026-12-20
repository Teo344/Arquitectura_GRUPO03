-- =============================================================
-- Core Bancario - Grupo 03 (NRC 36884)
-- Script 01: creación de banco_pg21 (core y módulo de crédito)
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
-- Borra y vuelve a crear la base.
-- =============================================================

DROP DATABASE IF EXISTS banco_pg21;

CREATE DATABASE banco_pg21
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_as_ci;

USE banco_pg21;

-- -------------------------------------------------------------
-- Core bancario
-- -------------------------------------------------------------
CREATE TABLE Clientes (
    Id                CHAR(36)       NOT NULL DEFAULT (UUID()),
    Cedula            VARCHAR(50)    NOT NULL,
    Nombre            VARCHAR(200)   NOT NULL,
    Apellido          VARCHAR(200)   NOT NULL,
    FechaNacimiento   DATETIME       NOT NULL,
    Genero            VARCHAR(50)    NOT NULL,
    Estado            VARCHAR(50)    NOT NULL,
    CONSTRAINT PK_Clientes PRIMARY KEY (Id),
    CONSTRAINT UQ_Clientes_Cedula UNIQUE (Cedula),
    CONSTRAINT CK_Clientes_Estado CHECK (Estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE = InnoDB;

CREATE TABLE Cuentas (
    Numero            VARCHAR(50)    NOT NULL,
    ClienteId         CHAR(36)       NOT NULL,
    Tipo              VARCHAR(50)    NOT NULL,
    Saldo             DECIMAL(18,2)  NOT NULL,
    CONSTRAINT PK_Cuentas PRIMARY KEY (Numero),
    CONSTRAINT CK_Cuentas_Saldo CHECK (Saldo >= 0),
    CONSTRAINT FK_Cuentas_Clientes FOREIGN KEY (ClienteId) REFERENCES Clientes (Id)
) ENGINE = InnoDB;
CREATE INDEX IX_Cuentas_Cliente ON Cuentas (ClienteId);

-- Tipo: DEP depósito, RET retiro, PQR pago con QR, CQR cobro con QR, PCU pago de una cuota.
-- Solo DEP y RET cuentan en las reglas del crédito.
CREATE TABLE Movimientos (
    Codigo            INT            NOT NULL AUTO_INCREMENT,
    CuentaNumero      VARCHAR(50)    NOT NULL,
    Tipo              VARCHAR(50)    NOT NULL,
    Monto             DECIMAL(18,2)  NOT NULL,
    Fecha             DATETIME(6)    NOT NULL,
    CONSTRAINT PK_Movimientos PRIMARY KEY (Codigo),
    CONSTRAINT CK_Movimientos_Tipo CHECK (Tipo IN ('DEP', 'RET', 'PQR', 'CQR', 'PCU')),
    CONSTRAINT CK_Movimientos_Monto CHECK (Monto > 0),
    CONSTRAINT FK_Movimientos_Cuentas FOREIGN KEY (CuentaNumero) REFERENCES Cuentas (Numero)
) ENGINE = InnoDB;
CREATE INDEX IX_Movimientos_Cuenta_Fecha ON Movimientos (CuentaNumero, Fecha);

-- -------------------------------------------------------------
-- Módulo de crédito
-- -------------------------------------------------------------
-- ACTIVO impide otorgar otro; CANCELADO: se pagaron todas las cuotas; ANULADO: la venta no se completó.
-- Referencia: la factura de TicketPremium (repetirla devuelve el mismo crédito).
CREATE TABLE Creditos (
    Codigo            INT            NOT NULL AUTO_INCREMENT,
    ClienteId         CHAR(36)       NOT NULL,
    Monto             DECIMAL(18,2)  NOT NULL,
    PlazoMeses        INT            NOT NULL,
    TasaAnual         DECIMAL(18,2)  NOT NULL,
    FechaAprobacion   DATETIME(6)    NOT NULL,
    Estado            VARCHAR(50)    NOT NULL,
    Referencia        VARCHAR(50)    NULL,
    CONSTRAINT PK_Creditos PRIMARY KEY (Codigo),
    CONSTRAINT CK_Creditos_Monto CHECK (Monto > 0),
    CONSTRAINT CK_Creditos_Plazo CHECK (PlazoMeses BETWEEN 3 AND 18),
    CONSTRAINT CK_Creditos_Estado CHECK (Estado IN ('ACTIVO', 'CANCELADO', 'ANULADO')),
    CONSTRAINT FK_Creditos_Clientes FOREIGN KEY (ClienteId) REFERENCES Clientes (Id)
) ENGINE = InnoDB;
CREATE UNIQUE INDEX UQ_Creditos_Referencia ON Creditos (Referencia);
CREATE INDEX IX_Creditos_Cliente_Estado ON Creditos (ClienteId, Estado);

-- FechaPago es el vencimiento. FechaCancelacion y CuentaPago se llenan al pagar la cuota.
CREATE TABLE Amortizaciones (
    Codigo            INT            NOT NULL AUTO_INCREMENT,
    CreditoCodigo     INT            NOT NULL,
    NumeroCuota       INT            NOT NULL,
    ValorCuota        DECIMAL(18,2)  NOT NULL,
    InteresPagado     DECIMAL(18,2)  NOT NULL,
    CapitalPagado     DECIMAL(18,2)  NOT NULL,
    Saldo             DECIMAL(18,2)  NOT NULL,
    FechaPago         DATETIME(6)    NOT NULL,
    FechaCancelacion  DATETIME(6)    NULL,
    CuentaPago        VARCHAR(50)    NULL,
    CONSTRAINT PK_Amortizaciones PRIMARY KEY (Codigo),
    CONSTRAINT UQ_Amortizaciones_Cuota UNIQUE (CreditoCodigo, NumeroCuota),
    CONSTRAINT CK_Amortizaciones_Pago CHECK ((FechaCancelacion IS NULL AND CuentaPago IS NULL)
        OR (FechaCancelacion IS NOT NULL AND CuentaPago IS NOT NULL)),
    CONSTRAINT FK_Amortizaciones_Creditos FOREIGN KEY (CreditoCodigo) REFERENCES Creditos (Codigo) ON DELETE CASCADE,
    CONSTRAINT FK_Amortizaciones_Cuentas FOREIGN KEY (CuentaPago) REFERENCES Cuentas (Numero)
) ENGINE = InnoDB;
