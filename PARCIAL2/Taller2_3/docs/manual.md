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

**Usuarios de prueba** (script 10). La clave de todos es `Eureka123`:

| Usuario | Cliente | Cuentas | Rol |
|---------|---------|---------|-----|
| `alan` | 00005 ALAN ALBERTO ARANDA | 00100001 (PEN), 00100002 (USD) | CLIENTE |
| `eric` | 00001 ERIC GUSTAVO CORONEL | 00200002 (PEN) | CLIENTE |
| `edgar` | 00007 EDGAR RAFAEL CHAVEZ | 00200003 (USD) | CLIENTE |
| `admin` | 00008 ROSA LIZET FLORES | 00200001 (PEN) | ADMIN |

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
| Pago QR | `/pago-qr` y `/pagos/historial` | *Módulo de la Persona C* |
| Códigos QR | `/admin/qr` | Solo ADMIN. *Módulo de la Persona C* |
| Salir | botón **Salir** | Cierra la sesión |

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

> Las pruebas registran movimientos reales: el usuario `eureka` no tiene permiso de DELETE. En RDS, ejecutarlas una sola vez para las evidencias.
