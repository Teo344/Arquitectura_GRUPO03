Tema
TALLER DE MASHUPs con C SHARE, SQL EN
AWS, ENTITY FRAMEWORK, POO y PATRÓN
ARQUITECTÓNICO MVC APLICACIÓN
EUREKABANK
Tutor
Ing. Eduardo Mauricio Campaña Ortega
MIS.MDU.CCNA.CCIA.
PhD. (c) Ingeniería de Software
PhD. (c) Seguridad Información
Fecha
01/12/26

ÍNDICE DE CONTENIDO
MASHUP WEB EUREKABANK con C SHARE, SQL EN LA NUBE, ENTITY FRAMEWORK Y MVC ..... 10
INTRODUCCIÓN ....................................................................................................................... 10
OBJETIVOS ............................................................................................................................... 10
Los principales objetivos de un mashup web son crear servicios nuevos a partir de fuentes
existentes, centralizar información en una sola interfaz y acelerar el desarrollo reutilizando
API o datos externos. .............................................................................................................. 10
OBJETIVO GENERAL ............................................................................................................. 10
OBJETIVOS ESPECÍFICOS ...................................................................................................... 11
DEFINICIÓN.............................................................................................................................. 11
CARACTERÍSTICAS .................................................................................................................... 12
VENTAJAS Y DESVENTAJAS AL DESARROLLAR UN MASHUP WEB ........................................... 12
VENTAJAS DE DESARROLLAR UN MASHUP WEB: ................................................................ 12
DESVENTAJAS DE DESARROLLAR UN MASHUP WEB: ......................................................... 13
MODELO DE UN MASHUP WEB BÁSICO.................................................................................. 13
DESCRIPCIÓN ....................................................................................................................... 13
COMPONENTES DEL MASHUP............................................................................................. 14
FUNCIONALIDADES PRINCIPALES ........................................................................................ 14
¿POR QUÉ SE CONSIDERA UN MASHUP WEB? ................................................................... 14
PARTE PRÁCTICA ..................................................................................................................... 16
¿QUÉ ES UN MASHUP WEB EUREKABANK? ........................................................................ 16
TECNOLOGÍAS Y HERRAMIENTAS QUE SE UTILIZARÁN ....................................................... 16
ENTORNO DE DESARROLLO PROPUESTO: ........................................................................... 17
PARTE I. ANÁLISIS Y DISEÑO DEL SISTEMA .............................................................................. 17
Un mashup bancario integra datos y servicios de múltiples fuentes financieras (cuentas,
tarjetas, préstamos, pagos, tasas de cambio o presupuestos) mediante APIs o conectores para
ofrecer una vista unificada y nuevas funciones al usuario. .................................................... 17
REQUERIMIENTOS FUNCIONALES ....................................................................................... 17
REQUERIMIENTOS NO FUNCIONALES ................................................................................. 18
DISEÑO ARQUITECTÓNICO MVC ......................................................................................... 19
Contiene: ................................................................................................................................. 20
Ejemplo: la clase Cuenta representa una cuenta bancaria de EurekaBank. ........................... 20
Es la interfaz gráfica que utiliza el cliente. .............................................................................. 20
Se implementará mediante archivos .cshtml, utilizando Razor. ............................................. 20
1

Recibe las solicitudes HTTP del navegador. ............................................................................ 20
Cuando el cliente selecciona la opción Consultar cuentas: .................................................... 20
DISEÑO DE LA PROGRAMACIÓN ORIENTADA A OBJETOS (POO) ........................................ 21
DISEÑO DE LA BASE DE DATOS ............................................................................................ 22
Se utilizará una base de datos denominada: EurekaBankDB .................................................. 23
PARTE II. CONFIGURACIÓN DE AWS........................................................................................ 25
CREAR LA BASE DE DATOS SQL SERVER EN AMAZON RDS .................................................. 25
INSERTAR DATOS DE PRUEBA ............................................................................................. 31
PARTE III. DESARROLLO DE LA APLICACIÓN EN C# .................................................................. 32
CREAR EL PROYECTO ASP.NET CORE MVC .......................................................................... 32
INSTALAR ENTITY FRAMEWORK CORE ................................................................................ 35
CREAR LAS CLASES DEL MODELO UTILIZANDO POO ........................................................... 36
CREAR EL CONTEXTO DE ENTITY FRAMEWORK CORE ........................................................ 43
CONFIGURAR LA CONEXIÓN CON AWS RDS ....................................................................... 43
CREAR LAS TABLAS MEDIANTE MIGRACIONES ................................................................... 46
PARTE IV. IMPLEMENTACIÓN DE LAS OPERACIONES BANCARIAS CON MVC ......................... 49
CREAR EL CONTROLADOR DE CLIENTES .............................................................................. 49
CREAR LA VISTA PARA CONSULTAR CLIENTES .................................................................... 49
CREAR EL FORMULARIO DE REGISTRO DE CLIENTES ........................................................... 49
CREAR EL CONTROLADOR DE CUENTAS BANCARIAS .......................................................... 58
IMPLEMENTAR DEPÓSITOS Y RETIROS SIMULADOS ........................................................... 58
PARTE V. CONSTRUCCIÓN DEL MASHUP WEB CON SERVICIOS EXTERNOS ............................ 65
INTEGRAR LEAFLET Y OPENSTREETMAP PARA LOCALIZAR AGENCIAS ............................... 65
INTEGRAR OSRM PARA CALCULAR RUTAS HACIA LAS AGENCIAS ....................................... 73
INTEGRAR Frankfurter API PARA CONSULTAR TIPOS DE CAMBIO ...................................... 77
PARTE VI. INTERFAZ GENERAL DE EUREKABANK .................................................................... 86
CONSTRUIR EL MENÚ PRINCIPAL ........................................................................................ 86
PARTE VII. PRUEBAS Y VALIDACIÓN DEL SISTEMA .................................................................. 89
INSERTAR INFORMACIÓN DE PRUEBA EN LA BASE DE DATOS ........................................... 89
EJECUTAR LA APLICACIÓN ................................................................................................... 89
PLAN DE PRUEBAS FUNCIONALES ....................................................................................... 90
PRUEBAS DE INTEGRACIÓN ................................................................................................. 90
PARTE VIII. SEGURIDAD DEL SISTEMA ..................................................................................... 91
CONSIDERACIONES DE SEGURIDAD .................................................................................... 91
2

INCORPORAR AUTENTICACIÓN ........................................................................................... 91
PARTE IX. DESPLIEGUE DE LA APLICACIÓN EN AWS ................................................................ 92
ARQUITECTURA DE DESPLIEGUE PROPUESTA .................................................................... 92
PROCEDIMIENTO DE PUBLICACIÓN .................................................................................... 92
PARTE X. APLICACIÓN DE LA PROGRAMACIÓN ORIENTADA A OBJETOS ................................ 93
IDENTIFICACIÓN DE LOS PRINCIPIOS POO EN EUREKABANK .............................................. 93
ENCAPSULAMIENTO ............................................................................................................ 93
HERENCIA ............................................................................................................................ 94
POLIMORFISMO .................................................................................................................. 94
29.4. ABSTRACCIÓN ............................................................................................................. 95
PARTE XI. RESUMEN DE LA ARQUITECTURA TECNOLÓGICA ................................................... 95
¿CÓMO SE INTEGRAN TODAS LAS TECNOLOGÍAS? ............................................................. 95
FLUJO COMPLETO DE FUNCIONAMIENTO .......................................................................... 95
PARTE XII. ACTIVIDAD ACADÉMICA PARA LOS ESTUDIANTES ................................................. 96
TALLER PRÁCTICO: DESARROLLO DE UN MASHUP WEB PARA EUREKABANK .................... 96
ACTIVIDADES QUE DEBEN DESARROLLAR LOS ESTUDIANTES............................................. 96
RÚBRICA DE EVALUACIÓN ................................................................................................... 97
AMPLIACIÓN DEL PROYECTO EUREKABANK: IMPLEMENTACIÓN DE PAGOS MEDIANTE
CÓDIGOS QR A ESTABLECIMIENTOS COMERCIALES .................. ¡Error! Marcador no definido.
Ampliación del proyecto EurekaBank: pagos mediante códigos QR a establecimientos .... ¡Error!
Marcador no definido.
1. Objetivo de la nueva funcionalidad................................................................................... 100
2. Funcionamiento del pago QR ............................................................................................ 101
Experiencia del cliente ............................................................... ¡Error! Marcador no definido.
3. Arquitectura ampliada ...................................................................................................... 101
Componentes nuevos ........................................................................................................ 102
PARTE I. DISEÑO FUNCIONAL DEL SISTEMA DE PAGOS QR ...................................................... 103
4. Tipos de códigos QR que implementaremos .................................................................... 103
5. Flujo de negocio ................................................................................................................ 103
6. Reglas de negocio .............................................................................................................. 104
PARTE II. AMPLIAR LA BASE DE DATOS SQL SERVER EN AWS ................................................... 105
7. Crear la entidad Establecimiento ...................................................................................... 105
8. Crear la entidad SolicitudPagoQR ..................................................................................... 105
¿Por qué utilizar un token? ............................................................................................... 106
3

9. Crear la entidad PagoQR ................................................................................................... 106
Estados posibles ................................................................................................................ 107
10. Ampliar EurekaBankContext ........................................................................................... 107
11. Crear la migración ........................................................................................................... 108
PARTE III. GENERACIÓN DE CÓDIGOS QR.................................................................................. 108
12. Instalar la biblioteca QRCoder ......................................................................................... 108
13. Crear el servicio de generación QR ................................................................................. 108
13.1. Registrar el servicio .................................................................................................. 109
14. Crear un ViewModel para generar el QR ........................................................................ 109
15. Crear el servicio de solicitudes QR .................................................................................. 110
¿Qué sucede al generar una solicitud? ............................................................................. 111
PARTE IV. CONTROLADOR PARA GENERAR EL QR DEL ESTABLECIMIENTO .............................. 111
16. Crear PagosQRController ................................................................................................ 111
17. Crear la vista para generar solicitudes ............................................................................ 113
18. Mostrar el QR generado .................................................................................................. 114
PARTE V. ESCANEAR EL QR DESDE EL TELÉFONO ...................................................................... 115
19. Incorporar el escáner QR................................................................................................. 115
20. Crear la vista de escaneo ................................................................................................. 116
Resultado ........................................................................................................................... 117
PARTE VI. CONFIRMAR Y EJECUTAR EL PAGO ........................................................................... 118
21. Vista de confirmación ...................................................................................................... 118
$ 25,00 USD .................................................................................... ¡Error! Marcador no definido.
22. Crear la vista ConfirmarPago.cshtml ............................................................................... 118
23. Implementar el servicio transaccional de pagos QR ....................................................... 119
23.1. Crear PagoQRService.cs ........................................................................................... 120
23.2. Explicación del algoritmo ......................................................................................... 123
23.3. Consideraciones importantes .................................................................................. 123
24. Incorporar la acción Confirmar en el controlador........................................................... 123
PARTE VII. COMPROBANTE E HISTORIAL DE PAGOS ................................................................. 124
25. Generar el comprobante de pago ................................................................................... 124
$25,00 USD ..................................................................................... ¡Error! Marcador no definido.
25.1. Crear el controlador del comprobante .................................................................... 124
26. Consultar el historial de pagos QR .................................................................................. 125
PARTE VIII. SEGURIDAD DEL PAGO QR ...................................................................................... 126
4

27. Amenazas que debemos prevenir ................................................................................... 126
PARTE IX. PRUEBAS DEL NUEVO MÓDULO ............................................................................... 126
28. Casos de prueba .............................................................................................................. 126
PARTE X. INTEGRACIÓN COMPLETA DEL PROYECTO ................................................................ 127
29. Menú actualizado de EurekaBank ................................................................................... 127
30. Arquitectura final del Mashup EurekaBank .................................................................... 127
31. Resultado del proyecto ampliado ................................................................................... 127
32. Recomendación para completar el proyecto .................................................................. 128
Mashup Web: búsqueda de la mejor ruta hacia una agencia EurekaBank¡Error! Marcador
no definido.
1. Arquitectura del Mashup Web ...................................................................................... 129
2. Base de datos MySQL en AWS ...................................................................................... 130
Tabla Agencias ................................................................................................................ 130
Datos ficticios de ejemplo ............................................................................................... 130
3. Modelo Entity Framework Core .................................................................................... 130
Models/Agencia.cs ........................................................................................................... 130
Data/EurekaBankContext.cs .......................................................................................... 131
Configuración en Program.cs ......................................................................................... 131
Connection string ............................................................................................................ 132
4. Crear el controlador de agencias ................................................................................... 132
Controllers/AgenciasController.cs ................................................................................. 132
5. Crear la interfaz del mapa.............................................................................................. 133
Views/Home/Agencias.cshtml ......................................................................................... 133
HomeController.cs .......................................................................................................... 134
6. Geolocalización del cliente .............................................................................................. 134
wwwroot/js/agencias.js .................................................................................................... 134
7. Consultar agencias y mostrarlas en el mapa................................................................. 135
8. Determinar la agencia más conveniente ........................................................................ 136
Comparar las agencias por tiempo estimado ................................................................ 136
9. Mostrar la comparación de agencias .................................. ¡Error! Marcador no definido.
10. Calcular y dibujar rutas alternativas hacia una agencia ........................................... 139
Dibujar cada ruta y distinguir la recomendada ........................................................... 142
11. Resultado visual esperado ............................................................................................ 144
12. ¿Cómo se integra el Mashup? ...................................................................................... 144
5

Flujo completo de ejecución ............................................................................................... 144
13. Mejoras recomendadas para el proyecto académico ................................................. 145
14. Consideraciones de seguridad y calidad ...................................................................... 145
15. Documentación técnica ................................................................................................. 145
PARTE PRÁCTICA TRES ................................................................ ¡Error! Marcador no definido.
Mashup Web: búsqueda de la mejor ruta hacia una agencia EurekaBank¡Error! Marcador no
definido.
1. Arquitectura del Mashup Web ............................................... ¡Error! Marcador no definido.
2. Base de datos MySQL en AWS ............................................... ¡Error! Marcador no definido.
Tabla Agencias ........................................................................ ¡Error! Marcador no definido.
Datos ficticios de ejemplo ...................................................... ¡Error! Marcador no definido.
3. Modelo Entity Framework Core ............................................. ¡Error! Marcador no definido.
Models/Agencia.cs ................................................................. ¡Error! Marcador no definido.
Data/EurekaBankContext.cs................................................... ¡Error! Marcador no definido.
Configuración en Program.cs ................................................. ¡Error! Marcador no definido.
Connection string ................................................................... ¡Error! Marcador no definido.
4. Crear el controlador de agencias ........................................... ¡Error! Marcador no definido.
Controllers/AgenciasController.cs ......................................... ¡Error! Marcador no definido.
5. Crear la interfaz del mapa ...................................................... ¡Error! Marcador no definido.
Views/Home/Agencias.cshtml ............................................... ¡Error! Marcador no definido.
HomeController.cs ................................................................. ¡Error! Marcador no definido.
6. Geolocalización del cliente ..................................................... ¡Error! Marcador no definido.
wwwroot/js/agencias.js ......................................................... ¡Error! Marcador no definido.
7. Consultar agencias y mostrarlas en el mapa .......................... ¡Error! Marcador no definido.
8. Determinar la agencia más conveniente ................................ ¡Error! Marcador no definido.
Comparar las agencias por tiempo estimado......................... ¡Error! Marcador no definido.
9. Mostrar la comparación de agencias ..................................... ¡Error! Marcador no definido.
10. Calcular y dibujar rutas alternativas hacia una agencia ....... ¡Error! Marcador no definido.
Dibujar cada ruta y distinguir la recomendada ...................... ¡Error! Marcador no definido.
11. Resultado visual esperado ................................................... ¡Error! Marcador no definido.
12. ¿Cómo se integra el Mashup? .............................................. ¡Error! Marcador no definido.
Flujo completo de ejecución ...................................................... ¡Error! Marcador no definido.
13. Mejoras recomendadas para el proyecto académico .......... ¡Error! Marcador no definido.
14. Consideraciones de seguridad y calidad .............................. ¡Error! Marcador no definido.
6

15. Documentación técnica ........................................................ ¡Error! Marcador no definido.
CONCLUSIONES ......................................................................................................................... 146
RECOMENDACIONES ACADÉMICAS .......................................................................................... 146
BIBLIOGRAFÍA Y DOCUMENTACIÓN TÉCNICA ........................................................................... 146
7

ÍNDICE DE IMÁGENES
Figura 1. Esquema de una aplicación web híbrida ...................................................................... 11
8

ÍNDICE DE TABLAS
No se encuentran elementos de tabla de ilustraciones.
9

MASHUP WEB EUREKABANK con C SHARE, SQL EN
LA NUBE, ENTITY FRAMEWORK Y MVC
INTRODUCCIÓN
Los desarrolladores de aplicaciones web en la actualidad, pueden simplificar su trabajo
utilizando contenidos provenientes de componentes de software, conocidos como API’s, los
mismo que son desarrollados por terceros y son accesibles mediante internet de una manera
libre o con algún aporte económico. La API’s tienen como propósito, empaquetar
funcionalidades y tareas independientes, que pueden ser integradas a otras aplicaciones sin
tener que crearlas y probarlas. El presente trabajo pretende demostrar la utilidad funcional de
las API’s integrándolas en una aplicación, relacionada con apuestas dentro de la disciplina del
futbol, que muestra la integración e interoperabilidad de varias interfaces de programación de
aplicaciones.
En este taller se desarrollará paso a paso una aplicación web básica para una institución
financiera ficticia denominada EurekaBank, utilizando el lenguaje de programación C# (C
Sharp), el patrón arquitectónico MVC, programación orientada a objetos (POO), ORM mediante
Entity Framework Core y una base de datos SQL Server alojada en Amazon Web Services (AWS)
y servicios web externos. El propósito es que los estudiantes comprendan cómo construir una
aplicación web que no solamente gestione información almacenada en una base de datos
propia, sino que también pueda consumir e integrar información proporcionada por servicios
externos mediante API REST.
Un mashup es una aplicación o servicio web que combina datos, funcionalidades o contenido
de múltiples fuentes externas —normalmente mediante servicios web y APIs— para crear una
nueva aplicación unificada. Los servicios web (como REST o SOAP) actúan como los bloques o
conectores que permiten obtener e intercambiar esa información. Esta integración de diferentes
fuentes de información y funcionalidades en una sola aplicación constituye el concepto
fundamental de un Mashup Web.
La aplicación permitirá consultar información bancaria, visualizar movimientos financieros,
registrar depósitos y retiros, y consultar tasas de conversión de monedas proporcionadas por un
servicio externo. El proyecto tendrá un enfoque académico y permitirá que los estudiantes
comprendan cómo construir un Mashup Web integrando servicios propios del banco con servicios
externos disponibles mediante servicios web usando el protocolo SOAP o el estilo arquitectónico
RestFul mediante API REST.
OBJETIVOS
Los principales objetivos de un mashup web son crear servicios nuevos a partir de fuentes
existentes, centralizar información en una sola interfaz y acelerar el desarrollo reutilizando API
o datos externos.
OBJETIVO GENERAL
Desarrollar una aplicación web Mashup para EurekaBank que permita a los clientes de
EurekaBank consultar información de sus cuentas bancarias, revisar movimientos financieros,
consultar agencias bancarias y obtener información complementaria mediante servicios
externos, integrando diferentes tecnologías de desarrollo de software.
10

OBJETIVOS ESPECÍFICOS
1. Diseñar e implementar una aplicación web utilizando C hare.
2. Aplicar el patrón arquitectónico MVC para separar la presentación, la lógica de negocio
y el acceso a datos.
3. Implementar los principios fundamentales de POO: encapsulamiento, abstracción,
herencia y polimorfismo.
4. Diseñar una base de datos SQL alojada en un servidor en la nube.
5. Utilizar Entity Framework para gestionar la persistencia de objetos Java.
6. Consumir servicios web REST o SOAP externos mediante solicitudes HTTP.
7. Integrar información bancaria propia con información financiera externa.
8. Implementar operaciones bancarias básicas con controles de validación y seguridad.
DEFINICIÓN
Un mashup web es una aplicación o sitio web que combina datos, funcionalidades o servicios
de múltiples fuentes para crear un nuevo servicio o experiencia. Los mashups generalmente
integran APIs (Interfaces de Programación de Aplicaciones) de diferentes servicios para mostrar
información de manera unificada o para realizar nuevas funciones que no están disponibles en
los servicios individuales.
Figura 1. Esquema de una aplicación web híbrida
Fuente: Basado en (Florian Daniel, 2009)
Por ejemplo, un mashup web podría tomar datos de un servicio de mapas (como Google Maps),
combinarlos con información de listados de propiedades inmobiliarias de otro sitio web, y
presentar un mapa interactivo que muestre propiedades en venta o alquiler en una ciudad
determinada.
11

