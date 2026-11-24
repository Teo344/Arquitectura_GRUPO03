# Parte 5, paso 2: listar las salas del usuario autenticado (GET /v1/rooms)
import requests
from comun import leer_config, mostrar

cfg = leer_config()
access_token = cfg['access_token']

url = 'https://webexapis.com/v1/rooms'
headers = {
    'Authorization': 'Bearer {}'.format(access_token),
    'Content-Type': 'application/json'
}
params = {'max': '100'}
res = requests.get(url, headers=headers, params=params)
datos = mostrar(res)

if datos:
    print('\nResumen de salas:')
    for sala in datos['items']:
        print('-', sala['title'], '|', sala['type'], '|', sala['id'])
