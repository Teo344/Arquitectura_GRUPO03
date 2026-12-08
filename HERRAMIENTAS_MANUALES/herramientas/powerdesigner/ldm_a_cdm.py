"""Modelo conceptual (.cdm) de PowerDesigner 16 escrito a partir del lógico (.ldm), sin abrir PowerDesigner.

Para las PC donde PowerDesigner se cae con cualquier .cdm (pdrep16.dll, ver GUIA_DIAGRAMAS_POWERDESIGNER.md): hace lo
mismo que GenerateModel(KIND_CDM) desde el físico, que da un conceptual igual al lógico salvo en esto:
  - cada atributo pasa a ser un DataItem del modelo y la entidad guarda solo un EntityAttribute que lo usa
    (BaseAttribute.Mandatory en vez de LogicalAttribute.Mandatory);
  - los atributos migrados por las relaciones (lado hijo de cada RelationshipJoin) desaparecen, también de los
    identificadores; un identificador que queda vacío se quita y, si era el primario, la entidad queda sin primario;
  - las relaciones pierden Joins y ParentIdentifier; el diagrama es ConceptualDiagram;
  - las entidades miden 4480 más de ancho (el conceptual muestra el tipo de dato completo) y 974 por línea de
    atributo o identificador, y se vuelven a ubicar en la cuadrícula del spec como lo hace mer_detalle.vbs (Acomodar).
Las opciones del modelo y del diagrama se copian de un .cdm hecho por PowerDesigner (plantilla).
Validado contra el par .ldm/.cdm de TG.1.1 con --comparar.

uso: python ldm_a_cdm.py <modelo.ldm> <salida.cdm> <spec_mer.txt> <plantilla.cdm> [--comparar <cdm_de_powerdesigner>]
"""
import re
import sys
import uuid
import xml.etree.ElementTree as ET

A, C, O = "attribute", "collection", "object"
for p, u in (("a", A), ("c", C), ("o", O)):
    ET.register_namespace(p, u)
NS = {"a": A, "c": C, "o": O}
TIPO_CDM = "{1E597170-9350-11D1-AB3C-0020AF71E433}"
MAS_ANCHO, LINEA, BASE_ALTO = 4480, 974, 1874          # medidas de los símbolos del conceptual de PowerDesigner
SEP_X, SEP_Y, MARGEN_ENLACE = 5000, 4000, 400           # las de Acomodar en mer_detalle.vbs


def a(t): return "{%s}%s" % (A, t)
def c(t): return "{%s}%s" % (C, t)
def o(t): return "{%s}%s" % (O, t)
def guid(): return str(uuid.uuid4()).upper()


def leer(ruta):
    texto = open(ruta, encoding="utf-8").read()
    cab = re.search(r"<\?PowerDesigner [^?]*\?>", texto).group(0)
    raiz = ET.fromstring(texto.encode("utf-8"))
    return cab, raiz


def celdas_spec(ruta):
    celdas = {}
    for linea in open(ruta, encoding="utf-8-sig"):
        p = linea.rstrip("\r\n").split("|")
        if p[0] == "TABLA":
            celdas[p[1].lower()] = (int(p[4]), int(p[5]))
    return celdas


def rect(s):
    x1, y1, x2, y2 = map(int, re.findall(r"-?\d+", s))
    return x1, y1, x2, y2


