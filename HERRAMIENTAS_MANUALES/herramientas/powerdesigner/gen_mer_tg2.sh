#!/usr/bin/env bash
# Modelos de datos de un TG.2.x (BDD en la nube): conceptual .cdm, lógico .ldm y físico .pdm en <proyecto>/02. MER a
# partir de los scripts de creación (varios, separados por |, relativos al proyecto), sin .prj: las imágenes de revisión
# quedan en tmp/revision/<clave> y al final se regenera el .sws por carpetas (armar_sws.py) y se verifica.
# uso: bash gen_mer_tg2.sh <carpeta_proyecto> <espacio_sws_sin_ext> <clave_spec> <dbms> <sistema> <sufijo_archivo> \
#        "<script1.sql>|<script2.sql>..." <perfil>
set -u
S="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$S/../../.." && pwd)"
TMP="$S/tmp"
TG="$(cd "$1" && pwd)"; SWS="$2"; CLAVE="$3"; DBMS="$4"; SISTEMA="$5"; SUF="$6"; SQLS="$7"; PERFIL="$8"
REV="$TMP/revision/$CLAVE"; mkdir -p "$REV"
D="$TG/02. MER"; mkdir -p "$D"
CDM="MER_Conceptual_$SUF"; LDM="MER_Logico_$SUF"; PDM="MER_Fisico_$SUF"
esperar(){ for k in $(seq 1 90); do tasklist | grep -qi pdshell || { sleep 4; return 0; }; sleep 2; done; echo "PowerDesigner sigue abierto"; }
w(){ cygpath -w "$1"; }
CSCRIPT=C:/Windows/SysWOW64/cscript.exe   # PowerDesigner 16 es de 32 bits

RUTAS=""; IFS='|' read -ra LISTA <<< "$SQLS"
for s in "${LISTA[@]}"; do RUTAS="${RUTAS:+$RUTAS|}$(cygpath -m "$TG/$s")"; done   # Git Bash solo traduce una ruta por argumento
SPEC=$(python -I "$S/generar_specs_mer.py" "$RUTAS" "$CLAVE" "$PERFIL") || exit 1
iconv -f UTF-8 -t UTF-16LE "$SPEC" | { printf '\xff\xfe'; cat; } > "$TMP/spec_mer.txt"
for intento in 1 2 3; do
  esperar; rm -f "${D:?}/${CDM:?}".cd? "${D:?}/${LDM:?}".ld? "${D:?}/${PDM:?}".pd?
  "$CSCRIPT" //nologo "$(w "$S/mer_detalle.vbs")" "$(w "$TMP/spec_mer.txt")" "$DBMS" \
    "$(w "$D/$CDM.cdm")" "$(w "$D/$LDM.ldm")" "$(w "$D/$PDM.pdm")" "$SISTEMA"
  # el conceptual puede fallar aparte (ver la guía): se exige el lógico y el físico y se avisa si falta el conceptual
  ok=1; for f in "$D/$LDM.ldm" "$D/$PDM.pdm"; do [ -f "$f" ] && [ "$(stat -c %s "$f")" -gt 20000 ] || ok=0; done
  [ $ok = 1 ] && break
done
rm -f "${D:?}/${CDM:?}.cdb" "${D:?}/${LDM:?}.ldb" "${D:?}/${PDM:?}.pdb"   # respaldos que deja PowerDesigner al guardar dos veces
esperar
if [ ! -f "$D/$CDM.cdm" ] && [ -f "$D/$LDM.ldm" ]; then
  # PowerDesigner se cae con los .cdm en algunas PC: el conceptual se escribe desde el lógico (ldm_a_cdm.py)
  echo "  AVISO: PowerDesigner no generó el conceptual; se escribe desde el lógico con ldm_a_cdm.py"
  PLANTILLA=$(ls "$RAIZ"/PARCIAL1/TG.1.1*/"02. MER"/MER_Conceptual_*.cdm | head -1)
  python -I "$S/ldm_a_cdm.py" "$(cygpath -m "$D/$LDM.ldm")" "$(cygpath -m "$D/$CDM.cdm")" "$(cygpath -m "$SPEC")" "$(cygpath -m "$PLANTILLA")" || exit 1
  CDM_SIN_PD=1
fi
EXISTEN=(); for f in "$D/$CDM.cdm" "$D/$LDM.ldm" "$D/$PDM.pdm"; do [ -f "$f" ] && EXISTEN+=("$f"); done
python -I "$S/finalizar_mer.py" "${EXISTEN[@]}"

# las imágenes se exportan desde copias: el archivo recién generado puede seguir bloqueado por PowerDesigner
for m in "$CDM.cdm" "$LDM.ldm" "$PDM.pdm"; do
  [ -f "$D/$m" ] || continue
  [ "$m" = "$CDM.cdm" ] && [ "${CDM_SIN_PD:-0}" = 1 ] && { echo "  $CDM: $(stat -c %s "$D/$m") bytes (sin imagen: PowerDesigner no abre .cdm)"; continue; }
  cp "$D/$m" "$TMP/revision_$m"; rm -f "${REV:?}/${m%.*}.png"
  for intento in 1 2 3; do esperar; "$CSCRIPT" //nologo "$(w "$S/exportar_diagrama.vbs")" "$(w "$TMP/revision_$m")" "$(w "$REV/${m%.*}.png")" >/dev/null 2>&1; [ -f "$REV/${m%.*}.png" ] && break; done
  rm -f "$TMP/revision_$m"
  echo "  ${m%.*}: $(stat -c %s "$D/$m") bytes, revisión $([ -f "$REV/${m%.*}.png" ] && echo ok || echo FALTA)"
done
# PowerDesigner guarda el espacio de trabajo al cerrarse y agrega los modelos MER sueltos: se limpian los .sws de
# PARCIAL1 (con .prj) y el de este proyecto se vuelve a armar entero (en los TG.2 los MER van enlazados directamente,
# así que limpiar_sws.py no se les pasa: los quitaría)
for vez in 1 2; do esperar; python -I "$S/limpiar_sws.py" "$RAIZ"/PARCIAL1/TG.*/*.sws "$RAIZ"/PARCIAL1/EX.*/*.sws >/dev/null; done
python -I "$S/armar_sws.py" "$TG" "$SWS" >/dev/null && echo "  $SWS.sws regenerado"
esperar
"$CSCRIPT" //nologo "$(w "$S/verificar_sws_tg2.vbs")" "$(w "$TG/$SWS.sws")" 2>&1 | iconv -f CP850 -t UTF-8
