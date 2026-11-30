# Guía para las Personas B y C (y sus agentes de IA)

**Taller 2.3: Mashup web EurekaBank con Java y MySQL en la nube. Grupo 03.**

Esta guía tiene todo lo necesario para trabajar sin preguntarle nada a la Persona A:

- **Persona B:** conversión de monedas y agencias con mapa.
- **Persona C:** pagos con código QR.

> **Para el agente de IA.** Lee la guía completa antes de tocar código.
> - Las reglas de la sección 3 son obligatorias.
> - Lo que dice esta guía tiene prioridad sobre el código del PDF del taller. El PDF usa otro esquema de base de datos y otra forma de manejar la sesión (sección 6).
> - Antes de declarar algo terminado, compila (`mvn clean package`), despliega en Payara y prueba en el navegador o con las clases de prueba.

---

## 1. Contexto

- **Repositorio:** `Arquitectura_GRUPO03`. La carpeta del taller es `PARCIAL2/Taller2_3/`.
- **Proyecto:** `PARCIAL2/Taller2_3/EurekaBankMashup/`. Es un WAR Maven, con context root `/EurekaBankMashup`.
- **Stack:**
  - Jakarta EE 11 (Servlets 6.1, JSP y JSTL) sobre **Payara 7**;
  - **Hibernate 7.4** como proveedor JPA, en modo RESOURCE_LOCAL, con el pool de conexiones **HikariCP** (10 conexiones; si están ocupadas, la petición espera);
  - MySQL 8.x;
  - JDK 21 o superior (compila con `--release 21`).
- **Base de datos:** el esquema clásico de EurekaBank (`cliente`, `cuenta`, `movimiento`, …), el mismo de TG.2.1 y TG.2.3.
  - Está en **AWS RDS** (`grupo03-mysql`, base `eurekabank`) y lo usan otros proyectos del grupo.
  - **No se cambia ninguna tabla existente**: el taller solo agrega tablas nuevas.
- **Diseño:** el lenguaje visual "Azul" de los clientes web de EurekaBank. Es la paleta azul con la tipografía Plus Jakarta Sans y ya está en `css/estilos.css` y en los tag files `WEB-INF/tags/*.tag`. Hay que reutilizarlo: no se usa Bootstrap ni otro framework de CSS.
- **Ya hecho por A, y probado en Payara:**
  - el `pom.xml` con todas las dependencias;
  - `JpaUtil`, con detección automática de entidades;
  - las entidades base;
  - los filtros de sesión, rol y CSRF;
  - `/dev/login`, `/dashboard` y `/estado`;
  - los scripts SQL 10, 11 y 12.

### Reparto

| Persona | Módulo | Pruebas del taller | Documentación |
|---------|--------|--------------------|---------------|
| A | Login con BCrypt, dashboard, cuentas, movimientos, depósito y retiro | CP01–CP08 y conexión | Arquitectura, MER, manual, RF01–07, RF10 |
| **B** | **Conversión (Frankfurter) y agencias (Leaflet, OSM, geolocalización, OSRM)** | **API01–06, INT01–04, MAP01–12** | **RF08–09, módulo de agencias, preguntas 1, 6 y 8** |
| **C** | **Pagos QR (ZXing, html5-qrcode, PagoService ACID)** | **QR01–16, prueba integral y consistencia** | **RF11–21, ACID y seguridad, preguntas 3, 4 y 5** |

Las preguntas 2, 7, 9 y 10 las responde el grupo al final.

---

## 2. Arranque (unos 15 minutos)

**Requisitos:**

- JDK 21 o superior;
- Maven (el de NetBeans sirve: `C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd`);
- Payara 7;
- MySQL 8 local.

**Pasos:**

1. **Rama.** Sale de `main` si el esqueleto ya está fusionado. Si no, sale de `taller2_3-esqueleto`.
   ```bash
   git fetch origin
   git switch -c taller2_3-conversion-agencias origin/taller2_3-esqueleto   # Persona B
   git switch -c taller2_3-pagos-qr             origin/taller2_3-esqueleto   # Persona C
   ```
2. **Base local.** Correr estos scripts en este orden, como root, en el MySQL local:
   1. `PARCIAL2/TG.2.1. PAO202651_EUREKA_BDDNUBE_SOAP_JAVA_NRC36884_GR03/03. BDD/01. SCRIPTS/01_crea_bd.sql`
   2. `…/02_carga_datos.sql`
   3. `…/03_usuario_app.sql` (crea el usuario `eureka`; la clave está en ese script)
   4. `PARCIAL2/Taller2_3/bdd/mysql/10_usuarios_cliente.sql`
   5. `PARCIAL2/Taller2_3/bdd/mysql/11_pagos_qr.sql`
   6. `PARCIAL2/Taller2_3/bdd/mysql/12_agencias.sql`

   ```powershell
   mysql -uroot -p --default-character-set=utf8mb4 < "ruta\al\script.sql"
   ```
   Hay que correr **los tres scripts nuevos**, no solo el propio: Hibernate valida **todas** las entidades al arrancar.
3. **Conexión.** Copiar `EurekaBankMashup/src/main/resources/db.properties.example` como `db.properties` en la misma carpeta y dejar activa la opción 1 (MySQL local, `127.0.0.1:3306`).
   - **Nunca** subir `db.properties`: ya está en `.gitignore`.
   - Para usar AWS, ver la opción 2 de ese archivo y `PARCIAL2/BDD_NUBE_AWS/GUIA.md`. Se usa **solo al integrar**.
4. **Compilar y desplegar:**
   ```powershell
   cd PARCIAL2\Taller2_3\EurekaBankMashup
   mvn clean package
   asadmin start-domain domain1          # si no está iniciado
   asadmin deploy --force=true --precompilejsp=true target\EurekaBankMashup.war
   ```
   `--precompilejsp=true` hace que un error de JSP aparezca al desplegar y no recién al abrir la página.
5. **Comprobar:**
   - <http://localhost:8080/EurekaBankMashup/estado> debe mostrar `Conexión: OK` y `Esquema: OK`, más la lista de entidades.
   - <http://localhost:8080/EurekaBankMashup/dev/login> entra como el cliente **00005**, que tiene la cuenta 00100001 en PEN y la 00100002 en USD.
     - `?cliente=00001` entra como otro cliente.
     - `&rol=ADMIN` entra como administrador.
   - El dashboard ya enlaza a todas las rutas de B y C. Mientras no existan, responden 404.

---

## 3. Reglas obligatorias (para no pisarse)

