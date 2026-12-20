-- =============================================================
-- Core bancario (BancoDB) - pg2.1 TicketPremium FIFA 2026, RESTful Java
-- Script 01: estructura (SQL Server 2022 Express local o AWS RDS SQL Server)
-- Basado en originales/03_BancoDB_DDL.sql del enunciado. Cambios, los que usa WS_BANCO_JAVA_REST:
--   Creditos        + Referencia (idempotencia de la venta a crédito, CRE-005)
--   Amortizaciones  + InteresPagado, CapitalPagado y Saldo (tabla de amortización completa)
--   CobrosQr        nueva: cobro con código QR que genera TicketPremium por cada factura QR
--   PagosQr         nueva: pago de un cobro QR (débito PQR y crédito CQR en Movimientos)
--   CHECK de estados, tipos e importes; ON DELETE NO ACTION donde un borrado en cascada
--   destruiría movimientos o pagos.
-- BORRA la base si ya existe.
-- =============================================================
SET QUOTED_IDENTIFIER ON;  -- lo exigen los índices filtrados (sqlcmd lo trae en OFF)
SET ANSI_NULLS ON;
GO
USE [master];
GO
IF DB_ID(N'BancoDB') IS NOT NULL
BEGIN
    ALTER DATABASE [BancoDB] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE [BancoDB];
END
GO
CREATE DATABASE [BancoDB];
GO
USE [BancoDB];
GO

CREATE TABLE [dbo].[Clientes] (
    [Id]               UNIQUEIDENTIFIER NOT NULL CONSTRAINT [DF_Clientes_Id] DEFAULT NEWID(),
    [Cedula]           NVARCHAR(50)     NOT NULL,
    [Nombre]           NVARCHAR(200)    NOT NULL,
    [Apellido]         NVARCHAR(200)    NOT NULL,
    [FechaNacimiento]  DATETIME2        NOT NULL,
    [Genero]           NVARCHAR(50)     NOT NULL,
    [Estado]           NVARCHAR(50)     NOT NULL,
    CONSTRAINT [PK_Clientes] PRIMARY KEY CLUSTERED ([Id]),
    CONSTRAINT [UQ_Clientes_Cedula] UNIQUE ([Cedula]),
    CONSTRAINT [CK_Clientes_Genero] CHECK ([Genero] IN (N'MASCULINO', N'FEMENINO', N'EMPRESA')),
    CONSTRAINT [CK_Clientes_Estado] CHECK ([Estado] IN (N'ACTIVO', N'INACTIVO'))
);
GO

CREATE TABLE [dbo].[Cuentas] (
    [Numero]     NVARCHAR(50)     NOT NULL,
    [ClienteId]  UNIQUEIDENTIFIER NOT NULL,
    [Tipo]       NVARCHAR(50)     NOT NULL,
    [Saldo]      DECIMAL(18,2)    NOT NULL,
    CONSTRAINT [PK_Cuentas] PRIMARY KEY CLUSTERED ([Numero]),
    CONSTRAINT [CK_Cuentas_Tipo] CHECK ([Tipo] IN (N'AHORROS', N'CORRIENTE')),
    CONSTRAINT [CK_Cuentas_Saldo] CHECK ([Saldo] >= 0),
    CONSTRAINT [FK_Cuentas_Clientes_ClienteId] FOREIGN KEY ([ClienteId])
        REFERENCES [dbo].[Clientes] ([Id]) ON DELETE CASCADE
);
GO

-- Tipo: DEP depósito, RET retiro, PQR pago con QR (débito), CQR cobro QR recibido (crédito)
CREATE TABLE [dbo].[Movimientos] (
    [Codigo]        INT IDENTITY(1,1) NOT NULL,
    [CuentaNumero]  NVARCHAR(50)      NOT NULL,
    [Tipo]          NVARCHAR(50)      NOT NULL,
    [Monto]         DECIMAL(18,2)     NOT NULL,
    [Fecha]         DATETIME2         NOT NULL,
    CONSTRAINT [PK_Movimientos] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [CK_Movimientos_Tipo] CHECK ([Tipo] IN (N'DEP', N'RET', N'PQR', N'CQR')),
    CONSTRAINT [CK_Movimientos_Monto] CHECK ([Monto] > 0),
    CONSTRAINT [FK_Movimientos_Cuentas_CuentaNumero] FOREIGN KEY ([CuentaNumero])
        REFERENCES [dbo].[Cuentas] ([Numero]) ON DELETE CASCADE
);
GO
CREATE INDEX [IX_Movimientos_Cuenta_Tipo_Fecha] ON [dbo].[Movimientos] ([CuentaNumero], [Tipo], [Fecha]);
GO

