using EurekaNube.Nucleo.Datos;
using Microsoft.EntityFrameworkCore;
using static EurekaNube.Pruebas.ClienteSoapPrueba;

namespace EurekaNube.Pruebas;

/// <summary>Roles, permisos (AUTH-005 e IDOR), clientes y comercios contra el servidor SOAP.</summary>
public static class PruebasV2
{
    /// <summary>Referencia de un pago de María a La Ronda (script 06).</summary>
    public const string PagoDeMaria = "b2b2b2b2-0000-4000-8000-000000000001";

    public static void LoginRoles(ClienteSoapPrueba p)
    {
        Respuesta admin = Login("EMPLEADO", "ADMIN");
        p.Esperar("ADMIN entra", "OK-000", admin);
        p.Comprobar("rol ADMINISTRADOR", admin.Valor("rol") == "ADMINISTRADOR");
        Respuesta cajero = Login("EMPLEADO", "MONSTER");
        p.Comprobar("MONSTER entra con rol CAJERO", cajero.Codigo == "OK-000" && cajero.Valor("rol") == "CAJERO"
            && cajero.Valor("codigoCliente") == null);
        Respuesta juan = Login("CLIENTE", "juanperez");
        p.Esperar("juanperez entra", "OK-000", juan);
        p.Comprobar("rol CLIENTE, cliente 00023, empleado 9999 (Internet)", juan.Valor("rol") == "CLIENTE"
            && juan.Valor("codigoCliente") == "00023" && juan.Valor("codigoEmpleado") == "9999");
        p.Esperar("usuario de cliente en mayúsculas (JUANPEREZ)", "OK-000", Login("CLIENTE", "JUANPEREZ"));
        p.Esperar("tipo inválido", "DATA-001", Login("GERENTE", "juanperez"));
        p.Esperar("cliente con clave incorrecta", "AUTH-001", Login("CLIENTE", "juanperez", "otra"));
        p.Esperar("cliente inexistente (mismo mensaje)", "AUTH-001", Login("CLIENTE", "nadie"));
        p.Esperar("credenciales de cliente con tipo EMPLEADO", "AUTH-001", Login("EMPLEADO", "juanperez"));
        p.Esperar("usuario de cliente inactivo (pedro)", "AUTH-002", Login("CLIENTE", "pedro"));
        for (int i = 1; i <= 5; i++)
        {
            Login("CLIENTE", "edgar", "mala" + i);
        }
        p.Esperar("6.º intento de edgar, aunque la clave sea correcta", "AUTH-004", Login("CLIENTE", "edgar"));
        p.Comprobar("edgar queda bloqueado en la base (bloqueado_hasta)", Transacciones.Consultar(ctx =>
            ctx.UsuarioCliente.AsNoTracking().Single(u => u.Username == "edgar").BloqueadoHasta) > DateTime.Now);
        p.Comprobar("juanperez guarda su último acceso", Transacciones.Consultar(ctx =>
            ctx.UsuarioCliente.AsNoTracking().Single(u => u.Username == "juanperez").UltimoAcceso) != null);
    }

