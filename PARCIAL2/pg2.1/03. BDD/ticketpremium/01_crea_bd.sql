-- =============================================================
-- TicketPremium (comercializadora de localidades) - Grupo 03 (NRC 36884)
-- Script 01: creación de ticketpremium_pg21
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
-- Borra y vuelve a crear la base.
-- =============================================================

DROP DATABASE IF EXISTS ticketpremium_pg21;

CREATE DATABASE ticketpremium_pg21
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_as_ci;

USE ticketpremium_pg21;

CREATE TABLE Paises (
    Codigo        VARCHAR(10)    NOT NULL,
    Nombre        VARCHAR(100)   NOT NULL,
    Continente    VARCHAR(50)    NULL,
    CONSTRAINT PK_Paises PRIMARY KEY (Codigo)
) ENGINE = InnoDB;

CREATE TABLE Estadios (
    Codigo            VARCHAR(10)    NOT NULL,
    Nombre            VARCHAR(100)   NOT NULL,
    Ciudad            VARCHAR(100)   NULL,
    CapacidadTotal    INT            NOT NULL,
    PaisCodigo        VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Estadios PRIMARY KEY (Codigo),
    CONSTRAINT FK_Estadios_Paises FOREIGN KEY (PaisCodigo) REFERENCES Paises (Codigo)
) ENGINE = InnoDB;

CREATE TABLE Localidades (
    Codigo            VARCHAR(10)    NOT NULL,
    Descripcion       VARCHAR(100)   NULL,
    Capacidad         INT            NOT NULL,
    PrecioBase        DECIMAL(18,2)  NOT NULL,
    EstadioCodigo     VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Localidades PRIMARY KEY (Codigo),
    CONSTRAINT FK_Localidades_Estadios FOREIGN KEY (EstadioCodigo) REFERENCES Estadios (Codigo)
) ENGINE = InnoDB;
CREATE INDEX IX_Localidades_Estadio ON Localidades (EstadioCodigo);

CREATE TABLE Partidos (
    Codigo            VARCHAR(10)    NOT NULL,
    EquipoLocal       VARCHAR(100)   NOT NULL,
    EquipoVisitante   VARCHAR(100)   NOT NULL,
    FechaHora         DATETIME       NOT NULL,
    EstadioCodigo     VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Partidos PRIMARY KEY (Codigo),
    CONSTRAINT FK_Partidos_Estadios FOREIGN KEY (EstadioCodigo) REFERENCES Estadios (Codigo)
) ENGINE = InnoDB;

-- Estado INACTIVO: no puede iniciar sesión, pero conserva sus compras
CREATE TABLE Clientes (
    Cedula            VARCHAR(20)    NOT NULL,
    Nombre            VARCHAR(100)   NOT NULL,
    Apellido          VARCHAR(100)   NOT NULL,
    FechaNacimiento   DATETIME       NOT NULL,
    Genero            VARCHAR(20)    NULL,
    Telefono          VARCHAR(20)    NULL,
    Email             VARCHAR(200)   NULL,
    PasswordHash      VARCHAR(256)   NOT NULL,
    Rol               VARCHAR(20)    NOT NULL DEFAULT 'CLIENTE',
    Estado            VARCHAR(10)    NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT PK_Clientes PRIMARY KEY (Cedula),
    CONSTRAINT CK_Clientes_Rol CHECK (Rol IN ('ADMIN', 'CLIENTE')),
    CONSTRAINT CK_Clientes_Estado CHECK (Estado IN ('ACTIVO', 'INACTIVO'))
) ENGINE = InnoDB;
CREATE UNIQUE INDEX UQ_Clientes_Email ON Clientes (Email);

-- ReservadoPor: la cédula del carrito o la factura que todavía no termina de pagarse
CREATE TABLE Asientos (
    Codigo            VARCHAR(20)    NOT NULL,
    Fila              VARCHAR(5)     NULL,
    Numero            INT            NOT NULL,
    Estado            VARCHAR(20)    NULL DEFAULT 'LIBRE',
    TimestampReserva  DATETIME(6)    NULL,
    ReservadoPor      VARCHAR(30)    NULL,
    LocalidadCodigo   VARCHAR(10)    NOT NULL,
    PartidoCodigo     VARCHAR(10)    NOT NULL,
    CONSTRAINT PK_Asientos PRIMARY KEY (Codigo),
    CONSTRAINT CK_Asientos_Estado CHECK (Estado IN ('LIBRE', 'RESERVADO', 'VENDIDO')),
    CONSTRAINT FK_Asientos_Localidades FOREIGN KEY (LocalidadCodigo) REFERENCES Localidades (Codigo),
    CONSTRAINT FK_Asientos_Partidos FOREIGN KEY (PartidoCodigo) REFERENCES Partidos (Codigo)
) ENGINE = InnoDB;
CREATE INDEX IX_Asientos_Partido ON Asientos (PartidoCodigo, LocalidadCodigo);
CREATE INDEX IX_Asientos_Localidad ON Asientos (LocalidadCodigo);
CREATE INDEX IX_Asientos_Estado ON Asientos (Estado, ReservadoPor);

