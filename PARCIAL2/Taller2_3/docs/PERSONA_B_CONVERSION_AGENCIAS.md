# Persona B: conversión de monedas y agencias

Módulo del Mashup EurekaBank (Taller 2.3) que integra datos propios de EurekaBank con servicios externos:

| Fuente | Qué aporta | Dónde se integra |
|--------|------------|------------------|
| MySQL en AWS RDS (`agencias`, `cuenta`) | Agencias con sus coordenadas y saldos de las cuentas | Hibernate/JPA en el servidor |
| API REST Frankfurter v2 | Tasas de cambio de referencia y su fecha | `FrankfurterClient`, en el servidor |
| OpenStreetMap + Leaflet | Cartografía y mapa interactivo | `js/mapa.js`, en el navegador |
| Geolocation API del navegador | Ubicación del cliente, con su permiso | `js/mapa.js`, en el navegador |
| OSRM (servidor público) | Rutas alternativas, distancia, duración y pasos | `js/mapa.js`, en el navegador |
| Nominatim (OpenStreetMap) | Coordenadas de una dirección escrita a mano | `js/mapa.js`, en el navegador; solo si el cliente escribe una dirección |

Rutas: `/conversion`, `/agencias` y `/api/agencias`. Todas exigen sesión: `FiltroSesion` redirige al login, o responde 401 en JSON para `/api/*`.

---

## 1. Requerimientos funcionales

### RF08: Conversión monetaria

Consultar tasas de cambio mediante una API REST externa.

| # | Criterio de aceptación | Caso |
|---|------------------------|------|
| 1 | Con un importe y dos códigos ISO 4217 válidos, se muestran el importe convertido, la tasa, la **fecha de referencia** y el proveedor. | API01, API02, API03, INT04 |
| 2 | El importe convertido es `importe × tasa`, con 2 decimales y redondeo `HALF_UP`. La tasa se muestra con 4 decimales. | API03 |
| 3 | Si las monedas son iguales, se devuelve el mismo importe **sin llamar a la API**. | API06 |
| 4 | Una moneda que el proveedor no conoce (por ejemplo `XYZ`) produce un mensaje claro, sin traza. | API04 |
| 5 | Un código mal escrito (`usd`, `US`) o un importe negativo, vacío o no numérico se rechazan con un mensaje claro. | API04b |
| 6 | Si la API no responde (sin red, timeout de 10 s al conectar y 15 s por petición, o error 5xx), se informa que el servicio externo no está disponible y la aplicación sigue funcionando. | API05 |
| 7 | La tasa de cada par se guarda en caché durante 30 minutos (configurable con `conversion.cacheMinutos`). Si la API falla y hay una tasa anterior en caché, se usa con una advertencia que indica su fecha. | Caché |
| 8 | La conversión es informativa: **no modifica ningún saldo**. | — |

### RF09: Conversión de saldos

Calcular el equivalente de un saldo en otra moneda.

| # | Criterio de aceptación | Caso |
|---|------------------------|------|
| 1 | En `/conversion`, la sección "Mis saldos" lista las cuentas del cliente con su saldo leído de MySQL y su equivalente en la moneda de destino elegida. | INT01, INT02 |
| 2 | Cada fila muestra la tasa y la fecha de la tasa usadas. | INT04 |
| 3 | Si la API no responde, **los saldos se muestran igual**, sin convertir, con el aviso "No fue posible obtener la tasa de cambio". | INT03 |
| 4 | El dashboard de la Persona A reutiliza `ConversionService.convertir(BigDecimal, String, String)`, una firma que no cambia. | — |

---

## 2. Diseño

### 2.1 Clases (MVC + POO)

