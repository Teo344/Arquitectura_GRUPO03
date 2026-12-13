# -*- coding: utf-8 -*-
"""Formato del cuerpo de los manuales de EurekaBank v2 (TG.2.x).

Replica el XML del manual de TG.2.1 (MANUAL_EUREKA_SOAP_JAVA_BDDNUBE_GR03.docx), que hizo el
equipo a mano: títulos en azul 1F3864, "Paso N" sin título, leyendas con campos SEQ, código en
tablas de una celda (estilo a9) y capturas centradas. build_desde_manual.py lo usa con ese
manual como plantilla, de modo que la portada, los índices y los estilos son los mismos.
"""
import re
from xml.sax.saxutils import escape

AZUL = '1F3864'
RPR = ('<w:rFonts w:eastAsia="Calibri"/><w:b w:val="0"/><w:bCs w:val="0"/>'
       '<w:sz w:val="22"/><w:szCs w:val="22"/>')
RPR_CAP = '<w:rFonts w:ascii="Arial" w:hAnsi="Arial" w:cs="Arial"/><w:color w:val="auto"/>'
RPR_CAP_I = '<w:rFonts w:ascii="Arial" w:hAnsi="Arial" w:cs="Arial"/><w:i/><w:iCs/><w:color w:val="auto"/>'
RPR_CODE = ('<w:rFonts w:ascii="Calibri" w:eastAsia="Calibri" w:hAnsi="Calibri" w:cs="Calibri"/>'
            '<w:b w:val="0"/><w:bCs w:val="0"/><w:color w:val="4F81BD"/><w:sz w:val="22"/><w:szCs w:val="22"/>'
            '<w:lang w:val="en-US"/>')
BORDES = ('<w:tblBorders>' + ''.join(
    f'<w:{s} w:val="single" w:sz="8" w:space="0" w:color="000000"/>'
    for s in ('top', 'left', 'bottom', 'right', 'insideH', 'insideV')) + '</w:tblBorders>')
ANCHO = 8504


def t(texto):
    return f'<w:t xml:space="preserve">{escape(texto)}</w:t>'


def runs(texto, rpr=RPR):
    """Texto con **negrita** y `código` (cursiva)."""
    out, i = [], 0
    for m in re.finditer(r'\*\*(.+?)\*\*|`(.+?)`', texto):
        if m.start() > i:
            out.append(f'<w:r><w:rPr>{rpr}</w:rPr>{t(texto[i:m.start()])}</w:r>')
        if m.group(1) is not None:
            neg = rpr.replace('<w:b w:val="0"/><w:bCs w:val="0"/>', '<w:b/><w:bCs/>')
            out.append(f'<w:r><w:rPr>{neg}</w:rPr>{t(m.group(1))}</w:r>')
        else:
            out.append(f'<w:r><w:rPr>{rpr}<w:i/><w:iCs/></w:rPr>{t(m.group(2))}</w:r>')
        i = m.end()
    if i < len(texto):
        out.append(f'<w:r><w:rPr>{rpr}</w:rPr>{t(texto[i:])}</w:r>')
    return ''.join(out)


def _seq(nombre, numero, rpr):
    return (f'<w:r><w:rPr>{rpr}</w:rPr><w:fldChar w:fldCharType="begin"/></w:r>'
            f'<w:r><w:rPr>{rpr}</w:rPr><w:instrText xml:space="preserve"> SEQ {nombre} \\* ARABIC </w:instrText></w:r>'
            f'<w:r><w:rPr>{rpr}</w:rPr><w:fldChar w:fldCharType="separate"/></w:r>'
            f'<w:r><w:rPr>{rpr.replace("<w:color", "<w:noProof/><w:color")}</w:rPr><w:t>{numero}</w:t></w:r>'
            f'<w:r><w:rPr>{rpr}</w:rPr><w:fldChar w:fldCharType="end"/></w:r>')


