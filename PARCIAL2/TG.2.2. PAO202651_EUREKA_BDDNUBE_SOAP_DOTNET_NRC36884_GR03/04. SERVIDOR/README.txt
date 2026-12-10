Servidor SOAP de EurekaBank v2 .NET (TG.2.2) - WS_EUREKA_NUBE_DOTNET_SOAP
========================================================================
Dueña: Persona 2. .NET 10: ASP.NET Core + CoreWCF, EF Core 10 (Database First) sobre SQL Server en AWS RDS.
Los proyectos están en la solución SOAP_BDDNUBE_DOTNET.slnx de la raíz (carpeta de solución "04. SERVIDOR").

Proyectos
  EurekaNube.Nucleo           Biblioteca del núcleo bancario. Es la MISMA en TG.2.4 (REST): se copia idéntica y,
                              antes de cada merge, "diff -r" de las dos carpetas EurekaNube.Nucleo debe salir vacío.
    Datos/                    EurekaBankContext y Entidades (generados con Scaffold-DbContext; no se editan a mano),
                              EurekaBankContext.Operaciones.cs (partial: bloqueo UPDLOCK, movimientos) y Contexto.cs
                              (configuración, creación del contexto y transacciones).
    Modelo/                   CodigoError, ExcepcionServicio, DTO del contrato (DataContract), RespuestaDto y Respuestas.
    Seguridad/                Sesion con rol, GestorToken, SHA-256 y BCrypt, ServicioAutorizacion (AUTH-005, IDOR).
    Integracion/              FrankfurterClient, OsrmClient (route y table), Haversine, GeneradorQR (QRCoder).
    Servicios/                Autenticación, cuentas, transacciones, conversión, agencias, clientes, comercios y
                              ServicioPagoQR (cobros QR dinámicos y pago ACID).
  WS_EUREKA_NUBE_DOTNET_SOAP  Fachada SOAP (CoreWCF, BasicHttpBinding SOAP 1.1, puerto 8196): Controladores/Contratos.cs
                              (los 7 contratos), Controladores/Fachadas.cs (sin lógica: llaman al núcleo) y
                              Seguridad/ManejadorAutenticacion.cs (lee el token de la cabecera SOAP, atributo [Protegido]).
  EurekaNube.Pruebas          Pruebas con Main, sin framework, como en TG.1.x.

Configuración
  1. Copiar WS_EUREKA_NUBE_DOTNET_SOAP/conexion.json.example como conexion.json (no se sube al repositorio) con la
     clave del script 03; para las pruebas, la misma copia en EurekaNube.Pruebas/conexion.json.
  2. Para AWS: abrir el túnel desde PARCIAL2/BDD_NUBE_AWS (.\aws-bdd.ps1 tunel sqlserver): 127.0.0.1,1434.
     Para desarrollar sin AWS: SQL Server Express local con los scripts 01-03 y 05-07.
  3. appsettings.json: puerto (Kestrel), Sesion:Minutos (30) y Qr:UrlBase (la web MVC que abre la cámara del celular;
     en desarrollo http://localhost:8198). Qr:UrlsAceptadas: las otras webs cuyos QR también se leen (la de TG.2.4,
     http://localhost:8199). En la EC2: variables de entorno ConnectionStrings__Eureka, Qr__UrlBase y
     Qr__UrlsAceptadas__0. Las fechas salen siempre en hora de Ecuador, aunque el equipo esté en UTC.

Compilar y ejecutar (PowerShell, desde la raíz del TG)
  dotnet build SOAP_BDDNUBE_DOTNET.slnx
  dotnet run --project "04. SERVIDOR\WS_EUREKA_NUBE_DOTNET_SOAP"
  Abrir http://localhost:8196/ (enlaces a los 7 WSDL: <servicio>.svc?wsdl).
  En SOAP los parámetros van calificados con el namespace del contrato (como en TG.1.2); un cliente generado desde el
  WSDL ya lo hace. Para generar el cliente: dotnet-svcutil http://localhost:8196/PagoQRWS.svc?wsdl
  (dotnet-svcutil 8 pide .NET 9: con solo .NET 10 instalado, poner antes $env:DOTNET_ROLL_FORWARD = "Major").

Cómo se generó la capa de datos (Database First, sin migraciones: el usuario eureka no puede hacer DDL)
  dotnet tool install --global dotnet-ef --version 10.0.16
  cd "04. SERVIDOR\EurekaNube.Nucleo"
  dotnet ef dbcontext scaffold "<cadena de conexión con el usuario admin>" Microsoft.EntityFrameworkCore.SqlServer `
      --context EurekaBankContext --context-dir Datos --output-dir Datos/Entidades `
      --namespace EurekaNube.Nucleo.Datos.Entidades --context-namespace EurekaNube.Nucleo.Datos `
      --no-onconfiguring --no-pluralize --force
  Si cambia una tabla: se cambia el script, se vuelve a correr el scaffold y se avisa a la Persona 1 (MER).

Pruebas (con el servidor corriendo; cada una termina en PRUEBA APROBADA)
  dotnet run --project "04. SERVIDOR\EurekaNube.Pruebas" -- <Prueba>      (o "todas"; otra URL: --url http://IP:8196)
  Sin servidor:   PruebaConexion (15 tablas), PruebaConsistencia (cuadre), PruebaHash, PruebaValidacion
  Con servidor:   PruebaInicioSesion, PruebaValidacionToken, PruebaConsultas, PruebaTransacciones, PruebaConcurrencia
                  (las de TG.1.2, con tipo EMPLEADO); PruebaLoginRoles (3 roles, BCrypt, AUTH-002, bloqueo AUTH-004);
                  PruebaPermisos (AUTH-005 e IDOR); PruebaClientes (CLI-001, CLI-002); PruebaComercios;
                  PruebaConversionSOAP y PruebaAgencias (APIs reales y caídas, respaldo Haversine);
                  PruebaCobroQR (los 14 casos de la tabla 29 del taller); PruebaConcurrenciaPagoQR.
  Escriben datos (no hay DELETE): en AWS RDS se ejecutan una sola vez, para las evidencias. PruebaConsultas espera la
  base recién cargada y PruebaComercios registra la cuenta 00400002 como comercio (la segunda vez espera DATA-001).
