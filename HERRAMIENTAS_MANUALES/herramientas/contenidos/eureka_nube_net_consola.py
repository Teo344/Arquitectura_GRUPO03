# -*- coding: utf-8 -*-
"""Capítulo de la Persona 2 en los manuales de EurekaBank v2 .NET: Cliente consola (SOAP y REST).

cliente_consola(d, estilo) con estilo 'SOAP' o 'REST'. Las clases clave se leen completas del
proyecto real; si todavía no existe (consola REST), queda un marcador [Pendiente: ...].
"""
from eureka_nube_servidor import archivo
from eureka_nube_net_servidor import TG, PUERTO

CONSOLA = {'SOAP': 'Eureka_ClienteConsola_Nube_GR3', 'REST': 'Eureka_ClienteConsola_Nube_REST_GR3'}
SERVICIO = {'SOAP': 'ClienteWSEureka', 'REST': 'ClienteRESTEureka'}


def cliente_consola(d, estilo):
    soap = estilo == 'SOAP'
    raiz = TG[estilo] / '04. CLICON' / CONSOLA[estilo]
    j = raiz / 'ec/edu/monster'
    d.h2('Cliente Consola')
    d.p('La consola ofrece las mismas funciones que el escritorio, en modo texto. Solo consume el servidor (nunca se '
        'conecta a la base de datos) y respeta el MVC de TG.1.x: modelo, servicio, controlador y vista.')
    d.paso_('Crear el proyecto')
    d.p(('Se lleva la consola de TG.1.2 a .NET 10 con el nombre ' + CONSOLA[estilo] + '. Usa System.ServiceModel.Http '
         '(el cliente WCF de .NET) con un ChannelFactory por servicio.') if soap else
        ('Se copia la consola de TG.2.2 con el nombre ' + CONSOLA[estilo] + '. Los controladores y las vistas son los '
         'mismos; solo cambia la capa de servicio, que usa HttpClient y System.Text.Json para llamar a la API.')
        + ' El proyecto no genera .exe (UseAppHost=false) porque la ruta de la carpeta del grupo supera el límite de '
        'Windows; se ejecuta como "dotnet app.dll".')
    archivo(d, CONSOLA[estilo] + '.csproj', raiz / (CONSOLA[estilo] + '.csproj'))
    d.paso_('Configurar la URL del servidor')
    d.p('La URL va en appsettings.json (Servidor:Url): se cambia de localhost a la EC2 sin recompilar.')
    archivo(d, 'appsettings.json', raiz / 'appsettings.json')
    d.paso_('Escribir la capa de servicio')
    d.p('La clase ' + SERVICIO[estilo] + ' es la única que conoce ' + estilo + ': '
        + ('agrega el token en la cabecera SOAP <token> y convierte cada SOAP Fault en ErrorServicioModelo con su código '
           '(AUTH-005, QR-004...). El contrato se copia del servidor, igual que el WSDL.' if soap else
           'envía el token en Authorization: Bearer y convierte cada error JSON en ErrorServicioModelo con su código.'))
    if soap:
        archivo(d, 'ContratoWSEureka.cs', j / 'servicio/ContratoWSEureka.cs')
    archivo(d, SERVICIO[estilo] + '.cs', j / 'servicio' / (SERVICIO[estilo] + '.cs'))
    d.paso_('Armar el menú por rol')
    d.p('El login tiene un selector **1. Empleado / 2. Cliente**. Según el rol que devuelve el servidor se muestra el menú '
        'del administrador (clientes, comercios, cobros), del cajero (ventanilla) o del cliente (banca en línea y, si es '
        'dueño de un comercio, sus cobros).')
    archivo(d, 'LoginMenuVista.cs', j / 'vista/LoginMenuVista.cs')
    d.paso_('Pantallas nuevas')
    d.p('Las agencias se muestran como tabla; la ruta trae las alternativas, la más rápida, la más corta y los pasos, y la '
        'agencia más conveniente compara todas por tiempo. Para pagar, se pega la URL o el token del QR: el servidor '
        'muestra el comercio y el importe, y la clave de idempotencia se genera al confirmar y se reutiliza si hay que '
        'reintentar. El dueño del comercio genera el cobro y guarda su imagen como PNG.')
    archivo(d, 'ClientePagoQRVista.cs', j / 'vista/ClientePagoQRVista.cs')
    d.paso_('Ejecutar la consola')
    d.p('Con el servidor corriendo (puerto ' + PUERTO[estilo] + '):')
    d.codigo('Ejecutar', 'dotnet run --project "04. CLICON\\' + CONSOLA[estilo] + '"')
    d.vineta('Elegir 2 (Cliente), entrar con alan / MONSTER9 y abrir 1. Mis cuentas y saldos.')
    d.vineta('7. Pagar un cobro QR: pegar COBRO-PRUEBA-PENDIENTE, elegir la cuenta 00100002 y confirmar.')
    d.vineta('6. Agencias: 2. Agencia más conveniente desde el Parque La Carolina.')
    d.vineta('Cerrar sesión, entrar como empleado ADMIN / MONSTER9 y abrir 2. Listar clientes y 8. Cobros.')
    d.figura_('Menú del cliente en la consola', 'menú BANCA EN LINEA con sus opciones')
    d.figura_('Pago de un cobro QR en la consola', 'recuadro PAGO REALIZADO con la referencia del comprobante')
    d.figura_('Agencia más conveniente en la consola', 'recuadro de la recomendada y tabla ordenada por tiempo')
    d.paso_('Probar la consola')
    d.p('PruebaConsola' + estilo + ' (dotnet run -- --prueba) recorre los flujos de los tres roles contra el servidor y '
        'termina en PRUEBA APROBADA.')
