-- =============================================================
-- TicketPremium (comercializadora de localidades) - Grupo 03 (NRC 36884)
-- Script 02: carga de datos
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
--
-- Claves (BCrypt): administrador 1712345675 o monster@ticketpremium.com / Monster9
--                  clientes      <cédula> o <correo> / cliente123
-- Los partidos son los mismos de la FIFA. Plano: los palcos tienen la fila A (10 asientos) y el
-- resto, las filas A-E (14 asientos por fila).
-- =============================================================

USE ticketpremium_pg21;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_as_ci;
SET time_zone = '-05:00';

INSERT INTO Paises (Codigo, Nombre, Continente) VALUES
('USA', 'Estados Unidos', 'América'),
('MEX', 'México', 'América'),
('CAN', 'Canadá', 'América');

INSERT INTO Estadios (Codigo, Nombre, Ciudad, CapacidadTotal, PaisCodigo) VALUES
('EST-001', 'MetLife Stadium', 'New York/New Jersey', 82500, 'USA'),
('EST-002', 'AT&T Stadium', 'Dallas', 80000, 'USA'),
('EST-003', 'Arrowhead Stadium', 'Kansas City', 76416, 'USA'),
('EST-004', 'NRG Stadium', 'Houston', 72220, 'USA'),
('EST-005', 'Mercedes-Benz Stadium', 'Atlanta', 71000, 'USA'),
('EST-006', 'SoFi Stadium', 'Los Ángeles', 70240, 'USA'),
('EST-007', 'Lincoln Financial Field', 'Philadelphia', 69796, 'USA'),
('EST-008', 'Lumen Field', 'Seattle', 69000, 'USA'),
('EST-009', 'Levi''s Stadium', 'San Francisco Bay Area', 68500, 'USA'),
('EST-010', 'Gillette Stadium', 'Boston', 65878, 'USA'),
('EST-011', 'Hard Rock Stadium', 'Miami', 64767, 'USA'),
('EST-012', 'Estadio Azteca', 'Ciudad de México', 83264, 'MEX'),
('EST-013', 'Estadio BBVA', 'Monterrey', 53500, 'MEX'),
('EST-014', 'Estadio Akron', 'Guadalajara', 49850, 'MEX'),
('EST-015', 'BC Place', 'Vancouver', 54500, 'CAN'),
('EST-016', 'BMO Field', 'Toronto', 45000, 'CAN');

-- Localidades de cada estadio: L-<estadio>-<1..5>
INSERT INTO Localidades (Codigo, Descripcion, Capacidad, PrecioBase, EstadioCodigo)
SELECT CONCAT('L-', SUBSTRING(e.Codigo, 5, 3), '-', l.Orden), l.Descripcion, l.Capacidad, l.Precio, e.Codigo
FROM Estadios e
CROSS JOIN (VALUES
    ROW('1', 'Palco VIP Norte',        10, 450.00),
    ROW('2', 'Palco VIP Sur',          10, 450.00),
    ROW('3', 'Tribuna Lateral',        70, 250.00),
    ROW('4', 'General Cabecera Norte', 70, 100.00),
    ROW('5', 'General Cabecera Sur',   70, 100.00)
) AS l (Orden, Descripcion, Capacidad, Precio);

