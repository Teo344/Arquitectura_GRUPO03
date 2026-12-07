"""Genera specs/casos_uso/<TG21|TG23>/*.txt (UTF-8) para cu_detalle.vbs: los casos de uso de EurekaBank v2 con BDD en
la nube (TG.2.1 SOAP Java y TG.2.3 REST Java).

Los casos, los actores y las relaciones <<include>>/<<extend>> se leen del mismo código que genera el ECUD
(uml_tg2/ecud_tg2.py), así el diagrama y el documento no se pueden desalinear:
- CU_General_EurekaBank_<SOAP|REST>_Java_Nube: Cajero y Cliente, los 4 clientes ligeros como especializaciones de
  los dos (ERS y ECUD), los casos ECUD1-ECUD19 y los sistemas externos Frankfurter y OSRM.
- CU_General_Plataforma_Nube_<SOAP|REST>_Java: Administrador de la plataforma con ECUD_RC01-RC06 y el extendido RC07.
- Un diagrama por ECUD (los 38), con el nombre que el ECUD pide en su marcador [Insertar diagrama: 01_CASOS_USO/...]:
  * caso principal: su actor a la izquierda y sus incluidos (arriba) y extendidos (abajo) en arco a la derecha;
  * caso incluido: los casos que lo incluyen en arco a la izquierda y sus extendidos a la derecha;
  * caso extendido: los casos a los que extiende en arco a la izquierda (se obtienen del campo "extendidos" de cada
    caso, porque el ECUD de ECUD31 y RC07 los nombra en texto libre).
La primera línea de cada spec es '#|<modelo>|<nombre del diagrama>|<título del límite>'.
Cada spec se valida con verificar_cruces_cu.py (ninguna línea atraviesa otra figura).

uso: python -X utf8 generar_specs_cu_tg2.py            (TG21 y TG23)
"""
import math
import re
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI.parent / 'uml_tg2'))
from ecud_tg2 import casos, diagrama  # noqa: E402
from verificar_cruces_cu import problemas  # noqa: E402

ESTILOS = {'TG21': ('SOAP', 'SOAP JAVA BDD NUBE'), 'TG23': ('REST', 'REST JAVA BDD NUBE')}
ID = re.compile(r'ECUD_RC\d+|ECUD\d+')
EXTERNOS = {'Frankfurter': ['ECUD9', 'ECUD10', 'ECUD23'], 'OSRM': ['ECUD12', 'ECUD23']}
APPS = [('ClienteConsola', 'Cliente Consola'), ('ClienteEscritorio', 'Cliente Escritorio'),
        ('ClienteWeb', 'Cliente Web'), ('ClienteMovil', 'Cliente Móvil Android')]
ALTO = 5600


def codigo(ident):          # 'ECUD_RC01' -> 'RC01' (código del objeto en el modelo); 'ECUD7' -> 'ECUD7'
    return ident.replace('ECUD_', '')


def ancho(c):
    return 32000 if len(etiqueta(c)) > 50 else 30000


def etiqueta(c):
    return '%s: %s' % (c['id'], c['nombre'])


def actores(c):
    a = c['actor']
    if a.startswith('Administrador'):
        return [('Administrador', 'Administrador de la plataforma')]
    return [(k, k) for k in ('Cajero', 'Cliente') if k in a]


def relaciones(C):
    """incluye[id] = [ids]; extiende[base] = [extensiones]; extendidos = ids de los casos de extensión."""
    por_id = {c['id']: c for c in C}
    extendidos = {c['id'] for c in C if c['grupo'] == 'extendidos'} | {'ECUD_RC07'}
    incluye, extiende = {}, {}
    for c in C:
        incluye[c['id']] = [k for k in ID.findall(c['inc']) if k in por_id]
        if c['id'] not in extendidos:
            extiende[c['id']] = [k for k in dict.fromkeys(ID.findall(c['ext'])) if k in extendidos]
    return por_id, incluye, extiende, extendidos


def arco(n, cx, cy, radio, centro_grados, paso_max=18, apertura=112):
    """n puntos en arco alrededor de (cx, cy), de arriba hacia abajo."""
    if n == 0:
        return []
    paso = min(paso_max, apertura / (n - 1)) if n > 1 else 0
    der = math.cos(math.radians(centro_grados)) >= 0
    pts = []
    for i in range(n):
        g = (paso * (n - 1) / 2 - paso * i)
        a = math.radians(centro_grados + (g if der else -g))
        pts.append((int(cx + radio * math.cos(a)), int(cy + radio * math.sin(a))))
    return pts


def columna_curva(n, lado, radio, sep=7200):
    """Muchos casos (más de 9): separación vertical fija y x sobre una circunferencia, para que las líneas al centro
    lleguen casi radiales y no rocen a los vecinos."""
    ys = [int(sep * ((n - 1) / 2 - i)) for i in range(n)]
    return [(int(lado * math.sqrt(radio ** 2 - y ** 2)), y) for y in ys]