Los mashups son comunes en el desarrollo web porque permiten a los desarrolladores
aprovechar y combinar tecnologías existentes para crear aplicaciones más completas y útiles sin
tener que desarrollar todas las funcionalidades desde cero.
CARACTERÍSTICAS
Un mashup web debe tener las siguientes características clave:
1. Integración de múltiples fuentes: Combina datos, servicios o funcionalidades de varias
fuentes a través de APIs o feeds de datos. Esto es fundamental para la creación del
mashup, ya que es lo que le permite ofrecer una experiencia única o unificada.
2. Interactividad: Los mashups web suelen ser interactivos, permitiendo a los usuarios
interactuar con los datos combinados, como filtrar, buscar o personalizar la vista según
sus preferencias.
3. Usabilidad: Debe ser fácil de usar, con una interfaz de usuario clara y accesible. La
integración de diferentes servicios debe ser fluida, sin que el usuario necesite
conocimientos técnicos para navegar o utilizar la aplicación.
4. Reutilización de datos y servicios: Aprovecha datos y servicios existentes en la web, lo
que permite crear aplicaciones complejas sin necesidad de desarrollar nuevas
funcionalidades desde cero.
5. Actualización en tiempo real: Idealmente, un mashup debería ser capaz de mostrar
datos en tiempo real o casi en tiempo real, actualizándose automáticamente cuando las
fuentes de datos subyacentes cambian.
6. Personalización: Los usuarios deben poder personalizar la forma en que se presentan
los datos o interactuar con la aplicación según sus necesidades o preferencias.
7. Escalabilidad: Debe ser capaz de manejar grandes volúmenes de datos o tráfico,
especialmente si se basa en múltiples servicios externos que pueden tener limitaciones
en términos de uso.
8. Seguridad y gestión de API: Como los mashups dependen de APIs externas, deben
manejar correctamente las claves de API, la autenticación, y garantizar que los datos se
transmitan de manera segura.
9. Documentación y soporte: Un buen mashup debe estar bien documentado, tanto para
los desarrolladores que lo crean como para los usuarios finales, facilitando su
comprensión y uso.
Estas características permiten que un mashup web sea funcional, eficiente y ofrezca una
experiencia de usuario rica y útil.
VENTAJAS Y DESVENTAJAS AL DESARROLLAR UN
MASHUP WEB
Al considerar estas ventajas y desventajas, los desarrolladores pueden tomar decisiones
informadas sobre cuándo y cómo utilizar mashups web en sus proyectos.
VENTAJAS DE DESARROLLAR UN MASHUP WEB:
1. Rapidez en el desarrollo: Al reutilizar APIs y servicios existentes, se reduce
significativamente el tiempo de desarrollo, permitiendo lanzar aplicaciones
rápidamente.
2. Reducción de costos: Al no tener que desarrollar todas las funcionalidades desde cero,
se pueden ahorrar costos asociados al desarrollo, mantenimiento y actualización de la
aplicación.
12

3. Innovación y creatividad: La combinación de diferentes fuentes de datos permite crear
nuevas experiencias y servicios innovadores que pueden no haber sido pensados
originalmente por los proveedores de esos datos.
4. Flexibilidad: Los mashups permiten una gran flexibilidad, ya que se pueden integrar
servicios de diferentes proveedores, adaptando la aplicación según las necesidades
específicas.
5. Mejora de la experiencia del usuario: Al unificar datos y servicios en una sola plataforma,
los usuarios pueden acceder a toda la información que necesitan en un solo lugar,
mejorando la usabilidad y eficiencia.
6. Escalabilidad: Es fácil agregar nuevas fuentes de datos o funcionalidades a un mashup,
lo que permite que la aplicación crezca y evolucione con el tiempo.
DESVENTAJAS DE DESARROLLAR UN MASHUP WEB:
1. Dependencia de terceros: Los mashups dependen de las APIs y servicios de terceros, lo
que significa que cualquier cambio, interrupción o descontinuación en esos servicios
puede afectar negativamente la funcionalidad del mashup.
2. Problemas de rendimiento: Si los servicios externos son lentos o inestables, esto puede
impactar en el rendimiento general del mashup, causando retrasos o fallas en la
aplicación.
3. Limitaciones de uso: Las APIs de terceros suelen tener limitaciones en cuanto al número
de llamadas permitidas o al volumen de datos que se pueden acceder, lo que puede
restringir la escalabilidad del mashup.
4. Seguridad y privacidad: La integración de múltiples fuentes de datos puede presentar
riesgos de seguridad, especialmente si se manejan datos sensibles. Además, puede
haber desafíos relacionados con la protección de la privacidad de los usuarios.
5. Mantenimiento continuo: Dado que los mashups dependen de servicios externos que
pueden cambiar o actualizarse, es necesario realizar un mantenimiento continuo para
asegurar que la aplicación siga funcionando correctamente.
6. Problemas de compatibilidad: Integrar servicios de diferentes proveedores puede
resultar en problemas de compatibilidad, especialmente si las APIs o formatos de datos
no son estándar o están mal documentados.
7. Licencias y derechos de uso: Es necesario asegurarse de que se respeten las licencias y
términos de uso de las APIs y servicios utilizados, lo que puede limitar lo que se puede
hacer con los datos o servicios.
MODELO DE UN MASHUP WEB BÁSICO
Un modelo básico de un mashup web puede consistir en la integración de dos o más servicios
para crear una nueva aplicación que proporcione valor añadido al usuario. Aquí te dejo un
ejemplo sencillo de cómo podría estructurarse un mashup web básico:
DESCRIPCIÓN
Este mashup toma datos de dos fuentes principales: una API de mapas (como Google Maps) y
una API de reseñas de restaurantes (como Yelp) para mostrar a los usuarios un mapa interactivo
donde pueden buscar agencias bancarias en su área, ver su ubicación en el mapa y leer reseñas
de otros usuarios del banco.
13

COMPONENTES DEL MASHUP
1. Front-end (Interfaz de Usuario)
▪ HTML/CSS/JavaScript: La interfaz de usuario se construye utilizando tecnologías web
básicas. El HTML estructura la página, CSS la estiliza, y JavaScript maneja la
interactividad.
▪ Mapa interactivo: Utilizando la API de Google Maps, el mashup muestra un mapa
donde se resaltan los restaurantes disponibles.
▪ Panel de resultados: Una sección donde se muestran los detalles del restaurante,
incluyendo nombre, dirección, y calificaciones.
2. Back-end (Servidor)
▪ API de Google Maps: Para mostrar la ubicación de los restaurantes y permitir la
búsqueda por ubicación.
▪ API de Yelp: Para obtener reseñas, calificaciones, y detalles adicionales de los
restaurantes.
▪ Servidor: Un servidor sencillo (puede ser Node.js, Python con Flask, etc.) que recibe
las solicitudes del front-end, consulta las APIs y devuelve los datos procesados al
usuario.
3. Flujo de Trabajo
▪ Solicitud de búsqueda: El usuario ingresa una ubicación o un tipo de comida en un
formulario de búsqueda.
▪ Llamada a APIs: El servidor recibe la solicitud y realiza dos llamadas API: una a Google
Maps para obtener la ubicación de los restaurantes y otra a Yelp para obtener las
reseñas.
▪ Combinación de datos: El servidor combina los datos obtenidos de ambas APIs y los
envía de vuelta al front-end.
▪ Visualización: El front-end recibe los datos, marca los restaurantes en el mapa y
muestra la información adicional (reseñas, calificaciones) en el panel de resultados.
FUNCIONALIDADES PRINCIPALES
La aplicación tendrá los siguientes módulos:
Tabla 1. Funcionalidades del Mashup EureBank en Cshare y SQL.
Módulo Funcionalidad
Autenticación Iniciar sesión y validar las credenciales del cliente.
Clientes Registrar, consultar y actualizar información de clientes.
Cuentas Consultar cuentas bancarias y sus saldos.
Movimientos Consultar depósitos, retiros y transferencias simuladas.
Agencias Consultar las agencias registradas en la base de datos.
Mapa Visualizar las agencias en un mapa mediante Leaflet y OpenStreetMap.
Geolocalización Identificar la ubicación del usuario mediante Geolocation API.
Rutas Consultar rutas alternativas hacia las agencias mediante OSRM.
Tipo de cambio Consultar cotizaciones mediante Frankfurter API.
Importante: El sistema será una simulación académica. No realizará transferencias bancarias
reales ni procesará dinero de clientes.
¿POR QUÉ SE CONSIDERA UN MASHUP WEB?
Un Mashup Web es una aplicación que combina información y funcionalidades provenientes de
diferentes fuentes o servicios para construir una solución integrada.
14

En EurekaBank tendrá:
Figura 2 Arquitectura conceptual del Mashup EurekaBank.
La aplicación combina información bancaria almacenada en AWS con servicios externos de
mapas, geolocalización, cálculo de rutas y cotizaciones monetarias.
15

PARTE PRÁCTICA
¿QUÉ ES UN MASHUP WEB EUREKABANK?
Un Mashup Web es una aplicación que combina información, funcionalidades o servicios
procedentes de diferentes fuentes para proporcionar una solución integrada. En este ejemplo,
un cliente ingresa a EurekaBank y puede consultar:
• Su nombre y datos personales.
• Sus cuentas bancarias.
• El saldo disponible de su cuenta.
• Los últimos movimientos financieros.
• El valor equivalente de su saldo en dólares, euros u otras monedas.
• La tasa de cambio obtenida de un servicio web externo.
La información bancaria proviene de la base de datos MySQL de EurekaBank en el gestor de base
de datos MySQL que se encuentra alojado en Amazon Web Services, mientras que las tasas de
conversión se obtienen de un servicio REST externo. Esto permite demostrar que una aplicación
Mashup puede integrar servicios propios y servicios de terceros.
TECNOLOGÍAS Y HERRAMIENTAS QUE SE UTILIZARÁN
Para desarrollar el proyecto se propone una arquitectura Core .Net empresarial basada en ASP
.NET Core MVC, IIS y Entity Framework, Amazon RDS.
Tabla 2. Tecnologías y herramientas a utilizar en el Mashup EureBank.
Tecnología Aplicación dentro del proyecto
C# Lenguaje de programación.
ASP.NET Core MVC Desarrollo de la aplicación web.
.NET 10 Plataforma de ejecución propuesta.
Entity Framework Core ORM para acceder a SQL Server.
SQL Server Sistema gestor de base de datos.
Amazon RDS Servicio de base de datos SQL en la nube.
Amazon EC2 o servicio de Publicación de la aplicación.
alojamiento compatible
HTML5 Estructura de las páginas.
CSS3 Presentación visual.
Bootstrap Diseño adaptable.
JavaScript Interactividad del navegador.
Leaflet Visualización de mapas.
OpenStreetMap Información cartográfica.
OSRM Cálculo de rutas.
Frankfurter API Consulta de tipos de cambio.
JSON Intercambio de información entre servicios.
REST Comunicación entre componentes y servicios externos.
16

ENTORNO DE DESARROLLO PROPUESTO:
▪ Visual Studio 2022 actualizado o posterior.
▪ .NET SDK 10.
▪ SQL Server.
▪ SQL Server Management Studio (SSMS).
▪ Cuenta AWS.
▪ Git para control de versiones.
Se utilizará ASP.NET Core MVC y Entity Framework Core Code First, de manera que las clases de
C# permitan definir la estructura de la base de datos.
PARTE I. ANÁLISIS Y DISEÑO DEL SISTEMA
Un mashup bancario integra datos y servicios de múltiples fuentes financieras (cuentas, tarjetas,
préstamos, pagos, tasas de cambio o presupuestos) mediante APIs o conectores para ofrecer
una vista unificada y nuevas funciones al usuario.
DESCRIPCIÓN GENERAL DEL CASO PRÁCTICO
Antes de programar, es necesario establecer qué funcionalidades tendrá la aplicación.
EurekaBank es una institución financiera que desea desarrollar una aplicación web para ofrecer
a sus clientes servicios básicos de consulta y gestión bancaria. Actualmente, la institución
dispone de una base de datos SQL en la nube que almacena información de sus clientes, cuentas
bancarias y movimientos financieros. Adicionalmente, desea incorporar información financiera
procedente de servicios externos, específicamente tasas de conversión monetaria. La institución
necesita que los usuarios puedan acceder a una plataforma web desde un navegador, consultar
sus cuentas, revisar sus movimientos, registrar operaciones bancarias simuladas y conocer el
equivalente de sus saldos en otras monedas. Para conseguirlo, se propone construir un Mashup
Web que integre los datos propios de EurekaBank con un servicio externo de conversión
monetaria.
REQUERIMIENTOS FUNCIONALES
Los requerimientos funcionales describen las operaciones que podrá realizar el cliente, al
desarrollar un mashup (una aplicación web o de software que combina datos, funcionalidades
o interfaces de dos o más fuentes externas, como APIs o servicios), los requerimientos
funcionales son las especificaciones que definen qué debe hacer el mashup, cómo debe
integrar esas fuentes y qué acciones o respuestas debe entregar al usuario.
Aspectos clave en un mashup
▪ Consumo e integración de fuentes: Qué APIs, feeds o servicios externos debe consultar
y cómo combinar sus datos.
▪ Transformación y reglas de negocio: Cómo filtrar, cruzar, calcular o formatear la
información recibida antes de mostrarla.
▪ Interacción del usuario: Qué acciones puede realizar el usuario (buscar, filtrar en un
mapa, comparar precios, guardar vistas) y qué respuesta espera.
▪ Sincronización y eventos: Cómo reacciona el mashup cuando cambia un dato o
interactúa con un componente (por ejemplo, hacer clic en un marcador y actualizar un
panel de detalles).
Restricción académica: El proyecto será un prototipo educativo. No se conectará a sistemas
bancarios reales ni procesará dinero verdadero. La conversión monetaria será informativa y no
modificará los saldos bancarios.
17

Tabla 3. Requerimientos funcionales identificados para el Mashup EurekaBank.
Código Requerimiento Descripción
RF01 Autenticación El cliente podrá ingresar al sistema.
RF02 Registrar clientes El administrador podrá registrar clientes.
RF03 Consultar clientes Consultar los datos de un cliente.
RF04 Consultar cuentas Visualizar las cuentas bancarias asociadas.
RF05 Consultar saldo Consultar el saldo disponible de una cuenta.
RF06 Registrar depósitos Registrar depósitos simulados.
RF07 Registrar retiros Registrar retiros simulados, previa validación del saldo.
RF08 Consultar Consultar el historial de operaciones.
movimientos
RF09 Consultar agencias Obtener las agencias desde AWS RDS.
RF10 Visualizar mapa Mostrar las agencias mediante un mapa interactivo.
RF11 Calcular rutas Obtener rutas alternativas hacia una agencia.
RF12 Consultar divisas Consultar cotizaciones de monedas mediante una API
externa.
REQUERIMIENTOS NO FUNCIONALES
A diferencia de los requerimientos no funcionales (como rendimiento, seguridad o
disponibilidad), los funcionales se enfocan en el comportamiento observable y las operaciones
del sistema.
1. La aplicación deberá funcionar desde un navegador web.
2. La información bancaria deberá almacenarse en AWS.
3. La comunicación entre la aplicación y la base de datos deberá estar cifrada.
4. Las contraseñas deberán almacenarse utilizando algoritmos de hash seguros.
5. El sistema deberá implementar validaciones del lado del servidor.
6. Se utilizará Entity Framework Core para el acceso a datos.
7. Se aplicará separación de responsabilidades mediante MVC.
8. Las operaciones financieras simuladas deberán ejecutarse mediante transacciones de
base de datos.
9. Las API externas deberán consumirse mediante HTTPS.
10. Las credenciales de acceso a AWS no deberán almacenarse en el repositorio Git.
ACTORES DEL SISTEMA
Los actores de un sistema mashup web son las entidades, personas o sistemas que interactúan
en la creación, provisión, integración y consumo de una aplicación web híbrida (mashup). Para
entender cómo funciona el ecosistema de un mashup, se dividen en tres roles principales:
Tabla 4. Actores del sistema Mashup Web EurekaBank.
Actor Descripción Actividades
Cliente Persona que utiliza los Iniciar sesión, consultar cuentas, revisar
servicios de EurekaBank. movimientos y realizar operaciones
simuladas.
Administrador Responsable de la Gestionar clientes, cuentas y supervisar
administración del sistema. operaciones.
Servicio REST Sistema externo de Proporcionar tasas de cambio monetario.
externo información financiera.
Base de datos Fuente interna de Almacenar clientes, cuentas y
MySQL información. movimientos.
18

CASOS DE USO PRINCIPALES
Los casos de uso principales de un sistema mashup web consisten en integrar datos, servicios o
interfaces de distintas fuentes (mediante API o servicios web) para crear una aplicación híbrida
con mayor valor visual o funcional
Figura 3 Casos de Uso del Mashup EurekaBank.
DISEÑO ARQUITECTÓNICO MVC
Uno de los objetivos más importantes del taller es que los estudiantes comprendan cómo
organizar una aplicación web utilizando el patrón arquitectónico Modelo-Vista-Controlador.
¿QUÉ ES MVC?
El patrón MVC divide la aplicación en tres componentes fundamentales, es un patrón
arquitectónico que divide una aplicación en tres componentes fundamentales:
1. Modelo (Model): es el componente que representa y gestiona los datos, el estado y
las reglas de negocio de una aplicación.
2. Vista (View): representa la interfaz gráfica mediante la cual interactúa el usuario, ,
la vista es el componente encargado de la presentación visual de los datos y de
mostrar la interfaz con la que interactúa el usuario.
3. Controlador (Controller): recibe las solicitudes del usuario, coordina las
operaciones y determina qué vista debe mostrarse, es el componente intermediario
que recibe las entradas o solicitudes del usuario, coordina el flujo de la aplicación,
solicita o envía datos al modelo y selecciona qué vista mostrar como respuesta.
19

Figura 4 Diseño Arquitectónico MVC del Mashup EurekaBank.
RESPONSABILIDADES DE CADA COMPONENTE
A. Modelo (Model)
Contiene:
▪ Las clases que representan las entidades bancarias.
▪ Las propiedades de cada entidad.
▪ Las relaciones entre las entidades.
▪ Las reglas del negocio.
▪ Las validaciones de los datos.
Ejemplo: la clase Cuenta representa una cuenta bancaria de EurekaBank.
B. Vista (View)
Es la interfaz gráfica que utiliza el cliente.
Ejemplos:
▪ Formulario de inicio de sesión.
▪ Página de consulta de cuentas.
▪ Página de movimientos.
▪ Página de consulta de agencias.
▪ Página de mapas.
Se implementará mediante archivos .cshtml, utilizando Razor.
C. Controlador (Controller)
Recibe las solicitudes HTTP del navegador.
Por ejemplo:
Cuando el cliente selecciona la opción Consultar cuentas:
1. El navegador envía una solicitud.
2. CuentasController recibe la solicitud.
3. El controlador consulta el modelo mediante Entity Framework.
4. Entity Framework genera la consulta SQL.
5. SQL Server devuelve los registros.
6. El controlador envía los datos a la vista.
7. La vista presenta las cuentas al cliente.
20

EJEMPLO DE FUNCIONAMIENTO DE MVC
Suponga que un cliente desea consultar su saldo bancario.
Paso 1. Vista
El cliente ingresa a la página web y selecciona la opción «Consultar saldo».
Paso 2. Controlador
El navegador envía una petición HTTP al servlet:
/cuentas?idCliente=1
El servlet recibe la solicitud y llama al servicio correspondiente.
Paso 3. Modelo
El servicio consulta la cuenta bancaria utilizando el repositorio JPA.
Paso 4. ORM
Hibernate transforma la consulta de objetos Java en una consulta SQL que se ejecuta sobre
MySQL.
Paso 5. Respuesta
El servicio devuelve el saldo al controlador.
Paso 6. Vista
El controlador envía los datos a una página JSP que presenta la información al cliente. La
principal ventaja es que cada componente tiene una responsabilidad definida.
DISEÑO DE LA PROGRAMACIÓN ORIENTADA A OBJETOS (POO)
La aplicación debe construirse mediante clases y objetos que representen los elementos del
negocio bancario.
IDENTIFICACIÓN DE CLASES
Se proponen las siguientes clases:
Tabla 5. Clases del sistema Mashup Web EurekaBank.
Clase Responsabilidad Atributos principales
Cliente Representar al cliente bancario. id, nombre, apellido, correo, usuario.
Cuenta Representar una cuenta bancaria. id, número, tipo, saldo, estado.
Movimiento Representar una operación id, tipo, valor, fecha, descripción.
financiera.
Usuario Representar las credenciales de id, usuario, passwordHash, rol.
acceso.
Conversion Representar una conversión monedaOrigen, monedaDestino, tasa,
monetaria. importe.
TasaCambio Representar una tasa obtenida monedaBase, monedaDestino, tasa,
externamente. fecha.
21

RELACIONES ENTRE LAS CLASES
• Un cliente puede tener varias cuentas bancarias.
• Una cuenta bancaria pertenece a un cliente.
• Una cuenta puede registrar muchos movimientos.
• Un movimiento pertenece a una cuenta.
• Un cliente dispone de credenciales de autenticación.
• Una conversión monetaria utiliza una tasa obtenida de un servicio externo.
APLICACIÓN DE LOS CUATRO PILARES DE POO
En un mashup web (una aplicación que combina datos, funcionalidades o vistas de múltiples
fuentes o APIs externas en una sola interfaz), los cuatro pilares de la programación orientada a
objetos (POO) organizan conectores, modelos de datos y componentes visuales.
Tabla 6. Aplicación de los cuatro pilares de POO en el Mashup Web EurekaBank.
Pilar Aplicación en EurekaBank Ejemplo
Encapsulamiento Proteger los atributos de las clases. p rivate BigDecimal saldo.
Abstracción Representar conceptos bancarios Clase Cuenta.
sin mostrar detalles internos.
Herencia Reutilizar características de una Tipos de cuenta que heredan de
clase general. una clase base, si el diseño lo
requiere.
Polimorfismo Permitir comportamientos Distintos métodos de cálculo o
diferentes mediante una misma validación de operaciones.
interfaz.
Es importante que los estudiantes no utilicen herencia artificialmente. En este proyecto,
la composición y las interfaces también son mecanismos importantes de reutilización y
diseño orientado a objetos.
DISEÑO DE LA BASE DE DATOS
El diseño de la base de datos es el proceso de definir cómo se estructuran, organizan, relacionan
y almacenan los datos de un sistema de información para que sean precisos, accesibles y fáciles
de mantener. El diseño de la base de datos para un mashup web debe combinar datos propios
de la aplicación con información externa (APIs, feeds o mapas), reduciendo llamadas repetitivas
a terceros y conservando trazabilidad, puede profundizar en el modelado relacional para
aplicaciones web con Cómo diseñar una base de datos para aplicaciones web.
La base de datos se denominará:
eurekabank_db
Etapas principales
▪ Diseño conceptual: Identifica las entidades principales, sus atributos y las relaciones
entre ellas a partir de los requisitos del negocio. Suele representarse con diagramas
entidad-relación (ER).
▪ Diseño lógico: Adapta el modelo conceptual a un modelo de base de datos concreto
(por ejemplo, relacional), definiendo tablas, claves primarias, claves foráneas y reglas de
integridad.
22

