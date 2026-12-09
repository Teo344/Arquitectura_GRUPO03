using System.Globalization;
using EurekaNube.Nucleo.Datos;
using EurekaNube.Nucleo.Modelo;
using EurekaNube.Nucleo.Seguridad;
using EurekaNube.Nucleo.Servicios;
using Microsoft.EntityFrameworkCore;
using static EurekaNube.Pruebas.ClienteSoapPrueba;

namespace EurekaNube.Pruebas;

/// <summary>
/// Cobros QR dinámicos y pago ACID: los 14 casos de la tabla 29 del taller, más cancelar, imagen,
/// comercio inactivo, moneda distinta y cobros por comercio. Datos del script 06: Supermercado Los
/// Andes (comercio 1, dueño losandes, cuenta USD 00200004); alan (00005) paga desde 00100002 (USD).
/// </summary>
public static class PruebasQR
{
    private const string CuentaAlanUsd = "00100002";
    private const string CuentaAlanPen = "00100001";
    private const string CuentaLosAndes = "00200004";
    private static readonly Sesion Alan = new(Sesion.EmpleadoInternet, "alan", "ALAN ALBERTO ARANDA LUNA", null, null, 0, Rol.CLIENTE, "00005");

    private static Respuesta Generar(string? token, long comercio, string importe, int? minutos = null, string concepto = "Prueba") =>
        Enviar("PagoQRWS", "generarCobro", token, P("idEstablecimiento", comercio) + P("importe", importe) + P("concepto", concepto)
            + P("minutosVigencia", minutos));

    private static Respuesta Pagar(string? token, string tokenQR, string cuenta, string clave, string extra = "") =>
        Enviar("PagoQRWS", "pagarCobro", token, P("tokenQR", tokenQR) + P("cuentaOrigen", cuenta) + P("claveIdempotencia", clave) + extra);

    private static string EstadoCobro(string tokenQR) =>
        Transacciones.Consultar(ctx => ctx.SolicitudesQr.AsNoTracking().Single(s => s.TokenQr == tokenQR).Estado);

    private static string Nueva() => Guid.NewGuid().ToString();