def rect(figs, extra_izq=4000, extra_der=4000):
    l = min(x - w / 2 for x, y, w in figs) - extra_izq
    r = max(x + w / 2 for x, y, w in figs) + extra_der
    t = max(y for x, y, w in figs) + ALTO / 2 + 7000
    b = min(y for x, y, w in figs) - ALTO / 2 - 3000
    l, t, r, b = map(int, (l, t, r, b))
    return ['RECT|%d|%d|%d|%d' % (l, t, r, b), 'TITULO|%d|%d|%d|%d' % (l + 2000, t - 500, r - 2000, t - 4500)], (l, t, r, b)


def cu(c, x, y):
    return 'CU|%s|%s|%d|%d|%d' % (etiqueta(c), codigo(c['id']), x, y, ancho(c))


def spec_caso(c, por_id, incluye, extiende, extendidos, sufijo):
    ident = c['id']
    L = ['#|%s|Caso de uso %s|%s: %s – %s' % (diagrama(ident, c['nombre']), c['nombre'], ident,
                                              c['nombre'].upper(), sufijo)]
    figs = [(0, 0, ancho(c))]
    L.append(cu(c, 0, 0))
    deps, cajas_der = [], []
    if ident in extendidos:                       # caso de extensión: a la izquierda, los casos que extiende
        bases = [k for k, exts in extiende.items() if ident in exts]
        izq = [(k, 'extend_de') for k in bases]
        der = []
    else:
        izq = []
        if c['grupo'] == 'incluidos':             # caso incluido: a la izquierda, quienes lo incluyen
            izq = [(k, 'incluido_por') for k, inc in incluye.items() if ident in inc]
        der = [(k, 'include') for k in incluye[ident]] + [(k, 'extend') for k in extiende[ident]]

    if len(izq) > 9:
        pi = columna_curva(len(izq), -1, 130000 if len(izq) > 13 else 95000, sep=8000)
    else:
        pi = arco(len(izq), 0, 0, 56000, 180)
    for (k, tipo), (x, y) in zip(izq, pi):
        L.append(cu(por_id[k], x, y)); figs.append((x, y, ancho(por_id[k])))
        if tipo == 'extend_de':
            deps.append('DEP|%s|%s|extend' % (codigo(ident), codigo(k)))
        else:
            deps.append('DEP|%s|%s|include' % (codigo(k), codigo(ident)))
    pd = arco(len(der), 0, 0, 54000 if len(der) > 3 else 48000, 0, paso_max=17)
    for (k, tipo), (x, y) in zip(der, pd):
        L.append(cu(por_id[k], x, y)); figs.append((x, y, ancho(por_id[k])))
        if tipo == 'include':
            deps.append('DEP|%s|%s|include' % (codigo(ident), codigo(k)))
        else:
            deps.append('DEP|%s|%s|extend' % (codigo(k), codigo(ident)))
    L += deps

    ext_izq = 4000
    acts = actores(c) if not izq and ident not in extendidos and c['actor'] != 'Sistema' else []
    if acts:
        ys = [0] if len(acts) == 1 else [10000, -10000]
        for (cod, nom), y in zip(acts, ys):
            L += ['ACTOR|%s|%s|-42000|%d' % (nom, cod, y), 'ASOC|%s|%s' % (cod, codigo(ident))]
    R, (l, t, r, b) = rect(figs, ext_izq)
    # sistemas externos, unidos al caso central: uno, encima del límite (debajo, la exportación del PNG corta su
    # nombre); dos (ECUD23), a la derecha del límite
    ext = [k for k, usados in EXTERNOS.items() if ident in usados]
    for i, k in enumerate(ext):
        x, y = (0, t + 8000) if len(ext) == 1 else (r + 14000, 14000 if i == 0 else -14000)
        L += ['ACTOR|%s|%s|%d|%d|sistema' % (k, k, x, y), 'ASOC|%s|%s' % (k, codigo(ident))]
    return diagrama(ident, c['nombre']), L + R


GRUPOS_GENERAL = [  # (actor, casos) de arriba hacia abajo; Usuario es el actor abstracto que generaliza a los dos
    ('Cajero', ['ECUD13', 'ECUD14', 'ECUD5', 'ECUD6']),
    ('Usuario', ['ECUD1', 'ECUD2', 'ECUD3', 'ECUD4', 'ECUD7', 'ECUD19', 'ECUD11', 'ECUD12', 'ECUD9']),
    ('Cliente', ['ECUD10', 'ECUD8', 'ECUD15', 'ECUD16', 'ECUD17', 'ECUD18']),
]


