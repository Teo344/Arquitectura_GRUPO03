# Parte 6, paso 4: agregar a una persona a la sala (POST /v1/memberships)
import requests
from comun import leer_config, mostrar

cfg = leer_config('room_id', 'person_email')
access_token = cfg['access_token']

url = 'https://webexapis.com/v1/memberships'
headers = {
    'Authorization': 'Bearer {}'.format(access_token),
    'Content-Type': 'application/json'
}
params = {'roomId': cfg['room_id'], 'personEmail': cfg['person_email']}
res = requests.post(url, headers=headers, json=params)
mostrar(res)
