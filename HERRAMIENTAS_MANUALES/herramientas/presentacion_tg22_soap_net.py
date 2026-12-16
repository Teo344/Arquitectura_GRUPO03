# -*- coding: utf-8 -*-
"""Presentación de TG.2.2 (EurekaBank SOAP .NET con BDD en la nube) a partir de la de TG.2.4.

Uso: python presentacion_tg22_soap_net.py <presentacion TG.2.4.pptx> <MANUAL TG.1.2.docx> <salida.pptx>

Conserva las 44 diapositivas, el diseño y las capturas de TG.2.4; las que muestran los controladores REST,
Swagger y la estructura del móvil se cambian por las de SOAP del manual de TG.1.2. Los fragmentos de código
están copiados del proyecto TG.2.2 (recortados para la diapositiva).
"""
import copy
import io
import sys
import zipfile

from PIL import Image
from pptx import Presentation
from pptx.oxml.ns import qn

sys.stdout.reconfigure(encoding='utf-8')
if len(sys.argv) < 4:
    sys.exit(__doc__)
prs = Presentation(sys.argv[1])
MANUAL12 = zipfile.ZipFile(sys.argv[2])
S = list(prs.slides)


def texto_runs(n, viejo, nuevo):
    """Reemplaza dentro de un run (conserva el formato)."""
    hechos = 0
    for sh in S[n - 1].shapes:
        if sh.has_text_frame:
            for par in sh.text_frame.paragraphs:
                for r in par.runs:
                    if viejo in r.text:
                        r.text = r.text.replace(viejo, nuevo)
                        hechos += 1
    assert hechos, (n, viejo)


def parrafo(n, inicio, nuevo):
    """Cambia el texto completo del párrafo que empieza por `inicio` (formato del primer run)."""
    for sh in S[n - 1].shapes:
        if not sh.has_text_frame or sh.width == 2808300:   # barra lateral de navegación
            continue
        for par in sh.text_frame.paragraphs:
            if ''.join(r.text for r in par.runs).startswith(inicio):
                par.runs[0].text = nuevo
                for r in par.runs[1:]:
                    r.text = ''
                return
    raise AssertionError((n, inicio))


def codigo(n, texto):
    """Reemplaza el código de la tabla de una celda de la diapositiva (formato de su primer run)."""
    celda = next(sh for sh in S[n - 1].shapes if sh.has_table).table.cell(0, 0)
    txBody = celda.text_frame._txBody
    ps = txBody.findall(qn('a:p'))
    modelo = copy.deepcopy(ps[0])
    rpr = modelo.find(qn('a:r')).find(qn('a:rPr'))
    for p in ps:
        txBody.remove(p)
    for linea in texto.strip('\n').split('\n'):
        p = copy.deepcopy(modelo)
        for k in list(p):
            if k.tag != qn('a:pPr'):
                p.remove(k)
        r = p.makeelement(qn('a:r'), {})
        if rpr is not None:
            r.append(copy.deepcopy(rpr))
        t = r.makeelement(qn('a:t'), {})
        t.text = linea
        r.append(t)
        p.append(r)
        txBody.append(p)


