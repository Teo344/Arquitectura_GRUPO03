-- TicketPremium - Script 03: comprobaciones de TicketPremiumDB (solo SELECT)
USE [TicketPremiumDB];
GO
-- 1. Filas por tabla (3 países, 16 estadios, 16 puntos, 80 localidades, 104 partidos, 23 920 asientos, 10 clientes)
SELECT N'Paises' AS Tabla, COUNT(*) AS Filas FROM [dbo].[Paises] UNION ALL
SELECT N'Estadios', COUNT(*) FROM [dbo].[Estadios] UNION ALL
SELECT N'PuntosPartida', COUNT(*) FROM [dbo].[PuntosPartida] UNION ALL
SELECT N'Localidades', COUNT(*) FROM [dbo].[Localidades] UNION ALL
SELECT N'Partidos', COUNT(*) FROM [dbo].[Partidos] UNION ALL
SELECT N'Asientos', COUNT(*) FROM [dbo].[Asientos] UNION ALL
SELECT N'Clientes', COUNT(*) FROM [dbo].[Clientes] UNION ALL
SELECT N'Facturas', COUNT(*) FROM [dbo].[Facturas] UNION ALL
SELECT N'DetallesFactura', COUNT(*) FROM [dbo].[DetallesFactura];
-- 2. Usuarios por rol
SELECT [Rol], COUNT(*) AS Usuarios FROM [dbo].[Clientes] GROUP BY [Rol];
-- 3. Asientos por estado en cada partido con ventas o reservas
SELECT [PartidoCodigo], [Estado], COUNT(*) AS Asientos FROM [dbo].[Asientos]
WHERE [PartidoCodigo] IN (SELECT [PartidoCodigo] FROM [dbo].[Asientos] WHERE [Estado] <> N'LIBRE')
GROUP BY [PartidoCodigo], [Estado] ORDER BY [PartidoCodigo], [Estado];
-- 4. Facturas con su detalle y ocupantes
SELECT f.[Numero], f.[Fecha], f.[MetodoPago], f.[Estado], f.[Total], d.[AsientoCodigo], d.[OcupanteNombre], d.[OcupanteCedula]
FROM [dbo].[Facturas] f JOIN [dbo].[DetallesFactura] d ON d.[FacturaNumero] = f.[Numero] ORDER BY f.[Fecha] DESC;
GO
