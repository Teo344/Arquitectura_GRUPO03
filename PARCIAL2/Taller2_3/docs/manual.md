# Manual: EurekaBank Mashup (Taller 2.3)

## 1. Requisitos

| Componente | Versión |
|------------|---------|
| JDK | 21 o superior |
| Maven | 3.9 (sirve el que trae NetBeans) |
| Servidor | Payara 7 (Jakarta EE 11) |
| Base de datos | MySQL 8.x local o la RDS del grupo (`grupo03-mysql`) |
| Navegador | Uno actual. Para la cámara (pago QR) y la ubicación (agencias) hace falta `localhost` o `https` |

## 2. Base de datos

Los scripts de TG.2.1 están en `PARCIAL2/TG.2.1. PAO202651_EUREKA_BDDNUBE_SOAP_JAVA_NRC36884_GR03/03. BDD/01. SCRIPTS/`. Los del taller, en `PARCIAL2/Taller2_3/bdd/mysql/`.

| Orden | Script | Notas |
|-------|--------|-------|
| 1 | `01_crea_bd.sql` (TG.2.1) | ⚠️ Borra y crea `eurekabank`. En RDS, solo si el grupo está de acuerdo |
| 2 | `02_carga_datos.sql` (TG.2.1) | Datos de ejemplo |
| 3 | `03_usuario_app.sql` (TG.2.1) | Usuario de la aplicación `eureka` |
| 4 | `10_usuarios_cliente.sql` | Usuarios de la banca en línea |
| 5 | `11_pagos_qr.sql` | Pagos QR |
| 6 | `12_agencias.sql` | Agencias |

```powershell
mysql -uroot -p --default-character-set=utf8mb4 < "ruta\al\script.sql"
```

Los scripts 10 a 12 son idempotentes: se pueden correr varias veces.

**En AWS RDS:**

1. Desde `PARCIAL2/BDD_NUBE_AWS`, ejecutar `.\aws-bdd.ps1 encender mysql` y luego `.\aws-bdd.ps1 tunel mysql`, y dejar abierta esa ventana.
2. Correr **solo** los scripts 10, 11 y 12 contra `127.0.0.1:3307`.
3. Al terminar, `.\aws-bdd.ps1 apagar mysql`.

## 3. Configuración

Copiar `EurekaBankMashup/src/main/resources/db.properties.example` como `db.properties`, en la misma carpeta. Ese archivo no se sube al repositorio.

| Propiedad | Local | AWS (por el túnel) |
|-----------|-------|--------------------|
| `db.url` | `jdbc:mysql://127.0.0.1:3306/eurekabank?...` | `jdbc:mysql://127.0.0.1:3307/eurekabank?...` |
| `db.usuario` / `db.clave` | `eureka` / la clave del script 03 | igual |
| `app.modoDesarrollo` | `true` (habilita `/dev/login`) | **`false`** en la entrega |
| `db.pool.maximo` (opcional) | 10 | 10 |

Cualquier propiedad se puede cambiar al iniciar Payara con `-Dnombre=valor`.

## 4. Compilar y desplegar

```powershell
cd PARCIAL2\Taller2_3\EurekaBankMashup
mvn clean package
asadmin start-domain domain1
asadmin deploy --force=true --precompilejsp=true target\EurekaBankMashup.war
```

Abrir <http://localhost:8080/EurekaBankMashup/estado>. Debe decir `Conexión: OK` y `Esquema: OK`, y mostrar la lista de entidades. Si dice ERROR, la causa aparece debajo: tabla faltante, clave incorrecta, túnel cerrado…

## 5. Uso

### Usuarios y datos de prueba

Los crean los scripts 10 y 11. **La clave de todos es `MONSTER9`.**

