Cliente de escritorio de EurekaBank v2 RESTful .NET con BD en la nube (TG.2.4) - EurekaNube.Desktop + EurekaNube.Shared
===================================================================================================================
Dueña: Persona 1. Base: el escritorio de TG.2.2 (mismas pantallas y diseño "Azul"); solo cambia la capa de servicio.
MAUI Blazor Hybrid (Windows). Solo consume WS_EUREKA_NUBE_DOTNET_REST; nunca se conecta a la base de datos.
Los dos proyectos están en la solución RESTFUL_BDDNUBE_DOTNET.slnx de la raíz del TG (carpeta de solución "04. CLIESC").
Nada de .sln/.slnx sueltos dentro de esta carpeta.

Proyectos
  EurekaNube.Shared    Biblioteca Razor (net10.0) con el MVC completo; la reutiliza el móvil (04. CLIMOV/EurekaNube.Mobile).
    modelo/            DatosContrato.cs (los DTO del JSON, los mismos de la consola REST) y Modelos.cs (sesión con rol,
                       ErrorServicioModelo, puntos de Quito...).
    servicio/          IServicioEureka (las operaciones de la sección 4.2 del README del grupo), ServicioEurekaRest
                       (HttpClient + Authorization: Bearer + JSON de error -> código)
                       e ILectorQR (lo propio de cada plataforma para leer el QR).
    controlador/       Un controlador por pantalla + Validaciones (mismas reglas que el núcleo del servidor).
    vista/             Pantallas Razor y componentes con la paleta "Azul"; wwwroot: css, fuentes, Leaflet 1.9.4 y js/mapa.js.
  EurekaNube.Desktop   Aplicación MAUI Windows: aloja la vista, registra ServicioEurekaRest en MauiProgram.cs y aporta
                       LectorQRImagen (elegir una imagen y decodificarla con ZXing.Net).
  En TG.2.2 (SOAP) está lo mismo y solo cambia la implementación de IServicioEureka registrada en MauiProgram.cs.

Qué hace (login con selector Empleado / Cliente y menú según el rol que devuelve el servidor)
  Administrador: clientes (registrar y consultar con sus cuentas), comercios (registrar, activar o desactivar), cobros QR
                 de todos los comercios (generar, ver el QR, cancelar, cobros y pagos), comprobantes, consultas de cuenta,
                 conversión y agencias.
  Cajero       : consultar cuenta y movimientos, depósito, retiro, transferencia, conversión y agencias.
  Cliente      : mis cuentas con totales por moneda y saldos en otra moneda, movimientos, transferencia desde una cuenta
                 propia, pagar con QR (elegir imagen o pegar el contenido; la clave de idempotencia se reutiliza al
                 reintentar), historial y comprobantes, conversión y agencias. Si es dueño de un comercio: cobros QR.
  Agencias: mapa Leaflet con la ruta OSRM que calcula el servidor (alternativas, la más rápida y la más corta, pasos) y la
  agencia más conveniente. El origen se elige de una lista de puntos de Quito, se escribe o se marca con un clic en el mapa.
  Ocultar opciones solo orienta: cada operación la vuelve a autorizar el servidor (AUTH-005).

Configuración
  EurekaNube.Desktop/Resources/Raw/appsettings.json: Servidor:Url = http://localhost:8197 (otra PC: http://IP:8197; en la
  EC2, su URL). Se copia junto al .exe y se puede editar ahí. La variable de entorno Eureka_Servidor__Url tiene prioridad.

Compilar y ejecutar (con el servidor corriendo; ver 04. SERVIDOR/README.txt)
  dotnet build RESTFUL_BDDNUBE_DOTNET.slnx
  dotnet build "04. CLIESC\EurekaNube.Desktop" -t:Run      (o "Iniciar" en Visual Studio con EurekaNube.Desktop)
  bin y obj van a %LOCALAPPDATA%\MonsterBuild\TG.2.4\ (Directory.Build.props): la ruta de la carpeta del grupo pasa
  el límite de 260 caracteres y MakePri fallaría.
  Necesita internet para las teselas de OpenStreetMap (y el servidor, para Frankfurter y OSRM).

Para el móvil (Persona 3)
  Referenciar ..\..\04. CLIESC\EurekaNube.Shared\EurekaNube.Shared.csproj, registrar IServicioEureka, OpcionesCliente,
  EstadoSesion y su propio ILectorQR (cámara con ZXing.Net.Maui), y en su index.html incluir
  _content/EurekaNube.Shared/lib/leaflet/leaflet.css, css/eureka.css y lib/leaflet/leaflet.js (como el del escritorio).

Usuarios de prueba (clave MONSTER9): ADMIN, MONSTER, alan, juanperez, losandes.
Cobro de prueba: COBRO-PRUEBA-PENDIENTE (15.75 USD a Supermercado Los Andes; se paga una sola vez).
