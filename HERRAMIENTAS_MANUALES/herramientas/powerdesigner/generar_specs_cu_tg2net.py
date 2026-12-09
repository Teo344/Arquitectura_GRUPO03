"""Genera specs/casos_uso/<TG22|TG24>/*.txt (UTF-8) para cu_detalle.vbs: los casos de uso de EurekaBank v2 .NET con BDD
en la nube (TG.2.2 SOAP y TG.2.4 REST).

Gemelo de generar_specs_cu_tg2.py (Java). Los casos, los actores y las relaciones <<include>>/<<extend>> se leen del
código que genera el ECUD .NET (uml_tg2/ecud_tg2net.py), así diagrama y documento no se desalinean:
- CU_General_EurekaBank_<SOAP|REST>_DotNet_Nube: actor abstracto Usuario, que especializan Administrador, Cajero,
  Cliente y las 4 aplicaciones; casos ECUD1-ECUD23; Frankfurter y OSRM como <<sistema>>.
  Los casos de dos roles quedan entre los grupos de esos roles: ECUD7 (Cajero y Cliente) en la columna, entre los dos,
  y los cuatro de Cliente y Administrador (dueño del comercio) en una fila horizontal entre los dos actores, para que
  sus líneas lleguen por arriba y por abajo y no se crucen.
- CU_General_Plataforma_Nube_<SOAP|REST>_DotNet: Operador de la nube con ECUD_RC01-RC08 y el extendido RC09.
- Un diagrama por ECUD (los 45), con el nombre que el ECUD pide en su marcador.
Cada spec se valida con verificar_cruces_cu.py (ninguna línea atraviesa otra figura) y, además, aquí se comprueba que
ninguna línea corte a otra.

uso: python -X utf8 generar_specs_cu_tg2net.py            (TG22 y TG24)
"""
import itertools
import sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
sys.path.insert(0, str(AQUI.parent / 'uml_tg2'))
import generar_specs_cu_tg2 as J  # noqa: E402
from ecud_tg2net import casos, diagrama  # noqa: E402
from verificar_cruces_cu import problemas  # noqa: E402

ESTILOS = {'TG22': ('SOAP', 'SOAP .NET BDD NUBE'), 'TG24': ('REST', 'REST .NET BDD NUBE')}
J.EXTERNOS = {'Frankfurter': ['ECUD9', 'ECUD10', 'ECUD27'], 'OSRM': ['ECUD12', 'ECUD13', 'ECUD27']}
codigo, ancho, cu, rect, arco = J.codigo, J.ancho, J.cu, J.rect, J.arco
ROLES = ('Administrador', 'Cajero', 'Cliente')


def actores(c):
    a = c['actor']
    if a.startswith('Operador'):
        return [('Operador', 'Operador de la nube')]
    return [(k, k) for k in ROLES if k in a]


J.actores = actores
J.diagrama = diagrama


def relaciones(C):
    por_id = {c['id']: c for c in C}
    extendidos = {c['id'] for c in C if c['grupo'] == 'extendidos'} | {'ECUD_RC09'}
    incluye, extiende = {}, {}
    for c in C:
        incluye[c['id']] = [k for k in J.ID.findall(c['inc']) if k in por_id]
        if c['id'] not in extendidos:
            extiende[c['id']] = [k for k in dict.fromkeys(J.ID.findall(c['ext'])) if k in extendidos]
    return por_id, incluye, extiende, extendidos


