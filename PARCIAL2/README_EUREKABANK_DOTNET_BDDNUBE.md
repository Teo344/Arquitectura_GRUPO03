# EurekaBank .NET con BDD en la nube: plan de trabajo y reparto (GR03)

Este documento es el punto de partida de **TG.2.2 (SOAP .NET)** y **TG.2.4 (RESTful .NET)**. Lo deben leer las
tres personas del grupo y también sus agentes de IA, antes de crear la rama.
Aquí se define qué se construye, cómo se divide el trabajo para que nadie toque los archivos de otro, y cuál es el
**contrato congelado** entre el servidor y los clientes.

| Proyecto | Carpeta |
|---|---|
| TG.2.2 | `PARCIAL2/TG.2.2. PAO202651_EUREKA_BDDNUBE_SOAP_DOTNET_NRC36884_GR03` |
| TG.2.4 | `PARCIAL2/TG.2.4. PAO202651_EUREKA_BDDNUBE_RESTFUL_DOTNET_NRC36884_GR03` |

Es el gemelo .NET de `README_EUREKABANK_JAVA_BDDNUBE.md`. Lo que no se dice aquí (convenciones de ramas, del manual
o de PowerDesigner) se hace igual que en Java. **Las diferencias con Java están marcadas con 🆕 .NET**.

---

## 1. Qué es este proyecto

Es la versión 2 de EurekaBank en .NET, que junta:

1. **Todo lo del Parcial 1** (TG.1.2 y TG.1.4): ventanilla, RF-01 a RF-07, token, MVC y 4 clientes.
2. **La base de datos en la nube**: SQL Server Express 2022 en AWS RDS (`grupo03-mssql`), a la que se llega por el
   túnel SSM en `127.0.0.1,1434`. Ya tiene cargados los scripts 01–03 (10 tablas de TG.1).
3. **Las funciones del taller "Mashup EurekaBank .NET / SQL Server"** (`PARCIAL2/TALLER MASHUP EUREKABANK
   DOTNET_SQL.pdf`, también en `.md`): banca en línea del cliente, conversión de monedas (Frankfurter), agencias con
   mapa, rutas y **agencia más conveniente** (OSRM), **registro de clientes**, **pagos con QR dinámico** (QRCoder y
   html5-qrcode), Entity Framework Core, roles y **despliegue en AWS EC2 + IIS**.

### Qué cambia respecto a la versión Java (decidido por el grupo)

| Tema | Java (TG.2.1 / TG.2.3) | 🆕 .NET (TG.2.2 / TG.2.4) | Por qué |
|---|---|---|---|
| Servidor SOAP | JAX-WS en Payara | **CoreWCF** en ASP.NET Core (.NET 10). El WCF de TG.1.2 era .NET Framework 4.8 | EF Core 10 no funciona en .NET Framework |
| Servidor REST | Jakarta REST | **ASP.NET Core Web API** (.NET 10) | Igual que TG.1.4, pero actualizado |
| Acceso a datos | JDBC + DAO | **Entity Framework Core 10**, *Database First* (`Scaffold-DbContext`) sobre la base que ya está en RDS | El taller vale 15 % por EF Core. La base ya existe y el usuario `eureka` no puede hacer DDL, así que no se usan migraciones contra RDS |
| Actores | Cajero y Cliente | **Administrador, Cajero y Cliente** | Tabla 20 del taller |
| Pago QR | QR **fijo** por comercio; el cliente escribe el importe | **QR dinámico**: el comercio genera un *cobro* con importe, vencimiento y **un solo uso**; el importe sale del servidor | Reglas RQ01–RQ12 y tabla de amenazas del taller |
| Funciones extra | — | Agencia más conveniente (OSRM Table), registrar y consultar clientes | RF02, RF03 y parte tres del taller |
| Cliente web | Servlets + JSP | **ASP.NET Core MVC** con vistas Razor `.cshtml` | El taller vale 15 % por MVC |
| Escritorio y móvil | Swing y Android | **.NET MAUI Blazor Hybrid** (Windows y Android), copiados de TG.1.x | Mismo stack de TG.1.2/1.4 |
| Despliegue | Servidor en la PC + túnel | En la PC para desarrollar, y **publicado en EC2 Windows + IIS** para la entrega | Parte IX del taller (5 %) |

### La idea central (lo que hay que poder explicar en la defensa)

> Un **núcleo bancario orientado a servicios** escrito una sola vez en C# (biblioteca `EurekaNube.Nucleo`, con EF
> Core). Se expone **por SOAP (CoreWCF) y por REST (Web API)** y lo consumen **4 clientes ligeros**. Atiende a
> **tres roles** y **orquesta en el servidor** la BDD en la nube y las APIs externas.

```
        ┌────────────── Clientes ligeros (NUNCA tocan la BD) ──────────────┐
        │ Consola · Escritorio MAUI · Web ASP.NET Core MVC · Móvil MAUI    │
        └───────────────┬────────────────────────────────┬─────────────────┘
                  SOAP (TG.2.2)                    REST (TG.2.4)
        ┌───────────────┴────────────────────────────────┴─────────────────┐
        │ Fachadas: *WS (CoreWCF)              /api/... (Web API)          │
        ├──────────────────────────────────────────────────────────────────┤
        │ EurekaNube.Nucleo (MISMO proyecto copiado en los dos servidores) │
        │ servicios · reglas de negocio · seguridad (token + rol)          │
        │ transacciones (Serializable / UPDLOCK, idempotencia)             │
        │ orquestación de servicios externos                               │
        ├───────────────────┬───────────────────┬──────────────────────────┤
        │ EF Core 10 →      │ Frankfurter       │ OSRM route + table       │
        │ SQL Server RDS    │ (tasas, caché 30')│ QRCoder (imagen QR)      │
        └───────────────────┴───────────────────┴──────────────────────────┘
        Desarrollo: servidores en la PC + túnel SSM 1434
        Entrega:    servidores y web publicados en EC2 Windows + IIS → RDS por red privada
```

En el taller, el navegador llamaba directamente a OSRM y la web usaba EF Core. **Aquí el mashup se hace en el
servidor**: el núcleo llama a Frankfurter y OSRM, y cualquier cliente recibe el resultado por el mismo contrato. La
web MVC es un cliente más: su "Modelo" son los DTO y view models, y nunca se conecta a la base.

### Regla de consumo de APIs externas

| Tipo de API | Quién la llama | Por qué |
|---|---|---|
| **De datos o negocio**: Frankfurter, OSRM (`route` y `table`), generación de QR (QRCoder) | **Solo el servidor** | Una sola lógica (redondeo, caché, avisos), un solo punto de fallo controlado y SOA real |
| **De presentación**: teselas de OpenStreetMap con Leaflet | Web, escritorio y móvil (en MAUI, Leaflet dentro del `BlazorWebView`) | Son imágenes para mostrar, no datos de negocio |
| **Geolocalización** del navegador o del dispositivo | Web y móvil | Solo obtiene el origen de la ruta; el cálculo lo hace el servidor |
| **Librerías locales**: lectura de QR (html5-qrcode, ZXing.Net) | El cliente | No es una API: decodifica la imagen en la PC o el celular |

