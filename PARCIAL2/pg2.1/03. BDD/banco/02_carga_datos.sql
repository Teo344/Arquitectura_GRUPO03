-- =============================================================
-- Core bancario - Script 02: datos de BancoDB
-- Los 5 clientes del enunciado (originales/03_BancoDB_DML.sql) más los de prueba de cada regla.
-- Los movimientos usan fechas relativas a hoy: las reglas de crédito se cumplen el día que se
-- carga el script (si se demuestra semanas después, volver a ejecutar 01 y 02).
--   1718765439 Maria Garcia   sujeto; monto máx (1500-300)*0.30*6 = 2160.00
--   1712345678 Juan Perez     sujeto; (2000-500)*0.30*6 = 2700.00
--   1712345679 Maria Gomez    sujeto; (1000-200)*0.30*6 = 1440.00
--   1712345682 Carlos Ruiz    sujeto; (800-600)*0.30*6  =  360.00
--   1712345683 Ana Clienta    sujeto; (400-300)*0.30*6  =  180.00 (una compra normal lo excede)
--   1709876542 Carlos Lopez   NO: tiene un crédito ACTIVO
--   1712345691 Pedro Usuario  NO: sin depósitos en el último mes
--   1712345680 Pedro Ramirez  NO: hombre menor de 25 años
--   1712345681 Ana Lopez      NO: cliente INACTIVO
--   1712345675 (admin de TicketPremium) no existe en el banco
-- Cuenta de TicketPremium S.A. que recibe los pagos QR: 90000001 (banco.cuenta-empresa).
-- =============================================================
SET QUOTED_IDENTIFIER ON;  -- lo exigen los índices filtrados (sqlcmd lo trae en OFF)
SET ANSI_NULLS ON;
GO
USE [BancoDB];
GO
SET NOCOUNT ON;

INSERT INTO [dbo].[Clientes] ([Cedula], [Nombre], [Apellido], [FechaNacimiento], [Genero], [Estado]) VALUES
(N'1712345678', N'Juan',   N'Perez',   '1981-03-15', N'MASCULINO', N'ACTIVO'),
(N'1712345679', N'Maria',  N'Gomez',   '1996-05-20', N'FEMENINO',  N'ACTIVO'),
(N'1712345680', N'Pedro',  N'Ramirez', '2004-01-10', N'MASCULINO', N'ACTIVO'),
(N'1712345681', N'Ana',    N'Lopez',   '1998-07-22', N'FEMENINO',  N'INACTIVO'),
(N'1712345682', N'Carlos', N'Ruiz',    '1991-08-05', N'MASCULINO', N'ACTIVO'),
(N'1718765439', N'Maria',  N'Garcia',  '1985-10-20', N'FEMENINO',  N'ACTIVO'),
(N'1709876542', N'Carlos', N'Lopez',   '1995-03-08', N'MASCULINO', N'ACTIVO'),
(N'1712345683', N'Ana',    N'Clienta', '1998-07-22', N'FEMENINO',  N'ACTIVO'),
(N'1712345691', N'Pedro',  N'Usuario', '1992-03-15', N'MASCULINO', N'ACTIVO'),
(N'1790012345001', N'TicketPremium', N'S.A.', '2010-01-01', N'EMPRESA', N'ACTIVO');

-- Una cuenta de ahorros por persona: 21000 + últimos 3 dígitos de la cédula; la empresa, corriente 90000001
INSERT INTO [dbo].[Cuentas] ([Numero], [ClienteId], [Tipo], [Saldo])
SELECT CASE WHEN [Genero] = N'EMPRESA' THEN N'90000001' ELSE N'21000' + RIGHT([Cedula], 3) END, [Id],
       CASE WHEN [Genero] = N'EMPRESA' THEN N'CORRIENTE' ELSE N'AHORROS' END,
       CASE [Cedula]
           WHEN N'1712345678' THEN 10000.00 WHEN N'1712345679' THEN 4000.00 WHEN N'1712345680' THEN 2500.00
           WHEN N'1712345681' THEN 500.00   WHEN N'1712345682' THEN 1200.00 WHEN N'1718765439' THEN 8000.00
           WHEN N'1709876542' THEN 3000.00  WHEN N'1712345683' THEN 1500.00 WHEN N'1712345691' THEN 2000.00
           ELSE 0.00 END
FROM [dbo].[Clientes];

