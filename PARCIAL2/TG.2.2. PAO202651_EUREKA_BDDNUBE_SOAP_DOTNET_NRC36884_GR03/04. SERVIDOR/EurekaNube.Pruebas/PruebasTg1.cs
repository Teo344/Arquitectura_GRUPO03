using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using EurekaNube.Nucleo.Servicios;
using Microsoft.EntityFrameworkCore;
using static EurekaNube.Pruebas.ClienteSoapPrueba;
using V = EurekaNube.Nucleo.Servicios.Validacion;

namespace EurekaNube.Pruebas;

/// <summary>Pruebas sin servidor: base de datos, hashes y validaciones.</summary>
public static class PruebasBase
{
    /// <summary>Conexión a la BD de conexion.json y conteos de la base v2 recién cargada (15 tablas).</summary>
    public static void Conexion(ClienteSoapPrueba p)
    {
        var esperados = new Dictionary<string, int>
        {
            ["moneda"] = 2, ["tipomovimiento"] = 12, ["sucursal"] = 7, ["empleado"] = 17, ["usuario"] = 14,
            ["cliente"] = 25, ["cuenta"] = 14, ["usuario_cliente"] = 9, ["establecimientos"] = 3, ["agencias"] = 9
        };
        p.Comprobar("conecta con la base de conexion.json", Transacciones.Consultar(ctx => ctx.Database.CanConnect()));
        foreach ((string tabla, int esperado) in esperados)
        {
            int obtenido = Contar($"SELECT COUNT(*) AS Value FROM {tabla}");
            // cliente puede crecer con PruebaClientes; los demás catálogos son fijos
            bool correcto = tabla == "cliente" ? obtenido >= esperado : obtenido == esperado;
            p.Comprobar($"{tabla}: {obtenido} (esperado {(tabla == "cliente" ? ">= " : "")}{esperado})", correcto);
        }
        int tablas = Contar("SELECT COUNT(*) AS Value FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_TYPE = 'BASE TABLE'");
        p.Comprobar($"la base tiene 15 tablas ({tablas})", tablas == 15);
    }

    public static void Consistencia(ClienteSoapPrueba p)
    {
        p.Comprobar("todas las cuentas cuadran (saldo y contador)", CuentasDescuadradas() == 0);
        int sinPago = Contar("""
            SELECT COUNT(*) AS Value FROM solicitudes_qr s
            WHERE s.estado = 'PAGADO' AND NOT EXISTS (SELECT 1 FROM pagos_qr x WHERE x.id_solicitud = s.id_solicitud)
            """);
        p.Comprobar("ningún cobro PAGADO sin su pago", sinPago == 0);
        int malos = Contar("""
            SELECT COUNT(*) AS Value FROM pagos_qr x
            LEFT JOIN movimiento d ON d.chr_cuencodigo = x.cuenta_origen AND d.int_movinumero = x.mov_debito
            LEFT JOIN movimiento c ON c.chr_cuencodigo = x.cuenta_destino AND c.int_movinumero = x.mov_credito
            WHERE d.dec_moviimporte IS NULL OR c.dec_moviimporte IS NULL
               OR d.dec_moviimporte <> x.importe OR c.dec_moviimporte <> x.importe
               OR d.chr_tipocodigo <> '011' OR c.chr_tipocodigo <> '012'
            """);
        p.Comprobar("cada pago tiene su débito 011 y su crédito 012 por el mismo importe", malos == 0);
    }

