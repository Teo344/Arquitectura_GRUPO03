Servidor SOAP de EurekaBank v2 (TG.2.1) - WS_EUREKA_NUBE_JAVA_SOAP
=================================================================
Dueña: Persona 2. Base: servidor de TG.1.1 + funciones del Taller 2.3.
Jakarta EE 11 (JAX-WS / Metro) en Payara 7, JDK 21, JDBC + DAO, pool HikariCP, MySQL 8.4 en AWS RDS.

Paquetes (ec.edu.monster)
  controladores.wservicios  Fachadas SOAP: AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS,
                            PagoQRWS. Solo reciben la petición y llaman al núcleo.
  seguridad                 Token (GestorToken), handler de la cabecera SOAP, Sesion con el rol y
                            ServicioAutorizacion (AUTH-005 y cuentas ajenas = CTA-001).
  servicios                 Núcleo de negocio: autenticación de cajero y cliente, cuentas, transacciones ACID,
                            conversión (caché 30 min), agencias y rutas, comercios y QR, pago con QR ACID.
  integracion               APIs externas: FrankfurterClient (tasas), OsrmClient (rutas), GeneradorQR (ZXing).
  datos                     ConexionBD (HikariCP) y DAO JDBC de las 15 tablas.
  modelo / vista            Entidades del dominio / DTO de respuesta (RespuestaDto) y su mapeador.
  pruebas                   Pruebas con main() (ver abajo).
  Los paquetes modelo, datos, servicios, seguridad e integracion son el NÚCLEO COMÚN: se copian igual al
  servidor REST de TG.2.3; solo cambia la fachada (controladores) y los DTO de vista.

Configuración
  1. Copiar src/main/resources/db.properties.example como db.properties (no se sube al repositorio).
  2. Para AWS: abrir el túnel desde PARCIAL2/BDD_NUBE_AWS (.\aws-bdd.ps1 tunel mysql) y dejar la URL en
     127.0.0.1:3307. Para desarrollar sin AWS: MySQL local en el 3306 con los scripts 01-03 y 05-07.

Compilar y desplegar (PowerShell)
  $mvn = "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
  $asadmin = "C:\payara7\payara-7.2026.9\payara7\bin\asadmin.bat"
  & $mvn clean package
  & $asadmin start-domain domain1
  & $asadmin deploy --force=true target\WS_EUREKA_NUBE_JAVA_SOAP.war
  Abrir http://localhost:8080/WS_EUREKA_NUBE_JAVA_SOAP/ (enlaces a los 6 WSDL).
  El context root /WS_EUREKA_NUBE_JAVA_SOAP lo fija WEB-INF/glassfish-web.xml.

Pruebas (clases con main en ec.edu.monster.pruebas; "Run File" en NetBeans). Terminan en PRUEBA APROBADA.
  Sin servidor:   PruebaHash, PruebaValidacion
  Con la BD:      PruebaConexion (conteos de la base v2), PruebaConsistencia (cuadre)
  Con el servidor desplegado (y la BD):
                  PruebaInicioSesion, PruebaValidacionToken, PruebaConsultas, PruebaTransacciones,
                  PruebaConcurrencia (TG.1.1, ahora con tipo CAJERO)
                  PruebaLoginCliente (BCrypt, AUTH-002, bloqueo AUTH-004), PruebaRoles (AUTH-005, CTA-001),
                  PruebaConversionSOAP (API real + API caída), PruebaAgenciasRutas (OSRM real + caído),
                  PruebaPagoQR (QR01-QR16 y cobros), PruebaConcurrenciaPagoQR (10 pagos simultáneos e
                  idempotencia)
  Las pruebas que escriben (transacciones y pagos) dejan movimientos: el usuario eureka no tiene DELETE.
  En AWS RDS ejecutarlas una sola vez, para las evidencias. PruebaConsultas espera la base recién cargada.
