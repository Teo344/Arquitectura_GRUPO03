-- =============================================================
-- TicketPremiumDB - Script 00: login y usuario de la aplicación (usr_ticket)
-- Ejecutar con un usuario sysadmin DESPUÉS de 01 y 02 (01 borra la base y con ella el usuario).
-- Antes de ejecutarlo, cambiar la clave 'cambiar_usr_ticket' por la acordada en el grupo y usar la misma en
-- 04. SERVIDOR/WS_TICKETPREMIUM_JAVA_REST/src/main/resources/db.properties (db.clave).
-- Permisos mínimos: SELECT, INSERT, UPDATE, DELETE.
-- =============================================================
USE [master];
GO
IF SUSER_ID(N'usr_ticket') IS NULL
    CREATE LOGIN [usr_ticket] WITH PASSWORD = N'cambiar_usr_ticket', CHECK_POLICY = OFF, DEFAULT_DATABASE = [TicketPremiumDB];
GO
USE [TicketPremiumDB];
GO
IF USER_ID(N'usr_ticket') IS NULL
    CREATE USER [usr_ticket] FOR LOGIN [usr_ticket];
GO
GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::[dbo] TO [usr_ticket];
GO
PRINT 'Usuario usr_ticket listo en TicketPremiumDB.';
GO
