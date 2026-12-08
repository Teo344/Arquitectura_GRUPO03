# EurekaBank Java con BDD en la nube: plan de trabajo y reparto (GR03)

Este documento es el punto de partida de **TG.2.1 (SOAP Java)** y **TG.2.3 (RESTful Java)**. Lo deben leer las
tres personas del grupo y también sus agentes de IA, antes de crear la rama.
Aquí se define qué se construye, cómo se divide el trabajo para que nadie toque los archivos de otro, y cuál es el
**contrato congelado** entre el servidor y los clientes.

| Proyecto | Carpeta |
|---|---|
| TG.2.1 | `PARCIAL2/TG.2.1. PAO202651_EUREKA_BDDNUBE_SOAP_JAVA_NRC36884_GR03` |
| TG.2.3 | `PARCIAL2/TG.2.3. PAO202651_EUREKA_BDDNUBE_RESTFUL_JAVA_NRC36884_GR03` |

Los proyectos .NET (TG.2.2 y TG.2.4) quedan para después: **por ahora solo Java**.

---

## 1. Qué es este proyecto

Es la versión 2 de EurekaBank, que junta las tres cosas que se trabajaron en la materia:

1. **Todo lo del Parcial 1** (TG.1.1 y TG.1.3): ventanilla, RF-01 a RF-07, token, MVC y 4 clientes.
2. **La base de datos en la nube**: MySQL 8.4 en AWS RDS (`grupo03-mysql`), a la que se llega por el túnel SSM en
   `127.0.0.1:3307`. Ya está cargada con los scripts 01–03 de TG.2.1 y 10–12 del Taller 2.3.
3. **Las funciones del Taller 2.3**: banca en línea del cliente, conversión de monedas (Frankfurter), agencias con
   mapa y rutas (OpenStreetMap y OSRM) y **pagos con código QR** (ZXing), con transacciones ACID e idempotencia.

### La idea central (lo que hay que poder explicar en la defensa)

> Un **núcleo bancario orientado a servicios**. Se expone **a la vez por SOAP y por REST** y lo consumen **4 clientes
> ligeros**. Atiende a **dos actores** y **orquesta en el servidor** la BDD en la nube y las APIs externas.

```
            ┌──────────── Clientes ligeros (NUNCA tocan la BD) ───────────┐
            │  Consola · Escritorio Swing · Web (JSP) · Móvil (Android)   │
            └──────────────┬──────────────────────────────┬───────────────┘
                     SOAP (TG.2.1)                  REST (TG.2.3)
            ┌──────────────┴──────────────────────────────┴───────────────┐
            │  Fachadas: *WS (JAX-WS)            /api/... (Jakarta REST)  │
            ├─────────────────────────────────────────────────────────────┤
            │  NÚCLEO COMÚN (mismo código en los dos servidores)          │
            │  servicios · reglas de negocio · seguridad (token + rol)    │
            │  transacciones ACID (FOR UPDATE, bloqueo ordenado,          │
            │  idempotencia) · orquestación de servicios externos         │
            ├────────────────┬────────────────────┬───────────────────────┤
            │ DAO JDBC →     │ Frankfurter        │ OSRM (rutas)          │
            │ MySQL AWS RDS  │ (tasas, caché 30') │ ZXing (imagen QR)     │
            └────────────────┴────────────────────┴───────────────────────┘
```

En el taller, el mapa y las rutas se resolvían en el navegador. **Aquí el mashup se hace en el servidor**: el núcleo
llama a Frankfurter y OSRM, y cualquier cliente recibe el resultado por el mismo contrato. Esa es la diferencia
principal respecto al taller.

### Regla de consumo de APIs externas

| Tipo de API | Quién la llama | Por qué |
|---|---|---|
| **De datos o negocio**: Frankfurter, OSRM, generación de QR | **Solo el servidor** | Una sola lógica (redondeo, caché, avisos), un solo punto de fallo controlado y SOA real |
| **De presentación**: teselas de mapa de OpenStreetMap | El cliente que pueda dibujarlas (web, móvil y escritorio) | Son imágenes para mostrar, no datos de negocio |
| **Librerías locales**: ZXing para leer un QR de una imagen | El cliente | No es una API: decodifica la imagen en la PC o el celular |

---

## 2. Actores

| Actor | Login | Qué puede hacer |
|---|---|---|
| **Cajero** (ventanilla) | Tabla `usuario`, SHA-256. Prueba: `MONSTER` / `MONSTER9` | RF-03 a RF-07 sobre **cualquier** cuenta, conversión, agencias y administración de comercios y QR |
| **Cliente** (banca en línea) | Tabla `usuario_cliente`, BCrypt. Prueba: `juanperez`, `losandes`, … / `MONSTER9` | **Solo sus** cuentas: saldos, movimientos, transferencias desde sus cuentas, conversión, agencias, **pago con QR**, historial, comprobantes y cobros (si es dueño de un comercio) |

- El login es **uno solo** y recibe el tipo de usuario (`CAJERO` o `CLIENTE`): la pantalla de login tiene un selector.
  Devuelve un token de 30 minutos que lleva el **rol**. **Cada operación del núcleo comprueba el rol**, y si no
  corresponde responde AUTH-005.
- Los movimientos guardan quién los hizo: el código del empleado autenticado en la ventanilla y el empleado `9999`
  (internet) en la banca en línea, como ya hace el script 11.
