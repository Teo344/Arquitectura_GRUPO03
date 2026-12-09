Cliente WEB EurekaBank REST Java - TG.2.3 - Persona 3
==================================================
Proyecto Maven para NetBeans y Payara 7:
  WS_EUREKA_NUBE_JAVA_REST_CLIWEB

Abrir esa carpeta desde Archivo > Abrir proyecto en NetBeans.
JDK 21 o posterior, Jakarta EE 11, Servlets + JSP + tag files.
Configurar Payara 7 en las propiedades del proyecto y ejecutar.

Compilar desde la carpeta del proyecto:
  mvn clean package
Desplegar con el asadmin de su instalación Payara:
  asadmin deploy --force=true target/WS_EUREKA_NUBE_JAVA_REST_CLIWEB-1.0-SNAPSHOT.war
Abrir:
  http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST_CLIWEB/login

La API se configura en src/main/resources/servidor.properties:
  servidor.url=http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api
La propiedad JVM -Dservidor.url tiene prioridad; incluir siempre /api.

MVC: ec.edu.monster.modelo contiene los datos; controlador contiene Servlets,
validaciones, autorización de pantallas y coordinación; servicio contiene
ClienteRESTEureka y el contrato JSON. JSP/tag files y los formateadores de vista
presentan los datos. Cada navegador tiene su propia sesión y token remoto.
No existe acceso JDBC ni lógica de tasas, rutas o pagos en el cliente.

Se conservan el diseño, paleta azul, tipografía y componentes de TG.2.1.
Leaflet dibuja agencias y alternativas de ruta recibidas del servidor.
html5-qrcode permite cámara/archivo y también se puede pegar el contenido.
La cámara del navegador requiere localhost o HTTPS.
POST protegidos con CSRF. Pago confirmado con UUID persistido en HttpSession,
reutilizado al reintentar; después del pago se aplica POST/Redirect/GET.

Se conserva la clase de comprobación que ya existía en TG.2.1.
Con el servidor real y RDS disponibles se puede ejecutar desde NetBeans:
ec.edu.monster.pruebas.PruebaClienteWeb (main, en src/main/java).
Comprueba login de ambos roles, CSRF, permisos, consultas, conversión, agencias,
comercios, cobros y logout sin registrar operaciones financieras.

Guía conjunta y estado de validación: ../05. DOCUMENTACION/CLIENTES_REST_PERSONA3.txt
