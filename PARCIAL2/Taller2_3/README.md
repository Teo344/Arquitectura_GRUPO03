# Taller 2.3: Mashup web EurekaBank (Java + MySQL en la nube)

Esta carpeta tiene una aplicación web, una sola, que junta en la misma pantalla:

- la base EurekaBank (MySQL en AWS RDS);
- la API REST de tipos de cambio Frankfurter;
- los mapas de OpenStreetMap, dibujados con Leaflet;
- las rutas de OSRM;
- pagos con código QR (ZXing para generarlos y html5-qrcode para leerlos).

Está hecha con Jakarta EE 11 (Servlets y JSP), Hibernate 7 como proveedor JPA, Payara 7 y JDK 21.

| Carpeta | Contenido |
|---------|-----------|
| `EurekaBankMashup/` | Proyecto Maven (WAR) de la aplicación |
| `bdd/mysql/` | Scripts **nuevos** (10, 11 y 12). Se corren después de los de TG.2.1 |
| `docs/GUIA_PERSONAS_B_Y_C.md` | Contexto completo y tareas de las Personas B y C, para ellas y para sus agentes de IA |
| `docs/arquitectura.md`, `mer.md`, `requisitos.md`, `manual.md`, `preguntas.md` | Documentación del taller. A escribió la base; B y C completan sus secciones |

## Estado

El esqueleto ya está **funcionando y probado** en Payara 7 con MySQL. Tiene:

- el `pom.xml` con todas las dependencias del taller;
- `JpaUtil`, que detecta solo las entidades;
- las entidades de las tablas existentes;
- los filtros de sesión, rol y CSRF;
- `/dev/login`, `/dashboard` y `/estado`;
- el diseño "Azul" de los clientes web de EurekaBank.

Cada persona completa su módulo en su propia rama:

| Persona | Módulo | Rutas |
|---------|--------|-------|
| A | Núcleo bancario: login con BCrypt, dashboard, cuentas, movimientos, depósito y retiro | `/login`, `/dashboard`, `/cuentas`, `/movimientos`, `/deposito`, `/retiro` |
| B | Conversión de monedas y agencias con mapa y rutas | `/conversion`, `/agencias`, `/api/agencias` |
| C | Pagos QR | `/qr/imagen`, `/admin/qr`, `/pago-qr`, `/pago/qr`, `/pago/confirmar`, `/pagos/comprobante`, `/pagos/historial` |
| A (integración) | Menú lateral en todas las páginas con sesión; cobros QR recibidos por los comercios | `/comercio/cobros` (dueño del comercio), `/admin/cobros` (ADMIN) |

## Base de datos

Los scripts de TG.2.1 (`01` a `04`) **no se modifican**. El taller solo agrega tablas nuevas y unos pocos datos. Todo es idempotente: no hay `DROP` ni `DELETE`.

| Orden | Script | Qué hace |
|-------|--------|----------|
| 1 | `PARCIAL2/TG.2.1…/03. BDD/01. SCRIPTS/01_crea_bd.sql` | Crea la base `eurekabank`. ⚠️ **La borra si existe**: en RDS, avisar al grupo antes |
| 2 | `…/02_carga_datos.sql` | Carga los datos de ejemplo de EurekaBank |
| 3 | `…/03_usuario_app.sql` | Crea el usuario `eureka` (SELECT, INSERT, UPDATE) |
| 4 | `bdd/mysql/10_usuarios_cliente.sql` | Tabla `usuario_cliente` (login con BCrypt), los usuarios de prueba y el cliente JUAN PEREZ de los ejemplos del PDF. **Clave de todos los usuarios: `MONSTER9`** (ver `docs/manual.md`, sección 5) |
| 5 | `bdd/mysql/11_pagos_qr.sql` | Tablas `establecimientos`, `codigos_qr` y `pagos`; tipos de movimiento 011 y 012; tres comercios con cuenta en USD (uno inactivo y otro con cobros de prueba), seis QR de prueba y los usuarios de los comercios |
| 6 | `bdd/mysql/12_agencias.sql` | Tabla `agencias`: 6 activas en Quito, 1 inactiva y 2 con coordenadas inválidas (MAP12) |

Si alguien vuelve a correr el script `01`, hay que correr otra vez el `02`, el `03` y del `10` al `12`.

Para comprobar el cuadre (saldo igual a la suma de los movimientos), usar la consulta 5 de `04_consultas.sql`.

## Conexión (local o AWS)

La conexión se configura en un solo lugar: `EurekaBankMashup/src/main/resources/db.properties`.

1. Copiar `db.properties.example` como `db.properties`, en la misma carpeta. Ese archivo no se sube al repo.
2. Elegir la opción que corresponda:
   - **MySQL local** (`127.0.0.1:3306`): para desarrollar.
   - **AWS RDS** por el túnel SSM (`127.0.0.1:3307`): para integrar y sacar las evidencias. Primero ejecutar `PARCIAL2/BDD_NUBE_AWS/aws-bdd.ps1 tunel mysql` (ver `PARCIAL2/BDD_NUBE_AWS/GUIA.md`).

La aplicación **no tiene `persistence.xml`**: Payara lo procesaría con EclipseLink y el despliegue fallaría. La unidad de persistencia se arma en `ec.edu.monster.config.JpaUtil`.

## Compilar, desplegar y probar

```powershell
cd PARCIAL2\Taller2_3\EurekaBankMashup
mvn clean package
asadmin deploy --force=true --precompilejsp=true target\EurekaBankMashup.war
```

| URL | Para qué |
|-----|----------|
| <http://localhost:8080/EurekaBankMashup/estado> | Muestra a qué base está conectada la aplicación, si Hibernate validó el esquema y qué entidades encontró |
| <http://localhost:8080/EurekaBankMashup/dev/login> | **Solo para desarrollar**: entra como el cliente 00005, sin clave. Se puede elegir otro cliente con `?cliente=00001` y entrar como administrador con `&rol=ADMIN` |
| <http://localhost:8080/EurekaBankMashup/> | Abre el login o el dashboard |

`/dev/login` solo existe si `app.modoDesarrollo=true` en `db.properties`. Para la entrega hay que ponerlo en `false`.

Hay una prueba de conexión que no necesita Payara: `ec.edu.monster.pruebas.PruebaConexion`. Se ejecuta con *Run File* en el IDE.