---

## 2. Actores 🆕 .NET (tres roles)

| Rol | Login | Qué puede hacer |
|---|---|---|
| **Administrador** | Tabla `usuario` con `rol = 'ADMINISTRADOR'`, SHA-256. Prueba: `ADMIN` / `MONSTER9` (lo crea el script 05) | Registrar y consultar clientes, administrar comercios (registrar, activar o desactivar), ver todos los cobros y pagos, conversión y agencias. **No** hace depósitos ni retiros |
| **Cajero** (ventanilla, el "Operador" del taller) | Tabla `usuario` con `rol = 'CAJERO'`, SHA-256. Prueba: `MONSTER` / `MONSTER9` | RF-03 a RF-07 sobre **cualquier** cuenta, conversión y agencias |
| **Cliente** (banca en línea) | Tabla `usuario_cliente`, BCrypt (BCrypt.Net-Next). Prueba: `juanperez`, `losandes`, … / `MONSTER9` | **Solo sus** cuentas: saldos, movimientos, transferencias desde sus cuentas, conversión, agencias, **pagar un cobro QR**, historial y comprobantes. Si es dueño de un comercio, además **genera cobros QR** y ve lo que cobró |

- El login es **uno solo** y recibe el tipo (`EMPLEADO` o `CLIENTE`): la pantalla de login tiene un selector. Para
  `EMPLEADO`, el rol (`ADMINISTRADOR` o `CAJERO`) sale de la columna `usuario.rol`.
- Devuelve un token de 30 minutos que lleva el **rol**. **Cada operación del núcleo comprueba el rol**, y si no
  corresponde responde AUTH-005. Ocultar un botón no basta: el taller exige validar en el servidor (IDOR).
- No se usa ASP.NET Core Identity en el servidor porque los usuarios ya viven en `usuario` y `usuario_cliente` y los
  clientes no son navegadores. En la **web MVC** sí se usa la autenticación por cookie de ASP.NET Core: la cookie
  guarda el token del servidor y el rol, y los controladores llevan `[Authorize(Roles = "...")]`. Así se cumple la
  Parte VIII del taller.
- Los movimientos guardan quién los hizo: el empleado autenticado en ventanilla y el empleado `9999` (internet) en la
  banca en línea, igual que en Java.
- **El depósito y el retiro son solo de ventanilla**, igual que en Java.

---

## 3. Requisitos funcionales (los mismos en TG.2.2 y TG.2.4)

| RF | Nombre | Rol | Origen |
|---|---|---|---|
| RF-01 | Iniciar sesión (con tipo; 5 fallos bloquean 5 min al cliente) | Todos | TG.1 + taller RF01 |
| RF-02 | Cerrar sesión | Todos | TG.1 |
| RF-03 | Consultar cuenta (el cliente solo ve las suyas) | Todos | TG.1 + taller RF05 |
| RF-04 | Consultar movimientos | Todos | TG.1 + taller RF08 |
| RF-05 | Depósito | Cajero | TG.1 + taller RF06 |
| RF-06 | Retiro (valida saldo) | Cajero | TG.1 + taller RF07 |
| RF-07 | Transferencia (el cliente, solo desde una cuenta propia) | Cajero, Cliente | TG.1 |
| RF-08 | Mis cuentas, saldos y totales por moneda | Cliente | Taller RF04 |
| RF-09 | Convertir un importe entre monedas (Frankfurter, caché de 30 min, tasa anterior si falla) | Todos | Taller RF12 |
| RF-10 | Equivalente de los saldos en otra moneda | Cliente | Taller (mashup de saldos) |
| RF-11 | Consultar las agencias activas | Todos | Taller RF09–RF10 |
| RF-12 | Ruta a una agencia: alternativas, la más rápida y la más corta (OSRM `route`) | Todos | Taller RF11 |
| RF-13 | 🆕 **Agencia más conveniente** desde una ubicación (OSRM `table`, por duración) | Todos | Taller, parte tres |
| RF-14 | 🆕 **Registrar cliente** y su usuario de banca en línea | Administrador | Taller RF02 |
| RF-15 | 🆕 **Consultar clientes** (lista y detalle con sus cuentas) | Administrador | Taller RF03 |
| RF-16 | Administrar comercios: listar, registrar, activar o desactivar | Administrador | Taller QR (Establecimiento) |
| RF-17 | 🆕 **Generar un cobro QR** (importe, moneda de la cuenta receptora, vigencia) y su imagen PNG | Cliente dueño del comercio, Administrador | Taller QR (SolicitudPagoQR + QRCoder) |
| RF-18 | 🆕 **Consultar un cobro leído del QR** (comercio, importe, vencimiento, estado) | Cliente | Taller QR (Resolver) |
| RF-19 | **Pagar un cobro QR** (importe del servidor, ACID, un solo uso, idempotencia) | Cliente | Taller QR (PagoQRService) |
| RF-20 | 🆕 **Cancelar un cobro pendiente** | Dueño del comercio, Administrador | Taller QR (estado CANCELADO) |
| RF-21 | Comprobante de pago (solo el pagador o el dueño del comercio) | Cliente, Administrador | Taller QR |
| RF-22 | Historial de pagos | Cliente | Taller QR |
| RF-23 | Cobros del comercio (el dueño ve los suyos y el administrador ve todos) | Cliente, Administrador | Taller QR |

**Fuera del alcance:** crear o aperturar cuentas (un cliente nuevo se registra sin cuentas; para probar se le abre
una con un `INSERT`), CRUD de agencias, QR estáticos y recuperación de contraseñas.

### Reglas del pago QR (RQ del taller, todas se validan en el servidor)

| Regla | Cómo se cumple |
|---|---|
| RQ01 comercio activo · RQ02 QR existente y vigente · RQ12 cobro vencido no se paga | `ServicioPagoQR` valida estado y `fecha_expiracion` dentro de la transacción |
| RQ03 importe > 0 | Al generar el cobro. **Al pagar, el importe no viaja desde el cliente**: se lee del cobro guardado |
| RQ04 autenticado · RQ05 cuenta propia · RQ06 cuenta activa · RQ07 saldo suficiente | Token con rol + propiedad de la cuenta + estado + saldo |
| RQ08 un solo pago por cobro | Cobro marcado `PAGADO` + índice único `pagos_qr.id_solicitud` |
| RQ09 débito y crédito atómicos | Una sola transacción EF Core (`BeginTransaction`) con bloqueo de las dos cuentas |
| RQ10 identificador único | `referencia` (GUID) única |
| RQ11 no se borra un pago | El usuario `eureka` no tiene `DELETE`; un cobro se *cancela*, no se borra |

