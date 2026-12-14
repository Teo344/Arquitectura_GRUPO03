-- =============================================================
-- Core bancario - Script 02: datos de bancodb
-- Los movimientos usan fechas relativas a hoy, así las reglas de crédito
-- se cumplen el día que se cargue el script. Un cliente por caso:
--   1718765439 Maria Garcia   sujeto; monto máx (1500-300)*0.30*6 = 2160.00
--   1712345678 Juan Perez     sujeto; (2000-500)*0.30*6 = 2700.00
--   1712345679 Maria Gomez    sujeto; (1000-200)*0.30*6 = 1440.00
--   1712345682 Carlos Ruiz    sujeto; (800-600)*0.30*6  = 360.00
--   1712345683 Ana Clienta    sujeto; (400-300)*0.30*6  = 180.00 (la compra excede el monto)
--   1709876542 Carlos Lopez   NO: tiene un crédito activo
--   1712345691 Pedro Usuario  NO: sin depósitos en el último mes
--   1712345680 Pedro Ramirez  NO: hombre menor de 25 años (2004)
--   1712345681 Ana Lopez      NO: cliente INACTIVO
--   1712345675 (admin de TicketPremium) no existe en el banco
-- =============================================================
USE bancodb;

INSERT INTO Clientes (Cedula, Nombre, Apellido, FechaNacimiento, Genero, Estado) VALUES
('1712345678', 'Juan',   'Perez',   '1981-03-15', 'MASCULINO', 'ACTIVO'),
('1712345679', 'Maria',  'Gomez',   '1996-05-20', 'FEMENINO',  'ACTIVO'),
('1712345680', 'Pedro',  'Ramirez', '2004-01-10', 'MASCULINO', 'ACTIVO'),
('1712345681', 'Ana',    'Lopez',   '1998-07-22', 'FEMENINO',  'INACTIVO'),
('1712345682', 'Carlos', 'Ruiz',    '1991-08-05', 'MASCULINO', 'ACTIVO'),
('1718765439', 'Maria',  'Garcia',  '1985-10-20', 'FEMENINO',  'ACTIVO'),
('1709876542', 'Carlos', 'Lopez',   '1995-03-08', 'MASCULINO', 'ACTIVO'),
('1712345683', 'Ana',    'Clienta', '1998-07-22', 'FEMENINO',  'ACTIVO'),
('1712345691', 'Pedro',  'Usuario', '1992-03-15', 'MASCULINO', 'ACTIVO'),
('1790012345001', 'TicketPremium', 'S.A.', '2010-01-01', 'EMPRESA', 'ACTIVO');

-- Una cuenta de ahorros por cliente: 21000000 + últimos 2 dígitos de la cédula
INSERT INTO Cuentas (Numero, ClienteId, Tipo, Saldo)
SELECT CONCAT('2100000', RIGHT(Cedula, 3)), Id, IF(Genero = 'EMPRESA', 'CORRIENTE', 'AHORROS'),
       CASE Cedula
           WHEN '1712345678' THEN 10000.00 WHEN '1712345679' THEN 4000.00 WHEN '1712345680' THEN 2500.00
           WHEN '1712345681' THEN 500.00   WHEN '1712345682' THEN 1200.00 WHEN '1718765439' THEN 8000.00
           WHEN '1709876542' THEN 3000.00  WHEN '1712345683' THEN 1500.00 WHEN '1712345691' THEN 2000.00
           ELSE 0.00 END
FROM Clientes;

INSERT INTO Establecimientos (Codigo, Nombre, CuentaNumero)
SELECT 'TICKETPREMIUM', 'TicketPremium S.A.', CONCAT('2100000', RIGHT(Cedula, 3)) FROM Clientes WHERE Cedula = '1790012345001';

