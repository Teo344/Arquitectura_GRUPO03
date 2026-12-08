Cliente de consola de EurekaBank v2 REST Java (TG.2.3) - Eureka_ClienteConsola_Nube_REST_GR3
==========================================================================================
Dueña: Persona 2. Base: consola v2 de TG.2.1. Solo consume el servidor; nunca se conecta a la base de datos.

Qué hace
  Login con selector 1. Cajero / 2. Cliente y un menú según el rol (el mismo que el escritorio, en texto):
  - Cajero : consultar cuenta y movimientos, depósito, retiro, transferencia, conversión, agencias y ruta,
             comercios y QR (generar, activar/desactivar, guardar la imagen PNG) y cobros de todos.
  - Cliente: mis cuentas y totales, movimientos, transferencia desde una cuenta propia, conversión y saldos en
             otra moneda, agencias y ruta, pagar con QR (se pega el token), historial, comprobante y cobros.
  Agencias: tabla; la ruta la calcula el servidor (OSRM) desde un punto conocido de Quito o una latitud y
  longitud escritas, y se muestran las alternativas, la más rápida, la más corta y los pasos.

SOAP y REST comparten todo salvo la capa de servicio
  modelo, controlador, vista y util son los de la consola SOAP (TG.2.1). Solo cambian:
    servicio/ClienteRESTEureka.java   Los mismos métodos que ClienteWSEureka, con HttpClient (HTTP/1.1),
                                      Authorization: Bearer y Gson.
    servicio/ContratoRESTEureka.java  Forma del JSON de respuesta (espejo de RespuestaDto).
  y, por eso, el nombre de esa clase en los controladores, el banner del login y la clase principal.

Configuración
  src/main/resources/servidor.properties: servidor.url=http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api
  También se puede ejecutar con -Dservidor.url=http://IP:8080/WS_EUREKA_NUBE_JAVA_REST/api

Compilar y ejecutar (con el servidor desplegado)
  & "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" clean package exec:java
  o "Run Project" en NetBeans. La clave no se ve al escribirla en cmd/PowerShell.

Prueba
  ec.edu.monster.pruebas.PruebaConsolaREST recorre los flujos de los dos roles contra el servidor
  (termina en PRUEBA APROBADA). Necesita internet (Frankfurter y OSRM).

Usuarios de prueba (clave MONSTER9): cajero MONSTER; clientes alan, juan, eric; comercio laronda.
Token QR de prueba: 11111111-1111-4111-8111-111111111111 (Supermercado Los Andes).
