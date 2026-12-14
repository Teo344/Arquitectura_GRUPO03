-- =============================================================
-- Core bancario - Script 00: usuario de la aplicación (con admin,
-- después de 01 y 02). Solo ve bancodb; no borra ni altera.
-- Cambiar la clave y usar la misma en db.properties del Core.
-- =============================================================
CREATE USER IF NOT EXISTS 'tp_banco_app'@'%' IDENTIFIED BY 'cambiar_banco';
GRANT SELECT, INSERT, UPDATE ON bancodb.* TO 'tp_banco_app'@'%';
