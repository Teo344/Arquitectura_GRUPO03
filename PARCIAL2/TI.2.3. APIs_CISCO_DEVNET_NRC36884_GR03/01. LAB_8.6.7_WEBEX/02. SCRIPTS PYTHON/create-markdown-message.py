# Parte 7: enviar un mensaje con formato Markdown a la sala (POST /v1/messages)
import requests
from comun import leer_config, mostrar

cfg = leer_config('room_id', 'message')
access_token = cfg['access_token']

url = 'https://webexapis.com/v1/messages'
headers = {
    'Authorization': 'Bearer {}'.format(access_token),
    'Content-Type': 'application/json'
}
params = {'roomId': cfg['room_id'], 'markdown': cfg['message']}
res = requests.post(url, headers=headers, json=params)
mostrar(res)
