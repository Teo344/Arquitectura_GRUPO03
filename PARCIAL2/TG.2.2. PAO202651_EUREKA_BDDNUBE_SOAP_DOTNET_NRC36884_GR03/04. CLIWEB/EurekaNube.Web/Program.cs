using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Razor;

// EurekaBank v2 - Cliente web SOAP .NET con la BD en la nube (TG.2.2, Grupo 03). Dueña: Persona 3.
// ASP.NET Core MVC: controladores en ec/edu/monster/controlador, vistas Razor en ec/edu/monster/vista,
// modelos en ec/edu/monster/modelo y el acceso SOAP en ec/edu/monster/servicio. Kestrel en el puerto 8198.

WebApplicationBuilder builder = WebApplication.CreateBuilder(args);

// URL del servidor SOAP en appsettings.json (Servidor:Url): de localhost a la EC2 sin recompilar
builder.Services.AddSingleton(new OpcionesCliente
{
    UrlServidor = builder.Configuration["Servidor:Url"] ?? "http://localhost:8196",
    NombreEquipo = "Cliente web (" + Environment.MachineName + ")",
    NombreCliente = "Cliente web"
});
// OSRM y Frankfurter se consultan en el servidor: una ruta puede tardar varios segundos
builder.Services.AddSingleton(new HttpClient { Timeout = TimeSpan.FromSeconds(30) });
builder.Services.AddSingleton<ClienteSoap>();
builder.Services.AddSingleton<AutenticacionSoapService>();
builder.Services.AddSingleton<CuentaSoapService>();
builder.Services.AddSingleton<TransaccionSoapService>();
builder.Services.AddSingleton<ConversionSoapService>();
builder.Services.AddSingleton<AgenciaSoapService>();
builder.Services.AddSingleton<ClienteSoapService>();
builder.Services.AddSingleton<PagoQRSoapService>();

// Autenticación por cookie (Parte VIII del taller): la cookie guarda el token del servidor y el rol;
// los controladores llevan [Authorize(Roles = ...)]. El permiso real lo vuelve a validar el servidor.
builder.Services.AddAuthentication(CookieAuthenticationDefaults.AuthenticationScheme)
    .AddCookie(opciones =>
    {
        opciones.Cookie.Name = "EurekaNube.Sesion";
        opciones.Cookie.HttpOnly = true;
        opciones.Cookie.SameSite = SameSiteMode.Lax;
        opciones.Cookie.SecurePolicy = CookieSecurePolicy.SameAsRequest;
        opciones.LoginPath = "/Login";
        opciones.LogoutPath = "/Login/Salir";
        opciones.AccessDeniedPath = "/Menu/Denegado";
        opciones.ReturnUrlParameter = "volver";
        // El token del servidor dura 30 minutos y se renueva con cada operación
        opciones.ExpireTimeSpan = TimeSpan.FromMinutes(30);
        opciones.SlidingExpiration = true;
    });
builder.Services.AddAuthorization();

builder.Services.AddControllersWithViews(opciones =>
    {
        // [ValidateAntiForgeryToken] en todos los POST
        opciones.Filters.Add(new AutoValidateAntiforgeryTokenAttribute());
    })
    .AddRazorOptions(opciones =>
    {
        // Las vistas viven en el paquete ec.edu.monster.vista, como las JSP del cliente web Java
        opciones.ViewLocationFormats.Clear();
        opciones.ViewLocationFormats.Add("/ec/edu/monster/vista/{0}" + RazorViewEngine.ViewExtension);
        opciones.ViewLocationFormats.Add("/ec/edu/monster/vista/componentes/{0}" + RazorViewEngine.ViewExtension);
        opciones.ViewLocationFormats.Add("/ec/edu/monster/vista/compartido/{0}" + RazorViewEngine.ViewExtension);
    });

WebApplication app = builder.Build();

if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Menu/Error");
    app.UseHsts();
}

app.UseStaticFiles();
app.UseRouting();
app.UseAuthentication();
app.UseAuthorization();
app.MapControllers();

app.Run();
