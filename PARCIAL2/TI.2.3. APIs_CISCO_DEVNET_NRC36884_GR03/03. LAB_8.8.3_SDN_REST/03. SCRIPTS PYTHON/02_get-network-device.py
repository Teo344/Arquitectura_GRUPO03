# Parte 5, paso 2: listar los dispositivos de red (GET /api/v1/network-device)
# El ticket se pide al iniciar, en lugar de copiarlo a mano en el código.
from comun import obtener_ticket, consultar

ticket = obtener_ticket()
networkDevices = consultar('network-device', ticket)

print(f'\n{"Hostname":<10}{"Plataforma":<12}{"IP de administración"}')
for networkDevice in networkDevices:
    print(f'{networkDevice["hostname"]:<10}{networkDevice["platformId"]:<12}{networkDevice["managementIpAddress"]}')
print(f'\nTotal: {len(networkDevices)} dispositivos de red')
