-- =============================================================
-- EurekaBank - Grupo 03 (NRC 36884)
-- Script 03: usuario de la aplicación en AWS RDS SQL Server
--
-- Se ejecuta con el usuario admin de la RDS (conectado a master)
-- después de 01_crea_bd.sql y 02_carga_datos.sql, y cada vez que se
-- recrea la BD: el login se conserva, pero el usuario de la BD se
-- borra con ella. La RDS ya usa autenticación de SQL Server.
--
-- El servidor solo consulta, inserta movimientos y sesiones y
-- actualiza saldos: no necesita DELETE, DROP ni ALTER.
-- Cambiar la clave y usar la misma en conexion.config (SOAP) o
-- conexion.json (REST) del servidor.
-- La base la comparten TG.2.2 (SOAP) y TG.2.4 (REST): una sola clave.
-- =============================================================

USE master;
GO

IF SUSER_ID('eureka') IS NULL
    CREATE LOGIN eureka WITH PASSWORD = 'cambiar_eureka', CHECK_POLICY = OFF, DEFAULT_DATABASE = eurekabank;
GO

USE eurekabank;
GO

IF USER_ID('eureka') IS NULL
    CREATE USER eureka FOR LOGIN eureka;
GO

GRANT SELECT, INSERT, UPDATE ON SCHEMA::dbo TO eureka;
GO
