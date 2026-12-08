EurekaBank SOAP Java con BDD en la nube (AWS) - Grupo 03 - TG.2.1
======================================================================

EurekaBank v2: evolución de TG.1.1 (BDD local) + las funciones del Taller 2.3.
  - La base de datos es MySQL 8.4 en AWS RDS (instancia grupo03-mysql, 15 tablas). El servidor corre en la PC
    y llega a la base por el túnel SSM (127.0.0.1:3307). Ningún cliente se conecta a la base.
  - Dos actores: CAJERO (ventanilla, tabla usuario) y CLIENTE (banca en línea, tabla usuario_cliente).
    El login recibe el tipo; el token lleva el rol y cada operación lo comprueba (AUTH-005).
  - El mashup se hace EN EL SERVIDOR: el núcleo llama a Frankfurter (tasas), OSRM (rutas) y genera los QR con
    ZXing; los 4 clientes reciben el resultado por el mismo contrato SOAP.
Alcance: RF-01 a RF-19 (sesión, cuentas, depósito, retiro, transferencia, mis cuentas, conversión, saldos
convertidos, agencias, rutas, comercios y QR, imagen del QR, validar y pagar con QR, comprobante, historial y
cobros). Contrato: sección 4 de PARCIAL2/README_EUREKABANK_JAVA_BDDNUBE.md.

Servidor SOAP (Payara 7, puerto 8080)
  http://localhost:8080/WS_EUREKA_NUBE_JAVA_SOAP/
  WSDL: AutenticacionWS, CuentaWS, TransaccionWS, ConversionWS, AgenciaWS y PagoQRWS (?wsdl)
  Compilar y desplegar: ver 04. SERVIDOR/README.txt

Usuarios de prueba (clave MONSTER9)
  Cajero : MONSTER
  Cliente: alan, juan, eric, edgar, maria (y pedro, inactivo)
  Dueños de comercio: losandes, laronda, elperno

Cómo revisar
  SOAP_BDDNUBE_JAVA.sws    Espacio de trabajo de PowerDesigner. Al abrirlo se ven todos los diagramas
                         ordenados por carpeta (casos de uso, actividad, secuencia, clases, arquitectura y MER),
                         sin entrar a las carpetas de 01. UML ni 02. MER.

Estructura
  01. UML/01 ERS            Especificación de requisitos.
  01. UML/02 ECUD           Especificación de casos de uso.
  01. UML/03 DIAGRAMAS      Modelos de PowerDesigner por tipo (los enlaza el .sws).
  02. MER                   Modelos conceptual, lógico y físico.
  03. BDD                   Scripts de la base en la nube y evidencias de AWS.
  04. SERVIDOR              Servicio web SOAP Java.
  04. CLICON/CLIESC/CLIMOV/CLIWEB   Clientes de consola, escritorio, móvil y web.
  05. DOCUMENTACION         Manual técnico y presentación.

Base de datos en la nube
  Guía y script del grupo: PARCIAL2/BDD_NUBE_AWS (GUIA.md y aws-bdd.ps1).
    .\aws-bdd.ps1 encender mysql
    .\aws-bdd.ps1 tunel mysql      (dejar la ventana abierta mientras se prueba)
    .\aws-bdd.ps1 apagar mysql