- **El depósito y el retiro son solo de ventanilla.** El cliente no puede depositarse dinero a sí mismo: esa decisión
  de negocio corrige lo que hacía el taller.

---

## 3. Requisitos funcionales (los mismos en TG.2.1 y TG.2.3)

| RF | Nombre | Actor | Origen |
|---|---|---|---|
| RF-01 | Iniciar sesión (con tipo de usuario; 5 fallos bloquean 5 min al cliente) | Ambos | TG.1 + Taller |
| RF-02 | Cerrar sesión | Ambos | TG.1 |
| RF-03 | Consultar cuenta (el cliente solo ve las suyas) | Ambos | TG.1 |
| RF-04 | Consultar movimientos | Ambos | TG.1 |
| RF-05 | Depósito | Cajero | TG.1 |
| RF-06 | Retiro | Cajero | TG.1 |
| RF-07 | Transferencia (el cliente, solo desde una cuenta propia) | Ambos | TG.1 |
| RF-08 | Mis cuentas, saldos y totales por moneda | Cliente | Taller RF02–RF04 |
| RF-09 | Convertir un importe entre monedas (Frankfurter, caché de 30 min, tasa anterior si falla) | Ambos | Taller RF08 |
| RF-10 | Equivalente de los saldos en otra moneda | Cliente | Taller RF09 |
| RF-11 | Consultar las agencias activas | Ambos | Taller MAP |
| RF-12 | Ruta a una agencia: alternativas, la más rápida y la más corta (OSRM) | Ambos | Taller MAP |
| RF-13 | Administrar comercios y sus QR (generar, activar o desactivar) | Cajero | Taller (pagos QR) |
| RF-14 | Obtener la imagen del QR (PNG en base64) | Cajero | Taller (pagos QR) |
| RF-15 | Validar un QR leído (token → comercio) | Cliente | Taller (pagos QR) |
| RF-16 | **Pagar con QR** (ACID, bloqueo ordenado, idempotencia) | Cliente | Taller (pagos QR) |
| RF-17 | Comprobante de pago (solo el dueño del pago) | Cliente | Taller (pagos QR) |
| RF-18 | Historial de pagos | Cliente | Taller (pagos QR) |
| RF-19 | Cobros recibidos por un comercio (el dueño ve los suyos y el cajero ve todos) | Ambos | Taller (cobros) |

**Fuera del alcance:** crear o aperturar cuentas, registrar clientes y CRUD de agencias (una agencia nueva se agrega
con un `INSERT`).

### Cómo se ve cada función en cada cliente

| Función | Web | Móvil | Escritorio (Swing) | Consola |
|---|---|---|---|---|
| Leer el QR | Cámara (html5-qrcode) | Cámara (ZXing Android) | Elegir una imagen (ZXing) o pegar el token | Pegar el token |
| Agencias | Mapa Leaflet + ruta dibujada | Mapa osmdroid + GPS | Mapa JXMapViewer2 + ruta dibujada | Lista con distancia, duración y pasos |
| Imagen del QR (cajero) | `<img>` base64 | `Image` en Compose | `JLabel` con `ImageIcon` | Guarda un `.png` y muestra la ruta |
| Conversión, cuentas, pagos | Igual en los cuatro, con las mismas validaciones y mensajes |||

En la consola y el escritorio, la ubicación de origen para la ruta se escribe a mano (latitud y longitud) o se
elige de una lista de puntos conocidos de Quito.

---

## 4. Contrato congelado (servidor ↔ clientes)

> **No se cambia sin avisar en el grupo.** Lo implementa la Persona 2, y las Personas 1 y 3 programan contra él
> desde el primer día. Si algo tiene que cambiar, la Persona 2 actualiza esta sección en `main` y avisa.

### 4.1 Nombres y URLs (Payara 7, puerto 8080)

| Proyecto | Carpeta y artefacto | URL base |
|---|---|---|
| Servidor SOAP | `TG.2.1…/04. SERVIDOR/WS_EUREKA_NUBE_JAVA_SOAP` | `http://localhost:8080/WS_EUREKA_NUBE_JAVA_SOAP/<Servicio>?wsdl` |
| Servidor REST | `TG.2.3…/04. SERVIDOR/WS_EUREKA_NUBE_JAVA_REST` | `http://localhost:8080/WS_EUREKA_NUBE_JAVA_REST/api` |
| Web SOAP / REST | `04. CLIWEB/WS_EUREKA_NUBE_JAVA_SOAP_CLIWEB` y `…_REST_CLIWEB` | `/WS_EUREKA_NUBE_JAVA_SOAP_CLIWEB`, `/WS_EUREKA_NUBE_JAVA_REST_CLIWEB` |
| Consola | `04. CLICON/Eureka_ClienteConsola_Nube_GR3` (SOAP) y `…_Nube_REST_GR3` (REST) | — |
| Escritorio | `04. CLIESC/Eureka_ClienteEscritorio_Nube_GR3` y `…_Nube_REST_GR3` | — |
| Móvil | `04. CLIMOV` (proyecto Gradle, como en TG.1.x) | `servidor.url` en `gradle.properties` (`10.0.2.2`) |

Los nombres incluyen `NUBE` para no chocar con los WAR de TG.1.x, que ya están registrados en `domain1`.

### 4.2 Operaciones

