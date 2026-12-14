-- =============================================================
-- FIFA - Script 02: datos de fifadb
-- 104 partidos del Mundial 2026 (lista oficial del script de la FIFA,
-- nombres con errores de codificación corregidos: Canadá, Haití, Panamá).
-- 5 localidades por partido y 230 asientos por partido
-- (10 + 10 + 70 + 70 + 70), igual que el script original.
-- =============================================================
USE fifadb;

INSERT INTO PartidosFutbol (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo) VALUES
('PAR-001', 'México', 'Sudáfrica', '2030-06-13 18:00:00', 'EST-012'),
('PAR-002', 'Corea del Sur', 'Chequia', '2030-06-13 21:00:00', 'EST-014'),
('PAR-003', 'Canadá', 'Bosnia y Herzegovina', '2030-06-14 18:00:00', 'EST-016'),
('PAR-004', 'EE. UU.', 'Paraguay', '2030-06-14 20:00:00', 'EST-006'),
('PAR-005', 'Qatar', 'Suiza', '2030-06-15 14:00:00', 'EST-009'),
('PAR-006', 'Brasil', 'Marruecos', '2030-06-15 17:00:00', 'EST-001'),
('PAR-007', 'Haití', 'Escocia', '2030-06-15 20:00:00', 'EST-010'),
('PAR-008', 'Australia', 'Türkiye', '2030-06-15 23:00:00', 'EST-015'),
('PAR-009', 'Alemania', 'Curazao', '2030-06-16 12:00:00', 'EST-004'),
('PAR-010', 'Países Bajos', 'Japón', '2030-06-16 15:00:00', 'EST-002'),
('PAR-011', 'Costa de Marfil', 'Ecuador', '2030-06-16 18:00:00', 'EST-007'),
('PAR-012', 'Suecia', 'Túnez', '2030-06-16 21:00:00', 'EST-013'),
('PAR-013', 'España', 'Cabo Verde', '2030-06-17 11:00:00', 'EST-005'),
('PAR-014', 'Bélgica', 'Egipto', '2030-06-17 14:00:00', 'EST-008'),
('PAR-015', 'Arabia Saudita', 'Uruguay', '2030-06-17 17:00:00', 'EST-011'),
('PAR-016', 'Irán', 'Nueva Zelanda', '2030-06-17 20:00:00', 'EST-006'),
('PAR-017', 'Francia', 'Senegal', '2030-06-18 14:00:00', 'EST-001'),
('PAR-018', 'Irak', 'Noruega', '2030-06-18 17:00:00', 'EST-010'),
('PAR-019', 'Argentina', 'Argelia', '2030-06-18 20:00:00', 'EST-003'),
('PAR-020', 'Austria', 'Jordania', '2030-06-18 23:00:00', 'EST-009'),
('PAR-021', 'Portugal', 'RD Congo', '2030-06-19 12:00:00', 'EST-004'),
('PAR-022', 'Inglaterra', 'Croacia', '2030-06-19 15:00:00', 'EST-002'),
('PAR-023', 'Ghana', 'Panamá', '2030-06-19 18:00:00', 'EST-016'),
('PAR-024', 'Uzbekistán', 'Colombia', '2030-06-19 21:00:00', 'EST-012'),
('PAR-025', 'Chequia', 'Sudáfrica', '2030-06-20 11:00:00', 'EST-005'),
('PAR-026', 'Suiza', 'Bosnia y Herzegovina', '2030-06-20 14:00:00', 'EST-006'),
('PAR-027', 'Canadá', 'Qatar', '2030-06-20 17:00:00', 'EST-015'),
('PAR-028', 'México', 'Corea del Sur', '2030-06-20 20:00:00', 'EST-014'),
('PAR-029', 'EE. UU.', 'Australia', '2030-06-21 14:00:00', 'EST-008'),
('PAR-030', 'Escocia', 'Marruecos', '2030-06-21 17:00:00', 'EST-010'),
('PAR-031', 'Brasil', 'Haití', '2030-06-21 20:00:00', 'EST-007'),
('PAR-032', 'Türkiye', 'Paraguay', '2030-06-21 23:00:00', 'EST-009'),
('PAR-033', 'Países Bajos', 'Suecia', '2030-06-22 12:00:00', 'EST-004'),
('PAR-034', 'Alemania', 'Costa de Marfil', '2030-06-22 15:00:00', 'EST-016'),
('PAR-035', 'Ecuador', 'Curazao', '2030-06-22 19:00:00', 'EST-003'),
('PAR-036', 'Túnez', 'Japón', '2030-06-22 23:00:00', 'EST-013'),
('PAR-037', 'España', 'Arabia Saudita', '2030-06-23 11:00:00', 'EST-005'),
('PAR-038', 'Bélgica', 'Irán', '2030-06-23 14:00:00', 'EST-006'),
('PAR-039', 'Uruguay', 'Cabo Verde', '2030-06-23 17:00:00', 'EST-011'),
('PAR-040', 'Nueva Zelanda', 'Egipto', '2030-06-23 20:00:00', 'EST-015'),
('PAR-041', 'Argentina', 'Austria', '2030-06-24 12:00:00', 'EST-002'),
('PAR-042', 'Francia', 'Irak', '2030-06-24 17:00:00', 'EST-007'),
('PAR-043', 'Noruega', 'Senegal', '2030-06-24 19:00:00', 'EST-001'),
('PAR-044', 'Jordania', 'Argelia', '2030-06-24 22:00:00', 'EST-009'),
('PAR-045', 'Portugal', 'Uzbekistán', '2030-06-25 12:00:00', 'EST-004'),
('PAR-046', 'Inglaterra', 'Ghana', '2030-06-25 16:00:00', 'EST-010'),
('PAR-047', 'Panamá', 'Croacia', '2030-06-25 18:00:00', 'EST-016'),
('PAR-048', 'Colombia', 'RD Congo', '2030-06-25 21:00:00', 'EST-014'),
('PAR-049', 'Canadá', 'Suiza', '2030-06-26 14:00:00', 'EST-015'),
('PAR-050', 'Bosnia y Herz.', 'Qatar', '2030-06-26 14:00:00', 'EST-008'),
('PAR-051', 'Escocia', 'Brasil', '2030-06-26 17:00:00', 'EST-011'),
('PAR-052', 'Marruecos', 'Haití', '2030-06-26 17:00:00', 'EST-005'),
('PAR-053', 'México', 'Chequia', '2030-06-26 20:00:00', 'EST-012'),
('PAR-054', 'Sudáfrica', 'Corea del Sur', '2030-06-26 20:00:00', 'EST-013'),
('PAR-055', 'Ecuador', 'Alemania', '2030-06-27 15:00:00', 'EST-001'),
('PAR-056', 'Curazao', 'Costa de Marfil', '2030-06-27 15:00:00', 'EST-007'),
('PAR-057', 'Japón', 'Suecia', '2030-06-27 18:00:00', 'EST-002'),
('PAR-058', 'Túnez', 'Países Bajos', '2030-06-27 18:00:00', 'EST-003'),
('PAR-059', 'EE. UU.', 'Türkiye', '2030-06-27 21:00:00', 'EST-006'),
('PAR-060', 'Paraguay', 'Australia', '2030-06-27 21:00:00', 'EST-009'),
('PAR-061', 'Noruega', 'Francia', '2030-06-28 14:00:00', 'EST-010'),
('PAR-062', 'Senegal', 'Irak', '2030-06-28 14:00:00', 'EST-016'),
('PAR-063', 'Cabo Verde', 'Arabia Saudita', '2030-06-28 19:00:00', 'EST-004'),
('PAR-064', 'Uruguay', 'España', '2030-06-28 19:00:00', 'EST-014'),
('PAR-065', 'Egipto', 'Irán', '2030-06-28 22:00:00', 'EST-008'),
('PAR-066', 'Nueva Zelanda', 'Bélgica', '2030-06-28 22:00:00', 'EST-015'),
('PAR-067', 'Panamá', 'Inglaterra', '2030-06-29 16:00:00', 'EST-001'),
('PAR-068', 'Croacia', 'Ghana', '2030-06-29 16:00:00', 'EST-007'),
('PAR-069', 'Colombia', 'Portugal', '2030-06-29 18:30:00', 'EST-011'),
('PAR-070', 'RD Congo', 'Uzbekistán', '2030-06-29 18:30:00', 'EST-005'),
('PAR-071', 'Argelia', 'Austria', '2030-06-29 21:00:00', 'EST-003'),
('PAR-072', 'Jordania', 'Argentina', '2030-06-29 21:00:00', 'EST-002'),
('PAR-073', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-009'),
('PAR-074', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-016'),
('PAR-075', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-008'),
('PAR-076', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-014'),
('PAR-077', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-003'),
('PAR-078', 'Ganador R32 A', 'Ganador R32 B', '2030-07-01 20:00:00', 'EST-016'),
('PAR-079', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-004'),
('PAR-080', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-003'),
('PAR-081', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-012'),
('PAR-082', 'Ganador R32 A', 'Ganador R32 B', '2030-07-01 20:00:00', 'EST-003'),
('PAR-083', 'Ganador R32 A', 'Ganador R32 B', '2030-07-01 20:00:00', 'EST-003'),
('PAR-084', 'Ganador R32 A', 'Ganador R32 B', '2030-07-01 20:00:00', 'EST-008'),
('PAR-085', 'Ganador R32 A', 'Ganador R32 B', '2030-06-30 20:00:00', 'EST-001'),
('PAR-086', 'Ganador R32 A', 'Ganador R32 B', '2030-07-01 20:00:00', 'EST-012'),
('PAR-087', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-005'),
('PAR-088', 'Ganador R32 A', 'Ganador R32 B', '2030-07-02 20:00:00', 'EST-009'),
('PAR-089', 'Ganador R16 A', 'Ganador R16 B', '2030-07-08 20:00:00', 'EST-005'),
('PAR-090', 'Ganador R16 A', 'Ganador R16 B', '2030-07-07 20:00:00', 'EST-011'),
('PAR-091', 'Ganador R16 A', 'Ganador R16 B', '2030-07-08 20:00:00', 'EST-008'),
('PAR-092', 'Ganador R16 A', 'Ganador R16 B', '2030-07-07 20:00:00', 'EST-003'),
('PAR-093', 'Ganador R16 A', 'Ganador R16 B', '2030-07-08 20:00:00', 'EST-014'),
('PAR-094', 'Ganador R16 A', 'Ganador R16 B', '2030-07-07 20:00:00', 'EST-010'),
('PAR-095', 'Ganador R16 A', 'Ganador R16 B', '2030-07-09 20:00:00', 'EST-012'),
('PAR-096', 'Ganador R16 A', 'Ganador R16 B', '2030-07-06 20:00:00', 'EST-013'),
('PAR-097', 'Ganador QF A', 'Ganador QF B', '2030-07-11 20:00:00', 'EST-004'),
('PAR-098', 'Ganador QF A', 'Ganador QF B', '2030-07-11 20:00:00', 'EST-011'),
('PAR-099', 'Ganador QF A', 'Ganador QF B', '2030-07-12 20:00:00', 'EST-008'),
('PAR-100', 'Ganador QF A', 'Ganador QF B', '2030-07-12 20:00:00', 'EST-014'),
('PAR-101', 'Ganador SF A', 'Ganador SF B', '2030-07-17 20:00:00', 'EST-005'),
('PAR-102', 'Ganador SF A', 'Ganador SF B', '2030-07-17 20:00:00', 'EST-004'),
('PAR-103', 'Ganador 3RD A', 'Ganador 3RD B', '2030-07-20 20:00:00', 'EST-003'),
('PAR-104', 'Ganador FINAL A', 'Ganador FINAL B', '2030-07-21 20:00:00', 'EST-014');

-- Capacidad de cada estadio (FIFA no guarda estadios; solo sirve para la capacidad nominal)
CREATE TEMPORARY TABLE TmpEstadios (Codigo VARCHAR(20) PRIMARY KEY, Capacidad INT);
INSERT INTO TmpEstadios VALUES
('EST-001', 82500), ('EST-002', 80000), ('EST-003', 76416), ('EST-004', 72220),
('EST-005', 71000), ('EST-006', 70240), ('EST-007', 69796), ('EST-008', 69000),
('EST-009', 68500), ('EST-010', 65878), ('EST-011', 64767), ('EST-012', 83264),
('EST-013', 53500), ('EST-014', 49850), ('EST-015', 54500), ('EST-016', 45000);

-- Plantilla de localidades: n, descripción, % de capacidad, precio, filas y asientos por fila
CREATE TEMPORARY TABLE TmpLocalidades (N INT PRIMARY KEY, Descripcion VARCHAR(100), Porcentaje DECIMAL(4,2),
                                       Precio DECIMAL(18,2), Filas INT, PorFila INT);
INSERT INTO TmpLocalidades VALUES
(1, 'Palco VIP Norte',        0.05, 450.00, 1, 10),
(2, 'Palco VIP Sur',          0.05, 450.00, 1, 10),
(3, 'Tribuna Lateral',        0.30, 250.00, 5, 14),
(4, 'General Cabecera Norte', 0.30, 100.00, 5, 14),
(5, 'General Cabecera Sur',   0.30, 100.00, 5, 14);

-- Disponibilidad = asientos que se venden por el sistema (el mapa del estadio los dibuja uno a uno)
INSERT INTO LocalidadesPartido (Codigo, Descripcion, PartidoCodigo, Capacidad, Disponibilidad, PrecioBase)
SELECT CONCAT('L-', p.Codigo, '-', l.N), l.Descripcion, p.Codigo,
       FLOOR(e.Capacidad * l.Porcentaje), l.Filas * l.PorFila, l.Precio
FROM PartidosFutbol p
JOIN TmpEstadios e ON e.Codigo = p.EstadioCodigo
CROSS JOIN TmpLocalidades l;

-- Asientos: código AS-<localidad>-<fila><número>, p. ej. AS-L-PAR-045-2-A6
INSERT INTO Asientos (CodigoAsiento, Fila, Numero, Estado, LocalidadPartidoCodigo)
WITH RECURSIVE Numeros (N) AS (SELECT 1 UNION ALL SELECT N + 1 FROM Numeros WHERE N < 14),
     Filas (F) AS (SELECT 1 UNION ALL SELECT F + 1 FROM Filas WHERE F < 5)
SELECT CONCAT('AS-', lp.Codigo, '-', CHAR(64 + f.F), n.N), CHAR(64 + f.F), n.N, 'LIBRE', lp.Codigo
FROM LocalidadesPartido lp
JOIN TmpLocalidades l ON SUBSTRING_INDEX(lp.Codigo, '-', -1) = l.N
JOIN Filas f ON f.F <= l.Filas
JOIN Numeros n ON n.N <= l.PorFila;

DROP TEMPORARY TABLE TmpEstadios;
DROP TEMPORARY TABLE TmpLocalidades;
