Modelo entidad-relación de EurekaBank v2 (15 tablas: las 10 de TG.1 más usuario_cliente, establecimientos,
codigos_qr, pagos y agencias), en PowerDesigner:
  MER_Conceptual_EurekaBank_RESTFUL_JAVA_Nube.cdm   (ver "Conceptual" más abajo)
  MER_Logico_EurekaBank_RESTFUL_JAVA_Nube.ldm
  MER_Fisico_EurekaBank_RESTFUL_JAVA_Nube.pdm   (SGBD: MySQL)
Aparecen en la carpeta "06. MER" del espacio de trabajo RESTFUL_BDDNUBE_JAVA.sws.

Se generan desde los scripts 01, 05, 06 y 07 de "03. BDD/01. SCRIPTS" con
HERRAMIENTAS_MANUALES/herramientas/powerdesigner/gen_mer_tg2.sh (perfil eureka_nube).

Conceptual
----------
En la PC de quien generó el lógico y el físico, PowerDesigner 16.1 se cae (pdrep16.dll) al abrir o crear cualquier
modelo conceptual desde la actualización de Windows del 2026-12-01. Por eso el conceptual se escribió a partir del
lógico con HERRAMIENTAS_MANUALES/herramientas/powerdesigner/ldm_a_cdm.py (sin PowerDesigner), que reproduce lo que
hace PowerDesigner al generar un conceptual: cada columna pasa a ser un DataItem, las columnas FK desaparecen (las
representan las 19 relaciones, con sus verbos y cardinalidades) y usuario queda sin identificador primario porque su
PK es la FK a empleado (igual que en TG.1.1). Se validó contra el conceptual de TG.1.1 hecho por PowerDesigner.

Antes de entregar, que un integrante cuya PowerDesigner abra conceptuales abra RESTFUL_BDDNUBE_JAVA.sws, revise el
modelo "MER Conceptual EurekaBank v2 REST Java" en "06. MER" y lo guarde (Ctrl+S).

Para regenerar los tres modelos (en Git Bash, desde HERRAMIENTAS_MANUALES/herramientas/powerdesigner, con
PowerDesigner cerrado); si PowerDesigner no puede con el conceptual, el comando usa ldm_a_cdm.py solo:

     T="../../../PARCIAL2/TG.2.3. PAO202651_EUREKA_BDDNUBE_RESTFUL_JAVA_NRC36884_GR03"; Q="03. BDD/01. SCRIPTS"
     bash gen_mer_tg2.sh "$T" RESTFUL_BDDNUBE_JAVA TG23 "MySQL 5.0" "EurekaBank v2 REST Java" EurekaBank_RESTFUL_JAVA_Nube "$Q/01_crea_bd.sql|$Q/05_usuarios_cliente.sql|$Q/06_pagos_qr.sql|$Q/07_agencias.sql" eureka_nube