    public static void CobroQR(ClienteSoapPrueba p)
    {
        string? losandes = Token("CLIENTE", "losandes");
        string? alan = Token("CLIENTE", "alan");
        string? eric = Token("CLIENTE", "eric");
        string? admin = Token("EMPLEADO", "ADMIN");

        Console.WriteLine("-- Generar (RF-17) --");
        Respuesta cobro = Generar(losandes, 1, "12.34", 10, "Compra con QR");
        p.Esperar("1. generar un cobro en un comercio activo", "OK-000", cobro);
        string tokenQR = cobro.Valor("cobro", "tokenQR") ?? "";
        string contenido = cobro.Valor("cobro", "contenido") ?? "";
        p.Comprobar($"token aleatorio de 43 caracteres y contenido URL ({contenido})", tokenQR.Length == 43
            && contenido == ConfiguracionNucleo.UrlBaseQr + "/PagosQR/Resolver/" + tokenQR);
        p.Comprobar("estado PENDIENTE, moneda USD (la de la cuenta receptora)", cobro.Valor("cobro", "estado") == "PENDIENTE"
            && cobro.Valor("cobro", "moneda") == "USD");
        p.Esperar("2. generar en un comercio inactivo (El Perno)", "QR-003", Generar(admin, 2, "5.00"));
        p.Esperar("importe cero", "MOV-001", Generar(losandes, 1, "0"));
        p.Esperar("vigencia de 61 minutos", "DATA-001", Generar(losandes, 1, "5.00", 61));
        Respuesta imagen = Enviar("PagoQRWS", "obtenerImagenCobro", losandes, P("tokenQR", tokenQR));
        p.Comprobar("imagen PNG en base64 del cobro", imagen.Codigo == "OK-000" && imagen.Valor("imagenQR")?.StartsWith("iVBOR") == true);

        Console.WriteLine("-- Leer el QR (RF-18) --");
        Respuesta leido = Enviar("PagoQRWS", "consultarCobro", alan, P("contenido", contenido));
        p.Esperar("3. leer un QR válido (URL completa)", "OK-000", leido);
        p.Comprobar("muestra el comercio y el importe", leido.Valor("cobro", "nombreEstablecimiento") == "Supermercado Los Andes"
            && leido.Valor("cobro", "importe") == "12.34");
        p.Esperar("leer con solo el token", "OK-000", Enviar("PagoQRWS", "consultarCobro", alan, P("contenido", tokenQR)));
        p.Esperar("4. leer un QR inexistente", "QR-001", Enviar("PagoQRWS", "consultarCobro", alan, P("contenido", "TOKEN-QUE-NO-EXISTE-123")));
        p.Esperar("4. leer una URL de otro dominio", "QR-001", Enviar("PagoQRWS", "consultarCobro", alan,
            P("contenido", "https://otro.example/PagosQR/Resolver/" + tokenQR)));
        Respuesta vencido = Enviar("PagoQRWS", "consultarCobro", alan, P("contenido", "COBRO-PRUEBA-VENCIDO"));
        p.Comprobar("5. un cobro vencido se lee como EXPIRADO", vencido.Valor("cobro", "estado") == "EXPIRADO");
        decimal antesVencido = Saldo(CuentaAlanUsd);
        p.Esperar("5. y su pago se bloquea", "QR-002", Pagar(alan, "COBRO-PRUEBA-VENCIDO", CuentaAlanUsd, Nueva()));
        p.Comprobar("5. el saldo no cambió", Saldo(CuentaAlanUsd) == antesVencido);

        Console.WriteLine("-- Pagar (RF-19) --");
        decimal origenAntes = Saldo(CuentaAlanUsd);
        decimal comercioAntes = Saldo(CuentaLosAndes);
        int pagosAntes = Contar("SELECT COUNT(*) AS Value FROM pagos_qr");
        string clave = Nueva();
        Respuesta pago = Pagar(alan, tokenQR, CuentaAlanUsd, clave, P("importe", "0.01"));
        p.Esperar("6. pagar con saldo suficiente (con un <importe> de 0.01 metido en la petición)", "OK-000", pago);
        string referencia = pago.Valor("pago", "referencia") ?? "";
        p.Comprobar("9. se cobra el importe guardado (12.34), no el enviado", pago.Valor("pago", "importe") == "12.34");
        p.Comprobar("6. débito y crédito: cliente -12.34 y comercio +12.34",
            Saldo(CuentaAlanUsd) == origenAntes - 12.34m && Saldo(CuentaLosAndes) == comercioAntes + 12.34m);
        p.Comprobar("6. movimientos 011 y 012, cobro PAGADO y un pago nuevo", pago.Valor("pago", "movDebito") != null
            && EstadoCobro(tokenQR) == "PAGADO" && Contar("SELECT COUNT(*) AS Value FROM pagos_qr") == pagosAntes + 1);
        Respuesta repetido = Pagar(alan, tokenQR, CuentaAlanUsd, clave);
        p.Comprobar("8. repetir el pago (misma clave): el mismo comprobante y ningún débito más",
            repetido.Valor("pago", "referencia") == referencia && Saldo(CuentaAlanUsd) == origenAntes - 12.34m);
        p.Esperar("11. pagar otra vez el cobro ya pagado (clave nueva)", "QR-004", Pagar(alan, tokenQR, CuentaAlanUsd, Nueva()));
        p.Esperar("11. pagar un cobro de La Ronda ya pagado", "QR-004", Pagar(alan, "RONDA-PAGADO-1", CuentaAlanUsd, Nueva()));
        p.Esperar("pagar un cobro cancelado", "QR-004", Pagar(alan, "COBRO-PRUEBA-CANCELADO", CuentaAlanUsd, Nueva()));
        p.Esperar("pagar en un comercio inactivo", "QR-003", Pagar(alan, "COBRO-PRUEBA-INACTIVO", CuentaAlanUsd, Nueva()));

        string grande = Generar(losandes, 1, "999999.00").Valor("tokenQR") ?? "";
        decimal antesGrande = Saldo(CuentaAlanUsd);
        p.Esperar("7. pagar con saldo insuficiente", "MOV-002", Pagar(alan, grande, CuentaAlanUsd, Nueva()));
        p.Comprobar("7. el saldo no cambió y el cobro sigue PENDIENTE", Saldo(CuentaAlanUsd) == antesGrande && EstadoCobro(grande) == "PENDIENTE");
        string otro = Generar(losandes, 1, "2.00").Valor("tokenQR") ?? "";
        p.Esperar("10. pagar desde una cuenta ajena (00200003)", "CTA-001", Pagar(alan, otro, "00200003", Nueva()));
        p.Esperar("monedas distintas (cuenta PEN a cobro USD)", "MOV-004", Pagar(alan, otro, CuentaAlanPen, Nueva()));
        p.Esperar("el comercio no se paga a sí mismo", "MOV-003", Pagar(losandes, otro, CuentaLosAndes, Nueva()));
        p.Esperar("un cajero no paga cobros", "AUTH-005", Pagar(Token("EMPLEADO", "MONSTER"), otro, CuentaAlanUsd, Nueva()));

        Console.WriteLine("-- Rollback (12) --");
        decimal origenFalla = Saldo(CuentaAlanUsd);
        decimal comercioFalla = Saldo(CuentaLosAndes);
        int pagosFalla = Contar("SELECT COUNT(*) AS Value FROM pagos_qr");
        var conFalla = new ServicioPagoQR(() => throw new InvalidOperationException("falla simulada después del débito"));
        p.Comprobar("12. una falla después del débito interrumpe el pago (SYS-001)",
            PruebasBase.Lanza(CodigoError.Sys001, () => conFalla.PagarCobro(Alan, otro, CuentaAlanUsd, Nueva())));
        p.Comprobar("12. rollback: saldos, cobro y pagos como antes", Saldo(CuentaAlanUsd) == origenFalla
            && Saldo(CuentaLosAndes) == comercioFalla && Contar("SELECT COUNT(*) AS Value FROM pagos_qr") == pagosFalla
            && EstadoCobro(otro) == "PENDIENTE");

        Console.WriteLine("-- Comprobantes (RF-21, RF-22) --");
        p.Esperar("el pagador ve su comprobante", "OK-000", Enviar("PagoQRWS", "consultarComprobante", alan, P("referencia", referencia)));
        p.Esperar("el dueño del comercio también", "OK-000", Enviar("PagoQRWS", "consultarComprobante", losandes, P("referencia", referencia)));
        p.Esperar("13. otro cliente (eric) no lo ve", "CTA-001", Enviar("PagoQRWS", "consultarComprobante", eric, P("referencia", referencia)));
        p.Comprobar("el historial de alan lo contiene", Enviar("PagoQRWS", "historialPagos", alan).Contiene(referencia));

        Console.WriteLine("-- Dos pagos simultáneos del mismo cobro (14) --");
        string disputado = Generar(losandes, 1, "3.00").Valor("tokenQR") ?? "";
        string? juan = Token("CLIENTE", "juanperez");
        decimal comercioAntes14 = Saldo(CuentaLosAndes);
        List<Respuesta> dos = Simultaneas(2, i => i == 0
            ? Pagar(alan, disputado, CuentaAlanUsd, Nueva())
            : Pagar(juan, disputado, "00400001", Nueva()));
        p.Comprobar($"14. uno paga y el otro recibe QR-004 ({dos[0].Codigo}, {dos[1].Codigo})",
            dos.Count(r => r.Codigo == "OK-000") == 1 && dos.Count(r => r.Codigo == "QR-004") == 1);
        p.Comprobar("14. el comercio recibe 3.00 una sola vez", Saldo(CuentaLosAndes) == comercioAntes14 + 3.00m);

        Console.WriteLine("-- Cancelar y cobros (RF-20, RF-23) --");
        string paraCancelar = Generar(losandes, 1, "4.00").Valor("tokenQR") ?? "";
        p.Esperar("otro cliente no cancela el cobro", "CTA-001", Enviar("PagoQRWS", "cancelarCobro", alan, P("tokenQR", paraCancelar)));
        Respuesta cancelado = Enviar("PagoQRWS", "cancelarCobro", losandes, P("tokenQR", paraCancelar));
        p.Comprobar("el dueño cancela un cobro pendiente", cancelado.Codigo == "OK-000" && cancelado.Valor("cobro", "estado") == "CANCELADO");
        p.Esperar("cancelarlo otra vez", "QR-004", Enviar("PagoQRWS", "cancelarCobro", losandes, P("tokenQR", paraCancelar)));
        p.Esperar("la imagen de un cobro cancelado no se entrega", "QR-004", Enviar("PagoQRWS", "obtenerImagenCobro", losandes, P("tokenQR", paraCancelar)));
        Respuesta mios = Enviar("PagoQRWS", "cobrosRecibidos", losandes);
        p.Comprobar("losandes ve sus cobros y el pago de alan", mios.Codigo == "OK-000" && mios.Contiene(referencia)
            && !mios.Contiene("RONDA-PAGADO-1"));
        Respuesta ronda = Enviar("PagoQRWS", "cobrosRecibidos", Token("CLIENTE", "laronda"));
        p.Comprobar("laronda ve sus 4 pagos por 32.75", ronda.Valor("cobros", "cantidad") == "4" && ronda.Valor("cobros", "total") == "32.75");
        Respuesta todos = Enviar("PagoQRWS", "cobrosRecibidos", admin);
        p.Comprobar("el administrador ve todos los pagos", todos.Contiene(referencia) && todos.Contiene("RONDA-PAGADO-1"));
        p.Esperar("el administrador filtra por un comercio inexistente", "CTA-001", Enviar("PagoQRWS", "cobrosRecibidos", admin, P("idEstablecimiento", 999)));
        p.Comprobar("alan no tiene comercios: sin cobros", Enviar("PagoQRWS", "cobrosRecibidos", alan).Valor("cobros", "cantidad") == "0");
        p.Comprobar("Cuadre: saldo y contador OK en todas las cuentas", CuentasDescuadradas() == 0);
    }

