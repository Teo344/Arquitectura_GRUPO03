# -*- coding: utf-8 -*-
"""Genera un manual TG.2.x tomando OTRO manual ya entregado como plantilla.

Uso: python build_desde_manual.py <plantilla.docx> <salida.docx> <modulo de contenidos/>

Conserva de la plantilla la portada, los tres índices, los estilos, el pie de página y las
capturas que el módulo reutiliza (Doc.reusar_ con el rId de la plantilla). Borra el cuerpo desde
el Título 1 "INTRODUCCIÓN" y pone el que arma construir(doc) del módulo (docxlib_tg2.Doc).
El módulo puede definir PORTADA = [(texto viejo, texto nuevo), ...] para la portada.
Los índices se actualizan después con actualizar_indices.ps1 (Word).
"""
import importlib, os, re, shutil, sys, tempfile, zipfile
from lxml import etree

sys.stdout.reconfigure(encoding='utf-8')
BASE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, BASE)
sys.path.insert(0, os.path.join(BASE, 'contenidos'))
from docxlib_tg2 import Doc  # noqa: E402

if len(sys.argv) < 4:
    sys.exit(__doc__)
PLANTILLA, SALIDA = os.path.abspath(sys.argv[1]), os.path.abspath(sys.argv[2])
modulo = importlib.import_module(sys.argv[3].removesuffix('.py'))

W = 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'
R = 'http://schemas.openxmlformats.org/officeDocument/2006/relationships'
WP = 'http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing'
A = 'http://schemas.openxmlformats.org/drawingml/2006/main'
q = lambda n: '{%s}%s' % (W, n)

TRABAJO = tempfile.mkdtemp(prefix='manual_tg2_')
with zipfile.ZipFile(PLANTILLA) as z:
    z.extractall(TRABAJO)
ruta_doc = os.path.join(TRABAJO, 'word', 'document.xml')
arbol = etree.parse(ruta_doc)
body = arbol.getroot().find(q('body'))

# Tamaño de cada captura de la plantilla (rId -> cx, cy) para reutilizarla igual
extensiones = {}
for inline in body.iter('{%s}inline' % WP):
    blip = inline.find('.//{%s}blip' % A)
    ext = inline.find('{%s}extent' % WP)
    if blip is not None and ext is not None:
        extensiones.setdefault(blip.get('{%s}embed' % R), (int(ext.get('cx')), int(ext.get('cy'))))


def estilo(p):
    s = p.find(f'{q("pPr")}/{q("pStyle")}')
    return s.get(q('val')) if s is not None else ''


hijos = list(body)
inicio = next(i for i, k in enumerate(hijos)
              if k.tag == q('p') and estilo(k) == 'Ttulo1' and ''.join(k.itertext()).strip() == 'INTRODUCCIÓN')
for k in hijos[inicio:-1]:
    body.remove(k)

for viejo, nuevo in getattr(modulo, 'PORTADA', []):
    for nodo in body.iter(q('t')):
        if nodo.text and viejo in nodo.text:
            nodo.text = nodo.text.replace(viejo, nuevo)

doc = Doc()
doc.extensiones = extensiones
modulo.construir(doc)
ns = ' '.join(f'xmlns:{p}="{u}"' for p, u in arbol.getroot().nsmap.items() if p)
envoltorio = etree.fromstring(f'<w:body {ns}>{doc.xml()}</w:body>')
sect = body[-1]
for k in list(envoltorio):
    sect.addprevious(k)
arbol.write(ruta_doc, xml_declaration=True, encoding='UTF-8', standalone=True)

# Quitar imágenes de la plantilla que ya no se usan
texto = open(ruta_doc, encoding='utf-8').read()
usados = set(re.findall(r'r:(?:embed|id|link)="(rId\d+)"', texto))
ruta_rels = os.path.join(TRABAJO, 'word', '_rels', 'document.xml.rels')
rels = etree.parse(ruta_rels)
borradas = 0
for rel in list(rels.getroot()):
    tipo = rel.get('Type').rsplit('/', 1)[-1]
    if tipo in ('image', 'hyperlink') and rel.get('Id') not in usados:
        if tipo == 'image':
            destino = os.path.join(TRABAJO, 'word', rel.get('Target'))
            if os.path.exists(destino):
                os.remove(destino)
            borradas += 1
        rels.getroot().remove(rel)
# Agregar las imágenes nuevas (Doc.imagen_) a word/media y a las relaciones
REL = 'http://schemas.openxmlformats.org/package/2006/relationships'
ruta_ct = os.path.join(TRABAJO, '[Content_Types].xml')
ct = open(ruta_ct, encoding='utf-8').read()
for i, (rid, ruta) in enumerate(doc.nuevas, 1):
    ext = os.path.splitext(ruta)[1].lower().lstrip('.')
    destino = f'media/nueva{i}.{ext}'
    shutil.copyfile(ruta, os.path.join(TRABAJO, 'word', destino))
    etree.SubElement(rels.getroot(), '{%s}Relationship' % REL, Id=rid, Target=destino,
                     Type='http://schemas.openxmlformats.org/officeDocument/2006/relationships/image')
    if f'Extension="{ext}"' not in ct:
        mime = 'image/jpeg' if ext in ('jpg', 'jpeg') else f'image/{ext}'
        ct = ct.replace('<Default ', f'<Default Extension="{ext}" ContentType="{mime}"/><Default ', 1)
open(ruta_ct, 'w', encoding='utf-8').write(ct)
rels.write(ruta_rels, xml_declaration=True, encoding='UTF-8', standalone=True)

# Word actualiza los campos (índices y SEQ) al abrir; actualizar_indices.ps1 lo quita después
ruta_set = os.path.join(TRABAJO, 'word', 'settings.xml')
s = open(ruta_set, encoding='utf-8').read()
if 'w:updateFields' not in s:
    m = re.search(r'<w:(hdrShapeDefaults|footnotePr|endnotePr|compat|docVars|rsids)\b', s)
    s = s[:m.start()] + '<w:updateFields w:val="true"/>' + s[m.start():]
    open(ruta_set, 'w', encoding='utf-8').write(s)

if os.path.exists(SALIDA):
    os.remove(SALIDA)
with zipfile.ZipFile(SALIDA, 'w', zipfile.ZIP_DEFLATED) as z:
    z.write(os.path.join(TRABAJO, '[Content_Types].xml'), '[Content_Types].xml')
    for carpeta, _, archivos in os.walk(TRABAJO):
        for a in archivos:
            completo = os.path.join(carpeta, a)
            rel = os.path.relpath(completo, TRABAJO).replace('\\', '/')
            if rel != '[Content_Types].xml':
                z.write(completo, rel)
shutil.rmtree(TRABAJO, ignore_errors=True)
faltan = [r for r in doc.reusadas if r not in extensiones]
print('OK', SALIDA, '| figuras:', doc.figura, '(reutilizadas', len(doc.reusadas), ', nuevas', len(doc.nuevas), ') | tablas:', doc.tabla,
      '| imágenes quitadas:', borradas, '| rId sin imagen:', faltan)
