-- =============================================================
-- FIFA - Script 02: datos de FifaDB
-- 104 partidos del Mundial 2026: la lista de originales/02_FifaDB_DML.sql, con los nombres que
-- tenían errores de codificación corregidos (Canadá, Haití, Panamá).
-- Las fechas del enunciado (junio-julio 2026) ya pasaron y TicketPremium no vende partidos que
-- ya empezaron (PAR-002): se proyectan 4 años (junio-julio 2030) solo para la demostración.
-- 5 localidades por partido: L-<partido>-<n>, igual que en el original. Capacidad = asientos que
-- vende TicketPremium (10 + 10 + 70 + 70 + 70 = 230 por partido); es la disponibilidad que se decrementa.
-- Asientos: AS-L-<partido>-<n>-<fila><número>, el mismo código que usa TicketPremiumDB.
-- =============================================================
SET QUOTED_IDENTIFIER ON;  -- lo exigen los índices filtrados (sqlcmd lo trae en OFF)
SET ANSI_NULLS ON;
GO
USE [FifaDB];
GO
SET NOCOUNT ON;

INSERT INTO [dbo].[PartidosFutbol] ([Codigo], [EquipoLocal], [EquipoVisitante], [FechaHora], [EstadioCodigo]) VALUES
(N'PAR-001', N'México', N'Sudáfrica', '2026-06-11T18:00:00', N'EST-012'),
(N'PAR-002', N'Corea del Sur', N'Chequia', '2026-06-11T21:00:00', N'EST-014'),
(N'PAR-003', N'Canadá', N'Bosnia y Herzegovina', '2026-06-12T18:00:00', N'EST-016'),
(N'PAR-004', N'EE. UU.', N'Paraguay', '2026-06-12T20:00:00', N'EST-006'),
(N'PAR-005', N'Qatar', N'Suiza', '2026-06-13T14:00:00', N'EST-009'),
(N'PAR-006', N'Brasil', N'Marruecos', '2026-06-13T17:00:00', N'EST-001'),
(N'PAR-007', N'Haití', N'Escocia', '2026-06-13T20:00:00', N'EST-010'),
(N'PAR-008', N'Australia', N'Türkiye', '2026-06-13T23:00:00', N'EST-015'),
(N'PAR-009', N'Alemania', N'Curazao', '2026-06-14T12:00:00', N'EST-004'),
(N'PAR-010', N'Países Bajos', N'Japón', '2026-06-14T15:00:00', N'EST-002'),
(N'PAR-011', N'Costa de Marfil', N'Ecuador', '2026-06-14T18:00:00', N'EST-007'),
(N'PAR-012', N'Suecia', N'Túnez', '2026-06-14T21:00:00', N'EST-013'),
(N'PAR-013', N'España', N'Cabo Verde', '2026-06-15T11:00:00', N'EST-005'),
(N'PAR-014', N'Bélgica', N'Egipto', '2026-06-15T14:00:00', N'EST-008'),
(N'PAR-015', N'Arabia Saudita', N'Uruguay', '2026-06-15T17:00:00', N'EST-011'),
(N'PAR-016', N'Irán', N'Nueva Zelanda', '2026-06-15T20:00:00', N'EST-006'),
(N'PAR-017', N'Francia', N'Senegal', '2026-06-16T14:00:00', N'EST-001'),
(N'PAR-018', N'Irak', N'Noruega', '2026-06-16T17:00:00', N'EST-010'),
(N'PAR-019', N'Argentina', N'Argelia', '2026-06-16T20:00:00', N'EST-003'),
(N'PAR-020', N'Austria', N'Jordania', '2026-06-16T23:00:00', N'EST-009'),
(N'PAR-021', N'Portugal', N'RD Congo', '2026-06-17T12:00:00', N'EST-004'),
(N'PAR-022', N'Inglaterra', N'Croacia', '2026-06-17T15:00:00', N'EST-002'),
(N'PAR-023', N'Ghana', N'Panamá', '2026-06-17T18:00:00', N'EST-016'),
(N'PAR-024', N'Uzbekistán', N'Colombia', '2026-06-17T21:00:00', N'EST-012'),
(N'PAR-025', N'Chequia', N'Sudáfrica', '2026-06-18T11:00:00', N'EST-005'),
(N'PAR-026', N'Suiza', N'Bosnia y Herzegovina', '2026-06-18T14:00:00', N'EST-006'),
(N'PAR-027', N'Canadá', N'Qatar', '2026-06-18T17:00:00', N'EST-015'),
(N'PAR-028', N'México', N'Corea del Sur', '2026-06-18T20:00:00', N'EST-014'),
(N'PAR-029', N'EE. UU.', N'Australia', '2026-06-19T14:00:00', N'EST-008'),
(N'PAR-030', N'Escocia', N'Marruecos', '2026-06-19T17:00:00', N'EST-010'),
(N'PAR-031', N'Brasil', N'Haití', '2026-06-19T20:00:00', N'EST-007'),
(N'PAR-032', N'Türkiye', N'Paraguay', '2026-06-19T23:00:00', N'EST-009'),
(N'PAR-033', N'Países Bajos', N'Suecia', '2026-06-20T12:00:00', N'EST-004'),
(N'PAR-034', N'Alemania', N'Costa de Marfil', '2026-06-20T15:00:00', N'EST-016'),
(N'PAR-035', N'Ecuador', N'Curazao', '2026-06-20T19:00:00', N'EST-003'),
(N'PAR-036', N'Túnez', N'Japón', '2026-06-20T23:00:00', N'EST-013'),
(N'PAR-037', N'España', N'Arabia Saudita', '2026-06-21T11:00:00', N'EST-005'),
(N'PAR-038', N'Bélgica', N'Irán', '2026-06-21T14:00:00', N'EST-006'),
(N'PAR-039', N'Uruguay', N'Cabo Verde', '2026-06-21T17:00:00', N'EST-011'),
(N'PAR-040', N'Nueva Zelanda', N'Egipto', '2026-06-21T20:00:00', N'EST-015'),
(N'PAR-041', N'Argentina', N'Austria', '2026-06-22T12:00:00', N'EST-002'),
(N'PAR-042', N'Francia', N'Irak', '2026-06-22T17:00:00', N'EST-007'),
(N'PAR-043', N'Noruega', N'Senegal', '2026-06-22T19:00:00', N'EST-001'),
(N'PAR-044', N'Jordania', N'Argelia', '2026-06-22T22:00:00', N'EST-009'),
(N'PAR-045', N'Portugal', N'Uzbekistán', '2026-06-23T12:00:00', N'EST-004'),
(N'PAR-046', N'Inglaterra', N'Ghana', '2026-06-23T16:00:00', N'EST-010'),
(N'PAR-047', N'Panamá', N'Croacia', '2026-06-23T18:00:00', N'EST-016'),
(N'PAR-048', N'Colombia', N'RD Congo', '2026-06-23T21:00:00', N'EST-014'),
(N'PAR-049', N'Canadá', N'Suiza', '2026-06-24T14:00:00', N'EST-015'),
(N'PAR-050', N'Bosnia y Herz.', N'Qatar', '2026-06-24T14:00:00', N'EST-008'),
(N'PAR-051', N'Escocia', N'Brasil', '2026-06-24T17:00:00', N'EST-011'),
(N'PAR-052', N'Marruecos', N'Haití', '2026-06-24T17:00:00', N'EST-005'),
(N'PAR-053', N'México', N'Chequia', '2026-06-24T20:00:00', N'EST-012'),
(N'PAR-054', N'Sudáfrica', N'Corea del Sur', '2026-06-24T20:00:00', N'EST-013'),
(N'PAR-055', N'Ecuador', N'Alemania', '2026-06-25T15:00:00', N'EST-001'),
(N'PAR-056', N'Curazao', N'Costa de Marfil', '2026-06-25T15:00:00', N'EST-007'),
(N'PAR-057', N'Japón', N'Suecia', '2026-06-25T18:00:00', N'EST-002'),
(N'PAR-058', N'Túnez', N'Países Bajos', '2026-06-25T18:00:00', N'EST-003'),
(N'PAR-059', N'EE. UU.', N'Türkiye', '2026-06-25T21:00:00', N'EST-006'),
(N'PAR-060', N'Paraguay', N'Australia', '2026-06-25T21:00:00', N'EST-009'),
(N'PAR-061', N'Noruega', N'Francia', '2026-06-26T14:00:00', N'EST-010'),
(N'PAR-062', N'Senegal', N'Irak', '2026-06-26T14:00:00', N'EST-016'),
(N'PAR-063', N'Cabo Verde', N'Arabia Saudita', '2026-06-26T19:00:00', N'EST-004'),
(N'PAR-064', N'Uruguay', N'España', '2026-06-26T19:00:00', N'EST-014'),
(N'PAR-065', N'Egipto', N'Irán', '2026-06-26T22:00:00', N'EST-008'),
(N'PAR-066', N'Nueva Zelanda', N'Bélgica', '2026-06-26T22:00:00', N'EST-015'),
(N'PAR-067', N'Panamá', N'Inglaterra', '2026-06-27T16:00:00', N'EST-001'),
(N'PAR-068', N'Croacia', N'Ghana', '2026-06-27T16:00:00', N'EST-007'),
(N'PAR-069', N'Colombia', N'Portugal', '2026-06-27T18:30:00', N'EST-011'),
(N'PAR-070', N'RD Congo', N'Uzbekistán', '2026-06-27T18:30:00', N'EST-005'),
(N'PAR-071', N'Argelia', N'Austria', '2026-06-27T21:00:00', N'EST-003'),
(N'PAR-072', N'Jordania', N'Argentina', '2026-06-27T21:00:00', N'EST-002'),
(N'PAR-073', N'Ganador R32 A', N'Ganador R32 B', '2026-06-28T20:00:00', N'EST-009'),
(N'PAR-074', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-016'),
(N'PAR-075', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-008'),
(N'PAR-076', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-014'),
(N'PAR-077', N'Ganador R32 A', N'Ganador R32 B', '2026-06-28T20:00:00', N'EST-003'),
(N'PAR-078', N'Ganador R32 A', N'Ganador R32 B', '2026-06-29T20:00:00', N'EST-016'),
(N'PAR-079', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-004'),
(N'PAR-080', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-003'),
(N'PAR-081', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-012'),
(N'PAR-082', N'Ganador R32 A', N'Ganador R32 B', '2026-06-29T20:00:00', N'EST-003'),
(N'PAR-083', N'Ganador R32 A', N'Ganador R32 B', '2026-06-29T20:00:00', N'EST-003'),
(N'PAR-084', N'Ganador R32 A', N'Ganador R32 B', '2026-06-29T20:00:00', N'EST-008'),
(N'PAR-085', N'Ganador R32 A', N'Ganador R32 B', '2026-06-28T20:00:00', N'EST-001'),
(N'PAR-086', N'Ganador R32 A', N'Ganador R32 B', '2026-06-29T20:00:00', N'EST-012'),
(N'PAR-087', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-005'),
(N'PAR-088', N'Ganador R32 A', N'Ganador R32 B', '2026-06-30T20:00:00', N'EST-009'),
(N'PAR-089', N'Ganador R16 A', N'Ganador R16 B', '2026-07-06T20:00:00', N'EST-005'),
(N'PAR-090', N'Ganador R16 A', N'Ganador R16 B', '2026-07-05T20:00:00', N'EST-011'),
(N'PAR-091', N'Ganador R16 A', N'Ganador R16 B', '2026-07-06T20:00:00', N'EST-008'),
(N'PAR-092', N'Ganador R16 A', N'Ganador R16 B', '2026-07-05T20:00:00', N'EST-003'),
(N'PAR-093', N'Ganador R16 A', N'Ganador R16 B', '2026-07-06T20:00:00', N'EST-014'),
(N'PAR-094', N'Ganador R16 A', N'Ganador R16 B', '2026-07-05T20:00:00', N'EST-010'),
(N'PAR-095', N'Ganador R16 A', N'Ganador R16 B', '2026-07-07T20:00:00', N'EST-012'),
(N'PAR-096', N'Ganador R16 A', N'Ganador R16 B', '2026-07-04T20:00:00', N'EST-013'),
(N'PAR-097', N'Ganador QF A', N'Ganador QF B', '2026-07-09T20:00:00', N'EST-004'),
(N'PAR-098', N'Ganador QF A', N'Ganador QF B', '2026-07-09T20:00:00', N'EST-011'),
(N'PAR-099', N'Ganador QF A', N'Ganador QF B', '2026-07-10T20:00:00', N'EST-008'),
(N'PAR-100', N'Ganador QF A', N'Ganador QF B', '2026-07-10T20:00:00', N'EST-014'),
(N'PAR-101', N'Ganador SF A', N'Ganador SF B', '2026-07-15T20:00:00', N'EST-005'),
(N'PAR-102', N'Ganador SF A', N'Ganador SF B', '2026-07-15T20:00:00', N'EST-004'),
(N'PAR-103', N'Ganador 3RD A', N'Ganador 3RD B', '2026-07-18T20:00:00', N'EST-003'),
(N'PAR-104', N'Ganador FINAL A', N'Ganador FINAL B', '2026-07-19T20:00:00', N'EST-014');

UPDATE [dbo].[PartidosFutbol] SET [FechaHora] = DATEADD(YEAR, 4, [FechaHora]);

-- Plantilla: n, descripción, precio, filas y asientos por fila
DECLARE @Loc TABLE ([N] INT, [Descripcion] NVARCHAR(100), [Precio] DECIMAL(18,2), [Filas] INT, [PorFila] INT);
INSERT INTO @Loc VALUES
(1, N'Palco VIP Norte',        450.00, 1, 10),
(2, N'Palco VIP Sur',          450.00, 1, 10),
(3, N'Tribuna Lateral',        250.00, 5, 14),
(4, N'General Cabecera Norte', 100.00, 5, 14),
(5, N'General Cabecera Sur',   100.00, 5, 14);

INSERT INTO [dbo].[LocalidadesPartido] ([Codigo], [Descripcion], [PartidoCodigo], [Capacidad], [PrecioBase])
SELECT N'L-' + p.[Codigo] + N'-' + CAST(l.[N] AS NVARCHAR(2)), l.[Descripcion], p.[Codigo], l.[Filas] * l.[PorFila], l.[Precio]
FROM [dbo].[PartidosFutbol] p CROSS JOIN @Loc l;

WITH Numeros AS (SELECT 1 AS [N] UNION ALL SELECT [N] + 1 FROM Numeros WHERE [N] < 14)
INSERT INTO [dbo].[Asientos] ([CodigoAsiento], [Fila], [Numero], [Estado], [LocalidadPartidoCodigo])
SELECT N'AS-' + lp.[Codigo] + N'-' + CHAR(64 + f.[N]) + CAST(n.[N] AS NVARCHAR(2)), CHAR(64 + f.[N]), n.[N], N'LIBRE', lp.[Codigo]
FROM [dbo].[LocalidadesPartido] lp
JOIN @Loc l ON lp.[Codigo] LIKE N'%-' + CAST(l.[N] AS NVARCHAR(2))
JOIN Numeros f ON f.[N] <= l.[Filas]
JOIN Numeros n ON n.[N] <= l.[PorFila];

PRINT 'FifaDB cargada.';
GO
