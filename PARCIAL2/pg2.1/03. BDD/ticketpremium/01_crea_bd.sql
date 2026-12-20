-- =============================================================
-- TicketPremium (TicketPremiumDB) - pg2.1 TicketPremium FIFA 2026, RESTful Java
-- Script 01: estructura (SQL Server 2022 Express local o AWS RDS SQL Server)
-- Basado en originales/01_TicketPremiumDB_DDL.sql del enunciado. Cambios, los que usa
-- WS_TICKETPREMIUM_JAVA_REST:
--   Estadios         + Latitud y Longitud (mapa de estadios y ruta con OSRM)
--   PuntosPartida    nueva: punto de partida sugerido para la ruta a cada estadio (aeropuerto)
--   Clientes         Rol ADMIN o CLIENTE; PasswordHash con BCrypt; Email único
--   Asientos         + ReservadoPor: cédula de quien lo tiene en el carrito, o número de factura
--                    (FAC-...) mientras espera la confirmación del pago QR
--   Facturas         + Estado (PAGADA, PENDIENTE_QR, ANULADA), CreditoCodigo y PlazoMeses (crédito del
--                    Core), TokenQr y VenceQr (cobro QR del Core) y VendedorCedula (quien vendió)
--   DetallesFactura  + OcupanteNombre y OcupanteCedula (quién se sienta en el asiento, FAC-003/FAC-007)
-- Las FK conservan el ON DELETE del enunciado; el servidor no deja borrar un registro del que
-- dependen otros (REC-003).
-- BORRA la base si ya existe.
-- =============================================================
SET QUOTED_IDENTIFIER ON;  -- lo exigen los índices filtrados (sqlcmd lo trae en OFF)
SET ANSI_NULLS ON;
GO
USE [master];
GO
IF DB_ID(N'TicketPremiumDB') IS NOT NULL
BEGIN
    ALTER DATABASE [TicketPremiumDB] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE [TicketPremiumDB];
END
GO
CREATE DATABASE [TicketPremiumDB];
GO
USE [TicketPremiumDB];
GO

CREATE TABLE [dbo].[Paises] (
    [Codigo]      NVARCHAR(10)   NOT NULL,
    [Nombre]      NVARCHAR(100)  NOT NULL,
    [Continente]  NVARCHAR(50)   NULL,
    CONSTRAINT [PK_Paises] PRIMARY KEY CLUSTERED ([Codigo])
);
GO

CREATE TABLE [dbo].[Estadios] (
    [Codigo]          NVARCHAR(10)   NOT NULL,
    [Nombre]          NVARCHAR(100)  NOT NULL,
    [Ciudad]          NVARCHAR(100)  NULL,
    [CapacidadTotal]  INT            NOT NULL,
    [PaisCodigo]      NVARCHAR(10)   NOT NULL,
    [Latitud]         DECIMAL(9,6)   NULL,
    [Longitud]        DECIMAL(9,6)   NULL,
    CONSTRAINT [PK_Estadios] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [CK_Estadios_Capacidad] CHECK ([CapacidadTotal] > 0),
    CONSTRAINT [CK_Estadios_Coordenadas] CHECK ([Latitud] BETWEEN -90 AND 90 AND [Longitud] BETWEEN -180 AND 180),
    CONSTRAINT [FK_Estadios_Paises_PaisCodigo] FOREIGN KEY ([PaisCodigo])
        REFERENCES [dbo].[Paises] ([Codigo]) ON DELETE CASCADE
);
GO

CREATE TABLE [dbo].[PuntosPartida] (
    [Codigo]         NVARCHAR(10)   NOT NULL,
    [EstadioCodigo]  NVARCHAR(10)   NOT NULL,
    [Nombre]         NVARCHAR(150)  NOT NULL,
    [Latitud]        DECIMAL(9,6)   NOT NULL,
    [Longitud]       DECIMAL(9,6)   NOT NULL,
    CONSTRAINT [PK_PuntosPartida] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [CK_PuntosPartida_Coordenadas] CHECK ([Latitud] BETWEEN -90 AND 90 AND [Longitud] BETWEEN -180 AND 180),
    CONSTRAINT [FK_PuntosPartida_Estadios_EstadioCodigo] FOREIGN KEY ([EstadioCodigo])
        REFERENCES [dbo].[Estadios] ([Codigo]) ON DELETE CASCADE
);
GO

