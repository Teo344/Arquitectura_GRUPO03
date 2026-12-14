-- TicketPremium - Script 03: comprobaciones después de la carga
USE ticketpremiumdb;
SELECT (SELECT COUNT(*) FROM Paises) paises, (SELECT COUNT(*) FROM Estadios) estadios,
       (SELECT COUNT(*) FROM Localidades) localidades, (SELECT COUNT(*) FROM Partidos) partidos,
       (SELECT COUNT(*) FROM Asientos) asientos, (SELECT COUNT(*) FROM Clientes) clientes;   -- 3 16 80 104 23920 10
-- Cada asiento pertenece a una localidad del estadio de su partido (0 filas = correcto)
SELECT a.Codigo FROM Asientos a JOIN Partidos p ON p.Codigo = a.PartidoCodigo
JOIN Localidades l ON l.Codigo = a.LocalidadCodigo WHERE l.EstadioCodigo <> p.EstadioCodigo LIMIT 5;
-- Reporte "Resumen de ventas de un partido" (la misma consulta que usa el servidor)
SELECT l.Descripcion AS localidad, COUNT(d.Id) AS vendidos, COALESCE(SUM(d.PrecioUnitario), 0) AS recaudado
FROM Localidades l
JOIN Asientos a ON a.LocalidadCodigo = l.Codigo AND a.PartidoCodigo = 'PAR-045'
LEFT JOIN (DetallesFactura d JOIN Facturas f ON f.Numero = d.FacturaNumero AND f.Estado = 'EMITIDA')
       ON d.AsientoCodigo = a.Codigo
GROUP BY l.Codigo, l.Descripcion ORDER BY l.Codigo;
