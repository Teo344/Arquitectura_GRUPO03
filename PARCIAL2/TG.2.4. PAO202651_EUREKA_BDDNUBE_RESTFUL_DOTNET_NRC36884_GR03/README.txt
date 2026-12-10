EurekaBank RESTFUL .NET con BDD en la nube (AWS) - Grupo 03 - TG.2.4
======================================================================

EurekaBank v2 .NET: evolución de TG.1.4 (BDD local) + las funciones del taller "Mashup EurekaBank .NET / SQL Server".
  - La base de datos es SQL Server Express 2022 en AWS RDS (instancia grupo03-mssql, 15 tablas), la MISMA de TG.2.2. El
    servidor corre en la PC y llega a la base por el túnel SSM (127.0.0.1,1434); para la entrega se publica en EC2
    Windows + IIS. Ningún cliente se conecta a la base.
  - Tres roles: ADMINISTRADOR (clientes, comercios, todos los cobros), CAJERO (ventanilla) y CLIENTE (banca en línea).
    El login recibe el tipo (EMPLEADO o CLIENTE); el token lleva el rol y cada operación lo comprueba (AUTH-005, 403).
  - Núcleo común EurekaNube.Nucleo (C#, Entity Framework Core 10 Database First), idéntico al de TG.2.2, expuesto por
    REST con ASP.NET Core Web API.
  - El mashup se hace EN EL SERVIDOR: Frankfurter (tasas), OSRM route y table (rutas y agencia más conveniente) y
    QRCoder (imagen del cobro QR). Los 4 clientes reciben el resultado por la misma API.
  - Pago con QR dinámico: el comercio genera un cobro con importe y vencimiento; se paga una sola vez, con el importe
    guardado en el servidor, en una transacción ACID con idempotencia. Un cobro generado en TG.2.2 se paga aquí y al revés.
Alcance: RF-01 a RF-23. Contrato: sección 4 de PARCIAL2/README_EUREKABANK_DOTNET_BDDNUBE.md.

Servidor REST (ASP.NET Core Web API, Kestrel en el puerto 8197)
  http://localhost:8197/            tabla de rutas
  http://localhost:8197/api         API (JSON, token en Authorization: Bearer)
  http://localhost:8197/swagger     documentación interactiva
  Compilar, ejecutar y probar: ver 04. SERVIDOR/README.txt

Usuarios de prueba (clave MONSTER9)
  Administrador: ADMIN          Cajero: MONSTER
  Clientes: alan, juanperez, eric, edgar, maria (y pedro, inactivo)
  Dueños de comercio: losandes, laronda, elperno

Cómo revisar
  RESTFUL_BDDNUBE_DOTNET.sws    Espacio de trabajo de PowerDesigner. Al abrirlo se ven todos los diagramas
                              ordenados por carpeta (casos de uso, actividad, secuencia, clases, arquitectura y MER),
                              sin entrar a las carpetas de 01. UML ni 02. MER.
  RESTFUL_BDDNUBE_DOTNET.slnx   Solución .NET única con todos los proyectos (servidor, pruebas y clientes).

Estructura
  01. UML/01 ERS            Especificación de requisitos.
  01. UML/02 ECUD           Especificación de casos de uso.
  01. UML/03 DIAGRAMAS      Modelos de PowerDesigner por tipo (los enlaza el .sws).
  02. MER                   Modelos conceptual, lógico y físico.
  03. BDD                   Scripts de la base en la nube y evidencias de AWS.
  04. SERVIDOR              Núcleo EurekaNube.Nucleo, servicio web RESTFUL .NET y pruebas.
  04. CLICON/CLIESC/CLIMOV/CLIWEB   Clientes de consola, escritorio, móvil y web.
  05. DOCUMENTACION         Manual técnico y presentación.

Base de datos en la nube
  Guía y script del grupo: PARCIAL2/BDD_NUBE_AWS (GUIA.md y aws-bdd.ps1).
    .\aws-bdd.ps1 encender sqlserver
    .\aws-bdd.ps1 tunel sqlserver      (dejar la ventana abierta mientras se prueba)
    .\aws-bdd.ps1 apagar sqlserver
