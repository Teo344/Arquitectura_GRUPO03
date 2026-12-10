using EurekaNube.Nucleo.Datos;
using EurekaNube.Pruebas;

// Pruebas del servidor REST .NET y del núcleo (sin framework, como en TG.1.x): código de error y código HTTP. Cada una termina en
// PRUEBA APROBADA o PRUEBA REPROBADA (n fallas) y devuelve 0 o 1.
//   dotnet run --project EurekaNube.Pruebas -- <Prueba>        (o "todas")
// Las que usan el servidor lo necesitan corriendo en http://localhost:8197 (otra URL: --url <url>).
// Escriben datos (no hay DELETE): en AWS RDS se ejecutan una sola vez, para las evidencias.

ConfiguracionNucleo.Cargar(AppContext.BaseDirectory);
ConfiguracionNucleo.UrlBaseQr = "http://localhost:8199"; // Qr:UrlBase del servidor REST en desarrollo
var pruebas = new Dictionary<string, Action<ClienteRestPrueba>>(StringComparer.OrdinalIgnoreCase)
{
    ["PruebaConexion"] = PruebasBase.Conexion,
    ["PruebaConsistencia"] = PruebasBase.Consistencia,
    ["PruebaHash"] = PruebasBase.Hash,
    ["PruebaValidacion"] = PruebasBase.Validacion,
    ["PruebaInicioSesion"] = PruebasTg1.InicioSesion,
    ["PruebaValidacionToken"] = PruebasTg1.ValidacionToken,
    ["PruebaConsultas"] = PruebasTg1.Consultas,
    ["PruebaTransacciones"] = PruebasTg1.TransaccionesRest,
    ["PruebaConcurrencia"] = PruebasTg1.Concurrencia,
    ["PruebaLoginRoles"] = PruebasV2.LoginRoles,
    ["PruebaPermisos"] = PruebasV2.Permisos,
    ["PruebaClientes"] = PruebasV2.Clientes,
    ["PruebaComercios"] = PruebasV2.Comercios,
    ["PruebaConversionREST"] = PruebasMashup.Conversion,
    ["PruebaAgencias"] = PruebasMashup.Agencias,
    ["PruebaCobroQR"] = PruebasQR.CobroQR,
    ["PruebaConcurrenciaPagoQR"] = PruebasQR.ConcurrenciaPagoQR,
    ["PruebaRutasYJson"] = PruebasRest.RutasYJson,
    ["PruebaCruzadaSoapRest"] = PruebasRest.CruzadaSoapRest   // necesita también el servidor SOAP (8196)
};

List<string> argumentos = args.ToList();
int indiceUrl = argumentos.FindIndex(a => a == "--url");
if (indiceUrl >= 0 && indiceUrl + 1 < argumentos.Count)
{
    ClienteRestPrueba.Url = argumentos[indiceUrl + 1].TrimEnd('/') + "/";
    argumentos.RemoveRange(indiceUrl, 2);
}
string nombre = argumentos.FirstOrDefault() ?? "";
List<string> seleccion = nombre.Equals("todas", StringComparison.OrdinalIgnoreCase) ? pruebas.Keys.ToList() : [nombre];
if (seleccion.Any(n => !pruebas.ContainsKey(n)))
{
    Console.WriteLine("Uso: dotnet run -- <Prueba>|todas [--url http://localhost:8197]");
    Console.WriteLine("Pruebas: " + string.Join(", ", pruebas.Keys));
    return 2;
}

int reprobadas = 0;
foreach (string prueba in seleccion)
{
    Console.WriteLine("=== " + prueba + " ===");
    var p = new ClienteRestPrueba();
    try
    {
        pruebas[prueba](p);
    }
    catch (Exception e)
    {
        p.Comprobar("excepción inesperada: " + e.GetType().Name + ": " + e.Message, false);
    }
    Console.WriteLine(p.Fallidas == 0 ? "PRUEBA APROBADA" : $"PRUEBA REPROBADA ({p.Fallidas} fallas)");
    reprobadas += p.Fallidas == 0 ? 0 : 1;
}
return reprobadas == 0 ? 0 : 1;
