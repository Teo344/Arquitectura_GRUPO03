# Laboratorio 8.8.2: Comparar la administración de red por CLI y con un controlador SDN

Actividad de Cisco Packet Tracer. Primero se obtiene información de la red dispositivo por
dispositivo por CLI (SSH) y después se hace lo mismo, y más, desde un controlador SDN
(PT-Controller0), que descubre la red, la muestra y la configura de forma centralizada.
**No tiene código**: todo se hace dentro de Packet Tracer.

| Carpeta | Contenido |
|---------|-----------|
| `01. DOCUMENTACION/` | Informe, `software-versions.txt` (Parte 2) y `capturas/` |
| `02. PACKET TRACER/LAB_8.8.2_SDN_CLI_GR03.pka` | Actividad original. Se trabaja y se guarda sobre este archivo |

## Requisitos

- Cisco Packet Tracer 8.2 (instalado en `C:\Program Files\Cisco Packet Tracer 8.2.2`), con sesión
  iniciada con la cuenta de NetAcad / Skills for All.
- Abrir `LAB_8.8.2_SDN_CLI_GR03.pka` con doble clic. Guardar con **Ctrl + S** al terminar cada parte.
- Credenciales de toda la actividad: usuario `cisco`, contraseña `cisco123!`.

## Direcciones que se usan

| Dispositivo | IP para SSH / acceso | Dispositivo | IP |
|-------------|----------------------|-------------|----|
| R1 | 192.168.101.1 | SWL1 | 192.168.101.2 |
| R2 | 192.168.102.1 | SWL2 | 192.168.102.2 |
| R3 | 10.0.1.1 | SWR1 | 10.0.1.2 |
| Servidor de ejemplo | 192.168.101.100 | SWR2 | 10.0.1.3 |
| PT-Controller0 (Parte 3) | 192.168.101.254 | SWR3 | 10.0.1.4 |
| Puerta de enlace del controlador | 192.168.101.1 | SWR4 | 10.0.1.5 |

La tabla del PDF del manual sale desordenada; estas direcciones se reconstruyeron de ella. Si alguna
no responde, pase el mouse sobre el dispositivo en Packet Tracer para ver su IP real.

## Desarrollo y capturas

Recorte con **Win + Shift + S** y guarde en `01. DOCUMENTACION/capturas/` con el nombre sugerido.

### Parte 1: Explorar la topología
1. Observe la topología: 3 routers (OSPFv2), 6 switches, Admin, PC1-PC4 y el Servidor de ejemplo.
2. Compruebe los pings: en la barra derecha, **Add Simple PDU (P)** (el sobre cerrado), clic en un
   origen y luego en un destino. En la esquina inferior derecha debe aparecer **Successful**.
   Pruebe varias parejas (por ejemplo PC1 → PC4, Admin → Servidor).
- 📸 `P1_topologia.png`: la topología completa.
- 📸 `P1_pings.png`: el panel de PDU con los resultados *Successful*.

### Parte 2: Recopilar información por CLI
1. Clic en **Admin > Desktop > Command Prompt**.
2. `ssh -l cisco 10.0.1.4` (la opción es la letra **L**) y contraseña `cisco123!`. Entra a SWR3.
3. `show version | include RELEASE` y copie la salida a `01. DOCUMENTACION/software-versions.txt`.
4. Desde SWR3 salte a los demás: `ssh -l cisco <IP>` → `show version | include RELEASE` → `exit`.
   Repita con los **9 dispositivos**: SWL1, SWL2, SWR1, SWR2, SWR3, SWR4, R1, R2 y R3.
5. Salga de todas las sesiones con `exit`.
- 📸 `P2_ssh_swr3.png`: el SSH a SWR3 con la salida de `show version | include RELEASE`.
- 📸 `P2_ssh_otro.png`: el mismo comando en un router (por ejemplo R1).
- 📸 `P2_software_versions.png`: el archivo `software-versions.txt` con los 9 dispositivos.

Esta parte demuestra lo lento que es el método manual; sirve para compararlo con la Parte 5.

### Parte 3: Configurar el controlador PT
1. Abajo a la izquierda: **End Devices > Network Controller**. Colóquelo a la izquierda de SWL1;
   debe llamarse `PT-Controller0`.
2. **Connections** (el rayo) > cable **Copper Straight-Through** (negro sólido):
   PT-Controller0 `GigabitEthernet0` → SWL1, primer puerto Gigabit libre.
3. **PT-Controller0 > Config**: Gateway `192.168.101.1`. En **GigabitEthernet0**: IP
   `192.168.101.254`, máscara `255.255.255.0`.
