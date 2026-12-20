-- =============================================================
-- Federación de Fútbol (FifaDB) - pg2.1 TicketPremium FIFA 2026, RESTful Java
-- Script 01: estructura (SQL Server 2022 Express local o AWS RDS SQL Server)
-- Basado en originales/02_FifaDB_DDL.sql del enunciado. Cambios, los que usa WS_FIFA_JAVA_REST:
--   LocalidadesPartido.Capacidad  es la disponibilidad: cada venta la decrementa y cada anulación
--                                 la reintegra (CHECK >= 0, nunca queda negativa)
--   MovimientosDisponibilidad     nueva: registro de cada decremento (DEC) o reintegro (REI) por
--                                 referencia (número de factura), para que repetir una petición
--                                 no descuente dos veces (FIFA-004 / FIFA-005)
--   Asientos                      se conserva del enunciado; los asientos que se venden los
--                                 administra TicketPremium
-- BORRA la base si ya existe.
-- =============================================================
SET QUOTED_IDENTIFIER ON;  -- lo exigen los índices filtrados (sqlcmd lo trae en OFF)
SET ANSI_NULLS ON;
GO
USE [master];
GO
IF DB_ID(N'FifaDB') IS NOT NULL
BEGIN
    ALTER DATABASE [FifaDB] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE [FifaDB];
END
GO
CREATE DATABASE [FifaDB];
GO
USE [FifaDB];
GO

-- EstadioCodigo: el estadio lo administra TicketPremium (EST-001 ... EST-016)
CREATE TABLE [dbo].[PartidosFutbol] (
    [Codigo]           NVARCHAR(50)   NOT NULL,
    [EquipoLocal]      NVARCHAR(100)  NOT NULL,
    [EquipoVisitante]  NVARCHAR(100)  NOT NULL,
    [FechaHora]        DATETIME2      NOT NULL,
    [EstadioCodigo]    NVARCHAR(50)   NOT NULL,
    CONSTRAINT [PK_PartidosFutbol] PRIMARY KEY CLUSTERED ([Codigo])
);
GO
CREATE INDEX [IX_PartidosFutbol_FechaHora] ON [dbo].[PartidosFutbol] ([FechaHora]);
GO

CREATE TABLE [dbo].[LocalidadesPartido] (
    [Codigo]         NVARCHAR(50)   NOT NULL,
    [Descripcion]    NVARCHAR(100)  NOT NULL,
    [PartidoCodigo]  NVARCHAR(50)   NOT NULL,
    [Capacidad]      INT            NOT NULL,
    [PrecioBase]     DECIMAL(18,2)  NOT NULL,
    CONSTRAINT [PK_LocalidadesPartido] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [CK_LocalidadesPartido_Capacidad] CHECK ([Capacidad] >= 0),
    CONSTRAINT [CK_LocalidadesPartido_Precio] CHECK ([PrecioBase] > 0),
    CONSTRAINT [FK_LocalidadesPartido_PartidosFutbol_PartidoCodigo] FOREIGN KEY ([PartidoCodigo])
        REFERENCES [dbo].[PartidosFutbol] ([Codigo]) ON DELETE CASCADE
);
GO

CREATE TABLE [dbo].[Asientos] (
    [CodigoAsiento]           NVARCHAR(50)  NOT NULL,
    [Fila]                    NVARCHAR(10)  NOT NULL,
    [Numero]                  INT           NOT NULL,
    [Estado]                  NVARCHAR(20)  NOT NULL CONSTRAINT [DF_Asientos_Estado] DEFAULT N'LIBRE',
    [TimestampReserva]        DATETIME2     NULL,
    [LocalidadPartidoCodigo]  NVARCHAR(50)  NOT NULL,
    CONSTRAINT [PK_Asientos] PRIMARY KEY CLUSTERED ([CodigoAsiento]),
    CONSTRAINT [CK_Asientos_Estado] CHECK ([Estado] IN (N'LIBRE', N'RESERVADO', N'VENDIDO')),
    CONSTRAINT [FK_Asientos_LocalidadesPartido_LocalidadPartidoCodigo] FOREIGN KEY ([LocalidadPartidoCodigo])
        REFERENCES [dbo].[LocalidadesPartido] ([Codigo]) ON DELETE CASCADE
);
GO

-- Tipo: DEC decremento (venta) o REI reintegro (anulación); una sola fila por referencia, localidad y tipo
CREATE TABLE [dbo].[MovimientosDisponibilidad] (
    [Id]               INT IDENTITY(1,1) NOT NULL,
    [Referencia]       NVARCHAR(50)      NOT NULL,
    [LocalidadCodigo]  NVARCHAR(50)      NOT NULL,
    [Tipo]             NVARCHAR(3)       NOT NULL,
    [Cantidad]         INT               NOT NULL,
    [Fecha]            DATETIME2         NOT NULL,
    CONSTRAINT [PK_MovimientosDisponibilidad] PRIMARY KEY CLUSTERED ([Id]),
    CONSTRAINT [UQ_MovimientosDisponibilidad] UNIQUE ([Referencia], [LocalidadCodigo], [Tipo]),
    CONSTRAINT [CK_MovimientosDisponibilidad_Tipo] CHECK ([Tipo] IN (N'DEC', N'REI')),
    CONSTRAINT [CK_MovimientosDisponibilidad_Cantidad] CHECK ([Cantidad] > 0),
    CONSTRAINT [FK_MovimientosDisponibilidad_LocalidadesPartido] FOREIGN KEY ([LocalidadCodigo])
        REFERENCES [dbo].[LocalidadesPartido] ([Codigo]) ON DELETE CASCADE
);
GO

PRINT 'FifaDB creada: 4 tablas.';
GO
