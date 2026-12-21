-- =============================================================
-- Core Bancario - Grupo 03 (NRC 36884)
-- DML 03: cuenta receptora de los cobros con código QR
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
--
-- TicketPremium S.A. es cliente del banco (cédula = RUC) y cobra en la cuenta 90000001.
-- Las tablas CobrosQr y PagosQr se crean en DDL 03.
-- =============================================================

USE banco_pg21;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_as_ci;
SET time_zone = '-05:00';

INSERT INTO Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado) VALUES
('1790011223001', 'TicketPremium', 'S.A.', '2020-01-15', 'OTRO', 'ACTIVO');
INSERT INTO Cuentas (Numero, ClienteId, Tipo, Saldo)
SELECT '90000001', Id, 'CORRIENTE', 0 FROM Clientes WHERE Cedula = '1790011223001';

-- Comprobación: 10 clientes y 11 cuentas
SELECT c.Cedula, CONCAT(c.Nombre, ' ', c.Apellido) AS Cliente, c.Estado, q.Numero, q.Tipo, q.Saldo
FROM Clientes c JOIN Cuentas q ON q.ClienteId = c.Id ORDER BY q.Numero;
