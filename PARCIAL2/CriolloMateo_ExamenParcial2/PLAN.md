# Examen Parcial 2: TicketPremium FIFA 2026 (Java RESTful): plan de trabajo

Autor: Mateo Criollo, rama `CriolloMateo_ExamenParcial2`.
Fuentes: `Proyecto TicketPremium FIFA2026.docx` y los scripts `01/02/03_*_DDL|DML.sql` de esta carpeta.
Referencia (solo estructura y estilo, no se copia su funcionalidad): `PARCIAL1/EX.1.1`. Mashups: `PARCIAL2/Taller2_3`
y `TG.2.3` (mapa, conversión de monedas y pago QR). El código de este examen se escribe nuevo para TicketPremium.

## 1. Decisiones tomadas

| Tema | Decisión |
|---|---|
| Protocolo | **Todo REST** (JAX-RS). El caso pide SOAP, pero el examen es "Java RESTful": se aclara en la defensa. |
| Base de datos | **MySQL 8.4 en AWS RDS** (`grupo03-mysql`, túnel 127.0.0.1:3307): `bancodb`, `fifadb`, `ticketpremiumdb`. |
| Claves | Regeneradas (BCrypt): admin `Admin123*`, clientes `Cliente123*`. |
| Pago QR | Como el Taller 2.3: tercera forma de pago; el banco debita al cliente y acredita a TicketPremium. |
| Entregables | **Código y BDD**. Sin ERS, ECUD, MER ni manual por ahora. |
| Extras | Mashups del Taller 2.3: **mapa**, **conversión de monedas** y **pago con QR visible**. |

## 2. Arquitectura: 3 sistemas separados + 4 clientes

```
 Clientes (NUNCA tocan la BD): Consola · Escritorio Swing · Web JSP · Android (Java + Kotlin Compose)
                     │  Bearer token
                     ▼
 WS_TICKETPREMIUM_JAVA_REST ── HTTP REST ──► WS_FIFA_JAVA_REST     (BD FifaDB)
   BD TicketPremiumDB        ── X-Api-Key ─► WS_BANCO_JAVA_REST    (BD BancoDB: Core + módulo de crédito)
   Frankfurter (monedas) · ZXing (QR) · OpenStreetMap (mapa)
```

- **Federación (FIFA)**: solo expone servicios: partidos disponibles, localidades con disponibilidad y decremento.
- **Core bancario**: solo expone servicios: sujeto de crédito, monto máximo, otorgar crédito con amortización y pago QR.
- **TicketPremium**: CRUD MVC (países, estadios, localidades, partidos, clientes), carrito, factura con IVA,
  formas de pago, reporte de ventas y mapa del estadio. Es el único servidor con el que hablan los clientes.
- Cada sistema es un WAR distinto en Payara 7 y tiene su propia base, para demostrar que son sistemas diferentes.

Paquetes y convenciones REST idénticos a EX.1.1: `ec.edu.monster.{controladores.recursos, vista, servicios, datos,
modelo, seguridad, pruebas}`, base `/api/v1`, errores en `application/problem+json`, pruebas con `main()`.

## 3. Estructura de carpetas

```
CriolloMateo_ExamenParcial2/
  PLAN.md
  Proyecto TicketPremium FIFA2026.docx      (enunciado, no se toca)
  03. BDD/
    banco/            00_usuario.sql 01_crea_bd.sql 02_carga_datos.sql 03_consultas.sql
    fifa/             (igual)
    ticketpremium/    (igual)
    README.txt        orden de ejecución en RDS y cómo abrir el túnel
  04. SERVIDOR/
    WS_BANCO_JAVA_REST/           nuevo
    WS_FIFA_JAVA_REST/            nuevo, pequeño
    WS_TICKETPREMIUM_JAVA_REST/   nuevo
  04. CLICON/  WS_TICKETPREMIUM_JAVA_REST_CLICON
  04. CLIESC/  WS_TICKETPREMIUM_JAVA_REST_CLIESC
  04. CLIWEB/  WS_TICKETPREMIUM_JAVA_REST_CLIWEB
  04. CLIMOV/  proyecto Android
```