### Cómo se ve cada función en cada cliente

| Función | Web (MVC) | Móvil (MAUI Android) | Escritorio (MAUI Windows) | Consola |
|---|---|---|---|---|
| Leer el QR | Cámara (html5-qrcode) | Cámara (ZXing.Net.Maui) | Elegir una imagen (ZXing.Net) o pegar el contenido | Pegar el contenido o el token |
| Agencias y ruta | Leaflet + ruta dibujada + agencia recomendada | Leaflet en el `BlazorWebView` + GPS | Leaflet en el `BlazorWebView` | Tabla con distancia, duración y pasos |
| Imagen del cobro QR | `<img>` base64 | `<img>` base64 | `<img>` base64 | Guarda un `.png` y muestra la ruta |
| Conversión, cuentas, clientes, pagos | Igual en los cuatro, con las mismas validaciones y mensajes |||

Escritorio y móvil comparten la carpeta de componentes Razor, así que el mapa y las pantallas se escriben una vez.
En consola y escritorio, el origen de la ruta se escribe a mano o se elige de una lista de puntos de Quito.

---

## 4. Contrato congelado (servidor ↔ clientes)

> **No se cambia sin avisar en el grupo.** Lo implementa la Persona 2, y las Personas 1 y 3 programan contra él
> desde el primer día. Si algo tiene que cambiar, la Persona 2 actualiza esta sección en `main` y avisa.

### 4.1 Nombres y URLs (Kestrel en desarrollo, IIS en la entrega)

Los puertos de TG.1.x (8096–8099) se suben a 81xx para poder tener los dos parciales abiertos a la vez.

| Proyecto | Carpeta y proyecto | URL base en desarrollo |
|---|---|---|
| Núcleo común | `04. SERVIDOR/EurekaNube.Nucleo` (biblioteca, en los dos TG) | — |
| Servidor SOAP | `TG.2.2…/04. SERVIDOR/WS_EUREKA_NUBE_DOTNET_SOAP` | `http://localhost:8196/<Servicio>.svc?wsdl` |
| Servidor REST | `TG.2.4…/04. SERVIDOR/WS_EUREKA_NUBE_DOTNET_REST` | `http://localhost:8197/api` (Swagger en `/swagger`) |
| Web SOAP / REST | `04. CLIWEB/EurekaNube.Web` en cada TG | `http://localhost:8198` (SOAP) · `http://localhost:8199` (REST) |
| Consola | `04. CLICON/Eureka_ClienteConsola_Nube_GR3` (SOAP) y `…_Nube_REST_GR3` (REST) | — |
| Escritorio | `04. CLIESC/EurekaNube.Desktop` + `EurekaNube.Shared` | — |
| Móvil | `04. CLIMOV/EurekaNube.Mobile` (usa `EurekaNube.Shared` de `04. CLIESC`) | `10.0.2.2:8196/8197` en el emulador |

- La URL del servidor va en `appsettings.json` de cada cliente (`Servidor:Url`), para pasar de `localhost` a la EC2
  sin recompilar.
- **En la EC2** se publican en IIS: `/WS_EUREKA_NUBE_DOTNET_SOAP`, `/WS_EUREKA_NUBE_DOTNET_REST` y la web (ver
  sección 7.1). Todo proyecto se agrega a la `.slnx` de la raíz del TG; nada de `.sln` sueltos.

### 4.2 Operaciones

Los nombres de los parámetros son los mismos en SOAP y en REST. El token va en la **cabecera SOAP `<token>`** o en
**`Authorization: Bearer`**. Todas las respuestas usan `RespuestaDto`, como en TG.1.x.

| RF | SOAP: servicio.operación(parámetros) | REST | Rol |
|---|---|---|---|
| 01 | `AutenticacionWS.iniciarSesion(tipo, usuario, clave, equipo)` | `POST /autenticacion/login` | — |
| 02 | `AutenticacionWS.cerrarSesion()` | `POST /autenticacion/cerrar-sesion` | Todos |
| 03 | `CuentaWS.consultarCuenta(cuenta)` | `GET /cuentas/{cuenta}` | Todos |
| 04 | `CuentaWS.consultarMovimientos(cuenta)` | `GET /cuentas/{cuenta}/movimientos` | Todos |
| 08 | `CuentaWS.listarMisCuentas()` | `GET /cuentas/mias` | Cliente |
| 05 | `TransaccionWS.depositar(cuenta, importe)` | `POST /transacciones/depositos` | Cajero |
| 06 | `TransaccionWS.retirar(cuenta, importe)` | `POST /transacciones/retiros` | Cajero |
| 07 | `TransaccionWS.transferir(cuentaOrigen, cuentaDestino, importe)` | `POST /transacciones/transferencias` | Cajero, Cliente |
| 09 | `ConversionWS.convertir(importe, monedaOrigen, monedaDestino)` | `GET /conversion?importe=&origen=&destino=` | Todos |
| 10 | `ConversionWS.convertirSaldos(monedaDestino)` | `GET /conversion/saldos?destino=` | Cliente |
| 11 | `AgenciaWS.listarAgencias()` | `GET /agencias` | Todos |
| 12 | `AgenciaWS.calcularRuta(codigoAgencia, latitud, longitud)` | `GET /agencias/{codigo}/ruta?lat=&lon=` | Todos |
| 13 | `AgenciaWS.agenciaMasConveniente(latitud, longitud)` | `GET /agencias/mas-conveniente?lat=&lon=` | Todos |
| 14 | `ClienteWS.registrarCliente(cliente)` | `POST /clientes` | Administrador |
| 15 | `ClienteWS.listarClientes(filtro)` | `GET /clientes?filtro=` | Administrador |
| 15 | `ClienteWS.consultarCliente(codigo)` | `GET /clientes/{codigo}` | Administrador |
| 16 | `PagoQRWS.listarEstablecimientos()` | `GET /comercios` | Administrador, Cliente (los suyos) |
| 16 | `PagoQRWS.registrarEstablecimiento(establecimiento)` | `POST /comercios` | Administrador |
| 16 | `PagoQRWS.cambiarEstadoEstablecimiento(id, estado)` | `PUT /comercios/{id}/estado` | Administrador |
| 17 | `PagoQRWS.generarCobro(idEstablecimiento, importe, concepto, minutosVigencia)` | `POST /comercios/{id}/cobros` | Dueño, Administrador |
| 17 | `PagoQRWS.obtenerImagenCobro(tokenQR)` → base64 | `GET /cobros/{tokenQR}/imagen` → base64 | Dueño, Administrador |
| 18 | `PagoQRWS.consultarCobro(contenido)` | `POST /cobros/consultar` | Cliente |
| 19 | `PagoQRWS.pagarCobro(tokenQR, cuentaOrigen, claveIdempotencia)` | `POST /pagos` | Cliente |
| 20 | `PagoQRWS.cancelarCobro(tokenQR)` | `PUT /cobros/{tokenQR}/cancelar` | Dueño, Administrador |
| 21 | `PagoQRWS.consultarComprobante(referencia)` | `GET /pagos/{referencia}` | Cliente, Administrador |
| 22 | `PagoQRWS.historialPagos()` | `GET /pagos` | Cliente |
| 23 | `PagoQRWS.cobrosRecibidos(idEstablecimiento?)` | `GET /cobros?comercio=` | Dueño, Administrador |