| Usuario | Cliente | Cuentas | Para probar |
|---------|---------|---------|-------------|
| `alan` | 00005 ALAN ALBERTO ARANDA | 00100001 PEN 6,900.00 · 00100002 USD 4,500.00 | Cliente principal de las pruebas automáticas, depósitos, retiros, conversión y pagos QR |
| `juan` | 00023 JUAN PEREZ GOMEZ | 00400001 USD 2,500.00 · 00400002 USD 500.00 · 00400003 PEN 1,200.00 · 00400004 USD **CANCELADA** | Ejemplos del PDF: <ul><li>CP01–CP03: 2,500 → depositar 500 → retirar 300 = 2,700.</li><li>Prueba integral del pago QR: 500.00 → 454.50 pagando 45.50 a Los Andes.</li><li>QR12: pagar desde la cuenta PEN.</li><li>CP08: la cuenta cancelada no aparece para operar.</li></ul> |
| `eric` | 00001 ERIC GUSTAVO CORONEL | 00200002 PEN | "Otro cliente": no ve comprobantes ajenos (QR16) |
| `edgar` | 00007 EDGAR RAFAEL CHAVEZ | 00200003 USD | Dueño de la cuenta ajena 00200003 (CTA-001, QR08) |
| `pedro` | 00002 PEDRO HUGO VALENCIA | — | Usuario **inactivo**: AUTH-002 |
| `maria` | 00025 MARIA LOPEZ VERA | 00400005 USD 267.25 | Ya pagó 4 veces en Cafetería La Ronda (historial "Mis pagos") |
| `losandes` | 00021 SUPERMERCADO LOS ANDES | 00200004 USD 1,000.00 | Comercio activo sin cobros previos: el de la prueba integral del PDF (1,000 → 1,045.50) |
| `laronda` | 00024 CAFETERIA LA RONDA | 00200006 USD 82.75 | Comercio con 4 cobros de prueba en 2 códigos QR: pantalla **Cobros recibidos** |
| `elperno` | 00022 FERRETERIA EL PERNO | 00200005 USD 100.00 | Comercio **inactivo** (QR11) |
| `admin` | 00008 ROSA LIZET FLORES | 00200001 PEN | Rol ADMIN: Códigos QR y Cobros de comercios |

**Otras formas de probar:**

- 5 claves incorrectas seguidas con cualquier usuario lo bloquean 5 minutos (AUTH-004).
- En desarrollo, `/dev/login?cliente=00024&ir=/comercio/cobros` entra sin clave y abre esa página.

**Códigos QR** (pegar el token en "Pagar con QR" o abrir `/pago/qr?token=...`):

| Token | Comercio | Resultado esperado |
|-------|----------|--------------------|
| `11111111-1111-4111-8111-111111111111` | Supermercado Los Andes | Pago aceptado (QR01, QR05–QR10, QR13–QR16) |
| `22222222-2222-4222-8222-222222222222` | Supermercado Los Andes | QR inactivo (QR03) |
| `33333333-3333-4333-8333-333333333333` | Supermercado Los Andes | QR expirado (QR04) |
| `44444444-4444-4444-8444-444444444444` | Ferretería El Perno | Comercio inactivo (QR11) |
| `55555555-5555-4555-8555-555555555555` | Cafetería La Ronda | Pago aceptado (caja 1) |
| `66666666-6666-4666-8666-666666666666` | Cafetería La Ronda | Pago aceptado (caja 2, vigente hasta el 31/12/2027) |
| Cualquier otro UUID | — | QR no registrado (QR02) |

**Agencias** (script 12):

- AGE001–AGE006 son activas en Quito (MAP02).
- AGE007 está inactiva (MAP04).
- AGE008 (latitud 999) y AGE009 (0, 0) son activas pero tienen coordenadas inválidas. No aparecen en el mapa y dejan un aviso en el log (MAP12).

### Navegación

Con la sesión iniciada, todas las páginas tienen un **menú lateral**:

- **Grupos:** Inicio · Mi banca · Servicios · Pagos QR. "Mi comercio" solo aparece si el cliente es dueño de un establecimiento, y "Administración" solo para el rol ADMIN.
- **Página actual:** queda marcada en el menú.
- **Cerrar sesión:** está al pie, junto al nombre del usuario.
- **Pantallas de menos de 1024 px:** el menú se abre con el botón ☰ de la barra superior y se cierra con la X, tocando fuera de él o con Esc.

**Pantallas:**

