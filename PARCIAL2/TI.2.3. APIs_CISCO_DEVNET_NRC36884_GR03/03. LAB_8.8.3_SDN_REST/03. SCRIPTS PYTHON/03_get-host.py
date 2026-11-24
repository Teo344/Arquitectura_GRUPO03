# Parte 5, paso 3: listar los hosts (GET /api/v1/host)
# El ticket se pide al iniciar, en lugar de copiarlo a mano en el código.
from comun import obtener_ticket, consultar

ticket = obtener_ticket()
hosts = consultar('host', ticket)

print(f'\n{"Host":<21}{"IP":<17}{"MAC":<16}{"Interfaz del switch"}')
for host in hosts:
    print(f'{host["hostName"]:<21}{host["hostIp"]:<17}{host["hostMac"]:<16}{host["connectedInterfaceName"]}')
print(f'\nTotal: {len(hosts)} hosts')