▪ Diseño físico: Especifica cómo se implementan esas estructuras en el sistema de gestión
y en el almacenamiento real, incluyendo tipos de datos, índices y optimización del
rendimiento.
Se utilizará una base de datos denominada: EurekaBankDB
FUNCIONES PRINCIPALES EN EL MASHUP
▪ Consolidación de esquemas: Cada API externa entrega datos en distintos formatos
(JSON, XML) y con nombres diferentes. El modelo relacional crea tablas propias para
unificar estos criterios bajo una estructura coherente.
▪ Vinculación mediante claves (PK/FK): Permite cruzar datos de distintos servicios. Por
ejemplo, el ID de un usuario obtenido de una red social (Clave Primaria) se relaciona
con sus ubicaciones guardadas desde una API de mapas (Clave Foránea).
▪ Persistencia y caché local: Guardar los datos estructurados en tablas relacionales evita
consultar las APIs externas en cada recarga de página, mejorando la velocidad y
respetando los límites de peticiones (rate limits).
▪ Consultas complejas: Facilita filtrar, ordenar y cruzar información de distintas fuentes
usando SQL, algo difícil de lograr directamente sobre respuestas crudas de varias APIs
a la vez.
MODELO RELACIONAL PROPUESTO
Un modelo relacional en un mashup web define la estructura de la base de datos interna
que almacena, vincula y normaliza la información proveniente de múltiples fuentes
externas (APIs, servicios web o feeds) para presentarla como una aplicación unificada.
Se crearán cuatro tablas principales:
1. clientes
2. usuarios
3. cuentas
4. movimientos
Figura 5 Modelo Relacional en el Mashup EurekaBank.
23

ENTIDADES PRINCIPALES
En el diseño de un modelo entidad-relación (MER), las entidades principales son los objetos,
personas, lugares, eventos o conceptos fundamentales del negocio sobre los que el sistema
necesita almacenar información relevante y que articulan la estructura de la base de datos.
Suelen identificarse como los sustantivos clave del dominio y suelen corresponderse con
entidades fuertes (independientes) o núcleos del proceso
Tabla 7. Entidades principales para el Mashup EurekaBank.
Entidad Descripción Atributos principales
Cliente Información de los IdCliente, Identificacion, Nombres, Apellidos,
clientes. Correo
Cuenta Cuentas bancarias. IdCuenta, NumeroCuenta, TipoCuenta, Saldo,
IdCliente
Movimiento Operaciones bancarias. IdMovimiento, Tipo, Valor, Fecha, IdCuenta
Agencia Agencias del banco. IdAgencia, Nombre, Direccion, Latitud, Longitud
Usuario Credenciales de acceso. IdUsuario, Correo, PasswordHash, IdCliente
MODELO ENTIDAD-RELACIÓN
El modelo entidad-relación (ER) de un mashup web se enfoca en estructurar cómo la aplicación
combina datos propios con información proveniente de múltiples fuentes externas (APIs, feeds
RSS o servicios web) para crear una nueva funcionalidad.
Figura 6. Modelo Entidad Relación del Mashup EurekaBank.
24

Las relaciones principales son:
▪ Un cliente puede tener varias cuentas.
▪ Una cuenta pertenece a un cliente.
▪ Una cuenta puede registrar varios movimientos.
▪ Un cliente puede tener un usuario de acceso.
▪ Una agencia puede almacenar su ubicación geográfica.
RELACIONES CARDINALES
En el diseño de bases de datos para un mashup web bancario (una aplicación web que integra
datos financieros de diferentes fuentes o APIs), las relaciones cardinales definen cuántas
instancias de una entidad pueden asociarse con instancias de otra. Las cardinalidades principales
y sus aplicaciones en un entorno bancario se visualizan en la siguiente tabla:
Tabla 8. Cardinalidad entre las entidades para el Mashup EurekaBank.
Relación Cardinalidad
Cliente – Cuenta 1:N
Cuenta – Movimiento 1:N
Cliente – Usuario 1:0..1
La tabla Agencia será independiente de las cuentas bancarias.
PARTE II. CONFIGURACIÓN DE AWS
CREAR LA BASE DE DATOS SQL SERVER EN AMAZON RDS
Amazon RDS es un servicio administrado que permite utilizar motores de bases de datos
relacionales en la nube. En este proyecto se utilizará SQL Server.
ARQUITECTURA PROPUESTA SQL SERVER EN AWS
La arquitectura utiliza el servicio Amazon RDS for SQL Server.
Figura 7. Arquitectura propuesta SQL Server en AWS.
25

PROCEDIMIENTO PASO A PASO PARA CREAR SQL SERVER EN AWS
Paso 1. Ingresar a Amazon RDS
1. Ingresar a la consola de AWS: Amazon RDS.
2. Seleccionar la región donde se creará la base de datos.
3. Seleccionar Databases.
4. Presionar Create database.
Paso 2. Seleccionar el motor de base de datos
Figura 7. Seleccionar el motor de BDD en Amazon RDS.
Seleccionar:
▪ Engine type: Microsoft SQL Server.
▪ Edition: SQL Server Express para prácticas académicas, si sus limitaciones son
suficientes.
▪ Template: Free tier, si está disponible y cumple los requisitos, o Dev/Test.
AWS ofrece diferentes ediciones de SQL Server, con características y costos distintos.
Paso 3. Configurar la instancia
Establecer los siguientes parámetros:
Tabla 9. Parámetros para configurar la instancia de SQL en RDS.
Parámetro Valor de ejemplo
DB instance identifier eurekabank-sqlserver
Initial database name eurekabank_db (si la opción está disponible)
Master username admin
Master password Contraseña segura
DB instance class Según necesidades del proyecto
Storage Según necesidades del proyecto
Nota: si no existe una opción para especificar el nombre de la base de datos inicial, podrás
crearla posteriormente mediante una consulta SQL.
26

Paso 4. Configurar la conectividad
Figura 8. Configurar la conectividad de SQL en Amazon RDS.
Configurar:
AWS permite habilitar o deshabilitar el acceso público. Si la conexión se realiza desde fuera de
la VPC, la instancia necesita ser públicamente accesible y disponer de las rutas y reglas
correspondientes.
Tabla 10. Parámetros para configurar la conectividad de SQL en RDS.
Parámetro Valor
Virtual Private Cloud (VPC) VPC seleccionada
DB Subnet Group Subnet Group de la VPC
Public Access Yes, para conexión directa desde tu PC en prácticas
VPC Security Group Crear uno nuevo
Database Port 1433
Recomendación de seguridad: para producción, utiliza una subred privada y permite el acceso
desde el servidor de aplicaciones, no directamente desde Internet.
Paso 5. Configurar el Security Group
En el grupo de seguridad debes establecer una regla de entrada (Inbound Rule):
Figura 9. Configurar el Security Group de SQL en Amazon RDS.
Esta regla permite que tu computadora se comunique con SQL Server mediante el puerto TCP
1433.
27

Paso 6. Crear la instancia
1. Revisar la configuración.
2. Presionar Create database.
3. Esperar hasta que el estado de la instancia sea Available.
4. Ingresar a la instancia creada.
5. Consultar la sección Connectivity & security.
6. Copiar el valor de Endpoint y verificar el puerto 1433.
CONECTARSE A SQL SERVER UTILIZANDO SSMS
Figura 9. Conectar a SQL Server utilizando SSMS.
Abrir SQL Server Management Studio (SSMS) y configurar:
Tabla 11. Parámetros para configurar la conectividad de SQL en RDS.
Campo Valor
Server type Database Engine
Server name Endpoint de AWS,1433
Authentication SQL Server Authentication
Login admin
Password Contraseña configurada en AWS
Ejemplo de nombre del servidor:
eurekabank-sqlserver.xxxxxxxxx.us-east-1.rds.amazonaws.com,1433
Importante: en SSMS se utiliza una coma antes del puerto, no dos puntos.
28

CREAR LA BASE DE DATOS EUREKABANK
Para crear una base de datos en la nube para un mashup web, eliges un servicio en la nube (SQL,
NoSQL u hojas de cálculo vía API), aprovisionas la instancia, configuras accesos y conectas tu
aplicación para combinar tus datos propios con fuentes externas. En un mashup web, la base de
datos en la nube suele guardar datos propios, preferencias de usuario o información ya
procesada que cruzas con APIs o archivos externos (como CSV, XML, REST o mapas).
Si no se indicó el nombre inicial durante la creación de RDS, conectarse mediante SQL Server
Management Studio y ejecutar:
CREATE DATABASE eurekabank_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
Seleccionar la base de datos:
USE eurekabank_db;
GO
Comprobar su creación:
SELECT name
FROM sys.databases
WHERE name = 'eurekabank_db';
GO
RESULTADO: ARQUITECTURA COMPLETA DE EUREKABANK
La arquitectura que propongo para tu proyecto académico es la siguiente:
Figura 10. Arquitectura completa de EurekaBank.
DOCUMENTACIÓN OFICIAL DE AWS
▪ Amazon RDS for SQL Server.
▪ Conectarse a SQL Server en Amazon RDS.
▪ Configuración de grupos de seguridad.
29

Se selecciona la base de datos de eurekabank
USE eurekabank_db;
GO
CREAR LA TABLA CLIENTES
CREATE TABLE clientes (
id_cliente BIGINT IDENTITY(1,1) PRIMARY KEY,
identificacion VARCHAR(20) NOT NULL UNIQUE,
nombre VARCHAR(80) NOT NULL,
apellido VARCHAR(80) NOT NULL,
correo VARCHAR(120) NOT NULL UNIQUE,
telefono VARCHAR(20),
fecha_registro DATETIME2 DEFAULT SYSDATETIME()
);
GO
CREAR LA TABLA USUARIOS
CREATE TABLE usuarios (
id_usuario BIGINT IDENTITY(1,1) PRIMARY KEY,
id_cliente BIGINT NOT NULL UNIQUE,
username VARCHAR(50) NOT NULL UNIQUE,
password_hash VARCHAR(255) NOT NULL,
rol VARCHAR(20) NOT NULL DEFAULT 'CLIENTE',
activo BIT NOT NULL DEFAULT 1,
CONSTRAINT fk_usuario_cliente
FOREIGN KEY (id_cliente)
REFERENCES clientes(id_cliente)
);
GO
La contraseña nunca debe almacenarse como texto plano. Se utilizará un algoritmo de hash
adecuado como Argon2id o BCrypt.
CREAR LA TABLA CUENTAS
CREATE TABLE cuentas (
id_cuenta BIGINT IDENTITY(1,1) PRIMARY KEY,
id_cliente BIGINT NOT NULL,
numero_cuenta VARCHAR(30) NOT NULL UNIQUE,
tipo VARCHAR(30) NOT NULL,
saldo DECIMAL(15,2) NOT NULL DEFAULT 0.00,
moneda CHAR(3) NOT NULL DEFAULT 'USD',
estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
CONSTRAINT fk_cuenta_cliente
FOREIGN KEY (id_cliente)
REFERENCES clientes(id_cliente)
);
GO
30

CREAR LA TABLA MOVIMIENTOS
CREATE TABLE movimientos (
id_movimiento BIGINT IDENTITY(1,1) PRIMARY KEY,
id_cuenta BIGINT NOT NULL,
tipo VARCHAR(20) NOT NULL,
valor DECIMAL(15,2) NOT NULL,
fecha DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
descripcion VARCHAR(255),
saldo_resultante DECIMAL(15,2) NOT NULL,
CONSTRAINT fk_movimiento_cuenta
FOREIGN KEY (id_cuenta)
REFERENCES cuentas(id_cuenta)
);
GO
INSERTAR DATOS DE PRUEBA
INSERT INTO clientes
(identificacion, nombre, apellido, correo, telefono)
VALUES
('1712345678', 'Juan', 'Pérez', 'juan@gmail.com','0991234567');
GO
INSERT INTO usuarios
(id_cliente, username, password_hash, rol)
VALUES
(1, 'jperez', '$2a$12$HASH_DE_PRUEBA', 'CLIENTE');
GO
INSERT INTO cuentas
(id_cliente, numero_cuenta, tipo, saldo, moneda)
VALUES
(1, '22000012345', 'AHORROS', 2500.00, 'USD');
GO
INSERT INTO movimientos
(id_cuenta, tipo, valor, descripcion, saldo_resultante)
VALUES
(1, 'DEPOSITO', 2500.00,
'Depósito inicial de prueba', 2500.00);
GO
Importante: el hash del ejemplo es ilustrativo, no una contraseña válida. Para probar el inicio
de sesión se debe generar un hash real con BCrypt y almacenar el resultado.
31

PARTE III. DESARROLLO DE LA APLICACIÓN EN C#
CREAR EL PROYECTO ASP.NET CORE MVC
Figura 11. Crear proyecto ASP.NET Core MVC.
CREAR LA SOLUCIÓN
Abrir Visual Studio.
Seleccionar:
1. Create a new project.
2. Buscar ASP.NET Core Web App (Model-View-Controller).
3. Seleccionar el proyecto.
4. Presionar Next.
Figura 12. Comience a trabajar con ASP.NET Core MVC.
32

Configurar:
Tabla 12. Parámetros para crear la solución.
Parámetro Valor
Project name EurekaBank
Solution name EurekaBank
Location Carpeta de trabajo
Framework .NET 10.0
Authentication None, inicialmente
Configure HTTPS Activado
Presionar Create.
ESTRUCTURA DEL PROYECTO
La aplicación tendrá una organización similar a la siguiente:
EurekaBankMashup
│
├── Controllerss/
│ ├── HomeController.cs
│ ├── ClientesController.cs
│ ├── CuentasController.cs
│ └── MovimientosController.cs
│ ├── AgenciasController.cs
│ └── DivisasController.cs
├── Models/
│ ├── Cliente.cs
│ ├── Cuenta.cs
│ ├── Movimiento.cs
│ ├── Agencia.cs
│ └── Usuario.cs
├── Data/
│ ├── EurekaBankContext.cs
│
├── Services/
│ ├── MovimientoService.cs
│ ├── TipoCambioService.cs
│ ├── AgenciaService.cs
│
├── ViewModels/
│ ├── CuentaViewModel.cs
│
├── View/
│ ├── Home/
│ ├── Clientes/
│ ├── Cuentas/
│ ├── Movimientos/
│ ├── Agencias/
│ ├── Divisas/
│ ├── Shares/
│
├── wwwroot
│ └── css
│ └── js
│ └── images
│
├── appsettings.json
├── Program.cs
├── EurekaBank.csproj
33

Esta estructura separa las responsabilidades y facilita el mantenimiento del sistema.
Figura 13. Visión general de Razor Views, Razor Pages y Razor Components
Figura 14. Creación de una aplicación ASP.NET Core MVC utilizando EF Core y ASP.NET Core 1.0
34

INSTALAR ENTITY FRAMEWORK CORE
Entity Framework Core es un ORM (Object Relational Mapper). Su función consiste en convertir
las operaciones realizadas sobre objetos C# en instrucciones SQL que puedan ejecutarse en SQL
Server.
Figura 15. Primeros pasos con ASP.NET Core MVC.
.
Por ejemplo:
En lugar de escribir:
SELECT * FROM Clientes;
Puede utilizar:
var clientes = await _context.Clientes.ToListAsync();
Entity Framework genera la consulta SQL correspondiente.
INSTALAR LOS PAQUETES NUGET
Abrir:
Tools → NuGet Package Manager → Package Manager Console
Ejecutar:
Los paquetes deben utilizar versiones compatibles entre sí y con el SDK instalado. Se puede
utilizar la última versión estable compatible de la línea 10.0.x. También se puede instalar desde
la interfaz de NuGet.
35

CREAR LAS CLASES DEL MODELO UTILIZANDO POO
Aquí comienza la aplicación de programación orientada a objetos. Se crearán clases que
representen los objetos del dominio bancario.
CLASE CLIENTE
Crear el archivo:
Models/Cliente.cs
Ver código: Código 1. Implementar el archivo Cliente.cs.
Explicación POO:
▪ class Cliente: define una clase.
▪ IdCliente: identifica al cliente.
▪ Nombres: representa un atributo.
▪ get y set: permiten obtener y modificar propiedades.
▪ ICollection<Cuenta>: permite representar la relación entre clientes y cuentas.
▪ [Required]: establece que un atributo es obligatorio.
▪ [StringLength]: limita la longitud de un atributo.
CLASE CUENTA
Crear el archivo:
Models/Cuenta.cs
Ver código: Código 2. Implementar el archivo Cuenta.cs.
La clase Cuenta establece una relación con Cliente y con Movimiento.
CLASE MOVIMIENTO
Crear el archivo:
Models/Movimiento.cs
Ver código: Código 3. Implementar el archivo Movimiento.cs.
Los tipos de movimiento que se utilizarán inicialmente son:
▪ DEPÓSITO.
▪ RETIRO.
▪ TRANSFERENCIA (simulada).
CLASE AGENCIA
Crear el archivo:
Models/Agencia.cs
Ver código: Código 4. Implementar el archivo Movimiento.cs.
Las coordenadas geográficas permitirán representar las agencias en el mapa.
Por ejemplo:
Tabla 13. Coordenadas geográficas de agencias de EurekaBank.
Agencia Latitud Longitud
Agencia Quito Centro -0.2202 -78.5123
Agencia Sangolquí -0.3340 -78.4470
Agencia Cumbayá -0.2020 -78.4300
Son coordenadas ilustrativas para el ejercicio; deberán verificarse antes de utilizarse en un mapa
real.
36

Código 1. Implementar el archivo Cliente.cs.
using System.ComponentModel.DataAnnotations;
namespace EurekaBank.Models
{
public class Cliente
{
[Key]
public int IdCliente { get; set; }
[Required]
[StringLength(13)]
public string Identificacion { get; set; } = "";
[Required]
[StringLength(100)]
public string Nombres { get; set; } = "";
[Required]
[StringLength(100)]
public string Apellidos { get; set; } = "";
[Required]
[EmailAddress]
public string Correo { get; set; } = "";
37

[StringLength(20)]
public string Telefono { get; set; } = "";
// Relación uno a muchos
public ICollection<Cuenta> Cuentas { get; set; }
= new List<Cuenta>();
}
}
38

Código 2. Implementar el archivo Cuenta.cs.
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
namespace EurekaBank.Models
{
public class Cuenta
{
[Key]
public int IdCuenta { get; set; }
[Required]
[StringLength(20)]
public string NumeroCuenta { get; set; } = "";
[Required]
[StringLength(30)]
public string TipoCuenta { get; set; } = "";
[Column(TypeName = "decimal(18,2)")]
public decimal Saldo { get; set; }
public DateTime FechaApertura { get; set; }
// Clave foránea
public int IdCliente { get; set; }
// Relación con Cliente
public Cliente? Cliente { get; set; }
39

// Relación con Movimiento
public ICollection<Movimiento> Movimientos { get; set; }
= new List<Movimiento>();
}
}
40

Código 3. Implementar el archivo Movimiento.cs.
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
namespace EurekaBank.Models
{
public class Movimiento
{
[Key]
public int IdMovimiento { get; set; }
[Required]
public string Tipo { get; set; } = "";
[Column(TypeName = "decimal(18,2)")]
public decimal Valor { get; set; }
public DateTime Fecha { get; set; }
[StringLength(200)]
public string Descripcion { get; set; } = "";
public int IdCuenta { get; set; }
public Cuenta? Cuenta { get; set; }
}
}
41

Código 4. Implementar el archivo Agencia.cs.
using System.ComponentModel.DataAnnotations;
namespace EurekaBank.Models
{
public class Agencia
{
[Key]
public int IdAgencia { get; set; }
[Required]
public string Nombre { get; set; } = "";
[Required]
public string Direccion { get; set; } = "";
public double Latitud { get; set; }
public double Longitud { get; set; }
public string Telefono { get; set; } = "";
}
}
42

CREAR EL CONTEXTO DE ENTITY FRAMEWORK CORE
El contexto representa la conexión lógica entre las clases C# y la base de datos SQL Server.
Crear el archivo:
Data/EurekaBankContext.cs
Ver código: Código 5. Implementar el archivo EurekaBankContext.cs
¿QUÉ SIGNIFICA DBCONTEXT?
DbContext es la clase principal de Entity Framework Core para gestionar las operaciones de
persistencia.
Permite:
1. Conectarse con SQL Server.
2. Consultar información.
3. Insertar registros.
4. Actualizar registros.
5. Eliminar registros.
6. Administrar relaciones.
7. Controlar transacciones.
¿QUÉ SIGNIFICA DBSET?
Por ejemplo:
public DbSet<Cliente> Clientes { get; set; }
Representa el conjunto de clientes que Entity Framework puede consultar y administrar. En
términos generales, se corresponde con una tabla de la base de datos.
CONFIGURAR LA CONEXIÓN CON AWS RDS
Para conectar la aplicación con SQL Server en AWS, se debe configurar la cadena de conexión.
En desarrollo, no se deben guardar contraseñas reales dentro del repositorio. Se recomienda
utilizar User Secrets o variables de entorno.
Una cadena ilustrativa tendría esta estructura:
Server=tcp:eurekabank-db.xxxxx.us-east-1.rds.amazonaws.com,1433;
Database=EurekaBankDB;
User Id=adminEureka;
Password=CONTRASEÑA_SEGURA;
Encrypt=True;
TrustServerCertificate=False;
En Visual Studio, se puede utilizar User Secrets para almacenar el valor de
ConnectionStrings:DefaultConnection.
Por ejemplo, desde la consola del proyecto:
dotnet user-secrets init
Después:
dotnet user-secrets set "ConnectionStrings:DefaultConnection"
"Server=tcp:ENDPOINT_RDS,1433;Database=EurekaBankDB;User
Id=USUARIO;Password=CLAVE;Encrypt=True;TrustServerCertificate=False;"
Se deben sustituir los valores de ejemplo por los correspondientes a la instancia real.
43

