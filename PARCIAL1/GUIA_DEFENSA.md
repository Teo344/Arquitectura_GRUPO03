# Guía de defensa · TicketPremium FIFA 2026 (Java RESTful)

Mateo Criollo · GR03 · Examen Parcial 2

Orden sugerido para presentar: **1 arquitectura → 2 protocolos → 3 rutas → 4 flujos → 5 seguridad y errores → 6 demo → 7 preguntas**.

---

## 1. Arquitectura en una frase

Tres sistemas independientes (Banco, FIFA, TicketPremium), cada uno es un **WAR distinto en Payara 7**
con **su propia base de datos** en AWS RDS. Los cuatro clientes (consola, escritorio, web, móvil)
**solo hablan con TicketPremium**; TicketPremium es el único que llama a FIFA y al Banco.

```
 CLICON (consola)  CLIESC (Swing)  CLIWEB (JSP/Servlets)  CLIMOV (Android)
        \               |                 |                    /
         \______ HTTP/JSON + Authorization: Bearer <token> ___/
                                  |
                 WS_TICKETPREMIUM_JAVA_REST  (:8080)  ── JDBC ──> ticketpremiumdb
                 /            |                \
   HTTP/JSON + X-Api-Key   HTTP/JSON+X-Api-Key  HTTPS (sin clave)
               /              |                  \
 WS_FIFA_JAVA_REST     WS_BANCO_JAVA_REST     Frankfurter (tasas de cambio)
   JDBC -> fifadb        JDBC -> bancodb
                                     (las 3 bases en AWS RDS MySQL 8.4,
                                      vía túnel SSM 127.0.0.1:3307)
```

**Por qué así:**
- El enunciado exige que TicketPremium y la Federación sean sistemas distintos → WAR y base separados.
- El Core bancario "solo expone servicios web" → WS_BANCO no tiene pantallas, solo API.
- Los clientes no conocen al Banco ni a la FIFA: si cambia el banco, solo cambia TicketPremium.

### Capas dentro de cada servidor (MVC del lado servidor)

| Paquete | Rol |
|---|---|
| `controladores/recursos` | Recursos JAX-RS (las rutas). Reciben HTTP, delegan, devuelven JSON |
| `servicios` | Reglas de negocio (factura, crédito, reservas, validaciones) |
| `datos` | DAO con JDBC (`PreparedStatement`) y pasarelas REST a FIFA/Banco (`PasarelaFifa`, `PasarelaBanco`, `ClienteRest`) |
| `modelo` | Entidades (records de Java) y `CodigoError` |
| `vista` | DTO de entrada/salida (`SolicitudFacturaDto`, `ProblemaDto`…) |
| `seguridad` | Filtros: `FiltroClaveApi` (FIFA/Banco), `ManejadorAutenticacion` + `GestorToken` (TicketPremium) |

### Capas de los clientes
- **Web:** Servlets (controlador) + JSP (vista) + records (modelo) + `ClienteRESTTicketPremium` (servicio).
- **Consola / Escritorio:** mismo modelo y servicio que la web; vista en consola o Swing.
- **Móvil:** Java para modelo/servicio/controlador + Kotlin Jetpack Compose para la vista.

---

## 2. Protocolos y tecnologías por tramo

| Tramo | Protocolo | Formato | Autenticación | Librería |
|---|---|---|---|---|
| Clientes → TicketPremium | HTTP/1.1 REST (puerto 8080) | JSON (UTF-8) | `Authorization: Bearer <token>` | `java.net.http.HttpClient` (web, consola, escritorio), `HttpURLConnection` (Android) + Gson |
| TicketPremium → FIFA | HTTP REST | JSON | `X-Api-Key` | `java.net.http.HttpClient` (timeout 5 s conexión, 15 s respuesta) |
| TicketPremium → Banco | HTTP REST | JSON | `X-Api-Key` | igual |
| TicketPremium → Frankfurter | HTTPS REST | JSON | ninguna (API pública) | `HttpClient`, tasa en caché 30 min |
| Servidores → MySQL | JDBC (MySQL protocol) | SQL | usuario por base (`tp_*_app`) | `mysql-connector-j` |
| PC → RDS | Túnel AWS SSM (puerto local 3307) | — | IAM | AWS CLI + Session Manager |
| Navegador → CLIWEB | HTTP + HTML | formularios | cookie de sesión `HttpOnly`, `SameSite=Lax` + token CSRF | Jakarta Servlet/JSP |
| Mapas | HTTPS | teselas PNG | — | Leaflet + OpenStreetMap (web), JXMapViewer2 (escritorio) |
| Código QR | — | PNG | — | ZXing en el servidor |

