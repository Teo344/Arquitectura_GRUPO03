-- FIFA - Script 03: comprobaciones después de la carga
USE fifadb;
SELECT COUNT(*) AS partidos FROM PartidosFutbol;                  -- 104
SELECT COUNT(*) AS localidades FROM LocalidadesPartido;           -- 520
SELECT COUNT(*) AS asientos FROM Asientos;                        -- 23920
-- Disponibilidad coincide con los asientos libres de cada localidad (0 filas = correcto)
SELECT lp.Codigo, lp.Disponibilidad, COUNT(a.CodigoAsiento) AS libres
FROM LocalidadesPartido lp LEFT JOIN Asientos a ON a.LocalidadPartidoCodigo = lp.Codigo AND a.Estado = 'LIBRE'
GROUP BY lp.Codigo, lp.Disponibilidad HAVING lp.Disponibilidad <> libres;
-- Servicio 3: partidos disponibles (fecha >= referencia; proyección de demo 2030-06-13)
SELECT Codigo, EquipoLocal, EquipoVisitante, FechaHora FROM PartidosFutbol
WHERE FechaHora >= '2030-06-13' ORDER BY FechaHora LIMIT 5;
-- Servicio 4: localidades con disponibilidad de un partido
SELECT Codigo, Descripcion, Disponibilidad, PrecioBase FROM LocalidadesPartido
WHERE PartidoCodigo = 'PAR-045' AND Disponibilidad > 0;