class Doc:
    def __init__(self):
        self.partes = []
        self.figura = 0
        self.tabla = 0
        self.paso = 0
        self.reusadas = []          # rId de la plantilla que se usan
        self.extensiones = {}       # rId -> (cx, cy), lo llena build_desde_manual.py
        self.nuevas = []            # (rId, ruta) de imágenes nuevas que build_desde_manual.py agrega
        self._docpr = 5000

    def add(self, xml):
        self.partes.append(xml)

    # ---------------------------------------------------------------- títulos
    def h1(self, texto):
        rpr = f'<w:rFonts w:eastAsia="Calibri"/><w:color w:val="{AZUL}"/><w:sz w:val="40"/><w:szCs w:val="40"/>'
        self.add('<w:p><w:pPr><w:pStyle w:val="Ttulo1"/><w:numPr><w:ilvl w:val="0"/><w:numId w:val="5"/></w:numPr>'
                 '<w:spacing w:before="120" w:after="120" w:line="240" w:lineRule="auto"/><w:jc w:val="left"/>'
                 f'<w:rPr>{rpr}</w:rPr></w:pPr>'
                 f'<w:r><w:rPr>{rpr.replace("<w:color", "<w:b/><w:bCs/><w:color")}</w:rPr>{t(texto)}</w:r></w:p>')

    def h2(self, texto):
        self.paso = 0
        rpr = f'<w:rFonts w:eastAsia="Calibri"/><w:color w:val="{AZUL}"/><w:sz w:val="36"/><w:szCs w:val="36"/>'
        self.add('<w:p><w:pPr><w:pStyle w:val="Ttulo2"/><w:numPr><w:ilvl w:val="1"/><w:numId w:val="5"/></w:numPr>'
                 '<w:spacing w:before="120" w:after="120" w:line="240" w:lineRule="auto"/><w:jc w:val="both"/>'
                 f'<w:rPr>{rpr}</w:rPr></w:pPr><w:r><w:rPr>{rpr}</w:rPr>{t(texto)}</w:r></w:p>')

    def paso_(self):
        self.paso += 1
        rpr = f'<w:rFonts w:eastAsia="Calibri"/><w:color w:val="{AZUL}"/>'
        self.add('<w:p><w:pPr><w:pStyle w:val="Ttulo3"/><w:numPr><w:ilvl w:val="2"/><w:numId w:val="5"/></w:numPr>'
                 f'<w:rPr>{rpr}</w:rPr></w:pPr><w:r><w:rPr>{rpr}</w:rPr>{t(f"Paso {self.paso}")}</w:r></w:p>')

    # ---------------------------------------------------------------- texto
    def p(self, texto):
        self.add('<w:p><w:pPr><w:spacing w:after="160" w:line="259" w:lineRule="auto"/><w:jc w:val="both"/>'
                 f'<w:rPr>{RPR}</w:rPr></w:pPr>{runs(texto)}</w:p>')

    def vineta(self, texto, num=8):
        """num 8: viñetas del cuerpo; 4: objetivos específicos; 11: recomendaciones."""
        esp = '<w:spacing w:line="276" w:lineRule="auto"/>' if num == 11 else '<w:spacing w:line="240" w:lineRule="auto"/>'
        self.add(f'<w:p><w:pPr><w:pStyle w:val="Prrafodelista"/><w:numPr><w:ilvl w:val="0"/><w:numId w:val="{num}"/></w:numPr>'
                 f'{esp}<w:jc w:val="both"/><w:rPr>{RPR}</w:rPr></w:pPr>{runs(texto)}</w:p>')

    def conclusion(self, texto):
        self.add('<w:p><w:pPr><w:spacing w:line="276" w:lineRule="auto"/><w:ind w:left="360"/><w:jc w:val="both"/>'
                 f'<w:rPr>{RPR}</w:rPr></w:pPr>{runs(texto)}</w:p>')

    def referencia(self, texto):
        rpr = RPR + '<w:lang w:val="en-US"/>'
        self.add('<w:p><w:pPr><w:pStyle w:val="Prrafodelista"/><w:numPr><w:ilvl w:val="0"/><w:numId w:val="7"/></w:numPr>'
                 '<w:spacing w:after="200" w:line="276" w:lineRule="auto"/>'
                 f'<w:rPr>{rpr}</w:rPr></w:pPr><w:r><w:rPr>{rpr}</w:rPr>{t(texto)}</w:r></w:p>')

    def vacio(self):
        self.add(f'<w:p><w:pPr><w:spacing w:line="240" w:lineRule="auto"/><w:rPr>{RPR}</w:rPr></w:pPr></w:p>')

    # ---------------------------------------------------------------- figuras
    def _leyenda_figura(self, titulo):
        self.figura += 1
        self.add(f'<w:p><w:pPr><w:pStyle w:val="Ttulo4"/><w:keepNext/><w:rPr>{RPR_CAP}</w:rPr></w:pPr>'
                 f'<w:r><w:rPr>{RPR_CAP}</w:rPr><w:t xml:space="preserve">Figura </w:t></w:r>'
                 + _seq('Figura', self.figura, RPR_CAP) +
                 f'<w:r><w:rPr>{RPR_CAP}</w:rPr><w:br/></w:r><w:r><w:rPr>{RPR_CAP}</w:rPr>{t(titulo)}</w:r></w:p>')

    def figura_(self, titulo, captura):
        """Leyenda + recuadro gris punteado donde el equipo pega la captura."""
        self._leyenda_figura(titulo)
        borde = ''.join(f'<w:{s} w:val="dashed" w:sz="6" w:space="8" w:color="7F7F7F"/>' for s in ('top', 'left', 'bottom', 'right'))
        rpr = ('<w:rFonts w:eastAsia="Calibri"/><w:b w:val="0"/><w:bCs w:val="0"/><w:i/><w:iCs/>'
               '<w:color w:val="7F7F7F"/><w:sz w:val="20"/><w:szCs w:val="20"/>')
        self.add(f'<w:p><w:pPr><w:pBdr>{borde}</w:pBdr><w:shd w:val="clear" w:color="auto" w:fill="F2F2F2"/>'
                 '<w:spacing w:before="240" w:after="360" w:line="259" w:lineRule="auto"/><w:ind w:left="567" w:right="567"/>'
                 f'<w:jc w:val="center"/><w:rPr>{rpr}</w:rPr></w:pPr>'
                 f'<w:r><w:rPr>{rpr}</w:rPr><w:br/>{t("[Insertar captura: " + captura + "]")}<w:br/></w:r></w:p>')

    def imagen_(self, titulo, ruta, ancho=5400000, alto_max=6120000):
        """Leyenda + una imagen nueva desde disco (EMU; 5400000 = 15 cm, el ancho del texto; alto máximo 17 cm)."""
        from PIL import Image
        w, h = Image.open(ruta).size
        if ancho * h / w > alto_max:
            ancho = round(alto_max * w / h)
        rid = f'rIdNueva{len(self.nuevas) + 1}'
        self.nuevas.append((rid, ruta))
        self.extensiones[rid] = (ancho, round(ancho * h / w))
        self.reusar_(titulo, rid, contar=False)

    def reusar_(self, titulo, rid, contar=True):
        """Leyenda + una captura del manual plantilla (misma pantalla en SOAP y en REST)."""
        self._leyenda_figura(titulo)
        if contar:
            self.reusadas.append(rid)
        self._docpr += 1
        n = self._docpr
        cx, cy = self.extensiones[rid]
        A = 'http://schemas.openxmlformats.org/drawingml/2006/main'
        PIC = 'http://schemas.openxmlformats.org/drawingml/2006/picture'
        self.add('<w:p><w:pPr><w:jc w:val="center"/><w:rPr><w:rFonts w:eastAsia="Calibri"/></w:rPr></w:pPr>'
                 f'<w:r><w:rPr><w:rFonts w:eastAsia="Calibri"/><w:noProof/></w:rPr><w:drawing>'
                 f'<wp:inline distT="0" distB="0" distL="0" distR="0"><wp:extent cx="{cx}" cy="{cy}"/>'
                 f'<wp:docPr id="{n}" name="Imagen {n}"/><wp:cNvGraphicFramePr>'
                 f'<a:graphicFrameLocks xmlns:a="{A}" noChangeAspect="1"/></wp:cNvGraphicFramePr>'
                 f'<a:graphic xmlns:a="{A}"><a:graphicData uri="{PIC}"><pic:pic xmlns:pic="{PIC}">'
                 f'<pic:nvPicPr><pic:cNvPr id="{n}" name="Imagen {n}"/><pic:cNvPicPr><a:picLocks noChangeAspect="1"/></pic:cNvPicPr></pic:nvPicPr>'
                 f'<pic:blipFill><a:blip r:embed="{rid}"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>'
                 f'<pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="{cx}" cy="{cy}"/></a:xfrm>'
                 '<a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr></pic:pic></a:graphicData></a:graphic>'
                 '</wp:inline></w:drawing></w:r></w:p>')

    # ---------------------------------------------------------------- tablas
    def leyenda_tabla(self, titulo):
        self.tabla += 1
        self.add(f'<w:p><w:pPr><w:pStyle w:val="Ttulo5"/><w:keepNext/><w:spacing w:line="240" w:lineRule="auto"/>'
                 f'<w:rPr>{RPR_CAP}</w:rPr></w:pPr>'
                 f'<w:r><w:rPr>{RPR_CAP_I}</w:rPr><w:t xml:space="preserve">Tabla </w:t></w:r>'
                 + _seq('Tabla', self.tabla, RPR_CAP_I) +
                 f'<w:r><w:rPr>{RPR_CAP_I}</w:rPr><w:br/></w:r><w:r><w:rPr>{RPR_CAP}</w:rPr>{t(titulo)}</w:r></w:p>')

    def _tras_tabla(self):
        self.add('<w:p><w:pPr><w:spacing w:before="120" w:line="276" w:lineRule="auto"/><w:ind w:left="720"/>'
                 f'<w:jc w:val="both"/><w:rPr>{RPR}</w:rPr></w:pPr></w:p>')

    def codigo(self, titulo, texto):
        self.leyenda_tabla(titulo)
        lineas = texto.replace('\r\n', '\n').replace('\t', '    ').lstrip('﻿').rstrip('\n').split('\n')
        ps = []
        for linea in lineas:
            r = f'<w:r><w:rPr>{RPR_CODE}</w:rPr>{t(linea)}</w:r>' if linea else ''
            ps.append('<w:p><w:pPr><w:widowControl w:val="0"/><w:spacing w:line="240" w:lineRule="auto"/>'
                      f'<w:rPr>{RPR_CODE}</w:rPr></w:pPr>{r}</w:p>')
        self.add('<w:tbl><w:tblPr><w:tblStyle w:val="a9"/>'
                 f'<w:tblW w:w="{ANCHO}" w:type="dxa"/><w:tblInd w:w="0" w:type="dxa"/>{BORDES}'
                 '<w:tblLayout w:type="fixed"/><w:tblLook w:val="0600" w:firstRow="0" w:lastRow="0" w:firstColumn="0" '
                 'w:lastColumn="0" w:noHBand="1" w:noVBand="1"/></w:tblPr>'
                 f'<w:tblGrid><w:gridCol w:w="{ANCHO}"/></w:tblGrid><w:tr><w:tc><w:tcPr><w:tcW w:w="{ANCHO}" w:type="dxa"/>'
                 '<w:tcMar><w:top w:w="100" w:type="dxa"/><w:left w:w="100" w:type="dxa"/>'
                 '<w:bottom w:w="100" w:type="dxa"/><w:right w:w="100" w:type="dxa"/></w:tcMar></w:tcPr>'
                 + ''.join(ps) + '</w:tc></w:tr></w:tbl>')
        self._tras_tabla()

    def datos(self, titulo, cabecera, filas, anchos):
        """Tabla de datos con cabecera azul claro; la suma de anchos es 8504."""
        assert sum(anchos) == ANCHO, sum(anchos)
        self.leyenda_tabla(titulo)
        rpr0 = RPR.replace('<w:sz w:val="22"/><w:szCs w:val="22"/>', '<w:sz w:val="20"/><w:szCs w:val="20"/>')

        def celda(texto, w, cab):
            sh = '<w:shd w:val="clear" w:color="auto" w:fill="D9E2F3"/>' if cab else ''
            rpr = rpr0.replace('<w:b w:val="0"/><w:bCs w:val="0"/>', '<w:b/><w:bCs/>') if cab else rpr0
            return (f'<w:tc><w:tcPr><w:tcW w:w="{w}" w:type="dxa"/>{sh}</w:tcPr><w:p><w:pPr>'
                    f'<w:spacing w:before="40" w:after="40" w:line="240" w:lineRule="auto"/><w:rPr>{rpr}</w:rPr></w:pPr>'
                    f'{runs(texto, rpr)}</w:p></w:tc>')
        filas_xml = ''.join(
            ('<w:tr><w:trPr><w:tblHeader/></w:trPr>' if i == 0 else '<w:tr><w:trPr><w:cantSplit/></w:trPr>')
            + ''.join(celda(c, w, i == 0) for c, w in zip(f, anchos)) + '</w:tr>'
            for i, f in enumerate([cabecera] + filas))
        self.add(f'<w:tbl><w:tblPr><w:tblW w:w="{ANCHO}" w:type="dxa"/>{BORDES}<w:tblLayout w:type="fixed"/>'
                 '<w:tblCellMar><w:left w:w="100" w:type="dxa"/><w:right w:w="100" w:type="dxa"/></w:tblCellMar></w:tblPr>'
                 '<w:tblGrid>' + ''.join(f'<w:gridCol w:w="{w}"/>' for w in anchos) + '</w:tblGrid>'
                 + filas_xml + '</w:tbl>')
        self._tras_tabla()

    def xml(self):
        return ''.join(self.partes)
