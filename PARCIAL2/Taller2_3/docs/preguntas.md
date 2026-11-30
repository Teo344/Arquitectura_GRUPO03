# Preguntas del taller

| Preguntas | Quién responde |
|-----------|----------------|
| 1, 6 y 8 | Persona B |
| 3, 4 y 5 | Persona C |
| 2, 7, 9 y 10 | El grupo (primera versión de la Persona A, para revisar juntos) |

## Pregunta 1. ¿Por qué EurekaBank constituye un Mashup Web y no solamente una aplicación web tradicional?

Una aplicación web tradicional muestra solo sus propios datos: EurekaBank leería sus cuentas y movimientos de MySQL y nada más. Un mashup **combina en una misma pantalla datos propios con datos de fuentes externas independientes** y con eso produce información que ninguna de las fuentes tiene por separado.

En este proyecto eso ocurre dos veces:

- **Conversión de saldos.** El saldo de la cuenta 00100002 (USD 4,500.00) sale de MySQL en AWS; la tasa USD → EUR y su fecha salen de Frankfurter, un servicio que EurekaBank no controla. "Tu saldo equivale a EUR 4,110.30" es un dato nuevo que no está en ninguna de las dos fuentes.
- **Localizador de agencias.** Las agencias y sus coordenadas salen de MySQL; el mapa, de OpenStreetMap; la ubicación, del navegador del cliente; y las rutas, de OSRM. La aplicación solo combina las fuentes: la ruta hacia la agencia más cercana no existe en ninguna de ellas.

Además, el mashup tiene que convivir con fuentes que pueden fallar o cambiar. Por eso hay caché, timeouts y avisos, algo que una aplicación tradicional no necesita.

## Pregunta 2. ¿Qué ventajas ofrece el patrón MVC frente a una aplicación que contiene toda la lógica de negocio dentro de los JSP?

- **Cada cosa tiene un solo lugar.** La regla "no se puede retirar más que el saldo" está únicamente en `TransaccionService`. La comparten la pantalla de retiro, las pruebas y cualquier otra vista futura. Si estuviera en el JSP, habría que repetirla en cada página y sería fácil que una copia quede desactualizada.
- **Se puede probar sin navegador.** `PruebaNucleoBancario` ejecuta CP01–CP08 llamando directamente a los servicios. Con la lógica en scriptlets, la única forma de probar sería abrir páginas.
- **Seguridad centralizada.** Sesión, rol y CSRF se controlan en filtros, y el cliente siempre se toma de la sesión en el controlador. Un JSP con lógica propia puede olvidar una verificación.
- **Transacciones correctas.** Bloqueo, movimiento, saldo y commit ocurren en una sola transacción del servicio. En un JSP, la transacción se mezclaría con el HTML y un error a mitad de la página dejaría datos a medias.
- **Trabajo en paralelo.** Tres personas desarrollaron módulos distintos tocando archivos distintos (servlets, servicios y vistas propios) sin conflictos.
- **Cambiar la vista sin tocar el negocio.** El diseño "Azul" (tags y CSS) se reemplaza sin modificar una línea de las reglas bancarias.

## Pregunta 3. ¿Cuál es la diferencia entre una entidad JPA y una tabla de MySQL?

*La responde la Persona C.*

## Pregunta 4. ¿Qué función cumple Hibernate ORM y qué problema resuelve?

*La responde la Persona C.*

## Pregunta 5. ¿Por qué se utiliza BigDecimal para almacenar y calcular valores monetarios?

*La responde la Persona C.*

## Pregunta 6. ¿Qué sucedería si el servicio REST Frankfurter deja de funcionar?

En una implementación ingenua, la excepción de red llegaría al usuario como un error 500 y la página de conversión, o incluso el dashboard, dejaría de funcionar. En esta implementación se degrada de forma controlada:

1. **No se cuelga.** `FrankfurterClient` espera como máximo 10 s para conectar y 15 s por respuesta. Un timeout, un error de red o un 5xx se convierte en `ServicioExternoException`, con un mensaje apto para el usuario.
2. **Usa la última tasa conocida.** Si ese par de monedas se consultó antes, `ConversionService` usa la tasa en caché y avisa: "Se usa la tasa del 30/11/2026 porque el servicio de tasas no respondió". Mientras la caché esté vigente (30 min), ni siquiera se nota la caída.
3. **Si no hay tasa anterior**, el formulario muestra "El servicio externo de tasas de cambio no está disponible" (API05) y **los saldos de MySQL se muestran igual**, sin convertir (INT03).
4. **El resto del banco sigue funcionando.** La conversión es informativa y no participa en depósitos, retiros ni pagos, así que su caída no afecta ninguna operación ni ningún saldo.
5. **Se puede cambiar de proveedor.** `ConversionService` depende de la interfaz `ExchangeRateProvider`. Basta con escribir otro proveedor (por ejemplo, el BCE u otra API) y pasarlo al servicio, sin tocar controladores ni vistas.

## Pregunta 7. ¿Por qué es conveniente separar los paquetes Controller, Model, Repository, Service e Integration?

Cada paquete tiene una sola razón para cambiar:

| Paquete | Responsabilidad | Cambia cuando… |
|---------|-----------------|----------------|
| `controller` | Recibir la petición HTTP, leer parámetros, elegir la vista | Cambia una pantalla o una ruta |
| `service` | Reglas de negocio y transacciones | Cambia una regla del banco |
| `repository` | Consultas a la base (JPQL) | Cambia cómo se buscan los datos |
| `model` | Entidades mapeadas a las tablas | Cambia el esquema |
| `integration` | Comunicación con servicios externos (Frankfurter, ZXing) | Cambia un proveedor externo |

**Ventajas:**

