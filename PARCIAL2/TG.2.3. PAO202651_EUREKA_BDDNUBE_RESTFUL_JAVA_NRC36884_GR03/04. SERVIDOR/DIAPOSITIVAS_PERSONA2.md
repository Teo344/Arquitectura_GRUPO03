# Diapositivas de la Persona 2: nube, servidor y consola (TG.2.3 REST)

Texto para que la Persona 3 arme el `.pptx` con la paleta "Azul". Una sección por diapositiva. Las capturas
salen de `03. BDD/02. EVIDENCIAS_AWS` y de la salida de las pruebas.

## 1. La base de datos en la nube
- MySQL 8.4 en **AWS RDS** (`grupo03-mysql`, us-east-2), privada.
- El servidor llega por un **túnel SSM** a `127.0.0.1:3307`; ningún cliente tiene credenciales.
- Una sola base `eurekabank` con **15 tablas**, compartida por TG.2.1, TG.2.3 y el Taller 2.3.
- Usuario `eureka` con solo SELECT, INSERT y UPDATE.
- *Captura:* consola de RDS + túnel abierto.

## 2. Arquitectura del servidor
- Núcleo bancario **orientado a servicios** con fachada REST (JAX-RS, JSON-B) en Payara 7, base `/api`.
- Capas: recursos → filtro Bearer (token + rol) → servicios → DAO JDBC (pool HikariCP) / APIs externas.
- **El mismo núcleo que el servidor SOAP**: solo cambian la fachada y 4 archivos del protocolo
  (excepción, filtro de autenticación, CORS y `@Protegido`). Se comprueba con `diff -r`.
- *Diagrama:* el de la sección 1 del README del grupo.

## 3. Dos actores, un contrato
- **Cajero** (ventanilla, SHA-256) y **Cliente** (banca en línea, BCrypt, bloqueo tras 5 fallos).
- El token viaja en `Authorization: Bearer` y lleva el rol; cada operación lo comprueba.
- Códigos HTTP del contrato: 401 sesión, **403 rol no autorizado**, **404 cuenta ajena o inexistente**,
  503 servicio externo caído, 400 datos inválidos.
- 7 recursos, 21 rutas (RF-01 a RF-19).

## 4. El mashup en el servidor
- **Frankfurter v2** (tasas con soles): caché de 30 min y tasa anterior con aviso si la API cae.
- **OSRM** (rutas): alternativas, la más rápida, la más corta y pasos en español.
- **ZXing**: imagen PNG del QR en base64.
- Cualquier cliente recibe el mismo JSON, incluida la consola.

## 5. Pago con QR ACID
- `POST /pagos` es una sola transacción: idempotencia → validar QR y comercio → **FOR UPDATE en orden** →
  moneda y saldo → débito 011 + crédito 012 → pago.
- Cualquier error hace rollback de todo (prueba QR14: falla después del débito).
- 10 `POST /pagos` simultáneos: saldo exacto. 5 envíos con la misma clave: un solo cobro.

## 6. Cliente consola
- Login con selector Cajero / Cliente y menú por rol.
- Comparte modelo, controlador y vista con la consola SOAP: solo cambia la clase de servicio
  (`ClienteRESTEureka`: HttpClient, Bearer y Gson).
- *Captura:* pago con QR y ruta a una agencia.

## 7. Pruebas
- 16 clases con `main()` (servidor y consola), todas en **PRUEBA APROBADA**.
- Comprueban el código de error **y el código HTTP** de cada respuesta.
- Cubren TG.1.3, roles, conversión y rutas (reales y caídas), QR01–QR16, concurrencia por HTTP y cuadre de
  saldos.
