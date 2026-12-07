"""Motor para generar documentos (ERS, ECUD) clonando el formato de un .docx de referencia.

Toma de la plantilla los párrafos, títulos, leyendas y tablas "de muestra" y los copia con el
texto nuevo, de modo que el resultado conserva exactamente estilos, numeración y bordes.

Contenido: lista de bloques (tuplas):
  ('h1'|'h2'|'h3'|'toc', texto)          títulos (toc = título sin número, p. ej. CONCLUSIONES)
  ('p', texto)                            párrafo normal; '**Etiqueta:** resto' pone en negrita la etiqueta
  ('li', texto) / ('li2', texto)          viñeta de nivel 1 / nivel 2
  ('tabla', leyenda, filas)               tabla con encabezado; filas[0] es el encabezado
  ('ficha', leyenda, filas)               tabla de dos columnas tipo ficha (RQF, OBJ, ACT)
  ('figura', leyenda, texto_marcador)     marcador de figura + leyenda "Ilustración N."
  ('copiar', elemento_lxml)               copia literal de un elemento de la plantilla
En las celdas, '\n' separa párrafos.
"""
import copy
import re

from docx.oxml.ns import qn

W14 = '{http://schemas.microsoft.com/office/word/2010/wordml}'


def _limpiar_ids(el):
    for e in el.iter():
        for a in (W14 + 'paraId', W14 + 'textId'):
            if a in e.attrib:
                del e.attrib[a]
    for tag in ('w:bookmarkStart', 'w:bookmarkEnd', 'w:proofErr'):
        for b in el.findall('.//' + qn(tag)):
            b.getparent().remove(b)
    return el


def texto(el):
    return ''.join(t.text or '' for t in el.iter(qn('w:t')))


def estilo(p):
    s = p.find('./' + qn('w:pPr') + '/' + qn('w:pStyle'))
    return s.get(qn('w:val')) if s is not None else None


def num(p):
    n = p.find('./' + qn('w:pPr') + '/' + qn('w:numPr'))
    if n is None:
        return None
    return (n.find(qn('w:ilvl')).get(qn('w:val')), n.find(qn('w:numId')).get(qn('w:val')))


def _run(rpr, txt, negrita=False):
    r = copy.deepcopy(rpr) if rpr is not None else None
    run = _el('w:r')
    if r is not None:
        for b in r.findall(qn('w:b')) + r.findall(qn('w:bCs')):
            # se conserva w:b w:val="0" (anula la negrita del estilo de tabla)
            if b.get(qn('w:val')) not in ('0', 'false'):
                r.remove(b)
        run.append(r)
    if negrita:
        if run.find(qn('w:rPr')) is None:
            run.insert(0, _el('w:rPr'))
        rp = run.find(qn('w:rPr'))
        rp.insert(0, _el('w:bCs'))
        rp.insert(0, _el('w:b'))
    t = _el('w:t')
    t.text = txt
    t.set('{http://www.w3.org/XML/1998/namespace}space', 'preserve')
    run.append(t)
    return run


def _el(tag):
    from docx.oxml import OxmlElement
    return OxmlElement(tag)


def poner_texto(p, txt):
    """Deja en el párrafo p solo pPr y el texto txt (conserva el formato del primer run)."""
    primer = p.find('.//' + qn('w:r'))
    rpr = primer.find(qn('w:rPr')) if primer is not None else None
    rpr = copy.deepcopy(rpr) if rpr is not None else None
    for hijo in list(p):
        if hijo.tag != qn('w:pPr'):
            p.remove(hijo)
    m = re.match(r'^\*\*(.+?)\*\*\s*(.*)$', txt, flags=re.S)
    if m:
        p.append(_run(rpr, m.group(1) + ' ', negrita=True))
        if m.group(2):
            p.append(_run(rpr, m.group(2)))
    else:
        p.append(_run(rpr, txt))
    return p


