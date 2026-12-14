-- Core bancario - Script 03: comprobaciones (mismas reglas que usa el servidor)
USE bancodb;
SELECT (SELECT COUNT(*) FROM Clientes) clientes, (SELECT COUNT(*) FROM Cuentas) cuentas,
       (SELECT COUNT(*) FROM Movimientos) movimientos, (SELECT COUNT(*) FROM Creditos) creditos,
       (SELECT COUNT(*) FROM Amortizaciones) cuotas;   -- 10 10 47 1 6

-- Sujeto de crédito: reglas 1 a 4 y monto máximo de cada cliente
SELECT c.Cedula, c.Nombre, c.Apellido,
       c.Estado = 'ACTIVO' AS es_cliente,
       EXISTS (SELECT 1 FROM Movimientos m JOIN Cuentas cu ON cu.Numero = m.CuentaNumero
               WHERE cu.ClienteId = c.Id AND m.Tipo = 'DEPOSITO'
                 AND m.Fecha >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH)) AS deposito_ult_mes,
       c.Genero = 'MASCULINO' AND TIMESTAMPDIFF(YEAR, c.FechaNacimiento, CURDATE()) < 25 AS hombre_menor_25,
       EXISTS (SELECT 1 FROM Creditos cr WHERE cr.ClienteId = c.Id AND cr.Estado = 'ACTIVO') AS credito_activo,
       ROUND(GREATEST(
           (SELECT COALESCE(AVG(CASE WHEN m.Tipo = 'DEPOSITO' THEN m.Monto END), 0)
                 - COALESCE(AVG(CASE WHEN m.Tipo = 'RETIRO' THEN m.Monto END), 0)
            FROM Movimientos m JOIN Cuentas cu ON cu.Numero = m.CuentaNumero
            WHERE cu.ClienteId = c.Id AND m.Fecha >= DATE_SUB(CURDATE(), INTERVAL 3 MONTH)), 0) * 0.30 * 6, 2) AS monto_maximo
FROM Clientes c WHERE c.Genero <> 'EMPRESA' ORDER BY c.Cedula;

-- Tabla de amortización del crédito de carga (la cuota 6 deja saldo 0.00)
SELECT NumeroCuota, ValorCuota, Interes, Capital, Saldo, FechaPago FROM Amortizaciones ORDER BY NumeroCuota;
