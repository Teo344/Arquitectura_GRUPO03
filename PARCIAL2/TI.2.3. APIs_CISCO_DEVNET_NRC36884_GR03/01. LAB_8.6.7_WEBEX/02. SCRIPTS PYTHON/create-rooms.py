# Parte 5, paso 4: crear una sala (POST /v1/rooms con el parámetro title)
import requests
from comun import leer_config, guardar_en_config, mostrar

cfg = leer_config('room_title')
access_token = cfg['access_token']

url = 'https://webexapis.com/v1/rooms'
headers = {
    'Authorization': 'Bearer {}'.format(access_token),
    'Content-Type': 'application/json'
}
params = {'title': cfg['room_title']}
res = requests.post(url, headers=headers, json=params)
sala = mostrar(res)

if sala:
    # El manual pide copiar el ID de la sala para las partes 6 y 7; se guarda solo.
    guardar_en_config('room_id', sala['id'])
    print('\nSala creada:', sala['title'])
    print('ID guardado en config.json (room_id):', sala['id'])
