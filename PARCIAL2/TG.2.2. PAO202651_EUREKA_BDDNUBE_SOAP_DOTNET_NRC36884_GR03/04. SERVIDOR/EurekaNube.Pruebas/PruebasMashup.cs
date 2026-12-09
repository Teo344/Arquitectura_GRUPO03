using System.Globalization;
using EurekaNube.Nucleo.Integracion;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using EurekaNube.Nucleo.Servicios;
using static EurekaNube.Pruebas.ClienteSoapPrueba;

namespace EurekaNube.Pruebas;

/// <summary>
/// Mashup en el servidor: conversión con Frankfurter (RF-09, RF-10) y agencias con OSRM (RF-11 a
/// RF-13). Primero por SOAP con las APIs reales (necesita internet); después el núcleo directo con
/// los proveedores caídos, para comprobar EXT-001/EXT-002 y los respaldos.
/// </summary>
public static class PruebasMashup
{
    private static readonly Sesion Juan = new(Sesion.EmpleadoInternet, "juanperez", "JUAN PEREZ GOMEZ", null, null, 0, Rol.CLIENTE, "00023");

    public static void Conversion(ClienteSoapPrueba p)
    {
        string? cliente = Token("CLIENTE", "juanperez");
        string? cajero = Token("EMPLEADO", "MONSTER");
        Respuesta convertir(string? token, string importe, string origen, string destino) => Enviar("ConversionWS", "convertir", token,
            P("importe", importe) + P("monedaOrigen", origen) + P("monedaDestino", destino));

        Console.WriteLine("-- Por SOAP (API real) --");
        Respuesta usdEur = convertir(cajero, "100", "USD", "EUR");
        p.Esperar("cajero: 100 USD → EUR", "OK-000", usdEur);
        p.Comprobar("trae la tasa, su fecha y el importe convertido", usdEur.Valor("tasa") != null
            && usdEur.Valor("fechaTasa") != null && usdEur.Valor("importeConvertido") != null);
        p.Esperar("administrador: EUR → USD", "OK-000", convertir(Token("EMPLEADO", "ADMIN"), "50", "EUR", "USD"));
        p.Esperar("cliente: USD → PEN (soles)", "OK-000", convertir(cliente, "100", "usd", "pen"));
        p.Esperar("moneda no admitida XYZ", "CNV-001", convertir(cliente, "100", "USD", "XYZ"));
        p.Esperar("moneda mal escrita (DOLAR)", "CNV-001", convertir(cliente, "100", "DOLAR", "EUR"));
        p.Comprobar("monedas iguales: el mismo importe", convertir(cliente, "250", "USD", "USD").Valor("importeConvertido") == "250.00");
        p.Esperar("importe negativo", "MOV-001", convertir(cliente, "-1", "USD", "EUR"));
        Respuesta saldos = Enviar("ConversionWS", "convertirSaldos", cliente, P("monedaDestino", "EUR"));
        p.Esperar("saldos de juanperez en EUR", "OK-000", saldos);
        p.Comprobar("sus 3 cuentas activas convertidas y el total", saldos.Hijos("saldosConvertidos") == 3 && saldos.Valor("totalConvertido") != null);

        Console.WriteLine("-- Núcleo con el proveedor caído --");
        ServicioConversion.LimpiarCache();
        var caido = new ServicioConversion(new FrankfurterClient("http://127.0.0.1:9/"), () => DateTime.UtcNow);
        p.Comprobar("sin tasa anterior: EXT-001", PruebasBase.Lanza(CodigoError.Ext001, () => caido.Convertir(Juan, 10, "USD", "EUR")));
        SaldosConvertidos sinTasa = caido.ConvertirSaldos(Juan, "EUR");
        p.Comprobar("los saldos se muestran igual, sin convertir y con aviso", sinTasa.Saldos.Count == 3
            && sinTasa.Advertencia != null && sinTasa.Saldos.All(s => s.SaldoConvertido == null));
        ServicioConversion.LimpiarCache();
        var intermitente = new Intermitente();
        new ServicioConversion(intermitente, () => DateTime.UtcNow).Convertir(Juan, 10, "USD", "EUR");
        ConversionDto conAviso = new ServicioConversion(intermitente, () => DateTime.UtcNow.AddHours(1)).Convertir(Juan, 100, "USD", "EUR");
        p.Comprobar($"con una tasa anterior: la usa y avisa ({conAviso.Advertencia})",
            conAviso.Advertencia != null && conAviso.ImporteConvertido == 90.00m && conAviso.DesdeCache);
        ServicioConversion.LimpiarCache();
    }