    public static void Hash(ClienteSoapPrueba p)
    {
        string guardado = Transacciones.Consultar(ctx => ctx.Usuario.AsNoTracking().Single(u => u.VchEmplusuario == "MONSTER").VchEmplclave);
        p.Comprobar("SHA-256 de MONSTER9 igual al de la base (HASHBYTES)", UtilHash.Sha256("MONSTER9") == guardado);
        p.Comprobar("SHA-256 en hexadecimal de 64 caracteres en minúsculas", guardado.Length == 64 && guardado == guardado.ToLowerInvariant());
        string hash = Transacciones.Consultar(ctx => ctx.UsuarioCliente.AsNoTracking().Single(u => u.Username == "juanperez").PasswordHash);
        p.Comprobar("BCrypt verifica MONSTER9 para juanperez", UtilHash.BCryptVerificar("MONSTER9", hash));
        p.Comprobar("BCrypt rechaza otra clave", !UtilHash.BCryptVerificar("otra", hash));
        p.Comprobar("BCrypt sin hash (usuario inexistente) es false", !UtilHash.BCryptVerificar("MONSTER9", null));
        string nuevo = UtilHash.BCryptHash("Clave1234");
        p.Comprobar("un hash BCrypt nuevo empieza con $2 y verifica", nuevo.StartsWith("$2") && UtilHash.BCryptVerificar("Clave1234", nuevo));
    }

    public static void Validacion(ClienteSoapPrueba p)
    {
        p.Comprobar("cuenta '00100001' válida", V.Cuenta(" 00100001 ") == "00100001");
        foreach (string? cuenta in new[] { null, "", "123", "0010000A", "001000011" })
        {
            p.Comprobar($"cuenta '{cuenta}' da DATA-001", Lanza(CodigoError.Data001, () => V.Cuenta(cuenta)));
        }
        foreach (decimal? importe in new decimal?[] { null, 0m, -5m, 10.555m, 99999999999m })
        {
            p.Comprobar($"importe {importe} da MOV-001", Lanza(CodigoError.Mov001, () => V.Importe(importe)));
        }
        p.Comprobar("cédula 1710034065 válida (módulo 10)", V.EsCedula("1710034065"));
        p.Comprobar("cédula con dígito verificador errado inválida", !V.EsCedula("1710034066"));
        p.Comprobar("cédula con provincia 25 inválida", !V.EsCedula("2510034065"));
        p.Comprobar("correo válido / inválido", V.EsCorreo("a.b@correo.ec") && !V.EsCorreo("sin-arroba"));
        p.Comprobar("teléfono 0991234567 y 022345678 válidos", V.EsTelefono("0991234567") && V.EsTelefono("022345678"));
        p.Comprobar("RUC 1799999999001 válido y 1799999999 inválido", V.EsRuc("1799999999001") && !V.EsRuc("1799999999"));
        p.Comprobar("token QR con URL de otro dominio da QR-001",
            Lanza(CodigoError.Qr001, () => ServicioPagoQR.Token("https://otro.example/PagosQR/Resolver/abcdefghijk")));
        p.Comprobar("token QR desde la URL de EurekaBank",
            ServicioPagoQR.Token(ConfiguracionNucleo.UrlBaseQr + "/PagosQR/Resolver/COBRO-PRUEBA-PENDIENTE") == "COBRO-PRUEBA-PENDIENTE");
        const string otraWeb = "http://otra-web.example:8199";
        ConfiguracionNucleo.UrlsQrAceptadas = [];
        p.Comprobar("token QR de otra web sin configurar da QR-001",
            Lanza(CodigoError.Qr001, () => ServicioPagoQR.Token(otraWeb + "/PagosQR/Resolver/COBRO-PRUEBA-PENDIENTE")));
        ConfiguracionNucleo.UrlsQrAceptadas = [otraWeb];
        p.Comprobar("token QR de una web de Qr:UrlsAceptadas",
            ServicioPagoQR.Token(otraWeb + "/PagosQR/Resolver/COBRO-PRUEBA-PENDIENTE") == "COBRO-PRUEBA-PENDIENTE");
        ConfiguracionNucleo.UrlsQrAceptadas = [];
        p.Comprobar("el reloj usa la hora de Ecuador (UTC-5) sin importar la zona del equipo",
            Reloj.DesdeUtc(new DateTime(2026, 12, 10, 3, 0, 0)) == new DateTime(2026, 12, 9, 22, 0, 0)
            && Math.Abs((DateTime.UtcNow.AddHours(-5) - Reloj.Ahora).TotalSeconds) < 5);
    }

