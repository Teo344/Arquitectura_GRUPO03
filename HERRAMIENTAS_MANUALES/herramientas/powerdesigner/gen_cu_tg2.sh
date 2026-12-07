#!/usr/bin/env bash
# Casos de uso de TG.2.x (BDD en la nube) a partir de specs/casos_uso/<clave>/*.txt (generar_specs_cu_tg2.py):
#   <carpeta TG>/01. UML/03 DIAGRAMAS/01_CASOS_USO/<modelo>.oom, sin PNG en el proyecto (la imagen de revisión queda
#   en tmp/revision/<clave>) y sin .prj: al final se regenera el .sws por carpetas con armar_sws.py y se comprueba que
#   PowerDesigner lo carga.
# uso: bash gen_cu_tg2.sh <carpeta_TG> <espacio_sws_sin_ext> <clave_specs> [modelo ...]
#   con modelos, solo se regeneran esos.
set -u
S="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$S/../../.." && pwd)"
TPL="$RAIZ/PARCIAL1/TI.1.1. PAO202651_SOAP_JAVA_SINBDD_NRC36884_GR03/01. UML/03 DIAGRAMAS/01_CASOS_USO"
[ -d "$TPL" ] || TPL="$RAIZ/TI.1.1. PAO202651_SOAP_JAVA_SINBDD_NRC36884_GR03/01. UML/03 DIAGRAMAS/01_CASOS_USO"
TG="$(cd "$1" && pwd)"; SWS="$2"; CLAVE="$3"; shift 3; solo=" $* "
TMP="$S/tmp"; REV="$TMP/revision/$CLAVE"; mkdir -p "$REV"
D="$TG/01. UML/03 DIAGRAMAS/01_CASOS_USO"; mkdir -p "$D"
esperar(){ for k in $(seq 1 90); do tasklist | grep -qi pdshell || { sleep 4; return 0; }; sleep 2; done; echo "PowerDesigner sigue abierto"; }
w(){ cygpath -w "$1"; }
CSCRIPT=C:/Windows/SysWOW64/cscript.exe   # PowerDesigner 16 es de 32 bits

for spec in "$S/specs/casos_uso/$CLAVE"/*.txt; do
  IFS='|' read -r _ a diag titulo < "$spec"
  [ "$solo" != "  " ] && [[ "$solo" != *" $a "* ]] && continue
  iconv -f UTF-8 -t UTF-16LE "$spec" | { printf '\xff\xfe'; cat; } > "$TMP/spec_cu.txt"
  for intento in 1 2 3; do
    esperar; cp "$TPL/CU_Realizar_Conversion.oom" "$TMP/base_cu.oom"; rm -f "${D:?}/${a:?}.oom"
    "$CSCRIPT" //nologo "$(w "$S/cu_detalle.vbs")" "$(w "$TMP/base_cu.oom")" "$(w "$D/$a.oom")" "x" "$(w "$TMP/spec_cu.txt")" "$a" "$diag" >/dev/null 2>&1
    [ -f "$D/$a.oom" ] && [ "$(stat -c %s "$D/$a.oom")" -gt 20000 ] && break
  done
  python -I "$S/finalizar_cu.py" "$D/$a.oom" "$TMP/base_cu.oom" "$spec" "$titulo" >/dev/null || echo "fallo al finalizar $a"
  rm -f "${REV:?}/${a:?}.png"
  for intento in 1 2 3; do esperar; "$CSCRIPT" //nologo "$(w "$S/exportar.vbs")" "$(w "$D/$a.oom")" "$(w "$REV/$a.png")" >/dev/null 2>&1; [ -f "$REV/$a.png" ] && break; done
  echo "  $a oom=$(stat -c %s "$D/$a.oom") revision=$([ -f "$REV/$a.png" ] && echo ok || echo FALTA)"
done
python -I "$S/armar_sws.py" "$TG" "$SWS" >/dev/null && echo "  $SWS.sws regenerado"
esperar
"$CSCRIPT" //nologo "$(w "$S/verificar_sws_tg2.vbs")" "$(w "$TG/$SWS.sws")" 2>&1 | iconv -f CP850 -t UTF-8
