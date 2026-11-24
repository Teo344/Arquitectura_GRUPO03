"""Funciones compartidas por los scripts del laboratorio 8.8.3.

La API REST del controlador PT-Controller0 de Packet Tracer se publica en el equipo
local (http://localhost:58000/api/v1) cuando en PT-Controller0 > Config > Controller
está marcado Access Enabled. Las credenciales son las del usuario registrado en el
controlador: cisco / cisco123! (valores del laboratorio).
"""
import json
import sys

import requests

BASE_URL = 'http://localhost:58000/api/v1'
USUARIO = 'cisco'
CLAVE = 'cisco123!'


def obtener_ticket():
    """POST /ticket con usuario y contraseña; devuelve el serviceTicket."""
    try:
        resp = requests.post(f'{BASE_URL}/ticket',
                             json={'username': USUARIO, 'password': CLAVE},
                             timeout=10)
    except requests.ConnectionError:
        sys.exit('No hay respuesta en localhost:58000. Abra la actividad en Packet Tracer y marque '
                 'Access Enabled en PT-Controller0 > Config > Controller.')
    print('Ticket request status:', resp.status_code)
    datos = resp.json()
    if resp.status_code != 201:
        sys.exit('No se obtuvo el ticket: ' + json.dumps(datos.get('response', datos), ensure_ascii=False))
    return datos['response']['serviceTicket']


def consultar(recurso, ticket):
    """GET /<recurso> con el encabezado X-Auth-Token; devuelve la lista 'response'."""
    resp = requests.get(f'{BASE_URL}/{recurso}', headers={'X-Auth-Token': ticket}, timeout=10)
    print('Request status:', resp.status_code)
    datos = resp.json()
    if resp.status_code != 200:
        sys.exit('Error de la API: ' + json.dumps(datos.get('response', datos), ensure_ascii=False))
    return datos['response']
