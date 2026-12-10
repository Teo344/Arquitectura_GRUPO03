using ec.edu.monster.controlador;
using ec.edu.monster.modelo;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Recorre los flujos de los tres roles con la capa de servicio y los controladores de la consola
/// contra el servidor desplegado: comprueba que las rutas y los datos del modelo coinciden con la API y
/// que los errores llegan con su código. Necesita internet (Frankfurter y OSRM). Deja un cobro, un
/// pago y un archivo PNG en la carpeta temporal (no hay DELETE).
/// </summary>
public static class PruebaConsolaREST
{
    private static int fallidas;

    public static int Ejecutar(string? url)
    {
        Console.WriteLine("=== PruebaConsolaREST ===");
        var admin = new LoginControlador(url);
        admin.Autenticar(TipoUsuario.Empleado, "ADMIN", "MONSTER9");
        Comprobar("ADMIN inicia sesión con rol ADMINISTRADOR", admin.Sesion?.EsAdministrador == true);
        Comprobar("lista clientes (25 o más)", admin.CrearControladorCliente().Listar("").Count >= 25);
        Comprobar("detalle de 00023 con 4 cuentas", admin.CrearControladorCliente().Consultar("00023").Cuentas?.Count == 4);
        Comprobar("ve los 3 comercios (o más)", admin.CrearControladorPagoQR().ListarEstablecimientos().Count >= 3);
        Comprobar("el administrador no deposita (AUTH-005)", Codigo(() => admin.CrearControladorTransaccion().Depositar("00100001", 1)) == "AUTH-005");
        admin.CerrarSesion();

        var cajero = new LoginControlador(url);
        cajero.Autenticar(TipoUsuario.Empleado, "MONSTER", "MONSTER9");
        Comprobar("MONSTER inicia sesión con rol CAJERO", cajero.Sesion?.EsCajero == true);
        Comprobar("consulta la cuenta 00100001", cajero.CrearControladorCuenta().ConsultarCuenta("00100001").Codigo == "00100001");
        Comprobar("deposita 1.00 en 00200001", cajero.CrearControladorTransaccion().Depositar("00200001", 1).NuevoSaldo > 0);
        Comprobar("formato de cuenta inválido no sale al servidor", Excepcion<ArgumentException>(() => cajero.CrearControladorCuenta().ConsultarCuenta("12")));
        RespuestaDto conveniente = cajero.CrearControladorAgencia().AgenciaMasConveniente(-0.1807m, -78.4844m);
        Comprobar($"agencia más conveniente: {conveniente.Recomendacion?.Agencia.Codigo} ({conveniente.Recomendacion?.Metodo})",
            conveniente.Recomendacion != null && conveniente.Comparacion?.Count == 6);
        cajero.CerrarSesion();

        var losandes = new LoginControlador(url);
        losandes.Autenticar(TipoUsuario.Cliente, "losandes", "MONSTER9");
        PagoQRControlador comercio = losandes.CrearControladorPagoQR();
        CobroDto cobro = comercio.GenerarCobro(1, 2.25m, "Prueba de consola", 10);
        Comprobar($"losandes genera un cobro de 2.25 ({cobro.TokenQR[..8]}...)", cobro.Estado == "PENDIENTE" && cobro.Moneda == "USD");
        string png = comercio.GuardarImagen(cobro.TokenQR, Path.GetTempPath());
        Comprobar("guarda el PNG del cobro", File.Exists(png) && new FileInfo(png).Length > 100);

        var alan = new LoginControlador(url);
        alan.Autenticar(TipoUsuario.Cliente, "alan", "MONSTER9");
        Comprobar("alan inicia sesión como cliente 00005", alan.Sesion?.EsCliente == true && alan.Sesion.CodigoCliente == "00005");
        RespuestaDto mias = alan.CrearControladorCuenta().ListarMisCuentas();
        Comprobar("mis cuentas: 2 y totales en PEN y USD", mias.Cuentas?.Count == 2 && mias.Totales?.Count == 2);
        ConversionDto usdPen = alan.CrearControladorConversion().Convertir(100, "USD", "PEN");
        Comprobar($"convierte 100 USD a PEN (tasa {usdPen.Tasa} del {usdPen.FechaTasa})", usdPen.ImporteConvertido > 0);
        Comprobar("sus saldos en EUR", alan.CrearControladorConversion().ConvertirSaldos("EUR").SaldosConvertidos?.Count == 2);
        RutaDto ruta = alan.CrearControladorAgencia().CalcularRuta("AGE001", -0.1807m, -78.4844m);
        Comprobar($"ruta a AGE001 con {ruta.Alternativas.Count} alternativa(s) y pasos", ruta.Alternativas.Count > 0
            && ruta.Alternativas[ruta.IndiceMasRapida].Pasos.Count > 0);
        PagoQRControlador pagos = alan.CrearControladorPagoQR();
        CobroDto leido = pagos.ConsultarCobro(cobro.Contenido);
        Comprobar("lee el cobro desde la URL del QR", leido.Importe == 2.25m && leido.NombreEstablecimiento.Contains("Los Andes"));
        string clave = PagoQRControlador.NuevaClaveIdempotencia();
        PagoDto pago = pagos.Pagar(cobro.TokenQR, "00100002", clave);
        PagoDto reintento = pagos.Pagar(cobro.TokenQR, "00100002", clave);
        Comprobar($"paga 2.25 y el reintento con la misma clave da el mismo comprobante", pago.Referencia == reintento.Referencia);
        Comprobar("pagar otra vez el mismo cobro: QR-004", Codigo(() => pagos.Pagar(cobro.TokenQR, "00100002", PagoQRControlador.NuevaClaveIdempotencia())) == "QR-004");
        Comprobar("el comprobante se consulta", pagos.ConsultarComprobante(pago.Referencia).Importe == 2.25m);
        Comprobar("el historial lo contiene", pagos.Historial().Any(p => p.Referencia == pago.Referencia));
        Comprobar("un cobro vencido se lee como EXPIRADO", pagos.ConsultarCobro("COBRO-PRUEBA-VENCIDO").Estado == "EXPIRADO");
        Comprobar("alan no tiene comercios: sin cobros", pagos.Cobros(null).Cantidad == 0);
        alan.CerrarSesion();

        Comprobar("losandes ve el pago en sus cobros", comercio.Cobros(1).Pagos.Any(p => p.Referencia == pago.Referencia));
        losandes.CerrarSesion();

        Console.WriteLine(fallidas == 0 ? "PRUEBA APROBADA" : $"PRUEBA REPROBADA ({fallidas} fallas)");
        return fallidas == 0 ? 0 : 1;
    }

    private static string Codigo(Action accion)
    {
        try
        {
            accion();
            return "sin error";
        }
        catch (ErrorServicioModelo e)
        {
            return e.Codigo ?? "sin código";
        }
    }

    private static bool Excepcion<T>(Action accion) where T : Exception
    {
        try
        {
            accion();
            return false;
        }
        catch (T)
        {
            return true;
        }
    }

    private static void Comprobar(string descripcion, bool correcto)
    {
        if (!correcto)
        {
            fallidas++;
        }
        Console.WriteLine((correcto ? "[OK]    " : "[FALLA] ") + descripcion);
    }
}