Código 5. Implementar el archivo EurekaBankContext.cs.
using Microsoft.EntityFrameworkCore;
using EurekaBank.Models;
namespace EurekaBank.Data
{
public class EurekaBankContext : DbContext
{
public EurekaBankContext(
DbContextOptions<EurekaBankContext> options)
: base(options)
{
}
public DbSet<Cliente> Clientes { get; set; }
public DbSet<Cuenta> Cuentas { get; set; }
public DbSet<Movimiento> Movimientos { get; set; }
public DbSet<Agencia> Agencias { get; set; }
protected override void OnModelCreating(
ModelBuilder modelBuilder)
{
base.OnModelCreating(modelBuilder);
modelBuilder.Entity<Cliente>()
.HasMany(c => c.Cuentas)
.WithOne(c => c.Cliente)
.HasForeignKey(c => c.IdCliente);
44

modelBuilder.Entity<Cuenta>()
.HasMany(c => c.Movimientos)
.WithOne(m => m.Cuenta)
.HasForeignKey(m => m.IdCuenta);
modelBuilder.Entity<Cuenta>()
.HasIndex(c => c.NumeroCuenta)
.IsUnique();
}
}
}
45

CONFIGURAR PROGRAM.CS
Abrir el archivo: Program.cs
Ver código: Código 6. Implementar el archivo Program.cs.
Explicación:
▪ AddControllersWithViews(): habilita el patrón MVC.
▪ AddDbContext(): registra el contexto de Entity Framework.
▪ UseSqlServer(): configura el proveedor de SQL Server.
▪ GetConnectionString(): recupera la cadena de conexión.
▪ UseHttpsRedirection(): redirige las solicitudes HTTP a HTTPS.
▪ MapControllerRoute(): establece las rutas de navegación MVC.
CREAR LAS TABLAS MEDIANTE MIGRACIONES
Una de las principales ventajas de Entity Framework Core es que puede generar las tablas de
SQL Server a partir de las clases C#. Este procedimiento se conoce como Code First.
En la consola del Administrador de paquetes ejecutar:
Add-Migration InicialEurekaBank
Este comando genera una migración que representa los cambios del modelo.
Después ejecutar:
Update-Database
Entity Framework enviará las instrucciones SQL necesarias a SQL Server para crear las tablas.
La estructura resultante contendrá, entre otras:
La tabla __EFMigrationsHistory permite registrar las migraciones aplicadas.
Resultado esperado
Las entidades C# se habrán convertido en tablas SQL Server dentro de AWS RDS.
46

Código 6. Implementar el archivo Program.cs.
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
var builder = WebApplication.CreateBuilder(args);
// Configurar MVC
builder.Services.AddControllersWithViews();
// Configurar Entity Framework Core
builder.Services.AddDbContext<EurekaBankContext>(options =>
options.UseSqlServer(
builder.Configuration.GetConnectionString(
"DefaultConnection"
)
)
);
var app = builder.Build();
if (!app.Environment.IsDevelopment())
{
app.UseExceptionHandler("/Home/Error");
app.UseHsts();
}
app.UseHttpsRedirection();
app.UseStaticFiles();
app.UseRouting();
app.UseAuthorization();
47

app.MapControllerRoute(
name: "default",
pattern: "{controller=Home}/{action=Index}/{id?}"
);
app.Run();
48

PARTE IV. IMPLEMENTACIÓN DE LAS OPERACIONES
BANCARIAS CON MVC
CREAR EL CONTROLADOR DE CLIENTES
El controlador será responsable de recibir las solicitudes del navegador y utilizar Entity
Framework para consultar la base de datos.
Crear la carpeta:
Controllers/ClientesController.cs
Ver código: Código 7. Implementar el archivo ClientesController.cs
EXPLICACIÓN DEL CONTROLADOR
Tabla 14. Explicación de las instrucciones del controlador.
Instrucción Función
ClientesController Define el controlador.
EurekaBankContext Accede a la base de datos.
Index() Consulta los clientes.
Create() Presenta el formulario.
[HttpPost] Recibe los datos enviados por el formulario.
ModelState.IsValid Comprueba las validaciones del modelo.
Add() Agrega un objeto al contexto.
SaveChangesAsync() Persiste los cambios en SQL Server.
RedirectToAction() Redirige a otra acción del controlador.
Obsérvese que no se escriben instrucciones SQL directamente. Entity Framework se encarga de
generar las consultas correspondientes.
CREAR LA VISTA PARA CONSULTAR CLIENTES
Crear la carpeta:
View/Clientes.cs
Dentro de ella crear:
Index.cshtml
Ver código: Código 8. Implementar el archivo index.cshtml.
¿QUÉ REALIZA ESTA VISTA?
1. Recibe una colección de clientes.
2. Recorre la colección mediante foreach.
3. Presenta la información en una tabla HTML.
4. Genera un enlace para consultar cada cliente.
5. Permite acceder al formulario de registro.
CREAR EL FORMULARIO DE REGISTRO DE CLIENTES
Crear:
Views/Clientes/Create.cshtml
Ver código: Código 9. Implementar el archivo ClientesController.cs
49

Código 7. Implementar el archivo ClientesController.cs
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
using EurekaBank.Models;
namespace EurekaBank.Controllers
{
public class ClientesController : Controller
{
private readonly EurekaBankContext _context;
public ClientesController(EurekaBankContext context)
{
_context = context;
}
// Consultar todos los clientes
public async Task<IActionResult> Index()
{
var clientes = await _context.Clientes
.AsNoTracking()
.ToListAsync();
return View(clientes);
}
// Mostrar formulario de registro
public IActionResult Create()
{
return View();
}
50

// Registrar un cliente
[HttpPost]
[ValidateAntiForgeryToken]
public async Task<IActionResult> Create(Cliente cliente)
{
if (!ModelState.IsValid)
return View(cliente);
_context.Clientes.Add(cliente);
await _context.SaveChangesAsync();
return RedirectToAction(nameof(Index));
}
// Consultar un cliente
public async Task<IActionResult> Details(int id)
{
var cliente = await _context.Clientes
.Include(c => c.Cuentas)
.AsNoTracking()
.FirstOrDefaultAsync(c => c.IdCliente == id);
if (cliente == null)
return NotFound();
return View(cliente);
}
}
}
51

Código 8 Implementar el archivo index.cshtml
@model IEnumerable<EurekaBank.Models.Cliente>
@{
ViewData["Title"] = "Clientes EurekaBank";
}
<h2>Clientes de EurekaBank</h2>
<a asp-action="Create"
class="btn btn-primary mb-3">
Registrar cliente
</a>
<table class="table table-bordered table-striped">
<thead class="table-dark">
<tr>
<th>Identificación</th>
<th>Nombres</th>
<th>Apellidos</th>
<th>Correo</th>
<th>Acciones</th>
</tr>
</thead>
52

<tbody>
@foreach (var cliente in Model)
{
<tr>
<td>@cliente.Identificacion</td>
<td>@cliente.Nombres</td>
<td>@cliente.Apellidos</td>
<td>@cliente.Correo</td>
<td>
<a asp-action="Details"
asp-route-id="@cliente.IdCliente"
class="btn btn-info btn-sm">
Consultar
</a>
</td>
</tr>
}
</tbody>
</table>
53

Código 9 Implementar el archivo Create.cshtml
@model EurekaBank.Models.Cliente
@{
ViewData["Title"] = "Registrar cliente";
}
<h2>Registrar nuevo cliente</h2>
<form asp-action="Create" method="post">
<div class="mb-3">
<label asp-for="Identificacion"
class="form-label">
Identificación
</label>
<input asp-for="Identificacion"
class="form-control"/>
<span asp-validation-for="Identificacion"
class="text-danger">
</span>
</div>
<div class="mb-3">
<label asp-for="Nombres"
class="form-label">
Nombres
</label>
54

<input asp-for="Nombres"
class="form-control"/>
</div>
<div class="mb-3">
<label asp-for="Apellidos"
class="form-label">
Apellidos
</label>
<input asp-for="Apellidos"
class="form-control"/>
</div>
<div class="mb-3">
<label asp-for="Correo"
class="form-label">
Correo electrónico
</label>
<input asp-for="Correo"
class="form-control"/>
</div>
<div class="mb-3">
<label asp-for="Telefono"
class="form-label">
Teléfono
</label>
55

<input asp-for="Telefono"
class="form-control"/>
</div>
<button type="submit"
class="btn btn-success">
Guardar cliente
</button>
<a asp-action="Index"
class="btn btn-secondary">
Regresar
</a>
</form>
@section Scripts {
<partial name="_ValidationScriptsPartial" />
}
56

FLUJO DE REGISTRO DE UN CLIENTE
Este flujo permite observar la interacción entre los tres componentes MVC y el ORM.
57

CREAR EL CONTROLADOR DE CUENTAS BANCARIAS
Crear:
Controllers/CuentasController.cs
Ver código: Código 10. Implementar el archivo CuentasController.cs
¿QUÉ HACE include()?
La instrucción:
.Include(c => c.Cliente)
Permite recuperar también los datos del cliente relacionado con la cuenta.
De igual manera:
.Include(c => c.Movimientos)
Permite recuperar los movimientos asociados a la cuenta.
Esto se conoce como carga anticipada o eager loading.
IMPLEMENTAR DEPÓSITOS Y RETIROS SIMULADOS
Esta funcionalidad es importante porque permite demostrar cómo se aplican las reglas del
negocio mediante POO. No se recomienda implementar las reglas financieras directamente en
las vistas ni concentrarlas en los controladores.
Se creará una clase de servicio denominada MovimientoService.
CREAR EL SERVICIO DE MOVIMIENTOS
Crear el archivo:
Services/MovimientoService.cs
Ver código: Código 11. MovimientoService
REGISTRAR EL SERVICIO EN PROGRAM.CS
Agregar:
builder.Services.AddScoped<MovimientoService>();
Y agregar el espacio de nombres:
using EurekaBank.Services;
AddScoped crea una instancia del servicio para cada ámbito de solicitud HTTP.
¿POR QUÉ UTILIZAR TRANSACCIONES?
Suponga que un cliente realiza un retiro de $100.
El sistema debe ejecutar dos operaciones:
1. Disminuir el saldo de la cuenta en $100.
2. Registrar un movimiento de retiro por $100.
Ambas operaciones deben completarse correctamente.
Si falla el registro del movimiento, tampoco debe confirmarse la disminución del saldo.
58

Código 10. Implementar el archivo CuentasController.cs
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
namespace EurekaBank.Controllers
{
public class CuentasController : Controller
{
private readonly EurekaBankContext _context;
public CuentasController(EurekaBankContext context)
{
_context = context;
}
// Consultar las cuentas
public async Task<IActionResult> Index()
{
var cuentas = await _context.Cuentas
.Include(c => c.Cliente)
.AsNoTracking()
.ToListAsync();
return View(cuentas);
}
// Consultar una cuenta específica
public async Task<IActionResult> Details(int id)
{
59

var cuenta = await _context.Cuentas
.Include(c => c.Cliente)
.Include(c => c.Movimientos)
.AsNoTracking()
.FirstOrDefaultAsync(c => c.IdCuenta == id);
if (cuenta == null)
return NotFound();
return View(cuenta);
}
}
}
60

Código 11. Implementar el archivo MovimientoService.cs
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
using EurekaBank.Models;
namespace EurekaBank.Services
{
public class MovimientoService
{
private readonly EurekaBankContext _context;
public MovimientoService(EurekaBankContext context)
{
_context = context;
}
// Registrar un depósito
public async Task DepositarAsync(
int idCuenta,
decimal valor)
{
if (valor <= 0)
throw new ArgumentException(
"El depósito debe ser positivo.");
await using var transaction =
await _context.Database.BeginTransactionAsync();
var cuenta = await _context.Cuentas
.FirstOrDefaultAsync(c => c.IdCuenta == idCuenta);
61

if (cuenta == null)
throw new InvalidOperationException(
"La cuenta no existe.");
cuenta.Saldo += valor;
var movimiento = new Movimiento
{
Tipo = "DEPOSITO",
Valor = valor,
Fecha = DateTime.UtcNow,
Descripcion = "Depósito simulado",
IdCuenta = idCuenta
};
_context.Movimientos.Add(movimiento);
await _context.SaveChangesAsync();
await transaction.CommitAsync();
}
// Registrar un retiro
public async Task RetirarAsync(
int idCuenta,
decimal valor)
{
if (valor <= 0)
throw new ArgumentException(
"El retiro debe ser positivo.");
await using var transaction =
62

await _context.Database.BeginTransactionAsync();
var cuenta = await _context.Cuentas
.FirstOrDefaultAsync(c => c.IdCuenta == idCuenta);
if (cuenta == null)
throw new InvalidOperationException(
"La cuenta no existe.");
if (cuenta.Saldo < valor)
throw new InvalidOperationException(
"Saldo insuficiente.");
cuenta.Saldo -= valor;
var movimiento = new Movimiento
{
Tipo = "RETIRO",
Valor = valor,
Fecha = DateTime.UtcNow,
Descripcion = "Retiro simulado",
IdCuenta = idCuenta
};
_context.Movimientos.Add(movimiento);
await _context.SaveChangesAsync();
await transaction.CommitAsync();
}
}
}
63

Esto se consigue mediante una transacción de base de datos.
Consideración técnica: para un entorno bancario con múltiples solicitudes simultáneas se debe
añadir control de concurrencia optimista, por ejemplo, mediante una propiedad rowversion, y
controlar los conflictos de actualización.
Una transacción por sí sola no impide que dos retiros concurrentes utilicen el mismo saldo leído
inicialmente.
64

PARTE V. CONSTRUCCIÓN DEL MASHUP WEB CON
SERVICIOS EXTERNOS
INTEGRAR LEAFLET Y OPENSTREETMAP PARA LOCALIZAR
AGENCIAS
Este es uno de los componentes más importantes del Mashup Web. La información de las
agencias se encuentra almacenada en SQL Server en AWS, pero el mapa será proporcionado por
un servicio externo.
La aplicación combinará ambas fuentes.
Figura 16. INTEGRAR LEAFLET Y OPENSTREETMAP PARA LOCALIZAR AGENCIAS.
Ver ejemplo:
Bank Filialen Wien: Standorte aller Banken auf einer Karte
ganz-wien.at
¿QUÉ TECNOLOGÍAS INTERVIENEN?
Tabla 15. Tecnologías que intervienen en el Mashup EurekaBank.
Tecnología Función
SQL Server AWS Almacena agencias y coordenadas.
Entity Framework Consulta las agencias.
ASP.NET Core MVC Proporciona los datos.
JSON Transporta la información.
Leaflet Presenta el mapa.
OpenStreetMap Proporciona los mapas base.
Geolocation API Obtiene la ubicación del navegador.
OSRM Calcula rutas.
65

CREAR EL CONTROLADOR DE AGENCIAS
Crear el archivo:
Controllers/AgenciasController.cs
Ver código: Código 12. AgenciasController.cs
¿QUÉ ES JSON?
JSON es un formato ligero de intercambio de información.
Por ejemplo, el controlador podría devolver:
[
{
"idAgencia": 1,
"nombre": "Agencia Quito Centro",
"direccion": "Quito",
"latitud": -0.2202,
"longitud": -78.5123
},
{
"idAgencia": 2,
"nombre": "Agencia Sangolquí",
"direccion": "Sangolquí",
"latitud": -0.3340,
"longitud": -78.4470
}
]
El navegador recibirá esta información y la utilizará para representar las agencias en el mapa.
CREAR LA VISTA DEL MAPA
Crear el archivo:
Views/Agencias/Index.cshtml
Ver código: Código 13. Index.cshtml
¿QUÉ SUCEDE CUANDO EL USUARIO INGRESA AL MAPA?
1. El navegador solicita la vista Agencias/Index.
2. ASP.NET Core MVC presenta la vista.
3. JavaScript inicializa Leaflet.
4. Se ejecuta fetch().
5. Se consulta /Agencias/ObtenerAgencias.
6. El controlador consulta SQL Server mediante Entity Framework.
7. Se genera una respuesta JSON.
8. JavaScript recibe las agencias.
9. Leaflet dibuja los marcadores.
10. El cliente puede seleccionar una agencia y visualizar su dirección.
Mashup implementado
En este momento ya tiene una aplicación que combina datos propios de EurekaBank con un
servicio externo de mapas.
66

Código 12. Implementar el archivo AgenciasController.cs
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
namespace EurekaBank.Controllers
{
public class AgenciasController : Controller
{
private readonly EurekaBankContext _context;
public AgenciasController(EurekaBankContext context)
{
_context = context;
}
// Mostrar página del mapa
public IActionResult Index()
{
return View();
}
// Proporcionar agencias en formato JSON
[HttpGet]
public async Task<IActionResult> ObtenerAgencias()
{
var agencias = await _context.Agencias
.AsNoTracking()
.Select(a => new
{
67

a.IdAgencia,
a.Nombre,
a.Direccion,
a.Latitud,
a.Longitud
})
.ToListAsync();
return Json(agencias);
}
}
}
68

Código 13. Implementar el archivo Index.cshtml
@{
ViewData["Title"] = "Agencias EurekaBank";
}
<h2>Ubicación de agencias EurekaBank</h2>
<p>
Consulte las agencias disponibles y localice
la más conveniente.
</p>
<button id="btnUbicacion" class="btn btn-primary">
Obtener mi ubicación
</button>
<div id="mapa"
style="height:500px; width:100%; margin-top:20px;">
</div>
<link rel="stylesheet"
href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js">
</script>
<script>
// Crear el mapa
const mapa = L.map('mapa').setView(
69

[-0.1807, -78.4678], 11
);
// Incorporar OpenStreetMap
L.tileLayer(
'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',
{
attribution: '&copy; OpenStreetMap contributors'
}
).addTo(mapa);
// Consultar las agencias de EurekaBank
fetch('/Agencias/ObtenerAgencias')
.then(response => {
if (!response.ok)
throw new Error('Error al consultar agencias');
return response.json();
})
.then(agencias => {
agencias.forEach(agencia => {
L.marker([
agencia.latitud,
agencia.longitud
])
.addTo(mapa)
.bindPopup(
'<b>' + agencia.nombre +
'</b><br>' + agencia.direccion
70

);
});
})
.catch(error => {
console.error(error);
alert('No fue posible cargar las agencias');
});
// Obtener la ubicación del usuario
document.getElementById('btnUbicacion')
.addEventListener('click', function () {
if (!navigator.geolocation) {
alert('Geolocalización no disponible');
return;
}
navigator.geolocation.getCurrentPosition(
function (position) {
const lat = position.coords.latitude;
const lon = position.coords.longitude;
mapa.setView([lat, lon], 15);
L.marker([lat, lon])
.addTo(mapa)
.bindPopup('Mi ubicación actual')
71

.openPopup();
},
function () {
alert(
'No se pudo obtener la ubicación. ' +
'Verifique los permisos del navegador.'
);
}
);
});
</script>
72

INTEGRAR OSRM PARA CALCULAR RUTAS HACIA LAS AGENCIAS
La siguiente funcionalidad consiste en permitir que el cliente conozca cómo llegar desde su
ubicación actual hasta una agencia bancaria.
Figura 17. Integrar OSRM para calcular rutas hacia las agencias.
OSRM Route API: Turn by turn directions and polylines
blog.afi.io
OSRM es un servicio de enrutamiento que permite calcular rutas utilizando datos de
OpenStreetMap.
FUNCIONAMIENTO
Suponga que el cliente se encuentra en Sangolquí y desea llegar a una agencia de EurekaBank.
El proceso será:
1. Obtener las coordenadas del cliente.
2. Seleccionar una agencia.
3. Recuperar las coordenadas de la agencia.
4. Enviar ambas ubicaciones al servicio OSRM.
5. Recibir las rutas disponibles.
6. Mostrar las rutas en el mapa.
7. Comparar distancias y tiempos estimados.
CÓDIGO PARA CALCULAR RUTAS
Agregar al JavaScript de la vista del mapa:
Ver código: Código 14. JavaScript de la vista del mapa
73

Código 14. Implementación del JavaScript de la vista del mapa.
let ubicacionCliente = null;
let capaRutas = null;
// Seleccionar agencia y calcular rutas
async function calcularRuta(latAgencia, lonAgencia) {
if (!ubicacionCliente) {
alert('Primero obtenga su ubicación');
return;
}
const origen = ubicacionCliente;
const destino = [latAgencia, lonAgencia];
const url =
`https://router.project-osrm.org/route/v1/driving/` +
`${origen[1]},${origen[0]};` +
`${destino[1]},${destino[0]}` +
`?overview=full&geometries=geojson&alternatives=3`;
try {
const respuesta = await fetch(url);
if (!respuesta.ok)
throw new Error('Error al consultar OSRM');
const datos = await respuesta.json();
74

if (datos.code !== 'Ok' ||
datos.routes.length === 0) {
throw new Error('No se encontraron rutas');
}
if (capaRutas) {
mapa.removeLayer(capaRutas);
}
capaRutas = L.geoJSON(
datos.routes.map(ruta => ruta.geometry),
{
style: {
color: '#1769AA',
weight: 5
}
}
).addTo(mapa);
const mejorRuta = datos.routes.reduce(
(mejor, actual) =>
actual.duration < mejor.duration
? actual
: mejor
);
alert(
'Distancia: ' +
(mejorRuta.distance / 1000).toFixed(2) +
' km. Tiempo estimado: ' +
(mejorRuta.duration / 60).toFixed(0) +
' minutos.'
75

);
mapa.fitBounds(capaRutas.getBounds());
}
catch (error) {
console.error(error);
alert('No fue posible calcular la ruta');
}
}
76

Para que funcione, debe conservar la ubicación del usuario. En el código de geolocalización
anterior, dentro de la función que recibe las coordenadas, añadir:
ubicacionCliente = [lat, lon];
Y en cada marcador de agencia, agregar un enlace para calcular la ruta. Por ejemplo, dentro de
agencias.forEach():
.bindPopup(
`<b>${agencia.nombre}</b><br>
${agencia.direccion}<br>
<button onclick="calcularRuta(
${agencia.latitud},
${agencia.longitud}
)">
Calcular ruta
</button>`
);
En un desarrollo de producción, los datos que se insertan en el HTML deben escaparse
adecuadamente para prevenir inyección de contenido.
Observación: el servidor público de demostración de OSRM no ofrece garantías de
disponibilidad ni debe utilizarse como infraestructura de navegación comercial. Para producción
se debe contratar un proveedor con condiciones de uso adecuadas o desplegar una instancia
propia.
INTEGRAR Frankfurter API PARA CONSULTAR TIPOS DE CAMBIO
Otra funcionalidad del Mashup consiste en consultar información de divisas desde un servicio
externo.
Figura 18. Integrar Frankfurter API para consultar tipos de cambio.
Se utilizará Frankfurter API, que proporciona información de tipos de cambio.
Backbase | Private banking solutions
77

