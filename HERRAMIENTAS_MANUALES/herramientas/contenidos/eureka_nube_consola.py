# -*- coding: utf-8 -*-
"""Capítulo de la Persona 2 en los manuales de EurekaBank v2: Cliente consola (SOAP y REST).

cliente_consola(d, estilo) con estilo 'SOAP' o 'REST'. Las clases clave se leen completas del
proyecto real; si todavía no existe (consola REST), se deja un marcador [Pendiente: ...].
"""
from pathlib import Path

from eureka_nube_servidor import TG, JAVA, archivo

CONSOLA = {'SOAP': 'Eureka_ClienteConsola_Nube_GR3', 'REST': 'Eureka_ClienteConsola_Nube_REST_GR3'}
SERVICIO = {'SOAP': 'ClienteWSEureka', 'REST': 'ClienteRESTEureka'}


def cliente_consola(d, estilo):
    soap = estilo == 'SOAP'
    raiz = TG[estilo] / '04. CLICON' / CONSOLA[estilo]
    j = raiz / JAVA
    d.h2('Cliente Consola')
    d.p('La consola ofrece las mismas funciones que el escritorio, en modo texto. Solo consume el servidor '
        '(nunca se conecta a la base de datos) y respeta el MVC: modelo, servicio, controlador y vista.')
    d.paso_('Crear el proyecto')
    d.p(('Se copia la consola de TG.1.1 y se renombra a ' + CONSOLA[estilo] + '. Usa Metro (jaxws-rt) para '
         'llamar a los servicios SOAP con un contrato escrito igual que el WSDL.') if soap else
        ('Se copia la consola v2 de TG.2.1 y se renombra a ' + CONSOLA[estilo] + '. El modelo, los '
         'controladores y las vistas son los mismos; solo cambia la capa de servicio, que usa java.net.http '
         '(HTTP/1.1) y Gson para llamar a los recursos REST.'))
    archivo(d, 'pom.xml (consola)', raiz / 'pom.xml')
    d.paso_('Configurar la URL del servidor')
    archivo(d, 'servidor.properties', raiz / 'src/main/resources/servidor.properties')
    d.paso_('Escribir la capa de servicio')
    d.p('La clase ' + SERVICIO[estilo] + ' es la única que conoce ' + estilo + ': envía el token, convierte las '
        'respuestas en modelos y los errores en ErrorServicioModelo con su código (AUTH-005, QR-002...).')
    contrato = 'ContratoWSEureka' if soap else 'ContratoRESTEureka'
    archivo(d, contrato + '.java', j / 'servicio' / (contrato + '.java'))
    archivo(d, SERVICIO[estilo] + '.java', j / 'servicio' / (SERVICIO[estilo] + '.java'))
    d.paso_('Armar el menú por rol')
    d.p('El login tiene un selector **1. Cajero / 2. Cliente**. Según el rol que devuelve el servidor se muestra '
        'el menú de ventanilla o el de banca en línea.')
    archivo(d, 'MenuVista.java', j / 'vista/MenuVista.java')
    d.paso_('Pantallas nuevas')
    d.p('Las agencias se muestran como tabla y la ruta (calculada por el servidor con OSRM) con sus '
        'alternativas, la más rápida, la más corta y los pasos. El pago con QR se hace pegando el token; '
        'la clave de idempotencia se genera al confirmar y se reutiliza si hay que reintentar. El cajero '
        'puede guardar la imagen del QR como archivo PNG.')
    archivo(d, 'AgenciaVista.java', j / 'vista/AgenciaVista.java')
    archivo(d, 'PagoQRVista.java', j / 'vista/PagoQRVista.java')
    d.paso_('Ejecutar la consola')
    d.p('Con el servidor desplegado se ejecuta el proyecto (Run Project o mvn exec:java). Secuencia de uso:')
    d.vineta('Elegir 2 (Cliente), entrar con alan / MONSTER9 y abrir 1. Mis cuentas y saldos.')
    d.vineta('7. Pagar con QR: pegar 11111111-1111-4111-8111-111111111111, elegir la cuenta 00100002 y el importe, y confirmar.')
    d.vineta('Cerrar sesión, entrar como cajero (MONSTER / MONSTER9) y abrir 7. Agencias y ruta y 9. Cobros.')
    d.figura_('Menú del cliente en la consola', 'menú BANCA EN LINEA con las 11 opciones')
    d.figura_('Pago con QR en la consola', 'recuadro PAGO REALIZADO con la referencia PQR-...')
    d.figura_('Ruta a una agencia en la consola', 'tabla de alternativas e indicaciones paso a paso')
    d.paso_('Probar la consola')
    d.p('La clase pruebas.PruebaConsola' + estilo + ' recorre los flujos de los dos roles contra el servidor '
        'desplegado y termina en PRUEBA APROBADA.')