    public static void Permisos(ClienteSoapPrueba p)
    {
        string? juan = Token("CLIENTE", "juanperez");
        string? alan = Token("CLIENTE", "alan");
        string? cajero = Token("EMPLEADO", "MONSTER");
        string? admin = Token("EMPLEADO", "ADMIN");
        p.Comprobar("los cuatro inician sesión", juan != null && alan != null && cajero != null && admin != null);

        Console.WriteLine("-- Cliente --");
        p.Esperar("depositar", "AUTH-005", Enviar("TransaccionWS", "depositar", juan, P("cuenta", "00400001") + P("importe", 10)));
        p.Esperar("retirar", "AUTH-005", Enviar("TransaccionWS", "retirar", juan, P("cuenta", "00400001") + P("importe", 10)));
        p.Esperar("su cuenta 00400001", "OK-000", Enviar("CuentaWS", "consultarCuenta", juan, P("cuenta", "00400001")));
        p.Esperar("la cuenta ajena 00100001 (IDOR)", "CTA-001", Enviar("CuentaWS", "consultarCuenta", juan, P("cuenta", "00100001")));
        p.Esperar("movimientos de la cuenta ajena", "CTA-001", Enviar("CuentaWS", "consultarMovimientos", juan, P("cuenta", "00100001")));
        p.Esperar("transferir desde una cuenta ajena", "CTA-001", Enviar("TransaccionWS", "transferir", juan,
            P("cuentaOrigen", "00100002") + P("cuentaDestino", "00400001") + P("importe", 5)));
        p.Esperar("transferir entre sus cuentas", "OK-000", Enviar("TransaccionWS", "transferir", juan,
            P("cuentaOrigen", "00400001") + P("cuentaDestino", "00400002") + P("importe", 5)));
        Respuesta mias = Enviar("CuentaWS", "listarMisCuentas", juan);
        p.Comprobar("mis cuentas: 4 (incluida la cancelada) y totales en PEN y USD", mias.Hijos("cuentas") == 4
            && mias.Hijos("totales") == 2 && mias.Contiene("<moneda>PEN</moneda>") && mias.Contiene("<moneda>USD</moneda>"));
        p.Esperar("listar clientes (es del administrador)", "AUTH-005", Enviar("ClienteWS", "listarClientes", juan));
        p.Esperar("generar un cobro en un comercio ajeno (La Ronda)", "CTA-001", Enviar("PagoQRWS", "generarCobro", juan,
            P("idEstablecimiento", 3) + P("importe", 5)));
        p.Esperar("comprobante de otro cliente (IDOR)", "CTA-001", Enviar("PagoQRWS", "consultarComprobante", alan, P("referencia", PagoDeMaria)));
        p.Comprobar("un cliente sin comercios ve 0 comercios", Enviar("PagoQRWS", "listarEstablecimientos", juan).Hijos("establecimientos") == 0);
        Respuesta mios = Enviar("PagoQRWS", "listarEstablecimientos", Token("CLIENTE", "laronda"));
        p.Comprobar("laronda ve solo su comercio", mios.Hijos("establecimientos") == 1 && mios.Contiene("La Ronda"));
        p.Esperar("el dueño de La Ronda ve el comprobante de su cobro", "OK-000",
            Enviar("PagoQRWS", "consultarComprobante", Token("CLIENTE", "laronda"), P("referencia", PagoDeMaria)));

        Console.WriteLine("-- Cajero --");
        p.Esperar("depositar en cualquier cuenta", "OK-000", Enviar("TransaccionWS", "depositar", cajero, P("cuenta", "00400001") + P("importe", 10)));
        p.Esperar("consultar cualquier cuenta", "OK-000", Enviar("CuentaWS", "consultarCuenta", cajero, P("cuenta", "00400001")));
        p.Esperar("mis cuentas (es del cliente)", "AUTH-005", Enviar("CuentaWS", "listarMisCuentas", cajero));
        p.Esperar("saldos convertidos (es del cliente)", "AUTH-005", Enviar("ConversionWS", "convertirSaldos", cajero, P("monedaDestino", "EUR")));
        p.Esperar("consultar un cobro (pagar es del cliente)", "AUTH-005", Enviar("PagoQRWS", "consultarCobro", cajero, P("contenido", "COBRO-PRUEBA-PENDIENTE")));
        p.Esperar("comercios (son del administrador)", "AUTH-005", Enviar("PagoQRWS", "listarEstablecimientos", cajero));
        p.Esperar("cobros recibidos", "AUTH-005", Enviar("PagoQRWS", "cobrosRecibidos", cajero));
        p.Esperar("registrar clientes", "AUTH-005", Enviar("ClienteWS", "listarClientes", cajero));

        Console.WriteLine("-- Administrador --");
        p.Esperar("depositar (solo ventanilla)", "AUTH-005", Enviar("TransaccionWS", "depositar", admin, P("cuenta", "00400001") + P("importe", 10)));
        p.Esperar("transferir (cajero o cliente)", "AUTH-005", Enviar("TransaccionWS", "transferir", admin,
            P("cuentaOrigen", "00400001") + P("cuentaDestino", "00400002") + P("importe", 1)));
        p.Esperar("consultar cualquier cuenta", "OK-000", Enviar("CuentaWS", "consultarCuenta", admin, P("cuenta", "00100001")));
        p.Esperar("ver cualquier comprobante", "OK-000", Enviar("PagoQRWS", "consultarComprobante", admin, P("referencia", PagoDeMaria)));
        Respuesta todos = Enviar("PagoQRWS", "listarEstablecimientos", admin);
        p.Comprobar("ve los 3 comercios (o más)", todos.Codigo == "OK-000" && todos.Hijos("establecimientos") >= 3);
        p.Esperar("listar clientes", "OK-000", Enviar("ClienteWS", "listarClientes", admin));

        Console.WriteLine("-- Sin sesión --");
        p.Esperar("cualquier operación nueva sin token", "AUTH-003", Enviar("AgenciaWS", "listarAgencias", null));
    }

