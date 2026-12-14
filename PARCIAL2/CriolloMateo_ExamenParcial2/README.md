# TicketPremium FIFA 2026 (Java RESTful)

Examen Parcial 2 · Mateo Criollo · GR03

Venta de boletos del Mundial 2026 con tres sistemas separados, cada uno con su base en AWS RDS (MySQL), y cuatro
clientes. Los clientes solo hablan con TicketPremium; TicketPremium consulta a la Federación y al banco.

```
Consola · Escritorio · Web · Android ──Bearer──► WS_TICKETPREMIUM_JAVA_REST (ticketpremiumdb)
                                                   ├──X-Api-Key──► WS_FIFA_JAVA_REST  (fifadb)
                                                   └──X-Api-Key──► WS_BANCO_JAVA_REST (bancodb)
```

## Carpetas

| Carpeta | Contenido |
|---|---|
| `02. MER` | Modelo entidad-relación de las tres bases (imágenes) |
| `03. BDD` | Scripts de cada base (`banco`, `fifa`, `ticketpremium`) y los originales del enunciado |
| `04. SERVIDOR` | Los tres servicios REST (WAR para Payara) |
| `04. CLICON` · `04. CLIESC` · `04. CLIWEB` · `04. CLIMOV` | Clientes de consola, escritorio (Swing), web (JSP) y Android |

## Puesta en marcha

Se necesitan JDK 21 o superior, Maven, Payara 7, Android Studio (solo para el móvil) y acceso a la RDS del grupo.

1. **Túnel a la base**: `.\aws-bdd.ps1 tunel mysql` (ver `PARCIAL2/BDD_NUBE_AWS/GUIA.md`). Queda en `127.0.0.1:3307`.
2. **Bases** (solo la primera vez): en cada carpeta de `03. BDD` ejecutar `01_crea_bd.sql`, `02_carga_datos.sql` y
   `00_usuario.sql` con el usuario admin. Detalle en `03. BDD/README.txt`.
3. **Configuración de los servidores**: en cada servidor copiar `src/main/resources/db.properties.example` como
   `db.properties` y poner las claves de la base y de la API (`api.clave` del banco y de FIFA debe ser igual a
   `banco.claveApi` y `fifa.claveApi` de TicketPremium). Ese archivo no se sube al repositorio.
4. **Desplegar en Payara**, en este orden: `WS_BANCO_JAVA_REST`, `WS_FIFA_JAVA_REST`, `WS_TICKETPREMIUM_JAVA_REST`
   (`mvn package` y `asadmin deploy target/<nombre>.war`).
5. **Clientes** (todos leen la URL `http://localhost:8080/WS_TICKETPREMIUM_JAVA_REST/api/v1`):
   - **Web**: `mvn package` y desplegar el WAR; se abre en `http://localhost:8080/WS_TICKETPREMIUM_JAVA_REST_CLIWEB`.
   - **Consola** y **escritorio**: `mvn package exec:java`, o ejecutarlos desde NetBeans. La URL está en
     `src/main/resources/servidor.properties`.
   - **Android**: abrir `04. CLIMOV` en Android Studio y ejecutar. La URL está en `gradle.properties`
     (`10.0.2.2` es el PC visto desde el emulador). Desde consola se compila con el JDK de Android Studio.

## Usuarios

| Rol | Usuario | Clave |
|---|---|---|
| ADMIN | `monster@ticketpremium.com` (1712345675) | `Admin123*` |
| CLIENTE | cualquier otra cédula o correo, por ejemplo `ana@email.com` | `Cliente123*` |

Para pagar a crédito conviene usar a Maria Garcia (1718765439) o Juan Perez (1712345678), que son sujetos de
crédito con monto máximo alto. La lista completa está en `03. BDD/README.txt`.

## Qué hace

- **Cliente**: ver partidos, elegir asientos en el mapa del estadio (reserva de 10 minutos), indicar quién se
  sienta en cada asiento y pagar en efectivo (12 % de descuento), a crédito del banco (3 a 18 meses, con tabla de
  amortización) o con código QR. La factura lleva IVA del 15 %.
- **ADMIN**: además, CRUD de países, estadios, localidades, partidos y clientes, el reporte de ventas por partido y,
  en el mapa del estadio, la factura, el cliente y el ocupante de cada asiento vendido.
- **Mashups**: mapa de estadios (OpenStreetMap), conversión del total a MXN, CAD o EUR (Frankfurter) y código QR.

## Modelo entidad-relación

![MER TicketPremiumDB](02.%20MER/MER_TicketPremiumDB.png)
![MER FifaDB](02.%20MER/MER_FifaDB.png)
![MER BancoDB](02.%20MER/MER_BancoDB.png)