| Capa | Clase | Responsabilidad |
|------|-------|-----------------|
| Model | `Agencia` | Entidad JPA de la tabla `agencias` |
| Model | `TasaCambio` (record) | Tasa entregada por un proveedor: origen, destino, tasa, fecha y proveedor |
| Model | `ResultadoConversion`, `SaldoConvertido` | Resultados que muestra la vista |
| Model | `AgenciaJson` (record) | DTO de `/api/agencias`: no expone `id_agencia`, `estado` ni `fecha_registro` |
| Repository | `AgenciaRepository` | `listarActivas(em)`, `buscarPorCodigo(em, codigo)` |
| Integration | `ExchangeRateProvider` (interfaz) | Contrato del proveedor de tasas: **abstracción y polimorfismo** |
| Integration | `FrankfurterProvider` | Implementación con Frankfurter (adaptador) |
| Integration | `FrankfurterClient` | HTTP con `java.net.http.HttpClient` y JSON con Jackson (`BigDecimal` exacto) |
| Integration | `ServicioExternoException`, `MonedaNoAdmitidaException` | Errores con mensajes que se pueden mostrar al usuario |
| Service | `ConversionService` | Validaciones, caché, respaldo con tasa anterior, redondeo y saldos convertidos |
| Service | `AgenciaService` | Solo agencias activas y con coordenadas válidas; registra en el log las excluidas |
| Controller | `ConversionServlet`, `AgenciasServlet`, `AgenciaApiServlet` | HTTP: formulario, página del mapa y servicio REST JSON (Gson) |
| View | `conversion.jsp`, `agencias.jsp`, `js/mapa.js`, `css/conversion.css`, `css/agencias.css` | Diseño "Azul" de EurekaBank |

`ConversionService` recibe un `ExchangeRateProvider` en su constructor. La aplicación usa `FrankfurterProvider`; las pruebas inyectan uno falso que simula la caída de la API (API05, INT03) sin cortar internet. Para cambiar de proveedor basta con crear otra implementación, sin tocar el servicio ni los controladores.

### 2.2 Conversión: secuencia

```mermaid
sequenceDiagram
    actor C as Cliente
    participant S as ConversionServlet
    participant CS as ConversionService
    participant BD as MySQL (RDS)
    participant F as Frankfurter v2
    C->>S: POST /conversion (importe, origen, destino, csrf)
    S->>CS: convertir(importe, origen, destino)
    alt tasa en caché vigente
        CS-->>S: resultado (desdeCache)
    else
        CS->>F: GET /v2/rate/{origen}/{destino}
        F-->>CS: {date, base, quote, rate}
        CS-->>S: resultado
    end
    S->>CS: convertirSaldos(cliente, destino)
    CS->>BD: cuentas del cliente (JPA)
    CS-->>S: saldos + equivalentes (o saldos + aviso si F no responde)
    S-->>C: conversion.jsp
```

### 2.3 Agencias, mapa y rutas: secuencia

MySQL almacena las agencias y sus coordenadas. Las rutas las calcula OSRM a partir de la ubicación del cliente y de las coordenadas de la agencia. Las dos fuentes se combinan **en el navegador**, así que la ubicación del cliente nunca llega al servidor de EurekaBank.

```mermaid
sequenceDiagram
    actor C as Cliente (navegador)
    participant J as js/mapa.js + Leaflet
    participant API as /api/agencias
    participant AS as AgenciaService
    participant BD as MySQL (RDS)
    participant OSM as Teselas OSM
    participant G as Geolocation API
    participant R as OSRM
    C->>J: abre /agencias
    J->>OSM: teselas del mapa de Quito (MAP01)
    J->>API: fetch GET (cookie de sesión)
    API->>AS: obtenerAgenciasDisponibles()
    AS->>BD: agencias con estado = 'ACTIVA'
    AS-->>API: excluye y registra en el log las de coordenadas inválidas (MAP12)
    API-->>J: JSON (DTO)
    J-->>C: marcadores y lista (MAP02)
    C->>J: "Usar mi ubicación"
    J->>G: getCurrentPosition()
    G-->>J: coordenadas, o permiso denegado con aviso (MAP05, MAP06)
    C->>J: elige una agencia (MAP07)
    J->>R: /route/v1/driving/lon,lat;lon,lat?alternatives=true&steps=true
    R-->>J: rutas con distance, duration, geometry y steps
    J-->>C: alternativas, ruta elegida e instrucciones (MAP08–MAP10)
```

