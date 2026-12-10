EurekaBank - Grupo 03 - Base de datos en la nube (.NET)
=======================================================

Motor: SQL Server Express 2022 en AWS RDS (instancia grupo03-mssql)
Región: us-east-2 (Ohio). La RDS es privada: se llega por el túnel SSM a través de la EC2 grupo03-puente-bdd.
Conexión desde la PC (con el túnel abierto): 127.0.0.1,1434

La base eurekabank es UNA sola para TG.2.2 (SOAP) y TG.2.4 (REST): los dos servidores pueden
conectarse al mismo tiempo y ven los mismos datos. Los scripts de las dos carpetas son iguales;
se cargan una sola vez, desde cualquiera de los dos proyectos. Es independiente de la MySQL de Java.

Carpetas
  01. SCRIPTS
      01_crea_bd.sql             Crea la BD eurekabank y sus 10 tablas (la borra si ya existe).
      02_carga_datos.sql         Datos semilla: usuario MONSTER / MONSTER9 y las 6 cuentas.
      03_usuario_app.sql         Usuario 'eureka' que usa el servidor (solo SELECT, INSERT, UPDATE).
      04_consultas.sql           Consultas de verificación; no modifica datos.
      --- EurekaBank v2 .NET (idempotentes: se pueden volver a correr; sin DROP ni DELETE) ---
      05_roles_usuarios_cliente.sql  usuario.rol (ADMINISTRADOR o CAJERO), usuario ADMIN, cédula de 10 dígitos
                                 (chr_cliedni pasa a VARCHAR(10)), tabla usuario_cliente (BCrypt, intentos y
                                 bloqueo) y el cliente JUAN PEREZ (00023) con 4 cuentas.
      06_pagos_qr.sql            Tablas establecimientos (con cliente dueño), solicitudes_qr (cobros QR dinámicos)
                                 y pagos_qr; tipos 011/012; 3 comercios (uno inactivo), los dueños y cobros de
                                 prueba con token fijo en cada estado (pendiente, vencido, cancelado, pagado).
      07_agencias.sql            Tabla agencias: 6 activas en Quito, 1 inactiva y 2 con coordenadas inválidas.
      08_consultas_v2.sql        Verificación v2: 15 tablas, cuadre de saldos, pagos con sus movimientos 011/012,
                                 cobros por estado, roles, usuarios y agencias. Solo SELECT.
  02. EVIDENCIAS_AWS         Capturas de la RDS, el túnel, la conexión en DBeaver y las pruebas.

Carga inicial (una sola vez)
  1. Encender y abrir el túnel (desde PARCIAL2/BDD_NUBE_AWS):
       .\aws-bdd.ps1 encender sqlserver
       .\aws-bdd.ps1 tunel sqlserver       (dejar la ventana abierta)
  2. En la conexión "AWS SQL Server" de DBeaver (usuario admin de la RDS), con la base master seleccionada,
     ejecutar con Alt + X, en este orden: 01, 02 y 03. En RDS ya están cargados: NO volver a correr el 01.
     Antes de ejecutar el 03, cambiar 'cambiar_eureka' por la clave acordada en el grupo.
  3. Ejecutar 05, 06 y 07 (en ese orden). Necesitan el usuario admin: agregan columnas y tablas.
  4. Ejecutar 08_consultas_v2.sql: la consulta 2 debe mostrar ok_saldo = 1 y ok_contador = 1 en todas las
     cuentas, y la 3, ok_pago = 1 en todos los pagos.
  5. Al terminar el día: .\aws-bdd.ps1 apagar sqlserver  (además hay apagado automático a las 23:00).

Configuración del servidor: conexion.json (copiar de conexion.json.example; no se sube al repositorio)
  Data Source=127.0.0.1,1434;Initial Catalog=eurekabank;User ID=eureka;Password=<clave del script 03>;Encrypt=True;TrustServerCertificate=True
  En la EC2 la cadena va en la variable de entorno ConnectionStrings__Eureka (con el endpoint privado de RDS, puerto 1433).

Usuarios de prueba (clave MONSTER9)
  Empleados (tabla usuario): ADMIN (ADMINISTRADOR) y MONSTER (CAJERO).
  Clientes (tabla usuario_cliente): alan (00005), juanperez (00023, ejemplos del PDF), eric (00001), edgar (00007),
  maria (00025), pedro (inactivo); dueños de comercio: losandes (Supermercado Los Andes), laronda, elperno.
  Cobros de prueba: COBRO-PRUEBA-PENDIENTE (15.75 USD, se paga una vez), COBRO-PRUEBA-VENCIDO,
  COBRO-PRUEBA-CANCELADO, COBRO-PRUEBA-INACTIVO (comercio inactivo) y RONDA-PAGADO-1 a 4.

Desarrollo sin AWS
  SQL Server Express local con los scripts 01-03 y 05-07 (cambiando el nombre de la base si ya existe la de
  TG.1.2). Las evidencias se sacan SIEMPRE contra RDS.

Reiniciar los datos (antes de una ronda de pruebas o de la presentación)
  Volver a ejecutar 01, 02, 03, 05, 06 y 07. El 01 BORRA la base que usa todo el grupo:
  avisar antes en el grupo.