**Errores:** todos los servidores responden con `application/problem+json` (RFC 9457) y un campo
`codigo` propio (ej. `CRE-002`). Así cualquier cliente muestra el mismo mensaje.

**REST vs SOAP (pregunta segura):** el enunciado dice SOAP, pero el examen indicó hacerlo **RESTful**.
Se usa JAX-RS (Jakarta REST) en vez de JAX-WS. Lo que pide el enunciado se mantiene: servicios
web, dos empresas separadas, integración solo por servicios.

---

## 3. Rutas (base `/api/v1` en los tres)

### 3.1 WS_FIFA_JAVA_REST — Federación (todas exigen `X-Api-Key`)

| Método | Ruta | Caso del Word |
|---|---|---|
| GET | `/partidos` | Punto 3: partidos con FECHA ≥ fecha actual (`fifa.fechaReferencia` configurable) |
| GET | `/partidos/{codigo}/localidades` | Punto 4: localidades con precio y DISPONIBILIDAD > 0 |
| GET | `/partidos/{codigo}/asientos` | Asientos del partido (para armar el mapa) |
| POST | `/localidades/{codigo}/decrementos` | Punto 5: baja la DISPONIBILIDAD. Cuerpo `{cantidad, asientos[]}` |

### 3.2 WS_BANCO_JAVA_REST — Core bancario + módulo de crédito (todas `X-Api-Key`)

| Método | Ruta | Para qué |
|---|---|---|
| GET | `/clientes/sujeto-credito?cedula=` | Aplica las 4 reglas: es cliente, depósito último mes, no hombre < 25, sin crédito activo |
| GET | `/clientes/{cedula}/monto-maximo` | ((prom. depósitos 3m − prom. retiros 3m) × 30 %) × 6 |
| GET | `/clientes/{cedula}/cuentas` | Cuentas y saldos (para pagar con QR) |
| GET | `/creditos/simulacion?monto=&cuotas=` | Tabla de amortización sin guardar (comprobar 450 / 6 = 78.65) |
| POST | `/creditos` | Otorga el crédito: revalida reglas y monto, guarda crédito + amortización |
| GET | `/creditos/{codigo}` | Crédito con su tabla de amortización |
| POST | `/cobros-qr` | Crea un cobro QR (token, vence en 10 min) |
| GET | `/cobros-qr/{token}` | Estado del cobro (PENDIENTE, PAGADO, EXPIRADO) |
| POST | `/cobros-qr/{token}/pagos` | Paga: debita la cuenta del cliente, acredita a TicketPremium (valida saldo) |

### 3.3 WS_TICKETPREMIUM_JAVA_REST — Comercializadora

Leyenda: 🌐 público · 🔒 requiere sesión · 👑 solo ADMIN

| Método | Ruta | Acceso | Para qué |
|---|---|---|---|
| POST | `/sesiones` | 🌐 | Login (`usuario` = cédula o correo, `clave`) → token |
| DELETE | `/sesiones/actual` | 🔒 | Logout |
| GET | `/partidos/disponibles` | 🌐 | Funcionalidad 1 (llama a FIFA `/partidos`) |
| GET | `/partidos/{c}/localidades` | 🌐 | Funcionalidad 2 (llama a FIFA) |
| GET | `/partidos/{c}/mapa-estadio` | 🔒 | Mashup del estadio: LIBRE/RESERVADO/VENDIDO; 👑 ve factura, cliente y ocupante |
| GET/POST/PUT/DELETE | `/paises` `/estadios` `/localidades` `/partidos` | GET 🌐, escritura 👑 | CRUD |
| GET/POST/PUT/DELETE | `/clientes` | 👑 | CRUD de clientes (clave con BCrypt) |
| GET / POST | `/reservas` | 🔒 | Carrito: ver / reservar asientos (10 min, máx. 20) |
| DELETE | `/reservas/{asiento}` | 🔒 | Liberar un asiento del carrito |
| POST | `/facturas/cotizacion` | 🔒 | Calcula subtotal, descuento 12 %, IVA 15 %, total (no guarda) |
| POST | `/facturas` | 🔒 | Funcionalidad 3: registra la compra (EFECTIVO, CREDITO o QR) |
| GET | `/facturas` · `/facturas/{n}` | 🔒 | Mis compras (👑 ve todas) / detalle |
| POST | `/facturas/{n}/pago-qr` | 🔒 | Paga una factura PENDIENTE desde una cuenta (`{cuenta}`) |
| GET | `/facturas/{n}/amortizacion` | 🔒 | Tabla de amortización (la trae del Banco) |
| GET | `/facturas/{n}/qr` | 🔒 | Imagen PNG del QR |
| GET | `/banca/evaluacion-credito` · `/banca/cuentas` | 🔒 | Pasarela al Banco para el usuario de la sesión |
| GET | `/reportes/ventas-partido/{c}` | 👑 | Funcionalidad 4: Resumen de Ventas de un Partido |
| GET | `/conversiones?monto=&a=MXN\|CAD\|EUR` | 🌐 | Mashup de monedas (Frankfurter) |

