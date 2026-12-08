Cliente de escritorio de EurekaBank v2 RESTful Java (TG.2.3) - Eureka_ClienteEscritorio_Nube_REST_GR3
=====================================================================================================
Dueño: Persona 1. Base: el escritorio SOAP de TG.2.1 (Eureka_ClienteEscritorio_Nube_GR3). El modelo, los
controladores y las vistas son los mismos; solo cambia la capa servicio, que usa la API REST en lugar de SOAP.
Solo consume el servidor; nunca se conecta a la base de datos.

Qué hace
  Login con selector Cajero / Cliente y un menú de tarjetas según el rol:
  - Cajero : consultar cuenta y movimientos, depósito, retiro, transferencia, conversión de monedas, agencias y
             ruta, comercios y QR (generar, activar/desactivar, ver la imagen en un JLabel y guardarla en PNG) y
             cobros de todos los comercios.
  - Cliente: mis cuentas y totales por moneda, movimientos, transferencia desde una cuenta propia, conversión y
             saldos en otra moneda, agencias y ruta, pagar con QR, historial, comprobante y cobros.
  Agencias: mapa de OpenStreetMap con JXMapViewer2 (marcadores pulsables y la ruta dibujada). La ruta la calcula
  el servidor (OSRM) desde un punto conocido de Quito o una latitud y longitud escritas. Las teselas se guardan
  en %USERPROFILE%\.eurekabank\teselas.
  Pagar con QR: se elige la imagen del QR y ZXing la decodifica en la PC (también se puede pegar el contenido);
  el servidor valida el QR y luego se paga con confirmación. Cada pago lleva una clave de idempotencia, así que
  un reintento no cobra dos veces.

Estructura (MVC)
  modelo/       registros que devuelve el servidor y TipoUsuario (CAJERO, CLIENTE)
  servicio/     ContratoRESTEureka (forma del JSON, leído con Gson), ClienteRESTEureka (HttpClient HTTP/1.1,
                token en Authorization: Bearer, errores JSON {estado, codigo, mensaje}) y LectorQR (ZXing)
  controlador/  un controlador por pantalla; llaman al servidor en segundo plano y validan las entradas
  vista/        Ventana, LoginVista, MenuVista y las pantallas; Tema, Componentes, Iconos y ComponentesNube
  pruebas/      PruebaEscritorioREST

Diferencias con el escritorio SOAP (TG.2.1)
  - servicio/: ClienteRESTEureka y ContratoRESTEureka reemplazan a ClienteWSEureka y ContratoWSEureka, con los
    mismos métodos públicos. Parten del cliente de la consola REST, más la ciudad de la agencia y los puntos y el
    origen de la ruta, que el mapa necesita.
  - pom.xml: Gson en lugar de JAX-WS (jaxws-rt).
  - Textos: "REST" en el título de la ventana y en el login.

Configuración
  src/main/resources/servidor.properties: servidor.url=http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api
  También se puede ejecutar con -Dservidor.url=http://IP:8080/WS_EUREKA_NUBE_JAVA_REST/api

Compilar y ejecutar (con el servidor desplegado)
  mvn clean package exec:java      (Java 21; o "Run Project" en NetBeans)
  Clase principal: ec.edu.monster.Eureka_ClienteEscritorio_Nube_REST_GR3

Prueba
  ec.edu.monster.pruebas.PruebaEscritorioREST (termina en PRUEBA APROBADA).
  - Sin servidor (argumento sin-servidor): validaciones, monedas, puntos de origen y lectura de QR con ZXing.
  - Con servidor: un 401 llega como error con su código (AUTH-001), decodifica en la PC el PNG del QR que genera
    el servidor, permisos por rol (AUTH-005), ruta con puntos, un pago de 1.25 USD con reintento idempotente y
    la consulta del comprobante. Necesita internet (Frankfurter y OSRM) y deja un pago registrado en la base.

Usuarios de prueba (clave MONSTER9): cajero MONSTER; clientes alan, juan, eric; comercio laronda.
Token QR de prueba: 11111111-1111-4111-8111-111111111111 (Supermercado Los Andes).
