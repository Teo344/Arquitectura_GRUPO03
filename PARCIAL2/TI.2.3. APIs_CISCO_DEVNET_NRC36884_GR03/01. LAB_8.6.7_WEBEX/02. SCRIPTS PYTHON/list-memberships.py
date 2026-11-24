# Parte 6, paso 2: listar los miembros de la sala (GET /v1/memberships)
import requests
from comun import leer_config, mostrar

cfg = leer_config('room_id')
access_token = cfg['access_token']

url = 'https://webexapis.com/v1/memberships'
headers = {
    'Authorization': 'Bearer {}'.format(access_token),
    'Content-Type': 'application/json'
}
# Va con r minúscula: con 'RoomId' la API ignora el filtro y lista todas las membresías.
params = {'roomId': cfg['room_id']}
res = requests.get(url, headers=headers, params=params)
datos = mostrar(res)

if datos:
    print('\nMiembros de la sala:')
    for miembro in datos['items']:
        print('-', miembro['personDisplayName'], '|', miembro['personEmail'])