def convertir(ruta_ldm, ruta_spec, ruta_plantilla):
    cab, raiz = leer(ruta_ldm)
    _, plantilla = leer(ruta_plantilla)
    ids = {e.get("Id"): e for e in raiz.iter() if e.get("Id")}
    modelo = raiz.find("o:RootObject/c:Children/o:Model", NS)
    pmodelo = plantilla.find("o:RootObject/c:Children/o:Model", NS)
    pdiag = pmodelo.find("c:ConceptualDiagrams/o:ConceptualDiagram", NS)
    siguiente = [max(int(k[1:]) for k in ids) + 1]

    def nuevo_id():
        siguiente[0] += 1
        return "o%d" % (siguiente[0] - 1)

    # ---- atributos migrados (lado hijo de cada join) y relaciones sin joins
    migrados = set()
    for rel in modelo.find("c:Relationships", NS):
        hija = rel.find("c:Object1/o:Entity", NS).get("Ref")
        atr_hija = {x.get("Id") for x in ids[hija].find("c:Attributes", NS)}
        for j in rel.findall("c:Joins/o:RelationshipJoin", NS):
            for lado in ("c:Object1", "c:Object2"):
                ref = j.find(lado + "/o:EntityAttribute", NS).get("Ref")
                if ref in atr_hija:
                    migrados.add(ref)
                    break
        for t in ("Joins", "ParentIdentifier"):
            x = rel.find("c:" + t, NS)
            if x is not None:
                rel.remove(x)

    # ---- entidades: atributos -> DataItems, identificadores sin migrados
    items = ET.Element(c("DataItems"))
    lineas = {}
    for ent in modelo.find("c:Entities", NS):
        atrs = ent.find("c:Attributes", NS)
        for ea in list(atrs):
            if ea.get("Id") in migrados:
                atrs.remove(ea)
                continue
            di = ET.SubElement(items, o("DataItem"), Id=nuevo_id())
            obligatorio = None
            for hijo in list(ea):
                tag = hijo.tag.split("}")[1]
                if tag == "LogicalAttribute.Mandatory":
                    obligatorio = hijo.text
                elif tag not in ("ObjectID",):
                    copia = ET.SubElement(di, hijo.tag)
                    copia.text = hijo.text
            di.insert(0, ET.Element(a("ObjectID")))
            di[0].text = guid()
            for hijo in list(ea):
                ea.remove(hijo)
            for tag in ("ObjectID", "CreationDate", "Creator", "ModificationDate", "Modifier", "History"):
                x = ET.SubElement(ea, a(tag))
                x.text = guid() if tag == "ObjectID" else di.find("a:" + tag, NS).text
            if obligatorio is not None:
                ET.SubElement(ea, a("BaseAttribute.Mandatory")).text = obligatorio
            ET.SubElement(ET.SubElement(ea, c("DataItem")), o("DataItem"), Ref=di.get("Id"))
        quedan = {x.get("Id") for x in atrs}
        idents = ent.find("c:Identifiers", NS)
        primario = ent.find("c:PrimaryIdentifier", NS)
        for idf in list(idents):
            lista = idf.find("c:Identifier.Attributes", NS)
            for r in list(lista):
                if r.get("Ref") not in quedan:
                    lista.remove(r)
            if len(lista) == 0:
                idents.remove(idf)
                if primario is not None and primario[0].get("Ref") == idf.get("Id"):
                    ent.remove(primario)
                    primario = None
        if len(idents) == 0:
            ent.remove(idents)
        lineas[ent.get("Id")] = len(atrs) + len(idents)

    # ---- modelo: nombre, opciones de la plantilla, colecciones en el orden del conceptual
    modelo.find("a:ObjectID", NS).text = guid()
    nombre = modelo.find("a:Name", NS)
    nombre.text = nombre.text.replace("Lógico", "Conceptual")
    codigo = modelo.find("a:Code", NS)
    codigo.text = codigo.text.replace("MER_LOGICO", "MER_CONCEPTUAL")
    modelo.find("a:ModelOptionsText", NS).text = pmodelo.find("a:ModelOptionsText", NS).text

    diags = modelo.find("c:LogicalDiagrams", NS)
    diags.tag = c("ConceptualDiagrams")
    for d in diags:
        d.tag = o("ConceptualDiagram")
        d.find("a:ObjectID", NS).text = guid()
        d.find("a:Name", NS).text = "MER Conceptual"
        d.find("a:Code", NS).text = "MER_CONCEPTUAL"
        for t in ("DisplayPreferences", "PaperSize", "PageMargins", "PageOrientation", "PaperSource"):
            x, px = d.find("a:" + t, NS), pdiag.find("a:" + t, NS)
            if x is not None and px is not None:
                x.text = px.text
    for r in modelo.find("c:DefaultDiagram", NS):
        r.tag = o("ConceptualDiagram")
    pos = list(modelo).index(modelo.find("c:Relationships", NS)) + 1
    modelo.insert(pos, items)

    # ---- símbolos: tamaño del conceptual y cuadrícula del spec
    celdas = celdas_spec(ruta_spec)
    for d in diags:
        simbolos = d.find("c:Symbols", NS)
        centros_ldm, centros = {}, {}
        ent_sim = [s for s in simbolos if s.tag == o("EntitySymbol")]
        medidas = {}
        for s in ent_sim:
            fecha = s.find("a:ModificationDate", NS)
            if fecha is not None:
                s.remove(fecha)
            x1, y1, x2, y2 = rect(s.find("a:Rect", NS).text)
            centros_ldm[s.get("Id")] = ((x1 + x2) / 2, (y1 + y2) / 2)
            ent = s.find("c:Object/o:Entity", NS).get("Ref")
            medidas[s.get("Id")] = (x2 - x1 + MAS_ANCHO, BASE_ALTO + LINEA * lineas[ent],
                                    celdas[ids[ent].find("a:Code", NS).text.lower()])
        anchos, altos = [0] * 10, [0] * 10
        for w, h, (col, fil) in medidas.values():
            anchos[col] = max(anchos[col], w)
            altos[fil] = max(altos[fil], h)
        x0, y0 = [0] * 10, [0] * 10
        for n in range(1, 10):
            x0[n] = x0[n - 1] + anchos[n - 1] + SEP_X
            y0[n] = y0[n - 1] - altos[n - 1] - SEP_Y
        for s in ent_sim:
            w, h, (col, fil) = medidas[s.get("Id")]
            cx, cy = x0[col] + anchos[col] / 2, y0[fil] - altos[fil] / 2
            centros[s.get("Id")] = (cx, cy)
            s.find("a:Rect", NS).text = "((%d,%d), (%d,%d))" % (cx - w / 2, cy + h / 2, cx + w / 2, cy - h / 2)
        for s in simbolos:
            if s.tag != o("RelationshipSymbol"):
                continue
            extremos = [s.find(t + "/o:EntitySymbol", NS).get("Ref") for t in ("c:SourceSymbol", "c:DestinationSymbol")]
            pts = [tuple(map(int, p)) for p in re.findall(r"\((-?\d+),(-?\d+)\)", s.find("a:ListOfPoints", NS).text)]
            nuevos = []
            for px, py in pts:   # cada punto conserva su desplazamiento respecto del centro de la entidad más cercana
                e = min(extremos, key=lambda k: abs(px - centros_ldm[k][0]) + abs(py - centros_ldm[k][1]))
                nuevos.append((px - centros_ldm[e][0] + centros[e][0], py - centros_ldm[e][1] + centros[e][1]))
            s.find("a:ListOfPoints", NS).text = "(" + ",".join("(%d,%d)" % p for p in nuevos) + ")"
            xs, ys = [p[0] for p in nuevos], [p[1] for p in nuevos]
            s.find("a:Rect", NS).text = "((%d,%d), (%d,%d))" % (min(xs) - MARGEN_ENLACE, max(ys) + MARGEN_ENLACE,
                                                                 max(xs) + MARGEN_ENLACE, min(ys) - MARGEN_ENLACE)

    # ---- identificadores Id en orden de documento, como los numera PowerDesigner
    orden = [e.get("Id") for e in raiz.iter() if e.get("Id")]
    mapa = {v: "o%d" % (i + 1) for i, v in enumerate(orden)}
    for e in raiz.iter():
        for k in ("Id", "Ref"):
            if e.get(k):
                e.set(k, mapa[e.get(k)])

    objetos = int(re.search(r'Objects="(\d+)"', cab).group(1)) - len(ids) + len(orden)
    simbolos = sum(1 for e in raiz.iter() if e.get("Id") and e.tag.endswith("Symbol"))
    cab = re.sub(r'ID="\{[^}]*\}"', 'ID="{%s}"' % modelo.find("a:ObjectID", NS).text, cab)
    cab = re.sub(r'Name="[^"]*"', lambda m: 'Name="%s"' % nombre.text, cab)
    cab = re.sub(r'Objects="\d+"', 'Objects="%d"' % objetos, cab)
    cab = re.sub(r'Symbols="\d+"', 'Symbols="%d"' % simbolos, cab)
    cab = re.sub(r'Type="\{[^}]*\}"', 'Type="%s"' % TIPO_CDM, cab)
    cab = cab.replace("LDM_DATA_MODEL_XML", "CDM_DATA_MODEL_XML")
    cuerpo = ET.tostring(raiz, encoding="unicode", short_empty_elements=True)
    cuerpo = cuerpo.replace(" />", "/>")
    cuerpo = re.sub(r'^<Model xmlns:a="attribute" xmlns:c="collection" xmlns:o="object">',
                    '<Model xmlns:a="attribute" xmlns:c="collection" xmlns:o="object">\n', cuerpo)
    cuerpo = re.sub(r"(</[^>]+>|/>|<[^/!?][^>]*[^/]>)(?=<)", r"\1\n", cuerpo)   # una etiqueta por línea, como PD
    return '<?xml version="1.0" encoding="UTF-8"?>\n%s\n<!-- do not edit this file -->\n\n%s\n' % (cab, cuerpo)


