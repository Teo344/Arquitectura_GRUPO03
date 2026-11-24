# Parte 4: listar los detalles de un usuario registrado de Webex (GET /v1/people)
import requests
from comun import leer_config, mostrar

cfg = leer_config('person_email')
access_token = cfg['access_token']

url = 'https://webexapis.com/v1/people'
headers = {
    'Authorization': 'Bearer {}'.format(access_token),
    'Content-Type': 'application/json'
}
params = {
    'email': cfg['person_email']
}
res = requests.get(url, headers=headers, params=params)
mostrar(res)
