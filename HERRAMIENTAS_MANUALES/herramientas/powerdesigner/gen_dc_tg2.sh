#!/usr/bin/env bash
# Diagrama de clases del servidor Java o .NET de un TG.2.x (BDD en la nube): extrae las clases del código (extraer_clases_<java|cs>.py),
# genera <carpeta TG>/01. UML/03 DIAGRAMAS/04_CLASES/<modelo>.oom sin PNG (la imagen de revisión queda en tmp/revision/<clave>)
# y sin .prj: al final regenera el .sws por carpetas con armar_sws.py y verifica que carga.
# uso: bash gen_dc_tg2.sh <carpeta_TG> <espacio_sws_sin_ext> <clave> <carpeta del servidor> <nombre_modelo> [java|cs]
#   java: la carpeta es src/main/java; cs: la carpeta 04. SERVIDOR con los proyectos .NET
set -u
S="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$S/../../.." && pwd)"
TPLD="$RAIZ/PARCIAL1/TI.1.1. PAO202651_SOAP_JAVA_SINBDD_NRC36884_GR03/01. UML/03 DIAGRAMAS/04_CLASES"
TG="$(cd "$1" && pwd)"; SWS="$2"; CLAVE="$3"; SRC="$(cd "$4" && pwd)"; A="$5"
TMP="$S/tmp"; REV="$TMP/revision/$CLAVE"; mkdir -p "$REV" "$S/specs/clases"
D="$TG/01. UML/03 DIAGRAMAS/04_CLASES"; mkdir -p "$D"
esperar(){ for k in $(seq 1 90); do tasklist | grep -qi pdshell || { sleep 4; return 0; }; sleep 2; done; echo "PowerDesigner sigue abierto"; }
w(){ cygpath -w "$1"; }
CSCRIPT=C:/Windows/SysWOW64/cscript.exe   # PowerDesigner 16 es de 32 bits

python -I "$S/extraer_clases_${6:-java}.py" "$SRC" "$S/specs/clases/$A.txt"
iconv -f UTF-8 -t UTF-16LE "$S/specs/clases/$A.txt" | { printf '\xff\xfe'; cat; } > "$TMP/spec_dc.txt"
for intento in 1 2 3; do
  esperar; cp "$TPLD/WS_ConUni_DC.oom" "$TMP/base_dc.oom"; rm -f "${D:?}/${A:?}.oom" "$TMP/paquetes.txt"
  "$CSCRIPT" //nologo "$(w "$S/dc_detalle.vbs")" "$(w "$TMP/base_dc.oom")" "$(w "$D/$A.oom")" "$(w "$TMP/spec_dc.txt")" "$A" "$(w "$TMP/paquetes.txt")"
  [ -f "$D/$A.oom" ] && [ "$(stat -c %s "$D/$A.oom")" -gt 20000 ] && break
done
python -I "$S/finalizar_dc.py" "$D/$A.oom" "$TMP/base_dc.oom" "$TMP/paquetes.txt"
rm -f "${REV:?}/${A:?}.png"
for intento in 1 2 3; do esperar; "$CSCRIPT" //nologo "$(w "$S/exportar_diagrama.vbs")" "$(w "$D/$A.oom")" "$(w "$REV/$A.png")" >/dev/null 2>&1; [ -f "$REV/$A.png" ] && break; done
echo "  $A oom=$(stat -c %s "$D/$A.oom") revision=$([ -f "$REV/$A.png" ] && echo ok || echo FALTA)"
python -I "$S/armar_sws.py" "$TG" "$SWS" >/dev/null && echo "  $SWS.sws regenerado"
esperar
"$CSCRIPT" //nologo "$(w "$S/verificar_sws_tg2.vbs")" "$(w "$TG/$SWS.sws")" 2>&1 | iconv -f CP850 -t UTF-8