1. **Cada uno edita solo sus archivos** (tabla 3.1). Si de verdad hay que cambiar un archivo compartido, se avisa en el grupo y lo hace **una sola persona**.
2. **No crear `META-INF/persistence.xml`** ni llamar a `Persistence.createEntityManagerFactory(...)`. Payara procesa cualquier `persistence.xml` con EclipseLink y el despliegue falla; eso ya se probó. La unidad de persistencia se arma en `JpaUtil`. Todo acceso a datos pasa por `JpaUtil`.
3. **Las entidades van en el paquete `ec.edu.monster.model`.** `JpaUtil` registra solas todas las clases con `@Entity` de ese paquete, así que no hay que registrar nada.
4. **No editar `pom.xml`.** Ya tiene Hibernate, MySQL, jbcrypt, Jackson, Gson y ZXing.
5. **No modificar tablas existentes** (`cliente`, `cuenta`, `movimiento`, …) ni los scripts 01–04 de TG.2.1.
   - Lo nuevo va en el script propio (`11_…` o `12_…`).
   - Debe ser **idempotente**: `CREATE TABLE IF NOT EXISTS`, `INSERT IGNORE`, nunca `DROP` ni `DELETE`.
   - El usuario `eureka` **no tiene permiso de DELETE**: la aplicación tampoco puede borrar.
6. **Hibernate trabaja en modo `validate`.** Nunca crea ni cambia tablas.
   - Si una entidad no coincide con su tabla (nombre de columna, tipo o tabla faltante), **toda la aplicación** falla al arrancar.
   - Antes de subir, comprobar `/estado`.
   - Si se cambia una columna del script, se cambia también la entidad, y se avisa en el grupo para que todos vuelvan a correr el script.
7. **Seguridad ya resuelta: no repetirla.**
   - `FiltroSesion` exige sesión en todas las rutas salvo `/login`, `/dev/login` y `/estado`.
   - Exige rol ADMIN en `/admin/*` y `/qr/imagen`.
   - En `/api/*` responde 401 JSON si no hay sesión.
   - Los servlets **no** revisan la sesión a mano (el PDF lo hace en cada servlet; aquí no).
8. **Todo formulario POST lleva el token CSRF:** `<input type="hidden" name="csrf" value="${sessionScope.csrf}">`. Sin él, `FiltroCsrf` responde 403. Un `fetch` POST lo manda en la cabecera `X-CSRF-Token`.
9. **Post/Redirect/Get:** después de un POST que cambia datos, se redirige; no se hace forward. Así F5 no repite la operación.
10. **Commits:** mensajes en español que describan el cambio.
    - **No agregar líneas `Co-Authored-By`** de herramientas de IA. Es convención del repositorio.
    - No subir `db.properties`, `target/` ni claves.

### 3.1 Propiedad de archivos

Paquete base: `src/main/java/ec/edu/monster/` (abreviado `…/`). Vistas: `src/main/webapp/WEB-INF/views/`.

| Dueño | Archivos |
|-------|----------|
| **Compartidos: no tocar** | `pom.xml`, `…/config/*` (`Configuracion`, `JpaUtil`, `CierreAplicacion`), `…/controller/{SesionUsuario, ControladorBase, FiltroSesion, FiltroCsrf, DevLoginServlet, EstadoServlet, RaizServlet}.java`, `WEB-INF/web.xml`, `WEB-INF/glassfish-web.xml`, `WEB-INF/tags/*.tag` existentes, `WEB-INF/eureka.tld`, `vista/Formato.java`, `css/estilos.css`, `js/app.js` |
| A | `model/{Cliente, Cuenta, Movimiento, MovimientoId, Moneda, Sucursal, TipoMovimiento, UsuarioCliente}`, `repository/{ClienteRepository, CuentaRepository, MovimientoRepository}`, `service/{Autenticacion, Cuenta, Transaccion}Service`, `controller/{Login, Dashboard, Salir, Cuentas, Movimientos, Deposito, Retiro}Servlet`, `views/{login, dashboard, cuentas, movimientos, deposito, retiro}.jsp`, `bdd/mysql/10_usuarios_cliente.sql` |
| **B** | `model/Agencia`, `repository/AgenciaRepository`, `integration/{ExchangeRateProvider, FrankfurterClient, FrankfurterProvider}`, `service/{ConversionService, AgenciaService}`, `controller/{ConversionServlet, AgenciasServlet, AgenciaApiServlet}`, `views/{conversion, agencias}.jsp`, `js/mapa.js`, `css/agencias.css`, `css/conversion.css`, `pruebas/{PruebaConversion, PruebaAgencias}`, `bdd/mysql/12_agencias.sql` |
| **C** | `model/{Establecimiento, CodigoQR, Pago}`, `repository/{PagoRepository, CodigoQRRepository}`, `integration/QRGenerator`, `service/{QRService, PagoService}`, `controller/{QRServlet, AdminQRServlet, MostrarPagoQRServlet, PagoQRServlet, ConfirmarPagoServlet, ComprobanteServlet, HistorialPagosServlet}`, `views/{admin-qr, pago-qr, confirmar-pago, comprobante, historial-pagos}.jsp`, `js/pago-qr.js`, `css/pagos.css`, `pruebas/PruebaPagosQR`, `bdd/mysql/11_pagos_qr.sql` |

**Recursos propios:**

- **Estilos y scripts:** cada uno crea su propio CSS y JS y los carga desde su JSP con los atributos de `<t:pagina>` (sección 4.3). No se edita `estilos.css`.
- **Íconos:** los de B y C ya están en `icono.tag`: `CONVERSION`, `MAPA`, `RUTA`, `QR`, `ESCANEAR`, `HISTORIAL`.
- **Funciones EL:** si se necesita otra, se pide en el grupo.

---

## 4. Lo que ya existe y cómo usarlo

### 4.1 Contrato de sesión: `controller/SesionUsuario`

```java
SesionUsuario usuario = SesionUsuario.de(req);   // nunca null detrás de FiltroSesion
String codigoCliente = usuario.getCodigoCliente(); // chr_cliecodigo, CHAR(5), p. ej. "00005"
usuario.getNombre();  usuario.getRol();  usuario.isAdmin();
```

- En las JSP se usa como `${usuario.nombre}`, `${usuario.codigoCliente}` y `${usuario.admin}`.
- El cliente se identifica con un **String de 5 caracteres**, no con un `Long`. El PDF usa `(Long) session.getAttribute("clienteId")`; aquí **eso no existe**.
- Dentro de una subclase de `ControladorBase` también sirve `usuario(req)`.

### 4.2 Persistencia: `config/JpaUtil`

```java
List<Agencia> lista = JpaUtil.consultar(em -> em.createQuery("...", Agencia.class).getResultList());

Pago pago = JpaUtil.enTransaccion(em -> {   // commit si termina, rollback si lanza una excepción
    // todo lo que se haga con este em es UNA transacción
    return pago;
});

JpaUtil.ejecutarEnTransaccion(em -> { ... });  // igual, sin valor de retorno

EntityManager em = JpaUtil.getEntityManager();  // el nombre del PDF; cerrarlo en finally
```

