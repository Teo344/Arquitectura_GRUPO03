# Parte 3: probar el token de acceso (GET /v1/people/me)
import requests
from comun import leer_config, mostrar

cfg = leer_config()
access_token = cfg['access_token']

url = 'https://webexapis.com/v1/people/me'
headers = {
    'Authorization': 'Bearer {}'.format(access_token)
}
res = requests.get(url, headers=headers)
mostrar(res)
