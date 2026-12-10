using System.Xml.Linq;
using static EurekaNube.Pruebas.ClienteRestPrueba;

namespace EurekaNube.Pruebas;

/// <summary>Casos propios de REST y la convivencia con el servidor SOAP de TG.2.2 sobre la misma base.</summary>
public static class PruebasRest
{
    /// <summary>JSON mal formado, números mal escritos, rutas literales frente a parámetros y errores HTTP.</summary>
    public static void RutasYJson(ClienteRestPrueba p)
    {
        string? cajero = Token("EMPLEADO", "MONSTER");
        string? cliente = Token("CLIENTE", "juanperez");

        Console.WriteLine("-- JSON --");
        decimal antes = Saldo("00200001");
        p.Esperar("JSON mal formado", "DATA-001", PostTexto(cajero, "transacciones/depositos", "{malo"));
        p.Esperar("importe como texto (\"5\")", "DATA-001", PostTexto(cajero, "transacciones/depositos", "{\"cuenta\":\"00200001\",\"importe\":\"5\"}"));
        p.Esperar("sin cuerpo", "DATA-001", Post(cajero, "transacciones/depositos"));
        p.Esperar("sin importe", "MOV-001", Post(cajero, "transacciones/depositos", new { cuenta = "00200001" }));
        p.Esperar("login con JSON mal formado", "DATA-001", PostTexto(null, "autenticacion/login", "{"));
        p.Comprobar("ninguno movió el saldo", Saldo("00200001") == antes);
        Respuesta cuenta = Get(cliente, "cuentas/00400001");
        p.Comprobar("camelCase, importes como número con 2 decimales y sin campos nulos", cuenta.Contiene("\"fechaCreacion\":")
            && System.Text.RegularExpressions.Regex.IsMatch(cuenta.Texto, "\"saldo\":[0-9]+\\.[0-9]{2},") && !cuenta.Contiene("null"));
        Respuesta error = Get(cliente, "cuentas/99999999");
        p.Comprobar("el error trae {estado: ERROR, codigo, mensaje}", error.Valor("estado") == "ERROR" && error.Valor("mensaje") != null);

        Console.WriteLine("-- Números de la ruta y la query --");
        p.Esperar("importe=1,5 (coma) no se lee como 15", "DATA-001", Get(cliente, "conversion?importe=1,5&origen=USD&destino=USD"));
        p.Esperar("importe=abc", "DATA-001", Get(cliente, "conversion?importe=abc&origen=USD&destino=USD"));
        p.Esperar("sin importe", "MOV-001", Get(cliente, "conversion?origen=USD&destino=USD"));
        p.Esperar("lat=abc", "DATA-001", Get(cliente, "agencias/AGE001/ruta?lat=abc&lon=-78.4844"));
        p.Esperar("sin origen", "DATA-001", Get(cliente, "agencias/AGE001/ruta"));
        p.Esperar("comercio=uno", "DATA-001", Get(Token("EMPLEADO", "ADMIN"), "cobros?comercio=uno"));

        Console.WriteLine("-- Rutas --");
        p.Comprobar("cuentas/mias no se confunde con cuentas/{cuenta}", Get(cliente, "cuentas/mias").Hijos("cuentas") == 4);
        p.Comprobar("agencias/mas-conveniente no se confunde con agencias/{codigo}/ruta",
            Get(cliente, "agencias/mas-conveniente?lat=-0.1807&lon=-78.4844").Valor("recomendacion", "metodo") != null);
        p.Esperar("ruta inexistente", "HTTP-404", Get(cliente, "noexiste"));
        p.Esperar("método no permitido", "HTTP-405", Enviar(HttpMethod.Delete, cliente, "pagos", null));
        using var http = new HttpClient();
        string swagger = http.GetStringAsync(Url + "swagger/v1/swagger.json").GetAwaiter().GetResult();
        p.Comprobar("Swagger publica la API", swagger.Contains("/api/pagos") && swagger.Contains("\"bearer\""));
    }