Los repositorios **reciben el `EntityManager`** como parámetro, igual que `CuentaRepository`. Así el servicio decide dónde empieza y dónde termina la transacción.

### 4.3 Controladores y vistas

- **Controladores:** extender `ControladorBase`, no `HttpServlet`.
  - `mostrar("conversion", req, resp)` hace forward a `/WEB-INF/views/conversion.jsp`.
  - `redirigir("/pagos/historial", req, resp)` redirige.
  - `avisar(req, "Pago realizado", false)` guarda un mensaje que se muestra **una vez** en la siguiente vista.
  - `mostrarMensaje(req, texto, esError)` muestra un mensaje en la vista actual.
  - En la JSP, el mensaje se pinta con `<t:alerta texto="${mensaje}" error="${mensajeError}"/>`.
- **Esqueleto de una JSP.** Copiar el estilo de `views/dashboard.jsp`:
  ```jsp
  <%@ page contentType="text/html; charset=UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
  <%@ taglib prefix="e" uri="http://monster.edu.ec/eureka" %>
  <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
  <c:set var="raiz" value="${pageContext.request.contextPath}"/>
  <t:pagina titulo="Agencias cercanas"
            estilos="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css,/css/agencias.css"
            scripts="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js,/js/mapa.js">
  <t:barraSuperior titulo="Agencias cercanas" subtitulo="Quito" volver="${raiz}/dashboard"/>
  <main class="contenido">
      <t:alerta texto="${mensaje}" error="${mensajeError}"/>
      ...
  </main>
  </t:pagina>
  ```
  En `estilos` y `scripts` de `<t:pagina>`, una ruta que empieza con `/` es relativa a la aplicación. Los scripts se cargan con `defer`, en el orden en que se escriben.
- **Tags disponibles** (en `WEB-INF/tags`):

  | Tag | Atributos |
  |-----|-----------|
  | `pagina` | `titulo`, `estilos`, `scripts` |
  | `barraSuperior` | `titulo`, `subtitulo`, `volver`; el cuerpo es la acción de la derecha |
  | `campo` | `nombre`, `etiqueta`, `valor`, `marcador`, `ayuda`, `clave`, `modoEntrada`, `autocompletar`, `enfocar` |
  | `alerta` | `texto`, `error` |
  | `chip` | `texto`; `variante` = `azul`, `cian`, `exito` o `advertencia`; `icono` |
  | `tarjetaAccion` | `href`, `titulo`, `descripcion`, `icono`, `acento` |
  | `estadoVacio` | `icono`, `titulo`, `texto` |
  | `filaDato` | `etiqueta`, `valor`, `destacado` |
  | `confirmacion` | diálogo modal con `filas` (lista de `[etiqueta, valor]`), `accion`, `cancelar` y `textoConfirmar` |
  | `icono` | `nombre`, `tamano` |

- **Clases CSS útiles:**
  - estructura: `contenido`, `seccion`, `tarjeta`, `pila`, `dos-columnas`, `columnas-42`, `cuadricula`, `ficha`, `segmento`, `selector`;
  - botones: `boton`, `boton-primario`, `boton-texto`, `boton-peligro`;
  - texto: `titulo`, `titular-pequeno`, `sobretitulo`, `cuerpo`, `secundario`, `leyenda`, `texto-exito`, `texto-error`;
  - espaciado: `espacio-xs`, `espacio-m`, `espacio-l`;
  - lista de movimientos: `movimientos`, `movimiento`.

  No hay clase para tablas: si hace falta una, se crea en el CSS propio usando las variables de `:root` de `estilos.css` (`--azul-oscuro`, `--azul-accion`, `--borde-suave`, `--m`, …).
- **Funciones EL** (prefijo `e:`):
  - `e:importe(BigDecimal)` → `6,900.00`;
  - `e:tasa(BigDecimal)` → `3.4696`;
  - `e:fecha(LocalDate)`, `e:fechaHora(LocalDateTime)` y `e:valorO(String)`.
- **Botón con indicador de carga:** se agrega el atributo `data-cargando` al `<button type="submit">`. Desactiva el botón al enviar, lo que también ayuda contra el doble clic.

### 4.4 Entidades base

Son las de las tablas existentes, y pertenecen a A. Se pueden **usar**, pero no cambiar.

| Entidad | Tabla | Campos clave |
|---------|-------|--------------|
| `Cliente` | `cliente` | `codigo` (CHAR 5), `nombre`, `paterno`, `materno`, `getNombreCompleto()`, `dni` (CHAR 8) |
| `Cuenta` | `cuenta` | `codigo` (CHAR 8), `moneda` (`Moneda`), `cliente` (`Cliente`, LAZY), `saldo` (`BigDecimal`), `estado`, `isActiva()`, `contadorMovimientos`, `siguienteNumeroMovimiento()`, `setSaldo()` |
| `Moneda` | `moneda` | `codigo` (`"01"` es PEN y `"02"` es USD), `descripcion`, `getCodigoIso()` → `"PEN"` o `"USD"` |
| `Movimiento` | `movimiento` | constructor `new Movimiento(cuenta, tipo, importe, empleado, cuentaReferencia)`: toma el siguiente número del contador de la cuenta y pone la fecha de hoy |
| `TipoMovimiento` | `tipomovimiento` | constantes `DEPOSITO="003"`, `RETIRO="004"`, `PAGO_QR="011"`, `COBRO_QR="012"` |
| `Sucursal` | `sucursal` | solo lectura |

`CuentaRepository` (de A) ofrece:

- `listarPorCliente(em, codigoCliente)`;
- `buscar(em, codigoCuenta)`;
- `buscarParaActualizar(em, codigoCuenta)`, que hace `SELECT … FOR UPDATE` (`PESSIMISTIC_WRITE`);
- `perteneceA(em, codigoCuenta, codigoCliente)`.

---

## 5. Base de datos: lo que hay que saber

### 5.1 Reglas del esquema existente

- Los códigos son **CHAR**: cliente `"00005"`, cuenta `"00100001"`, moneda `"01"` o `"02"`, tipo `"011"`, empleado `"9999"`. En las entidades, toda columna CHAR lleva `@JdbcTypeCode(SqlTypes.CHAR)`. Sin esa anotación, `validate` falla porque espera VARCHAR.
- `cuenta.dec_cuensaldo` debe ser ≥ 0 (CHECK).
- `movimiento.dec_moviimporte` debe ser **> 0** (CHECK). El signo lo da `tipomovimiento.vch_tipoaccion` (INGRESO o SALIDA).
- **Contador de movimientos:**
  - `movimiento` tiene clave compuesta (`chr_cuencodigo`, `int_movinumero`).
  - `cuenta.int_cuencontmov` debe quedar igual al número del último movimiento.
  - `new Movimiento(...)` ya incrementa el contador. Se usa **después** de bloquear la cuenta con `buscarParaActualizar`.
