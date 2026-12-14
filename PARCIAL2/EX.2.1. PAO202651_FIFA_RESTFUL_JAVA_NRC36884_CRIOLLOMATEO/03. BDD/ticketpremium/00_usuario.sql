-- =============================================================
-- TicketPremium - Script 00: usuario de la aplicación (con admin,
-- después de 01 y 02). Necesita DELETE para el CRUD de catálogos.
-- Cambiar la clave y usar la misma en db.properties del servidor.
-- =============================================================
CREATE USER IF NOT EXISTS 'tp_ticket_app'@'%' IDENTIFIED BY 'cambiar_ticket';
GRANT SELECT, INSERT, UPDATE, DELETE ON ticketpremiumdb.* TO 'tp_ticket_app'@'%';