Los nombres de los parámetros son los mismos en SOAP y en REST. El token va en la **cabecera SOAP `<token>`**
o en **`Authorization: Bearer`**. Todas las respuestas usan `RespuestaDto` (como en TG.1.x).

| RF | SOAP: servicio.operación(parámetros) | REST | Rol |
|---|---|---|---|
| 01 | `AutenticacionWS.iniciarSesion(tipo, usuario, clave, equipo)` | `POST /autenticacion/login` | — |
| 02 | `AutenticacionWS.cerrarSesion()` | `POST /autenticacion/cerrar-sesion` | Ambos |
| 03 | `CuentaWS.consultarCuenta(cuenta)` | `GET /cuentas/{cuenta}` | Ambos |
| 04 | `CuentaWS.consultarMovimientos(cuenta)` | `GET /cuentas/{cuenta}/movimientos` | Ambos |
| 08 | `CuentaWS.listarMisCuentas()` | `GET /cuentas/mias` | Cliente |
| 05 | `TransaccionWS.depositar(cuenta, importe)` | `POST /transacciones/depositos` | Cajero |
| 06 | `TransaccionWS.retirar(cuenta, importe)` | `POST /transacciones/retiros` | Cajero |
| 07 | `TransaccionWS.transferir(cuentaOrigen, cuentaDestino, importe)` | `POST /transacciones/transferencias` | Ambos |
| 09 | `ConversionWS.convertir(importe, monedaOrigen, monedaDestino)` | `GET /conversion?importe=&origen=&destino=` | Ambos |
| 10 | `ConversionWS.convertirSaldos(monedaDestino)` | `GET /conversion/saldos?destino=` | Cliente |
| 11 | `AgenciaWS.listarAgencias()` | `GET /agencias` | Ambos |
| 12 | `AgenciaWS.calcularRuta(codigoAgencia, latitud, longitud)` | `GET /agencias/{codigo}/ruta?lat=&lon=` | Ambos |
| 13 | `PagoQRWS.listarEstablecimientos()` | `GET /comercios` | Cajero |
| 13 | `PagoQRWS.generarQR(idEstablecimiento)` | `POST /comercios/{id}/qr` | Cajero |
| 13 | `PagoQRWS.cambiarEstadoQR(idQr, estado)` | `PUT /qr/{idQr}/estado` | Cajero |
| 14 | `PagoQRWS.obtenerImagenQR(idQr)` → base64 | `GET /qr/{idQr}/imagen` → base64 | Cajero |
| 15 | `PagoQRWS.validarQR(contenido)` | `POST /pagos/validar` | Cliente |
| 16 | `PagoQRWS.pagarQR(tokenQR, cuentaOrigen, importe, claveIdempotencia)` | `POST /pagos` | Cliente |
| 17 | `PagoQRWS.consultarComprobante(referencia)` | `GET /pagos/{referencia}` | Cliente |
| 18 | `PagoQRWS.historialPagos()` | `GET /pagos` | Cliente |
| 19 | `PagoQRWS.cobrosRecibidos()` | `GET /cobros` | Ambos |

- El contenido de un QR es `EUREKABANK|PAY|<uuid>`. `validarQR` acepta el texto completo o solo el UUID.
- En SOAP, el parámetro del QR de `pagarQR` se llama **`tokenQR`** (no `token`) para no chocar con la cabecera
  `<token>` de la sesión. Acepta el contenido completo del QR o solo el UUID.
- El **cliente** genera la `claveIdempotencia` (un UUID) al abrir la pantalla de confirmación y la **reutiliza**
  si se reintenta el envío. Si llega un segundo pago con la misma clave, el servidor devuelve **el mismo
  comprobante** y no cobra otra vez.
- En SOAP, los errores son SOAP Fault con `ErrorServicio {codigo, mensaje}`, como en TG.1.1. En REST, el cuerpo
  es `{estado: "ERROR", codigo, mensaje}` y el código HTTP es este (implementado en `MapeadorExcepciones`):

| HTTP | Códigos |
|---|---|
| 401 | AUTH-001, AUTH-002, AUTH-003, AUTH-004 |
| 403 | AUTH-005 |
| 404 | CTA-001 (también la cuenta ajena), AGE-001, QR-001 y una ruta que no existe (`HTTP-404`) |
| 503 | EXT-001, EXT-002 |
| 500 | SYS-001 |
| 400 | El resto: DATA-001 (también un JSON mal formado o un número mal escrito en la ruta o la query), CTA-002, MOV-001 a MOV-004, CNV-001, QR-002, QR-003 |

- Cuerpos JSON de las peticiones REST (mismos nombres que los parámetros SOAP):
  `login {tipo, usuario, clave, equipo}`, `depositos` y `retiros {cuenta, importe}`,
  `transferencias {cuentaOrigen, cuentaDestino, importe}`, `PUT /qr/{idQr}/estado {estado}`,
  `pagos/validar {contenido}` y `POST /pagos {tokenQR, cuentaOrigen, importe, claveIdempotencia}`.
  `importe` va como número JSON. `cerrar-sesion` y `POST /comercios/{id}/qr` no llevan cuerpo.
- Los clientes REST en Java deben usar **HTTP/1.1** (`HttpClient.Version.HTTP_1_1`): con la mejora a HTTP/2
  (h2c), Payara pierde el cuerpo de algunos POST simultáneos.

