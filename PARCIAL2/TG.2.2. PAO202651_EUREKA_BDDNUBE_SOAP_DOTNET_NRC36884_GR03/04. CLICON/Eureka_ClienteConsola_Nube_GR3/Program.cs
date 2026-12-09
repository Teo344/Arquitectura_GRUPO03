using ec.edu.monster.pruebas;
using ec.edu.monster.vista;

// EurekaBank v2 - Cliente de consola SOAP .NET (TG.2.2, BD en la nube, Grupo 03). Dueña: Persona 2.
// Solo consume el servidor WS_EUREKA_NUBE_DOTNET_SOAP; nunca se conecta a la base de datos.
//   dotnet run                       consola interactiva
//   dotnet run -- --url <url>        otro servidor (por ejemplo http://IP:8196)
//   dotnet run -- --prueba           PruebaConsolaSOAP: recorre los tres roles contra el servidor

List<string> argumentos = args.ToList();
string? url = null;
int indiceUrl = argumentos.IndexOf("--url");
if (indiceUrl >= 0 && indiceUrl + 1 < argumentos.Count)
{
    url = argumentos[indiceUrl + 1];
}
if (argumentos.Contains("--prueba"))
{
    return PruebaConsolaSOAP.Ejecutar(url);
}

var mensajes = new MensajesVista();
try
{
    new LoginVista(url).Iniciar();
}
catch (EndOfStreamException)
{
    // El fin de la entrada (por ejemplo, un guion redirigido) es una salida normal
}
catch (Exception ex)
{
    mensajes.MostrarErrorFatal(ex);
}
mensajes.EsperarSalida();
return 0;
