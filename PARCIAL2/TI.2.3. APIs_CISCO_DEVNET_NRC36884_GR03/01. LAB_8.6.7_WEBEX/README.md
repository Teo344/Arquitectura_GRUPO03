# Laboratorio 8.6.7: Construir un script de Python para administrar equipos de Webex

Se usan las API REST de Webex (`https://webexapis.com/v1`) para autenticarse, consultar
personas, administrar salas y membresías, y enviar un mensaje. Cada petición lleva el
encabezado `Authorization: Bearer <token>`.

| Carpeta | Contenido |
|---------|-----------|
| `01. DOCUMENTACION/` | Informe del laboratorio (Word) y `capturas/` con las imágenes de cada parte |
| `02. SCRIPTS PYTHON/` | Los 7 scripts del manual, `comun.py` y la plantilla `config.example.json` |

## Requisitos

- Python 3 con `requests`: `pip install -r requirements.txt` (desde `02. SCRIPTS PYTHON`).
- Cuenta en <https://developer.webex.com> y la aplicación Webex (escritorio o web).
- Un compañero con cuenta Webex para las partes 4 y 6.
- La máquina virtual DEVASC es opcional; los scripts también funcionan en Windows.

## Configuración (una sola vez)

En `02. SCRIPTS PYTHON`, copie `config.example.json` como `config.json` y complete:

| Clave | Valor |
|-------|-------|
| `access_token` | Su *Personal Access Token* (parte 2). **Caduca en 12 horas.** |
| `person_email` | Correo Webex del compañero que agregará a la sala. No ponga el suyo: ya es miembro de la sala que crea |
| `room_title` | Título de la sala que se creará |
| `room_id` | No se toca: `create-rooms.py` lo guarda solo |
| `message` | Texto en Markdown que se enviará a la sala |

`config.json` está en `.gitignore`. El token da acceso a su cuenta, así que no lo suba ni lo
comparta. Si un script responde `401`, el token venció: copie uno nuevo.

## Desarrollo, parte por parte

Ejecute los scripts desde `02. SCRIPTS PYTHON` con `python <script>.py`, **en este orden**.
Junto a cada paso está la captura que debe ir en el informe.

| Parte | Qué hacer | Script / llamada | Capturas |
|-------|-----------|------------------|----------|
| 1 | Iniciar la VM DEVASC, o tener Python y VS Code listos | — | VirtualBox / VS Code |
| 2 | Iniciar sesión en developer.webex.com → *Documentation* → *API Reference*; copiar el token desde *Getting Started* | — | Inicio de sesión, documentación, token (tapar la mitad) |
| 3 | En la web: *People* → *Get My Own Details* → *Run*. Luego ejecutar el script | `authentication.py` · `GET /people/me` | Prueba en la web, código, ejecución |
| 4 | Buscar al compañero por correo | `list-people.py` · `GET /people?email=` | Código, ejecución |
| 5 | Revisar *Rooms* en la documentación, listar las salas y crear una nueva | `list-rooms.py` · `GET /rooms` y `create-rooms.py` · `POST /rooms` | Documentación, código, ejecución, sala nueva en la app |
| 6 | Revisar *Memberships*, listar los miembros (solo usted) y agregar al compañero | `list-memberships.py` · `GET /memberships?roomId=` y `create-membership.py` · `POST /memberships` | Documentación, código, ejecución, compañero en la sala |
| 7 | Revisar *Messages* y enviar el mensaje en Markdown | `create-markdown-message.py` · `POST /messages` | Documentación, código, ejecución, mensaje en la app |

Tras la parte 6, vuelva a ejecutar `list-memberships.py`: ahora deben aparecer dos miembros.

## Diferencias con los scripts del manual de referencia

- El token, el correo y el ID de sala se leen de `config.json` en lugar de estar escritos en el
  código. Así cada integrante usa los suyos y nada sensible queda en el repositorio.
- `list-memberships.py` usa `roomId`. El ejemplo tenía `RoomId`, la API ignoraba el filtro y
  devolvía las membresías de todas las salas.
- `create-rooms.py` guarda el ID de la sala en `config.json`, porque las partes 6 y 7 lo
  necesitan. El manual pide copiarlo a mano.
- Todos los scripts imprimen el código HTTP y explican los errores (token vencido, correo
  inválido) en lugar de mostrar solo el JSON.
- `creat-markdown-message.py` se renombró a `create-markdown-message.py`.

## Estructura del informe (`01. DOCUMENTACION`)

Carátula (tema, tutor, fecha, integrantes del GR03) → índices → objetivos (partes 1 a 7,
aspectos básicos, recursos necesarios) → marco teórico (máquina virtual, VirtualBox, REST,
Cisco Webex, Webex Teams; redactado por el grupo) → desarrollo por partes con capturas y el
código en tablas → conclusiones → bibliografía.