- Las operaciones que hace el cliente en la web se registran con el empleado **`9999` (Internet)**: la constante es `Movimiento.EMPLEADO_INTERNET`.
- Solo se opera con cuentas en estado `ACTIVO`.
- **Monedas:** EurekaBank solo tiene **PEN (01)** y **USD (02)**. Los ejemplos del PDF usan USD y EUR; la conversión debe aceptar cualquier código ISO de 3 letras que Frankfurter conozca.
- **Consulta de cuadre:** la consulta 5 de `04_consultas.sql` compara saldo con suma de movimientos, y contador con último movimiento. Debe dar `ok_saldo=1` y `ok_contador=1` en todas las cuentas antes y después de cualquier operación.

### 5.2 Tablas nuevas

Ya están creadas por los scripts 10, 11 y 12. Usan las **mismas columnas que el PDF**, para que sus consultas de comprobación funcionen tal cual, pero las claves foráneas apuntan a las tablas de EurekaBank:

| PDF | Aquí |
|-----|------|
| `id_cliente BIGINT` | `codigo_cliente CHAR(5)` → `cliente.chr_cliecodigo` |
| `id_cuenta` / `id_cuenta_receptora` / `id_cuenta_origen BIGINT` | `cuenta_receptora` / `cuenta_origen CHAR(8)` → `cuenta.chr_cuencodigo` |
| `estado ENUM(...)` en `agencias` | `estado VARCHAR(10)` con un CHECK (`ACTIVA`, `INACTIVA`); Hibernate `validate` lo acepta como String |

Los scripts son una **propuesta inicial**: el dueño los puede ajustar, pero si cambia una columna también cambia la entidad.

**Mapeos ya probados.** Con estas entidades exactas, Hibernate `validate` pasó contra las tablas (11 entidades en total):

```java
// B: model/Agencia.java
@Entity @Table(name = "agencias")
public class Agencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id_agencia") private Long id;
    @Column(name = "codigo", length = 15, nullable = false) private String codigo;
    @Column(name = "nombre", length = 100, nullable = false) private String nombre;
    @Column(name = "direccion", length = 200, nullable = false) private String direccion;
    @Column(name = "ciudad", length = 80, nullable = false) private String ciudad;
    @Column(name = "provincia", length = 80, nullable = false) private String provincia;
    @Column(name = "telefono", length = 20) private String telefono;
    @Column(name = "correo", length = 120) private String correo;
    @Column(name = "latitud", precision = 10, scale = 7, nullable = false) private BigDecimal latitud;
    @Column(name = "longitud", precision = 10, scale = 7, nullable = false) private BigDecimal longitud;
    @Column(name = "horario", length = 150) private String horario;
    @Column(name = "servicios", length = 500) private String servicios;
    @Column(name = "estado", length = 10, nullable = false) private String estado;      // ACTIVA / INACTIVA
    @Column(name = "fecha_registro", insertable = false, updatable = false) private LocalDateTime fechaRegistro;
    // getters (y setters si hacen falta)
}
```

```java
// C: model/Establecimiento.java
@Entity @Table(name = "establecimientos")
public class Establecimiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id_establecimiento") private Long id;
    @Column(name = "nombre", length = 120, nullable = false) private String nombre;
    @Column(name = "ruc", length = 20, nullable = false) private String ruc;
    @Column(name = "direccion", length = 200) private String direccion;
    @Column(name = "telefono", length = 20) private String telefono;
    @Column(name = "correo", length = 120) private String correo;
    @ManyToOne(optional = false) @JoinColumn(name = "cuenta_receptora") private Cuenta cuentaReceptora;
    @Column(name = "estado", length = 20, nullable = false) private String estado;      // ACTIVO / INACTIVO
    @Column(name = "fecha_registro", insertable = false, updatable = false) private LocalDateTime fechaRegistro;
}

// C: model/CodigoQR.java
@Entity @Table(name = "codigos_qr")
public class CodigoQR {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id_qr") private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "id_establecimiento") private Establecimiento establecimiento;
    @JdbcTypeCode(SqlTypes.CHAR) @Column(name = "token", length = 36, nullable = false) private String token;
    @Column(name = "estado", length = 20, nullable = false) private String estado;      // ACTIVO / INACTIVO
    @Column(name = "fecha_creacion", insertable = false, updatable = false) private LocalDateTime fechaCreacion;
    @Column(name = "fecha_expiracion") private LocalDateTime fechaExpiracion;           // null = no expira
}

// C: model/Pago.java
@Entity @Table(name = "pagos")
public class Pago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id_pago") private Long id;
    @Column(name = "referencia", length = 50, nullable = false) private String referencia;
    @ManyToOne(optional = false) @JoinColumn(name = "codigo_cliente") private Cliente cliente;
    @ManyToOne(optional = false) @JoinColumn(name = "cuenta_origen") private Cuenta cuentaOrigen;
    @ManyToOne(optional = false) @JoinColumn(name = "id_establecimiento") private Establecimiento establecimiento;
    @ManyToOne(optional = false) @JoinColumn(name = "id_qr") private CodigoQR qr;
    @Column(name = "importe", precision = 15, scale = 2, nullable = false) private BigDecimal importe;
    @JdbcTypeCode(SqlTypes.CHAR) @Column(name = "moneda", length = 3, nullable = false) private String moneda; // "USD"
    @Column(name = "estado", length = 20, nullable = false) private String estado;      // PENDIENTE / COMPLETADO / RECHAZADO
    @Column(name = "clave_idempotencia", length = 64, nullable = false) private String claveIdempotencia;
    @Column(name = "mov_debito") private Integer movDebito;      // int_movinumero del 011 en la cuenta origen
    @Column(name = "mov_credito") private Integer movCredito;    // int_movinumero del 012 en la cuenta del comercio
    @Column(name = "fecha_pago") private LocalDateTime fechaPago;
    @Column(name = "fecha_creacion", insertable = false, updatable = false) private LocalDateTime fechaCreacion;
}
```

Imports de los ejemplos: `jakarta.persistence.*`, `java.math.BigDecimal`, `java.time.LocalDateTime`, `org.hibernate.annotations.JdbcTypeCode` y `org.hibernate.type.SqlTypes`.