def firma(raiz):
    """Contenido comparable de un conceptual: lo que no depende de GUID, fechas ni numeración."""
    ids = {e.get("Id"): e for e in raiz.iter() if e.get("Id")}
    m = raiz.find("o:RootObject/c:Children/o:Model", NS)
    def txt(e, t): x = e.find("a:" + t, NS); return None if x is None else x.text
    ents = {}
    for ent in m.find("c:Entities", NS):
        atrs = []
        for ea in ent.find("c:Attributes", NS):
            di = ids[ea.find("c:DataItem/o:DataItem", NS).get("Ref")]
            atrs.append((txt(ea, "BaseAttribute.Mandatory"),) + tuple(
                (h.tag.split("}")[1], re.sub(r"\nDAT \d+", "", h.text or "")) for h in di if h.tag.split("}")[1] not in
                ("ObjectID", "CreationDate", "ModificationDate")))
        def nom_atr(ref): return ids[ids[ref].find("c:DataItem/o:DataItem", NS).get("Ref")].find("a:Code", NS).text
        idents = sorted((txt(i, "Code"), tuple(nom_atr(r.get("Ref")) for r in i.find("c:Identifier.Attributes", NS)))
                        for i in ent.findall("c:Identifiers/o:Identifier", NS))
        prim = ent.find("c:PrimaryIdentifier/o:Identifier", NS)
        ents[txt(ent, "Code")] = (txt(ent, "Name"), txt(ent, "Comment"), atrs, idents,
                                  None if prim is None else txt(ids[prim.get("Ref")], "Code"))
    rels = {}
    for r in m.find("c:Relationships", NS):
        rels[txt(r, "Code")] = tuple((h.tag.split("}")[1], h.text) for h in r if h.tag.startswith("{" + A) and
                                     h.tag.split("}")[1] not in ("ObjectID", "CreationDate", "ModificationDate", "History")) + (
            ids[r.find("c:Object1/o:Entity", NS).get("Ref")].find("a:Code", NS).text,
            ids[r.find("c:Object2/o:Entity", NS).get("Ref")].find("a:Code", NS).text)
    sims = {}
    for s in raiz.iter(o("EntitySymbol")):
        if s.get("Id"):
            sims[ids[s.find("c:Object/o:Entity", NS).get("Ref")].find("a:Code", NS).text] = rect(txt(s, "Rect"))
    return ents, rels, sims