    /// <summary>true si la acción lanza ExcepcionServicio con ese código.</summary>
    public static bool Lanza(CodigoError esperado, Action accion)
    {
        try
        {
            accion();
            return false;
        }
        catch (ExcepcionServicio e)
        {
            return e.Error == esperado;
        }
    }
}

/// <summary>Las pruebas de TG.1.2 contra el servidor SOAP v2 (con tipo EMPLEADO en el login).</summary>
public static class PruebasTg1
{
    public static void InicioSesion(ClienteSoapPrueba p)
    {
        Respuesta correcto = Login("EMPLEADO", "MONSTER");
        p.Esperar("MONSTER/MONSTER9", "OK-000", correcto);
        p.Comprobar("trae token, empleado 0015 y sucursal Sipan", correcto.Valor("token") != null
            && correcto.Valor("codigoEmpleado") == "0015" && correcto.Valor("sucursal") == "Sipan");
        p.Esperar("clave incorrecta", "AUTH-001", Login("EMPLEADO", "MONSTER", "otra"));
        p.Esperar("usuario inexistente", "AUTH-001", Login("EMPLEADO", "nadie"));
        p.Esperar("usuario ANULADO (creyes)", "AUTH-002", Login("EMPLEADO", "creyes", "linda"));
        p.Esperar("usuario sin sucursal (internet)", "AUTH-002", Login("EMPLEADO", "internet", "internet"));
        p.Esperar("usuario vacío", "DATA-001", Login("EMPLEADO", ""));
    }

    public static void ValidacionToken(ClienteSoapPrueba p)
    {
        string? token = Token("EMPLEADO", "MONSTER");
        string consulta = P("cuenta", "00100001");
        p.Esperar("sin token", "AUTH-003", Enviar("CuentaWS", "consultarCuenta", null, consulta));
        p.Esperar("token inventado", "AUTH-003", Enviar("CuentaWS", "consultarCuenta", "no-existe", consulta));
        p.Esperar("token válido", "OK-000", Enviar("CuentaWS", "consultarCuenta", token, consulta));
        p.Esperar("cerrar la sesión", "OK-000", Enviar("AutenticacionWS", "cerrarSesion", token));
        p.Esperar("el token cerrado ya no sirve", "AUTH-003", Enviar("CuentaWS", "consultarCuenta", token, consulta));
        p.Esperar("cerrar otra vez", "AUTH-003", Enviar("AutenticacionWS", "cerrarSesion", token));
    }

    /// <summary>Espera la base recién cargada (saldos iniciales).</summary>
    public static void Consultas(ClienteSoapPrueba p)
    {
        string? token = Token("EMPLEADO", "MONSTER");
        Respuesta cuenta = Enviar("CuentaWS", "consultarCuenta", token, P("cuenta", "00100001"));
        p.Esperar("consultar 00100001", "OK-000", cuenta);
        p.Comprobar("00100001 tiene saldo 6900.00", cuenta.Valor("cuenta", "saldo") == "6900.00");
        p.Comprobar("00100001 es de ALAN ALBERTO ARANDA LUNA en Soles", cuenta.Valor("titular") == "ALAN ALBERTO ARANDA LUNA"
            && cuenta.Valor("cuenta", "moneda") == "Soles");
        p.Esperar("cuenta inexistente 99999999", "CTA-001", Enviar("CuentaWS", "consultarCuenta", token, P("cuenta", "99999999")));
        p.Esperar("cuenta con letras", "DATA-001", Enviar("CuentaWS", "consultarCuenta", token, P("cuenta", "ABC")));
        Respuesta movimientos = Enviar("CuentaWS", "consultarMovimientos", token, P("cuenta", "00100001"));
        p.Comprobar("00100001 tiene 7 movimientos", movimientos.Hijos("movimientos") == 7);
        p.Comprobar("el primero es la apertura", movimientos.Valor("movimiento", "tipo") == "Apertura de Cuenta");
    }