Documentación: Frankfurter API.
backbase.com
¿CÓMO FUNCIONA?
El cliente ingresa una cantidad en dólares y selecciona una moneda de destino.
La aplicación consulta el servicio externo y presenta la conversión estimada.
Por ejemplo:
Moneda de origen: USD
Moneda de destino: EUR
Cantidad: 100
Resultado: valor calculado utilizando
la cotización obtenida de la API.
El resultado concreto dependerá de la cotización disponible en el momento de la consulta.
CREAR TIPOCAMBIOSERVICE.CS
Crear el archivo:
Services/TipoCambioService.cs
Ver código: Código 15. TipoCambioService.cs
REGISTRAR EL SERVICIO HTTP
En Program.cs añadir lo siguiente:
builder.Services.AddHttpClient<TipoCambioService>();
CREAR DivisasController.cs
Crear el archivo:
DivisasController.cs
Ver código: Código 16. DivisasController.cs
CREAR LA VISTA DE CONVERSIÓN
Crear el archivo:
Views/Divisas/Index.cshtml
Ver código: Código 17. Index.cshtml
Nota funcional: la conversión es informativa y no constituye una operación cambiaria del banco.
El dólar estadounidense es la moneda utilizada en Ecuador, por lo que la funcionalidad puede
servir para consultar equivalencias internacionales.
78

Código 15. Implementación del archivo TipoCambioService.cs
using System.Net.Http.Json;
namespace EurekaBank.Services
{
public class TipoCambioService
{
private readonly HttpClient _httpClient;
public TipoCambioService(HttpClient httpClient)
{
_httpClient = httpClient;
}
public async Task<decimal> ConvertirAsync(
decimal cantidad,
string origen,
string destino)
{
if (cantidad <= 0)
throw new ArgumentException(
"La cantidad debe ser positiva.");
var url =
$"https://api.frankfurter.dev/v2/rate/" +
$"{origen}/{destino}";
var respuesta = await _httpClient
.GetFromJsonAsync<TipoCambioRespuesta>(url);
79

if (respuesta == null || respuesta.Rate <= 0)
throw new InvalidOperationException(
"No se obtuvo una cotización válida.");
return cantidad * respuesta.Rate;
}
private class TipoCambioRespuesta
{
public decimal Rate { get; set; }
}
}
}
80

Código 16. Implementación del archivo DivisasController.cs
using Microsoft.AspNetCore.Mvc;
using EurekaBank.Services;
namespace EurekaBank.Controllers
{
public class DivisasController : Controller
{
private readonly TipoCambioService _service;
public DivisasController(TipoCambioService service)
{
_service = service;
}
public IActionResult Index()
{
return View();
}
[HttpPost]
public async Task<IActionResult> Convertir(
decimal cantidad,
string origen,
string destino)
{
try
{
var resultado = await _service.ConvertirAsync(
cantidad,
81

origen,
destino
);
ViewBag.Resultado = resultado;
ViewBag.Origen = origen;
ViewBag.Destino = destino;
ViewBag.Cantidad = cantidad;
return View("Index");
}
catch (Exception)
{
ModelState.AddModelError(
"",
"No fue posible realizar la conversión."
);
return View("Index");
}
}
}
}
82

Código 17. Implementación del archivo Index.cshtml
@{
ViewData["Title"] = "Conversión de divisas";
}
<h2>Conversión de divisas - EurekaBank</h2>
<form asp-action="Convertir" method="post">
<div class="mb-3">
<label class="form-label">
Cantidad
</label>
<input type="number"
name="cantidad"
class="form-control"
min="0.01"
step="0.01"
required/>
</div>
<div class="mb-3">
<label>Moneda de origen</label>
<select name="origen" class="form-select">
<option value="USD">USD</option>
83

<option value="EUR">EUR</option>
<option value="GBP">GBP</option>
</select>
</div>
<div class="mb-3">
<label>Moneda de destino</label>
<select name="destino" class="form-select">
<option value="EUR">EUR</option>
<option value="USD">USD</option>
<option value="GBP">GBP</option>
</select>
</div>
<button type="submit"
class="btn btn-primary">
Convertir
</button>
</form>
@if (ViewBag.Resultado != null)
{
<div class="alert alert-success mt-3">
<h4>Resultado de la conversión</h4>
84

@ViewBag.Cantidad @ViewBag.Origen =
@ViewBag.Resultado @ViewBag.Destino
</div>
}
<div asp-validation-summary="All"
class="text-danger">
</div>
85

PARTE VI. INTERFAZ GENERAL DE EUREKABANK
CONSTRUIR EL MENÚ PRINCIPAL
El sistema necesita una interfaz desde la cual el cliente pueda ingresar a los diferentes módulos.
Se utilizará Bootstrap para construir el menú.
Una propuesta de distribución sería:
Figura 19. Menú principal del Mashup EurekaBank.
CREAR EL MENÚ DE NAVEGACIÓN EN MVC
Un mashup bancario integra servicios financieros tradicionales con herramientas externas
(como mapas, comparadores, gestión de gastos personales o APIs de terceros/Open Banking).
El menú de navegación debe organizar estas funciones de forma intuitiva para que el usuario no
sienta que está saltando entre aplicaciones distintas.
Editar:
Views/Shared/_Layout.cshtml
Dentro de la barra de navegación, agregar:
Ver código: Código 18. Añadir código a Views/Shared/_Layout.cshtml
Con esto el usuario podrá navegar entre los módulos.
86

Código 18. Añadir código a Views/Shared/_Layout.cshtml
<ul class="navbar-nav flex-grow-1">
<li class="nav-item">
<a class="nav-link"
asp-controller="Home"
asp-action="Index">
Inicio
</a>
</li>
<li class="nav-item">
<a class="nav-link"
asp-controller="Clientes"
asp-action="Index">
Clientes
</a>
</li>
<li class="nav-item">
<a class="nav-link"
asp-controller="Cuentas"
asp-action="Index">
Cuentas
</a>
</li>
<li class="nav-item">
<a class="nav-link"
asp-controller="Agencias"
87

asp-action="Index">
Agencias
</a>
</li>
<li class="nav-item">
<a class="nav-link"
asp-controller="Divisas"
asp-action="Index">
Divisas
</a>
</li>
</ul>
88

PARTE VII. PRUEBAS Y VALIDACIÓN DEL SISTEMA
INSERTAR INFORMACIÓN DE PRUEBA EN LA BASE DE
DATOS
Para comprobar el funcionamiento del proyecto, se deben insertar registros iniciales.
Se puede utilizar SQL Server Management Studio conectado a AWS RDS.
Ejecutar:
USE EurekaBankDB;
GO
INSERT INTO Clientes
(Identificacion, Nombres, Apellidos, Correo, Telefono)
VALUES
('1712345678', 'Juan', 'Pérez', 'juan@gmail.com', '0991234567'),
('1723456789', 'María', 'López', 'maria@gmail.com', '0981234567');
GO
INSERT INTO Cuentas
(NumeroCuenta, TipoCuenta, Saldo, FechaApertura, IdCliente)
VALUES
('220000001', 'AHORROS', 1500.00, GETDATE(), 1),
('220000002', 'CORRIENTE', 2500.00, GETDATE(), 2);
GO
INSERT INTO Agencias
(Nombre, Direccion, Latitud, Longitud, Telefono)
VALUES
('Agencia Quito Centro', 'Quito Centro', -0.2202, -78.5123, '022345678'),
('Agencia Sangolquí', 'Sangolquí', -0.3340, -78.4470, '022345679'),
('Agencia Cumbayá', 'Cumbayá', -0.2020, -78.4300, '022345680');
GO
Estos comandos suponen que las tablas se crearon con los nombres y columnas del
modelo propuesto y que los identificadores de clientes son 1 y 2. Para repetir las
pruebas en una base de datos existente, verificar primero los registros y evitar
duplicados.
EJECUTAR LA APLICACIÓN
En Visual Studio:
1. Abrir la solución EurekaBank.
2. Verificar que el proyecto compile.
3. Seleccionar el perfil HTTPS.
4. Presionar F5.
5. Esperar que se abra el navegador.
Las siguientes direcciones permitirán probar los módulos:
Tabla 16. Endpoints de los módulos que intervienen en el Mashup EurekaBank.
Módulo URL
Inicio /Home/Index
Clientes /Clientes/Index
Cuentas /Cuentas/Index
Detalle de cuenta /Cuentas/Details/1
Agencias /Agencias/Index
API de agencias /Agencias/ObtenerAgencias
Divisas /Divisas/Index
89

PLAN DE PRUEBAS FUNCIONALES
Tabla 17. Plan de pruebas funcionales del Mashup EurekaBank.
| N.º  Caso de prueba  | Datos de  | Resultado esperado  |
| -------------------- | --------- | ------------------- |
entrada
1  Consultar clientes  Solicitud de  Presenta los clientes registrados.
listado
2  Registrar cliente  Datos válidos  Almacena el cliente en AWS.
| 3  Registrar cliente  | Correo      | Rechaza los datos.     |
| --------------------- | ----------- | ---------------------- |
| inválido              | incorrecto  |                        |
| 4  Consultar cuentas  | Cliente     | Presenta sus cuentas.  |
registrado
| 5  Consultar saldo  | Cuenta  | Presenta el saldo.  |
| ------------------- | ------- | ------------------- |
existente
6  Realizar depósito  $100  Incrementa el saldo y registra el
movimiento.
| 7  Realizar retiro  | $50  | Disminuye el saldo y registra el  |
| ------------------- | ---- | --------------------------------- |
movimiento.
| 8  Retiro superior al  | $10.000  | Rechaza la operación.  |
| ---------------------- | -------- | ---------------------- |
saldo
| 9  Consultar agencias  | Solicitud HTTP  | Devuelve JSON.        |
| ---------------------- | --------------- | --------------------- |
| 10  Visualizar mapa    | Abrir agencias  | Presenta marcadores.  |
11  Obtener ubicación  Permiso  Presenta ubicación del usuario.
concedido
12  Calcular ruta  Origen y destino  Presenta rutas disponibles.
13  Consultar divisas  USD a EUR  Presenta el resultado de la
conversión.

PRUEBAS DE INTEGRACIÓN
Es necesario comprobar que los diferentes componentes trabajen correctamente.

Tabla 18. Pruebas de integración del Mashup EurekaBank.

| Integración  | Elementos involucrados  | Qué se debe comprobar  |
| ------------ | ----------------------- | ---------------------- |
MVC – ORM  Controlador y Entity  Que las consultas devuelvan los
|     | Framework  | datos correctos.  |
| --- | ---------- | ----------------- |
ORM – AWS  Entity Framework y RDS  Que se puedan almacenar y
recuperar registros.
MVC – JSON  AgenciasController y  Que el JSON tenga la estructura
|     | navegador  | esperada.  |
| --- | ---------- | ---------- |
Aplicación –  JavaScript y Leaflet  Que aparezcan las agencias.
Leaflet
Leaflet – OSRM  Mapa y servicio de rutas  Que se visualicen las rutas
recibidas.
Aplicación –  HttpClient y API  Que se reciba la cotización.
Frankfurter

90

PARTE VIII. SEGURIDAD DEL SISTEMA
CONSIDERACIONES DE SEGURIDAD
Al tratarse de una aplicación bancaria, incluso para fines académicos, es importante
incorporar buenas prácticas.
Tabla 19. Condiciones de seguridad del Mashup EurekaBank.
Elemento Medida de seguridad
Contraseñas Utilizar ASP.NET Core Identity o un algoritmo de hash
apropiado.
Autenticación Validar la identidad del usuario.
Autorización Restringir los módulos según los roles.
SQL Server Mantener la base de datos privada.
Conexiones Utilizar cifrado TLS.
Datos Evitar exposición de información confidencial.
personales
Formularios Validar entradas del lado del servidor.
Consultas SQL Utilizar Entity Framework y consultas parametrizadas.
Movimientos Aplicar transacciones y control de concurrencia.
API externas Validar respuestas y gestionar errores.
Git No almacenar contraseñas ni secretos.
INCORPORAR AUTENTICACIÓN
Para completar la autenticación se recomienda integrar ASP.NET Core Identity.
Esta tecnología permite gestionar:
▪ Registro de usuarios.
▪ Inicio de sesión.
▪ Cierre de sesión.
▪ Contraseñas cifradas mediante hash.
▪ Roles.
▪ Autorizaciones.
▪ Recuperación de contraseñas.
Por ejemplo, se pueden definir los roles:
Tabla 20. Roles del Mashup EurekaBank.
Rol Permisos
Administrador Administrar clientes, agencias y cuentas de prueba.
Cliente Consultar sus propias cuentas y movimientos.
Operador Gestionar operaciones simuladas autorizadas.
Una condición indispensable: las consultas de cuentas y movimientos deben filtrar por
el cliente autenticado. No basta con ocultar enlaces en el menú; se deben validar los
permisos en el servidor para evitar vulnerabilidades IDOR.
91

PARTE IX. DESPLIEGUE DE LA APLICACIÓN EN AWS
ARQUITECTURA DE DESPLIEGUE PROPUESTA
Hasta este momento tenemos la base de datos SQL Server en AWS RDS y la aplicación
funcionando en Visual Studio. El siguiente paso consiste en publicar ASP.NET Core en
un servidor accesible desde Internet.
Una alternativa académica es utilizar una instancia EC2 con Windows Server e IIS.
Figura 20. Arquitectura de despliegue del Mashup EurekaBank en AWS.
PROCEDIMIENTO DE PUBLICACIÓN
Paso 1. Crear una instancia EC2 con Windows Server.
Paso 2. Instalar IIS.
Paso 3. Instalar el .NET 10 Hosting Bundle correspondiente.
Paso 4. Configurar el grupo de seguridad de EC2 para aceptar HTTPS.
Paso 5. Publicar el proyecto desde Visual Studio:
Build → Publish
Seleccionar publicación en carpeta.
Paso 6. Copiar los archivos publicados al servidor EC2.
Paso 7. Configurar el sitio web en IIS.
92

Paso 8. Configurar la cadena de conexión de AWS RDS mediante variables de entorno
o un mecanismo seguro de configuración.
Paso 9. Configurar la comunicación privada entre EC2 y RDS.
Paso 10. Configurar HTTPS y probar el acceso desde un navegador externo.
La base de datos no debe exponerse directamente a Internet. EC2 debe acceder a RDS
mediante la red privada de AWS y las reglas de seguridad correspondientes.
PARTE X. APLICACIÓN DE LA PROGRAMACIÓN
ORIENTADA A OBJETOS
IDENTIFICACIÓN DE LOS PRINCIPIOS POO EN
EUREKABANK
El proyecto permite aplicar los cuatro principios fundamentales de la programación
orientada a objetos.
ENCAPSULAMIENTO
Consiste en proteger los datos de un objeto y controlar la forma en que pueden
modificarse.
Ejemplo:
public class Cuenta
{
public int IdCuenta { get; set; }
public string NumeroCuenta { get; set; } = "";
public decimal Saldo { get; private set; }
public void Depositar(decimal valor)
{
if (valor <= 0)
throw new ArgumentException(
"Valor incorrecto.");
Saldo += valor;
}
public void Retirar(decimal valor)
{
if (valor <= 0 || valor > Saldo)
throw new InvalidOperationException(
"Retiro no permitido.");
Saldo -= valor;
}
}
93

El modificador private set impide modificar directamente el saldo desde otras clases.
El cambio debe realizarse mediante las operaciones autorizadas.
HERENCIA
Permite crear clases especializadas a partir de una clase general.
Ejemplo:
public abstract class CuentaBancaria
{
public int IdCuenta { get; set; }
public decimal Saldo { get; protected set; }
public abstract decimal CalcularInteres();
}
public class CuentaAhorros : CuentaBancaria
{
public override decimal CalcularInteres()
{
return Saldo * 0.02m;
}
}
public class CuentaCorriente : CuentaBancaria
{
public override decimal CalcularInteres()
{
return 0;
}
}
En este ejemplo:
▪ CuentaBancaria es la clase base.
▪ CuentaAhorros hereda de CuentaBancaria.
▪ CuentaCorriente hereda de CuentaBancaria.
▪ Cada clase implementa su propia operación de cálculo de intereses.
El porcentaje es exclusivamente ilustrativo.
POLIMORFISMO
Permite que diferentes objetos respondan de manera distinta ante una misma
operación.
Ejemplo:
CuentaBancaria cuenta1 = new CuentaAhorros();
CuentaBancaria cuenta2 = new CuentaCorriente();
Console.WriteLine(cuenta1.CalcularInteres());
Console.WriteLine(cuenta2.CalcularInteres());
Aunque ambas variables son del tipo CuentaBancaria, ejecutan implementaciones
diferentes.
94

29.4. ABSTRACCIÓN
Consiste en representar las características esenciales de un objeto sin exponer todos
los detalles de implementación.

Por ejemplo, el cliente utiliza la operación:
Depositar(100);
No necesita conocer los detalles internos de cómo Entity Framework genera el SQL ni
cómo se registra la transacción.

| PARTE  | XI.  RESUMEN  | DE  LA  | ARQUITECTURA  |
| ------ | ------------- | ------- | ------------- |
TECNOLÓGICA
¿CÓMO SE INTEGRAN TODAS LAS TECNOLOGÍAS?

Tabla 21. Integración de las tecnologías del Mashup EurekaBank.

| Componente  | Tecnología  |     | Responsabilidad       |
| ----------- | ----------- | --- | --------------------- |
| Lenguaje    | C  #        |     | Implementación de la  |
lógica.
| Plataforma    | . NET 10  |     | Ejecución de la aplicación.  |
| ------------- | --------- | --- | ---------------------------- |
| Arquitectura  | MVC       |     | Separación de                |
responsabilidades.
| POO  | Clases, objetos, herencia,  |     | Modelado del negocio.  |
| ---- | --------------------------- | --- | ---------------------- |
encapsulamiento
| ORM            | E ntity Framework Core  |     | Mapeo objeto-relacional.    |
| -------------- | ----------------------- | --- | --------------------------- |
| Base de datos  | S QL Server             |     | Persistencia.               |
| Nube           | A  WS RDS               |     | Alojamiento de SQL Server.  |
| Servidor web   | I IS / EC2              |     | Publicación de la           |
aplicación.
| Interfaz  | Razor, HTML, CSS y Bootstrap  |     | Presentación de la  |
| --------- | ----------------------------- | --- | ------------------- |
información.
| API REST         | A  SP.NET Core            |     | Exposición de servicios.  |
| ---------------- | ------------------------- | --- | ------------------------- |
| Mapas            | L eaflet / OpenStreetMap  |     | Ubicación de agencias.    |
| Geolocalización  | Geolocation API           |     | Ubicación del cliente.    |

| Enrutamiento  | OSRM              |     | Cálculo de rutas.          |
| ------------- | ----------------- | --- | -------------------------- |
| Divisas       | F rankfurter API  |     | Consulta de cotizaciones.  |
| Formato de    | JSON              |     | Intercambio de             |
| datos         |                   |     | información.               |
FLUJO COMPLETO DE FUNCIONAMIENTO
El siguiente diagrama representa la interacción general de la aplicación.

95

| PARTE  | XII.  | ACTIVIDAD  | ACADÉMICA  |     | PARA  | LOS  |
| ------ | ----- | ---------- | ---------- | --- | ----- | ---- |
ESTUDIANTES
| TALLER  | PRÁCTICO:  | DESARROLLO  |     | DE  UN  | MASHUP  | WEB  |
| ------- | ---------- | ----------- | --- | ------- | ------- | ---- |
PARA EUREKABANK
Objetivo: construir una aplicación web que integre una base de datos relacional en
AWS con servicios externos, utilizando C#, ASP.NET Core MVC, Entity Framework Core
y POO.

| ACTIVIDADES  |     | QUE  | DEBEN  | DESARROLLAR  |     | LOS  |
| ------------ | --- | ---- | ------ | ------------ | --- | ---- |
ESTUDIANTES
Tabla 22.  Actividades a desarrollar por los estudiantes.
| N.º  Actividad                                 |     |     |     | Producto esperado           |     |     |
| ---------------------------------------------- | --- | --- | --- | --------------------------- | --- | --- |
| 1  Analizar los requerimientos de              |     |     |     | Documento de                |     |     |
| EurekaBank.                                    |     |     |     | requerimientos.             |     |     |
| 2  Diseñar el modelo entidad-relación.         |     |     |     | Diagrama ER.                |     |     |
| 3  Crear la base de datos en AWS RDS.          |     |     |     | Instancia SQL Server.       |     |     |
| 4  Crear el proyecto MVC.                      |     |     |     | Solución en Visual Studio.  |     |     |
| 5  Implementar las clases POO.                 |     |     |     | Modelos C#.                 |     |     |
| 6  Configurar Entity Framework.                |     |     |     | DbContext y migraciones.    |     |     |
| 7  Implementar el CRUD de clientes.            |     |     |     | Módulo funcional.           |     |     |
| 8  Implementar consulta de cuentas.            |     |     |     | Módulo funcional.           |     |     |
| 9  Implementar depósitos y retiros simulados.  |     |     |     | Servicio bancario.          |     |     |
| 10  Integrar Leaflet y OpenStreetMap.          |     |     |     | Mapa de agencias.           |     |     |
| 11  Integrar Geolocation API y OSRM.           |     |     |     | Localización y rutas.       |     |     |
| 12  Integrar Frankfurter API.                  |     |     |     | Conversión informativa.     |     |     |
96

13 Implementar autenticación y autorización. Módulo seguro.
14 Ejecutar pruebas. Informe de resultados.
15 Publicar en AWS. Aplicación desplegada.
RÚBRICA DE EVALUACIÓN
Tabla 23. Rúbrica de evaluación.
Criterio Porcentaje
Análisis y diseño de requerimientos 10%
Diseño de la base de datos 10%
Implementación de POO 15%
Implementación de MVC 15%
Implementación de Entity Framework Core 15%
Integración de API externas 15%
Seguridad y validaciones 10%
Pruebas y documentación 5%
Despliegue en AWS 5%
Total 100%
34. Preguntas de evaluación y reflexión
1. ¿Por qué se considera que EurekaBank es un Mashup Web?
2. ¿Qué ventajas ofrece utilizar ASP.NET Core MVC en lugar de
concentrar toda la aplicación en una sola clase?
3. ¿Qué diferencia existe entre Entity Framework Core y SQL
Server?
4. ¿Qué significa ORM y qué problema resuelve?
5. ¿Cuál es la diferencia entre Code First y Database First?
6. ¿Qué ventajas ofrece almacenar la información en Amazon
RDS?
7. ¿Por qué es conveniente separar los controladores de los
servicios del negocio?
8. ¿Cómo se comunican los componentes de EurekaBank con
Leaflet?
9. ¿Qué función cumple JSON en la integración de servicios?
97

