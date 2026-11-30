# Plan de entrega: Parte 1 del Taller 2.3 (Mashup EurekaBank)

## 1. Qué es la Parte 1

El PDF del taller tiene tres bloques:

| Parte | Contenido (PDF) | Quién | Estado |
|-------|-----------------|-------|--------|
| **1** | **Mashup EurekaBank: núcleo bancario + conversión con Frankfurter** (págs. 7–87, rúbrica de 100 puntos) | **A + B** | **Integrada en `taller2_3-conversion-agencias`** |
| 2 | Ampliación: pagos con código QR | C | En `taller2_3-pagos-qr`, sin integrar |
| 3 | Localizador de agencias con mapa y rutas | B | Hecho e integrado junto con la Parte 1 |

La Parte 1 cubre **RF01–RF10**, las pruebas **CP01–CP08**, **API01–API06**, **INT01–INT04**, la prueba integral y las **10 preguntas**. Las agencias ya van en la misma rama: no estorban y adelantan la Parte 3.

## 2. Estado al 30/11/2026

Rama integrada: `taller2_3-conversion-agencias` = esqueleto + A (`taller2_3-nucleo`) + B, todavía sin subir al remoto. Verificado con MySQL local:

- `mvn clean package` sin errores.
- Despliegue en Payara 7 con `--precompilejsp=true` sin errores.
- `/estado`: Conexión OK y Esquema OK, con 8 entidades.
- Pruebas, todas con `PRUEBA APROBADA`:

  | Prueba | Comprobaciones |
  |--------|----------------|
  | `PruebaConexion` | — |
  | `PruebaNucleoBancario` | 25 |
  | `PruebaConcurrenciaNucleo` | 5 |
  | `PruebaWebNucleo` | 18 |
  | `PruebaConversion` | todas |
  | `PruebaAgencias` | todas |

### Rúbrica de la Parte 1 (PDF, pág. 87)

| Criterio | Puntos | Dónde está | Estado |
|----------|-------:|------------|--------|
| Diseño de la base de datos MySQL | 10 | `docs/mer.md`, scripts de TG.2.1 + `bdd/mysql/10–12` | ✅ |
| Configuración de Maven y NetBeans | 5 | `EurekaBankMashup/pom.xml`, `README.md` | ✅ |
| Implementación de POO | 10 | `model/`, `service/`, `integration/` (interfaz `ExchangeRateProvider`); pregunta 9 | ✅ |
| Implementación de Hibernate y JPA | 15 | `config/JpaUtil` (Hibernate 7 + HikariCP, `validate`), entidades | ✅ |
| Aplicación del patrón MVC | 15 | `controller/` → `service/` → `repository/`, vistas JSP; `docs/arquitectura.md` | ✅ |
| Implementación de reglas de negocio | 10 | `TransaccionService` y `Validacion` (A), `ConversionService` (B) | ✅ |
| Integración de API REST | 15 | `FrankfurterClient`/`FrankfurterProvider`, `/conversion` | ✅ |
| Diseño de la interfaz web | 5 | Diseño "Azul", responsive | ✅ |
| Pruebas funcionales y de integración | 10 | Clases `pruebas/*` | ✅ código / ⏳ **evidencias en RDS** |
| Documentación técnica y sustentación | 5 | `docs/*.md` | ⏳ **revisar preguntas del grupo y ensayar** |

## 3. Lo que falta, en orden

### Paso 1. Integrar en `main` (responsable: A y B)

1. B sube la rama integrada: `git push origin taller2_3-conversion-agencias`.
2. A abre el PR `taller2_3-nucleo` → `main`, B lo revisa y se fusiona.
3. B abre el PR `taller2_3-conversion-agencias` → `main`. Como ya contiene a A, el PR solo muestra lo de B. A lo revisa y se fusiona.
4. C actualiza `taller2_3-pagos-qr` desde `main` cuando quiera integrar la Parte 2. No bloquea esta entrega.

Cada PR lleva qué se hizo, cómo probarlo y qué casos cubre (sección 9 de la guía).

### Paso 2. Preparar la base en AWS RDS (responsable: quien tenga el túnel; avisar al grupo antes)

1. `.\aws-bdd.ps1 encender mysql`, y en otra ventana `.\aws-bdd.ps1 tunel mysql` (expone RDS en `127.0.0.1:3307`).
2. Revisar qué hay: `SHOW TABLES;` en `eurekabank`.
3. Correr **solo** `10_usuarios_cliente.sql`, `11_pagos_qr.sql` y `12_agencias.sql`. Los tres son idempotentes.
   - ⚠️ **No volver a correr `01_crea_bd.sql` en RDS**: borra `eurekabank`, que también usan TG.2.1 y TG.2.3.
   - El 11 es de C, pero hace falta cuando se integre la Parte 2 y no estorba.