- **Contenido del QR** (como pide el taller, una URL con token aleatorio y nada sensible):
  `https://<host-web>/PagosQR/Resolver/<tokenQR>`. `<host-web>` sale de la configuración del servidor
  (`Qr:UrlBase`; en desarrollo, `http://localhost:8198` en SOAP y `http://localhost:8199` en REST). `consultarCobro`
  acepta la URL completa o solo el token, así la cámara del celular abre la web y la app móvil o la consola extraen
  el token.
- **Un cobro sirve en los dos TG**, porque comparten la base: se genera en uno y se paga en el otro, una sola vez. Cada
  servidor acepta también la URL de la web del otro (`Qr:UrlsAceptadas` en `appsettings.json`). **En la EC2 hay que
  poner ahí las URL publicadas.** Cualquier otro dominio responde QR-001. Los **tokens de sesión no se comparten**: uno
  de SOAP no sirve en REST.
- Las fechas son siempre de la hora de Ecuador, sin importar la zona horaria del equipo donde corre el servidor.
- `tokenQR`: 32 bytes aleatorios en Base64Url (no un número correlativo). En SOAP el parámetro se llama
  **`tokenQR`** para no chocar con la cabecera `<token>` de la sesión.
- `pagarCobro` **no recibe importe**: lo lee del cobro guardado (amenaza "modificación del importe" del taller).
- `minutosVigencia` de 1 a 60 (por defecto 15). Un cobro está en uno de estos estados: `PENDIENTE`, `PAGADO`,
  `CANCELADO`. `EXPIRADO` no se guarda: se calcula al leer (`PENDIENTE` con `fecha_expiracion` pasada).
- El **cliente** genera la `claveIdempotencia` (un GUID) al abrir la confirmación y la **reutiliza** si reintenta.
  Si llega otra vez la misma clave, el servidor devuelve **el mismo comprobante** y no cobra de nuevo.
- `agenciaMasConveniente` usa OSRM `table` con todas las agencias activas y elige la de menor duración. Si OSRM no
  responde, cae a la distancia en línea recta (Haversine) y lo indica en `advertencia`.
- En SOAP, los errores son `FaultException<ErrorServicio> {codigo, mensaje}`. En REST, el cuerpo es
  `{"estado": "ERROR", "codigo": …, "mensaje": …}` con este código HTTP:

| HTTP | Códigos |
|---|---|
| 401 | AUTH-001, AUTH-002, AUTH-003, AUTH-004 |
| 403 | AUTH-005 |
| 404 | CTA-001 (también lo ajeno), AGE-001, QR-001 y una ruta que no existe (`HTTP-404`) |
| 409 | QR-004, CLI-002 |
| 503 | EXT-001, EXT-002 |
| 500 | SYS-001 |
| 400 | El resto, incluido un JSON mal formado o un número mal escrito (DATA-001) |

- **REST en .NET (implementado en `WS_EUREKA_NUBE_DOTNET_REST`):**
  - Base `http://localhost:8197/api`; documentación interactiva en `http://localhost:8197/swagger`.
  - Toda operación correcta responde **200**, también los POST.
  - Cuerpos JSON, con los nombres de los parámetros SOAP:

| Ruta | Cuerpo |
|---|---|
| `POST /autenticacion/login` | `{tipo, usuario, clave, equipo}` |
| `POST /transacciones/depositos`, `/retiros` | `{cuenta, importe}` |
| `POST /transacciones/transferencias` | `{cuentaOrigen, cuentaDestino, importe}` |
| `POST /clientes` | `{cedula, nombres, apellidoPaterno, apellidoMaterno, ciudad, direccion, telefono, correo, usuario, clave}` |
| `POST /comercios` | `{nombre, ruc, direccion, telefono, correo, codigoClienteDueno, cuentaReceptora}` |
| `PUT /comercios/{id}/estado` | `{estado}` |
| `POST /comercios/{id}/cobros` | `{importe, concepto, minutosVigencia}` |
| `POST /cobros/consultar` | `{contenido}` |
| `POST /pagos` | `{tokenQR, cuentaOrigen, claveIdempotencia}` |

  - `PUT /cobros/{tokenQR}/cancelar` y `POST /autenticacion/cerrar-sesion` no llevan cuerpo.
  - Los importes van como **número** JSON (`12.50`, no `"12.50"`). En la URL, los decimales llevan **punto**:
    `importe=1,5` responde DATA-001. En C#, formatear con `CultureInfo.InvariantCulture`.
- **SOAP en .NET (implementado en `WS_EUREKA_NUBE_DOTNET_SOAP`):**
  - Cada servicio está en `http://localhost:8196/<Servicio>.svc` y su WSDL en `?wsdl`.
  - Como en TG.1.2 (WCF), los parámetros de las operaciones van **calificados** con el namespace del contrato.
    Un cliente generado desde el WSDL ya lo hace; si se arma el sobre a mano, se escribe
    `<pagarCobro xmlns="http://wservicios.controladores.monster.edu.ec/">` y los hijos lo heredan.
  - El token **no** aparece en el WSDL: el cliente agrega la cabecera `<token>` (en .NET, con
    `OperationContextScope` y `MessageHeader.CreateHeader("token", ns, token)`, como `ClienteWSEureka` de la
    consola).
  - Para generar el cliente: `dotnet-svcutil http://localhost:8196/PagoQRWS.svc?wsdl`. La versión 8 pide .NET 9;
    con solo .NET 10 instalado, antes se pone `$env:DOTNET_ROLL_FORWARD = "Major"`.
- **Cobros de prueba con token fijo** (script 06), para probar los clientes sin generar nada:
  - `COBRO-PRUEBA-PENDIENTE`: 15.75 USD a Supermercado Los Andes; se paga una sola vez.
  - `COBRO-PRUEBA-VENCIDO`: responde QR-002.
  - `COBRO-PRUEBA-CANCELADO` y `RONDA-PAGADO-1` a `4`: responden QR-004.
  - `COBRO-PRUEBA-INACTIVO`: comercio inactivo, responde QR-003.

### 4.3 Códigos de error

Se mantienen los de TG.1.x (AUTH-001 a AUTH-003, DATA-001, CTA-001, CTA-002, MOV-001 a MOV-004, SYS-001) y los de
Java (AUTH-004, AUTH-005, CNV-001, EXT-001, EXT-002, AGE-001, QR-001, QR-002, QR-003). Se agregan estos:

| Código | Situación |
|---|---|
| QR-001 | Código QR inválido o inexistente (también si el contenido no es una URL de EurekaBank) |
| QR-002 | El cobro expiró |
| QR-003 | El comercio no está activo |
| 🆕 QR-004 | El cobro ya fue pagado o cancelado |
| 🆕 CLI-001 | Datos del cliente inválidos (cédula, correo, teléfono) |
| 🆕 CLI-002 | Ya existe un cliente con esa cédula o un usuario con ese nombre |

Una cuenta, un cliente o un comprobante ajeno se responde con **CTA-001**, igual que uno inexistente, para no revelar
qué existe.

### 4.4 Datos de respuesta (`RespuestaDto`)

Igual que en Java (`estado=OK`, `codigo=OK-000`, `mensaje`; cada operación llena solo sus campos). Cambia o se agrega:

En la tabla, `lista/elemento` es la forma del XML (`<cuentas><cuenta>…`). En **JSON** cada lista es un arreglo con el
nombre de la lista (`"cuentas": [{…}]`) y el nombre del elemento no aparece. Los campos nulos no se envían.

| Operación | Campos de la respuesta |
|---|---|
| `iniciarSesion` | `token`, `expiraEn`, `rol` (`ADMINISTRADOR`, `CAJERO` o `CLIENTE`), `codigoCliente` (solo cliente), `codigoEmpleado`, `nombreEmpleado`, `codigoSucursal` y `sucursal` (solo empleados) |
| `agenciaMasConveniente` | `recomendacion {agencia {…}, distanciaMetros, duracionSegundos, metodo (OSRM o LINEA_RECTA)}`, `comparacion/agenciaDistancia {codigo, nombre, distanciaMetros, duracionSegundos}` ordenada por duración (el elemento se llama `agenciaDistancia` para no chocar con el tipo `agencia` en el WSDL), `advertencia` |
| `registrarCliente`, `consultarCliente` | `cliente {codigo, cedula, nombres, apellidoPaterno, apellidoMaterno, ciudad, direccion, telefono, correo, usuario, estado, cuentas/cuenta {…}}`. Al registrar se envía además `usuario` y `clave` (BCrypt en el servidor; nunca vuelve). `estado`: `ACTIVO`, `INACTIVO` o `SIN_USUARIO`. La cédula es ecuatoriana (10 dígitos, módulo 10); el script 05 amplía `cliente.chr_cliedni` a `VARCHAR(10)` |
| `listarClientes` | `clientes/cliente {…}` sin cuentas |
| `listarEstablecimientos`, `registrarEstablecimiento` | `establecimiento {id, nombre, ruc, direccion, telefono, correo, codigoClienteDueno, cuentaReceptora, moneda, estado}` |
| `generarCobro`, `consultarCobro`, `cancelarCobro` | `cobro {tokenQR, contenido, idEstablecimiento, nombreEstablecimiento, importe, moneda, concepto, fechaCreacion, fechaExpiracion, estado}` (estado calculado, incluido `EXPIRADO`) |
| `obtenerImagenCobro` | `imagenQR`: PNG en base64 (QRCoder), de hasta 300×300; un cobro normal sale de 270×270 |
| `pagarCobro`, `consultarComprobante`, `historialPagos` | `pago {referencia, fechaPago, codigoCliente, cliente, cuentaOrigen, idEstablecimiento, nombreEstablecimiento, cuentaDestino, tokenQR, importe, moneda, estado, movDebito, movCredito}` |
| `cobrosRecibidos` | `cobros {cantidad, total, cobros/cobro {…}, pagos/pago {…}}`: `cantidad` y `total` son de los pagos recibidos; `cobros` trae todos los cobros generados, del más reciente al más antiguo |

El resto (`cuenta`, `movimientos`, `conversion`, `saldosConvertidos`, `agencias`, `ruta`) es **idéntico al de Java**
(sección 4.4 de `README_EUREKABANK_JAVA_BDDNUBE.md`). Fechas en ISO, importes `decimal` con 2 decimales.

---

## 5. Reparto

Se mantiene la misma división que en Java. Cada persona hace su parte **en los dos TG** (TG.2.2 SOAP y TG.2.4 REST).
En los clientes, las pantallas son las mismas en los dos estilos: solo cambia la clase que llama al servicio.

| | Persona 1: Diseño y escritorio | Persona 2: Datos, servidor, consola y nube | Persona 3: Clientes web y móvil |
|---|---|---|---|
| **Integrante** | _(por asignar)_ | _(por asignar)_ | _(por asignar)_ |
| **Código** | Escritorio MAUI Blazor Hybrid SOAP y REST, **y la biblioteca de componentes `EurekaNube.Shared`** que usa también el móvil | `EurekaNube.Nucleo` (EF Core, servicios, integraciones, pruebas) + servidor CoreWCF + servidor Web API + consola SOAP y REST | Web ASP.NET Core MVC SOAP y REST + móvil MAUI SOAP y REST (con las pantallas de `EurekaNube.Shared`) |
| **BDD** | — | `03. BDD` de los dos TG: scripts 05–08 para SQL Server, evidencias y `conexion.json.example` | — |
| **Nube** | — | 🆕 **Despliegue en EC2 Windows + IIS** de los dos servidores, con evidencias | 🆕 Publica las dos webs MVC en el mismo IIS |
| **UML** | **Todo:** ERS, ECUD, casos de uso, actividad, secuencia, clases, arquitectura y `.sws` | — | — |
| **MER** | Conceptual, lógico y físico (15 tablas, SGBD SQL Server) | Avisa si cambia una tabla | — |
| **Manual** | Introducción, objetivos, marco teórico, análisis y diseño, POO (Parte X del taller) y escritorio | Base de datos, EF Core, servidor, despliegue y consola | Web y móvil · ensamblado del `.docx` y PDF |
| **Presentación** | Análisis, diseño y escritorio | Nube, EF Core, servidor y consola | Web y móvil · armado del `.pptx` |

La Persona 2 es **dueña del contrato** (sección 4). La Persona 1 dibuja clases, secuencia y arquitectura **a partir del
código real** de la Persona 2.

🆕 **Coordinación P1 ↔ P3:** el móvil usa los componentes Razor de `EurekaNube.Shared` (carpeta de la Persona 1),
como en TG.1.x. La Persona 1 hace las pantallas compartidas y la Persona 3 solo agrega lo propio del móvil
(cámara, GPS, permisos). Si la Persona 3 necesita cambiar un componente compartido, se lo pide a la Persona 1.

### 5.1 Propiedad de carpetas (la regla que evita los conflictos)

> **Cada persona edita solo lo que está en su fila.** Si hace falta cambiar algo ajeno, se pide al dueño.