    public static void Clientes(ClienteSoapPrueba p)
    {
        string? admin = Token("EMPLEADO", "ADMIN");
        string cedula = CedulaAleatoria();
        string usuario = "cli" + Random.Shared.Next(100000, 999999);
        string cliente(string ced, string usr, string correo = "nuevo@correo.ec", string telefono = "0991112233") =>
            "<cliente>" + P("cedula", ced) + P("nombres", "Ana Lucía") + P("apellidoPaterno", "Torres") + P("apellidoMaterno", "Vega")
            + P("ciudad", "Quito") + P("direccion", "Av. Patria y 6 de Diciembre") + P("telefono", telefono) + P("correo", correo)
            + P("usuario", usr) + P("clave", "Segura2026") + "</cliente>";

        Respuesta nuevo = Enviar("ClienteWS", "registrarCliente", admin, cliente(cedula, usuario));
        p.Esperar($"registrar a Ana Torres (cédula {cedula}, usuario {usuario})", "OK-000", nuevo);
        string? codigo = nuevo.Valor("cliente", "codigo");
        p.Comprobar($"recibe el código {codigo}, sin cuentas y sin devolver la clave", codigo?.Length == 5
            && nuevo.Hijos("cuentas") == 0 && !nuevo.Contiene("Segura2026"));
        p.Esperar("cédula con dígito verificador errado", "CLI-001", Enviar("ClienteWS", "registrarCliente", admin,
            cliente(cedula[..9] + ((cedula[9] - '0' + 1) % 10), usuario + "x")));
        p.Esperar("correo inválido", "CLI-001", Enviar("ClienteWS", "registrarCliente", admin, cliente(CedulaAleatoria(), usuario + "y", "malo")));
        p.Esperar("teléfono inválido", "CLI-001", Enviar("ClienteWS", "registrarCliente", admin,
            cliente(CedulaAleatoria(), usuario + "z", telefono: "12ab")));
        p.Esperar("la misma cédula otra vez", "CLI-002", Enviar("ClienteWS", "registrarCliente", admin, cliente(cedula, usuario + "w")));
        p.Esperar("el mismo usuario otra vez", "CLI-002", Enviar("ClienteWS", "registrarCliente", admin, cliente(CedulaAleatoria(), usuario)));
        p.Esperar("sin datos", "DATA-001", Enviar("ClienteWS", "registrarCliente", admin, "<cliente/>"));
        p.Comprobar("listar con filtro por cédula encuentra uno", Enviar("ClienteWS", "listarClientes", admin, P("filtro", cedula)).Hijos("clientes") == 1);
        Respuesta detalle = Enviar("ClienteWS", "consultarCliente", admin, P("codigo", codigo));
        p.Comprobar("el detalle trae nombres, usuario y estado ACTIVO", detalle.Codigo == "OK-000"
            && detalle.Valor("cliente", "nombres") == "ANA LUCÍA" && detalle.Valor("cliente", "usuario") == usuario
            && detalle.Valor("cliente", "estado") == "ACTIVO");
        Respuesta juan = Enviar("ClienteWS", "consultarCliente", admin, P("codigo", "00023"));
        p.Comprobar("el detalle de 00023 trae sus 4 cuentas", juan.Hijos("cuentas") == 4);
        p.Esperar("cliente inexistente", "CTA-001", Enviar("ClienteWS", "consultarCliente", admin, P("codigo", "99999")));
        string? token = Token("CLIENTE", usuario, "Segura2026");
        p.Comprobar("el cliente nuevo inicia sesión en la banca en línea", token != null);
        p.Comprobar("y todavía no tiene cuentas", Enviar("CuentaWS", "listarMisCuentas", token).Hijos("cuentas") == 0);
    }

