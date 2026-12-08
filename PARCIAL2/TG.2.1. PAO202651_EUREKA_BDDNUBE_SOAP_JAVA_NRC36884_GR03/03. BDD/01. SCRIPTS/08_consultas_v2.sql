-- =====================================================================================
-- EurekaBank v2 (TG.2.1 SOAP / TG.2.3 REST, BD en la nube) - Consultas de verificación
-- Solo SELECT: no modifica datos. Se puede ejecutar en AWS RDS (túnel 127.0.0.1:3307) para las
-- evidencias, antes y después de las pruebas. Complementa 04_consultas.sql con las 5 tablas
-- nuevas (usuario_cliente, establecimientos, codigos_qr, pagos y agencias).
-- =====================================================================================
USE eurekabank;

-- -------------------------------------------------------------------------------------
-- 1. Conteo de las 15 tablas (base recién cargada: moneda 2, tipomovimiento 12, sucursal 7,
--    empleado 16, usuario 13, cliente 25, cuenta 14, usuario_cliente 10, establecimientos 3,
--    codigos_qr 6, pagos 4, agencias 9; asignado, logsession y movimiento crecen con el uso).
-- -------------------------------------------------------------------------------------
SELECT 'moneda' AS tabla, COUNT(*) AS registros FROM moneda
UNION ALL SELECT 'tipomovimiento', COUNT(*) FROM tipomovimiento
UNION ALL SELECT 'sucursal', COUNT(*) FROM sucursal
UNION ALL SELECT 'empleado', COUNT(*) FROM empleado
UNION ALL SELECT 'usuario', COUNT(*) FROM usuario
UNION ALL SELECT 'asignado', COUNT(*) FROM asignado
UNION ALL SELECT 'logsession', COUNT(*) FROM logsession
UNION ALL SELECT 'cliente', COUNT(*) FROM cliente
UNION ALL SELECT 'cuenta', COUNT(*) FROM cuenta
UNION ALL SELECT 'movimiento', COUNT(*) FROM movimiento
UNION ALL SELECT 'usuario_cliente', COUNT(*) FROM usuario_cliente
UNION ALL SELECT 'establecimientos', COUNT(*) FROM establecimientos
UNION ALL SELECT 'codigos_qr', COUNT(*) FROM codigos_qr
UNION ALL SELECT 'pagos', COUNT(*) FROM pagos
UNION ALL SELECT 'agencias', COUNT(*) FROM agencias;

-- -------------------------------------------------------------------------------------
-- 2. Cuadre de TODAS las cuentas: saldo = suma de movimientos (INGRESO suma, SALIDA resta) y
--    contador = número del último movimiento. ok_saldo y ok_contador deben ser 1 en todas.
-- -------------------------------------------------------------------------------------
SELECT c.chr_cuencodigo                                     AS cuenta,
       c.dec_cuensaldo                                      AS saldo,
       COALESCE(SUM(CASE t.vch_tipoaccion WHEN 'INGRESO' THEN mv.dec_moviimporte
                    ELSE -mv.dec_moviimporte END), 0)       AS saldo_calculado,
       c.int_cuencontmov                                    AS contador,
       COALESCE(MAX(mv.int_movinumero), 0)                  AS ultimo_movimiento,
       c.dec_cuensaldo = COALESCE(SUM(CASE t.vch_tipoaccion WHEN 'INGRESO' THEN mv.dec_moviimporte
                    ELSE -mv.dec_moviimporte END), 0)       AS ok_saldo,
       c.int_cuencontmov = COALESCE(MAX(mv.int_movinumero), 0) AS ok_contador
FROM cuenta c
LEFT JOIN movimiento mv    ON mv.chr_cuencodigo = c.chr_cuencodigo
LEFT JOIN tipomovimiento t ON t.chr_tipocodigo  = mv.chr_tipocodigo
GROUP BY c.chr_cuencodigo, c.dec_cuensaldo, c.int_cuencontmov
ORDER BY c.chr_cuencodigo;

-- -------------------------------------------------------------------------------------
-- 3. Pagos con QR (las columnas que pide el taller) y su trazabilidad: cada pago COMPLETADO
--    tiene su débito 011 en la cuenta origen y su crédito 012 en la cuenta del comercio.
-- -------------------------------------------------------------------------------------
SELECT id_pago, referencia, importe, moneda, estado, fecha_pago FROM pagos ORDER BY id_pago;

SELECT p.referencia, p.importe,
       d.chr_tipocodigo AS tipo_debito,  d.dec_moviimporte AS importe_debito,
       c.chr_tipocodigo AS tipo_credito, c.dec_moviimporte AS importe_credito,
       (d.dec_moviimporte = p.importe AND c.dec_moviimporte = p.importe) AS ok_movimientos
FROM pagos p
JOIN establecimientos e ON e.id_establecimiento = p.id_establecimiento
LEFT JOIN movimiento d ON d.chr_cuencodigo = p.cuenta_origen    AND d.int_movinumero = p.mov_debito
LEFT JOIN movimiento c ON c.chr_cuencodigo = e.cuenta_receptora AND c.int_movinumero = p.mov_credito
WHERE p.estado = 'COMPLETADO'
ORDER BY p.id_pago;

-- -------------------------------------------------------------------------------------
-- 4. Cobros por comercio (lo que muestra la operación cobrosRecibidos).
-- -------------------------------------------------------------------------------------
SELECT e.nombre AS comercio, e.estado, e.cuenta_receptora,
       COUNT(p.id_pago) AS cobros, COALESCE(SUM(p.importe), 0) AS total
FROM establecimientos e
LEFT JOIN pagos p ON p.id_establecimiento = e.id_establecimiento AND p.estado = 'COMPLETADO'
GROUP BY e.id_establecimiento, e.nombre, e.estado, e.cuenta_receptora
ORDER BY e.nombre;

-- -------------------------------------------------------------------------------------
-- 5. Códigos QR y su vigencia.
-- -------------------------------------------------------------------------------------
SELECT q.id_qr, e.nombre AS comercio, q.token, q.estado, q.fecha_expiracion,
       (q.fecha_expiracion IS NOT NULL AND q.fecha_expiracion < NOW()) AS expirado
FROM codigos_qr q JOIN establecimientos e ON e.id_establecimiento = q.id_establecimiento
ORDER BY q.id_qr;

-- -------------------------------------------------------------------------------------
-- 6. Usuarios de la banca en línea (sin mostrar el hash) y su último acceso.
-- -------------------------------------------------------------------------------------
SELECT u.username, u.rol, u.activo, u.codigo_cliente,
       CONCAT(c.vch_clienombre, ' ', c.vch_cliepaterno) AS nombre, u.ultimo_acceso
FROM usuario_cliente u JOIN cliente c ON c.chr_cliecodigo = u.codigo_cliente
ORDER BY u.codigo_cliente;

-- -------------------------------------------------------------------------------------
-- 7. Agencias y validez de sus coordenadas (las inválidas no se muestran a los clientes).
-- -------------------------------------------------------------------------------------
SELECT codigo, nombre, estado, latitud, longitud,
       (ABS(latitud) <= 90 AND ABS(longitud) <= 180 AND NOT (latitud = 0 AND longitud = 0)) AS coordenadas_validas
FROM agencias ORDER BY codigo;
