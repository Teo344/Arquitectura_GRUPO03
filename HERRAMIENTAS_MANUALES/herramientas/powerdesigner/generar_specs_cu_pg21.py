"""Genera specs/casos_uso/PG21/*.txt para cu_detalle.vbs: casos de uso de pg2.1 TicketPremium FIFA 2026 (REST Java).

Casos, actores y relaciones <<include>>/<<extend>> salen de uml_pg21/ecud_pg21.py (el mismo código del ECUD), y el
armado de cada diagrama reutiliza generar_specs_cu_tg2.py:
- CU_General_TicketPremium_REST_Java: Administrador y Cliente especializan al actor abstracto Usuario, igual que las
  4 aplicaciones cliente; ECUD1-ECUD10 y, a la derecha, Federación FIFA, Core bancario, Frankfurter y OSRM.
- CU_General_Federacion_FIFA_REST_Java y CU_General_Core_Bancario_REST_Java: TicketPremium <<sistema>> con sus casos
  y el incluido ECUD17.
- Un diagrama por ECUD (21), con el nombre que pide su marcador en el ECUD.

uso: py -3.15 -X utf8 generar_specs_cu_pg21.py
"""
import re
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI.parent / 'uml_pg21'))
import generar_specs_cu_tg2 as base  # noqa: E402
from ecud_pg21 import casos, diagrama  # noqa: E402
from verificar_cruces_cu import problemas  # noqa: E402

SUFIJO = 'REST JAVA MYSQL'
EXTERNOS = {'Federación FIFA': ['ECUD3', 'ECUD5', 'ECUD7'], 'Core bancario': ['ECUD7', 'ECUD8', 'ECUD9'],
            'Frankfurter': ['ECUD7', 'ECUD9'], 'OSRM': ['ECUD10']}
COD_EXT = {'Federación FIFA': 'FederacionFIFA', 'Core bancario': 'CoreBancario', 'Frankfurter': 'Frankfurter', 'OSRM': 'OSRM'}


def actores(c):
    a = c['actor']
    if a.startswith('TicketPremium'):
        return [('TicketPremium', 'TicketPremium')]
    if a.startswith('Usuario'):
        return [('Usuario', 'Usuario')]
    return [(a, a)]                       # Administrador o Cliente


base.actores = actores
base.diagrama = diagrama
base.EXTERNOS = {}                        # los externos se ubican aquí: hasta 3 por caso, encima del límite


def spec_caso(c, *rel):
    nombre, L = base.spec_caso(c, *rel, SUFIJO)
    L = [x + '|sistema' if x.startswith('ACTOR|TicketPremium|') else x for x in L]
    l, t, r, b = map(int, next(x for x in L if x.startswith('RECT|')).split('|')[1:])
    ext = [k for k, usados in EXTERNOS.items() if c['id'] in usados]
    xs = {1: [0], 2: [-22000, 22000], 3: [-36000, 0, 36000]}.get(len(ext), [])
    for k, x in zip(ext, xs):
        L += ['ACTOR|%s|%s|%d|%d|sistema' % (k, COD_EXT[k], x, t + 8000), 'ASOC|%s|%s' % (COD_EXT[k], c['id'])]
    return nombre, L


ORDEN_GENERAL = [('Cliente', ['ECUD8']), ('Usuario', ['ECUD9', 'ECUD7', 'ECUD5', 'ECUD10', 'ECUD1', 'ECUD2', 'ECUD6']),
                 ('Administrador', ['ECUD3', 'ECUD4'])]