4. Comprobar el cuadre con la consulta 5 de `04_consultas.sql`: `ok_saldo=1` y `ok_contador=1` en todas las cuentas.

### Paso 3. Evidencias contra RDS (responsable: A para el núcleo, B para la conversión)

Preparación:

- en `db.properties`, activar la opción 2 (`127.0.0.1:3307`) y poner `app.modoDesarrollo=false`;
- recompilar y desplegar;
- entrar con el login real (`alan` / `Eureka123`).

Las pruebas dejan movimientos (no hay DELETE): **correr cada una una sola vez** en RDS.

| Evidencia | Cómo | Quién |
|-----------|------|-------|
| `/estado` con la URL de RDS (`:3307`), Conexión OK y Esquema OK | Captura | B |
| Despliegue en Payara (`Command deploy executed successfully`) | Captura de la consola | A |
| CP01–CP08 | `PruebaNucleoBancario` + capturas de login, depósito, retiro y rechazos | A |
| Concurrencia | `PruebaConcurrenciaNucleo` | A |
| API01–API06 | `PruebaConversion` (salida de la consola) + capturas de `/conversion` (USD→EUR, EUR→USD, `XYZ`, USD→USD) | B |
| INT01–INT04 | Captura de "Mis saldos en EUR" con la tasa y su fecha. INT03: desconectar la red, convertir un par nuevo y capturar el aviso con los saldos visibles | B |
| Prueba integral (PDF, pág. 82) | Cliente con cuenta en USD → equivalente en EUR, con tasa y fecha. Con los datos de prueba: cuenta 00100002 (cliente 00005) | B |
| Cuadre después de todo | Consulta 5 de `04_consultas.sql` | A |
| Base en AWS | Consola RDS con `grupo03-mysql` disponible + `.\aws-bdd.ps1 estado` | Quien tenga el túnel |

Guardar las capturas en `PARCIAL2/Taller2_3/docs/evidencias/`, con el código del caso en el nombre (`CP02_deposito.png`, `API04_moneda_invalida.png`, …). Enlazarlas en las tablas de pruebas de `docs/`.

Al terminar: `.\aws-bdd.ps1 apagar mysql` y volver `db.properties` a la opción local.

### Paso 4. Cerrar la documentación (responsable: el grupo)

1. Revisar juntos las preguntas **2, 7, 9 y 10** en `docs/preguntas.md`. Son la primera versión de A.
2. Revisar `docs/arquitectura.md`, `docs/mer.md`, `docs/requisitos.md` y `docs/manual.md` con la rama ya en `main`.
3. En `docs/PERSONA_B_CONVERSION_AGENCIAS.md` y en el resto de las tablas de pruebas, pasar las ⏳ a ✅ con el enlace a cada evidencia.
4. Anotar en el README las dos cosas del entorno que ya costaron tiempo:
   - Payara 7 no arranca con JDK 27: hay que usar `AS_JAVA` con JDK 21–25.
   - Las pruebas no corren con `mvn exec:java`: se usa *Run File* o `java -cp` (el comando está en el documento de B).

### Paso 5. Sustentación (responsable: el grupo)

Demostración de unos 10 minutos, con la base en RDS:

1. `/estado` conectado a RDS (Hibernate `validate`).
2. Login real → dashboard con saldos y últimos movimientos.
3. Depósito y retiro con confirmación y comprobante. Rechazo por saldo insuficiente (MOV-002).
4. `/conversion`: 100 USD → PEN y "Mis saldos en EUR". Explicar la caché y qué pasa si Frankfurter cae (pregunta 6).
5. (Adelanto de la Parte 3) `/agencias`: ubicación, agencia, ruta más rápida contra más corta.
6. Mostrar el código de una capa por persona: `TransaccionService` (A) y `ConversionService` con `ExchangeRateProvider` (B).

Cada integrante debe poder responder cualquiera de las 10 preguntas.

## 4. Lista final antes de entregar

- [ ] PR de A y PR de B fusionados en `main`; `main` compila y despliega con `--precompilejsp=true`.
- [ ] Scripts 10–12 corridos en RDS; cuadre OK antes y después de las pruebas.
- [ ] Evidencias de CP, API, INT, prueba integral y `/estado` en `docs/evidencias/`, enlazadas desde la documentación.
- [ ] `app.modoDesarrollo=false` en las evidencias.
- [ ] `db.properties`, claves y `target/` fuera del repo (`git status` limpio).
- [ ] Preguntas 1–10 revisadas por el grupo.
- [ ] Base RDS apagada al terminar.
