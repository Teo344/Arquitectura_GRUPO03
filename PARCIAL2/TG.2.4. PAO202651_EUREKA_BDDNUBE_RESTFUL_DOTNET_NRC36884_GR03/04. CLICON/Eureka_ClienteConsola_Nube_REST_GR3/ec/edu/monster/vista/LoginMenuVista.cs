using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.util;

namespace ec.edu.monster.vista;

/// <summary>Inicio de sesión con selector Empleado / Cliente (RF-01) y cierre (RF-02).</summary>
public class LoginVista(string? url = null)
{
    private readonly MensajesVista mensajes = new();

    public void Iniciar()
    {
        MensajeBienvenida();
        LoginControlador controlador;
        try
        {
            controlador = new LoginControlador(url);
        }
        catch (ArgumentException ex)
        {
            mensajes.MostrarError(ex.Message);
            mensajes.MostrarMensaje("Revise Servidor:Url en appsettings.json (por ejemplo http://localhost:8197/api)");
            return;
        }
        mensajes.MostrarMensaje("  Servidor REST: " + controlador.EndpointActivo);

        while (true)
        {
            mensajes.MostrarTitulo("INICIO DE SESION");
            mensajes.MostrarMensaje("  1. Empleado (administrador o cajero)    2. Cliente (banca en linea)    0. Salir");
            int opcion = EntradaUtil.LeerEntero("  Tipo    : ");
            if (opcion == 0)
            {
                mensajes.MostrarMensaje("Gracias por usar EurekaBank.");
                return;
            }
            if (opcion != 1 && opcion != 2)
            {
                mensajes.MostrarError("Opcion no valida.");
                continue;
            }
            TipoUsuario tipo = opcion == 2 ? TipoUsuario.Cliente : TipoUsuario.Empleado;
            string usuario = EntradaUtil.LeerTextoNoVacio("  Usuario : ");
            string clave = EntradaUtil.LeerClave("  Clave   : ");
            try
            {
                SesionModelo sesion = controlador.Autenticar(tipo, usuario, clave);
                MostrarSesion(sesion);
                bool volverAlLogin = new MenuVista(controlador).EjecutarMenu();
                CerrarSesion(controlador);
                if (!volverAlLogin)
                {
                    mensajes.MostrarMensaje("Sesion finalizada. Gracias por usar EurekaBank.");
                    return;
                }
                mensajes.MostrarMensaje("Sesion cerrada. Ingrese sus credenciales para continuar.");
            }
            catch (ErrorServicioModelo ex)
            {
                mensajes.MostrarErrorServicio(ex);
            }
            catch (ArgumentException ex)
            {
                mensajes.MostrarError(ex.Message);
            }
        }
    }

    private void CerrarSesion(LoginControlador controlador)
    {
        try
        {
            controlador.CerrarSesion();
        }
        catch (ErrorServicioModelo ex)
        {
            mensajes.MostrarErrorServicio(ex);
        }
    }

    private void MostrarSesion(SesionModelo sesion)
    {
        Console.WriteLine();
        mensajes.MostrarExito("Inicio de sesion exitoso.");
        var lineas = new List<string> { "Bienvenido(a), " + sesion.Nombre, "Rol      : " + sesion.Rol };
        lineas.Add(sesion.EsCliente ? "Cliente  : " + sesion.CodigoCliente : "Sucursal : " + sesion.CodigoSucursal + " - " + sesion.Sucursal);
        lineas.Add("Sesion activa hasta las " + sesion.ExpiraEn.ToLocalTime().ToString("HH:mm") + " (se renueva con cada operacion)");
        mensajes.MostrarRecuadro(lineas);
    }

    public void MensajeBienvenida()
    {
        mensajes.MostrarBanner(
"""
+------------------------------------------------------------+
|                                                            |
|   _____   _   _   ____    _____   _  __     _              |
|  | ____| | | | | |  _ \  | ____| | |/ /    / \             |
|  |  _|   | | | | | |_) | |  _|   | ' /    / _ \            |
|  | |___  | |_| | |  _ <  | |___  | . \   / ___ \           |
|  |_____|  \___/  |_| \_\ |_____| |_|\_\ /_/   \_\  BANK    |
|                                                            |
|  v2 - BD en la nube (AWS)  Consola REST .NET  GR03 (36884) |
+------------------------------------------------------------+
""");
    }
}

/// <summary>Menú según el rol que devuelve el servidor (el mismo que el escritorio, en texto).</summary>
public class MenuVista
{
    private readonly MensajesVista mensajes = new();
    private readonly LoginControlador login;
    private readonly CuentaVista cuentas;
    private readonly ConversionVista conversion;
    private readonly AgenciaVista agencias;
    private readonly ClienteVista clientes;
    private readonly PagoQRVista pagos;

    public MenuVista(LoginControlador login)
    {
        this.login = login;
        cuentas = new CuentaVista(login.CrearControladorCuenta(), login.CrearControladorTransaccion());
        conversion = new ConversionVista(login.CrearControladorConversion());
        agencias = new AgenciaVista(login.CrearControladorAgencia());
        clientes = new ClienteVista(login.CrearControladorCliente());
        pagos = new PagoQRVista(login.CrearControladorPagoQR());
    }