CREATE TABLE [dbo].[Localidades] (
    [Codigo]         NVARCHAR(10)   NOT NULL,
    [Descripcion]    NVARCHAR(100)  NULL,
    [Capacidad]      INT            NOT NULL,
    [PrecioBase]     DECIMAL(18,2)  NOT NULL,
    [EstadioCodigo]  NVARCHAR(10)   NOT NULL,
    CONSTRAINT [PK_Localidades] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [CK_Localidades_Precio] CHECK ([PrecioBase] > 0),
    CONSTRAINT [FK_Localidades_Estadios_EstadioCodigo] FOREIGN KEY ([EstadioCodigo])
        REFERENCES [dbo].[Estadios] ([Codigo]) ON DELETE CASCADE
);
GO

CREATE TABLE [dbo].[Partidos] (
    [Codigo]           NVARCHAR(10)   NOT NULL,
    [EquipoLocal]      NVARCHAR(100)  NOT NULL,
    [EquipoVisitante]  NVARCHAR(100)  NOT NULL,
    [FechaHora]        DATETIME2      NOT NULL,
    [EstadioCodigo]    NVARCHAR(10)   NOT NULL,
    CONSTRAINT [PK_Partidos] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [FK_Partidos_Estadios_EstadioCodigo] FOREIGN KEY ([EstadioCodigo])
        REFERENCES [dbo].[Estadios] ([Codigo]) ON DELETE CASCADE
);
GO

CREATE TABLE [dbo].[Clientes] (
    [Cedula]           NVARCHAR(20)   NOT NULL,
    [Nombre]           NVARCHAR(100)  NOT NULL,
    [Apellido]         NVARCHAR(100)  NOT NULL,
    [FechaNacimiento]  DATETIME2      NOT NULL,
    [Genero]           NVARCHAR(20)   NULL,
    [Telefono]         NVARCHAR(20)   NULL,
    [Email]            NVARCHAR(200)  NULL,
    [PasswordHash]     NVARCHAR(256)  NOT NULL CONSTRAINT [DF_Clientes_PasswordHash] DEFAULT N'',
    [Rol]              NVARCHAR(20)   NOT NULL CONSTRAINT [DF_Clientes_Rol] DEFAULT N'CLIENTE',
    CONSTRAINT [PK_Clientes] PRIMARY KEY CLUSTERED ([Cedula]),
    CONSTRAINT [CK_Clientes_Rol] CHECK ([Rol] IN (N'ADMIN', N'CLIENTE'))
);
GO
CREATE UNIQUE INDEX [UQ_Clientes_Email] ON [dbo].[Clientes] ([Email]) WHERE [Email] IS NOT NULL;
GO

-- Código igual al de FifaDB (AS-L-PAR-045-2-A6): así se cruzan los dos sistemas
CREATE TABLE [dbo].[Asientos] (
    [Codigo]            NVARCHAR(20)  NOT NULL,
    [Fila]              NVARCHAR(5)   NULL,
    [Numero]            INT           NOT NULL,
    [Estado]            NVARCHAR(20)  NULL CONSTRAINT [DF_Asientos_Estado] DEFAULT N'LIBRE',
    [TimestampReserva]  DATETIME2     NULL,
    [ReservadoPor]      NVARCHAR(30)  NULL,
    [LocalidadCodigo]   NVARCHAR(10)  NOT NULL,
    [PartidoCodigo]     NVARCHAR(10)  NOT NULL,
    CONSTRAINT [PK_Asientos] PRIMARY KEY CLUSTERED ([Codigo]),
    CONSTRAINT [CK_Asientos_Estado] CHECK ([Estado] IN (N'LIBRE', N'RESERVADO', N'VENDIDO')),
    CONSTRAINT [FK_Asientos_Localidades_LocalidadCodigo] FOREIGN KEY ([LocalidadCodigo])
        REFERENCES [dbo].[Localidades] ([Codigo]) ON DELETE CASCADE,
    CONSTRAINT [FK_Asientos_Partidos_PartidoCodigo] FOREIGN KEY ([PartidoCodigo])
        REFERENCES [dbo].[Partidos] ([Codigo]) ON DELETE NO ACTION
);
GO
CREATE INDEX [IX_Asientos_Partido_Estado] ON [dbo].[Asientos] ([PartidoCodigo], [Estado]);
CREATE INDEX [IX_Asientos_ReservadoPor] ON [dbo].[Asientos] ([ReservadoPor]) WHERE [ReservadoPor] IS NOT NULL;
GO

