Diagramas de PowerDesigner (.oom, .eam). Cada carpeta corresponde a una carpeta del espacio de trabajo
RESTFUL_BDDNUBE_JAVA.sws que está en la raíz del proyecto.

  01_CASOS_USO      40 diagramas: CU_General_EurekaBank (Cajero, Cliente, los 4 clientes, ECUD1-19,
                    Frankfurter y OSRM), CU_General_Plataforma_Nube (Administrador, ECUD_RC01-RC07) y
                    un CU_<nn>_<caso> por cada ECUD (RC01-RC07, 01-19, incluidos 20-23, extendidos 24-31).
                    Se generan con powerdesigner/generar_specs_cu_tg2.py + gen_cu_tg2.sh.
  02_ACTIVIDAD      25 diagramas: DA_<nn>_<caso> por ECUD1-19 y DA_RC01-RC06 (carriles Cliente, Servidor,
                    BD en AWS RDS y Frankfurter u OSRM). Se generan con generar_specs_da_tg2.py + gen_da_tg2.sh.
  03_SECUENCIA      27 diagramas: DS_<nn>_<caso> por ECUD1-19 y por los errores ECUD24-31 (cliente ->
                    fachada -> servicio -> DAO -> RDS o API externa, a partir del código del servidor).
                    Se generan con generar_specs_ds_tg2.py + gen_ds_tg2.sh.
  04_CLASES         Diagrama de clases del servidor.
  05_ARQUITECTURA   Arquitectura con la BDD en AWS (RDS privada, EC2 puente, túnel SSM).

Ya no se usan proyectos .prj: el .sws enlaza cada modelo directamente.
Después de agregar o renombrar un modelo, regenerar el workspace:
  python HERRAMIENTAS_MANUALES/herramientas/powerdesigner/armar_sws.py "<carpeta del proyecto>" RESTFUL_BDDNUBE_JAVA