- **Bajo acoplamiento.** `ConversionService` depende de la interfaz `ExchangeRateProvider`, no de Frankfurter. Si Frankfurter desaparece, se escribe otro proveedor y el servicio y las pantallas no cambian.
- **Reutilización.** `CuentaRepository.buscarParaActualizar` lo usan el depósito (A) y el pago QR (C).
- **Pruebas aisladas.** Los servicios se prueban con un proveedor falso (API caída) o con un punto de falla (rollback) sin levantar el servidor.
- **Orden en el equipo.** La guía de reparto asignó paquetes y archivos a cada persona; así los tres trabajaron a la vez sin pisarse.

## Pregunta 8. ¿Qué ventajas ofrece almacenar la base de datos en AWS RDS en lugar de instalar MySQL únicamente en el computador del desarrollador?

- **Una sola fuente de verdad para el grupo.** Las tres personas del taller, y los otros proyectos del grupo (TG.2.1 y TG.2.3), trabajan sobre la misma base `eurekabank` en `grupo03-mysql`. Con MySQL local, cada computador tendría datos distintos y la integración fallaría al juntar las ramas.
- **Disponibilidad independiente del computador.** La base sigue disponible aunque el computador del desarrollador esté apagado, se dañe o cambie. Con un MySQL local, la aplicación desplegada dependería de ese equipo.
- **Servicio administrado.** AWS se encarga de instalar y actualizar MySQL (8.4), del almacenamiento, de los respaldos automáticos y de la recuperación a un punto en el tiempo. En un MySQL local todo eso es manual.
- **Seguridad.** La instancia está en una subred privada, sin acceso público. Solo se llega por un túnel cifrado de AWS Systems Manager, a través de una EC2 puente, con un usuario IAM por integrante. Las credenciales no están en el código (`db.properties` no se sube al repo) y el usuario de la aplicación (`eureka`) solo tiene SELECT, INSERT y UPDATE.
- **Escalabilidad.** Si la aplicación creciera, se puede subir la clase de la instancia, agregar réplicas de lectura o activar Multi-AZ sin cambiar el código: solo cambia la URL de conexión.
- **Costo controlado.** Para no gastar créditos, la instancia se enciende y se apaga con `aws-bdd.ps1`, y se apaga sola a las 23:00.

A cambio, hay latencia de red, hace falta abrir el túnel para trabajar y existe un costo. Por eso en este taller se desarrolla con MySQL local y se usa RDS para integrar y sacar las evidencias.

## Pregunta 9. ¿Cómo se aplican los cuatro pilares de la Programación Orientada a Objetos en EurekaBank?

| Pilar | Dónde se aplica |
|-------|-----------------|
| **Encapsulamiento** | `Cuenta` tiene sus atributos privados. El contador de movimientos solo avanza con `siguienteNumeroMovimiento()`, que lo llama el constructor de `Movimiento`: nadie puede poner un número arbitrario. `SesionUsuario` es inmutable |
| **Abstracción** | Los servicios exponen operaciones del negocio (`depositar`, `retirar`, `autenticar`) y ocultan SQL, bloqueos y BCrypt. `JpaUtil.enTransaccion` oculta el manejo de commit y rollback |
| **Herencia** | Todos los servlets heredan de `ControladorBase` (mostrar vistas, avisos de un solo uso, Post/Redirect/Get). Los del núcleo heredan además de `ControladorNucleo`, que traduce excepciones a mensajes. `OperacionRechazadaException` extiende `RuntimeException`, y por eso provoca rollback automático |
| **Polimorfismo** | `ExchangeRateProvider` admite distintas implementaciones (Frankfurter o un proveedor falso en las pruebas) y el servicio las usa igual. Los filtros implementan el mismo `doFilter` y el contenedor los encadena sin conocer su tipo. `TipoTransaccion` (DEPOSITO, RETIRO) decide en tiempo de ejecución el tipo de movimiento y la regla de saldo |

## Pregunta 10. ¿Qué cambios serían necesarios para convertir EurekaBank en una arquitectura basada en microservicios?

1. **Separar por capacidad de negocio**, siguiendo los mismos módulos del reparto. Cada uno sería un servicio desplegable por separado:
   - *Clientes y autenticación* (login, emisión de tokens);
   - *Cuentas y movimientos*;
   - *Pagos QR*;
   - *Conversión de monedas*;
   - *Agencias*.
2. **Una base de datos por servicio.** Hoy todos comparten `eurekabank`; habría que dividir las tablas. Ningún servicio leería las tablas de otro: pediría los datos por su API.
3. **Comunicación por API REST** con contratos versionados, por ejemplo `/api/v1/cuentas/{id}/movimientos`, y JSON en lugar de JSP. La interfaz web pasaría a ser un cliente más, o un *frontend* separado, detrás de un **API Gateway**.
4. **Sesión sin estado.** La `HttpSession` se reemplazaría por tokens firmados (JWT u OAuth 2), validados por el gateway o por cada servicio.
5. **Transacciones distribuidas.** Un pago QR hoy debita y acredita en una sola transacción de MySQL. Si cuentas y pagos fueran servicios distintos, haría falta un **patrón Saga** con compensaciones (revertir el débito si falla el crédito), idempotencia en cada paso y eventos (por ejemplo, con una cola como RabbitMQ o Amazon SQS).
6. **Infraestructura:**
   - contenedores (Docker) y orquestación (ECS o Kubernetes);
   - descubrimiento de servicios;
   - configuración centralizada;
   - *circuit breakers* hacia servicios externos como Frankfurter;
   - trazabilidad distribuida y registros centralizados.
7. **Costo:** más complejidad operativa. Conviene solo si los módulos deben escalar o desplegarse de forma independiente. Para un prototipo académico, el monolito modular actual es más simple.