-- Movimientos: (cédula, tipo, monto, hace cuántos días)
DECLARE @Mov TABLE ([Cedula] NVARCHAR(20), [Tipo] NVARCHAR(3), [Monto] DECIMAL(18,2), [Dias] INT);
INSERT INTO @Mov VALUES
(N'1718765439',N'DEP',1500,5), (N'1718765439',N'DEP',1500,35), (N'1718765439',N'DEP',1500,65),
(N'1718765439',N'RET',300,10), (N'1718765439',N'RET',300,40),  (N'1718765439',N'RET',300,70),
(N'1712345678',N'DEP',2000,3), (N'1712345678',N'DEP',2000,33), (N'1712345678',N'DEP',2000,63),
(N'1712345678',N'RET',500,8),  (N'1712345678',N'RET',500,38),  (N'1712345678',N'RET',500,68),
(N'1712345679',N'DEP',1000,7), (N'1712345679',N'DEP',1000,37), (N'1712345679',N'DEP',1000,67),
(N'1712345679',N'RET',200,12), (N'1712345679',N'RET',200,42),  (N'1712345679',N'RET',200,72),
(N'1712345682',N'DEP',800,2),  (N'1712345682',N'DEP',800,32),  (N'1712345682',N'DEP',800,62),
(N'1712345682',N'RET',600,6),  (N'1712345682',N'RET',600,36),  (N'1712345682',N'RET',600,66),
(N'1712345683',N'DEP',400,4),  (N'1712345683',N'DEP',400,34),  (N'1712345683',N'DEP',400,64),
(N'1712345683',N'RET',300,9),  (N'1712345683',N'RET',300,39),  (N'1712345683',N'RET',300,69),
(N'1709876542',N'DEP',1200,5), (N'1709876542',N'DEP',1200,35), (N'1709876542',N'DEP',1200,65),
(N'1709876542',N'RET',200,10), (N'1709876542',N'RET',200,40),  (N'1709876542',N'RET',200,70),
(N'1712345691',N'DEP',1000,45),(N'1712345691',N'DEP',1000,75), (N'1712345691',N'RET',100,50),
(N'1712345680',N'DEP',900,5),  (N'1712345680',N'DEP',900,35),  (N'1712345680',N'DEP',900,65),
(N'1712345680',N'RET',100,10), (N'1712345680',N'RET',100,40),  (N'1712345680',N'RET',100,70),
(N'1712345681',N'DEP',300,5),  (N'1712345681',N'RET',100,20);

INSERT INTO [dbo].[Movimientos] ([CuentaNumero], [Tipo], [Monto], [Fecha])
SELECT N'21000' + RIGHT(m.[Cedula], 3), m.[Tipo], m.[Monto],
       DATEADD(HOUR, 10, CAST(CAST(DATEADD(DAY, -m.[Dias], SYSDATETIME()) AS DATE) AS DATETIME2))
FROM @Mov m ORDER BY m.[Dias] DESC;

-- Crédito activo de Carlos Lopez: 600.00 a 6 meses al 16.5 %, aprobado hace 2 meses, con su tabla
DECLARE @inicio DATE = DATEADD(MONTH, -2, CAST(SYSDATETIME() AS DATE));
INSERT INTO [dbo].[Creditos] ([ClienteId], [Monto], [PlazoMeses], [TasaAnual], [FechaAprobacion], [Estado], [Referencia])
SELECT [Id], 600.00, 6, 16.50, DATEADD(HOUR, 11, CAST(@inicio AS DATETIME2)), N'ACTIVO', N'CARGA-INICIAL'
FROM [dbo].[Clientes] WHERE [Cedula] = N'1709876542';

DECLARE @credito INT = SCOPE_IDENTITY();
DECLARE @i FLOAT = 0.165 / 12;
DECLARE @cuota DECIMAL(18,2) = ROUND(600.00 * @i / (1 - POWER(1 + @i, -6)), 2);
DECLARE @n INT = 1, @saldo DECIMAL(18,2) = 600.00, @interes DECIMAL(18,2), @capital DECIMAL(18,2);
WHILE @n <= 6
BEGIN
    SET @interes = ROUND(@saldo * @i, 2);
    SET @capital = CASE WHEN @n = 6 THEN @saldo ELSE @cuota - @interes END;
    SET @saldo = @saldo - @capital;
    INSERT INTO [dbo].[Amortizaciones] ([CreditoCodigo], [NumeroCuota], [ValorCuota], [FechaPago],
                                        [InteresPagado], [CapitalPagado], [Saldo])
    VALUES (@credito, @n, @interes + @capital, DATEADD(MONTH, @n, CAST(@inicio AS DATETIME2)), @interes, @capital, @saldo);
    SET @n = @n + 1;
END

PRINT 'BancoDB cargada.';
GO