| Pantalla | Ruta | Qué permite |
|----------|------|-------------|
| Login | `/login` | Entrar con usuario y contraseña. Tras 5 intentos fallidos, el usuario queda bloqueado 5 minutos |
| Dashboard | `/dashboard` | Mis datos, saldos de cada cuenta y totales por moneda, últimos 5 movimientos y acceso a todos los módulos |
| Mis cuentas | `/cuentas` | Lista de cuentas y ficha de la elegida: titular, moneda, sucursal, fecha de creación, estado y movimientos |
| Movimientos | `/movimientos` | Historial de la cuenta elegida, del más reciente al más antiguo |
| Depósito / Retiro | `/deposito`, `/retiro` | <ol><li>Elegir una cuenta propia activa y el importe.</li><li>Continuar.</li><li>Confirmar en el diálogo.</li><li>Leer el comprobante con el nuevo saldo.</li></ol> |
| Conversión | `/conversion` | <ol><li>Escribir el importe y las monedas de origen y destino (código ISO, por ejemplo USD, PEN o EUR).</li><li>Convertir: se ven el resultado, la tasa, su fecha y el proveedor.</li><li>Abajo, "Mis saldos" muestra cada cuenta convertida a la moneda de destino.</li><li>Si aparece un aviso amarillo, la tasa es antigua o el servicio no respondió.</li></ol> |
| Agencias | `/agencias` | <ol><li>Paso 1: "Usar mi ubicación" (aceptar el permiso del navegador), escribir una dirección o `lat, lon`, o tocar el mapa.</li><li>Paso 2: elegir una agencia en la lista o en el mapa; se ven su dirección, teléfono, horario y servicios.</li><li>Paso 3: elegir "Más rápida" o "Más corta"; se dibuja la ruta y se listan las alternativas y las instrucciones.</li><li>La ubicación solo funciona en `http://localhost` o por `https://`. No se guarda en EurekaBank.</li></ol> |
| Pago QR | `/pago-qr` y `/pagos/historial` | <ol><li>Escanear el código del comercio, o pegar el token.</li><li>Elegir la cuenta y el importe, y confirmar.</li><li>Leer el comprobante.</li></ol>"Mis pagos" muestra el historial. |
| Cobros recibidos | `/comercio/cobros` | Solo para clientes dueños de un establecimiento. Muestra los pagos QR que recibieron sus comercios: indicadores (cobros, total, ticket promedio, último cobro), totales por establecimiento y por código QR, y el detalle con el pagador abreviado y la cuenta enmascarada. Se puede filtrar por establecimiento y fechas |
| Códigos QR | `/admin/qr` | Solo ADMIN. Genera, activa o desactiva los QR de cada establecimiento. "Ver cobros recibidos" abre los cobros de ese establecimiento |
| Cobros de comercios | `/admin/cobros` | Solo ADMIN. Lo mismo que "Cobros recibidos", para todos los establecimientos y con el nombre completo del pagador |
| Cerrar sesión | pie del menú lateral | Cierra la sesión |

**Mensajes de error frecuentes:**

| Mensaje | Qué hacer |
|---------|-----------|
| `Usuario o contraseña incorrectos (AUTH-001)` | Revisar los datos |
| `Saldo insuficiente… (MOV-002)` | Retirar un importe menor |
| `El importe debe ser mayor que cero… (MOV-001)` | Usar un número positivo con 2 decimales como máximo |
| `La cuenta no se encuentra activa (CTA-002)` | No se puede operar una cuenta cancelada |
| `No se pudo completar la operación… (SYS-001)` | Problema de conexión: revisar `/estado` |

## 6. Pruebas

Son clases con `main()` en `ec.edu.monster.pruebas`. Se ejecutan con *Run File* en el IDE y terminan en `PRUEBA APROBADA`.

| Clase | Necesita | Qué prueba |
|-------|----------|------------|
| `PruebaConexion` | Base de datos | Hibernate valida el esquema y lista cuentas |
| `PruebaNucleoBancario` | Base de datos | CP01–CP08, cuentas ajenas, rollback, login y cuadre |
| `PruebaConcurrenciaNucleo` | Base de datos | 10 retiros simultáneos: saldo exacto y números consecutivos |
| `PruebaWebNucleo` | Payara y base de datos | Login, CSRF, dashboard, control de acceso, depósito, doble envío y salida |
| `PruebaConversion` | Base de datos e internet | API01–API06 e INT01–INT04 |
| `PruebaAgencias` | Base de datos | MAP02–MAP04, MAP12 y el JSON de `/api/agencias` |
| `PruebaPagosQR` | Base de datos | QR01–QR16 y cuadre |
| `PruebaNavegacionCobros` | Payara y base de datos | Usuarios de prueba (AUTH-002, juan, CP08), menú lateral según el rol, opción actual, Cobros recibidos del comercio (filtros, datos ajenos) y Cobros de comercios del admin |

> Las pruebas registran movimientos reales: el usuario `eureka` no tiene permiso de DELETE. En RDS, ejecutarlas una sola vez para las evidencias.