| Dueño | Carpetas y archivos (en TG.2.2 **y** en TG.2.4) |
|---|---|
| **Persona 1** | `01. UML/**`, `02. MER/**`, `04. CLIESC/**` (incluido `EurekaNube.Shared`), el `.sws` de la raíz |
| **Persona 2** | `04. SERVIDOR/**`, `03. BDD/**`, `04. CLICON/**`, `README.txt` y **`.slnx` de la raíz** (los demás le piden agregar su proyecto, o lo agregan en un commit aparte que solo toque esa línea), **la sección 4 de este documento**, evidencias de EC2 |
| **Persona 3** | `04. CLIWEB/**`, `04. CLIMOV/**`, `05. DOCUMENTACION/**` (solo copia los archivos finales) |
| **Herramientas** | Cada uno su módulo `eureka_nube_net_*.py` en `HERRAMIENTAS_MANUALES/herramientas/contenidos/` (sección 9). Los scripts nuevos de PowerDesigner son de la Persona 1 |

Lo que **nadie** toca: `PARCIAL1/**`, `PARCIAL2/Taller2_3/**`, los TG.2.1/TG.2.3 de Java, los scripts 01–04 ya
cargados en RDS, `BDD_NUBE_AWS/**` y `template.txt`.

### 5.2 Ramas

```bash
git switch main && git pull
git switch -c eureka2net-uml-escritorio      # Persona 1
git switch -c eureka2net-servidor-consola    # Persona 2
git switch -c eureka2net-web-movil           # Persona 3
```

- Commits en español, **sin líneas `Co-Authored-By`** (convención del repo).
- Nunca se suben `conexion.json`, `appsettings.Development.json` con claves, `bin/`, `obj/`, `.vs/`, publicaciones
  ni el `.pem` o la clave de la EC2.
- Se integra a `main` por PR al cerrar cada fase.

---

## 6. Detalle por persona

### Persona 1: Diseño (UML y MER) y cliente de escritorio

**UML y MER:** se parte de lo ya hecho para Java (scripts `*_tg2`, `ecud_tg2.py`, specs de secuencia) y se crean
versiones `*_tg2net` para TG22 y TG24. Hay que cambiar:

1. **ERS** con RF-01 a RF-23, **3 actores de negocio** (Administrador, Cajero, Cliente, especializando a Usuario),
   los RNF del taller (los 10, más nube, ACID y disponibilidad de APIs) y la tabla de errores de la sección 4.3.
2. **ECUD** con una especificación por RF. Los de QR siguen el flujo de cobro dinámico (generar → leer → confirmar
   → pagar) y usan las reglas RQ01–RQ12 en los flujos alternativos.
3. Casos de uso, actividad y MER primero; secuencia, clases y arquitectura cuando el servidor de la Persona 2 tenga
   las operaciones. En secuencia, la capa de datos es `EurekaBankContext` (EF Core) en lugar de los DAO. El de RF-19
   muestra el bloqueo, el cambio a `PAGADO` y el rollback.
4. Clases con un extractor de C# (`extraer_clases_csharp.py`, nuevo, de la Persona 1) a partir del código real.
5. Arquitectura: clientes → IIS en EC2 (o PC + túnel) → núcleo → RDS SQL Server privada, más Frankfurter, OSRM y
   OpenStreetMap.
6. Al final regenera los dos `.sws` con `armar_sws.py`.

**Cliente de escritorio** (base: `EurekaBank.Desktop` + `EurekaBank.Shared` de TG.1.2 y TG.1.4, copiados y
renombrados a `EurekaNube.*`, .NET 10):

1. URL en `appsettings.json` y selector **Empleado / Cliente** en el login. Menú según el rol (sección 2).
2. Pantallas nuevas en `EurekaNube.Shared` (las reutiliza el móvil): mis cuentas, conversión, conversión de saldos,
   agencias con ruta y agencia más conveniente, registrar y consultar clientes, comercios, generar cobro QR con su
   imagen, consultar y pagar cobro, comprobante, historial y cobros.
3. Mapa con **Leaflet** dentro del `BlazorWebView` (JS interop) dibujando la geometría del servidor.
4. QR en escritorio: elegir una imagen y decodificarla con **ZXing.Net**, o pegar el contenido.
5. SOAP (cliente generado con `dotnet-svcutil` sobre el WSDL de CoreWCF) y REST (`HttpClient`) detrás de la misma
   interfaz `IServicioEureka`. Solo cambia la implementación registrada en `MauiProgram.cs`.

### Persona 2: Base de datos, servidores, consola y despliegue

**Base:** proyectos nuevos en .NET 10. El de TG.1.4 (Web API) se copia y actualiza. El de TG.1.2 es WCF 4.8, así que
**no se puede copiar**: se crea un proyecto ASP.NET Core con CoreWCF y se reutilizan sus contratos y DTO.

1. **BDD** (`03. BDD/01. SCRIPTS`, en SQL Server, con `GO` y la misma `COLLATE` que el 01):
   - `05_roles_usuarios_cliente.sql`: columna `usuario.rol` (`CAJERO` por defecto), usuario `ADMIN`, tabla
     `usuario_cliente` (BCrypt, intentos, bloqueo, último acceso) y empleado `9999` (internet).
   - `06_pagos_qr.sql`: `establecimientos` (con dueño y cuenta receptora), `solicitudes_qr` (token único, importe,
     moneda, concepto, creación, expiración, estado) y `pagos_qr` (referencia única, `id_solicitud` único,
     `clave_idempotencia` única, movimientos de débito y crédito). Tipos de movimiento 011/012 como en Java.
   - `07_agencias.sql`: `agencias` con las mismas agencias de Quito que usa Java.
   - `08_consultas_v2.sql`: cuadre de saldos, cobros y pagos.
   - Se cargan una sola vez en `grupo03-mssql`. Con estas son **15 tablas**, las mismas que Java salvo que
     `codigos_qr` se reemplaza por `solicitudes_qr`. **No volver a correr el 01.**
2. **EF Core Database First:** `Scaffold-DbContext` con `Microsoft.EntityFrameworkCore.SqlServer` hacia
   `EurekaNube.Nucleo/Datos` (`EurekaBankContext` y entidades). Las entidades generadas son `partial`: la lógica va
   en archivos aparte para poder volver a generar. Cadena en `conexion.json` (`127.0.0.1,1434`, `Encrypt=True`).
3. **Núcleo común** `EurekaNube.Nucleo` (biblioteca .NET 10): `Modelo` (DTO y `RespuestaDto`), `Datos` (EF Core),
   `Servicios`, `Seguridad` (token, rol, SHA-256, BCrypt) e `Integracion`. Se desarrolla en TG.2.2 y se **copia
   idéntico** a TG.2.4. Antes de cada merge: `diff -r` de las dos carpetas `EurekaNube.Nucleo` debe salir vacío.