### 4.3 Códigos de error

Se mantienen los de TG.1.x: AUTH-001, AUTH-002, AUTH-003, DATA-001, CTA-001, CTA-002, MOV-001 a MOV-004 y
SYS-001. Se agregan estos:

| Código | Situación |
|---|---|
| AUTH-004 | Demasiados intentos fallidos; espere 5 minutos |
| AUTH-005 | El rol del usuario no permite esta operación |
| CNV-001 | Moneda no admitida o mal escrita |
| EXT-001 | El servicio externo de tasas de cambio no está disponible |
| EXT-002 | El servicio de rutas no está disponible |
| AGE-001 | La agencia no existe o no está activa |
| QR-001 | Código QR inválido o inexistente |
| QR-002 | El QR está inactivo o expiró |
| QR-003 | El comercio no está activo |

Una cuenta ajena se responde con **CTA-001**, igual que una inexistente, para no revelar qué cuentas existen.
Si las monedas son distintas, la respuesta es MOV-004. Si el saldo no alcanza, MOV-002. Un comprobante de otro
cliente también responde CTA-001.

### 4.4 Datos de respuesta (`RespuestaDto`)

Implementado en el paquete `vista` de los dos servidores (`WS_EUREKA_NUBE_JAVA_SOAP` y
`WS_EUREKA_NUBE_JAVA_REST`), con los mismos campos. Toda respuesta exitosa trae `estado=OK`, `codigo=OK-000` y
`mensaje`. Además, cada operación llena **solo** sus campos; los demás llegan nulos y no aparecen ni en el XML
ni en el JSON.

- **SOAP:** las listas van envueltas, `<cuentas><cuenta>…</cuenta></cuentas>`; en la tabla se escribe
  `lista/elemento`.
- **REST:** las listas son arreglos JSON con el nombre de la lista, `"cuentas": [{…}]`; el nombre del elemento
  (`cuenta`, `totalMoneda`…) no aparece. Ejemplo: `GET /cuentas/mias` →
  `{"estado":"OK","codigo":"OK-000","mensaje":…,"cuentas":[…],"totales":[{"moneda":"PEN","total":…}]}`.

| Operación | Campos de la respuesta |
|---|---|
| `iniciarSesion` | `token`, `expiraEn` (ISO), `rol` (`CAJERO` o `CLIENTE`), `codigoCliente` (solo cliente), `codigoEmpleado` (`9999` para el cliente), `nombreEmpleado` (nombre del usuario), `codigoSucursal` y `sucursal` (solo cajero) |
| `consultarCuenta` | `cuenta {codigo, titular, moneda, saldo, estado, sucursal, fechaCreacion}` |
| `consultarMovimientos` | `movimientos/movimiento {numero, fecha, tipo, accion, importe, cuentaReferencia}` |
| `listarMisCuentas` | `cuentas/cuenta {…igual que cuenta…}` y `totales/totalMoneda {moneda (ISO), total}` (solo cuentas activas) |
| `depositar`, `retirar`, `transferir` | `nuevoSaldo`, `numeroMovimiento`, `numeroMovimientoDestino` (solo transferencia) |
| `convertir` | `conversion {importe, monedaOrigen, monedaDestino, tasa, fechaTasa, importeConvertido, proveedor, desdeCache, advertencia}` y `advertencia` (si se usó una tasa anterior porque la API no respondió) |
| `convertirSaldos` | `saldosConvertidos/cuentaConvertida {cuenta, moneda, saldo, monedaDestino, saldoConvertido, tasa}`, `totalConvertido`, `advertencia`. Si no hay tasa, `saldoConvertido` y `tasa` llegan nulos y hay advertencia |
| `listarAgencias` | `agencias/agencia {codigo, nombre, direccion, ciudad, telefono, correo, latitud, longitud, horario, servicios}` (solo activas con coordenadas válidas) |
| `calcularRuta` | `ruta {agencia, latitudOrigen, longitudOrigen, proveedor, indiceMasRapida, indiceMasCorta, alternativas/alternativa {distanciaMetros, duracionSegundos, puntos/punto {latitud, longitud}, pasos/paso {instruccion, distanciaMetros}}}`. Los índices empiezan en 0; las instrucciones van en español |
| `listarEstablecimientos` | `establecimientos/establecimiento {id, nombre, ruc, direccion, telefono, correo, cuentaReceptora, moneda, estado, codigos/codigoQR {id, idEstablecimiento, token, contenido, estado, fechaCreacion, fechaExpiracion, expirado}}` |
| `generarQR`, `cambiarEstadoQR` | `qr {…codigoQR…}` (`estado`: `ACTIVO` o `INACTIVO`) |
| `obtenerImagenQR` | `imagenQR`: PNG de 300×300 en base64 |
| `validarQR` | `qr {…}` y `establecimiento {…}` (el comercio a quien se paga) |
| `pagarQR`, `consultarComprobante` | `pago {referencia, fechaPago, codigoCliente, cliente, cuentaOrigen, idEstablecimiento, nombreEstablecimiento, cuentaDestino, token, importe, moneda, estado, movDebito, movCredito}` |
| `historialPagos` | `pagos/pago {…}` (el más reciente primero) |
| `cobrosRecibidos` | `cobros {cantidad, total, establecimientos/establecimiento {…, cobros, totalCobrado}, pagos/pago {…}}`. El cajero ve todos los comercios; un cliente sin comercios recibe la lista vacía |

