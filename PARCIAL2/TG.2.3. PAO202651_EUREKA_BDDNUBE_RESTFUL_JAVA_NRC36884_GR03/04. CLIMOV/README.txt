Cliente móvil de EurekaBank REST Java.

Solo consume el servidor; nunca se conecta a la base de datos.

TG.2.3 - Persona 3. Proyecto Android con Gradle Wrapper.
Abrir esta carpeta en Android Studio. El WEB es el proyecto NetBeans;
Android usa las mismas herramientas del TG.2.1 y del Parcial 1.

Requisitos: JDK 21 o posterior, Android SDK 37; mínimo Android API 24.
Configurar el SDK con Android Studio o local.properties (no versionarlo):
  sdk.dir=C:/Users/SU_USUARIO/AppData/Local/Android/Sdk

Compilar desde esta carpeta:
  .\gradlew.bat assembleDebug
APK generado:
  app/build/outputs/apk/debug/app-debug.apk
Instalar en un emulador/dispositivo conectado:
  adb install -r app/build/outputs/apk/debug/app-debug.apk

URL en gradle.properties, incluir /api:
  servidor.url=http://10.0.2.2:8080/WS_EUREKA_NUBE_JAVA_REST/api
10.0.2.2 es el PC anfitrión desde el emulador Android.
En un celular físico usar la IP LAN del PC, misma Wi-Fi y puerto 8080 accesible.
También puede sobrescribirse sin editar el archivo:
  .\gradlew.bat assembleDebug -Pservidor.url=http://IP_PC:8080/WS_EUREKA_NUBE_JAVA_REST/api

Paquete base ec.edu.monster; identificador de aplicación exclusivo REST:
  ec.edu.monster.cliente_movil_eureka_nube_rest
Permite instalarlo junto al SOAP sin reemplazarlo.

MVC: modelo, controlador y servicio en Java; vista en Kotlin/Jetpack Compose.
Controladores coordinan en segundo plano y descartan respuestas de vistas cerradas.
ClienteRest centraliza HTTP/1.1, JSON, Bearer, timeouts y errores; los seis
servicios RestService mapean el contrato completo a modelos del cliente.
Vistas conservan los colores, fuentes e iconos del TG.2.1.
osmdroid muestra el mapa; OSRM se consulta solamente desde el servidor.
GPS requiere permiso; se conserva la selección manual del origen.
ZXing Android Embedded lee QR con cámara; pegar el contenido es una alternativa.
El QR del cajero se recibe en base64 y se muestra como imagen en Compose.

Los pagos requieren confirmar; el mismo UUID se conserva al reintentar.
Los cambios de orientación declarados en el manifest no recrean la Activity.
La sesión se mantiene en memoria y no se respalda en copias de Android.

Se mantiene la estructura del móvil TG.2.1, sin agregar proyectos de pruebas.
La comprobación de cámara/GPS y de los flujos requiere un dispositivo y el
servidor REST disponible.

Guía conjunta: ../05. DOCUMENTACION/CLIENTES_REST_PERSONA3.txt
