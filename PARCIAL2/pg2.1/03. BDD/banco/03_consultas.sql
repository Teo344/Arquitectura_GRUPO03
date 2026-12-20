-- Core bancario - Script 03: comprobaciones de BancoDB (solo SELECT)
USE [BancoDB];
GO
-- 1. Filas por tabla
SELECT N'Clientes' AS Tabla, COUNT(*) AS Filas FROM [dbo].[Clientes] UNION ALL
SELECT N'Cuentas', COUNT(*) FROM [dbo].[Cuentas] UNION ALL
SELECT N'Movimientos', COUNT(*) FROM [dbo].[Movimientos] UNION ALL
SELECT N'Creditos', COUNT(*) FROM [dbo].[Creditos] UNION ALL
SELECT N'Amortizaciones', COUNT(*) FROM [dbo].[Amortizaciones] UNION ALL
SELECT N'CobrosQr', COUNT(*) FROM [dbo].[CobrosQr] UNION ALL
SELECT N'PagosQr', COUNT(*) FROM [dbo].[PagosQr];
-- 2. Reglas de crédito por cliente y monto máximo ((prom. depósitos - prom. retiros 3 meses) * 30 % * 6)
SELECT cl.[Cedula], cl.[Nombre] + N' ' + cl.[Apellido] AS Cliente, cl.[Genero], cl.[Estado],
       DATEDIFF(YEAR, cl.[FechaNacimiento], SYSDATETIME()) AS EdadAprox,
       (SELECT COUNT(*) FROM [dbo].[Movimientos] m JOIN [dbo].[Cuentas] c ON c.[Numero] = m.[CuentaNumero]
         WHERE c.[ClienteId] = cl.[Id] AND m.[Tipo] = N'DEP' AND m.[Fecha] >= DATEADD(MONTH, -1, SYSDATETIME())) AS DepUltimoMes,
       (SELECT COUNT(*) FROM [dbo].[Creditos] cr WHERE cr.[ClienteId] = cl.[Id] AND cr.[Estado] = N'ACTIVO') AS CreditosActivos,
       CAST(ROUND((COALESCE((SELECT AVG(m.[Monto]) FROM [dbo].[Movimientos] m JOIN [dbo].[Cuentas] c ON c.[Numero] = m.[CuentaNumero]
                   WHERE c.[ClienteId] = cl.[Id] AND m.[Tipo] = N'DEP' AND m.[Fecha] >= DATEADD(MONTH, -3, SYSDATETIME())), 0)
                 - COALESCE((SELECT AVG(m.[Monto]) FROM [dbo].[Movimientos] m JOIN [dbo].[Cuentas] c ON c.[Numero] = m.[CuentaNumero]
                   WHERE c.[ClienteId] = cl.[Id] AND m.[Tipo] = N'RET' AND m.[Fecha] >= DATEADD(MONTH, -3, SYSDATETIME())), 0))
                 * 0.30 * 6, 2) AS DECIMAL(18,2)) AS MontoMaximo
FROM [dbo].[Clientes] cl ORDER BY cl.[Cedula];
-- 3. Tabla de amortización del crédito de carga inicial (la suma del capital debe ser el monto)
SELECT cr.[Codigo], cr.[Monto], SUM(a.[CapitalPagado]) AS CapitalTotal, MIN(a.[Saldo]) AS SaldoFinal
FROM [dbo].[Creditos] cr JOIN [dbo].[Amortizaciones] a ON a.[CreditoCodigo] = cr.[Codigo] GROUP BY cr.[Codigo], cr.[Monto];
-- 4. Cobros QR con su pago (después de una venta con QR)
SELECT q.[Token], q.[Referencia], q.[Importe], q.[Estado], q.[FechaVencimiento], p.[CuentaOrigen], p.[Fecha]
FROM [dbo].[CobrosQr] q LEFT JOIN [dbo].[PagosQr] p ON p.[Token] = q.[Token] ORDER BY q.[FechaCreacion] DESC;
GO
