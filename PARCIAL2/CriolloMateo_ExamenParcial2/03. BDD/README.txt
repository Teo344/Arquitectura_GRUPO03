TicketPremium FIFA 2026 - Examen Parcial 2 (Mateo Criollo) - Bases de datos
============================================================================

Tres sistemas, tres bases separadas en AWS RDS MySQL 8.4 (grupo03-mysql):

  banco/          bancodb          Core bancario + módulo de crédito + pago QR
  fifa/           fifadb           Federación: partidos, localidades, asientos
  ticketpremium/  ticketpremiumdb  Comercializadora: catálogos, clientes, facturas
  originales/     scripts del enunciado (SQL Server), sin cambios

Conexión: abrir el túnel  .\aws-bdd.ps1 tunel mysql  (PARCIAL2/BDD_NUBE_AWS/GUIA.md)
y entrar con DBeaver a 127.0.0.1:3307 con el usuario admin.

Orden en cada carpeta (con admin):
  01_crea_bd.sql      borra y crea la base (solo la propia: bancodb, fifadb o ticketpremiumdb)
  02_carga_datos.sql  datos
  00_usuario.sql      usuario de la aplicación (tp_banco_app, tp_fifa_app, tp_ticket_app);
                      cambiar la clave antes de ejecutarlo y usar la misma en db.properties
  03_consultas.sql    comprobaciones

OJO: en la misma RDS hay bases de otros proyectos (eurekabank, banco, fifa, ticketpremium).
No usar nombres sin sufijo "db" ni los usuarios banco_app / fifa_app / ticketpremium_app.

Usuarios de TicketPremium (claves regeneradas, BCrypt):
  ADMIN    1712345675  monster@ticketpremium.com  Admin123*
  CLIENTE  resto de cédulas                       Cliente123*

Clientes de prueba del crédito (bancodb; fechas relativas al día de carga):
  1718765439 Maria Garcia   sujeto, máximo 2160.00
  1712345678 Juan Perez     sujeto, máximo 2700.00
  1712345679 Maria Gomez    sujeto, máximo 1440.00
  1712345682 Carlos Ruiz    sujeto, máximo  360.00
  1712345683 Ana Clienta    sujeto, máximo  180.00 (una compra normal lo excede)
  1709876542 Carlos Lopez   no: crédito activo
  1712345691 Pedro Usuario  no: sin depósito en el último mes
  1712345680 Pedro Ramirez  no: hombre menor de 25
  1712345681 Ana Lopez      no: cliente INACTIVO
  1712345675 (admin)        no existe en el banco
Las reglas dependen de la fecha: si se demuestra varias semanas después, recargar banco/02.

Cambios respecto a los scripts del enunciado (ver encabezado de cada 01_crea_bd.sql):
  - Traducidos a MySQL; partidos iguales en fifadb y ticketpremiumdb (lista de la FIFA)
  - Nombres corregidos: Canadá, Haití, Panamá
  - fifadb: Disponibilidad por localidad
  - ticketpremiumdb: coordenadas de estadios, reserva, estado de factura, crédito, QR, ocupante
  - bancodb: cuentas y movimientos de prueba, columnas de la amortización, tablas de pago QR
  - Partidos de junio-julio 2030: fechas proyectadas para la demo; no representan el calendario oficial, aún pendiente de FIFA. El servidor FIFA usa fecha de referencia 2030-06-13.
