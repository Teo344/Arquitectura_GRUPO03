# Laboratorio 8.8.3: Implementar API REST con un controlador SDN

Se consume la API REST del controlador PT-Controller0 de Packet Tracer desde fuera del
simulador: primero con Postman y luego con scripts de Python. Al final se ejecuta lo mismo
desde la pestaña Programming de un equipo dentro de Packet Tracer.

Flujo de la API: `POST /api/v1/ticket` (usuario y contraseña) → devuelve un **serviceTicket** →
cada consulta lo envía en el encabezado **`X-Auth-Token`**.

| Carpeta | Contenido |
|---------|-----------|
| `01. DOCUMENTACION/` | Informe y `capturas/` |
| `02. PACKET TRACER/LAB_8.8.3_SDN_REST_GR03.pka` | Actividad original (ya trae el controlador) |
| `03. SCRIPTS PYTHON/` | `01_get-ticket.py`, `02_get-network-device.py`, `03_get-host.py`, `comun.py` |
| `03. SCRIPTS PYTHON/packet_tracer/` | Versiones para pegar en Admin > Programming (Parte 6) |
| `04. POSTMAN/` | Colección para importar en Postman |

## Requisitos

- Packet Tracer 8.2 con **solo esta actividad abierta**: si el `.pka` del 8.8.2 sigue abierto,
  ciérrelo, porque los dos controladores no pueden usar el puerto 58000 a la vez.
- Postman (aplicación de escritorio).
- Python con `requests` (`pip install -r requirements.txt` en `03. SCRIPTS PYTHON`).

## Desarrollo y capturas

Guarde las capturas en `01. DOCUMENTACION/capturas/`.

### Parte 1: Entorno
El manual usa la VM DEVASC; aquí se trabaja en Windows con Packet Tracer, Postman, VS Code y
Python instalados (igual que en el 8.6.7).
- 📸 `P1_scripts_vscode.png`: la carpeta `03. SCRIPTS PYTHON` abierta en VS Code.

### Parte 2: Verificar el acceso externo a Packet Tracer
1. Abra `LAB_8.8.3_SDN_REST_GR03.pka`. Pulse **Fast Forward Time** varias veces.
2. **Options > Preferences > Miscellaneous**: compruebe que está marcado el acceso externo a la
   API REST del controlador de red.
3. **PT-Controller0 > Config > REAL WORLD > Controller**: marque **Access Enabled**; debe decir
   **Listening on port 58000**.
4. En el navegador de Windows abra `http://localhost:58000/api/v1/host`. Debe responder
   `"Ticket-based authorization: empty ticket."`: hay acceso, pero falta el ticket.
- 📸 `P2_preferences.png`, `P2_controller_listening.png`, `P2_navegador_sin_ticket.png`.

### Parte 3: Pedir el ticket con Postman
1. **Documentación de la API**: Admin > Desktop > Web Browser > `192.168.101.254`, inicie sesión con
   `cisco` / `cisco123!` (si pide registrarse, registre ese mismo usuario). Menú ☰ > **API Docs** >
   **addTicket**.
   - Si el controlador no muestra dispositivos (menú ☰ > Provisioning > Network Device vacío), haga
     la credencial y el descubrimiento igual que en la Parte 4 del 8.8.2.
2. En Postman: **New > HTTP Request**.
   - Método **POST**, URL `http://localhost:58000/api/v1/ticket`.
   - **Body > raw > JSON**:
     ```json
     {
         "username": "cisco",
         "password": "cisco123!"
     }
     ```
   - **Send**. Respuesta **201 Created** con `serviceTicket`. Cópielo.
- 📸 `P3_api_docs.png`: la documentación de addTicket en el controlador.
- 📸 `P3_postman_ticket.png`: la petición POST con la respuesta y el ticket.

### Parte 4: Consultar la red con Postman
1. Nueva petición **GET** `http://localhost:58000/api/v1/network-device`.
   **Headers**: clave `X-Auth-Token`, valor el ticket. **Send** → 200 con los 9 dispositivos.
2. Clic derecho en la pestaña > **Duplicate Tab** y cambie la URL a `.../api/v1/host` → **Send** →
   200 con los 6 hosts.
- 📸 `P4_postman_network_device.png`, `P4_postman_host.png` (que se vean la URL, el encabezado
  X-Auth-Token y la respuesta).

**Alternativa**: en Postman, **Import** el archivo
`04. POSTMAN/LAB_8.8.3_PT_Controller_GR03.postman_collection.json`. Ejecute `1. addTicket`: el
ticket se guarda solo en la variable `{{ticket}}` y `2. getNetworkDevices` y `3. getHosts` ya lo
usan. `0. Host sin ticket` muestra el error de autenticación. Igual conviene armar a mano al menos
el POST del ticket, que es lo que pide el manual.

### Parte 5: Consultar la red con Python
En VS Code, terminal en `03. SCRIPTS PYTHON`:
```
python 01_get-ticket.py
python 02_get-network-device.py
python 03_get-host.py
```
- `01` muestra el estado 201 y el ticket.
- `02` y `03` piden su propio ticket al iniciar (el manual pide copiarlo a mano en el código) e
  imprimen una tabla: 9 dispositivos (hostname, plataforma, IP) y 6 hosts (nombre, IP, MAC,
  interfaz).
- 📸 `P5_get_ticket.png`, `P5_network_device.png`, `P5_host.png` (código y ejecución).

### Parte 6: Consultar la red desde Packet Tracer
1. **Admin > Programming > New**: nombre `REST API`, plantilla **Empty - Python** > **Create**.
2. Doble clic en `main.py`, pegue el contenido de `packet_tracer/main_get-host.py` y pulse **Run**.
3. Repita con `packet_tracer/main_get-network-device.py`.
Dentro de Packet Tracer la URL usa la IP del controlador (`http://192.168.101.254/api/v1`) sin
puerto, como en una red real.
- 📸 `P6_programming_host.png`, `P6_programming_network_device.png`.

### Al terminar
- **Check Results** → 📸 `Fin_check_results.png`. Guarde el `.pka` (**Ctrl + S**).

## Problemas comunes

| Síntoma | Causa y solución |
|---------|------------------|
| `localhost:58000` no responde | Access Enabled desmarcado, o hay otro `.pka` abierto con su controlador |
| `empty ticket` / `invalid ticket` | Falta el encabezado `X-Auth-Token` o el ticket venció (inactivo 15 min, sesión 1 h): pida otro |
| El POST del ticket falla | Usuario no registrado en el controlador, o JSON mal escrito |
| Listas vacías | El controlador no descubrió la red: haga el discovery (Parte 4 del 8.8.2) |
