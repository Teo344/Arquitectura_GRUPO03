-- =============================================================
-- TicketPremium, Federación y Banco - Grupo 03 (NRC 36884)
-- Script 00: usuarios de los tres servidores
-- Motor: MySQL 8.4 o superior. Nube: AWS RDS grupo03-mysql
--
-- Orden: 00 -> fifa 01, 02 -> banco 01, 02, 03 -> ticketpremium 01, 02, 03
-- Nube: por el túnel SSM (127.0.0.1:3307), conectado como admin. Sirve igual en un MySQL local.
-- Las bases terminan en _pg21 y los usuarios empiezan con pg21_ para no tocar las de otros proyectos.
-- Son las claves de los db.properties.example: si se cambian aquí, cambiarlas en db.properties.
-- Host '%': en AWS la conexión llega desde la EC2 puente, no desde localhost.
-- =============================================================

CREATE USER IF NOT EXISTS 'pg21_fifa'@'%' IDENTIFIED BY 'cambiar_pg21_fifa';
CREATE USER IF NOT EXISTS 'pg21_banco'@'%' IDENTIFIED BY 'cambiar_pg21_banco';
CREATE USER IF NOT EXISTS 'pg21_ticket'@'%' IDENTIFIED BY 'cambiar_pg21_ticket';

-- Cada servidor solo lee y escribe datos, y solo en su base
GRANT SELECT, INSERT, UPDATE, DELETE ON fifa_pg21.* TO 'pg21_fifa'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON banco_pg21.* TO 'pg21_banco'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON ticketpremium_pg21.* TO 'pg21_ticket'@'%';
