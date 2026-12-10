namespace WS_EUREKA_NUBE_DOTNET_REST.Controladores;

/// <summary>Página de la raíz: la tabla de rutas del contrato (sección 4.2 del README del grupo).</summary>
public static class PaginaInicio
{
    private static readonly string[][] Rutas =
    [
        ["01", "POST /autenticacion/login", "{tipo, usuario, clave, equipo}", "Público"],
        ["02", "POST /autenticacion/cerrar-sesion", "", "Todos"],
        ["03", "GET /cuentas/{cuenta}", "", "Todos"],
        ["04", "GET /cuentas/{cuenta}/movimientos", "", "Todos"],
        ["05", "POST /transacciones/depositos", "{cuenta, importe}", "Cajero"],
        ["06", "POST /transacciones/retiros", "{cuenta, importe}", "Cajero"],
        ["07", "POST /transacciones/transferencias", "{cuentaOrigen, cuentaDestino, importe}", "Cajero, Cliente"],
        ["08", "GET /cuentas/mias", "", "Cliente"],
        ["09", "GET /conversion", "?importe=&origen=&destino=", "Todos"],
        ["10", "GET /conversion/saldos", "?destino=", "Cliente"],
        ["11", "GET /agencias", "", "Todos"],
        ["12", "GET /agencias/{codigo}/ruta", "?lat=&lon=", "Todos"],
        ["13", "GET /agencias/mas-conveniente", "?lat=&lon=", "Todos"],
        ["14", "POST /clientes", "{cedula, nombres, apellidoPaterno, apellidoMaterno, ciudad, direccion, telefono, correo, usuario, clave}", "Administrador"],
        ["15", "GET /clientes", "?filtro=", "Administrador"],
        ["15", "GET /clientes/{codigo}", "", "Administrador"],
        ["16", "GET /comercios", "", "Administrador, Cliente (los suyos)"],
        ["16", "POST /comercios", "{nombre, ruc, direccion, telefono, correo, codigoClienteDueno, cuentaReceptora}", "Administrador"],
        ["16", "PUT /comercios/{id}/estado", "{estado}", "Administrador"],
        ["17", "POST /comercios/{id}/cobros", "{importe, concepto, minutosVigencia}", "Dueño, Administrador"],
        ["17", "GET /cobros/{tokenQR}/imagen", "imagenQR en base64", "Dueño, Administrador"],
        ["18", "POST /cobros/consultar", "{contenido}", "Cliente"],
        ["19", "POST /pagos", "{tokenQR, cuentaOrigen, claveIdempotencia}", "Cliente"],
        ["20", "PUT /cobros/{tokenQR}/cancelar", "", "Dueño, Administrador"],
        ["21", "GET /pagos/{referencia}", "", "Pagador, Dueño, Administrador"],
        ["22", "GET /pagos", "", "Cliente"],
        ["23", "GET /cobros", "?comercio=", "Dueño, Administrador"]
    ];

    public static string Html(string raiz) =>
        "<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
        + "<title>EurekaBank v2 - API REST .NET</title><style>body{font-family:Segoe UI,Arial,sans-serif;margin:2rem;color:#0b2545;background:#fff}"
        + "h1{color:#13315c}a{color:#134074}table{border-collapse:collapse}th,td{border:1px solid #8da9c4;padding:.35rem .6rem;text-align:left}"
        + "th{background:#13315c;color:#fff}</style></head><body><h1>EurekaBank v2 - API REST .NET con BD en la nube (Grupo 03)</h1>"
        + $"<p>Base: <code>{raiz}/api</code>. Documentación interactiva: <a href=\"{raiz}/swagger\">Swagger</a>. Todo, salvo el login, exige "
        + "<code>Authorization: Bearer &lt;token&gt;</code>. Errores: JSON <code>{estado, codigo, mensaje}</code> con 401 (AUTH), 403 (AUTH-005), "
        + "404 (CTA-001, AGE-001, QR-001), 409 (QR-004, CLI-002), 503 (EXT), 500 (SYS-001) o 400.</p>"
        + "<table><tr><th>RF</th><th>Ruta</th><th>Cuerpo o parámetros</th><th>Rol</th></tr>"
        + string.Concat(Rutas.Select(r => $"<tr><td>{r[0]}</td><td><code>{r[1]}</code></td><td>{r[2].Replace("&", "&amp;")}</td><td>{r[3]}</td></tr>"))
        + "</table></body></html>";
}