Si OSRM no responde (sin red, error 429 o 15 s sin respuesta, cortado con `AbortController`), aparece el aviso "El servicio de rutas no está disponible" y **el mapa y las agencias siguen visibles** (MAP11).

### 2.4 Decisiones

- **Frankfurter v2.** La v1 solo publica las tasas del BCE y no tiene PEN, la moneda de las cuentas en soles. La v2 sí la tiene (`/v2/rate/USD/PEN`).
- **Monedas.** El formulario sugiere PEN, USD, EUR y otras, pero acepta cualquier código ISO que publique Frankfurter. El servlet pasa el texto a mayúsculas; el servicio solo acepta `[A-Z]{3}`.
- **Validación de coordenadas en el servicio, no en la tabla.** La tabla no tiene CHECK de rango a propósito, para poder probar MAP12. `AgenciaService` excluye latitudes fuera de [-90, 90], longitudes fuera de [-180, 180] y el punto (0, 0).
- **Ubicación manual.** El taller pide no obligar a compartir la ubicación. El cliente puede escribir `lat, lon`, escribir una dirección (se busca en Nominatim, limitado a Ecuador) o tocar el mapa.
- **Criterio de ruta.** "Más rápida" elige la alternativa con menor `duration` y "Más corta", la de menor `distance`. El cliente también puede elegir una alternativa a mano. Las instrucciones de `steps[].maneuver` se traducen al español.
- **Seguridad.** Los datos de la base se insertan con `textContent` (sin XSS) y las JSP usan `<c:out>`. El POST de conversión lleva el token CSRF. Los errores no muestran trazas ni URLs internas.

---

## 3. Pruebas

Clases con `main()`, sin framework, que terminan en `PRUEBA APROBADA`:

Lo más simple es abrir la clase en el IDE y usar *Run File*. Desde la terminal se corren con `java` y el classpath de Maven:

```powershell
cd PARCIAL2\Taller2_3\EurekaBankMashup
mvn -q compile dependency:build-classpath "-Dmdep.outputFile=target/cp.txt" "-Dmdep.includeScope=compile"
$cp = "target/classes;" + (Get-Content target/cp.txt)
java -cp $cp ec.edu.monster.pruebas.PruebaConversion           # agregar --sin-bd para omitir INT01–INT03
java -cp $cp ec.edu.monster.pruebas.PruebaAgencias
```

`mvn exec:java` **no sirve** para estas pruebas, ni para `PruebaConexion`: Hibernate falla con `NoClassDefFoundError: org/hibernate/jpa/internal/JpaLogger` dentro del cargador de clases del plugin. `includeScope=compile` hace falta porque la API de JPA llega con `jakartaee-api`, que tiene scope `provided`.

### 3.1 Servicio REST (Frankfurter)

| Caso | Prueba | Resultado esperado | Cómo se verifica | Resultado |
|------|--------|--------------------|------------------|-----------|
| API01 | USD → EUR | Obtener la tasa | `PruebaConversion` | ✅ 1 USD = 0.9134 EUR (30/11/2026) |
| API02 | EUR → USD | Obtener la tasa | `PruebaConversion` | ✅ 1 EUR = 1.0948 USD |
| API03 | 100 USD → EUR | Calcular el importe convertido | `PruebaConversion` | ✅ 91.34 EUR |
| API04 | Moneda no admitida (`XYZ`, `usd`) | Error controlado | `PruebaConversion` y `/conversion` | ✅ "La moneda XYZ no es admitida…" |
| API05 | API no disponible | Informar que el servicio externo no está disponible | `PruebaConversion`, con un proveedor falso | ✅ |
| API06 | Monedas iguales | Devolver el importe original | `PruebaConversion` (0 llamadas a la API) | ✅ 250.00 |

### 3.2 Integración del mashup

