EurekaBank - Grupo 03 - Base de datos en la nube
================================================

Motor: MySQL 8.4 en AWS RDS (instancia grupo03-mysql)
Región: us-east-2 (Ohio). La RDS es privada: se llega por el túnel SSM a través de la EC2 grupo03-puente-bdd.
Conexión desde la PC (con el túnel abierto): 127.0.0.1:3307

La base eurekabank es UNA sola para TG.2.1 (SOAP) y TG.2.3 (REST): los dos servidores pueden
conectarse al mismo tiempo y ven los mismos datos. Los scripts de las dos carpetas son iguales;
se cargan una sola vez, desde cualquiera de los dos proyectos.

Carpetas
  01. SCRIPTS
      01_crea_bd.sql          Crea la BD eurekabank y sus 10 tablas (la borra si ya existe).
      02_carga_datos.sql      Datos semilla: usuario MONSTER / MONSTER9 y las 6 cuentas.
      03_usuario_app.sql      Usuario 'eureka' que usa el servidor (solo SELECT, INSERT, UPDATE).
      04_consultas.sql        Consultas de verificación; no modifica datos.
      --- EurekaBank v2 (mismo contenido que los scripts 10, 11 y 12 del Taller 2.3; idempotentes) ---
      05_usuarios_cliente.sql Tabla usuario_cliente (banca en línea, BCrypt) + cliente JUAN PEREZ (00023)
                              con los datos de los ejemplos del PDF. Clave de todos: MONSTER9.
      06_pagos_qr.sql         Tablas establecimientos, codigos_qr y pagos; tipos 011/012; 3 comercios
                              (uno inactivo y otro con 4 cobros), 6 QR de prueba y sus usuarios.
      07_agencias.sql         Tabla agencias: 6 activas en Quito, 1 inactiva y 2 con coordenadas inválidas.
      08_consultas_v2.sql     Verificación v2: conteo de las 15 tablas, cuadre de saldos, pagos con sus
                              movimientos 011/012, cobros por comercio, QR, usuarios y agencias. Solo SELECT.
  02. EVIDENCIAS_AWS       Capturas de la RDS, el túnel y la conexión en DBeaver.

Carga inicial (una sola vez)
  1. Encender y abrir el túnel (desde PARCIAL2/BDD_NUBE_AWS):
       .\aws-bdd.ps1 encender mysql
       .\aws-bdd.ps1 tunel mysql       (dejar la ventana abierta)
  2. En la conexión "AWS MySQL" de DBeaver,
     ejecutar con Alt + X, en este orden: 01, 02 y 03.
     Antes de ejecutar el 03, cambiar 'cambiar_eureka' por la clave acordada en el grupo.
  3. Ejecutar 05, 06 y 07 (en RDS ya están cargados como 10, 11 y 12 del taller: correrlos de nuevo no
     cambia nada).
  4. Ejecutar 08_consultas_v2.sql: la consulta 2 debe mostrar ok_saldo = 1 y ok_contador = 1 en todas las
     cuentas, y la 3, ok_movimientos = 1 en todos los pagos.
  5. Al terminar el día: .\aws-bdd.ps1 apagar mysql  (además hay apagado automático a las 23:00).

Configuración del servidor: db.properties (copiar de db.properties.example)
  db.url=jdbc:mysql://127.0.0.1:3307/eurekabank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Guayaquil
  db.usuario=eureka
  db.clave=<clave del script 03>
  El archivo real no se sube al repositorio (.gitignore); solo el .example.

Usuarios de prueba (clave MONSTER9)
  Cajero (tabla usuario): MONSTER.
  Clientes (tabla usuario_cliente): alan (00005), juan (00023, ejemplos del PDF), eric (00001), edgar (00007),
  maria (00025), pedro (inactivo); dueños de comercio: losandes, laronda, elperno.

Reiniciar los datos (antes de una ronda de pruebas o de la presentación)
  Volver a ejecutar 01, 02, 03, 05, 06 y 07. El 01 BORRA la base que usa todo el grupo:
  avisar antes en el grupo.