def captura(n, nombre, archivo):
    """Cambia una captura por otra del manual de TG.1.2, centrada en el mismo recuadro y sin deformarla."""
    pic = next(sh for sh in S[n - 1].shapes if sh.name == nombre)
    datos = MANUAL12.read('word/media/' + archivo)
    w, h = Image.open(io.BytesIO(datos)).size
    e = min(pic.width / w, pic.height / h)
    cx, cy = round(w * e), round(h * e)
    nueva = S[n - 1].shapes.add_picture(io.BytesIO(datos), pic.left + (pic.width - cx) // 2, pic.top + (pic.height - cy) // 2, cx, cy)
    rid = pic._element.blipFill.blip.rEmbed
    pic._element.addprevious(nueva._element)
    pic._element.getparent().remove(pic._element)
    S[n - 1].part.drop_rel(rid)


# ---------------------------------------------------------------- portada, objetivo y base de datos
texto_runs(1, 'RESTFUL', 'SOAP')
texto_runs(1, '10/12/2026', '15/12/2026')
parrafo(3, 'Implementar EurekaBank v2', 'Implementar EurekaBank v2 con siete servicios SOAP en CoreWCF (.NET 10) y SQL Server en AWS RDS para que '
        'administradores, cajeros y clientes operen cuentas, conviertan monedas, ubiquen agencias y paguen con QR desde cuatro clientes.')
parrafo(4, 'La base eurekabank', 'La base eurekabank reúne 15 tablas en SQL Server Express 2022 sobre AWS RDS (grupo03-mssql). Solo el servidor accede a '
        'ella por el túnel SSM; los cuatro clientes operan mediante SOAP.')

# ---------------------------------------------------------------- servidor
parrafo(8, 'Kestrel publica', 'Kestrel publica los servicios SOAP en http://localhost:8196 según appsettings.json, junto a Sesion:Minutos (30) y '
        'Qr:UrlBase (la web 8198).')
parrafo(9, 'En Visual Studio se crea', 'En Visual Studio se crea WS_EUREKA_NUBE_DOTNET_SOAP: ASP.NET Core con CoreWCF y .NET 10, junto a la biblioteca '
        'EurekaNube.Nucleo.')
parrafo(10, 'Los 9 controladores', 'Los 7 servicios SOAP delegan en EurekaNube.Nucleo: Datos usa EF Core 10 (Database First), Integracion consume '
        'Frankfurter y OSRM, QRCoder genera el QR y Seguridad gestiona token y rol.')
parrafo(11, '1.2.4', '1.2.4 \tServicios SOAP')
parrafo(11, '9 controladores', '7 servicios y 27 operaciones: AutenticacionWS, CuentaWS y TransaccionWS.')
parrafo(11, 'Conversión, agencias', 'ConversionWS, AgenciaWS, ClienteWS y PagoQRWS, cada uno con su contrato WSDL.')
captura(11, 'Imagen 3', 'image13.png')
captura(11, 'Imagen 6', 'image12.png')
codigo(13, '''
// AutenticacionWS: servicio público, sin token
public RespuestaDto IniciarSesion(string tipo,
        string usuario, string clave,
        string equipo) =>
    Fachada.Ejecutar(() => Respuestas.DeSesion(
        servicio.IniciarSesion(tipo, usuario,
            clave, Fachada.Ip(), equipo)));
''')
parrafo(14, '[Protegido] aplica', '[Protegido] aplica el inspector a los servicios que exigen token. Las credenciales se validan en la RDS.')
parrafo(15, 'El filtro lee', 'El inspector lee el token de la cabecera SOAP y deja la Sesion en el mensaje. Un token inválido o expirado responde '
        'AUTH-003.')
codigo(15, '''
// ManejadorAutenticacion.AfterReceiveRequest
try
{
    request.Properties[PropiedadSesion] =
        GestorToken.Instancia.Validar(LeerToken(request.Headers));
}
catch (ExcepcionServicio e)
{
    throw Fachada.Fault(e.Error);
}
return null;
''')
parrafo(16, 'ManejadorErrores devuelve', 'Fachada convierte cada error en un SOAP Fault con su código y mensaje. Un fallo no controlado responde SYS-001.')
codigo(16, '''
try
{
    return operacion();
}
catch (ExcepcionServicio e)
{
    throw Fault(e.Error);
}
// ... FaultException se relanza; otro error: SYS-001 ...

public static FaultException<ErrorServicio> Fault(
        CodigoError error) =>
    new(new ErrorServicio(error), new FaultReason(error.Mensaje),
        new FaultCode("Server"), null);
''')
parrafo(19, '1.2.5', '1.2.5 \tWSDL')
parrafo(19, 'Swagger (OpenAPI)', 'CoreWCF genera el WSDL de cada servicio en <servicio>.svc?wsdl. La página de inicio del servidor, en el puerto 8196, '
        'enlaza los siete contratos.')
captura(19, 'Imagen 3', 'image16.png')

# ---------------------------------------------------------------- cliente consola
texto_runs(20, 'Eureka_ClienteConsola_Nube_REST_GR3', 'Eureka_ClienteConsola_Nube_GR3')
parrafo(21, 'ClienteRESTEureka', 'ClienteWSEureka cubre las 27 operaciones de los siete contratos. La URL se lee de Servidor:Url en appsettings.json.')
codigo(21, '''
public CobroDto ConsultarCobro(string contenido) =>
    Invocar(pagos, Token(), c => c.ConsultarCobro(contenido)).Cobro
        ?? throw Inesperada();

public PagoDto PagarCobro(string tokenQR, string cuentaOrigen,
        string claveIdempotencia) =>
    Invocar(pagos, Token(), c => c.PagarCobro(tokenQR, cuentaOrigen,
        claveIdempotencia)).Pago ?? throw Inesperada();

public List<PagoDto> HistorialPagos() =>
    Invocar(pagos, Token(), c => c.HistorialPagos()).Pagos ?? [];
''')
parrafo(22, 'Un solo HttpClient', 'ChannelFactory crea el canal de cada servicio y el token viaja en la cabecera SOAP. Un SOAP Fault se convierte en el '
        'error del servidor.')
codigo(22, '''
canal = fabrica.CreateChannel();
using (new OperationContextScope((IContextChannel)canal))
{
    if (token != null)
    {
        OperationContext.Current.OutgoingMessageHeaders.Add(
            MessageHeader.CreateHeader("token",
                Contrato.Namespace, token));
    }
    respuesta = llamada(canal);
}
// ... FaultException: ErrorServicioModelo(codigo, mensaje) ...
''')

# ---------------------------------------------------------------- cliente web
texto_runs(31, '8199', '8198')
for par in next(sh for sh in S[31].shapes if sh.has_table).table.cell(0, 0).text_frame.paragraphs:
    for r in par.runs:
        r.text = r.text.replace('EurekaNube.Rest.Sesion', 'EurekaNube.Sesion')
codigo(33, '''
// Revisar: modelo.ClaveIdempotencia =
//     PagoQRSoapService.NuevaClaveIdempotencia();
[HttpPost("Pagar")]
public async Task<IActionResult> Pagar(string? tokenQR, string? cuenta,
    string? claveIdempotencia)
{
    // ... validar la clave ...
    PagoModelo pago = await pagos.PagarCobroAsync(Token, tokenQR ?? "",
        Validacion.Cuenta(cuenta, "La cuenta de origen"),
        claveIdempotencia);
    Avisar("Pago realizado. Este es tu comprobante.", false);
    return Ir("PagosQR/Comprobante?referencia="
        + Uri.EscapeDataString(pago.Referencia ?? ""));
}
''')

# ---------------------------------------------------------------- cliente móvil
parrafo(37, 'Reutiliza las vistas', 'Tiene su propio MVC y arma los sobres SOAP con HttpClient; html5-qrcode lee el QR con la cámara.')
captura(37, 'Imagen 7', 'image32.png')
parrafo(38, 'LectorQRCamara', 'La aplicación pide el permiso de Android y concede la cámara a la vista web, donde html5-qrcode detecta el QR.')
codigo(38, '''
// ClienteChromeCamara.OnPermissionRequest
MainThread.BeginInvokeOnMainThread(async () =>
{
    PermissionStatus estado =
        await Permissions.RequestAsync<Permissions.Camera>();
    if (estado == PermissionStatus.Granted)
    {
        solicitud.Grant([PermissionRequest.ResourceVideoCapture]);
    }
    else
    {
        solicitud.Deny();
    }
});
''')
parrafo(39, 'Servidor:Url configura', 'urlServidor configura el backend. En el emulador se usa adb reverse tcp:8196 tcp:8196; un celular utiliza la IP del '
        'PC y los permisos de red del manual.')
codigo(39, '''
<!-- EurekaNube.Mobile.csproj -->
<TargetFramework>net10.0-android</TargetFramework>
<ApplicationTitle>EurekaBank Nube</ApplicationTitle>
<SupportedOSPlatformVersion>24.0</SupportedOSPlatformVersion>

// Resources/Raw/servidor.json
{
  "urlServidor": "http://localhost:8196/"
}
''')

# ---------------------------------------------------------------- conclusiones y recomendaciones
parrafo(43, 'EurekaBank v2 publica', 'EurekaBank v2 publica siete servicios SOAP en CoreWCF con 27 operaciones sobre SQL Server en AWS RDS. Los cuatro '
        'clientes comparten el backend, el token en la cabecera SOAP y el menú por rol.')
parrafo(43, 'El mashup', 'El mashup con Frankfurter y OSRM se resuelve en el servidor y el pago con QR es atómico e idempotente. Consola y escritorio '
        'usan ChannelFactory; web y móvil arman el sobre SOAP con HttpClient.')
parrafo(44, 'Abrir el túnel', 'Abrir el túnel SSM antes de iniciar el servidor, verificar la URL configurada en cada cliente y los WSDL, y apagar la RDS al '
        'terminar para no consumir créditos.')
parrafo(44, 'Cambiar la clave', 'Cambiar la clave de eureka, excluir conexion.json del repositorio y utilizar HTTPS en producción.')

prs.core_properties.title = 'EurekaBank SOAP .NET con BDD en la nube'
prs.save(sys.argv[3])
print('OK', sys.argv[3], '| diapositivas:', len(S))