def spec_general(por_id, x_casos=75000, sep=7400, hueco=5000):
    nombre = 'CU_General_TicketPremium_REST_Java'
    L = ['#|%s|Casos de uso generales de TicketPremium|TICKETPREMIUM FIFA 2026 – %s' % (nombre, SUFIJO)]
    todos = [k for _, ks in ORDEN_GENERAL for k in ks]
    assert sorted(todos) == sorted(k for k, c in por_id.items() if c['grupo'] == 'ticket')
    pos, y, centro, rol = {}, 0, {}, {}
    for actor, ks in ORDEN_GENERAL:
        assert all(actores(por_id[k])[0][0] == actor for k in ks), actor
        ys = []
        for k in ks:
            pos[k], rol[k] = (x_casos, y), actor
            ys.append(y); y -= sep
        centro[actor] = (ys[0] + ys[-1]) // 2
        y -= hueco
    mitad = (pos[todos[0]][1] + pos[todos[-1]][1]) // 2
    pos = {k: (x, yy - mitad) for k, (x, yy) in pos.items()}
    centro = {k: v - mitad for k, v in centro.items()}
    L += ['ACTOR|Usuario|Usuario|0|%d' % centro['Usuario'],
          'ACTOR|Administrador|Administrador|0|%d' % centro['Administrador'], 'GEN|Administrador|Usuario',
          'ACTOR|Cliente|Cliente|0|%d' % centro['Cliente'], 'GEN|Cliente|Usuario']
    for (cod, nom), dy in zip(base.APPS, (16500, 5500, -5500, -16500)):
        L += ['ACTOR|%s|%s|-30000|%d' % (nom, cod, centro['Usuario'] + dy), 'GEN|%s|Usuario' % cod]
    figs = []
    for k in todos:
        x, yy = pos[k]
        L += [base.cu(por_id[k], x, yy), 'ASOC|%s|%s' % (rol[k], k)]
        figs.append((x, yy, base.ancho(por_id[k])))
    R, (l, t, r, b) = base.rect(figs)
    # en una sola columna FIFA {3,5,7} y Banco {7,8,9} no caben juntos sin cruces: ECUD3-FIFA queda en el CU_03
    ext = []
    for k, usados in EXTERNOS.items():
        usados = [u for u in usados if (k, u) != ('Federación FIFA', 'ECUD3')]
        ext.append([sum(pos[u][1] for u in usados) // len(usados), k, usados])
    ext.sort(reverse=True)
    for i in range(len(ext) - 2, -1, -1):  # separa los actores externos hacia arriba (si no, se tapan)
        ext[i][0] = max(ext[i][0], ext[i + 1][0] + 7400)
    for y, k, usados in ext:
        L.append('ACTOR|%s|%s|%d|%d|sistema' % (k, COD_EXT[k], r + 14000, y))
        L += ['ASOC|%s|%s' % (COD_EXT[k], u) for u in usados]
    return nombre, L + R


def spec_sistema(por_id, nombre, titulo, limite, ids):
    """TicketPremium a la izquierda, los casos del sistema en arco y el incluido ECUD17 a la derecha."""
    L = ['#|%s|%s|%s – %s' % (nombre, titulo, limite, SUFIJO),
         'ACTOR|TicketPremium|TicketPremium|-46000|0|sistema']
    figs = []
    for k, (x, y) in zip(ids, base.arco(len(ids), -46000, 0, 50000, 0, paso_max=16)):
        L += [base.cu(por_id[k], x, y), 'ASOC|TicketPremium|%s' % k]
        figs.append((x, y, base.ancho(por_id[k])))
    c17 = por_id['ECUD17']
    L.append(base.cu(c17, 66000, 0)); figs.append((66000, 0, base.ancho(c17)))
    L += ['DEP|%s|ECUD17|include' % k for k in ids]
    R, _ = base.rect(figs)
    return nombre, L + R


def generar():
    C = casos()
    por_id, incluye, extiende, extendidos = base.relaciones(C)
    # BASE_UML_PG21.md sección 3: quién extiende a quién
    assert {k for k, v in extiende.items() if 'ECUD21' in v} == {'ECUD3', 'ECUD5', 'ECUD7', 'ECUD8', 'ECUD9', 'ECUD10'}
    assert {k for k, v in incluye.items() if 'ECUD16' in v} == {'ECUD%d' % i for i in range(2, 11)}
    specs = [spec_general(por_id),
             spec_sistema(por_id, 'CU_General_Federacion_FIFA_REST_Java', 'Casos de uso de la Federación FIFA', 'FEDERACIÓN FIFA', ['ECUD11', 'ECUD12']),
             spec_sistema(por_id, 'CU_General_Core_Bancario_REST_Java', 'Casos de uso del Core bancario', 'CORE BANCARIO', ['ECUD13', 'ECUD14', 'ECUD15'])]
    specs += [spec_caso(c, por_id, incluye, extiende, extendidos) for c in C]
    carpeta = AQUI / 'specs' / 'casos_uso' / 'PG21'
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
    print('PG21', len(specs), 'specs en', carpeta, '| con cruces:', malos)
    return malos


if __name__ == '__main__':
    sys.exit(1 if generar() else 0)