-- Movimientos: (cédula, tipo, monto, hace cuántos días)
CREATE TEMPORARY TABLE TmpMov (Cedula VARCHAR(20), Tipo VARCHAR(20), Monto DECIMAL(18,2), Dias INT);
INSERT INTO TmpMov VALUES
('1718765439','DEPOSITO',1500,5), ('1718765439','DEPOSITO',1500,35), ('1718765439','DEPOSITO',1500,65),
('1718765439','RETIRO',300,10),   ('1718765439','RETIRO',300,40),    ('1718765439','RETIRO',300,70),
('1712345678','DEPOSITO',2000,3), ('1712345678','DEPOSITO',2000,33), ('1712345678','DEPOSITO',2000,63),
('1712345678','RETIRO',500,8),    ('1712345678','RETIRO',500,38),    ('1712345678','RETIRO',500,68),
('1712345679','DEPOSITO',1000,7), ('1712345679','DEPOSITO',1000,37), ('1712345679','DEPOSITO',1000,67),
('1712345679','RETIRO',200,12),   ('1712345679','RETIRO',200,42),    ('1712345679','RETIRO',200,72),
('1712345682','DEPOSITO',800,2),  ('1712345682','DEPOSITO',800,32),  ('1712345682','DEPOSITO',800,62),
('1712345682','RETIRO',600,6),    ('1712345682','RETIRO',600,36),    ('1712345682','RETIRO',600,66),
('1712345683','DEPOSITO',400,4),  ('1712345683','DEPOSITO',400,34),  ('1712345683','DEPOSITO',400,64),
('1712345683','RETIRO',300,9),    ('1712345683','RETIRO',300,39),    ('1712345683','RETIRO',300,69),
('1709876542','DEPOSITO',1200,5), ('1709876542','DEPOSITO',1200,35), ('1709876542','DEPOSITO',1200,65),
('1709876542','RETIRO',200,10),   ('1709876542','RETIRO',200,40),    ('1709876542','RETIRO',200,70),
('1712345691','DEPOSITO',1000,45),('1712345691','DEPOSITO',1000,75), ('1712345691','RETIRO',100,50),
('1712345680','DEPOSITO',900,5),  ('1712345680','DEPOSITO',900,35),  ('1712345680','DEPOSITO',900,65),
('1712345680','RETIRO',100,10),   ('1712345680','RETIRO',100,40),    ('1712345680','RETIRO',100,70),
('1712345681','DEPOSITO',300,5),  ('1712345681','RETIRO',100,20);

INSERT INTO Movimientos (CuentaNumero, Tipo, Monto, Fecha)
SELECT CONCAT('2100000', RIGHT(t.Cedula, 3)), t.Tipo, t.Monto,
       TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL t.Dias DAY), '10:00:00')
FROM TmpMov t ORDER BY t.Dias DESC;
DROP TEMPORARY TABLE TmpMov;

-- Crédito activo de Carlos Lopez: 600.00 a 6 meses, aprobado hace 2 meses, con su tabla
INSERT INTO Creditos (ClienteId, Monto, PlazoMeses, TasaAnual, FechaAprobacion, Estado, Referencia)
SELECT Id, 600.00, 6, 16.50, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), '11:00:00'), 'ACTIVO', 'CARGA-INICIAL'
FROM Clientes WHERE Cedula = '1709876542';

SET @credito = LAST_INSERT_ID();
SET @i = 0.165 / 12;
SET @cuota = ROUND(600.00 * @i / (1 - POW(1 + @i, -6)), 2);
INSERT INTO Amortizaciones (CreditoCodigo, NumeroCuota, ValorCuota, Interes, Capital, Saldo, FechaPago)
WITH RECURSIVE Tabla (N, Interes, Capital, Saldo) AS (
    SELECT 0, CAST(0 AS DECIMAL(18,2)), CAST(0 AS DECIMAL(18,2)), CAST(600.00 AS DECIMAL(18,2))
    UNION ALL
    SELECT N + 1,
           ROUND(Saldo * @i, 2),
           IF(N + 1 = 6, Saldo, @cuota - ROUND(Saldo * @i, 2)),
           IF(N + 1 = 6, 0, Saldo - (@cuota - ROUND(Saldo * @i, 2)))
    FROM Tabla WHERE N < 6)
SELECT @credito, N, Interes + Capital, Interes, Capital, Saldo,
       DATE_ADD(DATE_SUB(CURDATE(), INTERVAL 2 MONTH), INTERVAL N MONTH)
FROM Tabla WHERE N > 0;