Fechas y horas en ISO (`2026-12-07`, `2026-12-07T21:05:00`). Importes `BigDecimal` con 2 decimales.

---

## 5. Reparto

Cada persona hace su parte **en los dos TG** (TG.2.1 SOAP y TG.2.3 REST). En los clientes, las pantallas son las
mismas en los dos estilos: solo cambia la clase que llama al servicio.

| | Persona 1: Diseño y escritorio | Persona 2: Datos, servidor y consola | Persona 3: Clientes web y móvil |
|---|---|---|---|
| **Integrante** | _(por asignar)_ | _(por asignar)_ | _(por asignar)_ |
| **Código** | Cliente de escritorio Swing, SOAP y REST (2 proyectos) | Servidor SOAP + servidor REST (núcleo común, fachadas, integraciones externas y pruebas) + cliente de consola, SOAP y REST | Cliente web y cliente móvil, SOAP y REST (4 proyectos) |
| **BDD** | — | `03. BDD` de los dos TG: scripts, evidencias de AWS y `db.properties.example` | — |
| **UML** | **Todo:** ERS, ECUD y los diagramas de casos de uso, actividad, secuencia, clases y arquitectura, más el `.sws` | — | — |
| **MER** | Conceptual, lógico y físico (15 tablas) | Avisa a la Persona 1 si cambia una tabla | — |
| **Manual** | Capítulos 1–3 (introducción, objetivos, marco teórico, análisis y diseño con los diagramas) y Cliente escritorio | Capítulos Base de datos, Servidor y Cliente consola | Capítulos Cliente web y Cliente móvil · ensamblado del `.docx` y PDF |
| **Presentación** | Diapositivas de análisis, diseño y escritorio | Diapositivas de nube, servidor y consola | Diapositivas web y móvil · armado del `.pptx` |

La Persona 2 es **dueña del contrato** (sección 4). La Persona 1 dibuja los diagramas de clases, secuencia y
arquitectura **a partir del código real** de la Persona 2, así que la Persona 2 avisa cuando cambie una clase o una
operación.

### 5.1 Propiedad de carpetas (la regla que evita los conflictos)

> **Cada persona edita solo lo que está en su fila.** Si hace falta cambiar algo ajeno, se pide al dueño.

| Dueño | Carpetas y archivos (en TG.2.1 **y** en TG.2.3) |
|---|---|
| **Persona 1** | `01. UML/**` (ERS, ECUD y los 5 tipos de diagrama), `02. MER/**`, `04. CLIESC/**`, el `.sws` de la raíz del TG |
| **Persona 2** | `04. SERVIDOR/**`, `03. BDD/**`, `04. CLICON/**`, `README.txt` de la raíz del TG, **la sección 4 de este documento** |
| **Persona 3** | `04. CLIWEB/**`, `04. CLIMOV/**`, `05. DOCUMENTACION/**` (solo copia los archivos finales) |
| **Herramientas** | Cada uno su módulo en `HERRAMIENTAS_MANUALES/herramientas/contenidos/` (ver la sección 9). Los scripts de PowerDesigner nuevos son de la Persona 1; los existentes no se editan |

Lo que **nadie** toca: `PARCIAL1/**` (son guía y no se modifican), `PARCIAL2/Taller2_3/**`, los scripts 01–04 ya
cargados en RDS, `BDD_NUBE_AWS/**` y `template.txt`.

### 5.2 Ramas

```bash
git switch main && git pull
git switch -c eureka2-uml-escritorio     # Persona 1
git switch -c eureka2-servidor-consola   # Persona 2
git switch -c eureka2-web-movil          # Persona 3
```

- Commits en español que describan el cambio, **sin líneas `Co-Authored-By`** (convención del repo).
- Nunca se sube `db.properties`, `target/`, `build/`, `local.properties` ni claves.
- Se integra a `main` por PR o merge al cerrar cada fase. Como las carpetas no se cruzan, no debería haber
  conflictos. Si aparece uno, se resuelve entre las dos personas involucradas.

---

## 6. Detalle por persona

### Persona 1: Diseño (UML y MER) y cliente de escritorio

**UML y MER** (guía: `HERRAMIENTAS_MANUALES/instrucciones/GUIA_DIAGRAMAS_POWERDESIGNER.md`, detalle en la sección 8):

1. **ERS** con RF-01 a RF-19, los RNF (nube, seguridad, ACID, disponibilidad de las APIs externas), los actores y la
   tabla de errores de la sección 4.3. **ECUD** con una especificación por RF.
2. Diagramas de casos de uso, actividad, secuencia, clases y arquitectura, y el MER de 15 tablas. Se empieza por
   casos de uso, actividad y MER, que no dependen del código; secuencia, clases y arquitectura se hacen cuando el
   servidor de la Persona 2 ya tenga las operaciones.
3. Al final regenera los dos `.sws` con `armar_sws.py`.

**Cliente de escritorio** (base: los escritorios de TG.1.1 SOAP y TG.1.3 REST, copiados):

1. Cambiar la URL a los servidores nuevos y agregar el selector **Cajero / Cliente** en el login.
2. Un menú según el rol que devuelve el login (ver la sección 2).
3. Pantallas nuevas: mis cuentas, conversión, conversión de saldos, agencias y ruta, administración de comercios y QR
   (cajero), pago QR, comprobante, historial y cobros.
