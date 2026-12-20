-- =============================================================
-- Core Bancario - Grupo 03 (NRC 36884)
-- Script 03: cobros y pagos con código QR
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
--
-- TicketPremium S.A. es cliente del banco (cédula = RUC) y cobra en la cuenta 90000001. El QR lleva la
-- página del cliente web más un token aleatorio; el importe y el vencimiento se leen de CobrosQr.
-- =============================================================

USE banco_pg21;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_as_ci;
SET time_zone = '-05:00';

INSERT INTO Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado) VALUES
('1790011223001', 'TicketPremium', 'S.A.', '2020-01-15', 'OTRO', 'ACTIVO');
INSERT INTO Cuentas (Numero, ClienteId, Tipo, Saldo)
SELECT '90000001', Id, 'CORRIENTE', 0 FROM Clientes WHERE Cedula = '1790011223001';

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

-- Comprobación: 10 clientes y 11 cuentas
SELECT c.Cedula, CONCAT(c.Nombre, ' ', c.Apellido) AS Cliente, c.Estado, q.Numero, q.Tipo, q.Saldo
FROM Clientes c JOIN Cuentas q ON q.ClienteId = c.Id ORDER BY q.Numero;
