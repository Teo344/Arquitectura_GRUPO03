# pg2.1 TicketPremium FIFA 2026 (RESTful Java): base de información para UML

Fuente: el código de los tres servidores de `04. SERVIDOR` y las bases de `03. BDD`. De aquí salen el ERS
(`01 ERS`), el ECUD (`02 ECUD`) y los diagramas de PowerDesigner (`03 DIAGRAMAS`), con la misma organización
que EX.1.1 y TG.2.3: un `.sws` por carpetas, sin `.prj`, y las imágenes de revisión fuera del proyecto.

## 1. Sistemas y tecnología

| Sistema | Servidor (Payara 7, Jakarta EE 11, Java 21+) | Base (MySQL 8.4, AWS RDS) | Seguridad |
|---|---|---|---|
| TicketPremium (comercializadora) | `WS_TICKETPREMIUM_JAVA_REST` `/api` | TicketPremiumDB (9 tablas) | Token en `Authorization: Bearer` (`@Protegido`, roles ADMIN y CLIENTE) |
| Federación FIFA | `WS_FIFA_JAVA_REST` `/api` | FifaDB (4 tablas) | Clave de API (`FiltroClaveApi`) |
| Core bancario | `WS_BANCO_JAVA_REST` `/api` | BancoDB (7 tablas) | Clave de API (`FiltroClaveApi`) |

APIs externas (las llama TicketPremium): Frankfurter (tasas USD, MXN, CAD, EUR) y OSRM (ruta al estadio).
El código QR lo dibuja el Banco con ZXing. Respuestas JSON `{estado, codigo, mensaje, datos}`.
Paquetes: `controladores.recursos`, `servicios`, `datos`, `modelo`, `seguridad`, `vista` (DTO) e `integracion`
(solo TicketPremium). Una compra es una saga con compensación entre los tres sistemas (`ServicioVenta`).

## 2. Actores

| Código | Actor | Tipo | Descripción |
|---|---|---|---|
| ACT-001 | Usuario | abstracto | Inicia sesión en TicketPremium; lo especializan Administrador y Cliente. |
| ACT-002 | Administrador | humano (rol ADMIN) | Mantiene los catálogos y los clientes, vende a cualquier cliente y ve el reporte de ventas. |
| ACT-003 | Cliente | humano (rol CLIENTE) | Compra para sí mismo, paga con QR y consulta sus facturas. |
| ACT-004 a 007 | Cliente Consola, Escritorio, Web y Móvil Android | aplicaciones | Especializaciones de Usuario (las cuatro vistas). |
| ACT-008 | TicketPremium | `<<sistema>>` | Único actor de la FIFA y del Banco (entra con clave de API). |
| ACT-009 | Federación FIFA, Core bancario, Frankfurter y OSRM | `<<sistema>>` | Actores secundarios de TicketPremium. |

## 3. Casos de uso vitales por sistema

Se dejan solo los casos que muestran el negocio de cada sistema. Las variantes de un mismo caso van como flujos
alternativos dentro de él (p. ej. las tres formas de pago en "Comprar boletos"), no como casos aparte.
Las operaciones de apoyo (sesión actual, monedas disponibles, imagen del QR, etc.) se nombran dentro del caso que las usa.

### TicketPremium (`/api`, token Bearer): 10 casos

| ECUD | RF | Caso | Actor | Operaciones REST | Secundarios |
|---|---|---|---|---|---|
| ECUD1 | RF-01 | Iniciar sesión | Usuario | `POST /autenticacion/login` (cédula o correo y clave BCrypt) | — |
| ECUD2 | RF-02 | Cerrar sesión | Usuario | `POST /autenticacion/logout` | — |
| ECUD3 | RF-03 | Gestionar catálogos del Mundial | Administrador | CRUD de `/paises`, `/estadios`, `/localidades` y `/partidos` (un partido nuevo crea sus 230 asientos) | FIFA (sincroniza el partido) |
| ECUD4 | RF-04 | Gestionar clientes | Administrador | CRUD de `/clientes` | — |
| ECUD5 | RF-05 | Consultar partidos y asientos | Usuario | `GET /catalogo/partidos`, `/{codigo}`, `/{codigo}/asientos` | FIFA (precio y disponibilidad) |
| ECUD6 | RF-06 | Gestionar carrito | Usuario | `GET /carrito`, `POST/DELETE /carrito/asientos/{codigo}`, `DELETE /carrito` (reserva 10 min, máx. 20) | — |
| ECUD7 | RF-07 | Comprar boletos | Usuario | `POST /facturas/simulacion` y `POST /facturas` con EFECTIVO (12 % de descuento), CREDITO (3–18 meses) o QR | FIFA (disponibilidad), Banco (crédito o cobro QR), Frankfurter |
| ECUD8 | RF-08 | Pagar con código QR | Cliente | `GET /pagos-qr/{token}` (y `/imagen`), `POST /pagos-qr/{token}/pagar` | Banco |
| ECUD9 | RF-09 | Consultar facturas y crédito | Usuario | `GET /facturas`, `/facturas/{numero}?moneda=`, `/facturas/{numero}/amortizacion` | Banco, Frankfurter |
| ECUD10 | RF-10 | Consultar mapa y ruta al estadio | Usuario | `GET /mapa-estadios/estadios`, `GET /mapa-estadios/ruta?estadio=&lat=&lon=` | OSRM |

