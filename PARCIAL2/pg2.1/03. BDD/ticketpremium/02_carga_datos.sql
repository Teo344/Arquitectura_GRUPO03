-- =============================================================
-- TicketPremium - Script 02: datos de TicketPremiumDB
-- Países y estadios: los de originales/01_TicketPremiumDB_DML.sql, con sus coordenadas.
-- Partidos: la misma lista de FifaDB (el original de TicketPremium no coincidía con la FIFA), con las
-- fechas proyectadas 4 años (junio-julio 2030) para que aún se puedan vender en la demostración.
-- Localidades por estadio: L-<nro estadio>-<n> (L-012-1); asientos por partido con el mismo código
-- que en FifaDB (AS-L-PAR-001-1-A1): 10 + 10 + 70 + 70 + 70 = 230 por partido.
-- Usuarios (BCrypt):
--   ADMIN    1712345675 / monster@ticketpremium.com   Admin123*
--   CLIENTE  todos los demás                          Cliente123*
-- Se agregan como clientes los del Core bancario, para probar cada regla de crédito.
-- =============================================================
SET QUOTED_IDENTIFIER ON;  -- lo exigen los índices filtrados (sqlcmd lo trae en OFF)
SET ANSI_NULLS ON;
GO
USE [TicketPremiumDB];
GO
SET NOCOUNT ON;

INSERT INTO [dbo].[Paises] ([Codigo], [Nombre], [Continente]) VALUES
(N'USA', N'Estados Unidos', N'América'),
(N'MEX', N'México', N'América'),
(N'CAN', N'Canadá', N'América');

INSERT INTO [dbo].[Estadios] ([Codigo], [Nombre], [Ciudad], [CapacidadTotal], [PaisCodigo], [Latitud], [Longitud]) VALUES
(N'EST-001', N'MetLife Stadium', N'New York/New Jersey', 82500, N'USA', 40.813500, -74.074500),
(N'EST-002', N'AT&T Stadium', N'Dallas', 80000, N'USA', 32.747300, -97.094500),
(N'EST-003', N'Arrowhead Stadium', N'Kansas City', 76416, N'USA', 39.048900, -94.483900),
(N'EST-004', N'NRG Stadium', N'Houston', 72220, N'USA', 29.684700, -95.410700),
(N'EST-005', N'Mercedes-Benz Stadium', N'Atlanta', 71000, N'USA', 33.755400, -84.400800),
(N'EST-006', N'SoFi Stadium', N'Los Ángeles', 70240, N'USA', 33.953500, -118.339200),
(N'EST-007', N'Lincoln Financial Field', N'Philadelphia', 69796, N'USA', 39.900800, -75.167500),
(N'EST-008', N'Lumen Field', N'Seattle', 69000, N'USA', 47.595200, -122.331600),
(N'EST-009', N'Levi''s Stadium', N'San Francisco Bay Area', 68500, N'USA', 37.403000, -121.970000),
(N'EST-010', N'Gillette Stadium', N'Boston', 65878, N'USA', 42.090900, -71.264300),
(N'EST-011', N'Hard Rock Stadium', N'Miami', 64767, N'USA', 25.958000, -80.238900),
(N'EST-012', N'Estadio Azteca', N'Ciudad de México', 83264, N'MEX', 19.302900, -99.150500),
(N'EST-013', N'Estadio BBVA', N'Monterrey', 53500, N'MEX', 25.669000, -100.244400),
(N'EST-014', N'Estadio Akron', N'Guadalajara', 49850, N'MEX', 20.681700, -103.462700),
(N'EST-015', N'BC Place', N'Vancouver', 54500, N'CAN', 49.276800, -123.112000),
(N'EST-016', N'BMO Field', N'Toronto', 45000, N'CAN', 43.633200, -79.418600);

-- Punto de partida sugerido para la ruta (aeropuerto principal de cada sede)
INSERT INTO [dbo].[PuntosPartida] ([Codigo], [EstadioCodigo], [Nombre], [Latitud], [Longitud]) VALUES
(N'PP-001', N'EST-001', N'Aeropuerto Internacional Newark Liberty (EWR)', 40.689500, -74.174500),
(N'PP-002', N'EST-002', N'Aeropuerto Internacional Dallas/Fort Worth (DFW)', 32.899800, -97.040300),
(N'PP-003', N'EST-003', N'Aeropuerto Internacional de Kansas City (MCI)', 39.297600, -94.713900),
(N'PP-004', N'EST-004', N'Aeropuerto Intercontinental George Bush (IAH)', 29.990200, -95.336800),
(N'PP-005', N'EST-005', N'Aeropuerto Internacional Hartsfield-Jackson (ATL)', 33.640700, -84.427700),
(N'PP-006', N'EST-006', N'Aeropuerto Internacional de Los Ángeles (LAX)', 33.941600, -118.408500),
(N'PP-007', N'EST-007', N'Aeropuerto Internacional de Filadelfia (PHL)', 39.874400, -75.242400),
(N'PP-008', N'EST-008', N'Aeropuerto Internacional Seattle-Tacoma (SEA)', 47.450200, -122.308800),
(N'PP-009', N'EST-009', N'Aeropuerto Internacional de San José (SJC)', 37.363900, -121.928900),
(N'PP-010', N'EST-010', N'Aeropuerto Internacional Logan (BOS)', 42.365600, -71.009600),
(N'PP-011', N'EST-011', N'Aeropuerto Internacional de Miami (MIA)', 25.795900, -80.287000),
(N'PP-012', N'EST-012', N'Aeropuerto Internacional de la Ciudad de México (MEX)', 19.436100, -99.071900),
(N'PP-013', N'EST-013', N'Aeropuerto Internacional de Monterrey (MTY)', 25.778500, -100.106900),
(N'PP-014', N'EST-014', N'Aeropuerto Internacional de Guadalajara (GDL)', 20.521800, -103.311200),
(N'PP-015', N'EST-015', N'Aeropuerto Internacional de Vancouver (YVR)', 49.196700, -123.181500),
(N'PP-016', N'EST-016', N'Aeropuerto Internacional Pearson de Toronto (YYZ)', 43.677700, -79.624800);