---

## 4. Flujos (cómo se comunican paso a paso)

### 4.1 Ver partidos y localidades
1. Cliente → `GET /partidos/disponibles` (TicketPremium).
2. TicketPremium → `GET /partidos` (FIFA, con `X-Api-Key`) → FIFA filtra FECHA ≥ hoy en `fifadb`.
3. TicketPremium le agrega el nombre del estadio (de `ticketpremiumdb`) y responde.
4. Al elegir partido: `GET /partidos/{c}/localidades` → FIFA devuelve solo DISPONIBILIDAD > 0.

### 4.2 Reservar (carrito)
1. Cliente → `POST /reservas {asientos[]}` con Bearer.
2. TicketPremium marca los asientos RESERVADO en `ticketpremiumdb` con su cédula y hora.
3. A los 10 min sin pagar vuelven a LIBRE (se limpian al consultar).

### 4.3 Comprar en EFECTIVO
1. `POST /facturas/cotizacion` → 12 % de descuento, IVA 15 % sobre (subtotal − descuento).
2. `POST /facturas {metodoPago: EFECTIVO, asientos+ocupantes}`.
3. En **una transacción JDBC**: verifica que las reservas sean suyas y vigentes → inserta factura y detalles.
4. Por cada localidad: TicketPremium → FIFA `POST /localidades/{loc}/decrementos` (punto 5 del Word).
5. Marca los asientos VENDIDO y hace commit. Si FIFA falla → rollback local.

### 4.4 Comprar a CRÉDITO DIRECTO
1. Cotización: TicketPremium → Banco `GET /clientes/sujeto-credito` (muestra si es sujeto y el máximo).
2. `POST /facturas {metodoPago: CREDITO, plazoMeses 3-18}`.
3. TicketPremium → Banco `POST /creditos {cedula, monto=total, plazoMeses, referencia=factura}`.
4. El **Banco** vuelve a validar las 4 reglas (CRE-001) y que total ≤ monto máximo (CRE-002);
   si aprueba, guarda el crédito y la amortización (16.5 % anual, cuota fija) en `bancodb`.
5. TicketPremium guarda la factura con el código de crédito → decrementa en FIFA → VENDIDO.

### 4.5 Pagar con QR (extra)
1. `POST /facturas {metodoPago: QR}` → TicketPremium → Banco `POST /cobros-qr` → token.
2. Factura queda **PENDIENTE**; el QR contiene `TICKETPREMIUM|PAY|<token>`.
3. Cliente elige cuenta → `POST /facturas/{n}/pago-qr {cuenta}` → Banco `POST /cobros-qr/{token}/pagos`.
4. Banco bloquea la fila (`SELECT … FOR UPDATE`), valida saldo (CTA-002), debita al cliente y acredita a TicketPremium.
5. TicketPremium emite la factura → decrementa FIFA → VENDIDO. Si el QR venció → factura ANULADA.

### 4.6 Reporte y mapa del estadio
- **Reporte:** consulta agrupada por localidad en `ticketpremiumdb` (vendidos, total recaudado).
- **Mapa:** 230 asientos por partido (5 localidades). El ADMIN ve en cada VENDIDO: factura, cliente y ocupante.

---

## 5. Seguridad, datos y errores

- **Entre servidores:** `X-Api-Key` comparada en tiempo constante (`MessageDigest.isEqual`). Sin clave → 401.
- **Usuarios:** clave con **BCrypt**; el login usa un hash falso cuando el usuario no existe (mismo tiempo de respuesta).
- **Sesión:** token opaco UUID en memoria (`GestorToken`), vence a los 30 min sin uso. Roles ADMIN / CLIENTE.
- **Web:** cookie `HttpOnly` + `SameSite=Lax`, cambio de id de sesión al login, **filtro CSRF**, páginas `no-store`.
- **BD:** un usuario MySQL por base con permisos solo sobre su base; `PreparedStatement` siempre (sin SQL injection);
  claves en `db.properties` fuera de git; RDS privada, solo accesible por túnel SSM.
- **Concurrencia:** transacciones JDBC y `FOR UPDATE` para que dos personas no compren el mismo asiento.

**Códigos de error para mencionar:**

