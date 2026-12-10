-- =====================================================================================
-- EurekaBank v2 .NET (TG.2.2 SOAP / TG.2.4 REST, BD en la nube) - Consultas de verificación
-- Solo SELECT: no modifica datos. Se ejecuta en AWS RDS (túnel 127.0.0.1,1434) para las
-- evidencias, antes y después de las pruebas. Complementa 04_consultas.sql con las 5 tablas
-- nuevas (usuario_cliente, establecimientos, solicitudes_qr, pagos_qr y agencias).
-- =====================================================================================
USE eurekabank;
GO

-- -------------------------------------------------------------------------------------
-- 1. Conteo de las 15 tablas (base recién cargada: moneda 2, tipomovimiento 12, sucursal 7,
--    empleado 17, usuario 14, cliente 25, cuenta 14, usuario_cliente 9, establecimientos 3,
--    solicitudes_qr 8, pagos_qr 4, agencias 9; asignado, logsession y movimiento crecen con el uso).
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
UNION ALL SELECT 'solicitudes_qr', COUNT(*) FROM solicitudes_qr
UNION ALL SELECT 'pagos_qr', COUNT(*) FROM pagos_qr
UNION ALL SELECT 'agencias', COUNT(*) FROM agencias;
GO

-- -------------------------------------------------------------------------------------
-- 2. Cuadre de TODAS las cuentas: saldo = suma de movimientos (INGRESO suma, SALIDA resta) y
--    contador = número del último movimiento. ok_saldo y ok_contador deben ser 1 en todas.
-- -------------------------------------------------------------------------------------
SELECT x.cuenta, x.saldo, x.saldo_calculado, x.contador, x.ultimo_movimiento,
       CASE WHEN x.saldo = x.saldo_calculado THEN 1 ELSE 0 END AS ok_saldo,
       CASE WHEN x.contador = x.ultimo_movimiento THEN 1 ELSE 0 END AS ok_contador
FROM (
    SELECT c.chr_cuencodigo AS cuenta, c.dec_cuensaldo AS saldo, c.int_cuencontmov AS contador,
           COALESCE(SUM(CASE t.vch_tipoaccion WHEN 'INGRESO' THEN mv.dec_moviimporte
                        ELSE -mv.dec_moviimporte END), 0) AS saldo_calculado,
           COALESCE(MAX(mv.int_movinumero), 0) AS ultimo_movimiento
    FROM cuenta c
    LEFT JOIN movimiento mv    ON mv.chr_cuencodigo = c.chr_cuencodigo
    LEFT JOIN tipomovimiento t ON t.chr_tipocodigo  = mv.chr_tipocodigo
    GROUP BY c.chr_cuencodigo, c.dec_cuensaldo, c.int_cuencontmov
) x
ORDER BY x.cuenta;
GO

-- -------------------------------------------------------------------------------------
-- 3. Pagos con QR y su trazabilidad: cada pago tiene su débito 011 en la cuenta origen y su
--    crédito 012 en la cuenta del comercio por el mismo importe, y su cobro está PAGADO.
-- -------------------------------------------------------------------------------------
SELECT p.referencia, s.token_qr, p.importe, p.moneda, s.estado AS estado_cobro,
       d.chr_tipocodigo AS tipo_debito, d.dec_moviimporte AS importe_debito,
       c.chr_tipocodigo AS tipo_credito, c.dec_moviimporte AS importe_credito,
       CASE WHEN d.dec_moviimporte = p.importe AND c.dec_moviimporte = p.importe
                 AND d.chr_tipocodigo = '011' AND c.chr_tipocodigo = '012' AND s.estado = 'PAGADO'
            THEN 1 ELSE 0 END AS ok_pago
FROM pagos_qr p
JOIN solicitudes_qr s  ON s.id_solicitud = p.id_solicitud
LEFT JOIN movimiento d ON d.chr_cuencodigo = p.cuenta_origen  AND d.int_movinumero = p.mov_debito
LEFT JOIN movimiento c ON c.chr_cuencodigo = p.cuenta_destino AND c.int_movinumero = p.mov_credito
ORDER BY p.id_pago;
GO

-- -------------------------------------------------------------------------------------
-- 4. Cobros por comercio y estado (EXPIRADO se calcula: PENDIENTE con fecha_expiracion pasada).
--    Ningún cobro PAGADO puede quedar sin su pago, ni un pago sin su cobro PAGADO.
-- -------------------------------------------------------------------------------------
SELECT e.nombre AS comercio, e.estado AS estado_comercio,
       CASE WHEN s.estado = 'PENDIENTE' AND s.fecha_expiracion < GETDATE() THEN 'EXPIRADO' ELSE s.estado END AS estado,
       COUNT(*) AS cobros, SUM(s.importe) AS total
FROM solicitudes_qr s JOIN establecimientos e ON e.id_establecimiento = s.id_establecimiento
GROUP BY e.nombre, e.estado,
         CASE WHEN s.estado = 'PENDIENTE' AND s.fecha_expiracion < GETDATE() THEN 'EXPIRADO' ELSE s.estado END
ORDER BY e.nombre, estado;

SELECT COUNT(*) AS cobros_pagados_sin_pago
FROM solicitudes_qr s WHERE s.estado = 'PAGADO' AND NOT EXISTS (SELECT 1 FROM pagos_qr p WHERE p.id_solicitud = s.id_solicitud);
GO

-- -------------------------------------------------------------------------------------
-- 5. Empleados con su rol y usuarios de la banca en línea (sin mostrar el hash).
-- -------------------------------------------------------------------------------------
SELECT u.vch_emplusuario AS usuario, u.rol, u.vch_emplestado AS estado, u.chr_emplcodigo AS empleado
FROM usuario u ORDER BY u.rol, u.vch_emplusuario;

SELECT u.username, u.activo, u.intentos_fallidos, u.bloqueado_hasta, u.codigo_cliente,
       c.vch_clienombre + ' ' + c.vch_cliepaterno AS nombre, u.ultimo_acceso
FROM usuario_cliente u JOIN cliente c ON c.chr_cliecodigo = u.codigo_cliente
ORDER BY u.codigo_cliente;
GO

-- -------------------------------------------------------------------------------------
-- 6. Agencias y validez de sus coordenadas (las inválidas no se muestran).
-- -------------------------------------------------------------------------------------
SELECT codigo, nombre, estado, latitud, longitud,
       CASE WHEN ABS(latitud) <= 90 AND ABS(longitud) <= 180 AND NOT (latitud = 0 AND longitud = 0)
            THEN 1 ELSE 0 END AS coordenadas_validas
FROM agencias ORDER BY codigo;
GO