Los scripts originales del docente se mueven a `03. BDD/originales/` sin cambios; los adaptados quedan al lado.

## 4. Base de datos: ajustes sobre los scripts entregados

Los scripts vienen en **T-SQL (SQL Server)**. Todo lo de esta sección es obligatorio para que el caso funcione:

1. **Fechas**: todos los partidos son de junio y julio de 2026 y hoy es 14-dic-2026, así que la regla
   "FECHA >= fecha actual" no devolvería nada. Propuesta: una propiedad `fifa.fechaReferencia` en la configuración del
   servidor FIFA (vacía = hoy; en la demo, `2026-06-01`). Los datos reales no se tocan.
2. **BancoDB** solo carga clientes. Hay que agregar cuentas y movimientos con fechas relativas a la actual
   (`DATEADD(day, -n, GETDATE())`), para que cada regla de crédito tenga un cliente que la cumpla y otro que no:
   sujeto aprobado, sin depósito en el último mes, hombre menor de 25 años (Pedro, 2004), con crédito activo e inactivo (Ana).
3. **Amortizaciones** no guarda interés, capital ni saldo. Se agregan `Interes`, `Capital` y `Saldo`, porque el
   formato del caso los exige.
4. **Cédulas comunes**: los clientes de TicketPremium deben existir también en BancoDB para poder pagar a crédito.
   Hoy no coinciden (1712345683 contra 1712345681, etc.); se agregan las mismas cédulas en los dos lados.
5. **Datos con errores de codificación**: "Canadáá", "Haitíí", "Panamáá". Se corrigen.
6. **Coordenadas**: `Estadios` recibe `Latitud`/`Longitud` para el mapa geográfico.
7. **Pago QR**: tabla `PagosQr` en BancoDB (código, cuenta, monto, estado, referencia de factura, fecha).
8. **Factura**: `Facturas` recibe `CreditoCodigo` (nullable), `Plazo` y `Moneda`/`TasaCambio` para mostrar la conversión.
9. **Contraseñas**: los usuarios vienen con hash BCrypt de claves que no conozco. Hay que pedírtelas o
   regenerarlas con claves conocidas (por ejemplo `Admin123*` / `Cliente123*`).

## 5. Servicios por sistema

### WS_FIFA_JAVA_REST (puntos 3, 4 y 5 de la Federación)
| Método | Ruta | Regla |
|---|---|---|
| GET | `/partidos` | `FechaHora >= fecha de referencia`, ordenados por fecha |
| GET | `/partidos/{cod}/localidades` | solo las que tienen disponibilidad > 0, con precio |
| POST | `/localidades/{cod}/decrementos` | `{asientos, cantidad?}`: marca los asientos VENDIDO y resta su número, con `FOR UPDATE`; 409 si ya se vendieron |
| GET | `/partidos/{cod}/asientos` | estado de cada asiento (para el mapa) |

La **disponibilidad** se calcula como asientos `LIBRE` de la localidad, así no se guarda dos veces.
Seguridad: `X-Api-Key`, como el Core.

### WS_BANCO_JAVA_REST (módulo de crédito del enunciado)
| Método | Ruta | Regla |
|---|---|---|
| GET | `/clientes/sujeto-credito?cedula=` | es cliente, tiene depósito en el último mes, no es hombre menor de 25, no tiene crédito activo |
| GET | `/clientes/{id}/monto-maximo` | `((prom. depósitos 3m - prom. retiros 3m) * 30%) * 6` |
| POST | `/clientes/{id}/creditos` | aprueba si monto <= máximo y plazo entre 3 y 18; guarda el crédito y la amortización |
| GET | `/creditos/simulacion?monto=&cuotas=` | tabla sin guardar (al 16.5 % anual, cuota fija) |
| GET | `/creditos/{cod}/cuotas` | tabla guardada |
| POST | `/pagos-qr` · GET `/pagos-qr/{cod}` · POST `/pagos-qr/{cod}/confirmacion` | pago QR: debita la cuenta y registra un movimiento RETIRO |

Comprobación: el ejemplo del caso (450, 6 cuotas, cuota 78.65 y saldo final 0.00) queda como prueba con `main()`
.

