using ec.edu.monster.servicio;
using Microsoft.AspNetCore.Authentication.Cookies;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Razor;

// EurekaBank v2 - Cliente web RESTful .NET con la BD en la nube (TG.2.4, Grupo 03). Dueña: Persona 3.
// ASP.NET Core MVC: controladores en ec/edu/monster/controlador, vistas Razor en ec/edu/monster/vista,
// modelos en ec/edu/monster/modelo y el acceso REST en ec/edu/monster/servicio. Kestrel en el puerto 8199.

WebApplicationBuilder builder = WebApplication.CreateBuilder(args);

// URL del servidor REST en appsettings.json (Servidor:Url): de localhost a la EC2 sin recompilar
builder.Services.AddSingleton(new OpcionesCliente
{
    UrlServidor = builder.Configuration["Servidor:Url"] ?? "http://localhost:8197",
    NombreEquipo = "Cliente web (" + Environment.MachineName + ")",
    NombreCliente = "Cliente web"
});
// Los controladores solo conocen IServicioEureka (mismo patrón del escritorio); la implementación es REST
builder.Services.AddSingleton<IServicioEureka, ServicioEurekaRest>();

// Autenticación por cookie (Parte VIII del taller): la cookie guarda el token del servidor y el rol;
// los controladores llevan [Authorize(Roles = ...)]. El permiso real lo vuelve a validar el servidor.
builder.Services.AddAuthentication(CookieAuthenticationDefaults.AuthenticationScheme)
    .AddCookie(opciones =>
    {
        // Nombre propio: las cookies no distinguen el puerto y la web SOAP (8198) usa "EurekaNube.Sesion"
        opciones.Cookie.Name = "EurekaNube.Rest.Sesion";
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
// Igual con el antiforgery y el TempData, para poder tener abiertas las dos webs a la vez en localhost
builder.Services.AddAntiforgery(opciones => opciones.Cookie.Name = "EurekaNube.Rest.Antiforgery");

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
    })
    .AddCookieTempDataProvider(opciones => opciones.Cookie.Name = "EurekaNube.Rest.TempData");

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