    /// <summary>Una vez por base cargada: la cuenta 00400002 de juanperez queda como cuenta receptora.</summary>
    public static void Comercios(ClienteSoapPrueba p)
    {
        string? admin = Token("EMPLEADO", "ADMIN");
        bool yaExiste = Transacciones.Consultar(ctx => ctx.Establecimientos.Any(e => e.CuentaReceptora == "00400002"));
        string ruc = "17" + Random.Shared.NextInt64(10000000, 99999999) + "001";
        string comercio(string cuenta, string dueno, string r) => "<establecimiento>" + P("nombre", "Panadería Don Juan") + P("ruc", r)
            + P("direccion", "Av. 10 de Agosto N25-14") + P("correo", "pan@donjuan.example") + P("codigoClienteDueno", dueno)
            + P("cuentaReceptora", cuenta) + "</establecimiento>";
        Respuesta nuevo = Enviar("PagoQRWS", "registrarEstablecimiento", admin, comercio("00400002", "00023", ruc));
        p.Esperar("registrar Panadería Don Juan con la cuenta USD 00400002" + (yaExiste ? " (ya registrada antes)" : ""),
            yaExiste ? "DATA-001" : "OK-000", nuevo);
        p.Esperar("la misma cuenta receptora otra vez", "DATA-001", Enviar("PagoQRWS", "registrarEstablecimiento", admin,
            comercio("00400002", "00023", "17" + Random.Shared.NextInt64(10000000, 99999999) + "001")));
        p.Esperar("una cuenta que no es del dueño", "CTA-001", Enviar("PagoQRWS", "registrarEstablecimiento", admin, comercio("00100001", "00023", ruc)));
        p.Esperar("la cuenta cancelada del dueño", "CTA-002", Enviar("PagoQRWS", "registrarEstablecimiento", admin, comercio("00400004", "00023", ruc)));
        p.Esperar("RUC inválido", "DATA-001", Enviar("PagoQRWS", "registrarEstablecimiento", admin, comercio("00400003", "00023", "123")));
        long id = Transacciones.Consultar(ctx => ctx.Establecimientos.Single(e => e.CuentaReceptora == "00400002").IdEstablecimiento);
        string? juan = Token("CLIENTE", "juanperez");
        Respuesta suyos = Enviar("PagoQRWS", "listarEstablecimientos", juan);
        p.Comprobar("juanperez ahora ve su comercio en USD", suyos.Hijos("establecimientos") == 1 && suyos.Valor("establecimiento", "moneda") == "USD");
        p.Esperar("desactivar el comercio", "OK-000", Enviar("PagoQRWS", "cambiarEstadoEstablecimiento", admin, P("id", id) + P("estado", "INACTIVO")));
        p.Esperar("el dueño no genera cobros con el comercio inactivo", "QR-003", Enviar("PagoQRWS", "generarCobro", juan,
            P("idEstablecimiento", id) + P("importe", "3.50")));
        p.Esperar("activarlo otra vez", "OK-000", Enviar("PagoQRWS", "cambiarEstadoEstablecimiento", admin, P("id", id) + P("estado", "ACTIVO")));
        p.Esperar("estado inválido", "DATA-001", Enviar("PagoQRWS", "cambiarEstadoEstablecimiento", admin, P("id", id) + P("estado", "CERRADO")));
        p.Esperar("el dueño genera un cobro en su comercio", "OK-000", Enviar("PagoQRWS", "generarCobro", juan,
            P("idEstablecimiento", id) + P("importe", "3.50") + P("concepto", "Pan") + P("minutosVigencia", 5)));
        p.Esperar("un cliente no registra comercios", "AUTH-005", Enviar("PagoQRWS", "registrarEstablecimiento", juan, comercio("00400003", "00023", ruc)));
    }

    /// <summary>Cédula ecuatoriana válida (provincia 17, Pichincha) con su dígito verificador.</summary>
    public static string CedulaAleatoria()
    {
        string base9 = "17" + Random.Shared.Next(0, 6) + Random.Shared.Next(0, 1_000_000).ToString("D6");
        int suma = 0;
        for (int i = 0; i < 9; i++)
        {
            int valor = (base9[i] - '0') * (i % 2 == 0 ? 2 : 1);
            suma += valor > 9 ? valor - 9 : valor;
        }
        return base9 + (10 - suma % 10) % 10;
    }
}