10. ¿Qué diferencia existe entre una API propia y una API
externa?
11. ¿Qué sucede si OSRM no responde?
12. ¿Por qué es necesario utilizar transacciones para registrar
depósitos y retiros?
13. ¿Cómo se aplican encapsulamiento, herencia y polimorfismo
en el sistema?
14. ¿Qué medidas deben aplicarse para proteger la información
bancaria?
15. ¿Qué ventajas y limitaciones tiene consumir servicios
externos en un Mashup Web?
36. Conclusión del proyecto
El desarrollo de EurekaBank permite integrar en un mismo
proyecto los principales conceptos de Ingeniería de Software y
desarrollo de aplicaciones web modernas.
El estudiante podrá comprender cómo:
• Utilizar C# y programación orientada a objetos para
representar un sistema financiero.
• Aplicar MVC para separar el modelo, la vista y el
controlador.
• Utilizar Entity Framework Core como ORM.
• Crear y administrar una base de datos SQL Server en AWS.
• Integrar API REST propias y externas.
• Combinar información bancaria con mapas, geolocalización
y rutas.
• Implementar reglas de negocio y transacciones.
• Desplegar una aplicación web en infraestructura de nube.
98

Mi recomendación para organizar la enseñanza: desarrollar el
proyecto en tres entregas progresivas:
1. Primera entrega: MVC + POO + Entity Framework Core +
SQL Server en AWS. CRUD de clientes, cuentas y
movimientos simulados.
2. Segunda entrega: Mashup Web + API REST + Leaflet +
OpenStreetMap + Geolocation + OSRM + Frankfurter.
3. Tercera entrega: autenticación, autorización, seguridad,
pruebas y despliegue en AWS.
Así los estudiantes primero dominan la construcción de una
aplicación web tradicional y después comprenden cómo
convertirla en un Mashup Web mediante la integración de
servicios externos.
Una precisión importante: el código presentado constituye una
base didáctica funcional para desarrollar el proyecto, pero no una
plataforma bancaria lista para producción. Para ello todavía se
requiere completar autenticación, autorización, concurrencia,
auditoría, protección de datos y controles de seguridad
adicionales.
99

PARTE PRÁCTICA DOS
AMPLIACIÓN DEL PROYECTO EUREKABANK: IMPLEMENTACIÓN DE
PAGOS MEDIANTE CÓDIGOS QR A ESTABLECIMIENTOS
COMERCIALES
Puede incorporar al proyecto anterior un módulo de pagos mediante códigos QR,
utilizando C#, ASP.NET Core MVC, Entity Framework Core, POO y SQL Server en AWS.
La idea es que EurekaBank permita a un cliente escanear un código QR de un
establecimiento, consultar los datos del comercio, ingresar o confirmar el importe y
realizar un pago simulado que se registre en su cuenta bancaria y en el historial de
transacciones.
Esta ampliación convierte a EurekaBank en un Mashup Web más completo, integrando
servicios bancarios, comercios, pagos digitales y generación y lectura de códigos QR.
OBJETIVO DE LA NUEVA FUNCIONALIDAD
Implementar un sistema de pagos QR que permita:
• Registrar establecimientos comerciales.
• Asociar cada establecimiento con un código QR.
• Generar códigos QR para pagos.
• Escanear códigos QR desde un teléfono.
• Identificar el establecimiento destinatario.
• Consultar el importe del pago.
• Seleccionar una cuenta bancaria del cliente.
• Confirmar el pago.
• Validar saldo disponible.
• Debitar el importe de la cuenta.
• Registrar la transacción.
• Generar un comprobante de pago.
• Consultar el historial de pagos.
Importante: implementaremos primero un circuito de pagos simulado dentro de
EurekaBank. No conectará con bancos reales, redes interbancarias ni sistemas de
liquidación. Para pagos reales se necesitaría integrar un proveedor de pagos o una red
bancaria autorizada.
100

FUNCIONAMIENTO DEL PAGO QR
En un mashup bancario (integración de APIs y servicios de distintos bancos o fintechs
en una sola aplicación o experiencia), un código QR actúa como disparador visual y
puente de datos: transporta la referencia de pago, un identificador o una URL/deep
link que conecta el escaneo con la orquestación de cuentas o pagos detrás.
Figura 21. Funcionamiento del QR en el Mashup EurekaBank.
ARQUITECTURA AMPLIADA
El módulo QR se incorpora a la arquitectura que ya se definió.
101

COMPONENTES NUEVOS
Tabla 24. Componentes nuevos del Mashup añadido código QR.
Componente Responsabilidad
Establecimiento Registrar y administrar comercios.
QR Identificar al comercio y, opcionalmente, una solicitud de
pago.
PagosQRController Recibir solicitudes de pago.
PagoQRService Ejecutar validaciones y operaciones financieras.
PagoQR Registrar el pago y su estado.
Movimiento Registrar el débito y crédito correspondiente.
Comprobante Presentar el resultado al cliente.
102

PARTE I. DISEÑO FUNCIONAL DEL SISTEMA DE PAGOS QR
TIPOS DE CÓDIGOS QR QUE SE IMPLEMENTARÁN
Figura 22. Tipos de códigos QR a implementar en el Mashup EurekaBank.
Posteriormente puede incorporar QR estáticos.
REGLAS DE NEGOCIO
Tabla 25. Reglas de negocio del Mashup añadido código QR.
Código Regla
RQ01 El establecimiento debe estar activo.
RQ02 El QR debe existir y estar vigente.
RQ03 El importe debe ser mayor que cero.
RQ04 El cliente debe estar autenticado.
RQ05 El cliente solo puede pagar desde sus propias cuentas.
RQ06 La cuenta debe estar activa.
RQ07 Debe existir saldo suficiente.
RQ08 El QR no puede pagarse más de una vez.
RQ09 El débito y el crédito deben ejecutarse atómicamente.
RQ10 Cada pago debe tener un identificador único.
RQ11 Los pagos confirmados no deben eliminarse físicamente.
RQ12 Una solicitud vencida no puede cobrarse.
103

FLUJO DE NEGOCIO
104

PARTE II. AMPLIAR LA BASE DE DATOS SQL SERVER
EN AWS
CREAR LA ENTIDAD ESTABLECIMIENTO
Agregar el archivo:
Models/Establecimiento.cs
using System.ComponentModel.DataAnnotations;
namespace EurekaBank.Models
{
public class Establecimiento
{
[Key]
public int IdEstablecimiento { get; set; }
[Required]
[StringLength(150)]
public string NombreComercial { get; set; } = "";
[Required]
[StringLength(13)]
public string IdentificacionTributaria { get; set; } = "";
[StringLength(200)]
public string Direccion { get; set; } = "";
[StringLength(100)]
public string Correo { get; set; } = "";
public bool Activo { get; set; } = true;
// Cuenta receptora de pagos
public int IdCuentaReceptora { get; set; }
public Cuenta? CuentaReceptora { get; set; }
}
}
La cuenta receptora permitirá que el pago se acredite en la cuenta del establecimiento.
En un sistema real, esta relación debería representar una cuenta comercial
debidamente verificada y no una cuenta elegida arbitrariamente.
CREAR LA ENTIDAD SolicitudPagoQR
Archivo:
Models/SolicitudPagoQR.cs
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
namespace EurekaBank.Models
{
public class SolicitudPagoQR
{
105

[Key]
public int IdSolicitud { get; set; }
// Token aleatorio, único y no predecible
[Required]
[StringLength(64)]
public string Token { get; set; } = "";
public int IdEstablecimiento { get; set; }
public Establecimiento? Establecimiento { get; set; }
[Column(TypeName = "decimal(18,2)")]
public decimal Importe { get; set; }
[StringLength(3)]
public string Moneda { get; set; } = "USD";
public DateTime FechaCreacionUtc { get; set; }
public DateTime FechaExpiracionUtc { get; set; }
public bool Pagada { get; set; }
public int? IdPago { get; set; }
}
}
¿POR QUÉ UTILIZAR UN TOKEN?
No conviene incluir en el QR información sensible como:
▪ Número de cuenta completo.
▪ Contraseña.
▪ Datos personales del cliente.
▪ Credenciales bancarias.
El QR contendrá una URL con un token aleatorio.
Por ejemplo:
https://eurekabank.example/PagosQR/Resolver/AbC...token...
El token identifica la solicitud, pero no autoriza por sí mismo el pago. El servidor
siempre debe verificar autenticación, vigencia, estado y permisos.
CREAR LA ENTIDAD PagoQR
Archivo:
Models/PagoQR.cs
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
namespace EurekaBank.Models
{
public class PagoQR
{
106

[Key]
public int IdPago { get; set; }
[Required]
public Guid Referencia { get; set; }
public int IdSolicitud { get; set; }
public int IdCuentaOrigen { get; set; }
public int IdCuentaDestino { get; set; }
[Column(TypeName = "decimal(18,2)")]
public decimal Importe { get; set; }
public DateTime FechaPagoUtc { get; set; }
[StringLength(20)]
public string Estado { get; set; } = "CONFIRMADO";
[StringLength(100)]
public string IdempotencyKey { get; set; } = "";
}
}
Estados posibles
Tabla 26. Estados posibles del Mashup añadido código QR.
Estado Significado
PENDIENTE Solicitud creada.
CONFIRMADO Pago procesado correctamente.
RECHAZADO Pago no autorizado o no procesado.
EXPIRADO Solicitud vencida.
CANCELADO Solicitud cancelada antes del pago.
En una implementación bancaria real, los estados y transiciones deben definirse
rigurosamente y no permitir que una operación confirmada se convierta
arbitrariamente en pendiente.
AMPLIAR EurekaBankContext
En Data/EurekaBankContext.cs, agregar:
public DbSet<Establecimiento> Establecimientos
=> Set<Establecimiento>();
public DbSet<SolicitudPagoQR> SolicitudesPagoQR
=> Set<SolicitudPagoQR>();
public DbSet<PagoQR> PagosQR
=> Set<PagoQR>();
107

En OnModelCreating, agregar:
modelBuilder.Entity<SolicitudPagoQR>()
.HasIndex(s => s.Token)
.IsUnique();
modelBuilder.Entity<PagoQR>()
.HasIndex(p => p.Referencia)
.IsUnique();
modelBuilder.Entity<PagoQR>()
.HasIndex(p => p.IdSolicitud)
.IsUnique();
modelBuilder.Entity<PagoQR>()
.HasIndex(p => p.IdempotencyKey)
.IsUnique();
modelBuilder.Entity<Establecimiento>()
.HasOne(e => e.CuentaReceptora)
.WithMany()
.HasForeignKey(e => e.IdCuentaReceptora)
.OnDelete(DeleteBehavior.Restrict);
Esto establece restricciones que ayudan a evitar pagos duplicados. En este ejemplo
cada solicitud representa un solo pago. Por eso IdSolicitud es único en PagoQR.
CREAR LA MIGRACIÓN
Desde la consola de NuGet:
Add-Migration AgregarPagosQR
Después:
Update-Database
Entity Framework Core actualizará la base de datos EurekaBankDB alojada en AWS
RDS.
PARTE III. GENERACIÓN DE CÓDIGOS QR
INSTALAR LA BIBLIOTECA QRCODER
Se utilizará la biblioteca de código abierto QRCoder para generar imágenes QR desde
C#.
Documentación: QRCoder – GitHub.
En Visual Studio, abrir NuGet Package Manager y ejecutar:
Install-Package QRCoder
CREAR EL SERVICIO DE GENERACIÓN QR
Crear:
Services/QRGeneratorService.cs
108

using QRCoder;
namespace EurekaBank.Services
{
public class QRGeneratorService
{
public byte[] GenerarQR(string contenido)
{
using var qrGenerator = new QRCodeGenerator();
using var qrData = qrGenerator.CreateQrCode(
contenido,
QRCodeGenerator.ECCLevel.Q
);
var png = new PngByteQRCode(qrData);
return png.GetGraphic(20);
}
}
}
Este servicio recibe un texto o URL y genera una imagen PNG representando el código
QR.
REGISTRAR EL SERVICIO
En Program.cs:
builder.Services.AddScoped<QRGeneratorService>();
CREAR UN VIEWMODEL PARA GENERAR EL QR
Archivo:
ViewModels/CrearSolicitudQRViewModel.cs
using System.ComponentModel.DataAnnotations;
namespace EurekaBank.ViewModels
{
public class CrearSolicitudQRViewModel
{
[Required]
public int IdEstablecimiento { get; set; }
[Range(0.01, 100000)]
public decimal Importe { get; set; }
[Required]
public string Descripcion { get; set; } = "";
}
}
El ViewModel permite transportar los datos del formulario sin exponer directamente
todas las propiedades de las entidades de persistencia.
109

CREAR EL SERVICIO DE SOLICITUDES QR
Archivo:
Services/SolicitudQRService.cs
using System.Security.Cryptography;
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
using EurekaBank.Models;
namespace EurekaBank.Services
{
public class SolicitudQRService
{
private readonly EurekaBankContext _context;
public SolicitudQRService(EurekaBankContext context)
{
_context = context;
}
public async Task<SolicitudPagoQR> CrearAsync(
int idEstablecimiento,
decimal importe)
{
if (importe <= 0)
throw new ArgumentException(
"El importe debe ser positivo.");
var establecimiento =
await _context.Establecimientos
.FirstOrDefaultAsync(e =>
e.IdEstablecimiento == idEstablecimiento
&& e.Activo);
if (establecimiento == null)
throw new InvalidOperationException(
"Establecimiento no disponible.");
var token = Convert.ToHexString(
RandomNumberGenerator.GetBytes(32)
);
var solicitud = new SolicitudPagoQR
{
Token = token,
IdEstablecimiento = idEstablecimiento,
Importe = importe,
Moneda = "USD",
FechaCreacionUtc = DateTime.UtcNow,
FechaExpiracionUtc =
DateTime.UtcNow.AddMinutes(10),
Pagada = false
};
110

_context.SolicitudesPagoQR.Add(solicitud);
await _context.SaveChangesAsync();
return solicitud;
}
}
}
Registrar el servicio:
builder.Services.AddScoped<SolicitudQRService>();
¿QUÉ SUCEDE AL GENERAR UNA SOLICITUD?
1. Se verifica que el establecimiento exista.
2. Se valida que esté activo.
3. Se genera un token aleatorio criptográficamente seguro.
4. Se establece el importe.
5. Se fija una expiración de diez minutos.
6. Se guarda la solicitud en SQL Server.
7. Se genera la URL que se codificará en el QR.
El QR no se genera con el número secuencial de la solicitud, porque un identificador
predecible facilitaría la enumeración de solicitudes.
PARTE IV. CONTROLADOR PARA GENERAR EL QR
DEL ESTABLECIMIENTO
Crear PagosQRController
Archivo:
Controllers/PagosQRController.cs
Este controlador coordinará la generación, lectura y confirmación de pagos.
Para el primer ejercicio implementaremos la generación del QR y la consulta de la
solicitud.
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
using EurekaBank.Services;
using EurekaBank.ViewModels;
namespace EurekaBank.Controllers
{
public class PagosQRController : Controller
{
private readonly EurekaBankContext _context;
private readonly SolicitudQRService _solicitudService;
private readonly QRGeneratorService _qrService;
public PagosQRController(
EurekaBankContext context,
SolicitudQRService solicitudService,
QRGeneratorService qrService)
{
111

_context = context;
_solicitudService = solicitudService;
_qrService = qrService;
}
[HttpGet]
public async Task<IActionResult> Crear()
{
ViewBag.Establecimientos =
await _context.Establecimientos
.Where(e => e.Activo)
.ToListAsync();
return View();
}
[HttpPost]
[ValidateAntiForgeryToken]
public async Task<IActionResult> Crear(
CrearSolicitudQRViewModel model)
{
if (!ModelState.IsValid)
{
ViewBag.Establecimientos =
await _context.Establecimientos
.Where(e => e.Activo)
.ToListAsync();
return View(model);
}
var solicitud = await _solicitudService.CrearAsync(
model.IdEstablecimiento,
model.Importe
);
var urlPago = Url.Action(
"Resolver",
"PagosQR",
new { token = solicitud.Token },
Request.Scheme
);
var imagen = _qrService.GenerarQR(urlPago!);
ViewBag.QRBase64 =
Convert.ToBase64String(imagen);
ViewBag.UrlPago = urlPago;
ViewBag.Token = solicitud.Token;
return View("QRGenerado");
}
[HttpGet]
public async Task<IActionResult> Resolver(string token)
112

{
var solicitud = await _context.SolicitudesPagoQR
.Include(s => s.Establecimiento)
.AsNoTracking()
.FirstOrDefaultAsync(s => s.Token == token);
if (solicitud == null)
return NotFound();
if (solicitud.Pagada ||
solicitud.FechaExpiracionUtc <= DateTime.UtcNow)
{
return BadRequest(
"Solicitud vencida o ya procesada.");
}
return View("ConfirmarPago", solicitud);
}
}
}
Importante: en este punto Resolver solo presenta la solicitud. En el proyecto final debe
requerir autenticación y aplicar autorización. Nunca debe ejecutar el débito al abrir la
URL.
CREAR LA VISTA PARA GENERAR SOLICITUDES
Archivo:
Views/PagosQR/Crear.cshtml
@{
ViewData["Title"] = "Crear pago QR";
}
<h2>Generar QR de pago</h2>
<form asp-action="Crear" method="post">
<div class="mb-3">
<label class="form-label">
Establecimiento
</label>
<select name="IdEstablecimiento"
class="form-select"
required>
@foreach (var establecimiento
in ViewBag.Establecimientos)
{
<option value="@establecimiento.IdEstablecimiento">
@establecimiento.NombreComercial
</option>
}
113

</select>
</div>
<div class="mb-3">
<label class="form-label">
Importe USD
</label>
<input name="Importe"
type="number"
min="0.01"
step="0.01"
class="form-control"
required/>
</div>
<div class="mb-3">
<label class="form-label">
Descripción
</label>
<input name="Descripcion"
class="form-control"
maxlength="100"/>
</div>
<button class="btn btn-primary"
type="submit">
Generar QR
</button>
</form>
Para producción, este formulario debe estar disponible únicamente para usuarios
autorizados del establecimiento y el importe debe validarse también en el servidor.
MOSTRAR EL QR GENERADO
Archivo:
Views/PagosQR/QRGenerado.cshtml
@{
ViewData["Title"] = "QR generado";
}
<h2>Solicitud de pago generada</h2>
<p>El código QR está disponible para el cliente.</p>
<div class="text-center">
<img src="data:image/png;base64,@ViewBag.QRBase64"
alt="Código QR de pago"
style="max-width:300px;width:100%"/>
114

<p class="mt-3">
<strong>URL de pago:</strong>
</p>
<a href="@ViewBag.UrlPago">
@ViewBag.UrlPago
</a>
</div>
Ahora el establecimiento podrá generar una solicitud y presentar el QR al cliente.
PARTE V. ESCANEAR EL QR DESDE EL TELÉFONO
Para escanear un código QR desde tu celular, solo abre la aplicación de Cámara, apunta
al código sin tomar foto y toca el enlace que aparece en pantalla. La mayoría de los
teléfonos actuales ya lo hacen de forma automática.
INCORPORAR EL ESCÁNER QR
Figura 23. Incorporar el escáner QR en el Mashup EurekaBank.
Para leer códigos QR desde el navegador utilizaremos la biblioteca html5-qrcode.
Documentación: html5-qrcode – GitHub.
La cámara se utilizará desde el navegador, por lo que la aplicación deberá funcionar
mediante HTTPS, salvo excepciones locales de desarrollo.
115

CREAR LA VISTA DE ESCANEO
Archivo:
Views/PagosQR/Escanear.cshtml
@{
ViewData["Title"] = "Escanear QR";
}
<h2>Pago QR EurekaBank</h2>
<p>
Escanee el código QR del establecimiento
para identificar el pago.
</p>
<div id="reader"
style="width:100%;max-width:500px">
</div>
<div id="resultado" class="mt-3"></div>
<script src="https://unpkg.com/html5-qrcode">
</script>
<script>
const scanner = new Html5Qrcode("reader");
async function iniciarScanner() {
try {
await scanner.start(
{ facingMode: "environment" },
{
fps: 10,
qrbox: {
width: 250,
height: 250
}
},
async function(decodedText) {
await scanner.stop();
const resultado =
document.getElementById("resultado");
// Validar que el QR sea una URL HTTPS
// del dominio autorizado de EurekaBank.
let url;
116

try {
url = new URL(decodedText);
} catch {
resultado.innerText =
"Código QR inválido.";
return;
}
if (url.protocol !== "https:" ||
url.hostname !==
window.location.hostname ||
!url.pathname.startsWith(
"/PagosQR/Resolver/")) {
resultado.innerText =
"QR no reconocido por EurekaBank.";
return;
}
window.location.href = url.href;
}
);
} catch (error) {
document.getElementById("resultado")
.innerText =
"No se pudo activar la cámara.";
}
}
iniciarScanner();
</script>
RESULTADO
El cliente podrá abrir el módulo QR desde su teléfono, activar la cámara y escanear el
código presentado por el establecimiento.
La URL se validará antes de navegar.
La validación del navegador es una medida de usabilidad, no una barrera de seguridad
definitiva. El servidor deberá verificar siempre el token y el estado de la solicitud.
117