4. Mapa con **JXMapViewer2** (teselas OSM, marcadores y la ruta que devuelve el servidor). QR leído con **ZXing**
   desde un archivo de imagen, más el campo para pegar el token. La imagen del QR se muestra en un `JLabel`. Se
   reutilizan `Tema`, `Componentes` e `Iconos` de TG.1.x con la paleta "Azul".
5. SOAP y REST comparten `modelo`, `controlador` y `vista`; solo cambia `servicio` (`ClienteWSEureka` frente a
   `ClienteRESTEureka`).
6. Una prueba `main` por proyecto que recorra los flujos contra el servidor desplegado.

### Persona 2: Base de datos, servidores y cliente de consola

**Base:** copiar (no mover) el servidor de TG.1.1 a `TG.2.1…/04. SERVIDOR/WS_EUREKA_NUBE_JAVA_SOAP` y el de TG.1.3 a
`TG.2.3…/04. SERVIDOR/WS_EUREKA_NUBE_JAVA_REST`, y renombrar el `artifactId`.

1. **Conexión a la nube:** `db.properties` apunta a `127.0.0.1:3307` (ver `TG.2.1…/03. BDD/README.txt`). Pool de
   conexiones HikariCP, igual que en el taller, por la latencia de RDS. Se mantiene JDBC + DAO, como en TG.1.x.
2. **Núcleo común:** los paquetes `modelo`, `datos`, `servicios`, `seguridad` e `integracion` deben quedar
   **idénticos** en los dos servidores. Se desarrolla en el SOAP y se copia al REST; antes de cada merge se comprueba
   con `diff -r` que solo difiera `controladores`.
3. **Seguridad:** login con `tipo`. El cajero usa SHA-256 y `logsession`; el cliente usa BCrypt (jbcrypt), bloqueo
   tras 5 fallos y actualización de `ultimo_acceso`. El token lleva el rol, y un `ServicioAutorizacion` lo
   comprueba en cada operación. Además, el cliente solo opera sobre cuentas que sean suyas.
4. **Integraciones** (`integracion/`): `FrankfurterClient` (timeouts de 10 y 15 s, caché de 30 min, tasa anterior
   con aviso), `OsrmClient` (alternativas, la más rápida y la más corta) y `GeneradorQR` (ZXing, 300×300, PNG en
   base64). Se toma como referencia el código del taller, pero sin la capa web.
5. **Pago QR ACID** (`ServicioPagoQR`): una sola transacción JDBC. Busca primero la idempotencia, valida el
   QR y el comercio, bloquea las cuentas en orden (`FOR UPDATE` según el código), comprueba moneda y saldo, inserta
   los movimientos 011/012, actualiza los saldos y contadores e inserta el pago. Ante cualquier error hace rollback
   de todo.
6. **Pruebas** (`pruebas/`, con `main` y sin framework, como en TG.1.x): conexión a RDS, login de los dos tipos,
   permisos por rol, transacciones, concurrencia, pago QR (los casos QR01–16 del taller, incluido el rollback
   después del débito), conversión y rutas con el servicio caído.
7. **BDD:** copiar los scripts del taller a `03. BDD/01. SCRIPTS` como `05_usuarios_cliente.sql`,
   `06_pagos_qr.sql` y `07_agencias.sql`, con el mismo contenido que 10, 11 y 12 (ya están cargados en RDS, **no
   volver a correr el 01**). Actualizar `04_consultas.sql`, o agregar un `08_consultas_v2.sql`, con el cuadre de
   saldos y pagos. Las evidencias van en `02. EVIDENCIAS_AWS`.
8. **Cliente de consola** (base: las consolas de TG.1.1 y TG.1.3): el mismo login con selector y el mismo menú por
   rol que el escritorio, en modo texto. Agencias como tabla con distancia y duración, ruta con sus pasos, el QR se
   pega como token y la imagen del QR se guarda como `.png`. SOAP y REST comparten todo salvo la clase de servicio.
9. **Primera entrega para desbloquear a las Personas 1 y 3 (semana 1):** los dos servidores desplegados con RF-01 a
   RF-07 en la nube y con **todas las operaciones nuevas creadas, aunque respondan datos fijos**. Así el WSDL y las
   rutas REST ya existen y los clientes pueden generar sus stubs.

### Persona 3: Clientes web y móvil

**Base:** copiar los clientes web y móvil de TG.1.1 (SOAP) y TG.1.3 (REST).

1. El mismo login con selector y el mismo menú por rol que el escritorio. Las pantallas deben coincidir con las del
   escritorio.
2. **Web** (Servlets + JSP + tag files, sin frameworks CSS): mapa **Leaflet** con teselas OSM que dibuja la geometría
   de ruta que devuelve **el servidor** (el navegador no llama a OSRM). Lector **html5-qrcode** con un campo
   alternativo para pegar el token. CSRF en todos los POST y PRG después de pagar.
3. **Móvil** (Java en modelo, controlador y servicio; Kotlin + Jetpack Compose en la vista): mapa **osmdroid** con la
   ubicación GPS (si se niega el permiso, se escribe a mano), escaneo con la cámara (ZXing Android Embedded o ML
   Kit) e imagen del QR en Compose.