INSERT INTO [dbo].[Partidos] ([Codigo], [EquipoLocal], [EquipoVisitante], [FechaHora], [EstadioCodigo]) VALUES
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

UPDATE [dbo].[Partidos] SET [FechaHora] = DATEADD(YEAR, 4, [FechaHora]);

-- Plantilla: n, descripción, % de la capacidad del estadio, precio, filas y asientos por fila
DECLARE @Loc TABLE ([N] INT, [Descripcion] NVARCHAR(100), [Porcentaje] DECIMAL(4,2), [Precio] DECIMAL(18,2),
                    [Filas] INT, [PorFila] INT);
INSERT INTO @Loc VALUES
(1, N'Palco VIP Norte',        0.05, 450.00, 1, 10),
(2, N'Palco VIP Sur',          0.05, 450.00, 1, 10),
(3, N'Tribuna Lateral',        0.30, 250.00, 5, 14),
(4, N'General Cabecera Norte', 0.30, 100.00, 5, 14),
(5, N'General Cabecera Sur',   0.30, 100.00, 5, 14);

INSERT INTO [dbo].[Localidades] ([Codigo], [Descripcion], [Capacidad], [PrecioBase], [EstadioCodigo])
SELECT N'L-' + REPLACE(e.[Codigo], N'EST-', N'') + N'-' + CAST(l.[N] AS NVARCHAR(2)), l.[Descripcion],
       FLOOR(e.[CapacidadTotal] * l.[Porcentaje]), l.[Precio], e.[Codigo]
FROM [dbo].[Estadios] e CROSS JOIN @Loc l;

WITH Numeros AS (SELECT 1 AS [N] UNION ALL SELECT [N] + 1 FROM Numeros WHERE [N] < 14)
INSERT INTO [dbo].[Asientos] ([Codigo], [Fila], [Numero], [Estado], [LocalidadCodigo], [PartidoCodigo])
SELECT N'AS-L-' + p.[Codigo] + N'-' + CAST(l.[N] AS NVARCHAR(2)) + N'-' + CHAR(64 + f.[N]) + CAST(n.[N] AS NVARCHAR(2)),
       CHAR(64 + f.[N]), n.[N], N'LIBRE',
       N'L-' + REPLACE(p.[EstadioCodigo], N'EST-', N'') + N'-' + CAST(l.[N] AS NVARCHAR(2)), p.[Codigo]
FROM [dbo].[Partidos] p
CROSS JOIN @Loc l
JOIN Numeros f ON f.[N] <= l.[Filas]
JOIN Numeros n ON n.[N] <= l.[PorFila];

INSERT INTO [dbo].[Clientes] ([Cedula], [Nombre], [Apellido], [FechaNacimiento], [Genero], [Telefono], [Email], [PasswordHash], [Rol]) VALUES
(N'1712345675', N'Monster', N'Admin',   '1990-01-01', N'MASCULINO', N'0999999999', N'monster@ticketpremium.com', N'$2a$10$fhD.JU8aiqmw7BXlIbgR2.BjPCQOo86oSwC3GKM1xuucwQo/MqhNK', N'ADMIN'),
(N'1718765439', N'Maria',   N'Garcia',  '1985-10-20', N'FEMENINO',  N'0997654321', N'maria.garcia@email.com',    N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1709876542', N'Carlos',  N'Lopez',   '1995-03-08', N'MASCULINO', N'0981239876', N'carlos.lopez@email.com',    N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1712345683', N'Ana',     N'Clienta', '1998-07-22', N'FEMENINO',  N'0991111111', N'ana@email.com',             N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1712345691', N'Pedro',   N'Usuario', '1992-03-15', N'MASCULINO', N'0982222222', N'pedro@email.com',           N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1712345678', N'Juan',    N'Perez',   '1981-03-15', N'MASCULINO', N'0983333333', N'juan.perez@email.com',      N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1712345679', N'Maria',   N'Gomez',   '1996-05-20', N'FEMENINO',  N'0984444444', N'maria.gomez@email.com',     N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1712345680', N'Pedro',   N'Ramirez', '2004-01-10', N'MASCULINO', N'0985555555', N'pedro.ramirez@email.com',   N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1712345681', N'Ana',     N'Lopez',   '1998-07-22', N'FEMENINO',  N'0986666666', N'ana.lopez@email.com',       N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE'),
(N'1712345682', N'Carlos',  N'Ruiz',    '1991-08-05', N'MASCULINO', N'0987777777', N'carlos.ruiz@email.com',     N'$2a$10$p.OQ8cmafNW4KholUPUQne5cn0rP4.ulCcdS5P/BGxiBqS21FiMrS', N'CLIENTE');

PRINT 'TicketPremiumDB cargada.';
GO
