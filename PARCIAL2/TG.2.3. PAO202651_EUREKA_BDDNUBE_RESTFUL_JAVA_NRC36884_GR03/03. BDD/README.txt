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
      01_crea_bd.sql       Crea la BD eurekabank y sus 10 tablas (la borra si ya existe).
      02_carga_datos.sql   Datos semilla: usuario MONSTER / MONSTER9 y las 6 cuentas.
      03_usuario_app.sql   Usuario 'eureka' que usa el servidor (solo SELECT, INSERT, UPDATE).
      04_consultas.sql     Consultas de verificación; no modifica datos.
  02. EVIDENCIAS_AWS       Capturas de la RDS, el túnel y la conexión en DBeaver.

Carga inicial (una sola vez)
  1. Encender y abrir el túnel (desde PARCIAL2/BDD_NUBE_AWS):
       .\aws-bdd.ps1 encender mysql
       .\aws-bdd.ps1 tunel mysql       (dejar la ventana abierta)
  2. En la conexión "AWS MySQL" de DBeaver,
     ejecutar con Alt + X, en este orden: 01, 02 y 03.
     Antes de ejecutar el 03, cambiar 'cambiar_eureka' por la clave acordada en el grupo.
  3. Ejecutar 04_consultas.sql: la consulta 1 debe dar los conteos indicados y la
     consulta 5 debe mostrar ok_saldo = 1 y ok_contador = 1 en todas las cuentas.
  4. Al terminar el día: .\aws-bdd.ps1 apagar mysql  (además hay apagado automático a las 23:00).

Configuración del servidor: db.properties (copiar de db.properties.example)
  db.url=jdbc:mysql://127.0.0.1:3307/eurekabank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Guayaquil
  db.usuario=eureka
  db.clave=<clave del script 03>
  El archivo real no se sube al repositorio (.gitignore); solo el .example.

Reiniciar los datos (antes de una ronda de pruebas o de la presentación)
  Volver a ejecutar 01, 02 y 03. El 01 BORRA la base que usa todo el grupo:
  avisar antes en el grupo.
