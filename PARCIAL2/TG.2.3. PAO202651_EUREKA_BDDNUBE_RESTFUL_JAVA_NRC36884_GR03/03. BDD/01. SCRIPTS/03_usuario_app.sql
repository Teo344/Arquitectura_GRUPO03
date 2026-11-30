-- =============================================================
-- EurekaBank - Grupo 03 (NRC 36884)
-- Script 03: usuario de la aplicación en AWS RDS MySQL
--
-- Se ejecuta con el usuario admin de la RDS después de
-- 01_crea_bd.sql y 02_carga_datos.sql.
--
-- Host '%' y no 'localhost': en AWS la conexión del servidor llega
-- a la RDS desde la EC2 puente (túnel SSM), no desde la misma máquina.
-- La RDS es privada y su grupo de seguridad solo acepta a la EC2.
--
-- El servidor solo consulta, inserta movimientos y sesiones y
-- actualiza saldos: no necesita DELETE, DROP ni ALTER.
-- Cambiar la clave y usar la misma en db.properties del servidor.
-- La base la comparten TG.2.1 (SOAP) y TG.2.3 (REST): una sola clave.
-- =============================================================

CREATE USER IF NOT EXISTS 'eureka'@'%' IDENTIFIED BY 'cambiar_eureka';

GRANT SELECT, INSERT, UPDATE ON eurekabank.* TO 'eureka'@'%';

FLUSH PRIVILEGES;
