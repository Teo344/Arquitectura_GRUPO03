"""Funciones compartidas por los scripts del laboratorio 8.6.7.

Los datos personales (token, ID de sala, correos) no se escriben en los scripts:
se leen de config.json, que esta en .gitignore. Copiar config.example.json como
config.json y completar los valores.
"""
import json
import sys
from pathlib import Path

CARPETA = Path(__file__).resolve().parent
ARCHIVO_CONFIG = CARPETA / 'config.json'
EJEMPLO_CONFIG = CARPETA / 'config.example.json'


def leer_config(*claves_obligatorias):
    """Devuelve config.json como diccionario y verifica las claves indicadas."""
    if not ARCHIVO_CONFIG.exists():
        sys.exit('No existe config.json. Copie config.example.json como config.json '
                 'y complete su token de acceso personal.')
    with open(ARCHIVO_CONFIG, encoding='utf-8') as f:
        cfg = json.load(f)
    for clave in ('access_token',) + claves_obligatorias:
        valor = str(cfg.get(clave, '')).strip()
        if not valor or valor.startswith('<'):
            sys.exit(f'Falta el valor de "{clave}" en config.json.')
    return cfg


def guardar_en_config(clave, valor):
    """Escribe un valor en config.json (por ejemplo, el ID de la sala creada)."""
    with open(ARCHIVO_CONFIG, encoding='utf-8') as f:
        cfg = json.load(f)
    cfg[clave] = valor
    with open(ARCHIVO_CONFIG, 'w', encoding='utf-8') as f:
        json.dump(cfg, f, indent=4, ensure_ascii=False)


def mostrar(res):
    """Imprime el código HTTP y el JSON de la respuesta; explica los errores comunes."""
    print('Estado HTTP:', res.status_code)
    try:
        cuerpo = res.json()
    except ValueError:
        cuerpo = None
    if cuerpo is not None:
        print(json.dumps(cuerpo, indent=4, ensure_ascii=False))
    if res.status_code == 401:
        print('\nToken inválido o vencido (dura 12 horas). Copie uno nuevo desde '
              'https://developer.webex.com y actualice config.json.')
    elif res.status_code >= 400 and cuerpo:
        print('\nError de la API:', cuerpo.get('message', 'sin detalle'))
    return cuerpo if res.ok else None
