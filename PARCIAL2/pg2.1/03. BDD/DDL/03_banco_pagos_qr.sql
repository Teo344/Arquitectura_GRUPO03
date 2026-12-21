-- =============================================================
-- Core Bancario - Grupo 03 (NRC 36884)
-- DDL 03: tablas de cobros y pagos con código QR
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
--
-- El QR lleva la página del cliente web más un token aleatorio; el importe y el vencimiento
-- se leen de CobrosQr. La cuenta de TicketPremium S.A. se carga en DML 03.
-- =============================================================

USE banco_pg21;

-- Referencia: la factura que se cobra; una factura tiene un solo cobro
CREATE TABLE CobrosQr (
    Token             VARCHAR(64)    NOT NULL,
    CuentaDestino     VARCHAR(50)    NOT NULL,
    Importe           DECIMAL(18,2)  NOT NULL,
    Concepto          VARCHAR(200)   NOT NULL,
    Referencia        VARCHAR(50)    NOT NULL,
    Estado            VARCHAR(20)    NOT NULL,
    FechaCreacion     DATETIME(6)    NOT NULL,
    FechaVencimiento  DATETIME(6)    NOT NULL,
    FechaPago         DATETIME(6)    NULL,
    CONSTRAINT PK_CobrosQr PRIMARY KEY (Token),
    CONSTRAINT UQ_CobrosQr_Referencia UNIQUE (Referencia),
    CONSTRAINT CK_CobrosQr_Importe CHECK (Importe > 0),
    CONSTRAINT CK_CobrosQr_Estado CHECK (Estado IN ('PENDIENTE', 'PAGADO', 'ANULADO')),
    CONSTRAINT FK_CobrosQr_Cuentas FOREIGN KEY (CuentaDestino) REFERENCES Cuentas (Numero)
) ENGINE = InnoDB;

-- Un cobro se paga una sola vez (UQ_PagosQr_Token) y un reintento con la misma clave no cobra de nuevo
CREATE TABLE PagosQr (
    Codigo            INT            NOT NULL AUTO_INCREMENT,
    Token             VARCHAR(64)    NOT NULL,
    CuentaOrigen      VARCHAR(50)    NOT NULL,
    ClaveIdempotencia VARCHAR(64)    NOT NULL,
    Importe           DECIMAL(18,2)  NOT NULL,
    Fecha             DATETIME(6)    NOT NULL,
    MovimientoDebito  INT            NOT NULL,
    MovimientoCredito INT            NOT NULL,
    CONSTRAINT PK_PagosQr PRIMARY KEY (Codigo),
    CONSTRAINT UQ_PagosQr_Token UNIQUE (Token),
    CONSTRAINT UQ_PagosQr_Clave UNIQUE (ClaveIdempotencia),
    CONSTRAINT FK_PagosQr_CobrosQr FOREIGN KEY (Token) REFERENCES CobrosQr (Token),
    CONSTRAINT FK_PagosQr_Cuentas FOREIGN KEY (CuentaOrigen) REFERENCES Cuentas (Numero),
    CONSTRAINT FK_PagosQr_Debito FOREIGN KEY (MovimientoDebito) REFERENCES Movimientos (Codigo),
    CONSTRAINT FK_PagosQr_Credito FOREIGN KEY (MovimientoCredito) REFERENCES Movimientos (Codigo)
) ENGINE = InnoDB;