PARTE VI. CONFIRMAR Y EJECUTAR EL PAGO
VISTA DE CONFIRMACIÓN
Una vez escaneado el QR, EurekaBank debe presentar:
Figura 24. Vista de confirmación de pago en el Mashup EurekaBank.
Crear la vista ConfirmarPago.cshtml
Archivo:
Views/PagosQR/ConfirmarPago.cshtml
@model EurekaBank.Models.SolicitudPagoQR
@{
ViewData["Title"] = "Confirmar pago";
}
<h2>Confirmar pago QR</h2>
<div class="card">
<div class="card-body">
<h4>
@Model.Establecimiento?.NombreComercial
</h4>
<h2 class="text-primary">
@Model.Importe.ToString("C")
</h2>
<p>
Moneda: @Model.Moneda
</p>
118

<p>
Vence:
@Model.FechaExpiracionUtc.ToString("u")
</p>
<form asp-action="Confirmar"
method="post">
@Html.AntiForgeryToken()
<input type="hidden"
name="token"
value="@Model.Token"/>
<label>Cuenta de origen</label>
<select name="idCuentaOrigen"
class="form-select"
required>
<option value="1">
Cuenta de prueba
</option>
</select>
<button type="submit"
class="btn btn-success mt-3">
Confirmar pago
</button>
</form>
</div>
</div>
Este formulario es una maqueta inicial. En la aplicación completa, la cuenta debe
seleccionarse de las cuentas del cliente autenticado; no se debe mostrar una cuenta
fija ni confiar en el identificador enviado por el navegador.
IMPLEMENTAR EL SERVICIO TRANSACCIONAL DE PAGOS QR
Esta es la parte más importante del proyecto.
Un pago QR no debe consistir únicamente en restar dinero de una cuenta. Debe
garantizar que el importe se debite al cliente y se acredite al establecimiento de
manera consistente.
En la simulación:
▪ La cuenta del cliente será la cuenta de origen.
▪ La cuenta del establecimiento será la cuenta de destino.
▪ El importe será el registrado en la solicitud QR.
▪ Se generarán dos movimientos.
▪ Se registrará una única transacción de pago.
▪ Todo se ejecutará dentro de una transacción SQL.
119

Crear PagoQRService.cs
Archivo:
Services/PagoQRService.cs
using System.Data;
using Microsoft.EntityFrameworkCore;
using EurekaBank.Data;
using EurekaBank.Models;
namespace EurekaBank.Services
{
public class PagoQRService
{
private readonly EurekaBankContext _context;
public PagoQRService(EurekaBankContext context)
{
_context = context;
}
public async Task<Guid> PagarAsync(
string token,
int idClienteAutenticado,
int idCuentaOrigen,
string idempotencyKey)
{
if (string.IsNullOrWhiteSpace(token))
throw new ArgumentException("Token inválido.");
if (string.IsNullOrWhiteSpace(idempotencyKey))
throw new ArgumentException(
"Se requiere una clave de idempotencia.");
// Una transacción SERIALIZABLE reduce el riesgo
// de lecturas concurrentes inconsistentes.
await using var tx =
await _context.Database.BeginTransactionAsync(
IsolationLevel.Serializable);
// Comprobar si esta solicitud ya fue procesada
var pagoExistente = await _context.PagosQR
.FirstOrDefaultAsync(p =>
p.IdempotencyKey == idempotencyKey);
if (pagoExistente != null)
{
await tx.CommitAsync();
return pagoExistente.Referencia;
}
// Obtener solicitud QR
var solicitud = await _context.SolicitudesPagoQR
.FirstOrDefaultAsync(s => s.Token == token);
120

if (solicitud == null)
throw new InvalidOperationException(
"Solicitud QR inexistente.");
if (solicitud.Pagada)
throw new InvalidOperationException(
"Esta solicitud ya fue pagada.");
if (solicitud.FechaExpiracionUtc <= DateTime.UtcNow)
throw new InvalidOperationException(
"La solicitud QR ha expirado.");
// Obtener establecimiento
var establecimiento =
await _context.Establecimientos
.FirstOrDefaultAsync(e =>
e.IdEstablecimiento ==
solicitud.IdEstablecimiento
&& e.Activo);
if (establecimiento == null)
throw new InvalidOperationException(
"Establecimiento inactivo.");
// Obtener cuentas
var origen = await _context.Cuentas
.FirstOrDefaultAsync(c =>
c.IdCuenta == idCuentaOrigen
&& c.IdCliente == idClienteAutenticado);
var destino = await _context.Cuentas
.FirstOrDefaultAsync(c =>
c.IdCuenta ==
establecimiento.IdCuentaReceptora);
if (origen == null)
throw new InvalidOperationException(
"Cuenta de origen no autorizada.");
if (destino == null)
throw new InvalidOperationException(
"Cuenta receptora no disponible.");
if (origen.IdCuenta == destino.IdCuenta)
throw new InvalidOperationException(
"Las cuentas no pueden ser iguales.");
if (origen.Saldo < solicitud.Importe)
throw new InvalidOperationException(
"Saldo insuficiente.");
// En producción se verificaría también
// el estado activo de ambas cuentas.
121

// Crear el registro del pago
var referencia = Guid.NewGuid();
var pago = new PagoQR
{
Referencia = referencia,
IdSolicitud = solicitud.IdSolicitud,
IdCuentaOrigen = origen.IdCuenta,
IdCuentaDestino = destino.IdCuenta,
Importe = solicitud.Importe,
FechaPagoUtc = DateTime.UtcNow,
Estado = "CONFIRMADO",
IdempotencyKey = idempotencyKey
};
// Debitar al cliente
origen.Saldo -= solicitud.Importe;
// Acreditar al establecimiento
destino.Saldo += solicitud.Importe;
// Movimiento de débito
_context.Movimientos.Add(new Movimiento
{
IdCuenta = origen.IdCuenta,
Tipo = "PAGO_QR",
Valor = solicitud.Importe,
Fecha = DateTime.UtcNow,
Descripcion =
"Pago QR referencia " + referencia
});
// Movimiento de crédito
_context.Movimientos.Add(new Movimiento
{
IdCuenta = destino.IdCuenta,
Tipo = "COBRO_QR",
Valor = solicitud.Importe,
Fecha = DateTime.UtcNow,
Descripcion =
"Cobro QR referencia " + referencia
});
_context.PagosQR.Add(pago);
solicitud.Pagada = true;
solicitud.IdPago = pago.IdPago;
await _context.SaveChangesAsync();
await tx.CommitAsync();
return referencia;
}
}
}
Registrar el servicio en Program.cs:
builder.Services.AddScoped<PagoQRService>();
122

EXPLICACIÓN DEL ALGORITMO
Tabla 27. Explicación del algoritmo.
Paso Operación Resultado
1 Iniciar transacción SQL Protege el conjunto de operaciones.
2 Verificar idempotencia Evita repetir un pago procesado.
3 Consultar token QR Identifica la solicitud.
4 Verificar expiración Rechaza solicitudes vencidas.
5 Consultar comercio Determina el destinatario.
6 Verificar propiedad de cuenta Impide usar cuentas ajenas.
7 Validar saldo Evita sobregiros no autorizados.
8 Debitar origen Disminuye el saldo del cliente.
9 Acreditar destino Incrementa el saldo comercial.
10 Registrar movimientos Conserva trazabilidad.
11 Registrar pago Guarda la referencia.
12 Marcar QR pagado Impide reutilización.
13 Confirmar transacción Persiste las operaciones.
CONSIDERACIONES IMPORTANTES
El ejemplo muestra el flujo transaccional, pero hay algunos aspectos que deben
completarse para una versión robusta:
• La clave de idempotencia debe generarse por operación y reutilizarse en los
reintentos de esa misma operación.
• El token QR debe tener una política de expiración y revocación.
• Las cuentas deben validarse como activas y aptas para recibir o enviar pagos.
• Deben controlarse conflictos de concurrencia y restricciones únicas.
• Los estados deben cambiar mediante transiciones válidas.
• Los importes deben manejarse en decimal y con reglas de moneda explícitas.
• Debe incorporarse auditoría de pagos.
• El sistema debe gestionar correctamente errores de confirmación y
reintentos.
Para un entorno real, el servicio requiere además mecanismos de idempotencia
persistente, control de concurrencia y reconciliación para evitar que una respuesta
HTTP fallida provoque un pago duplicado.
INCORPORAR LA ACCIÓN CONFIRMAR EN EL CONTROLADOR
En PagosQRController.cs, inyectar PagoQRService y añadir la acción:
[HttpPost]
[ValidateAntiForgeryToken]
[Microsoft.AspNetCore.Authorization.Authorize]
public async Task<IActionResult> Confirmar(
string token,
int idCuentaOrigen,
string idempotencyKey)
{
try
{
// Obtener el ID del cliente desde la identidad
// autenticada y su vínculo con la cuenta bancaria.
// No confiar en un IDCliente enviado por el formulario.
123

int idClienteAutenticado =
ObtenerIdClienteDesdeClaims();
var referencia = await _pagoService.PagarAsync(
token,
idClienteAutenticado,
idCuentaOrigen,
idempotencyKey
);
return RedirectToAction(
"Comprobante",
new { referencia }
);
}
catch (InvalidOperationException ex)
{
ModelState.AddModelError("", ex.Message);
return View("ErrorPago");
}
}
El método ObtenerIdClienteDesdeClaims() es ilustrativo: se debe implementar
mediante ASP.NET Core Identity y una relación segura entre el usuario autenticado y
el cliente bancario.
No debe utilizarse un valor fijo ni confiar en un identificador enviado por el navegador.
PARTE VII. COMPROBANTE E HISTORIAL DE PAGOS
GENERAR EL COMPROBANTE DE PAGO
Después de confirmar una transacción, EurekaBank presentará un comprobante.
Figura 25. Generar comprobante de pago
124

CREAR EL CONTROLADOR DEL COMPROBANTE
Agregar en PagosQRController:
[Microsoft.AspNetCore.Authorization.Authorize]
public async Task<IActionResult> Comprobante(Guid referencia)
{
var pago = await _context.PagosQR
.Include(p => p.IdCuentaOrigen)
.FirstOrDefaultAsync(p =>
p.Referencia == referencia);
if (pago == null)
return NotFound();
return View(pago);
}
En este fragmento, Include(p => p.IdCuentaOrigen) no es válido porque
IdCuentaOrigen es una propiedad escalar. Se debe eliminar y, si se necesita
mostrar información de las cuentas, incorporar propiedades de navegación a
PagoQR y usar Include(p => p.CuentaOrigen).
También se debe verificar que la referencia pertenece al cliente autenticado, para
impedir que un usuario consulte comprobantes de otras personas.
CONSULTAR EL HISTORIAL DE PAGOS QR
El sistema puede incluir una página donde el cliente consulte:
• Fecha del pago.
• Establecimiento.
• Importe.
• Cuenta utilizada.
• Referencia.
• Estado.
Ejemplo de consulta LINQ:
var pagos = await _context.PagosQR
.Where(p => p.IdCuentaOrigen == idCuenta)
.OrderByDescending(p => p.FechaPagoUtc)
.ToListAsync();
En producción, idCuenta debe validarse contra las cuentas del usuario
autenticado.
125

PARTE VIII. SEGURIDAD DEL PAGO QR
AMENAZAS QUE DEBEMOS PREVENIR
Tabla 28.  Amenazas que se deben prevenir.

| Amenaza  |     | Medida de protección  |     |
| -------- | --- | --------------------- | --- |
QR manipulado  Validar dominio, token y solicitud en servidor.
QR reutilizado  Marcar solicitud como pagada y aplicar restricciones
únicas.
| QR vencido      |     | Validar fecha de expiración.   |     |
| --------------- | --- | ------------------------------ | --- |
| Pago duplicado  |     | Idempotencia y transacciones.  |     |
Modificación del importe  Obtener importe desde SQL Server, nunca confiar en
el navegador.
Cuenta ajena  Validar propiedad mediante identidad autenticada.
Robo de sesión  HTTPS, cookies seguras, autenticación y protección
CSRF.
Falsificación  de  Consultar referencias reales desde el servidor.
comprobantes
Doble gasto concurrente  Transacciones, aislamiento y control de concurrencia.
| Acceso no autorizado  |     | ASP.NET Core Identity y autorización.  |     |
| --------------------- | --- | -------------------------------------- | --- |
Regla esencial: el código QR identifica una solicitud de pago; no demuestra que el pago
haya sido realizado.
El establecimiento debe verificar el estado de la transacción en EurekaBank, no confiar
únicamente en una imagen de comprobante presentada por el cliente.
PARTE IX. PRUEBAS DEL NUEVO MÓDULO
CASOS DE PRUEBA
Tabla 29.  Casos de prueba nuevo módulo del Mashup EurekaBank.

| N.º  Prueba                         |           |           | Resultado esperado    |
| ----------------------------------- | --------- | --------- | --------------------- |
| 1  Generar QR para comercio activo  |           |           | QR generado.          |
| 2  Generar                          | QR  para  | comercio  | Operación rechazada.  |
inactivo
3  Escanear QR válido  Se muestra establecimiento e importe.
| 4  Escanear QR inexistente       |     |     | Solicitud rechazada.             |
| -------------------------------- | --- | --- | -------------------------------- |
| 5  Escanear QR vencido           |     |     | Pago bloqueado.                  |
| 6  Pagar con saldo suficiente    |     |     | Débito y crédito registrados.    |
| 7  Pagar con saldo insuficiente  |     |     | Pago rechazado.                  |
| 8  Repetir pago                  |     |     | No se genera un segundo débito.  |
9  Alterar  importe  desde  el  Se  utiliza  el  importe  almacenado  en
| navegador                     |        |                | servidor.             |
| ----------------------------- | ------ | -------------- | --------------------- |
| 10  Seleccionar cuenta ajena  |        |                | Acceso denegado.      |
| 11  Intentar                  | pagar  | solicitud  ya  | Operación rechazada.  |
pagada
| 12  Simular error SQL            |     |     | Se revierte la transacción.  |
| -------------------------------- | --- | --- | ---------------------------- |
| 13  Consultar comprobante ajeno  |     |     | Acceso denegado.             |
14  Dos pagos simultáneos  No se produce saldo inconsistente.
|     |     |     |     |
| --- | --- | --- | --- |
126

PARTE X. INTEGRACIÓN COMPLETA DEL PROYECTO
MENÚ ACTUALIZADO DE EUREKABANK
Figura 26. Menú actualizado del Mashup EurekaBank.
ARQUITECTURA FINAL DEL MASHUP EUREKABANK
Figura 28. Arquitectura final del Mashup EurekaBank.
127

RESULTADO DEL PROYECTO AMPLIADO
Tabla 30.  Resultado del proyecto ampliado del Mashup EurekaBank.

| Módulo    | Tecnología     |     | Estado de diseño  |                    |
| --------- | -------------- | --- | ----------------- | ------------------ |
| Clientes  | MVC + EF Core  |     | Implementado      | en  la  propuesta  |
anterior
| Cuentas  | MVC + EF Core  |     | Implementado  | en  la  propuesta  |
| -------- | -------------- | --- | ------------- | ------------------ |
anterior
Movimientos  C# + transacciones  Implementado como simulación
| Agencias         | SQL Server + Leaflet  |                   | Implementado     |     |
| ---------------- | --------------------- | ----------------- | ---------------- | --- |
| Geolocalización  | Browser API           |                   | Implementado     |     |
| Rutas            | OSRM                  |                   | Integrado        |     |
| Divisas          | Frankfurter API       |                   | Integrado        |     |
| Generación QR    | QRCoder               |                   | Integrado        |     |
| Escaneo QR       | html5-qrcode          |                   | Integrado        |     |
| Pagos QR         | C#  +                 | EF  Core  +  SQL  | Flujo propuesto  |     |
Server
| Comprobantes  | MVC                    |     | Diseño propuesto        |     |
| ------------- | ---------------------- | --- | ----------------------- | --- |
| Seguridad     | ASP.NET Core Identity  |     | Pendiente de completar  |     |
| Despliegue    | AWS EC2 + RDS          |     | Propuesto               |     |

RECOMENDACIÓN PARA COMPLETAR EL PROYECTO
Puede llevar esta ampliación al siguiente nivel y construir la versión completa y
organizada para Visual Studio, incluyendo:
▪  Proyecto ASP.NET Core MVC con estructura real.
Todos los modelos y relaciones.
▪
▪  EurekaBankContext completo.
▪  Migraciones y SQL.
▪  CRUD de establecimientos.
▪  Generación de QR dinámicos.
▪  Escáner QR funcional.
▪  Pago transaccional con idempotencia y concurrencia.
▪  ASP.NET Core Identity.
▪  Comprobantes.
▪  Historial de pagos.
▪  Pruebas unitarias e integración.
▪  Configuración de AWS RDS y despliegue.

La siguiente etapa más útil sería entregarte el proyecto completo EurekaBank QR
Payment, archivo por archivo, con código C# corregido y listo para montar en Visual
Studio, empezando por la base de datos, modelos, servicios y controladores.

|     |     |     |     |     |
| --- | --- | --- | --- | --- |
128

| PARTE  | PRÁCTICA  | TRES  BÚSQUEDA  | DE  LA  | MEJOR  |
| ------ | --------- | --------------- | ------- | ------ |
RUTA HACIA UNA AGENCIA EUREKABANK
Suponiendo que el banco tiene varias agencias y se tiene la información de cada
agencia en MYSQL en la nube implementar un mashup que le permita ubicarse en un
mapa y me nuestre diferentes rutas y escoja la mejor ruta para ir como cliente desde
una ubicación actual hacia una agencia del banco EurekaBank

Se puede implementar una aplicación web en C# con ASP.NET Core MVC, Entity
Framework Core y MySQL en AWS, que permita al cliente:
1.  Obtener su ubicación actual mediante GPS del navegador.
2.  Consultar las agencias EurekaBank registradas en MySQL en la nube.
3.  Visualizar las agencias en un mapa interactivo.
4.  Seleccionar una agencia o buscar la más conveniente.
5.
Calcular diferentes rutas desde su ubicación actual.
6.  Comparar alternativas según distancia y duración estimada.
7.  Recomendar automáticamente la mejor ruta.
8.
Mostrar el recorrido sobre el mapa y permitir navegar hasta la agencia.
La solución integra servicios externos de mapas y rutas con los datos propios del banco:
esto constituye un Mashup Web.
ARQUITECTURA DEL MASHUP WEB

Figura 29. Arquitectura del Mashup EurekaBank.
TECNOLOGÍAS:
Tabla 31.  Componentes tecnológicos del Mashup EurekaBank.
| Componente        | Tecnología                     |     |     |     |
| ----------------- | ------------------------------ | --- | --- | --- |
| Frontend          | HTML5, CSS, JavaScript         |     |     |     |
| Mapa interactivo  | Leaflet                        |     |     |     |
| Cartografía       | OpenStreetMap                  |     |     |     |
| Rutas             | OSRM Routing API               |     |     |     |
| Backend           | C# ASP.NET Core MVC            |     |     |     |
| ORM               | Entity Framework Core          |     |     |     |
| Base de datos     | MySQL en AWS RDS               |     |     |     |
| Geolocalización   | API Geolocation del navegador  |     |     |     |
129

OSRM permite solicitar rutas alternativas, distancias y tiempos estimados, además de
devolver geometrías para dibujarlas en el mapa. No garantiza que siempre existan
alternativas.
BASE DE DATOS SQL EN AWS
Cada agencia debe tener sus coordenadas geográficas. Esto es esencial para calcular
rutas reales por calles, no solamente distancias en línea recta.
Tabla Agencias
CREATE TABLE Agencias (
IdAgencia INT AUTO_INCREMENT PRIMARY KEY,
Codigo VARCHAR(20) NOT NULL UNIQUE,
Nombre VARCHAR(100) NOT NULL,
Direccion VARCHAR(200) NOT NULL,
Ciudad VARCHAR(100) NOT NULL,
Telefono VARCHAR(20),
Latitud DECIMAL(10,7) NOT NULL,
Longitud DECIMAL(10,7) NOT NULL,
Activa BOOLEAN NOT NULL DEFAULT TRUE
);
Datos ficticios de ejemplo
INSERT INTO Agencias
(Codigo, Nombre, Direccion, Ciudad, Telefono, Latitud,
Longitud)
VALUES
('AG001', 'EurekaBank Centro', 'Av. Principal 100', 'Quito',
'022000001', -0.2201000, -78.5123000),
('AG002', 'EurekaBank Norte', 'Av. Norte 200', 'Quito',
'022000002', -0.1802000, -78.4801000),
('AG003', 'EurekaBank Valle', 'Av. Valle 300', 'Sangolquí',
'022000003', -0.3304000, -78.4478000);
Las coordenadas son ilustrativas. En el proyecto real se deben ingresar las
coordenadas verificadas de cada agencia.
MODELO ENTITY FRAMEWORK CORE
Models/Agencia.cs
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
namespace EurekaBank.Models;
[Table("Agencias")]
public class Agencia
{
[Key]
public int IdAgencia { get; set; }
[Required]
[StringLength(20)]
public string Codigo { get; set; } = "";
130

[Required]
[StringLength(100)]
public string Nombre { get; set; } = "";
[Required]
[StringLength(200)]
public string Direccion { get; set; } = "";
[Required]
[StringLength(100)]
public string Ciudad { get; set; } = "";
public string? Telefono { get; set; }
[Column(TypeName = "decimal(10,7)")]
public decimal Latitud { get; set; }
[Column(TypeName = "decimal(10,7)")]
public decimal Longitud { get; set; }
public bool Activa { get; set; } = true;
}
Data/EurekaBankContext.cs
using EurekaBank.Models;
using Microsoft.EntityFrameworkCore;
namespace EurekaBank.Data;
public class EurekaBankContext : DbContext
{
public EurekaBankContext(
DbContextOptions<EurekaBankContext> options)
: base(options)
{
}
public DbSet<Agencia> Agencias => Set<Agencia>();
}
Configuración en Program.cs
using EurekaBank.Data;
using Microsoft.EntityFrameworkCore;
var builder = WebApplication.CreateBuilder(args);
builder.Services.AddControllersWithViews();
builder.Services.AddDbContext<EurekaBankContext>(options =>
options.UseMySql(
builder.Configuration.GetConnectionString("EurekaBank"),
ServerVersion.AutoDetect(
builder.Configuration.GetConnectionString("EurekaBank")
)
)
);
var app = builder.Build();
app.UseHttpsRedirection();
131

