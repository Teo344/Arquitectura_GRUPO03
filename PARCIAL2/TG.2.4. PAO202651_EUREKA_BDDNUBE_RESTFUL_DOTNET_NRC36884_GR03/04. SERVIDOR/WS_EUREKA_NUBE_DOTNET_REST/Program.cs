using System.Text.Encodings.Web;
using System.Text.Json.Serialization;
using System.Text.Unicode;
using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Modelo;
using Microsoft.OpenApi;
using WS_EUREKA_NUBE_DOTNET_REST.Controladores;

// EurekaBank v2 - Servidor RESTful .NET con la BD en la nube (TG.2.4, Grupo 03). Dueña: Persona 2.
// ASP.NET Core Web API (.NET 10) sobre el núcleo común EurekaNube.Nucleo, el mismo de TG.2.2 (SOAP).
// API en /api, documentación en /swagger y tabla de rutas en /.

WebApplicationBuilder builder = WebApplication.CreateBuilder(args);

// conexion.json (no se sube), appsettings.json y variables de entorno (en la EC2: ConnectionStrings__Eureka)
ConfiguracionNucleo.Cargar(builder.Environment.ContentRootPath);

builder.Services
    .AddControllers(opciones =>
    {
        opciones.Filters.Add<ManejadorErrores>();
        // Qué dato es obligatorio y con qué código responde lo decide el núcleo, no el enlazador
        opciones.SuppressImplicitRequiredAttributeForNonNullableReferenceTypes = true;
    })
    .AddJsonOptions(opciones =>
    {
        // camelCase (por defecto), sin campos nulos, números estrictos ("5" no es número) y tildes legibles
        opciones.JsonSerializerOptions.DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull;
        opciones.JsonSerializerOptions.NumberHandling = JsonNumberHandling.Strict;
        opciones.JsonSerializerOptions.Encoder = JavaScriptEncoder.Create(UnicodeRanges.All);
    })
    .ConfigureApiBehaviorOptions(opciones =>
    {
        // JSON mal formado o un valor del tipo equivocado: DATA-001
        opciones.InvalidModelStateResponseFactory = _ => ManejadorErrores.Respuesta(CodigoError.Data001);
        // Sin ProblemDetails: los 404/405/415 los arma ManejadorErrores.EscribirEstadoHttp
        opciones.SuppressMapClientErrors = true;
    });

string[] origenes = builder.Configuration.GetSection("Cors:Origenes").Get<string[]>() ?? [];
builder.Services.AddCors(opciones => opciones.AddDefaultPolicy(politica => politica
    .WithOrigins(origenes)
    .WithMethods("GET", "POST", "PUT")
    .WithHeaders("Content-Type", "Authorization")
    .SetPreflightMaxAge(TimeSpan.FromHours(1))));

builder.Services.AddSwaggerGen(opciones =>
{
    opciones.SwaggerDoc("v1", new OpenApiInfo
    {
        Title = "EurekaBank v2 - API REST .NET con BD en la nube (Grupo 03)",
        Version = "v1",
        Description = "Inicie sesión en /api/autenticacion/login, copie el token y péguelo en Authorize. Errores: "
            + "{estado, codigo, mensaje} con 400, 401, 403, 404, 409, 500 o 503."
    });
    opciones.IncludeXmlComments(Path.Combine(AppContext.BaseDirectory, "WS_EUREKA_NUBE_DOTNET_REST.xml"));
    opciones.AddSecurityDefinition("Bearer", new OpenApiSecurityScheme
    {
        Type = SecuritySchemeType.Http,
        Scheme = "bearer",
        Description = "Token que devuelve /api/autenticacion/login"
    });
    opciones.AddSecurityRequirement(documento => new OpenApiSecurityRequirement
    {
        [new OpenApiSecuritySchemeReference("Bearer", documento)] = []
    });
});

WebApplication app = builder.Build();

app.UseStatusCodePages(contexto => ManejadorErrores.EscribirEstadoHttp(contexto.HttpContext));
app.UseCors();
app.UseSwagger();
app.UseSwaggerUI(opciones =>
{
    // Ruta relativa: funciona igual en Kestrel y bajo /WS_EUREKA_NUBE_DOTNET_REST en IIS
    opciones.SwaggerEndpoint("v1/swagger.json", "EurekaBank v2 REST");
    opciones.DocumentTitle = "EurekaBank v2 - API REST .NET";
});
app.MapControllers();
app.MapGet("/", (HttpRequest peticion) => Results.Content(PaginaInicio.Html(peticion.PathBase), "text/html; charset=utf-8"))
    .ExcludeFromDescription();

app.Run();
