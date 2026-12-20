-- =============================================================
-- BancoDB - Script 00: login y usuario de la aplicación (usr_banco)
-- Ejecutar con un usuario sysadmin DESPUÉS de 01 y 02 (01 borra la base y con ella el usuario).
-- Antes de ejecutarlo, cambiar la clave 'cambiar_usr_banco' por la acordada en el grupo y usar la misma en
-- 04. SERVIDOR/WS_BANCO_JAVA_REST/src/main/resources/db.properties (db.clave).
-- Permisos mínimos: SELECT, INSERT, UPDATE.
-- =============================================================
USE [master];
GO
IF SUSER_ID(N'usr_banco') IS NULL
    CREATE LOGIN [usr_banco] WITH PASSWORD = N'cambiar_usr_banco', CHECK_POLICY = OFF, DEFAULT_DATABASE = [BancoDB];
GO
USE [BancoDB];
GO
IF USER_ID(N'usr_banco') IS NULL
    CREATE USER [usr_banco] FOR LOGIN [usr_banco];
GO
GRANT SELECT, INSERT, UPDATE ON SCHEMA::[dbo] TO [usr_banco];
GO
PRINT 'Usuario usr_banco listo en BancoDB.';
GO