-- VendedorCedula: el administrador que la emitió a nombre del cliente
CREATE TABLE Facturas (
    Numero            VARCHAR(30)    NOT NULL,
    Fecha             DATETIME(6)    NOT NULL,
    Subtotal          DECIMAL(18,2)  NOT NULL,
    Descuento         DECIMAL(18,2)  NOT NULL,
    Iva               DECIMAL(18,2)  NOT NULL,
    Total             DECIMAL(18,2)  NOT NULL,
    MetodoPago        VARCHAR(30)    NULL,
    ClienteCedula     VARCHAR(20)    NOT NULL,
    Estado            VARCHAR(20)    NOT NULL DEFAULT 'PAGADA',
    CreditoCodigo     INT            NULL,
    PlazoMeses        INT            NULL,
    VendedorCedula    VARCHAR(20)    NULL,
    CONSTRAINT PK_Facturas PRIMARY KEY (Numero),
    CONSTRAINT CK_Facturas_MetodoPago CHECK (MetodoPago IN ('EFECTIVO', 'CREDITO', 'QR')),
    CONSTRAINT CK_Facturas_Estado CHECK (Estado IN ('PAGADA', 'PENDIENTE_QR', 'ANULADA')),
    CONSTRAINT FK_Facturas_Clientes FOREIGN KEY (ClienteCedula) REFERENCES Clientes (Cedula)
) ENGINE = InnoDB;
CREATE INDEX IX_Facturas_Cliente ON Facturas (ClienteCedula, Fecha);

CREATE TABLE DetallesFactura (
    Id                INT            NOT NULL AUTO_INCREMENT,
    FacturaNumero     VARCHAR(30)    NOT NULL,
    AsientoCodigo     VARCHAR(20)    NOT NULL,
    PrecioUnitario    DECIMAL(18,2)  NOT NULL,
    OcupanteNombre    VARCHAR(200)   NULL,
    OcupanteCedula    VARCHAR(20)    NULL,
    CONSTRAINT PK_DetallesFactura PRIMARY KEY (Id),
    CONSTRAINT FK_DetallesFactura_Facturas FOREIGN KEY (FacturaNumero) REFERENCES Facturas (Numero),
    CONSTRAINT FK_DetallesFactura_Asientos FOREIGN KEY (AsientoCodigo) REFERENCES Asientos (Codigo)
) ENGINE = InnoDB;
CREATE INDEX IX_DetallesFactura_Factura ON DetallesFactura (FacturaNumero);
CREATE INDEX IX_DetallesFactura_Asiento ON DetallesFactura (AsientoCodigo);
CREATE INDEX IX_DetallesFactura_Ocupante ON DetallesFactura (OcupanteCedula);

-- Una fila por ocupante: la compra la bloquea hasta terminar, así dos compras a la vez no sientan a la
-- misma persona en dos partidos a la misma hora
CREATE TABLE BloqueosOcupante (
    Cedula            VARCHAR(20)    NOT NULL,
    CONSTRAINT PK_BloqueosOcupante PRIMARY KEY (Cedula)
) ENGINE = InnoDB;

-- Compras que todavía no terminan: boletos por localidad de la Federación. Se guarda antes de llamar a la
-- Federación y al Banco y se borra con la factura; si queda, la compra se interrumpió y hay que deshacerla
CREATE TABLE ComprasEnCurso (
    Numero            VARCHAR(30)    NOT NULL,
    LocalidadFifa     VARCHAR(50)    NOT NULL,
    Cantidad          INT            NOT NULL,
    Fecha             DATETIME(6)    NOT NULL,
    CONSTRAINT PK_ComprasEnCurso PRIMARY KEY (Numero, LocalidadFifa)
) ENGINE = InnoDB;
