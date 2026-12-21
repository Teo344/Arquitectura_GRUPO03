-- =============================================================
-- Core Bancario - Grupo 03 (NRC 36884)
-- DML 02: carga de datos de prueba
-- Motor: MySQL 8.4 o superior (InnoDB, utf8mb4). Nube: AWS RDS grupo03-mysql
--
-- Las fechas de los movimientos son relativas al día de carga, así las reglas de "último mes" y
-- "últimos 3 meses" dan siempre lo mismo. Recargar los DDL y luego los DML antes de presentar.
--
-- Casos del crédito ((promedio DEP - promedio RET) x 30 % x 6):
--   1712345678 Juan Perez      sujeto de crédito, monto máximo 2250.00
--   1712345679 Maria Gomez     sujeto de crédito, monto máximo  360.00
--   1709876542 Carlos Lopez    sujeto de crédito, monto máximo 1260.00
--   1712345683 Ana Clienta     sujeto de crédito, monto máximo 2700.00
--   1712345691 Pedro Usuario   sujeto de crédito, monto máximo 1080.00
--   1712345680 Pedro Ramirez   rechazado: hombre menor de 25 años
--   1712345681 Ana Lopez       rechazada: cliente inactiva
--   1712345682 Carlos Ruiz     rechazado: tiene un crédito activo
--   1718765439 Maria Garcia    rechazada: sin depósitos en el último mes
-- =============================================================

USE banco_pg21;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_as_ci;
SET time_zone = '-05:00';

INSERT INTO Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado) VALUES
('1712345678', 'Juan',   'Perez',   '1981-03-15', 'MASCULINO', 'ACTIVO'),
('1712345679', 'Maria',  'Gomez',   '1996-05-20', 'FEMENINO',  'ACTIVO'),
('1712345680', 'Pedro',  'Ramirez', '2004-01-10', 'MASCULINO', 'ACTIVO'),
('1712345681', 'Ana',    'Lopez',   '1998-07-22', 'FEMENINO',  'INACTIVO'),
('1712345682', 'Carlos', 'Ruiz',    '1991-08-05', 'MASCULINO', 'ACTIVO'),
('1718765439', 'Maria',  'Garcia',  '1985-10-20', 'FEMENINO',  'ACTIVO'),
('1709876542', 'Carlos', 'Lopez',   '1995-03-08', 'MASCULINO', 'ACTIVO'),
('1712345683', 'Ana',    'Clienta', '1998-07-22', 'FEMENINO',  'ACTIVO'),
('1712345691', 'Pedro',  'Usuario', '1992-03-15', 'MASCULINO', 'ACTIVO');

INSERT INTO Cuentas (Numero, ClienteId, Tipo, Saldo)
SELECT c.Numero, cl.Id, c.Tipo, 0
FROM (VALUES
    ROW('10000001', '1712345678', 'AHORROS'),
    ROW('10000002', '1712345679', 'AHORROS'),
    ROW('10000003', '1712345680', 'AHORROS'),
    ROW('10000004', '1712345681', 'AHORROS'),
    ROW('10000005', '1712345682', 'AHORROS'),
    ROW('10000006', '1718765439', 'AHORROS'),
    ROW('10000007', '1709876542', 'AHORROS'),
    ROW('10000008', '1712345683', 'AHORROS'),
    ROW('10000009', '1712345691', 'AHORROS'),
    ROW('10000010', '1712345678', 'CORRIENTE')
) AS c (Numero, Cedula, Tipo)
JOIN Clientes cl ON cl.Cedula = c.Cedula;