### WS_TICKETPREMIUM_JAVA_REST
- **Sesión**: `POST /sesiones` (cédula o correo + clave BCrypt) → token Bearer y rol; `DELETE /sesiones/actual`.
- **CRUD MVC**: `/paises`, `/estadios`, `/localidades`, `/partidos` (consultar es público; crear, modificar y eliminar
  solo ADMIN) y `/clientes` (todo ADMIN). Un DAO y un recurso genéricos; 409 si el código existe o el registro está en uso.
- **Catálogo** (lo consulta a FIFA): `/partidos/disponibles` (con el estadio), `/partidos/{cod}/localidades`.
- **Reserva (carrito)**: `GET/POST /reservas`, `DELETE /reservas/{asiento}`; vencen a los 10 minutos.
- **Factura**: `POST /facturas/cotizacion` (pantalla de pago) y `POST /facturas` con asientos de varios partidos y
  localidades, cada uno con su ocupante. Precio de la Federación.
  - **EFECTIVO**: 12 % de descuento. **CREDITO**: el Core aprueba (sujeto + monto máximo) y guarda la amortización.
    **QR**: el Core crea el cobro, la factura queda PENDIENTE y se paga con `POST /facturas/{num}/pago-qr {cuenta}`;
    si el QR o la reserva vencen, queda ANULADA.
  - **IVA 15 %** sobre (subtotal - descuento). Al emitir: decremento en FIFA, asientos `VENDIDO`, detalle por asiento.
- `GET /facturas`, `/facturas/{num}` (mis compras para CLIENTE, todas para ADMIN), `/facturas/{num}/amortizacion`.
- `GET /banca/evaluacion-credito` y `/banca/cuentas`: lo que el cliente ve de su banco sin llamarlo directamente.
- **Reporte** (ADMIN): `GET /reportes/ventas-partido/{cod}` → localidad, vendidos y total recaudado.
- **Mashups**:
  - `GET /partidos/{cod}/mapa-estadio`: cada asiento LIBRE, RESERVADO o VENDIDO; al ADMIN además la factura, el
    cliente y el ocupante (punto obligatorio del caso); al cliente, cuáles son suyos.
  - `GET /estadios`: estadios con coordenadas; los clientes los dibujan sobre OpenStreetMap.
  - `GET /conversiones?monto=&a=MXN|CAD|EUR`: tasa de Frankfurter con caché de 30 min, como en el Taller 2.3.
  - `GET /facturas/{num}/qr`: PNG con ZXing (QR de pago si está pendiente, QR del boleto si se emitió).

Para el **ocupante** del asiento ("quién está sentado"), `DetallesFactura` recibe `NombreOcupante`, que se pide
por asiento en el carrito (por defecto, el comprador).

## 6. Clientes (los 4 usan el mismo contrato)

| Cliente | Tecnología | Pantallas |
|---|---|---|
| Consola | Java consola | login, partidos, localidades, carrito, factura, reporte, conversión, QR en ASCII |
| Escritorio Swing | Swing + JXMapViewer2 (mapa, como TG.2.3) | las anteriores, CRUD, mapa del estadio en cuadrícula y mapa de estadios |
| Web JSP | JSP + Servlets, estilo de las capturas del caso | inicio, partidos, selección de asientos, carrito, pago, mis compras, admin y reporte |
| Android | Android: Java + Kotlin Compose | login, partidos, asientos, carrito, pago (QR visible) y mis compras |

La web toma como guía las figuras 65 a 71 del enunciado (tema azul oscuro y dorado, mapa del estadio con zonas
alrededor de la cancha).

## 7. Fases de ejecución (cada una termina verificada)

