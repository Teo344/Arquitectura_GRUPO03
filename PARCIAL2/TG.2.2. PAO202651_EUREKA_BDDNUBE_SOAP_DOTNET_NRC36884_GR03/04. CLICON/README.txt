Cliente de consola de EurekaBank v2 SOAP .NET (TG.2.2) - Eureka_ClienteConsola_Nube_GR3
=====================================================================================
Dueña: Persona 2. Base: consola de TG.1.2 llevada a .NET 10. Solo consume el servidor WS_EUREKA_NUBE_DOTNET_SOAP;
nunca se conecta a la base de datos. Está en la solución SOAP_BDDNUBE_DOTNET.slnx (carpeta "04. CLICON").

Qué hace
  Login con selector 1. Empleado / 2. Cliente y un menú según el rol que devuelve el servidor:
  - Administrador: registrar, listar y consultar clientes; comercios (registrar, activar o desactivar); generar y
                   cancelar cobros QR y guardar su imagen PNG; cobros y pagos de todos los comercios; comprobantes;
                   consultar cuentas, conversión y agencias.
  - Cajero       : consultar cuenta y movimientos, depósito, retiro, transferencia, conversión y agencias.
  - Cliente      : mis cuentas y totales, movimientos, transferencia desde una cuenta propia, conversión y saldos en
                   otra moneda, agencias; pagar un cobro QR (se pega la URL o el token del QR), historial y
                   comprobantes. Si es dueño de un comercio: generar cobros (con su PNG), cancelarlos y ver lo cobrado.
  Agencias: tabla; ruta con alternativas, la más rápida, la más corta y los pasos; agencia más conveniente (OSRM o
  línea recta). El origen se elige de una lista de puntos de Quito o se escribe la latitud y longitud.
  Pago: la clave de idempotencia se genera al confirmar y se reutiliza si hay que reintentar (no cobra dos veces).

Capas (ec.edu.monster)
  servicio/ContratoWSEureka.cs   Copia de los 7 contratos del servidor (System.ServiceModel).
  servicio/ClienteWSEureka.cs    Única clase que conoce SOAP: ChannelFactory, cabecera <token> y SOAP Fault -> código.
  modelo/DatosContrato.cs        Datos del contrato, escritos igual que el WSDL; SesionModelo y ErrorServicioModelo.
  controlador/, vista/, util/    MVC de TG.1.2: validan el formato y muestran tablas y recuadros.

Configuración
  appsettings.json: Servidor:Url = http://localhost:8196 (otra PC: http://IP:8196; en la EC2, su URL).
  También: dotnet run -- --url http://IP:8196

Compilar y ejecutar (con el servidor corriendo)
  dotnet run --project "04. CLICON\Eureka_ClienteConsola_Nube_GR3"
  o "Iniciar" en Visual Studio. La clave no se ve al escribirla.
  El proyecto no genera .exe (UseAppHost=false): la ruta de la carpeta del grupo pasa el límite de Windows y el .exe
  no arrancaría; se ejecuta como "dotnet Eureka_ClienteConsola_Nube_GR3.dll".

Prueba
  dotnet run --project "04. CLICON\Eureka_ClienteConsola_Nube_GR3" -- --prueba
  PruebaConsolaSOAP recorre los flujos de los tres roles contra el servidor (termina en PRUEBA APROBADA).
  Necesita internet (Frankfurter y OSRM).

Usuarios de prueba (clave MONSTER9): ADMIN, MONSTER, alan, juanperez, losandes.
Cobro de prueba: COBRO-PRUEBA-PENDIENTE (15.75 USD a Supermercado Los Andes; se paga una sola vez).
