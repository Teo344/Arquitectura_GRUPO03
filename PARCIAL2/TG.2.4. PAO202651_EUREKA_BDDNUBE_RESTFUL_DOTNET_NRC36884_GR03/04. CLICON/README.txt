Cliente de consola de EurekaBank v2 REST .NET (TG.2.4) - Eureka_ClienteConsola_Nube_REST_GR3
==========================================================================================
Dueña: Persona 2. Base: la consola de TG.2.2. Solo consume el servidor WS_EUREKA_NUBE_DOTNET_REST; nunca se conecta a la
base de datos. Está en la solución RESTFUL_BDDNUBE_DOTNET.slnx (carpeta "04. CLICON").

Qué hace
  Lo mismo que la consola SOAP: login con selector 1. Empleado / 2. Cliente y un menú según el rol.
  - Administrador: clientes, comercios, generar y cancelar cobros QR (con su imagen PNG), cobros y pagos de todos.
  - Cajero       : consultar cuenta y movimientos, depósito, retiro, transferencia, conversión y agencias.
  - Cliente      : mis cuentas, movimientos, transferencia propia, conversión, agencias; pagar un cobro QR (se pega la URL
                   o el token), historial y comprobantes. Si es dueño de un comercio: generar, cancelar y ver cobros.
  Pago: la clave de idempotencia se genera al confirmar y se reutiliza si hay que reintentar (no cobra dos veces).

SOAP y REST comparten todo salvo la capa de servicio
  controlador, vista, util y modelo son los de TG.2.2. Solo cambia:
    servicio/ClienteRESTEureka.cs   los mismos métodos que ClienteWSEureka, con HttpClient, Authorization: Bearer y JSON.
  y, por eso, el nombre de esa clase en los controladores, los textos que decían SOAP y los datos sin atributos XML.

Configuración
  appsettings.json: Servidor:Url = http://localhost:8197/api (otra PC: http://IP:8197/api; en la EC2, su URL). El /api es
  opcional. También: dotnet run -- --url http://IP:8197

Compilar y ejecutar (con el servidor corriendo)
  dotnet run --project "04. CLICON\Eureka_ClienteConsola_Nube_REST_GR3"
  o "Iniciar" en Visual Studio. La clave no se ve al escribirla.
  El proyecto no genera .exe (UseAppHost=false): la ruta de la carpeta del grupo pasa el límite de Windows y el .exe
  no arrancaría; se ejecuta como "dotnet Eureka_ClienteConsola_Nube_REST_GR3.dll".

Prueba
  dotnet run --project "04. CLICON\Eureka_ClienteConsola_Nube_REST_GR3" -- --prueba
  PruebaConsolaREST recorre los flujos de los tres roles contra el servidor (termina en PRUEBA APROBADA).
  Necesita internet (Frankfurter y OSRM).

Usuarios de prueba (clave MONSTER9): ADMIN, MONSTER, alan, juanperez, losandes.
Cobro de prueba: COBRO-PRUEBA-PENDIENTE (15.75 USD a Supermercado Los Andes; se paga una sola vez).