    /// <summary>Concurrencia por SOAP: 10 cobros distintos a la vez y 5 envíos con la misma clave.</summary>
    public static void ConcurrenciaPagoQR(ClienteSoapPrueba p)
    {
        string? losandes = Token("CLIENTE", "losandes");
        string? alan = Token("CLIENTE", "alan");
        List<string> cobros = Enumerable.Range(0, 10).Select(_ => Generar(losandes, 1, "1.00").Valor("tokenQR") ?? "").ToList();
        decimal origenAntes = Saldo(CuentaAlanUsd);
        decimal comercioAntes = Saldo(CuentaLosAndes);
        List<Respuesta> pagos = Simultaneas(10, i => Pagar(alan, cobros[i], CuentaAlanUsd, Nueva()));
        p.Comprobar($"10 pagos simultáneos desde la misma cuenta ({pagos.Count(r => r.Codigo == "OK-000")} OK)", pagos.All(r => r.Codigo == "OK-000"));
        p.Comprobar("el cliente baja exactamente 10.00", Saldo(CuentaAlanUsd) == origenAntes - 10m);
        p.Comprobar("el comercio sube exactamente 10.00", Saldo(CuentaLosAndes) == comercioAntes + 10m);

        string unico = Generar(losandes, 1, "1.50").Valor("tokenQR") ?? "";
        string clave = Nueva();
        decimal antesMisma = Saldo(CuentaAlanUsd);
        List<Respuesta> mismos = Simultaneas(5, _ => Pagar(alan, unico, CuentaAlanUsd, clave));
        HashSet<string?> referencias = mismos.Select(r => r.Valor("pago", "referencia")).ToHashSet();
        p.Comprobar($"5 envíos con la misma clave: un solo comprobante ({string.Join(",", mismos.Select(r => r.Codigo))})",
            referencias.Count == 1 && !referencias.Contains(null));
        p.Comprobar("un solo débito de 1.50", Saldo(CuentaAlanUsd) == antesMisma - 1.50m);
        p.Comprobar("un solo pago con esa clave", Contar(string.Format(CultureInfo.InvariantCulture,
            "SELECT COUNT(*) AS Value FROM pagos_qr WHERE clave_idempotencia = '{0}'", clave)) == 1);
        p.Comprobar("Cuadre: saldo y contador OK en todas las cuentas", CuentasDescuadradas() == 0);
    }
}
