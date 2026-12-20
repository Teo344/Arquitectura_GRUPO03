TicketPremium - Cliente de consola RESTful Java - Grupo 03
========================================================

Abrir esta carpeta como proyecto Maven en NetBeans (Java 21 o superior).
Ejecutar desde esta carpeta:
  .\ejecutar.ps1
O directamente con Maven:
  mvn compile exec:java

Clase principal:
  ec.edu.monster.WS_TICKETPREMIUM_JAVA_REST_CLICON

Configuración: src/main/resources/servidor.properties.
La propiedad '-Dservidor.url=http://IP:8080/WS_TICKETPREMIUM_JAVA_REST/api'
tiene prioridad sobre ese archivo. Payara debe publicar WS_FIFA_JAVA_REST,
WS_BANCO_JAVA_REST y WS_TICKETPREMIUM_JAVA_REST.

MVC: modelo contiene los datos; vista presenta y lee la consola;
controlador coordina los menús; servicio contiene el contrato y el consumo REST.
Los modelos y la capa REST parten de una copia independiente del cliente web.
El cliente no accede directamente a las bases de datos, FIFA ni Banco.

Visitante: inicio de sesión y registro (el catálogo exige sesión).
Cliente: reserva de asientos de distintos partidos, carrito, cotización, compra
en efectivo, crédito o código QR, asistentes, facturas, créditos y sus cuotas.
Administrador: CRUD de países, estadios, localidades, partidos y clientes;
plano detallado, facturas y resumen de ventas.

Los importes, disponibilidad y reglas de negocio proceden del servidor.
El plano es una representación textual esquemática por sectores y filas.
Las escrituras requieren confirmación. La entrada vacía en [s/N] cancela.

Prueba mínima de entradas y consultas del catálogo, sin modificar datos:
  .\ejecutar.ps1 -Verificar '1712345678 cliente123'
O con Maven en PowerShell:
  mvn compile exec:java '-Dexec.mainClass=ec.edu.monster.pruebas.PruebaConsolaREST' '-Dexec.args=CEDULA CLAVE'

Las operaciones que escriben datos no se ejecutan en esta prueba.