    public static void TransaccionesSoap(ClienteSoapPrueba p)
    {
        string? token = Token("EMPLEADO", "MONSTER");
        decimal antes = Saldo("00200001");
        Respuesta deposito = Enviar("TransaccionWS", "depositar", token, P("cuenta", "00200001") + P("importe", "100.50"));
        p.Esperar("depósito de 100.50", "OK-000", deposito);
        p.Comprobar("nuevo saldo = anterior + 100.50", decimal.Parse(deposito.Valor("nuevoSaldo")!, System.Globalization.CultureInfo.InvariantCulture) == antes + 100.50m);
        p.Esperar("retiro de 50", "OK-000", Enviar("TransaccionWS", "retirar", token, P("cuenta", "00200001") + P("importe", "50")));
        p.Esperar("retiro mayor al saldo", "MOV-002", Enviar("TransaccionWS", "retirar", token, P("cuenta", "00200002") + P("importe", "99999999.00")));
        p.Esperar("importe cero", "MOV-001", Enviar("TransaccionWS", "depositar", token, P("cuenta", "00200001") + P("importe", "0")));
        p.Esperar("importe con 3 decimales", "MOV-001", Enviar("TransaccionWS", "depositar", token, P("cuenta", "00200001") + P("importe", "1.005")));
        p.Esperar("depósito a cuenta CANCELADA", "CTA-002", Enviar("TransaccionWS", "depositar", token, P("cuenta", "00300001") + P("importe", "10")));
        Respuesta transferencia = Enviar("TransaccionWS", "transferir", token,
            P("cuentaOrigen", "00200001") + P("cuentaDestino", "00200002") + P("importe", "25"));
        p.Esperar("transferencia 00200001 → 00200002", "OK-000", transferencia);
        p.Comprobar("trae los dos números de movimiento", transferencia.Valor("numeroMovimiento") != null && transferencia.Valor("numeroMovimientoDestino") != null);
        p.Esperar("misma cuenta", "MOV-003", Enviar("TransaccionWS", "transferir", token,
            P("cuentaOrigen", "00200001") + P("cuentaDestino", "00200001") + P("importe", "5")));
        p.Esperar("monedas distintas (PEN → USD)", "MOV-004", Enviar("TransaccionWS", "transferir", token,
            P("cuentaOrigen", "00100001") + P("cuentaDestino", "00100002") + P("importe", "5")));
        p.Comprobar("las cuentas siguen cuadrando", CuentasDescuadradas() == 0);
    }

    public static void Concurrencia(ClienteSoapPrueba p)
    {
        const int hilos = 10;
        string? token = Token("EMPLEADO", "MONSTER");
        decimal antes = Saldo("00100001");
        List<Respuesta> depositos = Simultaneas(hilos, _ =>
            Enviar("TransaccionWS", "depositar", token, P("cuenta", "00100001") + P("importe", "1.00")));
        p.Comprobar($"{hilos} depósitos simultáneos dan OK-000", depositos.All(r => r.Codigo == "OK-000"));
        p.Comprobar($"el saldo sube exactamente {hilos}.00", Saldo("00100001") == antes + hilos);
        decimal suma = Saldo("00200001") + Saldo("00200002");
        List<Respuesta> cruzadas = Simultaneas(hilos, i => Enviar("TransaccionWS", "transferir", token,
            P("cuentaOrigen", i % 2 == 0 ? "00200001" : "00200002") + P("cuentaDestino", i % 2 == 0 ? "00200002" : "00200001")
            + P("importe", "1.00")));
        p.Comprobar($"{hilos} transferencias cruzadas sin interbloqueo", cruzadas.All(r => r.Codigo == "OK-000"));
        p.Comprobar("la suma de los saldos no cambia", Saldo("00200001") + Saldo("00200002") == suma);
        p.Comprobar("las cuentas siguen cuadrando", CuentasDescuadradas() == 0);
    }
}