4. **Fachadas:** `WS_EUREKA_NUBE_DOTNET_SOAP` (CoreWCF, `BasicHttpBinding`, cabecera `<token>`, `FaultException`)
   y `WS_EUREKA_NUBE_DOTNET_REST` (controladores Web API, filtro de token, Swagger). Ninguna lógica en las fachadas.
5. **Integraciones** (`Integracion/`, con `IHttpClientFactory`): `FrankfurterClient` (timeouts, caché de 30 min con
   `IMemoryCache`, tasa anterior con aviso), `OsrmClient` (`route` con alternativas y `table` para la agencia más
   conveniente, con Haversine de respaldo) y `GeneradorQR` (QRCoder, PNG 300×300 en base64).
6. **Pago QR ACID** (`ServicioPagoQR`): una transacción `IsolationLevel.Serializable` (o `UPDLOCK, ROWLOCK` con
   `FromSql`). Busca primero la idempotencia, valida el cobro (existe, `PENDIENTE`, vigente), el comercio y la cuenta
   del cliente, bloquea las dos cuentas en orden de código, comprueba moneda y saldo, inserta los movimientos,
   actualiza saldos y contadores, marca el cobro `PAGADO` e inserta el pago. Ante cualquier error, rollback.
7. **Pruebas** (`pruebas/` con `Main`, sin framework, como en TG.1.x, o xUnit si el grupo lo prefiere): conexión a
   RDS, login de los tres roles, permisos (AUTH-005 e IDOR), transacciones y los **14 casos de la tabla 29 del
   taller** (cobro vencido, pagado dos veces, importe alterado, cuenta ajena, error SQL con rollback, dos pagos
   simultáneos), más conversión y rutas con el servicio caído.
8. **Consola** (base: las consolas de TG.1.2 y TG.1.4, llevadas a .NET 10): mismo login y menú por rol que el
   escritorio, en modo texto. El QR se pega; la imagen del cobro se guarda como `.png`.
9. **Despliegue en EC2 + IIS** 🆕 (ver sección 7.1), al final de la fase 2.
10. **Primera entrega para desbloquear a las Personas 1 y 3 (semana 1):** los dos servidores corriendo en la PC con
    RF-01 a RF-07 contra RDS y **todas las operaciones nuevas creadas, aunque respondan datos fijos**, para que el
    WSDL y las rutas REST ya existan.

### Persona 3: Clientes web y móvil

1. **Web ASP.NET Core MVC** 🆕 (proyecto nuevo, no se copia el Blazor de TG.1.x): `Controllers`, `Views` `.cshtml`
   con Razor y `Models` (view models). El controlador llama a `IServicioEureka` (SOAP o REST, mismo patrón que el
   escritorio). Autenticación por cookie con el token y el rol, `[Authorize(Roles=…)]`, `[ValidateAntiForgeryToken]`
   en todos los POST y PRG después de pagar.
2. Mapa **Leaflet** con teselas OSM que dibuja la ruta y la recomendación del servidor; el navegador solo obtiene la
   ubicación con la Geolocation API. Lector **html5-qrcode** (la cámara exige HTTPS fuera de `localhost`) con campo
   alternativo para pegar.
3. La acción `GET /PagosQR/Resolver/{token}` es la que abre la cámara del celular: si no hay sesión, lleva al login y
   después vuelve a la confirmación del cobro.
4. **Móvil** (base: `EurekaBank.Mobile` de TG.1.x, MAUI Blazor Hybrid Android): usa las pantallas de
   `EurekaNube.Shared`; agrega escaneo con **ZXing.Net.Maui**, ubicación con `Geolocation` de MAUI (si se niega el
   permiso, se escribe a mano) y Leaflet en el `BlazorWebView`.
5. La `claveIdempotencia` se genera una vez por pantalla de confirmación y se reutiliza en los reintentos.
6. Publica las dos webs en el IIS de la EC2 (con la Persona 2) y al final ensambla manual y presentación.

---

## 7. Base de datos en la nube (lo que todos deben saber)

- Una sola base `eurekabank` en `grupo03-mssql`, compartida por TG.2.2 y TG.2.4. Al terminar los scripts 05–07
  tiene **15 tablas**. Es **independiente** de la MySQL de Java: los datos no se cruzan.
- Para encenderla y abrir el túnel (desde `PARCIAL2/BDD_NUBE_AWS`, ver `GUIA.md`):
  ```powershell
  .\aws-bdd.ps1 encender sqlserver
  .\aws-bdd.ps1 tunel sqlserver      # dejar la ventana abierta
  .\aws-bdd.ps1 apagar sqlserver     # al terminar (también se apaga sola a las 23:00)
  ```
- El servidor usa el usuario `eureka` (**solo SELECT, INSERT y UPDATE**). Por eso no se corren migraciones de EF Core
  contra RDS: el esquema lo crean los scripts, ejecutados por la Persona 2 con el usuario administrador.
- Solo los servidores se conectan. **Ningún cliente tiene cadena de conexión.**
- Para desarrollar sin AWS se puede usar SQL Server local (LocalDB o Express) con los scripts 01–03 y 05–07. **Las
  evidencias se sacan siempre contra RDS.**
- RDS ya tiene la zona horaria "SA Pacific Standard Time", así que `GETDATE()` da la hora de Ecuador. En C# se usa
  la hora de la base o `DateTime.Now` con esa zona, no `UtcNow` mezclado.

### 7.1 Despliegue en AWS EC2 + IIS 🆕

Sigue la Parte IX del taller, adaptada a la red que ya tenemos (lo hace la Persona 2, con la Persona 3 para la web):

1. Una EC2 **Windows Server** nueva (`grupo03-iis`), en la misma VPC que la RDS. La `grupo03-puente-bdd` actual se
   queda solo para el túnel.
2. Grupo de seguridad: entrada 80/443 desde Internet (y RDP solo desde la IP de quien la configure). La RDS acepta
   1433 **solo** desde el grupo de la EC2: la base sigue sin ser pública.
3. Instalar IIS y el **.NET 10 Hosting Bundle**. Publicar (`dotnet publish -c Release`) los dos servidores y las dos
   webs como aplicaciones del sitio.
4. La cadena de conexión va por **variable de entorno** en el grupo de aplicaciones (`ConnectionStrings__Eureka`),
   con el endpoint privado de RDS en el puerto 1433. Nada de claves en el repositorio.
5. HTTPS para que la cámara funcione en el celular (certificado de prueba o dominio gratuito). `Qr:UrlBase` apunta a
   la web publicada.
6. Agregar la EC2 al apagado nocturno de EventBridge (`grupo03-apagado-nocturno`) y encenderla solo para probar y
   para la defensa: una Windows encendida todo el día gasta crédito.
7. Evidencias en `03. BDD/02. EVIDENCIAS_AWS` (o una carpeta `03. EVIDENCIAS_EC2`): la instancia, IIS, el sitio
   abierto desde otra red y el pago QR desde un celular.

