using CoreWCF;
using CoreWCF.Configuration;
using CoreWCF.Description;
using EurekaNube.Nucleo.Datos;
using WS_EUREKA_NUBE_DOTNET_SOAP.Controladores;

// EurekaBank v2 - Servidor SOAP .NET con la BD en la nube (TG.2.2, Grupo 03). Dueña: Persona 2.
// ASP.NET Core + CoreWCF (.NET 10). Publica 7 servicios SOAP 1.1 (BasicHttpBinding) con su WSDL en
// <servicio>.svc?wsdl, sobre el núcleo común EurekaNube.Nucleo (EF Core contra SQL Server en AWS RDS).

WebApplicationBuilder builder = WebApplication.CreateBuilder(args);

// conexion.json (no se sube), appsettings.json y variables de entorno (en la EC2: ConnectionStrings__Eureka)
ConfiguracionNucleo.Cargar(builder.Environment.ContentRootPath);

builder.Services.AddServiceModelServices();
builder.Services.AddServiceModelMetadata();
// El WSDL usa el host con el que se pidió (localhost, IP de la PC, 10.0.2.2 del emulador o la EC2)
builder.Services.AddSingleton<IServiceBehavior, UseRequestHeadersForMetadataAddressBehavior>();

WebApplication app = builder.Build();

app.UseServiceModel(servicios =>
{
    var binding = new BasicHttpBinding
    {
        MaxReceivedMessageSize = 4 * 1024 * 1024,
        ReaderQuotas = { MaxStringContentLength = 4 * 1024 * 1024 }
    };
    servicios.AddService<AutenticacionWS>().AddServiceEndpoint<AutenticacionWS, IAutenticacionWS>(binding, "/AutenticacionWS.svc");
    servicios.AddService<CuentaWS>().AddServiceEndpoint<CuentaWS, ICuentaWS>(binding, "/CuentaWS.svc");
    servicios.AddService<TransaccionWS>().AddServiceEndpoint<TransaccionWS, ITransaccionWS>(binding, "/TransaccionWS.svc");
    servicios.AddService<ConversionWS>().AddServiceEndpoint<ConversionWS, IConversionWS>(binding, "/ConversionWS.svc");
    servicios.AddService<AgenciaWS>().AddServiceEndpoint<AgenciaWS, IAgenciaWS>(binding, "/AgenciaWS.svc");
    servicios.AddService<ClienteWS>().AddServiceEndpoint<ClienteWS, IClienteWS>(binding, "/ClienteWS.svc");
    servicios.AddService<PagoQRWS>().AddServiceEndpoint<PagoQRWS, IPagoQRWS>(binding, "/PagoQRWS.svc");

    ServiceMetadataBehavior metadatos = app.Services.GetRequiredService<ServiceMetadataBehavior>();
    metadatos.HttpGetEnabled = true;
});

string[] nombres = ["AutenticacionWS", "CuentaWS", "TransaccionWS", "ConversionWS", "AgenciaWS", "ClienteWS", "PagoQRWS"];
app.MapGet("/", (HttpRequest peticion) => Results.Content(
    "<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"utf-8\"><title>EurekaBank v2 - Servicios SOAP .NET</title>"
    + "<style>body{font-family:Segoe UI,Arial,sans-serif;margin:2rem;color:#0b2545;background:#fff}h1{color:#13315c}"
    + "a{color:#134074}</style></head><body><h1>EurekaBank v2 - Servicios SOAP .NET con BD en la nube (Grupo 03)</h1>"
    + "<p>CoreWCF, SOAP 1.1. El token de sesión va en la cabecera SOAP <code>&lt;token&gt;</code>; los errores son "
    + "SOAP Fault con <code>ErrorServicio {codigo, mensaje}</code>.</p><ul>"
    + string.Concat(nombres.Select(n => $"<li><a href=\"{peticion.PathBase}/{n}.svc?wsdl\">{n}.svc?wsdl</a></li>"))
    + "</ul></body></html>", "text/html; charset=utf-8"));

app.Run();