CREATE TABLE [dbo].[Facturas] (
    [Numero]          NVARCHAR(30)   NOT NULL,
    [Fecha]           DATETIME2      NOT NULL,
    [Subtotal]        DECIMAL(18,2)  NOT NULL,
    [Descuento]       DECIMAL(18,2)  NOT NULL,
    [Iva]             DECIMAL(18,2)  NOT NULL,
    [Total]           DECIMAL(18,2)  NOT NULL,
    [MetodoPago]      NVARCHAR(30)   NULL,
    [ClienteCedula]   NVARCHAR(20)   NOT NULL,
    [Estado]          NVARCHAR(20)   NOT NULL CONSTRAINT [DF_Facturas_Estado] DEFAULT N'PAGADA',
    [CreditoCodigo]   INT            NULL,
    [PlazoMeses]      INT            NULL,
    [TokenQr]         NVARCHAR(64)   NULL,
    [VenceQr]         DATETIME2      NULL,
    [VendedorCedula]  NVARCHAR(20)   NULL,
    CONSTRAINT [PK_Facturas] PRIMARY KEY CLUSTERED ([Numero]),
    CONSTRAINT [CK_Facturas_MetodoPago] CHECK ([MetodoPago] IN (N'EFECTIVO', N'CREDITO', N'QR')),
    CONSTRAINT [CK_Facturas_Estado] CHECK ([Estado] IN (N'PAGADA', N'PENDIENTE_QR', N'ANULADA')),
    CONSTRAINT [CK_Facturas_Plazo] CHECK ([PlazoMeses] IS NULL OR [PlazoMeses] BETWEEN 3 AND 18),
    CONSTRAINT [FK_Facturas_Clientes_ClienteCedula] FOREIGN KEY ([ClienteCedula])
        REFERENCES [dbo].[Clientes] ([Cedula]) ON DELETE CASCADE,
    -- NO ACTION: SQL Server no admite dos caminos de cascada desde Clientes
    CONSTRAINT [FK_Facturas_Clientes_VendedorCedula] FOREIGN KEY ([VendedorCedula])
        REFERENCES [dbo].[Clientes] ([Cedula]) ON DELETE NO ACTION
);
GO
CREATE UNIQUE INDEX [UQ_Facturas_TokenQr] ON [dbo].[Facturas] ([TokenQr]) WHERE [TokenQr] IS NOT NULL;
CREATE INDEX [IX_Facturas_Cliente_Fecha] ON [dbo].[Facturas] ([ClienteCedula], [Fecha]);
GO

CREATE TABLE [dbo].[DetallesFactura] (
    [Id]              INT IDENTITY(1,1) NOT NULL,
    [FacturaNumero]   NVARCHAR(30)   NOT NULL,
    [AsientoCodigo]   NVARCHAR(20)   NOT NULL,
    [PrecioUnitario]  DECIMAL(18,2)  NOT NULL,
    [OcupanteNombre]  NVARCHAR(200)  NULL,
    [OcupanteCedula]  NVARCHAR(20)   NULL,
    CONSTRAINT [PK_DetallesFactura] PRIMARY KEY CLUSTERED ([Id]),
    CONSTRAINT [FK_DetallesFactura_Facturas_FacturaNumero] FOREIGN KEY ([FacturaNumero])
        REFERENCES [dbo].[Facturas] ([Numero]) ON DELETE CASCADE,
    CONSTRAINT [FK_DetallesFactura_Asientos_AsientoCodigo] FOREIGN KEY ([AsientoCodigo])
        REFERENCES [dbo].[Asientos] ([Codigo]) ON DELETE CASCADE
);
GO
CREATE INDEX [IX_DetallesFactura_Asiento] ON [dbo].[DetallesFactura] ([AsientoCodigo]);
CREATE INDEX [IX_DetallesFactura_OcupanteCedula] ON [dbo].[DetallesFactura] ([OcupanteCedula]);
GO

PRINT 'TicketPremiumDB creada: 9 tablas.';
GO
