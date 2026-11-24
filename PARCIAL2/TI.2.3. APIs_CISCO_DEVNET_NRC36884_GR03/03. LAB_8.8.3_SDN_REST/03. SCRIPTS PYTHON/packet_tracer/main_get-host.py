# Parte 6: pegar en Admin > Programming > (proyecto "REST API") > main.py y pulsar Run.
# Dentro de Packet Tracer se usa la IP real del controlador, sin puerto 58000.
# Script independiente: el intérprete de Packet Tracer no ve comun.py.
import json
import requests

base_url = "http://192.168.101.254/api/v1"

resp = requests.post(base_url + "/ticket",
                     json.dumps({"username": "cisco", "password": "cisco123!"}),
                     headers={"content-type": "application/json"})
print("Ticket request status: " + str(resp.status_code))
ticket = resp.json()["response"]["serviceTicket"]

resp = requests.get(base_url + "/host", headers={"X-Auth-Token": ticket})
print("Request status: " + str(resp.status_code))
for host in resp.json()["response"]:
    print(host["hostName"] + "  " + host["hostIp"] + "  " + host["hostMac"] + "  " + host["connectedInterfaceName"])