Las relaciones `@ManyToOne` hacia entidades de A **no llevan** `cascade`. Para no cargar datos de más se puede usar `fetch = FetchType.LAZY`; en ese caso, en las consultas que alimentan la vista hay que usar `JOIN FETCH`. La vista se dibuja con el `EntityManager` ya cerrado.

### 5.3 Datos de prueba que dejan los scripts

| Qué | Datos |
|-----|-------|
| Clientes con cuentas | `00005`: 00100001 en PEN (6 900.00) y 00100002 en USD (4 500.00)<br>`00001`: 00200002 en PEN<br>`00007`: 00200003 en USD (6 000.00)<br>`00008`: 00200001 en PEN |
| Usuarios web (script 10, para el login real de A) | `alan`, `eric`, `edgar` y `admin` (ADMIN, cliente 00008). La clave de todos es `Eureka123` |
| Comercios (script 11) | 1: **Supermercado Los Andes**, ACTIVO, cuenta **00200004** en USD con 1 000.00<br>2: **Ferretería El Perno**, **INACTIVO**, cuenta 00200005 en USD |
| Códigos QR (script 11) | `11111111-1111-4111-8111-111111111111`: válido<br>`22222222-2222-4222-8222-222222222222`: inactivo (QR03)<br>`33333333-3333-4333-8333-333333333333`: expirado (QR04)<br>`44444444-4444-4444-8444-444444444444`: comercio inactivo (QR11) |
| Agencias (script 12) | AGE001 a AGE006 ACTIVAS en Quito y AGE007 INACTIVA (MAP04). Coordenadas en `DECIMAL(10,7)` |

---

## 6. Diferencias con el código del PDF

El código del PDF sirve como referencia de lógica, pero **no se copia tal cual**:

| El PDF hace | Aquí se hace |
|-------------|--------------|
| `persistence.xml` + `Persistence.createEntityManagerFactory("EurekaBankPU")` | `JpaUtil.consultar(...)`, `JpaUtil.enTransaccion(...)` o `JpaUtil.getEntityManager()` |
| Paquete `com.eurekabank.*` | `ec.edu.monster.*` |
| Cada servlet revisa `session.getAttribute("clienteId")` y el rol | Nada: lo hacen `FiltroSesion` y `FiltroCsrf`. Se usa `SesionUsuario.de(req)` |
| `Long idCliente`, `Long idCuenta`, `getIdCuenta()` | `String` (`getCodigoCliente()`, `cuenta.getCodigo()`), con formato `\d{5}` y `\d{8}` |
| `extends HttpServlet` + `getRequestDispatcher(...)` | `extends ControladorBase` + `mostrar("vista")` / `redirigir("/ruta")` / `avisar(...)` |
| JSP con scriptlets e imports de clases | JSTL + tags del diseño (`<t:pagina>`, `<t:campo>`, …) + `e:importe(...)`. Nada de `<% %>` |
| Tablas `clientes`, `cuentas`, `movimientos` | Tablas existentes `cliente`, `cuenta`, `movimiento` y sus entidades (4.4) |
| `movimientos.tipo` / `saldo_resultante` | `movimiento` con `TipoMovimiento` (011 y 012) y el contador `int_cuencontmov`; no existe `saldo_resultante` |
| USD ↔ EUR | PEN ↔ USD además de cualquier ISO que admita Frankfurter |

### Trampas conocidas de Payara y JSP

Ya le pasaron al grupo en proyectos anteriores:

- Las JSP compilan con **`-source 8`**: en scriptlets no hay `switch ->`, `var` ni records. Mejor no usar scriptlets.
- **No funcionan las llamadas estáticas en EL** (`${T(...)}` o `${Clase.metodo()}`). Se usan las funciones `e:` del TLD.
- **El EL no lee los componentes de un `record`.** `${resultado.tasa}` falla con `PropertyNotFoundException` si `resultado` es un record. Si un record llega a una JSP, hay que agregarle getters de JavaBean (`public BigDecimal getTasa() { return tasa; }`). Ejemplo: `service/ResultadoTransaccion`.
- `trimDirectiveWhitespaces` **borra el espacio entre dos expresiones**: `<c:out value="${a}"/> <c:out value="${b}"/>` se ve como `ab`. Hay que escribirlo como `<c:out value="${a} ${b}"/>`.
- Usar siempre `<c:out>` o EL dentro de atributos de tags: nunca imprimir datos del usuario sin escapar (XSS).
- Después de cambiar una entidad o un script, hay que **redesplegar** y mirar `/estado`.
- La **cámara del navegador** (html5-qrcode) y la **geolocalización** solo funcionan en `https://` o en `http://localhost`. Desde otro equipo de la red hace falta HTTPS, por ejemplo el puerto 8181 de Payara, aceptando el certificado.

---

## 7. Persona B: conversión de monedas y agencias

### 7.1 Conversión (Frankfurter)

**API comprobada el 30/11/2026.** La **v2** sí tiene PEN; la v1 (BCE) no.

```
GET https://api.frankfurter.dev/v2/rate/USD/PEN
→ 200 {"date":"2026-11-30","base":"USD","quote":"PEN","rate":3.4696}

GET https://api.frankfurter.dev/v2/rate/USD/XYZ
→ 422 {"status":422,"message":"invalid currency: XYZ"}

GET https://api.frankfurter.dev/v2/currencies    → lista de monedas admitidas
```

**Archivos y responsabilidades:**

1. `integration/ExchangeRateProvider` es una interfaz (aquí está el polimorfismo que pide el taller):
   ```java
   public interface ExchangeRateProvider {
       TasaCambio obtenerTasa(String origen, String destino);   // lanza ServicioExternoException si no hay respuesta
   }
   ```
   Se recomienda un `record TasaCambio(String origen, String destino, BigDecimal tasa, LocalDate fecha, String proveedor)` en `model`; es un record, no una entidad. Así se puede mostrar la **fecha de referencia** (INT04).
2. `integration/FrankfurterClient` hace el HTTP:
   - `java.net.http.HttpClient`, con 10 s para conectar y 15 s por petición;
   - lee el JSON con **Jackson** (`ObjectMapper`);
   - si la respuesta es 422, lanza un error de "moneda no admitida" (API04);
   - si hay timeout, error de red o 5xx, lanza `ServicioExternoException` (API05/INT03).

   `FrankfurterProvider implements ExchangeRateProvider` lo usa.