def spec_general(C, por_id, estilo, sufijo, x_casos=75000, sep=7400, hueco=5000):
    """Cajero y Cliente especializan al actor abstracto Usuario, que tiene los casos que hacen los dos; cada actor
    queda frente a su grupo de casos, así ninguna línea cruza a otra. Las 4 aplicaciones también especializan a
    Usuario (en abanico, a su izquierda). Frankfurter y OSRM a la derecha del límite."""
    nombre = 'CU_General_EurekaBank_%s_Java_Nube' % estilo
    L = ['#|%s|Casos de uso generales de EurekaBank|EUREKABANK – %s' % (nombre, sufijo)]
    todos = [k for _, ks in GRUPOS_GENERAL for k in ks]
    assert sorted(todos) == sorted(c['id'] for c in C if c['grupo'] in ('anteriores', 'nuevas'))
    rol = {}
    for c in C:
        if c['id'] in todos:
            a = [k for k, _ in actores(c)]
            rol[c['id']] = 'Usuario' if len(a) == 2 else a[0]
    pos, y, centro = {}, 0, {}
    for actor, ks in GRUPOS_GENERAL:
        assert all(rol[k] == actor for k in ks), actor
        ys = []
        for k in ks:
            pos[k] = (x_casos, y); ys.append(y); y -= sep
        centro[actor] = (ys[0] + ys[-1]) // 2
        y -= hueco
    mitad = (pos[todos[0]][1] + pos[todos[-1]][1]) // 2       # centra el dibujo en y = 0
    pos = {k: (x, yy - mitad) for k, (x, yy) in pos.items()}
    centro = {k: v - mitad for k, v in centro.items()}
    L += ['ACTOR|Usuario|Usuario|0|%d' % centro['Usuario'],
          'ACTOR|Cajero|Cajero|0|%d' % centro['Cajero'], 'GEN|Cajero|Usuario',
          'ACTOR|Cliente|Cliente|0|%d' % centro['Cliente'], 'GEN|Cliente|Usuario']
    for (cod, nom), dy in zip(APPS, (16500, 5500, -5500, -16500)):
        L += ['ACTOR|%s|%s|-30000|%d' % (nom, cod, centro['Usuario'] + dy), 'GEN|%s|Usuario' % cod]
    figs = []
    for k in todos:
        c = por_id[k]; x, yy = pos[k]
        L += [cu(c, x, yy), 'ASOC|%s|%s' % (rol[k], k)]
        figs.append((x, yy, ancho(c)))
    R, (l, t, r, b) = rect(figs)
    for k, usados in EXTERNOS.items():
        ys = [pos[u][1] for u in usados if u in pos]
        L += ['ACTOR|%s|%s|%d|%d|sistema' % (k, k, r + 14000, sum(ys) // len(ys))]
        L += ['ASOC|%s|%s' % (k, u) for u in usados if u in pos]
    return nombre, L + R


def spec_plataforma(C, por_id, extiende, estilo, sufijo):
    nombre = 'CU_General_Plataforma_Nube_%s_Java' % estilo
    L = ['#|%s|Casos de uso de la plataforma en la nube|PLATAFORMA AWS – %s' % (nombre, sufijo),
         'ACTOR|Administrador de la plataforma|Administrador|-46000|0']
    rc = ['ECUD_RC0%d' % i for i in range(1, 7)]
    figs = []
    for k, (x, y) in zip(rc, arco(6, -46000, 0, 50000, 0, paso_max=16)):
        L += [cu(por_id[k], x, y), 'ASOC|Administrador|%s' % codigo(k)]
        figs.append((x, y, ancho(por_id[k])))
    c7 = por_id['ECUD_RC07']
    L.append(cu(c7, 66000, 0)); figs.append((66000, 0, ancho(c7)))
    L += ['DEP|RC07|%s|extend' % codigo(k) for k in rc if 'ECUD_RC07' in extiende[k]]
    R, _ = rect(figs)
    return nombre, L + R


def generar(clave):
    estilo, sufijo = ESTILOS[clave]
    C = casos(estilo)
    por_id, incluye, extiende, extendidos = relaciones(C)
    specs = [spec_general(C, por_id, estilo, sufijo), spec_plataforma(C, por_id, extiende, estilo, sufijo)]
    specs += [spec_caso(c, por_id, incluye, extiende, extendidos, sufijo) for c in C]
    carpeta = AQUI / 'specs' / 'casos_uso' / clave
    carpeta.mkdir(parents=True, exist_ok=True)
    for f in carpeta.glob('*.txt'):
        f.unlink()
    malos = 0
    for i, (nombre, lineas) in enumerate(specs):
        ruta = carpeta / ('%02d_%s.txt' % (i, nombre))
        ruta.write_text('\n'.join(lineas) + '\n', encoding='utf8')
        p = problemas(str(ruta))
        if p:
            malos += 1
            print('MAL', ruta.name, '; '.join(p))
    print(clave, len(specs), 'specs en', carpeta, '| con cruces:', malos)
    return malos


if __name__ == '__main__':
    sys.exit(1 if sum(generar(k) for k in ESTILOS) else 0)
