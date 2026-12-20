-- FIFA - Script 03: comprobaciones de FifaDB (solo SELECT)
USE [FifaDB];
GO
-- 1. Filas por tabla (104 partidos, 520 localidades, 23 920 asientos)
SELECT N'PartidosFutbol' AS Tabla, COUNT(*) AS Filas FROM [dbo].[PartidosFutbol] UNION ALL
SELECT N'LocalidadesPartido', COUNT(*) FROM [dbo].[LocalidadesPartido] UNION ALL
SELECT N'Asientos', COUNT(*) FROM [dbo].[Asientos] UNION ALL
SELECT N'MovimientosDisponibilidad', COUNT(*) FROM [dbo].[MovimientosDisponibilidad];
-- 2. Disponibilidad de los primeros partidos
SELECT TOP 10 p.[Codigo], p.[EquipoLocal] + N' vs ' + p.[EquipoVisitante] AS Partido, p.[FechaHora],
       SUM(l.[Capacidad]) AS Disponibles
FROM [dbo].[PartidosFutbol] p JOIN [dbo].[LocalidadesPartido] l ON l.[PartidoCodigo] = p.[Codigo]
GROUP BY p.[Codigo], p.[EquipoLocal], p.[EquipoVisitante], p.[FechaHora] ORDER BY p.[FechaHora];
-- 3. Ventas y reintegros registrados por referencia (factura de TicketPremium)
SELECT [Referencia], [LocalidadCodigo], [Tipo], [Cantidad], [Fecha] FROM [dbo].[MovimientosDisponibilidad] ORDER BY [Fecha] DESC;
GO