def spec_caso(c, por_id, incluye, extiende, extendidos, sufijo, r_izq=56000, r_der=None, sep_der=None, sep_izq=8000):
    """Como en Java (generar_specs_cu_tg2.spec_caso), con hasta tres roles a la izquierda y separaciones ajustables:
    mejor_caso() prueba varias hasta que ninguna línea atraviese otra figura."""
    ident = c['id']
    L = ['#|%s|Caso de uso %s|%s: %s – %s' % (diagrama(ident, c['nombre']), c['nombre'], ident,
                                              c['nombre'].upper(), sufijo)]
    figs = [(0, 0, ancho(c))]
    L.append(cu(c, 0, 0))
    deps = []
    if ident in extendidos:
        izq = [(k, 'extend_de') for k, exts in extiende.items() if ident in exts]
        der = []
    else:
        izq = [(k, 'incluido_por') for k, inc in incluye.items() if ident in inc] if c['grupo'] == 'incluidos' else []
        der = [(k, 'include') for k in incluye[ident]] + [(k, 'extend') for k in extiende[ident]]
    if len(izq) > 9:
        pi = J.columna_curva(len(izq), -1, 130000 if len(izq) > 13 else 95000, sep=sep_izq)
    else:
        pi = arco(len(izq), 0, 0, r_izq, 180)
    for (k, tipo), (x, y) in zip(izq, pi):
        L.append(cu(por_id[k], x, y)); figs.append((x, y, ancho(por_id[k])))
        deps.append('DEP|%s|%s|extend' % (codigo(ident), codigo(k)) if tipo == 'extend_de'
                    else 'DEP|%s|%s|include' % (codigo(k), codigo(ident)))
    if sep_der:
        pd = J.columna_curva(len(der), 1, r_der, sep=sep_der)
    else:
        pd = arco(len(der), 0, 0, r_der or (54000 if len(der) > 3 else 48000), 0, paso_max=17)
    for (k, tipo), (x, y) in zip(der, pd):
        L.append(cu(por_id[k], x, y)); figs.append((x, y, ancho(por_id[k])))
        deps.append('DEP|%s|%s|include' % (codigo(ident), codigo(k)) if tipo == 'include'
                    else 'DEP|%s|%s|extend' % (codigo(k), codigo(ident)))
    L += deps
    acts = actores(c) if not izq and ident not in extendidos and c['actor'] != 'Sistema' else []
    ys = {1: [0], 2: [10000, -10000], 3: [14000, 0, -14000]}.get(len(acts), [])
    for (cod, nom), y in zip(acts, ys):
        L += ['ACTOR|%s|%s|-42000|%d' % (nom, cod, y), 'ASOC|%s|%s' % (cod, codigo(ident))]
    R, (l, t, r, b) = rect(figs, 4000)
    ext = [k for k, usados in J.EXTERNOS.items() if ident in usados]
    for i, k in enumerate(ext):
        x, y = (0, t + 8000) if len(ext) == 1 else (r + 14000, 14000 if i == 0 else -14000)
        L += ['ACTOR|%s|%s|%d|%d|sistema' % (k, k, x, y), 'ASOC|%s|%s' % (k, codigo(ident))]
    return diagrama(ident, c['nombre']), L + R


def limpio(L):
    tmp = AQUI / 'tmp' / 'spec_prueba_net.txt'
    tmp.parent.mkdir(exist_ok=True)
    tmp.write_text('\n'.join(L) + '\n', encoding='utf8')
    return problemas(str(tmp)) + cruces_lineas(L)


def mejor_caso(c, *rel, sufijo):
    opciones = [{}] + [dict(r_der=r, sep_der=sd) for sd in (7000, 8000, 9000) for r in (70000, 90000, 120000)] +                [dict(r_izq=ri, sep_izq=si) for ri in (56000, 70000) for si in (8000, 9000, 10000)]
    for o in opciones:
        n, L = spec_caso(c, *rel, sufijo, **o)
        if not limpio(L):
            return n, L
    return spec_caso(c, *rel, sufijo)


# ---- Diagrama general --------------------------------------------------------------------------
COLUMNA = [  # (actor dueño del bloque, casos) de arriba hacia abajo en la columna de casos
    ('Usuario', ['ECUD1', 'ECUD2', 'ECUD3', 'ECUD4', 'ECUD11', 'ECUD12', 'ECUD13', 'ECUD9']),
    ('Cajero', ['ECUD5', 'ECUD6']),
    ('Cajero+Cliente', ['ECUD7']),
    ('Cliente', ['ECUD10', 'ECUD8', 'ECUD18', 'ECUD19', 'ECUD22']),
]
FILA = ['ECUD17', 'ECUD20', 'ECUD23', 'ECUD21']          # Cliente (dueño) y Administrador
ADMIN = ['ECUD14', 'ECUD15', 'ECUD16']
APPS = J.APPS