class Plantilla:
    def __init__(self, doc):
        self.doc = doc
        self.body = doc.element.body
        self.n_tabla = 0
        self.n_figura = 0
        self.muestras = {}

    # ---- muestras -------------------------------------------------------
    def muestra(self, nombre, el):
        self.muestras[nombre] = _limpiar_ids(copy.deepcopy(el))

    def _clon(self, nombre):
        return copy.deepcopy(self.muestras[nombre])

    # ---- construcción ---------------------------------------------------
    def bloque(self, b):
        tipo = b[0]
        if tipo in ('h1', 'h2', 'h3', 'toc', 'p', 'li', 'li2', 'centro'):
            return [poner_texto(self._clon(tipo), b[1])]
        if tipo == 'tabla':
            return [self.leyenda(b[1]), self.tabla(b[2], 'tabla%d' % len(b[2][0]))]
        if tipo == 'ficha':
            return [self.leyenda(b[1]), self.tabla(b[2], 'ficha')]
        if tipo == 'figura':
            marcador = poner_texto(self._clon('centro'), '[Insertar diagrama: %s]' % b[2])
            return [marcador, self.leyenda(b[1], figura=True)]
        if tipo == 'copiar':
            return [_limpiar_ids(copy.deepcopy(b[1]))]
        raise ValueError(tipo)

    def leyenda(self, titulo, figura=False):
        p = self._clon('leyenda_figura' if figura else 'leyenda_tabla')
        if figura:
            self.n_figura += 1
            n = self.n_figura
        else:
            self.n_tabla += 1
            n = self.n_tabla
        runs = p.findall(qn('w:r'))
        # resultado del campo SEQ: el run con w:t que sigue al fldChar separate
        separado = False
        for r in runs:
            fc = r.find(qn('w:fldChar'))
            if fc is not None and fc.get(qn('w:fldCharType')) == 'separate':
                separado = True
                continue
            t = r.find(qn('w:t'))
            if separado and t is not None:
                t.text = str(n)
                break
        ultimo = [r for r in runs if r.find(qn('w:t')) is not None][-1]
        ultimo.find(qn('w:t')).text = '. ' + titulo
        return p

    def tabla(self, filas, muestra):
        tbl = self._clon(muestra)
        trs = tbl.findall(qn('w:tr'))
        cab, cuerpo = trs[0], trs[1]
        for tr in trs:
            tbl.remove(tr)
        for i, fila in enumerate(filas):
            tr = copy.deepcopy(cab if i == 0 else cuerpo)
            tcs = tr.findall(qn('w:tc'))
            if len(tcs) != len(fila):
                raise ValueError('La muestra %s tiene %d columnas y la fila %d' % (muestra, len(tcs), len(fila)))
            for tc, valor in zip(tcs, fila):
                ps = tc.findall(qn('w:p'))
                base = ps[0]
                for p in ps[1:]:
                    tc.remove(p)
                partes = str(valor).split('\n')
                poner_texto(base, partes[0])
                ancla = base
                for parte in partes[1:]:
                    np_ = poner_texto(copy.deepcopy(base), parte)
                    ancla.addnext(np_)
                    ancla = np_
            tbl.append(tr)
        return tbl

    def insertar_antes(self, ref, bloques):
        for b in bloques:
            for el in self.bloque(b):
                ref.addprevious(el)


def reemplazar_textos(raiz, cambios):
    """Reemplaza texto dentro de cada w:t (no cruza runs)."""
    for t in raiz.iter(qn('w:t')):
        if t.text:
            for a, b in cambios:
                t.text = t.text.replace(a, b)


def reemplazar_en_parrafos(raiz, cambios):
    """Reemplaza texto aunque esté repartido en varios runs (párrafos sin campos)."""
    for p in raiz.iter(qn('w:p')):
        # solo los w:t propios del párrafo (no los de cuadros de texto anidados)
        ts = [t for t in p.iter(qn('w:t')) if next(t.iterancestors(qn('w:p'))) is p]
        if not ts:
            continue
        completo = ''.join(t.text or '' for t in ts)
        nuevo = completo
        for a, b in cambios:
            nuevo = nuevo.replace(a, b)
        if nuevo != completo:
            ts[0].text = nuevo
            for t in ts[1:]:
                t.text = ''


def poner_celda(tc, valor):
    """Escribe valor en la celda (\n separa párrafos) conservando el formato del primer párrafo."""
    ps = tc.findall(qn('w:p'))
    base = ps[0]
    for p in ps[1:]:
        tc.remove(p)
    partes = str(valor).split('\n')
    poner_texto(base, partes[0])
    ancla = base
    for parte in partes[1:]:
        nuevo = poner_texto(copy.deepcopy(base), parte)
        ancla.addnext(nuevo)
        ancla = nuevo


def poner_seq(p, n, titulo):
    """Actualiza una leyenda con campo SEQ: número n y texto '. titulo'."""
    runs = p.findall(qn('w:r'))
    separado = False
    for r in runs:
        fc = r.find(qn('w:fldChar'))
        if fc is not None and fc.get(qn('w:fldCharType')) == 'separate':
            separado = True
            continue
        t = r.find(qn('w:t'))
        if separado and t is not None:
            t.text = str(n)
            break
    con_texto = [r for r in runs if r.find(qn('w:t')) is not None]
    con_texto[-1].find(qn('w:t')).text = '. ' + titulo
    for r in con_texto[1:-1]:
        if r.find(qn('w:t')).text not in (str(n),):
            r.find(qn('w:t')).text = ''
    return p


# PNG de los diagramas de casos de uso (powerdesigner/gen_cu_tg2.sh los deja ahí); si falta uno, queda el marcador
from pathlib import Path  # noqa: E402
REVISION = {'SOAP': Path(__file__).resolve().parents[1] / 'powerdesigner/tmp/revision/TG21',
            'REST': Path(__file__).resolve().parents[1] / 'powerdesigner/tmp/revision/TG23'}


def poner_imagen(doc, p, png, ancho_cm, alto_cm):
    """Deja en el párrafo p (elemento lxml) solo la imagen png, dentro de ancho_cm x alto_cm y con su proporción.
    Devuelve False si el PNG no existe."""
    from docx.image.image import Image
    from docx.shared import Cm
    from docx.text.paragraph import Paragraph
    if not png.is_file():
        return False
    for hijo in list(p):
        if hijo.tag != qn('w:pPr'):
            p.remove(hijo)
    im = Image.from_file(str(png))
    escala = min(Cm(ancho_cm) / im.px_width, Cm(alto_cm) / im.px_height)
    Paragraph(p, doc._body).add_run().add_picture(str(png), width=int(im.px_width * escala),
                                                   height=int(im.px_height * escala))
    return True