def main():
    args = sys.argv[1:]
    comparar = None
    if "--comparar" in args:
        i = args.index("--comparar")
        comparar = args[i + 1]
        del args[i:i + 2]
    ldm, salida, spec, plantilla = args
    texto = convertir(ldm, spec, plantilla)
    with open(salida, "w", encoding="utf-8", newline="\n") as f:
        f.write(texto)
    ET.fromstring(texto.split("-->", 1)[1].encode("utf-8"))   # que sea XML bien formado
    ents, rels, _ = firma(leer(salida)[1])
    print("  %s: %d entidades, %d relaciones, %d atributos" % (salida.replace("\\", "/").rsplit("/", 1)[-1], len(ents),
          len(rels), sum(len(e[2]) for e in ents.values())))
    if comparar:
        mio, suyo = firma(leer(salida)[1]), firma(leer(comparar)[1])
        for nombre, x, y in zip(("entidades", "relaciones"), mio[:2], suyo[:2]):
            difs = [k for k in set(x) | set(y) if x.get(k) != y.get(k)]
            print("  %s: %s" % (nombre, "iguales" if not difs else "DISTINTAS " + ", ".join(sorted(difs))))
            for k in sorted(difs):
                print("    mío ", x.get(k)); print("    suyo", y.get(k))
        dif = max(max(abs(p - q) for p, q in zip(mio[2][k], suyo[2][k])) for k in suyo[2])
        print("  símbolos: diferencia máxima %d (centésimas de mm)" % dif)


if __name__ == "__main__":
    main()
