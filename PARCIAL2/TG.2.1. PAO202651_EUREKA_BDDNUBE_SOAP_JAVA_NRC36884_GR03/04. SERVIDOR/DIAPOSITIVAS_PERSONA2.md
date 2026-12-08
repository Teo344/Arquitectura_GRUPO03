# Diapositivas de la Persona 2: nube, servidor y consola (TG.2.1 SOAP)

Texto para que la Persona 3 arme el `.pptx` con la paleta "Azul". Una sección por diapositiva. Las capturas
salen de `03. BDD/02. EVIDENCIAS_AWS` y de la salida de las pruebas.

## 1. La base de datos en la nube
- MySQL 8.4 en **AWS RDS** (`grupo03-mysql`, us-east-2), privada.
- El servidor llega por un **túnel SSM** a `127.0.0.1:3307`; ningún cliente tiene credenciales.
- Una sola base `eurekabank` con **15 tablas**, compartida por TG.2.1, TG.2.3 y el Taller 2.3.
- Usuario `eureka` con solo SELECT, INSERT y UPDATE.
- *Captura:* consola de RDS + túnel abierto.

## 2. Arquitectura del servidor
- Núcleo bancario **orientado a servicios** con fachada SOAP (JAX-WS) en Payara 7.
- Capas: fachadas → seguridad (token + rol) → servicios → DAO JDBC (pool HikariCP) / APIs externas.
- El núcleo (modelo, datos, servicios, seguridad, integracion) es el mismo que en el servidor REST.
- *Diagrama:* el de la sección 1 del README del grupo.

## 3. Dos actores, un contrato
- **Cajero** (ventanilla, SHA-256) y **Cliente** (banca en línea, BCrypt, bloqueo tras 5 fallos).
- El token lleva el rol; cada operación lo comprueba (AUTH-005). Una cuenta ajena responde CTA-001.
- 6 servicios, 21 operaciones (RF-01 a RF-19).

## 4. El mashup en el servidor
- **Frankfurter v2** (tasas con soles): caché de 30 min y tasa anterior con aviso si la API cae.
- **OSRM** (rutas): alternativas, la más rápida, la más corta y pasos en español.
- **ZXing**: imagen PNG del QR en base64.
- Cualquier cliente recibe el mismo resultado, incluida la consola.

## 5. Pago con QR ACID
- Una sola transacción: idempotencia → validar QR y comercio → **FOR UPDATE en orden** → moneda y saldo →
  débito 011 + crédito 012 → pago.
- Cualquier error hace rollback de todo (prueba QR14: falla después del débito).
- 10 pagos simultáneos: saldo exacto. 5 envíos con la misma clave: un solo cobro.

## 6. Cliente consola
- Login con selector Cajero / Cliente y menú por rol.
- Agencias como tabla y ruta con pasos; el QR se pega como token; el cajero guarda el PNG del QR.
- *Captura:* pago con QR y ruta a una agencia.

## 7. Pruebas
- 16 clases con `main()` (servidor y consola), todas en **PRUEBA APROBADA**.
- Cubren TG.1.1, roles, conversión y rutas (reales y caídas), QR01–QR16, concurrencia y cuadre de saldos.