---

## 8. UML, MER y PowerDesigner

Guía: `HERRAMIENTAS_MANUALES/instrucciones/GUIA_DIAGRAMAS_POWERDESIGNER.md`. Se reutiliza lo de Java cambiando lo
que dice esta tabla.

| Entregable | Dueño | Diferencia con Java |
|---|---|---|
| ERS, ECUD | Persona 1 | RF-01 a RF-23, 3 roles, reglas RQ01–RQ12, errores QR-004 y CLI-001/002 |
| Casos de uso, actividad | Persona 1 | Actor Administrador nuevo; casos de registrar y consultar clientes, comercios, generar, cancelar y pagar cobro, agencia más conveniente |
| Secuencia | Persona 1 | Capa de datos `EurekaBankContext` (EF Core); fachadas CoreWCF y Web API |
| Clases, arquitectura | Persona 1 | Del código C# real; arquitectura con EC2 + IIS y RDS SQL Server |
| MER conceptual, lógico y físico | Persona 1 | SGBD **Microsoft SQL Server 2022**; `solicitudes_qr` en lugar de `codigos_qr`; `usuario.rol` |
| `.sws` (`SOAP_BDDNUBE_DOTNET.sws`, `RESTFUL_BDDNUBE_DOTNET.sws`) | Persona 1 | Igual que en Java, con `armar_sws.py` |

---

## 9. Manual técnico y presentación

Igual que en Java (sección 9 de su README), con un manual por TG: `MANUAL_EUREKA_SOAP_DOTNET_BDDNUBE_GR03.docx` y
`MANUAL_EUREKA_RESTFUL_DOTNET_BDDNUBE_GR03.docx`. Módulos por dueño, que reciben el estilo (`'SOAP'` o `'REST'`):

```
HERRAMIENTAS_MANUALES/herramientas/contenidos/
├── eureka_nube_net_diseno.py      (Persona 1) intro, objetivos, marco teórico (SOA, SOAP/REST, nube, mashup,
│                                               ORM y EF Core, MVC), análisis y diseño, POO (encapsulamiento,
│                                               herencia, polimorfismo, abstracción en el código real),
│                                               conclusiones, referencias
├── eureka_nube_net_escritorio.py  (Persona 1) cliente escritorio
├── eureka_nube_net_servidor.py    (Persona 2) BDD en la nube, EF Core, servidor y despliegue en EC2 + IIS
├── eureka_nube_net_consola.py     (Persona 2) cliente consola
├── eureka_nube_net_web_movil.py   (Persona 3) cliente web MVC y móvil
├── contenido_eureka_soap_dotnet_bddnube.py   (Persona 3) ordena los capítulos (estilo 'SOAP')
└── contenido_eureka_rest_dotnet_bddnube.py   (Persona 3) ídem (estilo 'REST')
```

- El manual responde, dentro de sus capítulos, las **15 preguntas de evaluación** del taller (mashup, MVC, ORM,
  Code First frente a Database First, RDS, transacciones, OSRM caído, seguridad…). Cada pregunta tiene un dueño
  según el tema del capítulo donde cae.
- Incluye el **plan de pruebas** (tablas 17, 18 y 29 del taller) con el resultado real de cada caso.
- **Presentación:** `PRESENTACION TG.2.x. EUREKABANK <SOAP|RESTFUL> con BDD en la NUBE en DOTNET GR03.pptx`.

---

## 10. Identidad visual "Azul"

La misma de Java (sección 10 de su README, fuente de verdad `template.txt`). En .NET:

- Web MVC: un solo `wwwroot/css/estilos.css` con las variables de la paleta y Plus Jakarta Sans. El taller propone
  Bootstrap; si se usa, se sobrescriben sus colores con la paleta y se quitan sus gradientes.
- Escritorio y móvil: el CSS de `EurekaNube.Shared/wwwroot`, que ya existe en TG.1.x.
- Mismas prohibiciones: sin gradientes, sin negro puro, sin emojis como iconos, sin texto blanco sobre cian.

---

## 11. Fases y definición de terminado

Siguen las tres entregas que recomienda el taller.

| Fase | Persona 1 | Persona 2 | Persona 3 |
|---|---|---|---|
| **1. Base en la nube + MVC + EF Core** | ERS, ECUD, casos de uso, actividad y MER. Escritorio copiado a .NET 10, conectado, login con selector | Scripts 05–08 en RDS. `Scaffold-DbContext`. Núcleo con RF-01 a RF-07 y operaciones nuevas con datos fijos. Servidores CoreWCF y Web API. Consolas | Web MVC nueva con login, cuentas y transacciones. Móvil copiado y conectado |
| **2. Mashup y QR** | Pantallas nuevas en `EurekaNube.Shared` y en el escritorio. Secuencia | Conversión, agencias, más conveniente, clientes, cobros y pago ACID reales. Pruebas en verde. Pantallas nuevas en consola | Pantallas nuevas en web y móvil (mapa, cámara, QR) |
| **3. Seguridad, pruebas y despliegue** | Clases, arquitectura, `.sws`, capítulos de diseño, POO y escritorio | EC2 + IIS, evidencias de AWS, capítulos de BDD, servidor y consola | Webs en IIS, HTTPS y QR desde el celular. Capítulos web y móvil, ensamblado |
| **4. Cierre** | Ensayo conjunto con los 8 clientes contra los servidores publicados en EC2 | ← | ← |

**Una tarea está terminada cuando:**

- funciona contra **AWS RDS SQL Server** (y, en la fase 3, desde la EC2);
- los 4 clientes muestran el mismo flujo, con las mismas validaciones y mensajes;
- el permiso se comprueba en el servidor, no solo ocultando el botón;
- respeta la paleta "Azul";
- tiene su prueba o su captura de evidencia;
- su capítulo del manual y sus diagramas están actualizados;
- no subió `conexion.json`, claves, `bin/`, `obj/` ni publicaciones.

---

## 12. Para los agentes de IA

1. Lee este documento completo, el de Java (contrato base en su sección 4), el `README.txt` del TG y la guía de la
   herramienta que vayas a usar.
2. Trabaja **solo** en las carpetas del dueño (sección 5.1). Si una tarea exige tocar algo ajeno, detente y avisa.
3. No cambies el contrato de la sección 4. Si hace falta, propón el cambio por escrito a la Persona 2.
4. No modifiques `PARCIAL1/`, `PARCIAL2/Taller2_3/`, los TG de Java, `BDD_NUBE_AWS/` ni los scripts 01–04.
5. No ejecutes scripts que escriban en RDS ni crees recursos de AWS (EC2, grupos de seguridad) sin confirmarlo con la
   persona: cuestan dinero y la cuenta es de un integrante.
6. No uses migraciones de EF Core contra RDS; el esquema sale de los scripts.
7. Los commits van en español y sin `Co-Authored-By`.