| # | Fase | Verificación |
|---|---|---|
| 1 | BDD: scripts adaptados y cargados en RDS (3 bases) | `03_consultas.sql`: conteos, 104 partidos, asientos por partido, un cliente de prueba por cada regla |
| 2 | WS_BANCO (crédito + pago QR) | `main()` de amortización (450/6 → 78.65), sujeto de crédito, monto máximo, curl |
| 3 | WS_FIFA | curl de los 4 servicios y decremento concurrente sin quedar negativo |
| 4 | WS_TICKETPREMIUM (CRUD, factura, reporte, mashups) | `main()` del cálculo de factura (descuento e IVA) y compra de punta a punta con las 3 formas de pago |
| 5 | CLIWEB | recorrido en el navegador: compra, mapa del estadio, reporte |
| 6 | CLICON y CLIESC | compilan y hacen una compra completa |
| 7 | CLIMOV | `gradlew assembleDebug` y compra en el emulador |
| 8 | README por carpeta y commit en la rama | (no se hace push sin tu permiso) |

## 8. Puntos del enunciado que hay que defender

- **30 % o 35 %**: el texto dice 35 % y la fórmula dice 30 %. Se usa **30 %**, la fórmula, igual que en el Parcial 1.
- "Valor del **teléfono**" es un resto del examen anterior: se lee como "valor de la compra".
- El caso pide **SOAP** para la integración; aquí es REST por indicación del examen.
- El **IVA** no tiene tasa en el enunciado: 15 % (Ecuador 2026), en configuración.

## 9. Estado

- Fase 1 (BDD) hecha: las 3 bases en RDS, verificadas con `03_consultas.sql`. Usuarios `tp_*_app` (en la RDS hay
  usuarios y bases de otro proyecto con nombres parecidos: no tocarlos).
- Fase 2 (WS_BANCO_JAVA_REST) hecha y desplegada en Payara: reglas, monto máximo, crédito con bloqueo, simulación y
  pago QR con idempotencia probados con curl contra RDS; prueba `main()` de amortización OK.
- Fase 3 (WS_FIFA_JAVA_REST) hecha y desplegada: 4 servicios con X-Api-Key, fecha de referencia 2026-06-01
  (`microprofile-config.properties`), decremento por asientos (la disponibilidad siempre = asientos LIBRE), venta
  simultánea del mismo asiento: una 200 y otra 409. Ventas de prueba revertidas; prueba `main()` de validación OK.
- Fase 4 (WS_TICKETPREMIUM_JAVA_REST) hecha y desplegada: probados con curl el CRUD (permisos, duplicado, en uso,
  referencia inexistente), compra en efectivo (2 partidos, 3 localidades), crédito aprobado con amortización, crédito
  rechazado (CRE-002), QR pagado, QR vencido (ANULADA), mapa del estadio, reporte y conversión; `main()` de la
  factura OK. Datos de prueba revertidos; en bancodb quedan (sin DELETE) el crédito 2 CANCELADO, 2 cobros QR y 2
  movimientos PAGO_QR/COBRO_QR, que no afectan las reglas. Recargar banco/02 los quita.
- Fase 5 (CLIWEB) hecha y desplegada (`/WS_TICKETPREMIUM_JAVA_REST_CLIWEB`): servlets + JSP, modelo con records y Gson,
  CSRF, mapa del estadio por zonas, carrito con ocupante, cotización (crédito con evaluación del banco y conversión),
  factura con QR y amortización, CRUD genérico y reporte. `PruebaClienteRest` (reserva, cotización, liberación) OK;
  recorrido con curl y en el navegador sin facturar (no deja datos). El modelo y `ClienteRESTTicketPremium` se copian
  tal cual a consola y escritorio.
- Fases 6 y 7 hechas: CLICON (menú de consola, mapa del estadio en texto, QR en ASCII), CLIESC (Swing con pestañas,
  mapa del estadio con botones por asiento, CRUD genérico, reporte y mapa de estadios con JXMapViewer2) y CLIMOV
  (Java en servicio/controlador con HttpURLConnection, Kotlin Compose en la vista, permiso de red local en Android 17).
  Consola y escritorio copian modelo y `ClienteRESTTicketPremium` del web; el móvil usa los mismos records con Gson.
  Pruebas mínimas: consola guiada (login, mapa, conversión), captura del mapa Swing, APK en el emulador (login,
  partidos y mapa). Compilar el móvil con el JBR de Android Studio.
- Fase 8: README general en la raíz (sin README por carpeta, por indicación) y MER solo como imágenes en
  `02. MER` (generadas desde el DDL, sin PowerDesigner). Falta el commit.
