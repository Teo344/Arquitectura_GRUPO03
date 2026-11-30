# Requisitos funcionales: EurekaBank Mashup (Taller 2.3)

Este documento cubre los requisitos **RF01 a RF10**, que son del taller base, y los **RF11 a RF21**, que pertenecen a la ampliación de pagos QR.

| Requisitos | Responsable |
|------------|-------------|
| RF01–RF07 y RF10 | Persona A |
| RF08–RF09 | Persona B |
| RF11–RF21 | Persona C |

Los códigos de error son los del ERS de EurekaBank y se muestran al usuario junto al mensaje:

| Código | Significado |
|--------|-------------|
| AUTH-001 | Usuario o contraseña incorrectos |
| AUTH-002 | Usuario inactivo |
| AUTH-004 | Bloqueo por intentos fallidos |
| DATA-001 | Dato con formato inválido |
| CTA-001 | La cuenta no existe o no es del cliente |
| CTA-002 | La cuenta no está activa |
| MOV-001 | Importe inválido |
| MOV-002 | Saldo insuficiente |
| SYS-001 | Error del sistema |

## Núcleo bancario (Persona A)

| Código | Requisito | Criterios de aceptación | Implementación | Prueba |
|--------|-----------|-------------------------|----------------|--------|
| RF01 | **Autenticación.** El cliente ingresa con usuario y contraseña | <ul><li>Si los datos son correctos, entra al dashboard.</li><li>Si la contraseña es incorrecta o el usuario no existe, muestra el mismo mensaje (AUTH-001) y conserva el usuario escrito.</li><li>Un usuario inactivo recibe AUTH-002.</li><li>5 fallos seguidos bloquean al usuario 5 minutos (AUTH-004).</li><li>Las contraseñas están en BCrypt.</li><li>Al entrar cambia el id de sesión.</li><li>Salir invalida la sesión.</li></ul> | `LoginServlet`, `AutenticacionService`, `SalirServlet` (`/salir` y `/logout`) | `PruebaNucleoBancario` (autenticación), `PruebaWebNucleo` |
| RF02 | **Datos del cliente.** Consultar los datos del cliente autenticado | El dashboard muestra código, nombre completo, documento, ciudad, dirección, teléfono y correo del cliente de la sesión, y de nadie más | `DashboardServlet`, `CuentaService.datosCliente` | `PruebaWebNucleo` |
| RF03 | **Cuentas.** Consultar las cuentas del cliente | <ul><li>Lista todas sus cuentas (también las canceladas) con moneda y estado.</li><li>La ficha muestra sucursal, fecha de creación y cantidad de movimientos.</li><li>Una cuenta ajena o inexistente da CTA-001.</li></ul> | `CuentasServlet` (`/cuentas`), `CuentaService` | `PruebaWebNucleo` |
| RF04 | **Saldos.** Mostrar el saldo de cada cuenta | <ul><li>El saldo aparece con 2 decimales y separador de miles, junto al código ISO (PEN o USD).</li><li>El dashboard muestra el total por moneda de las cuentas activas.</li></ul> | `dashboard.jsp`, `cuentas.jsp`, `CuentaService.totalesPorMoneda` | CP01 |
| RF05 | **Movimientos.** Consultar depósitos, retiros, transferencias y pagos de una cuenta | <ul><li>Lista del más reciente al más antiguo, con tipo, número, fecha, referencia e importe con signo.</li><li>Ingreso y salida se distinguen por ícono, signo y color.</li><li>Antes de consultar se verifica que la cuenta sea propia; si no, CTA-001.</li></ul> | `MovimientosServlet` (`/movimientos`), `MovimientoRepository` | `PruebaNucleoBancario`, `PruebaWebNucleo` |
| RF06 | **Depósitos.** Registrar un depósito en una cuenta propia | <ul><li>El importe es mayor que 0 y tiene como máximo 2 decimales (MOV-001).</li><li>La cuenta es propia (CTA-001) y está activa (CTA-002).</li><li>Se confirma antes de registrar y luego se muestra un comprobante con el nuevo saldo.</li><li>Movimiento 003, empleado 9999, contador +1.</li><li>F5 o un doble envío no lo repiten.</li></ul> | `TransaccionServlet` (`/deposito`), `TransaccionService` | CP02, CP05, CP07, CP08 |
| RF07 | **Retiros.** Registrar un retiro validando el saldo | <ul><li>Las mismas reglas que RF06.</li><li>Si el saldo no alcanza, MOV-002 y nada cambia.</li><li>Movimiento 004.</li><li>Dos retiros simultáneos no dejan el saldo inconsistente (bloqueo pesimista).</li></ul> | `TransaccionServlet` (`/retiro`), `TransaccionService` | CP03, CP04, CP06, `PruebaConcurrenciaNucleo` |
| RF08 | **Conversión monetaria.** Consultar tasas con la API REST externa | <ul><li>Con un importe y dos códigos ISO 4217 se muestran el importe convertido, la tasa, la fecha de referencia y el proveedor.</li><li>Importe convertido = importe × tasa, con 2 decimales y redondeo HALF_UP; tasa con 4 decimales.</li><li>Monedas iguales: mismo importe, sin llamar a la API.</li><li>Moneda desconocida (XYZ), código mal escrito o importe negativo o no numérico: mensaje claro, sin traza.</li><li>API sin respuesta (10 s al conectar, 15 s por petición): "El servicio externo de tasas de cambio no está disponible".</li><li>Caché de 30 min por par; si la API falla, se usa la tasa anterior con una advertencia que indica su fecha.</li><li>Es informativa: no modifica saldos.</li></ul> | `ConversionServlet` (`/conversion`), `ConversionService`, `ExchangeRateProvider` → `FrankfurterProvider` → `FrankfurterClient` | API01–06 |
| RF09 | **Conversión de saldos.** Equivalente de un saldo en otra moneda | <ul><li>"Mis saldos" lista las cuentas del cliente con el saldo de MySQL y su equivalente en la moneda elegida.</li><li>Cada fila muestra la tasa y su fecha.</li><li>Si la API no responde, los saldos se muestran igual, sin convertir, con un aviso.</li><li>`ConversionService.convertir(BigDecimal, String, String)` queda disponible para el dashboard.</li></ul> | `ConversionService.convertirSaldos`, `conversion.jsp` | INT01–04 |
| RF10 | **Historial.** Mostrar los movimientos realizados por el cliente | <ul><li>El dashboard muestra los 5 últimos movimientos de todas sus cuentas, con la cuenta de cada uno.</li><li>"Ver todos" abre `/movimientos`.</li></ul> | `DashboardServlet`, `MovimientoRepository.ultimosDelCliente` | `PruebaWebNucleo` |

## Pagos QR (Persona C)

RF11 a RF21: *los completa la Persona C*, con el mismo formato.

## Casos de prueba del núcleo (tabla 13 del taller)

Las pruebas usan la cuenta 00100002 (USD) del cliente 00005. Como el saldo inicial no es el USD 2 500 del enunciado, cada caso compara contra el saldo leído al empezar.

| Caso | Operación | Valor | Resultado esperado | Resultado obtenido |
|------|-----------|-------|--------------------|--------------------|
| CP01 | Consultar saldo | — | Saldo actual | ✅ |
| CP02 | Depositar | 500 | Saldo + 500 | ✅ |
| CP03 | Retirar | 300 | Saldo + 200 respecto al inicial | ✅ |
| CP04 | Retirar más del saldo | saldo + 5 000 | Rechazada (MOV-002) | ✅ |
| CP05 | Depositar valor negativo | −100 | Rechazada (MOV-001) | ✅ |
| CP06 | Retirar valor cero | 0 | Rechazada (MOV-001) | ✅ |
| CP07 | Operar cuenta inexistente | 99999999 | Rechazada (CTA-001) | ✅ |
| CP08 | Operar cuenta inactiva | 00300001 (CANCELADO) | Rechazada (CTA-002) | ✅ |