-- Juan Perez: depósitos promedio 1500, retiros promedio 250 (últimos 3 meses)
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000001', 'DEP', 1500.00, NOW(6) - INTERVAL 5 DAY),
('10000001', 'RET',  300.00, NOW(6) - INTERVAL 10 DAY),
('10000001', 'DEP', 1200.00, NOW(6) - INTERVAL 35 DAY),
('10000001', 'RET',  400.00, NOW(6) - INTERVAL 40 DAY),
('10000001', 'DEP', 1800.00, NOW(6) - INTERVAL 60 DAY),
('10000001', 'RET',  200.00, NOW(6) - INTERVAL 70 DAY),
('10000001', 'RET',  100.00, NOW(6) - INTERVAL 80 DAY),
('10000001', 'DEP', 1500.00, NOW(6) - INTERVAL 85 DAY),
('10000001', 'DEP', 3000.00, NOW(6) - INTERVAL 120 DAY),
('10000001', 'RET',  900.00, NOW(6) - INTERVAL 150 DAY);

-- Juan Perez, cuenta corriente: solo un depósito antiguo
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000010', 'DEP',  800.00, NOW(6) - INTERVAL 130 DAY);

-- Maria Gomez: depósitos promedio 600, retiros promedio 400
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000002', 'DEP',  600.00, NOW(6) - INTERVAL 8 DAY),
('10000002', 'RET',  400.00, NOW(6) - INTERVAL 12 DAY),
('10000002', 'DEP',  500.00, NOW(6) - INTERVAL 38 DAY),
('10000002', 'RET',  400.00, NOW(6) - INTERVAL 45 DAY),
('10000002', 'DEP',  700.00, NOW(6) - INTERVAL 68 DAY),
('10000002', 'DEP', 1000.00, NOW(6) - INTERVAL 130 DAY),
('10000002', 'RET',  200.00, NOW(6) - INTERVAL 140 DAY),
('10000002', 'DEP',  500.00, NOW(6) - INTERVAL 200 DAY);

-- Pedro Ramirez: movimientos normales, pero es hombre de 22 años
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000003', 'DEP',  800.00, NOW(6) - INTERVAL 3 DAY),
('10000003', 'RET',  200.00, NOW(6) - INTERVAL 15 DAY),
('10000003', 'DEP',  600.00, NOW(6) - INTERVAL 33 DAY),
('10000003', 'RET',  100.00, NOW(6) - INTERVAL 50 DAY),
('10000003', 'DEP',  700.00, NOW(6) - INTERVAL 63 DAY),
('10000003', 'DEP',  500.00, NOW(6) - INTERVAL 100 DAY),
('10000003', 'RET',   50.00, NOW(6) - INTERVAL 110 DAY),
('10000003', 'DEP',  300.00, NOW(6) - INTERVAL 170 DAY);

-- Ana Lopez: movimientos normales, pero está inactiva
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000004', 'DEP',  900.00, NOW(6) - INTERVAL 10 DAY),
('10000004', 'RET',  150.00, NOW(6) - INTERVAL 20 DAY),
('10000004', 'RET',  200.00, NOW(6) - INTERVAL 55 DAY),
('10000004', 'DEP',  700.00, NOW(6) - INTERVAL 75 DAY),
('10000004', 'DEP',  800.00, NOW(6) - INTERVAL 85 DAY),
('10000004', 'DEP', 1000.00, NOW(6) - INTERVAL 125 DAY),
('10000004', 'RET',  300.00, NOW(6) - INTERVAL 160 DAY);

-- Carlos Ruiz: movimientos normales, pero tiene un crédito ACTIVO
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000005', 'DEP', 1000.00, NOW(6) - INTERVAL 7 DAY),
('10000005', 'RET',  300.00, NOW(6) - INTERVAL 14 DAY),
('10000005', 'DEP',  900.00, NOW(6) - INTERVAL 37 DAY),
('10000005', 'RET',  250.00, NOW(6) - INTERVAL 44 DAY),
('10000005', 'DEP', 1100.00, NOW(6) - INTERVAL 67 DAY),
('10000005', 'DEP',  600.00, NOW(6) - INTERVAL 110 DAY),
('10000005', 'RET',  100.00, NOW(6) - INTERVAL 135 DAY),
('10000005', 'DEP',  700.00, NOW(6) - INTERVAL 175 DAY);

