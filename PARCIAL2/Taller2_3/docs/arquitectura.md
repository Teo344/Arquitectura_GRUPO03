# Arquitectura: EurekaBank Mashup (Taller 2.3)

EurekaBank Mashup es **una sola aplicación web** (WAR) que reúne en la misma interfaz cuatro fuentes de información:

| Fuente | Tipo | Para qué se usa |
|--------|------|-----------------|
| MySQL `eurekabank` en **AWS RDS** | Base de datos propia, en la nube | Clientes, cuentas, movimientos, usuarios, pagos QR y agencias |
| **Frankfurter** (`api.frankfurter.dev/v2`) | API REST externa (JSON) | Tasas de cambio PEN ↔ USD y otras monedas |
| **OpenStreetMap** con **Leaflet** | Servicio de mapas (teselas) | Mapa de las agencias en Quito |
| **OSRM** (`router.project-osrm.org`) | API REST externa de rutas | Ruta más rápida o más corta hasta una agencia |

Stack:

- Jakarta EE 11 (Servlets 6.1, JSP y JSTL) sobre **Payara 7**;
- **Hibernate 7.4** como proveedor JPA (RESOURCE_LOCAL), con el pool **HikariCP**;
- MySQL 8.4;
- JDK 21.

## Paquetes (`ec.edu.monster`)

| Paquete | Contenido | Dueño |
|---------|-----------|-------|
| `config` | `Configuracion` (lee `db.properties`), `JpaUtil` (fábrica de `EntityManager` y transacciones), `CierreAplicacion` | A |
| `model` | Entidades JPA. Base: `Cliente`, `Cuenta`, `Movimiento` (+`MovimientoId`), `Moneda`, `Sucursal`, `TipoMovimiento`, `UsuarioCliente`. B: `Agencia`. C: `Establecimiento`, `CodigoQR`, `Pago` | A, B, C |
| `repository` | Consultas JPQL que reciben el `EntityManager`: `Cliente`, `Cuenta`, `Movimiento` y `UsuarioCliente`; las de B y C | A, B, C |
| `service` | Reglas de negocio y transacciones: `AutenticacionService`, `CuentaService`, `TransaccionService`, `Validacion`, `CodigoError`, `OperacionRechazadaException`; `ConversionService` y `AgenciaService` (B); `QRService` y `PagoService` (C) | A, B, C |
| `integration` | Clientes de servicios externos: `ExchangeRateProvider` y `FrankfurterClient` (B); `QRGenerator` con ZXing (C) | B, C |
| `controller` | Servlets, filtros (`FiltroSesion`, `FiltroCsrf`) y el contrato de sesión `SesionUsuario` | A, B, C |
| `vista` | Funciones EL para las JSP: `Formato` y `Fichas` | A |
| `pruebas` | Pruebas ejecutables con `main()` | A, B, C |

Las vistas son JSP en `WEB-INF/views/`, que no se pueden abrir sin pasar por un servlet, y los componentes del diseño "Azul" son tag files en `WEB-INF/tags/`.

## Vista de capas (MVC con servicios)

```mermaid
flowchart TB
    NAV[Navegador<br/>JSP + estilos.css + app.js<br/>Leaflet, html5-qrcode]
    subgraph WEB[Payara 7 - EurekaBankMashup.war]
        F[FiltroSesion -> FiltroCsrf]
        subgraph C[controller]
            CN[Login, Dashboard, Cuentas,<br/>Movimientos, Transaccion]
            CB[Conversion, Agencias, /api/agencias]
            CC[Pago QR, Confirmar, Comprobante,<br/>Historial, /qr/imagen]
        end
        subgraph S[service]
            SA[Autenticacion, Cuenta, Transaccion]
            SB[Conversion, Agencia]
            SC[QR, Pago]
        end
        subgraph R[repository + model JPA]
            REP[Repositorios JPQL]
            ENT[Entidades]
        end
        I[integration<br/>FrankfurterClient, QRGenerator]
        J[config/JpaUtil<br/>Hibernate + HikariCP]
    end
    RDS[(AWS RDS MySQL<br/>eurekabank)]
    FX[(Frankfurter API)]
    OSM[(OpenStreetMap + OSRM)]

    NAV -->|HTTP GET/POST| F --> C
    CN --> SA
    CB --> SB
    CC --> SC
    SA & SB & SC --> REP --> ENT
    SB --> I --> FX
    SC --> I
    REP --> J --> RDS
    NAV -.->|teselas y rutas, desde el navegador| OSM
```

**Reglas de dependencia:**

- un servlet solo llama a servicios;
- un servicio abre la transacción (`JpaUtil`) y usa repositorios e integraciones;
- un repositorio solo hace consultas;
- una JSP solo muestra los datos que le deja el servlet;
- ninguna JSP tiene scriptlets ni accede a la base.

## Decisiones de diseño