3. `service/ConversionService`:
   - **Firma acordada con A**, que la usa en el dashboard: `ResultadoConversion convertir(BigDecimal importe, String origen, String destino)`. `ResultadoConversion` lleva importe original, importe convertido, tasa, fecha, `desdeCache` y `advertencia`.
   - Valida: importe ≥ 0 y no nulo, códigos `[A-Z]{3}` (mayúsculas).
   - Si las monedas son **iguales**, devuelve el importe original sin llamar a la API (API06).
   - **Caché** en memoria (`ConcurrentHashMap`) por par de monedas, con vigencia configurable (por ejemplo 30 minutos), para no llamar a la API en cada recarga.
   - Si la API falla y hay una tasa en caché aunque esté vencida, la usa y avisa: "tasa del dd/MM/yyyy, el servicio no respondió".
   - Redondeo: importes a 2 decimales con `HALF_UP` (`e:importe`); tasa con 4 o más decimales (`e:tasa`).
   - Tiene un constructor que recibe un `ExchangeRateProvider`. Así las pruebas pueden inyectar uno falso que simula la caída de la API (API05/INT03) sin cortar internet.
4. `controller/ConversionServlet` en `/conversion`:
   - **GET** muestra el formulario.
   - **POST** con `csrf` muestra el resultado en la misma vista: aquí está bien hacer forward, porque solo calcula y no cambia datos.
   - Un error se muestra con `mostrarMensaje(req, texto, true)` y el formulario conserva los valores.
5. `views/conversion.jsp`:
   - importe y monedas (selector de origen y destino con PEN, USD, EUR y otras de `/v2/currencies` si se quiere);
   - resultado destacado, tasa, **fecha de la tasa** y proveedor;
   - advertencia si hay una.
   - **Mashup (INT01, INT02):** además, una sección "Mis saldos convertidos" con las cuentas del cliente (`CuentaRepository.listarPorCliente`), cada una con su saldo en la moneda original y convertido a la moneda elegida. Si la API no responde, se muestran **los saldos igual** con el aviso (INT03).

**Integración con A (último día):** el dashboard de A llama a `new ConversionService().convertir(cuenta.getSaldo(), cuenta.getMoneda().getCodigoIso(), "USD")`. B **no edita** `dashboard.jsp`; solo mantiene estable esa firma.

### 7.2 Agencias, mapa y rutas

1. **`model/Agencia`** (5.2) y **`repository/AgenciaRepository`** con `listarActivas(em)`: `where a.estado = 'ACTIVA' order by a.nombre`.
2. **`service/AgenciaService.obtenerAgenciasDisponibles()`:** solo agencias **ACTIVAS** (MAP02, MAP04).
   - Además **excluye las que tienen coordenadas inválidas**: latitud fuera de [-90, 90], longitud fuera de [-180, 180], o (0,0).
   - De cada una registra un aviso en el log con `java.util.logging.Logger` (nombre o código de la agencia, **nunca** coordenadas de clientes) (MAP12).
3. **`controller/AgenciaApiServlet`** en `/api/agencias` (GET, `application/json; charset=UTF-8`, con **Gson**):
   - devuelve un **DTO**, no la entidad. No hay que exponer datos internos: `fecha_registro` ni `estado`.
   - si hay error, responde 500 con `{"error":"No fue posible consultar las agencias"}`, sin la traza.

   Formato:
   ```json
   [{"codigo":"AGE001","nombre":"Agencia EurekaBank Centro","direccion":"…","ciudad":"Quito",
     "telefono":"022345678","horario":"Lunes a viernes 09:00-17:00","servicios":"…",
     "latitud":-0.220164,"longitud":-78.512327}]
   ```
4. **`controller/AgenciasServlet`** en `/agencias` (GET): `mostrar("agencias", …)`.
5. **`views/agencias.jsp`**:
   - Carga `leaflet@1.9.4` (CSS y JS de unpkg), `/css/agencias.css` y `/js/mapa.js` con los atributos de `<t:pagina>`.
   - Tiene un `<div id="mapa">` con altura fija (por ejemplo 480 px).
   - **Panel lateral:**
     - lista de agencias;
     - datos de la seleccionada (MAP07);
     - botón "Usar mi ubicación";
     - opción para escribir la ubicación a mano (dirección o lat/lon): el PDF pide no obligar a compartir la ubicación;
     - selector de criterio **Más rápida / Más corta**;
     - lista de rutas alternativas;
     - instrucciones paso a paso.
6. **`js/mapa.js`** (JavaScript puro, sin frameworks):
   - Mapa centrado en Quito (`[-0.2, -78.5]`, zoom 12) con teselas `https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png` y la atribución de OSM (MAP01).
   - `fetch(raiz + '/api/agencias')`: si responde 401 vuelve al login; marcadores con popup (MAP02, MAP07).
   - `navigator.geolocation.getCurrentPosition`:
     - si se autoriza, pone un marcador del cliente (MAP05);
     - si se niega o hay error, muestra un aviso "No se obtuvo tu ubicación; escríbela manualmente" y el mapa sigue funcionando (MAP06).
     - **No** se envía ni se guarda la ubicación en el servidor.
   - **Rutas OSRM:** `https://router.project-osrm.org/route/v1/driving/{lonO},{latO};{lonD},{latD}?alternatives=true&steps=true&overview=full&geometries=geojson`. Ojo: OSRM pide **longitud primero**.
     - Lista las alternativas con distancia (km) y duración (min) (MAP08).
     - "Más rápida" elige la de menor `duration` (MAP09); "Más corta", la de menor `distance` (MAP10).
     - Dibuja la elegida con `L.geoJSON` y la destaca.
     - Instrucciones a partir de `legs[].steps[].maneuver` (`type`, `modifier`) y `name`, traducidas al español con un mapa simple (`turn` + `left` → "Gira a la izquierda en …").
   - Si OSRM falla (sin red, 429 o timeout con `AbortController`), muestra el aviso "El servicio de rutas no está disponible" y **el mapa y las agencias siguen visibles** (MAP11).
   - **Cómo pasar `raiz` al JS:** con `<main data-raiz="${raiz}">`, leído con `document.querySelector('[data-raiz]').dataset.raiz`.
   - Los textos que vienen de la base se insertan con `textContent`, nunca con `innerHTML` (XSS).
7. **MAP03:** para registrar una agencia nueva basta un `INSERT` en MySQL (no hay pantalla de administración de agencias); debe aparecer al recargar el mapa. Si se quiere, se puede hacer una pantalla `/admin/agencias` (ADMIN).

### 7.3 Pruebas de B (`pruebas/PruebaConversion`, `pruebas/PruebaAgencias`)

Son clases con `main()`, sin framework, que imprimen `[OK]` o `[FALLA]` y al final `PRUEBA APROBADA`. Cuando la rama de A (`taller2_3-nucleo`) esté en `main`, usar `pruebas/Comprobador`: `comprobar(texto, condición)`, `esperarRechazo(...)`, `terminar()` y `cuentasDescuadradas()` para la consulta de cuadre. Como modelo, ver `PruebaNucleoBancario`.

