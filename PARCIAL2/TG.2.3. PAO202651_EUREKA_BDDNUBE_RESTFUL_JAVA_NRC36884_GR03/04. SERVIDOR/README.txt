Servidor REST de EurekaBank v2 (TG.2.3) - WS_EUREKA_NUBE_JAVA_REST
=================================================================
Dueña: Persona 2. Base: servidor de TG.1.3 + el núcleo v2 del servidor SOAP de TG.2.1.
Jakarta EE 11 (JAX-RS / JSON-B) en Payara 7, JDK 21, JDBC + DAO, pool HikariCP, MySQL 8.4 en AWS RDS.

Paquetes (ec.edu.monster)
  controladores.recursos    Fachada REST (base /api): AutenticacionRecurso, CuentaRecurso, TransaccionRecurso,
                            ConversionRecurso, AgenciaRecurso, ComercioRecurso (comercios, qr y cobros) y
                            PagoRecurso. Solo reciben la petición y llaman al núcleo. MapeadorExcepciones
                            convierte cada error en JSON con su código HTTP; Parametros lee los números de la
                            ruta y la query (texto inválido = DATA-001).
  seguridad                 Token (GestorToken), filtro Bearer (ManejadorAutenticacion + @Protegido), CORS,
                            Sesion con el rol y ServicioAutorizacion (AUTH-005 y cuentas ajenas = CTA-001).
  servicios                 Núcleo de negocio: autenticación de cajero y cliente, cuentas, transacciones ACID,
                            conversión (caché 30 min), agencias y rutas, comercios y QR, pago con QR ACID.
  integracion               APIs externas: FrankfurterClient (tasas), OsrmClient (rutas), GeneradorQR (ZXing).
  datos                     ConexionBD (HikariCP) y DAO JDBC de las 15 tablas.
  modelo / vista            Entidades del dominio / DTO de respuesta (RespuestaDto) y de petición (Solicitud*).
  pruebas                   Pruebas con main() (ver abajo).

Núcleo común con el servidor SOAP (TG.2.1)
  modelo, datos, servicios, seguridad e integracion se copian del servidor SOAP. Solo pueden diferir estos 4
  archivos, que dependen del protocolo (ya diferían en TG.1.1 y TG.1.3):
    servicios/ExcepcionServicio.java       SOAP: @WebFault.          REST: JSON-B y getCodigoError().
    seguridad/ManejadorAutenticacion.java  SOAP: handler JAX-WS.     REST: ContainerRequestFilter (Bearer).
    seguridad/FiltroCors.java              SOAP: cabecera SOAPAction. REST: Authorization y PUT.
    seguridad/Protegido.java               Solo REST (@NameBinding del filtro).
  En vista, los DTO de respuesta son los mismos con JSON-B en lugar de JAXB. Comprobación antes de cada merge:
    diff -rq <SOAP>/src/main/java/ec/edu/monster/<paquete> <REST>/src/main/java/ec/edu/monster/<paquete>

Rutas (todas con Authorization: Bearer <token>, salvo el login)
  POST /autenticacion/login {tipo, usuario, clave, equipo}     POST /autenticacion/cerrar-sesion
  GET  /cuentas/{cuenta}   GET /cuentas/{cuenta}/movimientos   GET /cuentas/mias
  POST /transacciones/depositos | retiros {cuenta, importe}    POST /transacciones/transferencias
  GET  /conversion?importe=&origen=&destino=                   GET /conversion/saldos?destino=
  GET  /agencias           GET /agencias/{codigo}/ruta?lat=&lon=
  GET  /comercios          POST /comercios/{id}/qr             PUT /qr/{idQr}/estado {estado}
  GET  /qr/{idQr}/imagen   GET /cobros
  POST /pagos/validar {contenido}                              GET /pagos      GET /pagos/{referencia}
  POST /pagos {tokenQR, cuentaOrigen, importe, claveIdempotencia}
  Errores {estado, codigo, mensaje}: 401 AUTH-001..004, 403 AUTH-005, 404 CTA-001/AGE-001/QR-001,
  503 EXT-001/002, 500 SYS-001, 400 el resto.

Configuración
  1. Copiar src/main/resources/db.properties.example como db.properties (no se sube al repositorio).
  2. Para AWS: abrir el túnel desde PARCIAL2/BDD_NUBE_AWS (.\aws-bdd.ps1 tunel mysql) y dejar la URL en
     127.0.0.1:3307. Para desarrollar sin AWS: MySQL local en el 3306 con los scripts 01-03 y 05-07.
  3. META-INF/microprofile-config.properties: minutos de la sesión y orígenes CORS.

Compilar y desplegar (PowerShell)
  $mvn = "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
  $asadmin = "C:\payara7\payara-7.2026.9\payara7\bin\asadmin.bat"
  & $mvn clean package
  & $asadmin start-domain domain1
  & $asadmin deploy --force=true target\WS_EUREKA_NUBE_JAVA_REST.war
  Abrir http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/ (tabla de rutas). El context root lo fija
  WEB-INF/glassfish-web.xml. Puede desplegarse junto al servidor SOAP: usan la misma base.
  Prueba rápida:
    curl -X POST -H "Content-Type: application/json" -d "{\"tipo\":\"CLIENTE\",\"usuario\":\"alan\",\"clave\":\"MONSTER9\"}" http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api/autenticacion/login
    curl -H "Authorization: Bearer <token>" http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api/cuentas/mias

Pruebas (clases con main en ec.edu.monster.pruebas; "Run File" en NetBeans). Terminan en PRUEBA APROBADA.
  Comprueban el código de error y también el código HTTP de cada respuesta.
  Sin servidor:   PruebaHash, PruebaValidacion
  Con la BD:      PruebaConexion (conteos de la base v2), PruebaConsistencia (cuadre)
  Con el servidor desplegado (y la BD):
                  PruebaInicioSesion, PruebaValidacionToken, PruebaConsultas, PruebaTransacciones,
                  PruebaConcurrencia (TG.1.3, ahora con tipo CAJERO)
                  PruebaLoginCliente (BCrypt, AUTH-002, bloqueo AUTH-004), PruebaRoles (403 y 404),
                  PruebaConversionREST (API real + API caída), PruebaAgenciasRutas (OSRM real + caído),
                  PruebaPagoQR (QR01-QR16 y cobros), PruebaConcurrenciaPagoQR (10 POST /pagos simultáneos e
                  idempotencia, por HTTP)
  ClienteRestPrueba usa HTTP/1.1: con la mejora a HTTP/2 (h2c) de HttpClient, Payara pierde el cuerpo de
  algunos POST simultáneos.
  Las pruebas que escriben (transacciones y pagos) dejan movimientos: el usuario eureka no tiene DELETE.
  En AWS RDS ejecutarlas una sola vez, para las evidencias. PruebaConsultas espera la base recién cargada.
  OSRM es un servidor público de demostración: si una ruta da EXT-002, repetir más tarde.
