-- =============================================================
-- FifaDB - Script 00: login y usuario de la aplicación (usr_fifa)
-- Ejecutar con un usuario sysadmin DESPUÉS de 01 y 02 (01 borra la base y con ella el usuario).
-- Antes de ejecutarlo, cambiar la clave 'cambiar_usr_fifa' por la acordada en el grupo y usar la misma en
-- 04. SERVIDOR/WS_FIFA_JAVA_REST/src/main/resources/db.properties (db.clave).
-- Permisos mínimos: SELECT, INSERT, UPDATE, DELETE.
-- =============================================================
USE [master];
GO
IF SUSER_ID(N'usr_fifa') IS NULL
    CREATE LOGIN [usr_fifa] WITH PASSWORD = N'cambiar_usr_fifa', CHECK_POLICY = OFF, DEFAULT_DATABASE = [FifaDB];
GO
USE [FifaDB];
GO
IF USER_ID(N'usr_fifa') IS NULL
    CREATE USER [usr_fifa] FOR LOGIN [usr_fifa];
GO
GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::[dbo] TO [usr_fifa];
GO
PRINT 'Usuario usr_fifa listo en FifaDB.';
GO