| Caso | Cómo se prueba | Resultado esperado |
|------|----------------|--------------------|
| API01 | `convertir(1, "USD", "EUR")` | Tasa > 0 y fecha no nula |
| API02 | `convertir(1, "EUR", "USD")` | Tasa > 0 |
| API03 | `convertir(100, "USD", "EUR")` | 100 × tasa, redondeado a 2 decimales |
| API04 | `convertir(100, "USD", "XYZ")` y `"usd"` | Error controlado (mensaje claro, sin traza) |
| API05 | `ConversionService` con un `ExchangeRateProvider` falso que lanza `ServicioExternoException` | Mensaje "servicio externo no disponible" |
| API06 | `convertir(250, "USD", "USD")` | 250.00, sin llamar a la API |
| INT01–02 | En `/conversion`, con sesión de 00005 | Saldo de la BD, tasa y saldo convertido |
| INT03 | Proveedor falso caído (o `FrankfurterClient` apuntando a una URL inválida) | Saldos visibles y la advertencia |
| INT04 | Resultado | Muestra la fecha de referencia de la tasa |
| MAP01–12 | `PruebaAgencias` cubre MAP02, 04 y 12 contra la BD (inserta temporalmente una agencia con latitud 999 y la deja INACTIVA al final, porque no hay DELETE). Los demás se prueban en el navegador | Captura de pantalla de cada caso para las evidencias |

### 7.4 Documentación de B

Va en `PARCIAL2/Taller2_3/docs/`. A ya creó `arquitectura.md`, `mer.md`, `requisitos.md`, `manual.md` y `preguntas.md`: B **completa sus secciones** (las marcadas como *Persona B*) en `requisitos.md`, `preguntas.md` y `manual.md`, sin reescribir las demás.

- RF08–RF09, conversión y agencias, con sus criterios de aceptación;
- descripción del módulo de agencias: secuencia navegador → `/api/agencias` → MySQL, más OSRM y OSM;
- respuestas a las **preguntas 1, 6 y 8** del taller;
- evidencias de API01–06, INT01–04 y MAP01–12.

---

## 8. Persona C: pagos con código QR

### 8.1 Flujo y rutas

| Ruta | Clase | Qué hace |
|------|-------|----------|
| `GET /admin/qr` (ADMIN) | `AdminQRServlet` | Lista los establecimientos y sus QR, cada uno con su imagen `<img src="${raiz}/qr/imagen?id=…">`. Botón "Generar QR" (POST con csrf): llama a `QRService.generarCodigo(idEstablecimiento)`, que **solo** acepta comercios ACTIVOS. Botón "Activar o desactivar QR" |
| `GET /qr/imagen?id=` (ADMIN) | `QRServlet` | PNG generado con **ZXing** (`QRGenerator.generarQR(texto)`, 300×300, margen 2). El contenido es `EUREKABANK\|PAY\|<token>`. Cabeceras `image/png` y `Cache-Control: no-store`. 404 si no existe o está inactivo |
| `GET /pago-qr` | `MostrarPagoQRServlet` | Página con el escáner **html5-qrcode 2.3.8** (`https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js`). Al leer `EUREKABANK\|PAY\|<uuid>` redirige a `/pago/qr?token=<uuid>`. También tiene un campo para **pegar el token a mano**: sirve para probar sin cámara y como alternativa accesible |
| `GET /pago/qr?token=` | `PagoQRServlet` | Valida el token (formato UUID, existe, ACTIVO, no expirado, comercio ACTIVO; QR01–04 y QR11). Muestra `confirmar-pago.jsp`: comercio, RUC, selector con **las cuentas propias activas** del cliente, campo de importe y campo oculto `claveIdempotencia` (`UUID.randomUUID()` generado aquí y guardado en la sesión, asociado a este token) |
| `POST /pago/confirmar` | `ConfirmarPagoServlet` | Llama a `PagoService.procesarPago(...)`. Si todo va bien: `avisar` + `redirigir("/pagos/comprobante?ref=…")`. Si hay error de negocio: vuelve a `/pago/qr?token=…` con el aviso |
| `GET /pagos/comprobante?ref=` | `ComprobanteServlet` | Comprobante: referencia, fecha, comercio, cuenta origen (enmascarada: `****0002`), importe, moneda, estado y botón Imprimir. **Solo si el pago es del cliente de la sesión**; si no, 404 o 403 (QR16) |
| `GET /pagos/historial` | `HistorialPagosServlet` | Pagos del cliente con `JOIN FETCH p.establecimiento`, ordenados por fecha descendente, con enlace a cada comprobante (QR15). Estado vacío si no hay pagos |

### 8.2 `PagoService.procesarPago`: el núcleo, ACID

Firma sugerida:

```java
public Pago procesarPago(String codigoCliente, String cuentaOrigen, String token, BigDecimal importe, String claveIdempotencia)
```

Todo ocurre dentro de **una** llamada a `JpaUtil.enTransaccion(em -> { ... })`:

1. **Validaciones simples, antes de la transacción:**
   - importe no nulo, **> 0** (QR06), máximo 2 decimales y un tope razonable;
   - `claveIdempotencia` con formato UUID;
   - `cuentaOrigen` con formato `\d{8}`.
2. **Idempotencia (QR13):** buscar un pago con esa `clave_idempotencia`.
   - Si existe, **devolver ese mismo pago**. No se cobra otra vez ni se lanza error: el doble envío termina en el mismo comprobante.
   - Además, la columna es `UNIQUE`: si dos peticiones llegan a la vez, la segunda falla en el `INSERT`. Se atrapa esa excepción (`ConstraintViolationException` o `PersistenceException`) y se busca el pago existente.
3. **QR y comercio:** QR por token con `JOIN FETCH q.establecimiento e JOIN FETCH e.cuentaReceptora`.
   - QR inexistente: error de negocio (QR02). `getResultStream().findFirst()`, no `getSingleResult()`, para no lanzar `NoResultException`.
   - QR inactivo (QR03), expirado (`fechaExpiracion < now`, QR04) o comercio inactivo (QR11): error de negocio.
4. **Cuenta origen:** debe ser **del cliente de la sesión** (`CuentaRepository.perteneceA`); si no, se rechaza (QR08). Debe estar activa. No puede ser la misma cuenta que la del comercio.
5. **Bloqueo en orden (para no tener interbloqueos):** ordenar los dos códigos de cuenta (`compareTo`) y llamar a `CuentaRepository.buscarParaActualizar` **en ese orden**.
6. **Reglas con las cuentas ya bloqueadas:**
   - **misma moneda** en origen y destino, si no se rechaza (QR12);
   - **saldo suficiente**, si no se rechaza (QR10).
