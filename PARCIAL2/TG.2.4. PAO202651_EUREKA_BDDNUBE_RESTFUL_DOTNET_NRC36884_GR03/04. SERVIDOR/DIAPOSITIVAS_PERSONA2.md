# Diapositivas de la Persona 2: nube, EF Core, servidor y consola (TG.2.4 REST .NET)

Texto para que la Persona 3 arme el `.pptx` con la paleta "Azul". Una sección por diapositiva. Las capturas
salen de `03. BDD/02. EVIDENCIAS_AWS` y de la salida de las pruebas.

## 1. La base de datos en la nube
- **SQL Server Express 2022 en AWS RDS** (`grupo03-mssql`, us-east-2), privada.
- Desde la PC por un **túnel SSM** (`127.0.0.1,1434`); desde la EC2 por la red privada de la VPC.
- Una sola base `eurekabank` con **15 tablas**, la misma de TG.2.2.
- *Captura:* consola de RDS + túnel abierto.

## 2. Un núcleo, dos fachadas
- **EurekaNube.Nucleo** (EF Core 10, Database First) es **idéntico** en SOAP y REST: se comprueba con `diff -r`.
- Solo cambia la fachada: CoreWCF en TG.2.2 y **ASP.NET Core Web API** aquí.
- Un cobro QR generado por SOAP se paga por REST, una sola vez: los dos servidores comparten la base.
- *Diagrama:* el de la sección 1 del README del grupo.

## 3. La API REST
- 9 controladores y **27 rutas** para RF-01 a RF-23, en el puerto 8197, con **Swagger**.
- JSON en camelCase, sin campos nulos; importes como número con 2 decimales.
- *Captura:* Swagger con las rutas.

## 4. Seguridad y códigos HTTP
- Token en `Authorization: Bearer`, con el rol; cada operación lo comprueba en el servidor.
- **401** sesión, **403** rol no permitido, **404** inexistente o ajeno (sin IDOR), **409** cobro ya pagado o cliente
  duplicado, **503** servicio externo caído.
- SHA-256 para empleados, **BCrypt** para clientes y bloqueo de 5 minutos tras 5 fallos.

## 5. El mashup en el servidor
- **Frankfurter**: tasas con soles, caché de 30 minutos y tasa anterior con aviso si la API cae.
- **OSRM** `route` (alternativas y pasos en español) y `table` (**agencia más conveniente** por tiempo).
- Si OSRM no responde: línea recta (**Haversine**) con aviso.

## 6. Pago con QR dinámico y ACID
- El comercio genera un **cobro**: importe, vencimiento y token aleatorio; el QR es una URL sin datos sensibles.
- `POST /pagos` no recibe importe: se cobra el guardado en la base.
- Idempotencia → bloquear el cobro y las dos cuentas en orden → débito 011 + crédito 012 → `PAGADO` → comprobante.
- 6 pagos a la vez del mismo cobro, 3 por SOAP y 3 por REST: **solo uno entra**.

## 7. Cliente consola
- La misma consola de TG.2.2: solo cambia la clase de servicio (`ClienteRESTEureka`).
- *Captura:* pago de un cobro y agencia más conveniente.

## 8. Pruebas
- 20 pruebas con `Main` (19 del servidor y la consola), todas en **PRUEBA APROBADA**.
- Comprueban el código de error **y el código HTTP**; incluyen los **14 casos de la tabla 29** y la prueba cruzada.
- *Captura:* `PruebaCobroQR` y `PruebaCruzadaSoapRest`.

## 9. Despliegue
- EC2 Windows + **IIS** con .NET 10 Hosting Bundle, junto al servidor SOAP y en la misma VPC que la RDS.
- La cadena de conexión va en una variable de entorno; nada de claves en el repositorio.