4. La `claveIdempotencia` se genera una vez por pantalla de confirmación y se reutiliza en los reintentos (doble
   toque, rotación de pantalla o F5).
5. SOAP y REST comparten vista y controlador; solo cambia la clase de servicio.
6. Al final: ensambla el manual y la presentación (sección 9) y los copia a `05. DOCUMENTACION`.

---

## 7. Base de datos en la nube (lo que todos deben saber)

- Una sola base `eurekabank` en RDS, compartida por TG.2.1, TG.2.3 y el Taller 2.3. Tiene **15 tablas**: las 10 de
  TG.1 más `usuario_cliente`, `establecimientos`, `codigos_qr`, `pagos` y `agencias`.
- Para encenderla y abrir el túnel (desde `PARCIAL2/BDD_NUBE_AWS`, ver `GUIA.md`):
  ```powershell
  .\aws-bdd.ps1 encender mysql
  .\aws-bdd.ps1 tunel mysql      # dejar la ventana abierta
  .\aws-bdd.ps1 apagar mysql     # al terminar (también se apaga sola a las 23:00)
  ```
- El servidor usa el usuario `eureka`, que **solo tiene SELECT, INSERT y UPDATE**: nada de DELETE ni DDL. La clave se
  comparte por fuera del repo.
- Solo los servidores se conectan. **Ningún cliente tiene `db.properties`.**
- Para desarrollar sin AWS se puede usar MySQL local en el 3306, con los scripts 01–03 y 05–07 cargados. **Las
  evidencias se sacan siempre contra RDS.**
- **Nunca correr `01_crea_bd.sql` en RDS sin avisar:** borra la base de todo el grupo.

---

## 8. UML, MER y PowerDesigner

Guía completa: `HERRAMIENTAS_MANUALES/instrucciones/GUIA_DIAGRAMAS_POWERDESIGNER.md` (cómo se hicieron los de
TG.1.x, técnica y lecciones aprendidas).

| Entregable | Dueño | Notas |
|---|---|---|
| ERS (`01 ERS`) | Persona 1 | RF-01 a RF-19, RNF (nube, seguridad, ACID, disponibilidad de APIs externas), actores y la tabla de errores de la sección 4.3 |
| ECUD (`02 ECUD`) | Persona 1 | Una especificación por RF, con flujos alternativos que usen los códigos de error |
| Casos de uso, actividad | Persona 1 | **2 actores** (Cajero y Cliente) + actores externos de sistema (Frankfurter, OSRM). Los 4 clientes son especializaciones |
| Secuencia | Persona 1 | Un diagrama por RF: cliente → fachada SOAP/REST → servicio → DAO / API externa. El de RF-16 debe mostrar el bloqueo y el rollback |
| Clases, arquitectura | Persona 1 | Generados del código real de la Persona 2 (`extraer_clases_java.py`). La arquitectura muestra AWS RDS, el túnel SSM, Payara, las APIs externas y los 4 clientes |
| MER conceptual, lógico y físico | Persona 1 | 15 tablas, SGBD MySQL, a partir de los scripts de `03. BDD` |
| `.sws` (`SOAP_BDDNUBE_JAVA.sws`, `RESTFUL_BDDNUBE_JAVA.sws`) | Persona 1 | Se regenera al final con `herramientas/powerdesigner/armar_sws.py`: cada tipo de diagrama en su carpeta, sin `.prj` |

Los scripts de PowerDesigner nuevos llevan el sufijo `_tg2` (por ejemplo `gen_ds_tg2.sh`) y no se editan los
existentes. Los diagramas tienen que coincidir con el código: cuando la Persona 2 cambia una clase, una operación o
una tabla, avisa a la Persona 1.

---

## 9. Manual técnico y presentación

Guía: `HERRAMIENTAS_MANUALES/instrucciones/GUIA_GENERACION_MANUALES.md`. Herramientas: `build.py`, `docxlib.py`,
`actualizar_indices.ps1` y la plantilla del grupo.

Un manual por TG: `MANUAL_EUREKA_SOAP_JAVA_BDDNUBE_GR03.docx` y `MANUAL_EUREKA_RESTFUL_JAVA_BDDNUBE_GR03.docx`.
Para que tres personas escriban el mismo manual sin pisarse, el contenido se divide en **módulos por dueño**. Cada
función recibe el estilo (`'SOAP'` o `'REST'`), de modo que un mismo módulo sirve para los dos manuales:

```
HERRAMIENTAS_MANUALES/herramientas/contenidos/
├── eureka_nube_diseno.py       (Persona 1) introducción, objetivos, marco teórico (SOA, SOAP/REST, nube AWS,
│                                            APIs externas, ACID), análisis y diseño (UML y MER),
│                                            conclusiones, recomendaciones, referencias
├── eureka_nube_escritorio.py   (Persona 1) cliente escritorio
├── eureka_nube_servidor.py     (Persona 2) base de datos en la nube y servidor
├── eureka_nube_consola.py      (Persona 2) cliente consola
├── eureka_nube_web_movil.py    (Persona 3) cliente web y cliente móvil
├── contenido_eureka_soap_java_bddnube.py   (Persona 3) solo importa y ordena los capítulos (estilo 'SOAP')
└── contenido_eureka_rest_java_bddnube.py   (Persona 3) ídem (estilo 'REST')
```