| Caso | Fuente 1 | Fuente 2 | Resultado esperado | Cómo se verifica | Resultado |
|------|----------|----------|--------------------|------------------|-----------|
| INT01 | MySQL | Frankfurter | Mostrar el saldo y la tasa | `/conversion` con el cliente 00005 y `PruebaConversion` | ✅ 00100001: PEN 6,900.00, tasa 0.2634 → EUR 1,817.32 |
| INT02 | MySQL | Frankfurter | Mostrar el saldo convertido | Igual que INT01 | ✅ 00100002: USD 4,500.00 → EUR 4,110.30 |
| INT03 | MySQL | API no disponible | Mostrar el saldo y advertir | `PruebaConversion` (URL inválida y proveedor caído) | ✅ saldos visibles + aviso |
| INT04 | MySQL | Frankfurter | Mostrar la fecha de la tasa | `PruebaConversion` y `/conversion` | ✅ "Fecha de la tasa: 30/11/2026" |

### 3.3 Agencias y mapa

| Caso | Escenario | Resultado esperado | Cómo se verifica | Resultado |
|------|-----------|--------------------|------------------|-----------|
| MAP01 | Abrir el módulo de agencias | Se muestra el mapa | Navegador: `/agencias` | ⏳ |
| MAP02 | Consultar agencias | Se recuperan las agencias activas | `PruebaAgencias` y `/api/agencias` | ✅ 6 agencias (AGE001–AGE006) |
| MAP03 | Registrar una agencia nueva | Aparece al actualizar la consulta | `PruebaAgencias` o un `INSERT` y recargar | ✅ PRUEBA-MAP aparece |
| MAP04 | Agencia inactiva | No aparece en el mapa | `PruebaAgencias` (AGE007) | ✅ AGE007 y PRUEBA-MAP inactivas no aparecen |
| MAP05 | Autorizar la geolocalización | Se muestra la ubicación del cliente | Navegador (`localhost` o HTTPS) | ⏳ |
| MAP06 | Denegar la geolocalización | Se informa que no se obtuvo la ubicación | Navegador: bloquear el permiso | ⏳ |
| MAP07 | Seleccionar una agencia | Se muestran sus datos | Navegador | ⏳ |
| MAP08 | Calcular rutas | Se presentan las alternativas | Navegador | ⏳ |
| MAP09 | Ruta más rápida | Se dibuja la de menor duración | Navegador | ⏳ |
| MAP10 | Ruta más corta | Se dibuja la de menor distancia | Navegador | ⏳ |
| MAP11 | Servicio de rutas no disponible | Se informa sin bloquear el sistema | Navegador: DevTools → bloquear `router.project-osrm.org` | ⏳ |
| MAP12 | Agencia sin coordenadas válidas | Se excluye y se registra | `PruebaAgencias` (latitud 999 y punto 0,0) y el log de Payara | ✅ "Agencia PRUEBA-MAP excluida del mapa: latitud fuera de rango" |

✅ = probado el 30/11/2026 con MySQL local (`PruebaConversion` y `PruebaAgencias` terminan en `PRUEBA APROBADA`; `/conversion` y `/api/agencias` verificados por HTTP con sesión). ⏳ = se prueba en el navegador; faltan las capturas para las evidencias.

También verificado por HTTP: un POST a `/conversion` sin token CSRF responde 403, y el JSON de `/api/agencias` solo trae `codigo`, `nombre`, `direccion`, `ciudad`, `telefono`, `correo`, `horario`, `servicios`, `latitud` y `longitud`.

`PruebaAgencias` usa una sola agencia de prueba, `PRUEBA-MAP`: la crea la primera vez y después la reutiliza, porque el usuario `eureka` no tiene DELETE. Al terminar la deja **INACTIVA**.

---

## 4. Respuestas a las preguntas 1, 6 y 8

### Pregunta 1. ¿Por qué EurekaBank constituye un Mashup Web y no solamente una aplicación web tradicional?

Una aplicación web tradicional muestra solo sus propios datos: EurekaBank leería sus cuentas y movimientos de MySQL y nada más. Un mashup **combina en una misma pantalla datos propios con datos de fuentes externas independientes** y con eso produce información que ninguna de las fuentes tiene por separado.

En este proyecto eso ocurre dos veces:

- **Conversión de saldos.** El saldo de la cuenta 00100002 (USD 4,500.00) sale de MySQL en AWS; la tasa USD → EUR y su fecha salen de Frankfurter, un servicio que EurekaBank no controla. "Tu saldo equivale a EUR 4,110.30" es un dato nuevo que no está en ninguna de las dos fuentes.
- **Localizador de agencias.** Las agencias y sus coordenadas salen de MySQL; el mapa, de OpenStreetMap; la ubicación, del navegador del cliente; y las rutas, de OSRM. La aplicación solo combina las fuentes: la ruta hacia la agencia más cercana no existe en ninguna de ellas.

Además, el mashup tiene que convivir con fuentes que pueden fallar o cambiar. Por eso hay caché, timeouts y avisos, algo que una aplicación tradicional no necesita.

### Pregunta 6. ¿Qué sucedería si el servicio REST Frankfurter deja de funcionar?

En una implementación ingenua, la excepción de red llegaría al usuario como un error 500 y la página de conversión, o incluso el dashboard, dejaría de funcionar. En esta implementación se degrada de forma controlada:

1. **No se cuelga.** `FrankfurterClient` espera como máximo 10 s para conectar y 15 s por respuesta. Un timeout, un error de red o un 5xx se convierte en `ServicioExternoException`, con un mensaje apto para el usuario.
2. **Usa la última tasa conocida.** Si ese par de monedas se consultó antes, `ConversionService` usa la tasa en caché y avisa: "Se usa la tasa del 30/11/2026 porque el servicio de tasas no respondió". Mientras la caché esté vigente (30 min), ni siquiera se nota la caída.
3. **Si no hay tasa anterior**, el formulario muestra "El servicio externo de tasas de cambio no está disponible" (API05) y **los saldos de MySQL se muestran igual**, sin convertir (INT03).
4. **El resto del banco sigue funcionando.** La conversión es informativa y no participa en depósitos, retiros ni pagos, así que su caída no afecta ninguna operación ni ningún saldo.
5. **Se puede cambiar de proveedor.** `ConversionService` depende de la interfaz `ExchangeRateProvider`. Basta con escribir otro proveedor (por ejemplo, el BCE u otra API) y pasarlo al servicio, sin tocar controladores ni vistas.

### Pregunta 8. ¿Qué ventajas ofrece almacenar la base de datos en AWS RDS en lugar de instalar MySQL únicamente en el computador del desarrollador?

- **Una sola fuente de verdad para el grupo.** Las tres personas del taller, y los otros proyectos del grupo (TG.2.1 y TG.2.3), trabajan sobre la misma base `eurekabank` en `grupo03-mysql`. Con MySQL local, cada computador tendría datos distintos y la integración fallaría al juntar las ramas.
- **Disponibilidad independiente del computador.** La base sigue disponible aunque el computador del desarrollador esté apagado, se dañe o cambie. Con un MySQL local, la aplicación desplegada dependería de ese equipo.
- **Servicio administrado.** AWS se encarga de instalar y actualizar MySQL (8.4), del almacenamiento, de los respaldos automáticos y de la recuperación a un punto en el tiempo. En un MySQL local todo eso es manual.
- **Seguridad.** La instancia está en una subred privada, sin acceso público. Solo se llega por un túnel cifrado de AWS Systems Manager, a través de una EC2 puente, con un usuario IAM por integrante. Las credenciales no están en el código (`db.properties` no se sube al repo) y el usuario de la aplicación (`eureka`) solo tiene SELECT, INSERT y UPDATE.
- **Escalabilidad.** Si la aplicación creciera, se puede subir la clase de la instancia, agregar réplicas de lectura o activar Multi-AZ sin cambiar el código: solo cambia la URL de conexión.
- **Costo controlado.** Para no gastar créditos, la instancia se enciende y se apaga con `aws-bdd.ps1`, y se apaga sola a las 23:00.

A cambio, hay latencia de red, hace falta abrir el túnel para trabajar y existe un costo. Por eso en este taller se desarrolla con MySQL local y se usa RDS para integrar y sacar las evidencias.