    public static void Agencias(ClienteSoapPrueba p)
    {
        const string latitud = "-0.1807";   // Parque La Carolina, Quito
        const string longitud = "-78.4844";
        string? cliente = Token("CLIENTE", "juanperez");
        Respuesta agencias = Enviar("AgenciaWS", "listarAgencias", cliente);
        p.Esperar("agencias activas", "OK-000", agencias);
        p.Comprobar($"AGE001 a AGE006 ({agencias.Hijos("agencias")})", agencias.Hijos("agencias") == 6
            && agencias.Contiene("AGE001") && agencias.Contiene("AGE006"));
        p.Comprobar("la inactiva AGE007 no aparece", !agencias.Contiene("AGE007"));
        p.Comprobar("AGE008 (latitud 999) y AGE009 (0,0) se excluyen", !agencias.Contiene("AGE008") && !agencias.Contiene("AGE009"));

        Respuesta ruta = Enviar("AgenciaWS", "calcularRuta", cliente, P("codigoAgencia", "AGE001") + P("latitud", latitud) + P("longitud", longitud));
        p.Esperar("ruta a AGE001 calculada por el servidor", "OK-000", ruta);
        p.Comprobar($"alternativas con puntos y pasos en español ({ruta.Hijos("alternativas")})", ruta.Hijos("alternativas") >= 1
            && ruta.Contar("punto") > 1 && ruta.Contiene("Llegaste a la agencia"));
        p.Comprobar("índices de la más rápida y la más corta", ruta.Valor("indiceMasRapida") != null && ruta.Valor("indiceMasCorta") != null);
        p.Esperar("ruta a la agencia inactiva AGE007", "AGE-001", Enviar("AgenciaWS", "calcularRuta", cliente,
            P("codigoAgencia", "AGE007") + P("latitud", latitud) + P("longitud", longitud)));
        p.Esperar("ruta a la agencia con coordenadas inválidas AGE008", "AGE-001", Enviar("AgenciaWS", "calcularRuta", cliente,
            P("codigoAgencia", "AGE008") + P("latitud", latitud) + P("longitud", longitud)));
        p.Esperar("origen con latitud inválida", "DATA-001", Enviar("AgenciaWS", "calcularRuta", cliente,
            P("codigoAgencia", "AGE001") + P("latitud", "999") + P("longitud", longitud)));

        Respuesta conveniente = Enviar("AgenciaWS", "agenciaMasConveniente", Token("EMPLEADO", "MONSTER"), P("latitud", latitud) + P("longitud", longitud));
        p.Esperar("agencia más conveniente (OSRM table)", "OK-000", conveniente);
        p.Comprobar($"recomienda {conveniente.Valor("recomendacion", "metodo")} y compara las 6", conveniente.Valor("recomendacion", "metodo") == "OSRM"
            && conveniente.Hijos("comparacion") == 6);
        double primera = double.Parse(conveniente.Valor("agenciaDistancia", "duracionSegundos") ?? "-1", CultureInfo.InvariantCulture);
        double recomendada = double.Parse(conveniente.Valor("recomendacion", "duracionSegundos") ?? "-2", CultureInfo.InvariantCulture);
        p.Comprobar("la recomendada es la de menor duración", primera == recomendada);

        Console.WriteLine("-- Núcleo con OSRM caído --");
        var sinRutas = new ServicioAgencia(new OsrmClient("http://127.0.0.1:9/"));
        p.Comprobar("ruta con OSRM caído: EXT-002", PruebasBase.Lanza(CodigoError.Ext002,
            () => sinRutas.CalcularRuta(Juan, "AGE001", -0.1807m, -78.4844m)));
        AgenciaMasConveniente respaldo = sinRutas.MasConveniente(Juan, -0.1807m, -78.4844m);
        p.Comprobar($"la más conveniente cae a línea recta y avisa ({respaldo.Recomendacion.Agencia.Codigo})",
            respaldo.Recomendacion.Metodo == "LINEA_RECTA" && respaldo.Advertencia != null && respaldo.Comparacion.Count == 6);
        p.Comprobar("con OSRM caído las agencias siguen disponibles", sinRutas.ListarAgencias(Juan).Count == 6);
    }

    /// <summary>Responde 0.90 la primera vez y después "se cae".</summary>
    private sealed class Intermitente : IProveedorTasas
    {
        private int llamadas;

        public TasaCambio ObtenerTasa(string origen, string destino) => llamadas++ == 0
            ? new TasaCambio(origen, destino, 0.90m, DateOnly.FromDateTime(DateTime.Now), "Prueba")
            : throw new ExcepcionServicio(CodigoError.Ext001);
    }
}