    /// <summary>
    /// TG.2.2 y TG.2.4 comparten la base: un cobro generado en un servidor se lee (por la URL de su
    /// QR) y se paga en el otro, una sola vez. Los tokens de sesión no se comparten.
    /// </summary>
    public static void CruzadaSoapRest(ClienteRestPrueba p)
    {
        string? alanRest = Token("CLIENTE", "alan");
        string? losandesRest = Token("CLIENTE", "losandes");
        string? alanSoap = Soap("AutenticacionWS", "iniciarSesion", null, ("tipo", "CLIENTE"), ("usuario", "alan"), ("clave", Clave)).token;
        string? losandesSoap = Soap("AutenticacionWS", "iniciarSesion", null, ("tipo", "CLIENTE"), ("usuario", "losandes"), ("clave", Clave)).token;
        p.Comprobar("los dos servidores están arriba y aceptan el login", alanRest != null && losandesRest != null
            && alanSoap != null && losandesSoap != null);
        p.Esperar("el token de SOAP no sirve en REST", "AUTH-003", Get(alanSoap, "cuentas/mias"));

        Console.WriteLine("-- Cobro generado en SOAP, pagado en REST --");
        decimal antes = Saldo("00200004");
        var cobro = Soap("PagoQRWS", "generarCobro", losandesSoap, ("idEstablecimiento", "1"), ("importe", "6.10"), ("concepto", "Cruzado"), ("minutosVigencia", "10"));
        p.Comprobar("SOAP genera el cobro con la URL de su web (8198)", cobro.codigo == "OK-000" && cobro.contenido?.StartsWith("http://localhost:8198/") == true);
        Respuesta leido = Post(alanRest, "cobros/consultar", new { contenido = cobro.contenido });
        p.Esperar("REST lee el QR de la otra web", "OK-000", leido);
        p.Comprobar("por 6.10 y PENDIENTE (los dos usan la misma hora)", leido.Valor("cobro", "importe") == "6.10" && leido.Valor("cobro", "estado") == "PENDIENTE");
        p.Esperar("REST lo paga", "OK-000", Post(alanRest, "pagos", new { tokenQR = cobro.tokenQR, cuentaOrigen = "00100002", claveIdempotencia = Guid.NewGuid() }));
        p.Comprobar("pagarlo otra vez por SOAP: QR-004", Soap("PagoQRWS", "pagarCobro", alanSoap, ("tokenQR", cobro.tokenQR ?? ""),
            ("cuentaOrigen", "00100002"), ("claveIdempotencia", Guid.NewGuid().ToString())).codigo == "QR-004");

        Console.WriteLine("-- Cobro generado en REST, pagado en SOAP --");
        Respuesta otro = Post(losandesRest, "comercios/1/cobros", new { importe = 3.90m, concepto = "Cruzado" });
        string tokenQR = otro.Valor("cobro", "tokenQR") ?? "";
        p.Comprobar("REST genera el cobro con la URL de su web (8199)", otro.Valor("cobro", "contenido")?.StartsWith("http://localhost:8199/") == true);
        p.Comprobar("SOAP lee el QR de la otra web", Soap("PagoQRWS", "consultarCobro", alanSoap, ("contenido", otro.Valor("cobro", "contenido") ?? "")).codigo == "OK-000");
        p.Comprobar("SOAP lo paga", Soap("PagoQRWS", "pagarCobro", alanSoap, ("tokenQR", tokenQR), ("cuentaOrigen", "00100002"),
            ("claveIdempotencia", Guid.NewGuid().ToString())).codigo == "OK-000");
        p.Esperar("pagarlo otra vez por REST", "QR-004", Post(alanRest, "pagos", new { tokenQR, cuentaOrigen = "00100002", claveIdempotencia = Guid.NewGuid() }));

        Console.WriteLine("-- Los dos servidores a la vez sobre el mismo cobro --");
        string disputado = Post(losandesRest, "comercios/1/cobros", new { importe = 1.00m }).Valor("cobro", "tokenQR") ?? "";
        List<string?> codigos = Simultaneas(6, i => i % 2 == 0
            ? Post(alanRest, "pagos", new { tokenQR = disputado, cuentaOrigen = "00100002", claveIdempotencia = Guid.NewGuid() }).Codigo
            : Soap("PagoQRWS", "pagarCobro", alanSoap, ("tokenQR", disputado), ("cuentaOrigen", "00100002"), ("claveIdempotencia", Guid.NewGuid().ToString())).codigo);
        p.Comprobar($"6 pagos a la vez, 3 por cada servidor: solo uno entra ({string.Join(",", codigos)})",
            codigos.Count(c => c == "OK-000") == 1 && codigos.Count(c => c == "QR-004") == 5);
        p.Comprobar("el comercio recibe exactamente 6.10 + 3.90 + 1.00", Saldo("00200004") == antes + 11.00m);
        p.Comprobar("Cuadre: saldo y contador OK en todas las cuentas", CuentasDescuadradas() == 0);
    }

    /// <summary>Llamada mínima al servidor SOAP de TG.2.2 (http://localhost:8196).</summary>
    private static (string? codigo, string? token, string? tokenQR, string? contenido) Soap(string servicio, string operacion,
        string? token, params (string nombre, string valor)[] parametros)
    {
        XNamespace ns = "http://wservicios.controladores.monster.edu.ec/";
        XNamespace s = "http://schemas.xmlsoap.org/soap/envelope/";
        var sobre = new XElement(s + "Envelope",
            new XElement(s + "Header", token == null ? null : new XElement(ns + "token", token)),
            new XElement(s + "Body", new XElement(ns + operacion, parametros.Select(x => new XElement(ns + x.nombre, x.valor)))));
        using var http = new HttpClient();
        using var peticion = new HttpRequestMessage(HttpMethod.Post, $"http://localhost:8196/{servicio}.svc")
        {
            Content = new StringContent(sobre.ToString(SaveOptions.DisableFormatting), System.Text.Encoding.UTF8, "text/xml")
        };
        peticion.Headers.Add("SOAPAction", $"\"{ns}{servicio}/{operacion}\"");
        using HttpResponseMessage respuesta = http.Send(peticion);
        XDocument xml = XDocument.Parse(respuesta.Content.ReadAsStringAsync().GetAwaiter().GetResult());
        string? valor(string n) => xml.Descendants().FirstOrDefault(e => e.Name.LocalName == n)?.Value;
        return (valor("codigo"), valor("token"), valor("tokenQR"), valor("contenido"));
    }
}