Quedan dentro de otros casos: conversión de moneda (ECUD7 y ECUD9), créditos y cuentas del cliente (ECUD7 y ECUD8),
conciliación automática de pagos QR (flujo final de ECUD8) y reporte de ventas (flujo alternativo de ECUD5 para el ADMIN).

### Federación FIFA (`/api`, clave de API; actor TicketPremium): 2 casos

| ECUD | RF | Caso | Operaciones REST |
|---|---|---|---|
| ECUD11 | RF-11 | Consultar partidos y disponibilidad | `GET /partidos`, `/partidos/{codigo}/localidades`, `GET /localidades/{codigo}` |
| ECUD12 | RF-12 | Actualizar disponibilidad | `POST /localidades/{codigo}/decrementar` (venta) y `/reintegrar` (anulación), idempotentes por factura |

La sincronización de partidos (`POST/PUT/DELETE /partidos`) se describe como paso de ECUD3.

### Core bancario (`/api`, clave de API; actor TicketPremium): 3 casos

| ECUD | RF | Caso | Operaciones REST |
|---|---|---|---|
| ECUD13 | RF-13 | Evaluar sujeto de crédito | `GET /clientes/{cedula}/sujeto-credito` y `/monto-maximo` (activo, depósito en el último mes, no hombre < 25, sin crédito ACTIVO; máximo = (prom. depósitos − prom. retiros 3 meses) × 30 % × 6) |
| ECUD14 | RF-14 | Otorgar crédito | `GET /creditos/simulacion`, `POST /creditos` (tabla de amortización, tasa 16.5 %), `PUT /creditos/{codigo}/anular` |
| ECUD15 | RF-15 | Cobrar con código QR | `POST /cobros-qr`, `GET /cobros-qr/{token}` (e `/imagen`), `POST /cobros-qr/{token}/pagar` (débito PQR, crédito CQR), `PUT .../anular` |

### Incluidos: 2 casos

| ECUD | Caso | Lo incluyen |
|---|---|---|
| ECUD16 | Validar token y rol de sesión | ECUD2–10 |
| ECUD17 | Validar clave de API | ECUD11–15 |

### Extendidos (errores): 4 casos

| ECUD | Caso | Códigos (HTTP) | Extiende a |
|---|---|---|---|
| ECUD18 | Gestionar acceso denegado | AUTH-001, AUTH-003, API-001 (401), AUTH-005 (403) | 1, 16, 17 |
| ECUD19 | Gestionar compra rechazada | PAR-002, ASI-002, CAR-001…003, FAC-003, FAC-007, FIFA-003 (409/400) | 6, 7, 12 |
| ECUD20 | Gestionar crédito o pago rechazado | CRE-001, CRE-002, QR-002, QR-003, CTA-002 (409) | 7, 8, 13–15 |
| ECUD21 | Gestionar servicio no disponible | INT-001/002, EXT-001/004 (503), SYS-001 (500) | 3, 5, 7–10 |

**Total: 21 casos** (15 principales, 2 incluidos y 4 extendidos), antes eran 56. Los demás códigos de error
(DATA-001, REC-*, CLI-*) quedan como flujos alternativos de cada caso en el ECUD.

## 4. Diagramas a generar (PowerDesigner 16.1, herramientas de `HERRAMIENTAS_MANUALES/herramientas/powerdesigner`)

| Carpeta | Contenido | Cantidad |
|---|---|---|
| 01_CASOS_USO | 3 generales (`CU_General_TicketPremium_REST_Java`, `CU_General_Federacion_FIFA_REST_Java`, `CU_General_Core_Bancario_REST_Java`) y uno por ECUD | 3 + 21 |
| 02_ACTIVIDAD | Un `DA_<nn>` por caso principal; los incluidos y los errores son decisiones con su HTTP. Carriles: Cliente, TicketPremium, FIFA, Banco, API externa y BD que use el caso | 15 |
| 03_SECUENCIA | Un `DS_<nn>` por caso principal y uno por extendido, con las clases reales de los servidores | 15 + 4 |
| 04_CLASES | `WS_TICKETPREMIUM_JAVA_REST_DC`, `WS_FIFA_JAVA_REST_DC`, `WS_BANCO_JAVA_REST_DC` (desde el código) | 3 |
| 05_ARQUITECTURA | `Arquitectura_TicketPremium_FIFA_REST_Java`: 4 clientes, Payara con los 3 servicios por capas, las 3 bases, Frankfurter y OSRM | 1 |
| 02. MER | Conceptual, lógico y físico por base | 9 |

## 5. Pendiente de confirmar con el grupo

1. Nombre definitivo de la carpeta y del `.sws` (por ahora `pg2.1` y `TICKETPREMIUM_FIFA_RESTFUL_JAVA`).
2. Los clientes (consola, escritorio, web y móvil) aún no existen en pg2.1: van en el ERS, los actores y el CU general (se especifican aunque no estén desarrollados); en secuencia sus líneas de vida quedan
   genéricas (`*_VISTA`, `*_CONTROLADOR`, `ClienteRESTTicketPremium`) hasta que se suban.