| Código | HTTP | Significado |
|---|---|---|
| AUTH-001 / AUTH-003 / AUTH-005 | 401 / 401 / 403 | Clave mala / sesión vencida / no es ADMIN |
| ASI-002 / ASI-003 | 409 | Asiento ya vendido / reserva vencida |
| CRE-001 / CRE-002 / CRE-003 | 409 / 409 / 400 | No es sujeto / supera el máximo / plazo fuera de 3-18 |
| CTA-002 | 409 | Saldo insuficiente (QR) |
| FAC-004 | 409 | QR vencido, factura anulada |
| LOC-002 | 409 | La localidad ya no tiene disponibilidad en FIFA |
| EXT-001 | 502 | FIFA, banco o Frankfurter no respondieron |

---

## 6. Guion de demostración (≈10 min)

1. **Arquitectura:** mostrar Payara con los 3 WAR + la web desplegados, y `02. MER` (3 bases).
2. **FIFA directo:** `curl` a `/partidos` y `/partidos/PAR-001/localidades` con `X-Api-Key`; sin la clave → 401.
3. **Funcionalidad 1 y 2 en los 4 clientes:** listar partidos y abrir localidades (web, escritorio, consola, móvil).
4. **Efectivo** (maria.gomez): 2 partidos, varias localidades, ocupantes → factura con 12 % y IVA.
   Volver a pedir localidades en FIFA: la disponibilidad bajó.
5. **Crédito aprobado** (juan.perez, 6 meses) → tabla de amortización. `curl` a `/creditos/simulacion?monto=450&cuotas=6` → 78.65.
6. **Crédito rechazado:** carlos.lopez (crédito activo), pedro.ramirez (hombre < 25), ana@email.com (supera máximo).
7. **QR** (maria.garcia): factura PENDIENTE → elegir cuenta → PAGADA; saldo bajó en el banco.
8. **ADMIN:** reporte de ventas, mapa del estadio (factura/cliente/ocupante), CRUD de un catálogo.
9. **Extras:** conversión de moneda en el carrito, mapa de estadios en Inicio.

Usuarios y claves: `03. BDD/README.txt`. Claves de API y BD: archivo de claves fuera del repo.

---

## 7. Preguntas probables y respuesta corta

**¿Por qué los clientes no llaman directo a FIFA o al Banco?**
Porque la clave de API de esos servicios solo la tiene TicketPremium; un cliente móvil no debe guardar
secretos de otra empresa. Además las reglas (IVA, descuento, crédito) quedan en un solo lugar.

**¿Dónde se aplica el IVA y el descuento?**
En `CalculadoraFactura` del servidor TicketPremium: descuento 12 % solo en EFECTIVO; IVA 15 % sobre
(subtotal − descuento). Los clientes solo muestran lo que devuelve `/facturas/cotizacion`.

**¿Quién decide si se aprueba el crédito?**
El **Banco**. TicketPremium solo consulta y pide; el Banco revalida reglas y monto en `POST /creditos`,
así nadie puede saltarse la validación llamando a TicketPremium con otros datos.

**¿Cómo se calcula la cuota?**
Cuota = Monto / ((1 − (1 + i)^−n) / i), con i = 16.5 % / 12 y n = plazo. La última cuota ajusta el
redondeo para que el saldo termine en 0.00. Igual a la función PAGO de Excel.

**El Word dice 35 % y la fórmula 30 %.**
Se implementó la fórmula escrita (30 %), que es la que trae el ejemplo.

**¿Por qué FECHA ≥ 2026-06-01 si hoy es otra fecha?**
Los partidos son de junio-julio 2026; para que haya datos se usa `fifa.fechaReferencia`
(MicroProfile Config). Si se quita, toma la fecha real y la regla funciona igual.

**¿Qué pasa si la FIFA se cae a mitad de una compra?**
Se hace rollback en TicketPremium y se responde EXT-001. Limitación conocida: no hay transacción
distribuida; si el banco ya aprobó un crédito o cobró un QR queda registrado en el log para conciliar.
Mejora: servicio de reverso (patrón SAGA).

**¿Cómo evitan que dos personas compren el mismo asiento?**
Reserva previa a nombre del cliente con vencimiento, verificación dentro de la transacción y
estado VENDIDO; si otro ya lo tiene → ASI-002.

**¿Por qué tres bases y no una?**
Son tres empresas distintas (Banco, FIFA, TicketPremium); cada una es dueña de sus datos y solo
se comparten por servicios web, como pide el enunciado.

**¿Qué es un mashup aquí?**
Combinar servicios de terceros: Frankfurter (monedas), OpenStreetMap (mapa de estadios), ZXing (QR)
y la plantilla del estadio que une datos de FIFA y de facturas.

**¿Qué formato devuelven los errores?**
`application/problem+json` (RFC 9457) con `status`, `title`, `detail` y `codigo`.