INSERT INTO Partidos (Codigo, EquipoLocal, EquipoVisitante, FechaHora, EstadioCodigo) VALUES
('PAR-001', 'México', 'Sudáfrica', '2027-06-11T18:00:00', 'EST-012'),
('PAR-002', 'Corea del Sur', 'Chequia', '2027-06-11T21:00:00', 'EST-014'),
('PAR-003', 'Canadá', 'Bosnia y Herzegovina', '2027-06-12T18:00:00', 'EST-016'),
('PAR-004', 'EE. UU.', 'Paraguay', '2027-06-12T20:00:00', 'EST-006'),
('PAR-005', 'Qatar', 'Suiza', '2027-06-13T14:00:00', 'EST-009'),
('PAR-006', 'Brasil', 'Marruecos', '2027-06-13T17:00:00', 'EST-001'),
('PAR-007', 'Haití', 'Escocia', '2027-06-13T20:00:00', 'EST-010'),
('PAR-008', 'Australia', 'Türkiye', '2027-06-13T23:00:00', 'EST-015'),
('PAR-009', 'Alemania', 'Curazao', '2027-06-14T12:00:00', 'EST-004'),
('PAR-010', 'Países Bajos', 'Japón', '2027-06-14T15:00:00', 'EST-002'),
('PAR-011', 'Costa de Marfil', 'Ecuador', '2027-06-14T18:00:00', 'EST-007'),
('PAR-012', 'Suecia', 'Túnez', '2027-06-14T21:00:00', 'EST-013'),
('PAR-013', 'España', 'Cabo Verde', '2027-06-15T11:00:00', 'EST-005'),
('PAR-014', 'Bélgica', 'Egipto', '2027-06-15T14:00:00', 'EST-008'),
('PAR-015', 'Arabia Saudita', 'Uruguay', '2027-06-15T17:00:00', 'EST-011'),
('PAR-016', 'Irán', 'Nueva Zelanda', '2027-06-15T20:00:00', 'EST-006'),
('PAR-017', 'Francia', 'Senegal', '2027-06-16T14:00:00', 'EST-001'),
('PAR-018', 'Irak', 'Noruega', '2027-06-16T17:00:00', 'EST-010'),
('PAR-019', 'Argentina', 'Argelia', '2027-06-16T20:00:00', 'EST-003'),
('PAR-020', 'Austria', 'Jordania', '2027-06-16T23:00:00', 'EST-009'),
('PAR-021', 'Portugal', 'RD Congo', '2027-06-17T12:00:00', 'EST-004'),
('PAR-022', 'Inglaterra', 'Croacia', '2027-06-17T15:00:00', 'EST-002'),
('PAR-023', 'Ghana', 'Panamá', '2027-06-17T18:00:00', 'EST-016'),
('PAR-024', 'Uzbekistán', 'Colombia', '2027-06-17T21:00:00', 'EST-012'),
('PAR-025', 'Chequia', 'Sudáfrica', '2027-06-18T11:00:00', 'EST-005'),
('PAR-026', 'Suiza', 'Bosnia y Herzegovina', '2027-06-18T14:00:00', 'EST-006'),
('PAR-027', 'Canadá', 'Qatar', '2027-06-18T17:00:00', 'EST-015'),
('PAR-028', 'México', 'Corea del Sur', '2027-06-18T20:00:00', 'EST-014'),
('PAR-029', 'EE. UU.', 'Australia', '2027-06-19T14:00:00', 'EST-008'),
('PAR-030', 'Escocia', 'Marruecos', '2027-06-19T17:00:00', 'EST-010'),
('PAR-031', 'Brasil', 'Haití', '2027-06-19T20:00:00', 'EST-007'),
('PAR-032', 'Türkiye', 'Paraguay', '2027-06-19T23:00:00', 'EST-009'),
('PAR-033', 'Países Bajos', 'Suecia', '2027-06-20T12:00:00', 'EST-004'),
('PAR-034', 'Alemania', 'Costa de Marfil', '2027-06-20T15:00:00', 'EST-016'),
('PAR-035', 'Ecuador', 'Curazao', '2027-06-20T19:00:00', 'EST-003'),
('PAR-036', 'Túnez', 'Japón', '2027-06-20T23:00:00', 'EST-013'),
('PAR-037', 'España', 'Arabia Saudita', '2027-06-21T11:00:00', 'EST-005'),
('PAR-038', 'Bélgica', 'Irán', '2027-06-21T14:00:00', 'EST-006'),
('PAR-039', 'Uruguay', 'Cabo Verde', '2027-06-21T17:00:00', 'EST-011'),
('PAR-040', 'Nueva Zelanda', 'Egipto', '2027-06-21T20:00:00', 'EST-015'),
('PAR-041', 'Argentina', 'Austria', '2027-06-22T12:00:00', 'EST-002'),
('PAR-042', 'Francia', 'Irak', '2027-06-22T17:00:00', 'EST-007'),
('PAR-043', 'Noruega', 'Senegal', '2027-06-22T19:00:00', 'EST-001'),
('PAR-044', 'Jordania', 'Argelia', '2027-06-22T22:00:00', 'EST-009'),
('PAR-045', 'Portugal', 'Uzbekistán', '2027-06-23T12:00:00', 'EST-004'),
('PAR-046', 'Inglaterra', 'Ghana', '2027-06-23T16:00:00', 'EST-010'),
('PAR-047', 'Panamá', 'Croacia', '2027-06-23T18:00:00', 'EST-016'),
('PAR-048', 'Colombia', 'RD Congo', '2027-06-23T21:00:00', 'EST-014'),
('PAR-049', 'Canadá', 'Suiza', '2027-06-24T14:00:00', 'EST-015'),
('PAR-050', 'Bosnia y Herz.', 'Qatar', '2027-06-24T14:00:00', 'EST-008'),
('PAR-051', 'Escocia', 'Brasil', '2027-06-24T17:00:00', 'EST-011'),
('PAR-052', 'Marruecos', 'Haití', '2027-06-24T17:00:00', 'EST-005'),
('PAR-053', 'México', 'Chequia', '2027-06-24T20:00:00', 'EST-012'),
('PAR-054', 'Sudáfrica', 'Corea del Sur', '2027-06-24T20:00:00', 'EST-013'),
('PAR-055', 'Ecuador', 'Alemania', '2027-06-25T15:00:00', 'EST-001'),
('PAR-056', 'Curazao', 'Costa de Marfil', '2027-06-25T15:00:00', 'EST-007'),
('PAR-057', 'Japón', 'Suecia', '2027-06-25T18:00:00', 'EST-002'),
('PAR-058', 'Túnez', 'Países Bajos', '2027-06-25T18:00:00', 'EST-003'),
('PAR-059', 'EE. UU.', 'Türkiye', '2027-06-25T21:00:00', 'EST-006'),
('PAR-060', 'Paraguay', 'Australia', '2027-06-25T21:00:00', 'EST-009'),
('PAR-061', 'Noruega', 'Francia', '2027-06-26T14:00:00', 'EST-010'),
('PAR-062', 'Senegal', 'Irak', '2027-06-26T14:00:00', 'EST-016'),
('PAR-063', 'Cabo Verde', 'Arabia Saudita', '2027-06-26T19:00:00', 'EST-004'),
('PAR-064', 'Uruguay', 'España', '2027-06-26T19:00:00', 'EST-014'),
('PAR-065', 'Egipto', 'Irán', '2027-06-26T22:00:00', 'EST-008'),
('PAR-066', 'Nueva Zelanda', 'Bélgica', '2027-06-26T22:00:00', 'EST-015'),
('PAR-067', 'Panamá', 'Inglaterra', '2027-06-27T16:00:00', 'EST-001'),
('PAR-068', 'Croacia', 'Ghana', '2027-06-27T16:00:00', 'EST-007'),
('PAR-069', 'Colombia', 'Portugal', '2027-06-27T18:30:00', 'EST-011'),
('PAR-070', 'RD Congo', 'Uzbekistán', '2027-06-27T18:30:00', 'EST-005'),
('PAR-071', 'Argelia', 'Austria', '2027-06-27T21:00:00', 'EST-003'),
('PAR-072', 'Jordania', 'Argentina', '2027-06-27T21:00:00', 'EST-002'),
('PAR-073', 'Ganador R32 A', 'Ganador R32 B', '2027-06-28T20:00:00', 'EST-009'),
('PAR-074', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-016'),
('PAR-075', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-008'),
('PAR-076', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-014'),
('PAR-077', 'Ganador R32 A', 'Ganador R32 B', '2027-06-28T20:00:00', 'EST-003'),
('PAR-078', 'Ganador R32 A', 'Ganador R32 B', '2027-06-29T20:00:00', 'EST-016'),
('PAR-079', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-004'),
('PAR-080', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-003'),
('PAR-081', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-012'),
('PAR-082', 'Ganador R32 A', 'Ganador R32 B', '2027-06-29T20:00:00', 'EST-003'),
('PAR-083', 'Ganador R32 A', 'Ganador R32 B', '2027-06-29T20:00:00', 'EST-003'),
('PAR-084', 'Ganador R32 A', 'Ganador R32 B', '2027-06-29T20:00:00', 'EST-008'),
('PAR-085', 'Ganador R32 A', 'Ganador R32 B', '2027-06-28T20:00:00', 'EST-001'),
('PAR-086', 'Ganador R32 A', 'Ganador R32 B', '2027-06-29T20:00:00', 'EST-012'),
('PAR-087', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-005'),
('PAR-088', 'Ganador R32 A', 'Ganador R32 B', '2027-06-30T20:00:00', 'EST-009'),
('PAR-089', 'Ganador R16 A', 'Ganador R16 B', '2027-07-06T20:00:00', 'EST-005'),
('PAR-090', 'Ganador R16 A', 'Ganador R16 B', '2027-07-05T20:00:00', 'EST-011'),
('PAR-091', 'Ganador R16 A', 'Ganador R16 B', '2027-07-06T20:00:00', 'EST-008'),
('PAR-092', 'Ganador R16 A', 'Ganador R16 B', '2027-07-05T20:00:00', 'EST-003'),
('PAR-093', 'Ganador R16 A', 'Ganador R16 B', '2027-07-06T20:00:00', 'EST-014'),
('PAR-094', 'Ganador R16 A', 'Ganador R16 B', '2027-07-05T20:00:00', 'EST-010'),
('PAR-095', 'Ganador R16 A', 'Ganador R16 B', '2027-07-07T20:00:00', 'EST-012'),
('PAR-096', 'Ganador R16 A', 'Ganador R16 B', '2027-07-04T20:00:00', 'EST-013'),
('PAR-097', 'Ganador QF A', 'Ganador QF B', '2027-07-09T20:00:00', 'EST-004'),
('PAR-098', 'Ganador QF A', 'Ganador QF B', '2027-07-09T20:00:00', 'EST-011'),
('PAR-099', 'Ganador QF A', 'Ganador QF B', '2027-07-10T20:00:00', 'EST-008'),
('PAR-100', 'Ganador QF A', 'Ganador QF B', '2027-07-10T20:00:00', 'EST-014'),
('PAR-101', 'Ganador SF A', 'Ganador SF B', '2027-07-15T20:00:00', 'EST-005'),
('PAR-102', 'Ganador SF A', 'Ganador SF B', '2027-07-15T20:00:00', 'EST-004'),
('PAR-103', 'Ganador 3RD A', 'Ganador 3RD B', '2027-07-18T20:00:00', 'EST-003'),
('PAR-104', 'Ganador FINAL A', 'Ganador FINAL B', '2027-07-19T20:00:00', 'EST-014');

-- Asiento: AS-L-<partido>-<localidad 1..5>-<fila><número>, p. ej. AS-L-PAR-001-3-A1
INSERT INTO Asientos (Codigo, Fila, Numero, LocalidadCodigo, PartidoCodigo)
SELECT CONCAT('AS-L-', p.Codigo, '-', RIGHT(l.Codigo, 1), '-', f.Fila, n.Numero),
       f.Fila, n.Numero, l.Codigo, p.Codigo
FROM Partidos p
JOIN Localidades l ON l.EstadioCodigo = p.EstadioCodigo
CROSS JOIN (VALUES ROW('A', 1), ROW('B', 2), ROW('C', 3), ROW('D', 4), ROW('E', 5)) AS f (Fila, Orden)
CROSS JOIN (VALUES ROW(1), ROW(2), ROW(3), ROW(4), ROW(5), ROW(6), ROW(7), ROW(8), ROW(9), ROW(10), ROW(11), ROW(12), ROW(13), ROW(14)) AS n (Numero)
WHERE l.Capacidad = 70 OR (f.Orden = 1 AND n.Numero <= 10);

INSERT INTO Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Telefono, Email, PasswordHash, Rol) VALUES
('1712345675', 'Monster', 'Admin', '1990-01-01', 'MASCULINO', '0999999999', 'monster@ticketpremium.com',
    '$2a$11$XJudBwF4RAtP0jW70kuh5OzheSBTu1M/kZ64v9fZsNa92bV4by.Sm', 'ADMIN'),
('1718765439', 'Maria', 'Garcia', '1985-10-20', 'FEMENINO', '0997654321', 'maria.garcia@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1709876542', 'Carlos', 'Lopez', '1995-03-08', 'MASCULINO', '0981239876', 'carlos.lopez@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345683', 'Ana', 'Clienta', '1998-07-22', 'FEMENINO', '0991111111', 'ana@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345691', 'Pedro', 'Usuario', '1992-03-15', 'MASCULINO', '0982222222', 'pedro@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345678', 'Juan', 'Perez', '1981-03-15', 'MASCULINO', '0983333331', 'juan.perez@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345679', 'Maria', 'Gomez', '1996-05-20', 'FEMENINO', '0983333332', 'maria.gomez@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345680', 'Pedro', 'Ramirez', '2004-01-10', 'MASCULINO', '0983333333', 'pedro.ramirez@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345681', 'Ana', 'Lopez', '1998-07-22', 'FEMENINO', '0983333334', 'ana.lopez@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE'),
('1712345682', 'Carlos', 'Ruiz', '1991-08-05', 'MASCULINO', '0983333335', 'carlos.ruiz@email.com',
    '$2a$11$qelASIpzU27bFaQ9x4z1D.yLsfqJT20zeDlzMYkXRbnnhygCSiOba', 'CLIENTE');

-- Ventas de ejemplo (PAR-001, Estadio Azteca) para el reporte y el plano, en efectivo:
-- 2 tribunas: 500 - 12 % (60) + IVA 15 % (66) = 506.00. 1 palco norte: 450 - 54 + 59.40 = 455.40
INSERT INTO Facturas (Numero, Fecha, Subtotal, Descuento, Iva, Total, MetodoPago, ClienteCedula) VALUES
('FAC-20261201-EJEMPLO1', NOW(6) - INTERVAL 2 DAY, 500.00, 60.00, 66.00, 506.00, 'EFECTIVO', '1718765439'),
('FAC-20261201-EJEMPLO2', NOW(6) - INTERVAL 1 DAY, 450.00, 54.00, 59.40, 455.40, 'EFECTIVO', '1709876542');

INSERT INTO DetallesFactura (FacturaNumero, AsientoCodigo, PrecioUnitario, OcupanteNombre, OcupanteCedula) VALUES
('FAC-20261201-EJEMPLO1', 'AS-L-PAR-001-3-A1', 250.00, 'Maria Garcia', '1718765439'),
('FAC-20261201-EJEMPLO1', 'AS-L-PAR-001-3-A2', 250.00, 'Luis Garcia',  '1718765447'),
('FAC-20261201-EJEMPLO2', 'AS-L-PAR-001-1-A1', 450.00, 'Carlos Lopez', '1709876542');

UPDATE Asientos SET Estado = 'VENDIDO' WHERE Codigo IN (SELECT AsientoCodigo FROM DetallesFactura);

-- Comprobación: 3 países, 16 estadios, 80 localidades, 104 partidos, 23920 asientos, 10 clientes
SELECT (SELECT COUNT(*) FROM Paises) AS Paises, (SELECT COUNT(*) FROM Estadios) AS Estadios,
       (SELECT COUNT(*) FROM Localidades) AS Localidades, (SELECT COUNT(*) FROM Partidos) AS Partidos,
       (SELECT COUNT(*) FROM Asientos) AS Asientos, (SELECT COUNT(*) FROM Clientes) AS Clientes;
