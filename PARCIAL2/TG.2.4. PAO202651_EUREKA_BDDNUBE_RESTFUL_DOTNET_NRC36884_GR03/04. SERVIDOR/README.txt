Servidor REST de EurekaBank v2 .NET (TG.2.4) - WS_EUREKA_NUBE_DOTNET_REST
========================================================================
Dueña: Persona 2. .NET 10: ASP.NET Core Web API, EF Core 10 (Database First) sobre SQL Server en AWS RDS.
Los proyectos están en la solución RESTFUL_BDDNUBE_DOTNET.slnx de la raíz (carpeta de solución "04. SERVIDOR").

Proyectos
  EurekaNube.Nucleo           Núcleo bancario, COPIA IDÉNTICA del de TG.2.2 (ahí se desarrolla y está descrito). Nunca se
                              edita aquí: se cambia en TG.2.2 y se copia. Antes de cada merge esto debe salir vacío:
                              diff -r -x bin -x obj "<TG.2.2>/04. SERVIDOR/EurekaNube.Nucleo" "<TG.2.4>/04. SERVIDOR/EurekaNube.Nucleo"
  WS_EUREKA_NUBE_DOTNET_REST  Fachada REST (puerto 8197):
    Controladores/Controladores.cs     9 controladores, 27 rutas. Sin lógica: llaman al núcleo y a Respuestas.
    Controladores/Solicitudes.cs       Cuerpos JSON de las peticiones y Parametros (números de la ruta y la query).
    Controladores/ManejadorErrores.cs  Cada error en JSON {estado, codigo, mensaje} con su código HTTP.
    Seguridad/ManejadorAutenticacion.cs  Filtro del token (Authorization: Bearer), atributo [Protegido].
  EurekaNube.Pruebas          Pruebas con Main, sin framework: comprueban el código de error y el código HTTP.

Códigos HTTP
  401 AUTH-001 a 004 | 403 AUTH-005 | 404 CTA-001, AGE-001, QR-001 | 409 QR-004, CLI-002 | 503 EXT-001/002 | 500 SYS-001
  400 el resto (DATA-001 también para un JSON mal formado, importe=1,5 o lat=abc). Todo lo correcto responde 200.

Configuración
  1. Copiar WS_EUREKA_NUBE_DOTNET_REST/conexion.json.example como conexion.json (no se sube al repositorio) con la clave
     del script 03; para las pruebas, la misma copia en EurekaNube.Pruebas/conexion.json. La base es la misma de TG.2.2.
  2. Para AWS: abrir el túnel desde PARCIAL2/BDD_NUBE_AWS (.\aws-bdd.ps1 tunel sqlserver): 127.0.0.1,1434.
     Para desarrollar sin AWS: SQL Server Express local con los scripts 01-03 y 05-07.
  3. appsettings.json:
       Kestrel             puerto 8197.
       Sesion:Minutos      30. Los tokens viven en la memoria de cada servidor: uno de TG.2.2 no sirve aquí.
       Qr:UrlBase          la web REST (http://localhost:8199), que abre la cámara del celular.
       Qr:UrlsAceptadas    las otras webs cuyos QR también se leen (la de TG.2.2, http://localhost:8198).
       Cors:Origenes       páginas web que pueden llamar a la API desde el navegador.
     En la EC2: variables de entorno ConnectionStrings__Eureka, Qr__UrlBase y Qr__UrlsAceptadas__0.

Compilar y ejecutar (PowerShell, desde la raíz del TG)
  dotnet build RESTFUL_BDDNUBE_DOTNET.slnx
  dotnet run --project "04. SERVIDOR\WS_EUREKA_NUBE_DOTNET_REST"
  Abrir http://localhost:8197/swagger: ejecutar autenticacion/login, copiar el token y pegarlo en Authorize.
  Se puede ejecutar a la vez que el servidor SOAP de TG.2.2 (puerto 8196).
  Prueba rápida:
    curl -X POST http://localhost:8197/api/autenticacion/login -H "Content-Type: application/json" -d "{\"tipo\":\"CLIENTE\",\"usuario\":\"alan\",\"clave\":\"MONSTER9\"}"
    curl http://localhost:8197/api/cuentas/mias -H "Authorization: Bearer <token>"

Pruebas (con el servidor corriendo; cada una termina en PRUEBA APROBADA)
  dotnet run --project "04. SERVIDOR\EurekaNube.Pruebas" -- <Prueba>      (o "todas"; otra URL: --url http://IP:8197)
  Sin servidor:   PruebaConexion (15 tablas), PruebaConsistencia (cuadre), PruebaHash, PruebaValidacion
  Con servidor:   PruebaInicioSesion, PruebaValidacionToken, PruebaConsultas, PruebaTransacciones, PruebaConcurrencia
                  (las de TG.1.4, con tipo EMPLEADO); PruebaLoginRoles; PruebaPermisos (403 por rol, 404 para lo ajeno);
                  PruebaClientes; PruebaComercios; PruebaConversionREST y PruebaAgencias (APIs reales y caídas);
                  PruebaCobroQR (los 14 casos de la tabla 29 del taller); PruebaConcurrenciaPagoQR;
                  PruebaRutasYJson (JSON mal formado, números, rutas, 404/405 y Swagger).
  Con los DOS servidores (también el SOAP de TG.2.2 en el 8196):
                  PruebaCruzadaSoapRest: un cobro generado en uno se lee y se paga en el otro, una sola vez.
  Escriben datos (no hay DELETE): en AWS RDS se ejecutan una sola vez, para las evidencias. PruebaConsultas espera la
  base recién cargada y PruebaComercios registra la cuenta 00400002 como comercio (la segunda vez espera DATA-001).
  OSRM es un servidor público de demostración: si una ruta da EXT-002, repetir más tarde.
