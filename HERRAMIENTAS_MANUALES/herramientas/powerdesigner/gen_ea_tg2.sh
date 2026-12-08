#!/usr/bin/env bash
# Diagrama de arquitectura (EAM) de un TG.2.x (BDD en la nube) a partir de specs/arquitectura/<clave>.txt: deja
# <carpeta TG>/01. UML/03 DIAGRAMAS/05_ARQUITECTURA/<modelo>.eam sin PNG (la imagen de revisión queda en
# tmp/revision/<clave>) y sin .prj: al final regenera el .sws por carpetas con armar_sws.py y verifica que carga.
# uso: bash gen_ea_tg2.sh <carpeta_TG> <espacio_sws_sin_ext> <clave_spec> <nombre_modelo>
set -u
S="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$S/../../.." && pwd)"
TPLD="$RAIZ/PARCIAL1/TI.1.1. PAO202651_SOAP_JAVA_SINBDD_NRC36884_GR03/01. UML/03 DIAGRAMAS/05_ARQUITECTURA"
TG="$(cd "$1" && pwd)"; SWS="$2"; CLAVE="$3"; A="$4"
TMP="$S/tmp"; REV="$TMP/revision/$CLAVE"; mkdir -p "$REV"
D="$TG/01. UML/03 DIAGRAMAS/05_ARQUITECTURA"; mkdir -p "$D"
SPEC="$S/specs/arquitectura/$CLAVE.txt"
esperar(){ for k in $(seq 1 90); do tasklist | grep -qi pdshell || { sleep 4; return 0; }; sleep 2; done; echo "PowerDesigner sigue abierto"; }
w(){ cygpath -w "$1"; }
CSCRIPT=C:/Windows/SysWOW64/cscript.exe   # PowerDesigner 16 es de 32 bits

iconv -f UTF-8 -t UTF-16LE "$SPEC" | { printf '\xff\xfe'; cat; } > "$TMP/spec_ea.txt"
for intento in 1 2 3; do
  esperar; cp "$TPLD/Arquitectura.eam" "$TMP/base_ea.eam"; rm -f "${D:?}/${A:?}.eam"
  "$CSCRIPT" //nologo "$(w "$S/ea_detalle.vbs")" "$(w "$TMP/base_ea.eam")" "$(w "$D/$A.eam")" "$(w "$TMP/spec_ea.txt")" "$A"
  [ -f "$D/$A.eam" ] && [ "$(stat -c %s "$D/$A.eam")" -gt 20000 ] && break
done
python -I "$S/finalizar_ea.py" "$D/$A.eam" "$TMP/base_ea.eam" "$SPEC"
rm -f "${REV:?}/${A:?}.png"
for intento in 1 2 3; do esperar; "$CSCRIPT" //nologo "$(w "$S/exportar_diagrama.vbs")" "$(w "$D/$A.eam")" "$(w "$REV/$A.png")" >/dev/null 2>&1; [ -f "$REV/$A.png" ] && break; done
echo "  $A eam=$(stat -c %s "$D/$A.eam") revision=$([ -f "$REV/$A.png" ] && echo ok || echo FALTA)"
python -I "$S/armar_sws.py" "$TG" "$SWS" >/dev/null && echo "  $SWS.sws regenerado"
esperar
"$CSCRIPT" //nologo "$(w "$S/verificar_sws_tg2.vbs")" "$(w "$TG/$SWS.sws")" 2>&1 | iconv -f CP850 -t UTF-8
