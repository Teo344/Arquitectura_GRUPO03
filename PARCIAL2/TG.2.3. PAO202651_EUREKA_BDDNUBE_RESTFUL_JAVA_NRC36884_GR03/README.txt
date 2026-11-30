EurekaBank RESTFUL Java con BDD en la nube (AWS) - Grupo 03 - TG.2.3
======================================================================

Evolución de TG.1.3 (BDD local): la base de datos pasa a MySQL 8.4 en AWS RDS (instancia grupo03-mysql).
Los servidores siguen corriendo en las PCs y llegan a la base por el túnel SSM (127.0.0.1:3307).
Alcance: RF-01 a RF-07 (iniciar/cerrar sesión, consultar cuenta y movimientos, depósito, retiro, transferencia).

Cómo revisar
  RESTFUL_BDDNUBE_JAVA.sws    Espacio de trabajo de PowerDesigner. Al abrirlo se ven todos los diagramas
                            ordenados por carpeta (casos de uso, actividad, secuencia, clases, arquitectura y MER),
                            sin entrar a las carpetas de 01. UML ni 02. MER.

Estructura
  01. UML/01 ERS            Especificación de requisitos.
  01. UML/02 ECUD           Especificación de casos de uso.
  01. UML/03 DIAGRAMAS      Modelos de PowerDesigner por tipo (los enlaza el .sws).
  02. MER                   Modelos conceptual, lógico y físico.
  03. BDD                   Scripts de la base en la nube y evidencias de AWS.
  04. SERVIDOR              Servicio web RESTFUL Java.
  04. CLICON/CLIESC/CLIMOV/CLIWEB   Clientes de consola, escritorio, móvil y web.
  05. DOCUMENTACION         Manual técnico y presentación.

Base de datos en la nube
  Guía y script del grupo: PARCIAL2/BDD_NUBE_AWS (GUIA.md y aws-bdd.ps1).
    .\aws-bdd.ps1 encender mysql
    .\aws-bdd.ps1 tunel mysql      (dejar la ventana abierta mientras se prueba)
    .\aws-bdd.ps1 apagar mysql