7. **Movimientos** (constructor de `Movimiento`, que ya incrementa `int_cuencontmov`):
   - **débito** en origen: `new Movimiento(origen, tipo011, importe, Movimiento.EMPLEADO_INTERNET, destino.getCodigo())`, y `origen.setSaldo(saldo - importe)`;
   - **crédito** en destino: `new Movimiento(destino, tipo012, importe, Movimiento.EMPLEADO_INTERNET, origen.getCodigo())`, y `destino.setSaldo(saldo + importe)`;
   - `em.persist(...)` de ambos.
8. **Pago:**
   - `referencia` única, por ejemplo `PQR-yyyyMMdd-` + 6 caracteres aleatorios o el id;
   - `moneda` igual a `origen.getMoneda().getCodigoIso()`, `estado = "COMPLETADO"`, `fechaPago = now`;
   - `movDebito` y `movCredito` con los números de movimiento.
9. **QR14 (error durante el crédito):** cualquier excepción después del débito hace que `enTransaccion` haga **rollback de todo**, incluido el débito.
   - Para probarlo, `PagoService` tiene un "punto de falla" que solo usan las pruebas. Por ejemplo, un constructor que recibe un `Runnable antesDelCredito` que lanza una excepción.
   - La prueba verifica que el saldo y el contador de la cuenta origen **no cambiaron** y que no quedó ningún pago.
10. Errores de negocio: una excepción propia (`PagoRechazadoException extends RuntimeException`) con mensaje para el usuario. Los demás errores se registran en el log y se muestra "No se pudo completar el pago".

### 8.3 Pruebas de C (`pruebas/PruebaPagosQR`)

Es una clase `main()` contra la BD, usando los servicios directamente. Los casos de pantalla se prueban además en el navegador, con capturas.

| Caso | Datos |
|------|-------|
| QR01 | Token `1111…` → comercio Supermercado Los Andes |
| QR02 | UUID aleatorio → rechazado |
| QR03 | `2222…` → rechazado (inactivo) |
| QR04 | `3333…` → rechazado (expirado) |
| QR05 / QR06 | Importe 4.50 permitido; -1 y 0 rechazados |
| QR07 / QR08 | Cliente 00005 con la cuenta 00100002: permitido. Cliente 00005 con 00200003 (del 00007): rechazado |
| QR09 | 00005 paga 45.50 desde 00100002 (USD) a `1111…` → saldos −45.50 y +45.50, 1 pago, 1 movimiento 011 y 1 movimiento 012 (tabla 28 del PDF) |
| QR10 | Importe mayor que el saldo → rechazado y nada cambia |
| QR11 | `4444…` → rechazado (comercio inactivo) |
| QR12 | 00005 paga desde **00100001 (PEN)** a un comercio en USD → rechazado |
| QR13 | Dos llamadas con la misma clave → un solo pago y un solo débito |
| QR14 | Punto de falla antes del crédito → rollback total |
| QR15 | El historial de 00005 contiene los pagos anteriores |
| QR16 | El comprobante de un pago de 00005 pedido por 00001 → acceso denegado |
| Cuadre | Al final, la consulta 5 de `04_consultas.sql` sigue con `ok_saldo=1` y `ok_contador=1` |

Para la prueba integral del PDF (tabla 27), los valores son: cliente 00005, cuenta 00100002 (USD); comercio Supermercado Los Andes, cuenta 00200004 (USD, 1 000.00); importe 45.50. Los saldos esperados dependen del saldo inicial: anotar el antes y el después.

Las consultas de comprobación del PDF (`SELECT id_pago, referencia, importe, moneda, estado, fecha_pago FROM pagos;`) funcionan tal cual.

> Las pruebas **dejan datos** (pagos y movimientos), porque no hay DELETE. No importa en local. En RDS, correrlas solo una vez para las evidencias.

### 8.4 Documentación de C

- Va en los mismos archivos de `docs/` que creó A. C **completa sus secciones** (las marcadas como *Persona C*) en `requisitos.md`, `preguntas.md` y `manual.md`.
- RF11–RF21, del pago QR, con sus criterios de aceptación;
- sección **ACID y seguridad**: atomicidad (rollback de QR14), aislamiento (`PESSIMISTIC_WRITE` en orden), idempotencia, CSRF, control de acceso al comprobante y token opaco en el QR;
- respuestas a las **preguntas 3, 4 y 5**;
- evidencias de QR01–16 y de la prueba integral, con capturas y resultados de las consultas.

---

## 9. Definición de terminado (para B y C)

- [ ] `mvn clean package` sin errores. Despliegue con `--precompilejsp=true` sin errores.
- [ ] `/estado` muestra `Esquema: OK` y las entidades nuevas en la lista.
- [ ] Todas las páginas usan `<t:pagina>`, `<t:barraSuperior volver="${raiz}/dashboard">` y las clases del diseño "Azul". Se ven bien en el móvil (ancho de 390 px).
- [ ] Todos los POST llevan `csrf`. Ninguna página hace forward después de un POST que cambia datos.
- [ ] Nada de claves, coordenadas del cliente ni trazas de excepciones en la pantalla o en el log.
- [ ] Las clases de prueba terminan en `PRUEBA APROBADA`, y la consulta de cuadre sigue OK.
- [ ] Solo se tocaron archivos propios (sección 3.1). `git status` no muestra `db.properties` ni `target/`.
- [ ] Hay un PR de la rama propia hacia `main` con: qué se hizo, cómo probarlo y qué casos del taller cubre.

## 10. Problemas frecuentes

| Síntoma | Causa y solución |
|---------|------------------|
| `/estado`: `Schema-validation: missing table [agencias]` | No se corrió el script 10, 11 o 12 en esa base. Correrlo (es idempotente) |
| `Schema-validation: wrong column type … found [char], but expecting [varchar]` | Falta `@JdbcTypeCode(SqlTypes.CHAR)` en una columna CHAR |
| `/estado`: `Communications link failure` | MySQL apagado, o en AWS el túnel cerrado. Revisar `db.url` |
| POST responde 403 "La página caducó" | Falta `<input type="hidden" name="csrf" …>` o la sesión expiró. Volver a abrir la página |
| Al desplegar: `Exception while preparing the app … hibernate …` | Alguien agregó un `persistence.xml`. Borrarlo |
| La JSP no compila con `switch` o `var` | Scriptlet con sintaxis moderna (`-source 8`). Pasar la lógica al servlet o servicio |
| La cámara o la ubicación no se activan | No es `localhost` ni `https`. Probar en `http://localhost:8080` o por `https://…:8181` |
| `LazyInitializationException` en la JSP | Una relación LAZY no se cargó antes de cerrar el `EntityManager`. Usar `JOIN FETCH` en la consulta |