    /// <summary>true para volver al login; false para salir del programa.</summary>
    public bool EjecutarMenu()
    {
        while (true)
        {
            SesionModelo? sesion = login.Sesion;
            if (sesion == null)
            {
                return true;
            }
            (string titulo, string[] opciones, Dictionary<int, Action> acciones, int cerrar) = sesion.Rol switch
            {
                "ADMINISTRADOR" => MenuAdministrador(sesion),
                "CAJERO" => MenuCajero(sesion),
                _ => MenuCliente(sesion)
            };
            mensajes.MostrarTitulo(titulo);
            foreach (string opcion in opciones)
            {
                mensajes.MostrarMensaje(opcion);
            }
            int elegida = EntradaUtil.LeerEntero("Seleccione una opcion: ");
            if (elegida == cerrar)
            {
                return true;
            }
            if (elegida == 0)
            {
                return false;
            }
            if (!acciones.TryGetValue(elegida, out Action? accion))
            {
                mensajes.MostrarError("Opcion no valida. Intente nuevamente.");
                continue;
            }
            try
            {
                accion();
            }
            catch (ErrorServicioModelo ex)
            {
                mensajes.MostrarErrorServicio(ex);
                if (ex.RequiereNuevoLogin)
                {
                    return true;
                }
            }
            catch (ArgumentException ex)
            {
                mensajes.MostrarError(ex.Message);
            }
        }
    }

    private (string, string[], Dictionary<int, Action>, int) MenuCajero(SesionModelo s) => (
        "VENTANILLA  |  " + s.Nombre + "  |  Sucursal " + s.Sucursal,
        [
            "  Cuentas", "     1. Consultar cuenta            2. Consultar movimientos",
            "  Transacciones", "     3. Deposito    4. Retiro    5. Transferencia",
            "  Servicios", "     6. Convertir moneda            7. Agencias, ruta y agencia mas conveniente",
            "  Sesion", "     8. Cerrar sesion               0. Salir"
        ],
        new Dictionary<int, Action>
        {
            [1] = cuentas.ConsultarCuenta, [2] = cuentas.ConsultarMovimientos, [3] = cuentas.Depositar,
            [4] = cuentas.Retirar, [5] = cuentas.Transferir, [6] = conversion.Convertir, [7] = agencias.Agencias
        },
        8);

    private (string, string[], Dictionary<int, Action>, int) MenuAdministrador(SesionModelo s) => (
        "ADMINISTRACION  |  " + s.Nombre,
        [
            "  Clientes", "     1. Registrar cliente           2. Listar clientes          3. Detalle de un cliente",
            "  Comercios y cobros QR", "     4. Comercios (listar, registrar, activar/desactivar)",
            "     5. Generar cobro QR            6. Cancelar cobro           7. Guardar imagen de un cobro",
            "     8. Cobros y pagos de todos los comercios    9. Ver un comprobante",
            "  Servicios", "    10. Consultar cuenta            11. Convertir moneda        12. Agencias",
            "  Sesion", "    13. Cerrar sesion               0. Salir"
        ],
        new Dictionary<int, Action>
        {
            [1] = clientes.Registrar, [2] = clientes.Listar, [3] = clientes.Detalle, [4] = pagos.Comercios,
            [5] = pagos.GenerarCobro, [6] = pagos.CancelarCobro, [7] = pagos.GuardarImagen, [8] = pagos.Cobros,
            [9] = pagos.Comprobante, [10] = cuentas.ConsultarCuenta, [11] = conversion.Convertir, [12] = agencias.Agencias
        },
        13);

    private (string, string[], Dictionary<int, Action>, int) MenuCliente(SesionModelo s) => (
        "BANCA EN LINEA  |  " + s.Nombre + "  |  Cliente " + s.CodigoCliente,
        [
            "  Mis cuentas", "     1. Mis cuentas y saldos        2. Movimientos de una cuenta",
            "     3. Transferir desde una cuenta propia",
            "  Servicios", "     4. Convertir moneda            5. Mis saldos en otra moneda",
            "     6. Agencias, ruta y agencia mas conveniente",
            "  Pagos con QR", "     7. Pagar un cobro QR           8. Historial de pagos       9. Ver un comprobante",
            "  Mi comercio (si tiene)", "    10. Generar cobro QR (y guardar su imagen)   11. Cancelar cobro   12. Cobros recibidos",
            "  Sesion", "    13. Cerrar sesion               0. Salir"
        ],
        new Dictionary<int, Action>
        {
            [1] = cuentas.MisCuentas, [2] = cuentas.ConsultarMovimientos, [3] = cuentas.Transferir, [4] = conversion.Convertir,
            [5] = conversion.SaldosConvertidos, [6] = agencias.Agencias, [7] = pagos.Pagar, [8] = pagos.Historial,
            [9] = pagos.Comprobante, [10] = pagos.GenerarCobro, [11] = pagos.CancelarCobro, [12] = pagos.Cobros
        },
        13);
}
