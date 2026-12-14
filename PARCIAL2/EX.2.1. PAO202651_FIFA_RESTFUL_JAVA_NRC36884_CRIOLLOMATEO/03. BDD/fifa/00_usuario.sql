-- =============================================================
-- FIFA - Script 00: usuario de la aplicación (se ejecuta con admin
-- después de 01 y 02). Solo ve fifadb y no puede borrar ni alterar.
-- Cambiar la clave y usar la misma en db.properties del servidor FIFA.
-- =============================================================
CREATE USER IF NOT EXISTS 'tp_fifa_app'@'%' IDENTIFIED BY 'cambiar_fifa';
GRANT SELECT, INSERT, UPDATE ON fifadb.* TO 'tp_fifa_app'@'%';
