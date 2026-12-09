# Diapositivas de la Persona 2: nube, EF Core, servidor y consola (TG.2.2 SOAP .NET)

Texto para que la Persona 3 arme el `.pptx` con la paleta "Azul". Una sección por diapositiva. Las capturas
salen de `03. BDD/02. EVIDENCIAS_AWS` y de la salida de las pruebas.

## 1. La base de datos en la nube
- **SQL Server Express 2022 en AWS RDS** (`grupo03-mssql`, us-east-2), privada.
- Desde la PC por un **túnel SSM** (`127.0.0.1,1434`); desde la EC2 por la red privada de la VPC.
- Una sola base `eurekabank` con **15 tablas**, compartida por TG.2.2 y TG.2.4.
- Usuario `eureka` con solo SELECT, INSERT y UPDATE.
- *Captura:* consola de RDS + túnel abierto.

## 2. Entity Framework Core (Database First)
- La base ya existía: `Scaffold-DbContext` genera `EurekaBankContext` y 15 entidades.
- Sin migraciones: el esquema lo definen los scripts (el usuario de la aplicación no puede hacer DDL).
- Consultas en LINQ; bloqueos con `FromSqlInterpolated` (`UPDLOCK, ROWLOCK`), siempre parametrizados.
- Clases `partial`: la lógica propia queda aparte y se puede volver a generar.

## 3. Arquitectura del servidor
- **EurekaNube.Nucleo**: el mismo núcleo para SOAP (TG.2.2) y REST (TG.2.4), comprobado con `diff -r`.
- Fachada SOAP con **CoreWCF** en ASP.NET Core (.NET 10): 7 servicios y su WSDL, puerto 8196.
- Capas: fachadas → token y rol → servicios → EF Core / APIs externas.
- *Diagrama:* el de la sección 1 del README del grupo.

## 4. Tres roles, seguridad en el servidor
- **Administrador** (clientes, comercios, todos los cobros), **Cajero** (ventanilla) y **Cliente** (banca en línea).
- SHA-256 para empleados, **BCrypt** para clientes y bloqueo de 5 minutos tras 5 fallos.
- Cada operación comprueba el rol (AUTH-005); lo ajeno responde igual que lo inexistente (CTA-001): sin IDOR.

## 5. El mashup en el servidor
- **Frankfurter**: tasas con soles, caché de 30 minutos y tasa anterior con aviso si la API cae.
- **OSRM** `route` (alternativas y pasos en español) y `table` (**agencia más conveniente** por tiempo).
- Si OSRM no responde: línea recta (**Haversine**) con aviso.
- **QRCoder**: imagen PNG del cobro.

## 6. Pago con QR dinámico y ACID
- El comercio genera un **cobro**: importe, vencimiento y token aleatorio; el QR es una URL sin datos sensibles.
- El pago no recibe importe: se cobra el guardado en la base.
- Una transacción: idempotencia → bloquear el cobro y las dos cuentas en orden → débito 011 + crédito 012 → cobro
  `PAGADO` → comprobante. Cualquier error hace rollback de todo.
- Dos pagos del mismo cobro: solo uno gana. 10 pagos simultáneos: saldo exacto.

## 7. Cliente consola
- Login con selector Empleado / Cliente y menú según el rol.
- El QR se pega (URL o token); el dueño del comercio guarda el PNG del cobro.
- *Captura:* pago de un cobro y agencia más conveniente.

## 8. Pruebas
- 18 pruebas con `Main` (servidor y consola), todas en **PRUEBA APROBADA**.
- Los **14 casos de la tabla 29** del taller, con el resultado real de cada uno.
- *Captura:* `PruebaCobroQR` contra AWS RDS.

## 9. Despliegue
- EC2 Windows + **IIS** con .NET 10 Hosting Bundle, en la misma VPC que la RDS.
- La cadena de conexión va en una variable de entorno; nada de claves en el repositorio.
- *Captura:* servidor publicado abierto desde otra red.