def _segmentos(L):
    pos = {}
    for l in L:
        p = l.split('|')
        if p[0] in ('CU', 'ACTOR'):
            pos[p[2]] = (int(p[3]), int(p[4]))
    segs = []
    for l in L:
        p = l.split('|')
        if p[0] in ('ASOC', 'DEP', 'GEN'):
            segs.append((p[1], p[2], pos[p[1]], pos[p[2]]))
    return segs


def cruces_lineas(L):
    """Pares de líneas que se cortan (sin contar las que comparten un extremo)."""
    def lado(a, b, c):
        return (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0])
    out = []
    for (o1, d1, a, b), (o2, d2, c, d) in itertools.combinations(_segmentos(L), 2):
        if {o1, d1} & {o2, d2}:
            continue
        if lado(a, b, c) * lado(a, b, d) < 0 and lado(c, d, a) * lado(c, d, b) < 0:
            out.append('%s-%s corta %s-%s' % (o1, d1, o2, d2))
    return out


def spec_general(C, por_id, estilo, sufijo, x_casos=75000, sep=7400, hueco=5000, gap_fila=20000, x_usuario=-16000, desp_fila=20000):
    nombre = 'CU_General_EurekaBank_%s_DotNet_Nube' % estilo
    L = ['#|%s|Casos de uso generales de EurekaBank|EUREKABANK – %s' % (nombre, sufijo)]
    todos = [k for _, ks in COLUMNA for k in ks] + FILA + ADMIN
    assert sorted(todos) == sorted(c['id'] for c in C if c['grupo'] in ('anteriores', 'nuevas'))
    roles = {c['id']: {k for k, _ in actores(c)} for c in C if c['id'] in todos}
    esperado = {'Usuario': set(ROLES), 'Cajero': {'Cajero'}, 'Cajero+Cliente': {'Cajero', 'Cliente'},
                'Cliente': {'Cliente'}}
    for blk, ks in COLUMNA:
        assert all(roles[k] == esperado[blk] for k in ks), blk
    assert all(roles[k] == {'Cliente', 'Administrador'} for k in FILA)
    assert all(roles[k] == {'Administrador'} for k in ADMIN)

    pos, y, centro = {}, 0, {}
    for blk, ks in COLUMNA:
        ys = []
        for k in ks:
            pos[k] = (x_casos, y); ys.append(y); y -= sep
        centro[blk] = (ys[0] + ys[-1]) // 2
        y -= hueco
    y_fila = y - gap_fila + sep + hueco
    paso = 36000
    x0 = x_casos - paso * (len(FILA) - 1) / 2 + desp_fila
    for i, k in enumerate(FILA):
        pos[k] = (int(x0 + paso * i), y_fila)
    y = y_fila - gap_fila
    ys = []
    for k in ADMIN:
        pos[k] = (x_casos, y); ys.append(y); y -= sep
    centro['Administrador'] = (ys[0] + ys[-1]) // 2
    centro['Cajero'] = (pos['ECUD5'][1] + pos['ECUD7'][1]) // 2
    centro['Cliente'] = (pos['ECUD7'][1] + pos[COLUMNA[-1][1][-1]][1]) // 2
    ys_all = [p[1] for p in pos.values()]
    mitad = (max(ys_all) + min(ys_all)) // 2
    pos = {k: (x, yy - mitad) for k, (x, yy) in pos.items()}
    centro = {k: v - mitad for k, v in centro.items()}

    L += ['ACTOR|Usuario|Usuario|%d|%d' % (x_usuario, centro['Usuario'])]
    for r in ROLES:
        L += ['ACTOR|%s|%s|0|%d' % (r, r, centro[r]), 'GEN|%s|Usuario' % r]
    for (cod, nom), dy in zip(APPS, (16500, 5500, -5500, -16500)):
        L += ['ACTOR|%s|%s|%d|%d' % (nom, cod, x_usuario - 30000, centro['Usuario'] + dy), 'GEN|%s|Usuario' % cod]
    figs = []
    asoc = {k: ('Usuario',) if roles[k] == set(ROLES) else tuple(sorted(roles[k])) for k in todos}
    for k in todos:
        c = por_id[k]; x, yy = pos[k]
        L.append(cu(c, x, yy))
        L += ['ASOC|%s|%s' % (a, k) for a in asoc[k]]
        figs.append((x, yy, ancho(c)))
    R, (l, t, r, b) = rect(figs)
    for k, usados in J.EXTERNOS.items():
        ys = [pos[u][1] for u in usados if u in pos]
        L += ['ACTOR|%s|%s|%d|%d|sistema' % (k, k, r + 14000, sum(ys) // len(ys))]
        L += ['ASOC|%s|%s' % (k, u) for u in usados if u in pos]
    return nombre, L + R


def spec_plataforma(C, por_id, extiende, incluye, estilo, sufijo, radio=52000, paso=14, x9=70000):
    nombre = 'CU_General_Plataforma_Nube_%s_DotNet' % estilo
    L = ['#|%s|Casos de uso de la plataforma en la nube|PLATAFORMA AWS – %s' % (nombre, sufijo),
         'ACTOR|Operador de la nube|Operador|-46000|0']
    rc = ['ECUD_RC0%d' % i for i in range(1, 9)]
    figs = []
    for k, (x, y) in zip(rc, arco(len(rc), -46000, 0, radio, 0, paso_max=paso)):
        L += [cu(por_id[k], x, y), 'ASOC|Operador|%s' % codigo(k)]
        figs.append((x, y, ancho(por_id[k])))
    c9 = por_id['ECUD_RC09']
    L.append(cu(c9, x9, 0)); figs.append((x9, 0, ancho(c9)))
    L += ['DEP|RC09|%s|extend' % codigo(k) for k in rc if 'ECUD_RC09' in extiende[k]]
    L += ['DEP|%s|%s|include' % (codigo(k), codigo(i)) for k in rc for i in incluye[k] if i.startswith('ECUD_RC')]
    R, _ = rect(figs)
    return nombre, L + R


def mejor_general(C, por_id, estilo, sufijo):
    """Prueba separaciones hasta que no haya figuras atravesadas ni líneas cortadas."""
    ultimo = None
    for desp, gap, xu, hueco in itertools.product((0, 10000, 20000), (24000, 28000, 32000, 36000),
                                                  (-16000, -20000, -12000), (5000, 7000)):
        n, L = spec_general(C, por_id, estilo, sufijo, gap_fila=gap, x_usuario=xu, hueco=hueco, desp_fila=desp)
        p = limpio(L)
        if not p:
            return n, L
        if ultimo is None or len(p) < len(ultimo[2]):
            ultimo = (n, L, p)
    return ultimo[0], ultimo[1]


def generar(clave):
    estilo, sufijo = ESTILOS[clave]
    C = casos(estilo)
    por_id, incluye, extiende, extendidos = relaciones(C)
    plat = None
    for radio, paso, x9 in itertools.product((52000, 60000, 70000), (14, 16, 18), (70000, 90000, 110000)):
        plat = spec_plataforma(C, por_id, extiende, incluye, estilo, sufijo, radio, paso, x9)
        if not limpio(plat[1]):
            break
    specs = [mejor_general(C, por_id, estilo, sufijo), plat]
    specs += [mejor_caso(c, por_id, incluye, extiende, extendidos, sufijo=sufijo) for c in C]
    carpeta = AQUI / 'specs' / 'casos_uso' / clave
    carpeta.mkdir(parents=True, exist_ok=True)
    for f in carpeta.glob('*.txt'):
        f.unlink()
    malos = 0
    for i, (nombre, lineas) in enumerate(specs):
        ruta = carpeta / ('%02d_%s.txt' % (i, nombre))
        ruta.write_text('\n'.join(lineas) + '\n', encoding='utf8')
        p = problemas(str(ruta)) + cruces_lineas(lineas)
        if p:
            malos += 1
            print('MAL', ruta.name, '; '.join(p))
    print(clave, len(specs), 'specs en', carpeta, '| con cruces:', malos)
    return malos


if __name__ == '__main__':
    sys.exit(1 if sum(generar(k) for k in ESTILOS) else 0)