app.UseStaticFiles();
app.UseRouting();
app.UseAuthorization();
app.MapControllerRoute(
name: "default",
pattern: "{controller=Home}/{action=Index}/{id?}"
);
app.Run();
Instalar el proveedor SQL para EF Core, por ejemplo, Pomelo:
dotnet add package Pomelo.EntityFrameworkCore.MySql
Connection string
appsettings.json:
{
"ConnectionStrings": {
"EurekaBank":
"Server=ENDPOINT_RDS;Port=3306;Database=eurekabank_db;User=USUA
RIO;Password=CLAVE;SslMode=Required;"
}
}
No se recomienda guardar credenciales reales en appsettings.json ni subirlas a Git. Use
Secret Manager, variables de entorno o configuración segura del servidor.
CREAR EL CONTROLADOR DE AGENCIAS
El navegador necesita consultar las agencias activas sin exponer la conexión a SQL.
Controllers/AgenciasController.cs
using EurekaBank.Data;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
namespace EurekaBank.Controllers;
[Route("api/agencias")]
[ApiController]
public class AgenciasController : ControllerBase
{
private readonly EurekaBankContext _context;
public AgenciasController(EurekaBankContext context)
{
_context = context;
}
[HttpGet]
public async Task<IActionResult> ObtenerAgencias()
{
var agencias = await _context.Agencias
.AsNoTracking()
.Where(a => a.Activa)
.Select(a => new
{
a.IdAgencia,
a.Codigo,
a.Nombre,
132

a.Direccion,
a.Ciudad,
a.Telefono,
a.Latitud,
a.Longitud
})
.ToListAsync();
return Ok(agencias);
}
}
El endpoint entregará JSON como:
[
{
"idAgencia": 1,
"codigo": "AG001",
"nombre": "EurekaBank Centro",
"direccion": "Av. Principal 100",
"ciudad": "Quito",
"telefono": "022000001",
"latitud": -0.2201,
"longitud": -78.5123
}
]
CREAR LA INTERFAZ DEL MAPA
Se instalará Leaflet desde CDN para simplificar el ejercicio académico.
Views/Home/Agencias.cshtml
@{
ViewData["Title"] = "Encuentra tu agencia";
}
<h2>Encuentra tu agencia EurekaBank</h2>
<div class="mb-3">
<button id="btnUbicacion" class="btn btn-primary">
Detectar mi ubicación
</button>
<button id="btnBuscar" class="btn btn-success">
Buscar agencias y rutas
</button>
</div>
<div id="mapa" style="height: 550px; width: 100%;"></div>
<h3 class="mt-4">Agencias y rutas recomendadas</h3>
<div id="resultados"></div>
<link rel="stylesheet"
href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"
/>
<script
src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script src="~/js/agencias.js"></script>
133

HomeController.cs
using Microsoft.AspNetCore.Mvc;
namespace EurekaBank.Controllers;
public class HomeController : Controller
{
public IActionResult Agencias()
{
return View();
}
}
GEOLOCALIZACIÓN DEL CLIENTE
El navegador solicitará permiso para conocer la ubicación del usuario.
Importante: la geolocalización del navegador requiere HTTPS, excepto en entornos
locales permitidos como localhost. El usuario debe autorizar expresamente el acceso.
wwwroot/js/agencias.js
const mapa = L.map('mapa').setView([-0.1807, -78.4678], 12);
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png
', {
attribution: '&copy; OpenStreetMap contributors'
}).addTo(mapa);
let ubicacionCliente = null;
let marcadorCliente = null;
let marcadoresAgencias = [];
let capasRutas = [];
document.getElementById("btnUbicacion")
.addEventListener("click", obtenerUbicacion);
document.getElementById("btnBuscar")
.addEventListener("click", buscarAgencias);
function obtenerUbicacion() {
if (!navigator.geolocation) {
alert("El navegador no soporta geolocalización.");
return;
}
navigator.geolocation.getCurrentPosition(
posicion => {
ubicacionCliente = {
lat: posicion.coords.latitude,
lon: posicion.coords.longitude
};
if (marcadorCliente) {
mapa.removeLayer(marcadorCliente);
}
134

marcadorCliente = L.marker([
ubicacionCliente.lat,
ubicacionCliente.lon
])
.addTo(mapa)
.bindPopup("Usted se encuentra aquí")
.openPopup();
mapa.setView([
ubicacionCliente.lat,
ubicacionCliente.lon
], 15);
},
error => {
alert("No fue posible obtener su ubicación. "
+ "Revise los permisos del navegador.");
},
{
enableHighAccuracy: true,
timeout: 15000,
maximumAge: 30000
}
);
}
CONSULTAR AGENCIAS Y MOSTRARLAS EN EL MAPA
El sistema obtiene las agencias de MySQL mediante el endpoint MVC.
async function buscarAgencias() {
if (!ubicacionCliente) {
alert("Primero debe detectar su ubicación.");
return;
}
const respuesta = await fetch('/api/agencias');
if (!respuesta.ok) {
alert("No se pudieron consultar las agencias.");
return;
}
const agencias = await respuesta.json();
limpiarMarcadoresAgencias();
agencias.forEach(agencia => {
const marcador = L.marker([
agencia.latitud,
agencia.longitud
])
.addTo(mapa)
.bindPopup(`
<b>${agencia.nombre}</b><br>
${agencia.direccion}<br>
${agencia.ciudad}<br>
<button
onclick="calcularRutas(${agencia.idAgencia},
${agencia.latitud},${agencia.longitud},
'${agencia.nombre.replace(/'/g, "\\'")}')">
Ver rutas
</button>
`);
135

marcadoresAgencias.push(marcador);
});
await buscarAgenciaMasConveniente(agencias);
}
function limpiarMarcadoresAgencias() {
marcadoresAgencias.forEach(m => mapa.removeLayer(m));
marcadoresAgencias = [];
}
DETERMINAR LA AGENCIA MÁS CONVENIENTE
No basta con calcular la distancia en línea recta. Por ejemplo, una agencia puede estar
cerca geográficamente, pero al otro lado de una autopista o río, obligando a realizar
un recorrido más largo.
Por eso utilizará OSRM Table API, que permite comparar los tiempos de viaje desde un
punto de origen hacia varias agencias.
COMPARAR LAS AGENCIAS POR TIEMPO ESTIMADO
Archivo:
Ver Código 19. Comparar las agencias por tiempo estimado.
Este ejemplo utiliza el servidor público de demostración de OSRM. Para una aplicación
con usuarios reales debe revisarse su política de uso, límites y disponibilidad; no es un
servicio con garantía de disponibilidad bancaria.
MOSTRAR LA COMPARACIÓN DE AGENCIAS
Archivo:
Ver Código 20. function mostrarComparacion(comparacion).
CALCULAR Y DIBUJAR RUTAS ALTERNATIVAS HACIA UNA
AGENCIA
Para una agencia seleccionada, consultamos el servicio Route de OSRM solicitando
rutas alternativas.
La respuesta contiene geometría GeoJSON, distancia y duración de cada recorrido.
Archivo:
Ver Código 21. function async function calcularRutas(idAgencia,
latDestino,lonDestino, nombreAgencia)
DIBUJAR CADA RUTA Y DISTINGUIR LA RECOMENDADA
Archivo:
Ver Código 22. function mostrarRutas(rutas, indiceMejor, nombreAgencia) {
const contenedor = document.getElementById("resultados");
136

Código 19. Comparar las agencias por tiempo estimado.
async function buscarAgenciaMasConveniente(agencias) {
if (!agencias.length) {
document.getElementById("resultados").innerHTML =
"No existen agencias activas.";
return;
}
const origen =
`${ubicacionCliente.lon},${ubicacionCliente.lat}`;
const destinos = agencias.map(a =>
`${a.longitud},${a.latitud}`
);
const coordenadas = [origen, ...destinos].join(";");
const url =
`https://router.project-osrm.org/table/v1/driving/` +
`${coordenadas}?sources=0&destinations=` +
agencias.map((_, i) => i + 1).join(";") +
`&annotations=duration,distance`;
const respuesta = await fetch(url);
const datos = await respuesta.json();
if (datos.code !== "Ok" ||
!datos.durations ||
!datos.durations[0]) {
alert("No se pudo calcular la comparación de agencias.");
return;
}
137

const duraciones = datos.durations[0];
const distancias = datos.distances[0];
const comparacion = agencias.map((agencia, i) => ({
agencia,
duracion: duraciones[i],
distancia: distancias[i]
}))
.filter(x => x.duracion !== null)
.sort((a, b) => a.duracion - b.duracion);
mostrarComparacion(comparacion);
if (comparacion.length > 0) {
const mejor = comparacion[0];
await calcularRutas(
mejor.agencia.idAgencia,
mejor.agencia.latitud,
mejor.agencia.longitud,
mejor.agencia.nombre
);
}
}
138

Código 20 function mostrarComparacion(comparacion).
function mostrarComparacion(comparacion) {
const contenedor = document.getElementById("resultados");
contenedor.innerHTML = "";
comparacion.forEach((item, index) => {
const minutos = Math.round(item.duracion / 60);
const km = (item.distancia / 1000).toFixed(2);
const div = document.createElement("div");
div.className = "card mb-2 p-3";
div.innerHTML = `
<h5>${index === 0 ? " Agencia recomendada" : "Agencia alternativa"}</h5>
<b>${item.agencia.nombre}</b>
<p>${item.agencia.direccion}</p>
<p>Distancia estimada: ${km} km</p>
<p>Tiempo estimado: ${minutos} minutos</p>
<button class="btn btn-outline-primary">
Seleccionar agencia
</button>
`;
div.querySelector("button").onclick = () => {
calcularRutas(
item.agencia.idAgencia,
item.agencia.latitud,
item.agencia.longitud,
item.agencia.nombre
);
};
contenedor.appendChild(div);
});
}
139

Código 21 function async function calcularRutas(idAgencia, latDestino,lonDestino, nombreAgencia)
async function calcularRutas(idAgencia, latDestino,
lonDestino, nombreAgencia) {
if (!ubicacionCliente) {
alert("Primero obtenga su ubicación.");
return;
}
capasRutas.forEach(capa => mapa.removeLayer(capa));
capasRutas = [];
const coordenadas =
`${ubicacionCliente.lon},${ubicacionCliente.lat};` +
`${lonDestino},${latDestino}`;
const url =
`https://router.project-osrm.org/route/v1/driving/` +
`${coordenadas}?alternatives=3&steps=true&` +
`geometries=geojson&overview=full`;
const respuesta = await fetch(url);
const datos = await respuesta.json();
if (datos.code !== "Ok" || !datos.routes.length) {
alert("No se encontraron rutas disponibles.");
return;
}
const rutas = datos.routes;
140

// Seleccionar la ruta con menor tiempo estimado.
const indiceMejor = rutas.reduce((mejor, ruta, i, array) =>
ruta.duration < array[mejor].duration ? i : mejor, 0);
mostrarRutas(rutas, indiceMejor, nombreAgencia);
}
141

Código 22 function mostrarRutas(rutas, indiceMejor, nombreAgencia) {const contenedor =document.getElementById("resultados");
function mostrarRutas(rutas, indiceMejor, nombreAgencia) {
const contenedor = document.getElementById("resultados");
contenedor.innerHTML = `
<h4>Destino: ${nombreAgencia}</h4>
<p>Seleccione una de las rutas propuestas.</p>
`;
rutas.forEach((ruta, index) => {
const esMejor = index === indiceMejor;
const capa = L.geoJSON(ruta.geometry, {
style: {
color: esMejor ? "#14833b" : "#2878c7",
weight: esMejor ? 7 : 4,
opacity: esMejor ? 0.95 : 0.65,
dashArray: esMejor ? null : "8 8"
}
}).addTo(mapa);
capasRutas.push(capa);
const km = (ruta.distance / 1000).toFixed(2);
const minutos = Math.round(ruta.duration / 60);
const div = document.createElement("div");
div.className = "card mb-2 p-3";
div.innerHTML = `
<h5>${esMejor ? " Ruta recomendada" : "Ruta alternativa " + (index + 1)}</h5>
<p>Distancia: ${km} km</p>
142

<p>Tiempo estimado: ${minutos} minutos</p>
<button class="btn ${esMejor ? "btn-success" : "btn-outline-primary"}">
Mostrar esta ruta
</button>
`;
div.querySelector("button").onclick = () => {
mapa.fitBounds(capa.getBounds());
};
contenedor.appendChild(div);
});
const mejorCapa = capasRutas[indiceMejor];
mapa.fitBounds(mejorCapa.getBounds());
}
143

RESULTADO VISUAL ESPERADO
El cliente visualizará:
▪ Su ubicación actual con un marcador.
▪ Las agencias EurekaBank cercanas.
▪ Las agencias disponibles en el mapa.
▪ Una ruta recomendada resaltada en verde.
▪ Rutas alternativas dibujadas en azul.
▪ Distancia en kilómetros.
▪ Tiempo aproximado en minutos.
▪ Botones para cambiar la ruta seleccionada.
Criterio de recomendación inicial: menor tiempo estimado de conducción.
También se podría ofrecer una selección manual de criterios:
▪ Menor tiempo.
▪ Menor distancia.
▪ Agencia más cercana.
▪ Preferencia por una ciudad o sector.
Debe aclararse que la estimación depende de los datos de carreteras y del perfil de
conducción; el servidor público OSRM no necesariamente incorpora tráfico en tiempo
real.
¿CÓMO SE INTEGRA EL MASHUP?
FLUJO COMPLETO DE EJECUCIÓN
1. El cliente ingresa al módulo Encuentra tu agencia.
2. El navegador solicita permiso para conocer su ubicación GPS.
3. ASP.NET Core consulta las agencias activas almacenadas en MySQL AWS.
4. Leaflet muestra al cliente y las agencias en el mapa.
5. El sistema consulta OSRM para comparar los tiempos de llegada a las
agencias.
6. Recomienda la agencia con menor tiempo estimado de conducción.
7. El cliente puede seleccionar otra agencia.
8. OSRM devuelve distintas rutas alternativas al destino seleccionado.
9. Leaflet dibuja las rutas y destaca la más rápida.
10. El cliente selecciona su alternativa preferida y puede seguirla.
144

MEJORAS RECOMENDADAS PARA EL PROYECTO
ACADÉMICO
Mejora Descripción
Filtro por ciudad Buscar agencias de Quito, Sangolquí u otra localidad
Radio de búsqueda Mostrar agencias dentro de 5, 10 o 20 km
Modo de transporte Auto, bicicleta o caminata, si el motor de rutas
soporta el perfil
Ruta detallada Mostrar instrucciones de giro y calles
Google Maps / Permitir abrir navegación externa
OpenStreetMap
Horarios Recomendar agencias que estén abiertas
Accesibilidad Filtrar agencias con rampas o estacionamiento
Administración MVC CRUD para registrar agencias y coordenadas
Seguridad Limitar la consulta de datos y proteger las
credenciales de AWS
CONSIDERACIONES DE SEGURIDAD Y CALIDAD
▪ No permitir que el navegador se conecte directamente a MySQL.
▪ La base de datos AWS RDS debe aceptar conexiones únicamente desde los
servidores autorizados.
▪ La ubicación GPS es información personal: solicitar permiso y usarla solo para
el propósito declarado.
▪ No almacenar coordenadas del cliente sin consentimiento y necesidad.
▪ No confiar en la ubicación reportada por el navegador como prueba de
identidad.
▪ Para producción, evaluar un proveedor de rutas con SLA, límites y políticas de
privacidad adecuados.
▪ La atribución de OpenStreetMap debe mantenerse visible conforme a sus
condiciones.
DOCUMENTACIÓN TÉCNICA
• OSRM: documentación general
• OSRM: API de rutas y alternativas
• ASP.NET Core MVC: enrutamiento
• Leaflet: documentación oficial
• OpenStreetMap: atribución y licencia
Siguiente paso: puedo desarrollar el proyecto completo, archivo por archivo, con
estructura de carpetas ASP.NET Core MVC, integración SQL AWS, controlador,
servicios de rutas, vistas Razor y JavaScript listo para ejecutar en Visual Studio.
145

CONCLUSIONES
▪ Ahora has creado un mashup básico que combina datos de una base de
datos MySQL y los expone a través de un servicio web SOAP en una
aplicación cliente, este es un tutorial básico, pero puedes expandirlo
agregando más fuentes de datos o integrando APIs externas para
enriquecer tu mashup.
RECOMENDACIONES ACADÉMICAS
Recomendación académica: se sugiere desarrollar este taller en tres entregas para los
estudiantes:
• Primera entrega: diseño de la base de datos, arquitectura MVC, clases Java y
persistencia con Hibernate.
• Segunda entrega: desarrollo de las funcionalidades bancarias, controladores y
vistas web.
• Tercera entrega: integración del servicio REST externo, pruebas del Mashup y
despliegue en Payara.
▪ Convertir el módulo de pagos QR en una práctica independiente dentro del
proyecto EurekaBank. De esta forma, los estudiantes podrán demostrar que
comprenden no solamente cómo generar y leer códigos QR, sino cómo
integrar un mecanismo de identificación comercial con MVC, POO, ORM,
servicios web y transacciones bancarias ACID.
▪ De esta manera, los estudiantes no solamente aprenderán a programar una
aplicación Java, sino que comprenderán cómo se integran MVC, POO, ORM,
bases de datos en la nube y servicios REST para construir una aplicación web
Mashup.
▪ El resultado será un proyecto integrador bastante completo, que reúne
desarrollo web empresarial, Mashup Web, persistencia en la nube e
integración de pagos electrónicos simulados.
BIBLIOGRAFÍA Y DOCUMENTACIÓN TÉCNICA
[1] D. Web, «Desarrollo Web,» 2020 Julio 28. [En línea]. Available:
https://desarrolloweb.com/articulos/que-es-mvc.html. [Último acceso: Febrero
2023].
[2] «Integración con servicios web, Java y bases de datos,» IBM, 03 04 2021. [En
línea]. Available: https://www.ibm.com/docs/es/bpm/8.5.7?topic=deprecated-
integrating-web-services-java-databases. [Último acceso: 23 01 2023].
[3] «Tratamiento de los datos entre las capas,» Junta de Andalucía, [En línea].
Available: https://tinyurl.com/2u8abays. [Último acceso: 23 01 2023].
[4] «CAPÍTULO 18 INTERFACES,» arkaitzgarro, [En línea]. Available:
https://www.arkaitzgarro.com/java/capitulo-18.html. [Último acceso: 23 01
2023].
146

[5] «JavaServer Faces(JSF),» Junta de desarrollo de Andalucía, 13 11 2016. [En línea].
Available:
https://www.juntadeandalucia.es/servicios/madeja/contenido/recurso/101.
[Último acceso: 06 01 2023].
[6] Microsoft, «Microsoft,» [En línea]. Available: https://support.microsoft.com/es-
es/office/access-sql-conceptos-b%C3%A1sicos-vocabulario-y-sintaxis-
444d0303-cde1-424e-9a74-e8dc3e460671. [Último acceso: Enero 2023].
[7] Vivek, «Baeldung,» 23 Febrero 2022. [En línea]. Available: baeldung.com/jpa-
entities. [Último acceso: Enero 2023].
[8] «Qué es MySQL: Características y ventajas,» openwebinars, [En línea]. Available:
https://openwebinars.net/blog/que-es-mysql/. [Último acceso: 23 01 2023].
[9] J. Segovia, «todoPostgreSQL,» 7 Noviembre 2017. [En línea]. Available:
https://www.todopostgresql.com/diferencias-entre-ddl-dml-y-dcl/. [Último
acceso: 7 Enero 2023].
[10] J. A. Senso, «La definición de roles en la gestión de un sitio web,» Universidad de
Granada, 17 11 2014. [En línea]. Available: https://tinyurl.com/yc2zbnse. [Último
acceso: 23 01 2023].
[11] «MySQL Connectors,» MySQL, [En línea]. Available:
https://www.mysql.com/products/connector/. [Último acceso: 03 01 2023].
[12] «Roles de base de datos,» IBM, 17 03 2021. [En línea]. Available:
https://tinyurl.com/5bky97tb. [Último acceso: 23 01 2023].
[13] H. Mejía y A. Montero, «Php Progra33,» [En línea]. Available:
https://phpprogra33.webcindario.com/Fundamentos%20P.O.O.html. [Último
acceso: 8 Febrero 2023].
[14] «Desarrollo Web,» 8 Abril 2014. [En línea]. Available:
https://desarrolloweb.com/articulos/herencia-en-programacion-orientada-
objetos.html. [Último acceso: 8 Febrero 2023].
[15] IBM, «IBM,» 14 Abril 2021. [En línea]. Available:
https://www.ibm.com/docs/es/i/7.3?topic=information-smtp.
[16] Felipe, «HostingPlus,» 8 Marzo 2021. [En línea]. Available:
https://www.hostingplus.pe/blog/protocolo-pop-que-es-y-como-funciona/.
[17] J. Jimenez, «Redes Zone,» 2022 Diciembre 28. [En línea]. [Último acceso: 2023].
[18] «Cómo crear una Base de Datos con phpMyAdmin en MySQL,» disenowebakus,
[En línea]. Available: https://tinyurl.com/mvys95pb. [Último acceso: 23 01 2023].
147

[19] O. Blancarte, «OscarBlancarte,» [En línea]. Available:
https://www.oscarblancarteblog.com/tutoriales/java-persistence-api-jpa/.
[Último acceso: Enero 2023].
[20] TuProgramacion, «TuProgramacion,» [En línea]. Available:
http://www.tuprogramacion.com/glosario/que-es-un-orm/. [Último acceso:
Enero 2022].
Para profundizar en las tecnologías utilizadas se recomienda consultar la
documentación oficial:
1. Microsoft Learn – Documentación ASP.NET Core.
2. Microsoft Learn – ASP.NET Core MVC con Entity Framework Core.
3. AWS – Creación de instancias Amazon RDS.
4. AWS – Amazon RDS para Microsoft SQL Server.
5. Leaflet – Documentación oficial.
6. OSRM – Open Source Routing Machine.
7. Frankfurter API – Documentación.
8. Amazon RDS: Documentación AWS.
9. Frankfurter: Documentación de la API REST.
148