```powershell
cd HERRAMIENTAS_MANUALES\herramientas
python build.py ..\salida\MANUAL_EUREKA_SOAP_JAVA_BDDNUBE_GR03.docx contenido_eureka_soap_java_bddnube
pwsh -File actualizar_indices.ps1 -Docx ..\salida\MANUAL_EUREKA_SOAP_JAVA_BDDNUBE_GR03.docx -Pdf
```

- Se aplican las convenciones de la guía: cada paso como "Paso N", el código en una tabla de una celda, clases clave
  completas leídas del proyecto real, y capturas como marcadores `[Insertar captura: …]` hasta tener las reales.
- La portada lleva a los tres integrantes y al tutor, como dice la guía.
- **Presentación:** `PRESENTACION TG.2.x. EUREKABANK <SOAP|RESTFUL> con BDD en la NUBE en JAVA GR03.pptx`, con la
  misma paleta. Cada persona prepara sus diapositivas y la Persona 3 las une.

---

## 10. Identidad visual "Azul" (obligatoria en los 8 clientes, el manual y la presentación)

La fuente de verdad es `template.txt` en la raíz del repositorio. Resumen:

| Uso | Color |
|---|---|
| Marca | `#2F6FEB` |
| Acción (botones, enlaces, foco) / hover / pressed | `#1D56CC` / `#1744A3` / `#153A82` |
| Fondo suave / borde suave | `#EDF4FF` / `#B8D2FF` |
| Acento cian (máximo ~10 %) / texto sobre cian | `#12A9C9` / `#08404F` (nunca blanco) |
| Texto principal / secundario / tenue | `#141C31` / `#4A5A78` / `#627393` |
| Bordes de campo / divisores | `#B1BFD4` / `#D3DCEA` |
| Fondos: sección / superficie / página | `#E9EEF6` / `#F5F8FC` / `#FFFFFF` |
| Barra de navegación | `#0B1D44` con texto blanco o `#B8D2FF` |
| Éxito / Advertencia / Error (relleno · texto · fondo) | `#138A5B·#0F7A52·#E7F6EF` / `#F5A524·#8A5300·#FFF4DE` / `#C0392B·#C0392B·#FCEBE8` |

- Tipografía: **Plus Jakarta Sans** en todo. Las `.ttf` ya están en el taller (`webapp/fuentes/`) y en TG.1.x.
- Botón primario de 48 px con radio 10, un solo botón primario por vista. Tarjetas blancas con borde `#D3DCEA`,
  radio 16 y padding 24. Foco siempre visible.
- **Prohibido:** gradientes, negro puro, grises sin tono azul, emojis como iconos, texto blanco sobre cian y
  comunicar un estado solo con color (siempre con icono o texto).
- Se reutilizan los kits que ya existen: `Tema` / `Componentes` / `Iconos` (Swing, TG.1.x), `css/estilos.css` + tag
  files (web, taller y TG.1.x) y el tema Compose de los móviles de TG.1.x.

---

## 11. Fases y definición de terminado

| Fase | Persona 1 | Persona 2 | Persona 3 |
|---|---|---|---|
| **1. Base en la nube** | ERS, ECUD, casos de uso, actividad y MER (no dependen del código). Escritorios copiados, conectados a los servidores nuevos, login con selector | Servidores copiados, conectados a RDS, RF-01 a RF-07 funcionando y operaciones nuevas con datos fijos. Scripts 05–07. Consolas conectadas, login con selector | Web y móviles copiados, conectados a los servidores nuevos, login con selector |
| **2. Funciones nuevas** | Pantallas nuevas en el escritorio (SOAP y REST). Diagramas de secuencia | Núcleo real: rol, conversión, agencias y rutas, QR y pago ACID. Pruebas `main` en verde. Pantallas nuevas en la consola | Pantallas nuevas en web y móvil (SOAP y REST) |
| **3. Documentación** | Clases, arquitectura, `.sws`, capítulos de diseño y escritorio | Evidencias de AWS, capítulos de BDD, servidor y consola | Capítulos web y móvil, ensamblado del manual y la presentación |
| **4. Cierre** | Ensayo conjunto contra RDS con los 8 clientes y capturas reales en los manuales | ← | ← |

**Una tarea está terminada cuando:**

- funciona contra **AWS RDS** (no solo con MySQL local);
- los 4 clientes muestran el mismo flujo, con las mismas validaciones y mensajes;
- respeta la paleta "Azul";
- tiene su prueba `main` o su captura de evidencia;
- su capítulo del manual y sus diagramas están actualizados;
- no subió `db.properties`, claves ni carpetas de compilación.

---

## 12. Para los agentes de IA

Si eres el agente de alguna de las personas:

1. Lee este documento completo, el `README.txt` del TG y la guía de la herramienta que vayas a usar.
2. Trabaja **solo** en las carpetas del dueño (sección 5.1). Si una tarea exige tocar algo ajeno, detente y avisa.
3. No cambies el contrato de la sección 4. Si hace falta, propón el cambio por escrito para que lo apruebe la Persona 2.
4. No modifiques `PARCIAL1/`, `PARCIAL2/Taller2_3/`, `BDD_NUBE_AWS/` ni los scripts 01–04 ya cargados.
5. No ejecutes scripts que escriban en RDS sin confirmarlo con la persona.
6. Los commits van en español y sin `Co-Authored-By`.