4. En **REAL WORLD > Controller**:
   - Si dice *Disabled in Preferences*: menú **Options > Preferences > Miscellaneous** y marque
     **Access Enabled** en *Network Controller REST API*. Cierre y vuelva a **Controller**.
   - Marque **Access Enabled**. El estado debe cambiar a **Listening on port 58000** (si es otro
     puerto, póngalo en 58000: el laboratorio 8.8.3 lo usa).
5. Desde Admin, `ping 192.168.101.254` debe responder.
6. **Admin > Desktop > Web Browser** → `192.168.101.254`. Registre usuario `cisco` y contraseña
   `cisco123!` (dos veces) → **Setup**, y luego inicie sesión.
- 📸 `P3_controlador_conectado.png`: el controlador conectado a SWL1 en la topología.
- 📸 `P3_config_ip.png`: la configuración de GigabitEthernet0.
- 📸 `P3_api_listening.png`: Controller con *Listening on port 58000*.
- 📸 `P3_ping.png`: el ping de Admin al controlador.
- 📸 `P3_panel.png`: el panel (Dashboard) del controlador después del inicio de sesión.

### Parte 4: Descubrir la topología con el controlador
1. En el navegador del controlador: menú (☰, a la izquierda del logo de Cisco) > **Provisioning**.
2. **CREDENTIAL > + CREDENTIAL**: usuario `cisco`, contraseña `cisco123!`, Enable Password vacío,
   descripción `admin` → **OKAY**.
3. **DISCOVERY > + DISCOVERY**: nombre `SWL1`, IP `192.168.101.2`, credencial `cisco - admin` →
   **Add**.
4. El estado queda *In Progress*. Para acelerar, pulse **Fast Forward Time** (abajo, en la ventana
   principal de Packet Tracer) varias veces hasta que termine.
- 📸 `P4_credencial.png` y `P4_discovery.png`.

### Parte 5: Recopilar información con el controlador
1. **Network Device**: deben aparecer los **9 dispositivos**. Clic en el engranaje de uno: muestra la
   versión de software, la misma información de la Parte 2 sin entrar a cada equipo.
2. Menú > **Dashboard**: hosts y dispositivos al 100 %. Engranaje de **Host** → lista de hosts.
3. **Topology**: el controlador dibuja la misma red de Packet Tracer.
4. **Trace Path > + PATH**: origen la IP de PC1, destino la de PC4 → **OKAY** y clic en la ruta.
- 📸 `P5_network_devices.png`, `P5_detalle_dispositivo.png`, `P5_dashboard.png`, `P5_hosts.png`,
  `P5_topologia.png`, `P5_trace_path.png`.

### Parte 6: Configurar la red desde el controlador
1. **Servidor de ejemplo > Services**: revise que **DNS** (registro www.example.com), **SYSLOG** y
   **NTP** estén encendidos.
2. En el controlador: menú > **Policy > Network Settings**:
   - **DNS**: dominio `example.com`, IP `192.168.101.100` → **Save**.
   - **NTP**: `192.168.101.100` → **Save**.
   - **SYSLOG**: `192.168.101.100` → **Save**.
3. Pulse **PUSH CONFIG** → **OK**. Debe aparecer *Saved successfully*.
4. Verifique en un router (R1 > **CLI**, Enter):
   ```
   enable
   show run | begin ip domain
   show ntp associations
   show clock
   show run | include logging
   configure terminal
   interface s0/1/0
   shutdown
   no shutdown
   end
   ```
   El `shutdown` / `no shutdown` genera mensajes de syslog.
5. **Servidor de ejemplo > Services > SYSLOG**: deben aparecer esos mismos mensajes.
- 📸 `P6_servicios_servidor.png`, `P6_dns.png`, `P6_ntp.png`, `P6_syslog.png`, `P6_push.png`.
- 📸 `P6_cli_r1.png`: las salidas de los comandos en R1.
- 📸 `P6_syslog_servidor.png`: los mensajes recibidos en el servidor.

### Al terminar
- Botón **Check Results** de la ventana de instrucciones de la actividad. 📸 `Fin_check_results.png`
  con el porcentaje de completado.
- Guarde el `.pka` (**Ctrl + S**).

## Notas

- La configuración global de la Parte 6 solo se aplica a los routers: en esta versión de Packet
  Tracer, el controlador la envía únicamente a equipos IOS-XE y a switches 2960.
- El controlador y su API REST en el puerto 58000 son la base del laboratorio 8.8.3. Guarde bien
  este `.pka`.
