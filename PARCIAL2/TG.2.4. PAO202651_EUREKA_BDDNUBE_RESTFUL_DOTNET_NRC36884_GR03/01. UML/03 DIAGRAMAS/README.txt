Diagramas de PowerDesigner (.oom, .eam). Cada carpeta corresponde a una carpeta del espacio de trabajo
RESTFUL_BDDNUBE_DOTNET.sws que está en la raíz del proyecto.

  01_CASOS_USO      CU_General y un CU por requisito (RF-01 a RF-07).
  02_ACTIVIDAD      DA_<caso>.
  03_SECUENCIA      DS_<nn>_<caso>, incluidos los flujos de error.
  04_CLASES         Diagrama de clases del servidor.
  05_ARQUITECTURA   Arquitectura con la BDD en AWS (RDS privada, EC2 puente, túnel SSM).

Ya no se usan proyectos .prj: el .sws enlaza cada modelo directamente.
Después de agregar o renombrar un modelo, regenerar el workspace:
  python HERRAMIENTAS_MANUALES/herramientas/powerdesigner/armar_sws.py "<carpeta del proyecto>" RESTFUL_BDDNUBE_DOTNET