CREATE TABLE [dbo].[Creditos] (
    [Codigo]           INT IDENTITY(1,1) NOT NULL,
    [ClienteId]        UNIQUEIDENTIFIER  NOT NULL,
    [Monto]            DECIMAL(18,2)     NOT NULL,
    [PlazoMeses]       INT               NOT NULL,
    [TasaAnual]        DECIMAL(18,2)     NOT NULL,
    [FechaAprobacion]  DATETIME2         NOT NULL,
    [Estado]           NVARCHAR(50)      NOT NULL,
    [Referencia]       NVARCHAR(50)      NULL,
    CONSTRAINT [PK_Creditos] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [CK_Creditos_Monto] CHECK ([Monto] > 0),
    CONSTRAINT [CK_Creditos_Plazo] CHECK ([PlazoMeses] BETWEEN 3 AND 18),
    CONSTRAINT [CK_Creditos_Estado] CHECK ([Estado] IN (N'ACTIVO', N'ANULADO', N'CANCELADO')),
    CONSTRAINT [FK_Creditos_Clientes_ClienteId] FOREIGN KEY ([ClienteId])
        REFERENCES [dbo].[Clientes] ([Id]) ON DELETE CASCADE
);
GO
-- Una referencia (número de factura de TicketPremium) no puede generar dos créditos
CREATE UNIQUE INDEX [UQ_Creditos_Referencia] ON [dbo].[Creditos] ([Referencia]) WHERE [Referencia] IS NOT NULL;
GO

CREATE TABLE [dbo].[Amortizaciones] (
    [Codigo]         INT IDENTITY(1,1) NOT NULL,
    [CreditoCodigo]  INT               NOT NULL,
    [NumeroCuota]    INT               NOT NULL,
    [ValorCuota]     DECIMAL(18,2)     NOT NULL,
    [FechaPago]      DATETIME2         NOT NULL,
    [InteresPagado]  DECIMAL(18,2)     NOT NULL,
    [CapitalPagado]  DECIMAL(18,2)     NOT NULL,
    [Saldo]          DECIMAL(18,2)     NOT NULL,
    CONSTRAINT [PK_Amortizaciones] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [UQ_Amortizaciones_Cuota] UNIQUE ([CreditoCodigo], [NumeroCuota]),
    CONSTRAINT [FK_Amortizaciones_Creditos_CreditoCodigo] FOREIGN KEY ([CreditoCodigo])
        REFERENCES [dbo].[Creditos] ([Codigo]) ON DELETE CASCADE
);
GO

-- Estado: PENDIENTE, PAGADO o ANULADO; vence a los minutos que pide quien cobra (máximo 60)
CREATE TABLE [dbo].[CobrosQr] (
    [Token]             NVARCHAR(64)   NOT NULL,
    [CuentaDestino]     NVARCHAR(50)   NOT NULL,
    [Importe]           DECIMAL(18,2)  NOT NULL,
    [Concepto]          NVARCHAR(200)  NOT NULL,
    [Referencia]        NVARCHAR(50)   NOT NULL,
    [Estado]            NVARCHAR(20)   NOT NULL,
    [FechaCreacion]     DATETIME2      NOT NULL,
    [FechaVencimiento]  DATETIME2      NOT NULL,
    [FechaPago]         DATETIME2      NULL,
    CONSTRAINT [PK_CobrosQr] PRIMARY KEY CLUSTERED ([Token]),
    CONSTRAINT [UQ_CobrosQr_Referencia] UNIQUE ([Referencia]),
    CONSTRAINT [CK_CobrosQr_Importe] CHECK ([Importe] > 0),
    CONSTRAINT [CK_CobrosQr_Estado] CHECK ([Estado] IN (N'PENDIENTE', N'PAGADO', N'ANULADO')),
    CONSTRAINT [FK_CobrosQr_Cuentas_CuentaDestino] FOREIGN KEY ([CuentaDestino])
        REFERENCES [dbo].[Cuentas] ([Numero]) ON DELETE NO ACTION
);
GO

-- Un pago por cobro; la clave de idempotencia evita cobrar dos veces el mismo intento
CREATE TABLE [dbo].[PagosQr] (
    [Token]              NVARCHAR(64)   NOT NULL,
    [CuentaOrigen]       NVARCHAR(50)   NOT NULL,
    [ClaveIdempotencia]  NVARCHAR(64)   NOT NULL,
    [Importe]            DECIMAL(18,2)  NOT NULL,
    [Fecha]              DATETIME2      NOT NULL,
    [MovimientoDebito]   INT            NOT NULL,
    [MovimientoCredito]  INT            NOT NULL,
    CONSTRAINT [PK_PagosQr] PRIMARY KEY CLUSTERED ([Token]),
    CONSTRAINT [UQ_PagosQr_ClaveIdempotencia] UNIQUE ([ClaveIdempotencia]),
    CONSTRAINT [FK_PagosQr_CobrosQr_Token] FOREIGN KEY ([Token])
        REFERENCES [dbo].[CobrosQr] ([Token]) ON DELETE CASCADE,
    CONSTRAINT [FK_PagosQr_Cuentas_CuentaOrigen] FOREIGN KEY ([CuentaOrigen])
        REFERENCES [dbo].[Cuentas] ([Numero]) ON DELETE NO ACTION,
    CONSTRAINT [FK_PagosQr_Movimientos_Debito] FOREIGN KEY ([MovimientoDebito])
        REFERENCES [dbo].[Movimientos] ([Codigo]) ON DELETE NO ACTION,
    CONSTRAINT [FK_PagosQr_Movimientos_Credito] FOREIGN KEY ([MovimientoCredito])
        REFERENCES [dbo].[Movimientos] ([Codigo]) ON DELETE NO ACTION
);
GO

PRINT 'BancoDB creada: 7 tablas.';
GO