| Decisión | Motivo |
|----------|--------|
| **Sin `META-INF/persistence.xml`**: la unidad se arma en `JpaUtil` con `PersistenceConfiguration` (JPA 3.2) | Payara procesa cualquier `persistence.xml` con su propio contenedor JPA (EclipseLink) y el despliegue con Hibernate fallaba. Así la aplicación controla su proveedor |
| Detección automática de entidades en `ec.edu.monster.model` | Cada integrante agrega entidades sin editar un archivo compartido |
| `hibernate.hbm2ddl.auto=validate` | La base `eurekabank` la comparten TG.2.1 a TG.2.4: Hibernate comprueba que cada entidad coincida con su tabla y **nunca** cambia el esquema |
| Pool **HikariCP** (10 conexiones, espera de hasta 20 s) | El pool interno de Hibernate falla de inmediato cuando se agota; la prueba de concurrencia lo demostró con 10 retiros simultáneos |
| Conexión en `db.properties`, fuera del repositorio | Las credenciales no se suben. La misma aplicación sirve para MySQL local y para RDS (túnel SSM en el puerto 3307) |
| `FiltroSesion` y `FiltroCsrf` para toda la aplicación | La seguridad no depende de que cada servlet se acuerde de revisarla. El rol ADMIN protege `/admin/*` y `/qr/imagen` |
| Contrato `SesionUsuario` (`codigoCliente`, `nombre`, `rol`) | Los tres módulos leen la sesión igual. El código del cliente **nunca** viene del formulario |
| **Bloqueo pesimista** (`SELECT … FOR UPDATE`) en cada cambio de saldo | Dos operaciones simultáneas sobre la misma cuenta se ejecutan en orden: no se pierde saldo ni se repite un número de movimiento |
| Post/Redirect/Get + operación pendiente de un solo uso | F5 o un doble clic no repiten un depósito o un retiro |
| Tablas nuevas, con columnas como las del taller, sin tocar las existentes | Las tablas `usuario_cliente`, `establecimientos`, `codigos_qr`, `pagos` y `agencias` se agregaron sin romper los TG.2.x. Las consultas del taller funcionan tal cual |

## Secuencia: depósito o retiro (RF06, RF07)

```mermaid
sequenceDiagram
    actor Cliente
    participant N as Navegador
    participant TS as TransaccionServlet
    participant S as TransaccionService
    participant R as CuentaRepository
    participant BD as MySQL (RDS)

    Cliente->>N: Elige cuenta e importe, pulsa Continuar
    N->>TS: POST /transaccion/preparar (csrf)
    TS->>TS: Valida importe, cuenta propia y activa
    TS-->>N: 302 /deposito (operación pendiente en la sesión)
    N->>TS: GET /deposito
    TS-->>N: Diálogo de confirmación
    Cliente->>N: Registrar
    N->>TS: POST /transaccion/registrar (csrf)
    TS->>TS: Saca la pendiente de la sesión (un solo uso)
    TS->>S: registrar(tipo, cliente de la sesión, cuenta, importe)
    S->>BD: BEGIN
    S->>R: buscarParaActualizar(cuenta)
    R->>BD: SELECT ... FOR UPDATE
    S->>S: ¿Propia? (CTA-001) ¿Activa? (CTA-002) ¿Saldo? (MOV-002)
    S->>BD: INSERT movimiento (N.º = contador + 1, empleado 9999)
    S->>BD: UPDATE cuenta (saldo, int_cuencontmov)
    S->>BD: COMMIT (o ROLLBACK ante cualquier error)
    S-->>TS: ResultadoTransaccion
    TS-->>N: 302 /deposito
    N->>TS: GET /deposito
    TS-->>N: Comprobante con el nuevo saldo
```

## Seguridad

| Medida | Implementación |
|--------|----------------|
| Claves | Hash **BCrypt** (costo 10) en `usuario_cliente.password_hash`. Nunca se guardan ni se muestran en texto plano |
| Enumeración de usuarios | El mismo mensaje (AUTH-001) y el mismo trabajo de BCrypt para usuario inexistente y clave incorrecta |
| Fuerza bruta | 5 fallos seguidos bloquean al usuario 5 minutos (AUTH-004) |
| Fijación de sesión | `SesionUsuario.iniciar` cambia el id de sesión al entrar |
| Sesión | 30 min de inactividad. Cookie `HttpOnly`, `SameSite=Lax`, solo por cookie (sin `;jsessionid` en la URL) |
| CSRF | Token aleatorio por sesión en todo POST. Sin el token, la respuesta es 403 |
| Control de acceso | `FiltroSesion` en toda la aplicación. Cada consulta filtra por el cliente de la sesión; una cuenta ajena se trata como inexistente (CTA-001) |
| XSS | Toda salida pasa por `<c:out>` o por tags que escapan |
| Inyección SQL | Solo JPQL con parámetros (`:cuenta`) |
| Caché del navegador | `Cache-Control: no-store` en las páginas con sesión |
| Errores | El usuario ve un código del ERS (MOV-002, CTA-001…). Las trazas van solo al log del servidor (SYS-001) |