-- Maria Garcia: el último depósito fue hace 45 días
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000006', 'RET',  150.00, NOW(6) - INTERVAL 10 DAY),
('10000006', 'DEP',  900.00, NOW(6) - INTERVAL 45 DAY),
('10000006', 'RET',  200.00, NOW(6) - INTERVAL 55 DAY),
('10000006', 'DEP',  700.00, NOW(6) - INTERVAL 75 DAY),
('10000006', 'DEP', 1000.00, NOW(6) - INTERVAL 125 DAY);

-- Carlos Lopez: depósitos promedio 900, retiros promedio 200
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000007', 'DEP',  900.00, NOW(6) - INTERVAL 6 DAY),
('10000007', 'RET',  200.00, NOW(6) - INTERVAL 18 DAY),
('10000007', 'DEP',  800.00, NOW(6) - INTERVAL 40 DAY),
('10000007', 'RET',  200.00, NOW(6) - INTERVAL 52 DAY),
('10000007', 'DEP', 1000.00, NOW(6) - INTERVAL 72 DAY),
('10000007', 'DEP',  700.00, NOW(6) - INTERVAL 120 DAY);

-- Ana Clienta: depósitos promedio 1800, retiros promedio 300
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000008', 'DEP', 1800.00, NOW(6) - INTERVAL 4 DAY),
('10000008', 'RET',  300.00, NOW(6) - INTERVAL 16 DAY),
('10000008', 'DEP', 1600.00, NOW(6) - INTERVAL 36 DAY),
('10000008', 'RET',  300.00, NOW(6) - INTERVAL 48 DAY),
('10000008', 'DEP', 2000.00, NOW(6) - INTERVAL 66 DAY),
('10000008', 'DEP',  900.00, NOW(6) - INTERVAL 115 DAY);

-- Pedro Usuario: depósitos promedio 850, retiros promedio 250
INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha) VALUES
('10000009', 'DEP',  850.00, NOW(6) - INTERVAL 9 DAY),
('10000009', 'RET',  250.00, NOW(6) - INTERVAL 17 DAY),
('10000009', 'DEP',  800.00, NOW(6) - INTERVAL 39 DAY),
('10000009', 'RET',  250.00, NOW(6) - INTERVAL 50 DAY),
('10000009', 'DEP',  900.00, NOW(6) - INTERVAL 70 DAY),
('10000009', 'DEP',  600.00, NOW(6) - INTERVAL 140 DAY);

-- El saldo es la suma de los movimientos
UPDATE Cuentas c
JOIN (SELECT CuentaNumero, SUM(CASE Tipo WHEN 'DEP' THEN Monto ELSE -Monto END) AS Saldo
      FROM Movimientos GROUP BY CuentaNumero) m ON m.CuentaNumero = c.Numero
SET c.Saldo = m.Saldo;

-- Crédito activo de Carlos Ruiz: 450.00 a 6 meses al 16.5 % anual
SET @fecha = CURRENT_DATE - INTERVAL 20 DAY;
INSERT INTO Creditos (ClienteId, Monto, PlazoMeses, TasaAnual, FechaAprobacion, Estado)
SELECT Id, 450.00, 6, 16.50, @fecha, 'ACTIVO' FROM Clientes WHERE Cedula = '1712345682';
SET @credito = LAST_INSERT_ID();

INSERT INTO Amortizaciones (CreditoCodigo, NumeroCuota, ValorCuota, InteresPagado, CapitalPagado, Saldo, FechaPago)
SELECT @credito, c.Numero, 78.65, c.Interes, c.Capital, c.Saldo, @fecha + INTERVAL c.Numero MONTH
FROM (VALUES
    ROW(1, 6.19, 72.46, 377.54),
    ROW(2, 5.19, 73.46, 304.08),
    ROW(3, 4.18, 74.47, 229.61),
    ROW(4, 3.16, 75.49, 154.12),
    ROW(5, 2.12, 76.53, 77.59),
    ROW(6, 1.06, 77.59, 0.00)
) AS c (Numero, Interes, Capital, Saldo);
