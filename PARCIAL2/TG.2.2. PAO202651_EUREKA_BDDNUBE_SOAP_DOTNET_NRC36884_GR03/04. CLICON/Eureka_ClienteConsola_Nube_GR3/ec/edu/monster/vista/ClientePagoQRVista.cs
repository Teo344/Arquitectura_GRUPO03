using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.util;

namespace ec.edu.monster.vista;

/// <summary>Registrar y consultar clientes (RF-14, RF-15), solo el administrador.</summary>
public class ClienteVista(ClienteControlador controlador)
{
    private readonly MensajesVista mensajes = new();

    public void Registrar()
    {
        mensajes.MostrarTitulo("REGISTRAR CLIENTE");
        var nuevo = new ClienteDto
        {
            Cedula = EntradaUtil.LeerTextoNoVacio("Cedula (10 digitos)   : "),
            Nombres = EntradaUtil.LeerTextoNoVacio("Nombres               : "),
            ApellidoPaterno = EntradaUtil.LeerTextoNoVacio("Apellido paterno      : "),
            ApellidoMaterno = EntradaUtil.LeerTextoNoVacio("Apellido materno      : "),
            Ciudad = EntradaUtil.LeerTextoNoVacio("Ciudad                : "),
            Direccion = EntradaUtil.LeerTextoNoVacio("Direccion             : "),
            Telefono = Opcional(EntradaUtil.LeerTextoOpcional("Telefono (opcional)   : ")),
            Correo = Opcional(EntradaUtil.LeerTextoOpcional("Correo (opcional)     : ")),
            Usuario = EntradaUtil.LeerTextoNoVacio("Usuario de banca en linea: "),
            Clave = EntradaUtil.LeerClave("Clave (8 o mas)       : ")
        };
        ClienteDto registrado = controlador.Registrar(nuevo);
        mensajes.MostrarExito("Cliente registrado.");
        mensajes.MostrarRecuadro(
        [
            "Codigo  : " + registrado.Codigo, "Cliente : " + $"{registrado.Nombres} {registrado.ApellidoPaterno} {registrado.ApellidoMaterno}",
            "Usuario : " + registrado.Usuario, "Se registra sin cuentas; la cuenta la abre ventanilla."
        ]);
    }

    public void Listar()
    {
        mensajes.MostrarTitulo("CLIENTES");
        List<ClienteDto> clientes = controlador.Listar(EntradaUtil.LeerTextoOpcional("Filtro (codigo, cedula o nombre; Enter = todos): "));
        mensajes.MostrarTabla("{0,-6}  {1,-10}  {2,-34}  {3,-12}  {4,-11}", ["Codigo", "Cedula", "Nombre", "Usuario", "Estado"],
            clientes.Select(c => new object?[] { c.Codigo, c.Cedula, MensajesVista.Corto($"{c.Nombres} {c.ApellidoPaterno} {c.ApellidoMaterno}", 34), c.Usuario ?? "-", c.Estado }));
        mensajes.MostrarMensaje("Clientes: " + clientes.Count);
    }

    public void Detalle()
    {
        mensajes.MostrarTitulo("DETALLE DE CLIENTE");
        ClienteDto c = controlador.Consultar(EntradaUtil.LeerTextoNoVacio("Codigo de cliente (5 digitos): "));
        mensajes.MostrarRecuadro(
        [
            "Codigo   : " + c.Codigo, "Cliente  : " + $"{c.Nombres} {c.ApellidoPaterno} {c.ApellidoMaterno}",
            "Cedula   : " + c.Cedula, "Ciudad   : " + c.Ciudad + " - " + c.Direccion,
            "Contacto : " + (c.Telefono ?? "-") + " / " + (c.Correo ?? "-"), "Usuario  : " + (c.Usuario ?? "-") + " (" + c.Estado + ")"
        ]);
        mensajes.MostrarTabla("{0,-10}  {1,-10}  {2,14}  {3,-10}", ["Cuenta", "Moneda", "Saldo", "Estado"],
            (c.Cuentas ?? []).Select(x => new object?[] { x.Codigo, x.Moneda, MensajesVista.FormatoImporte(x.Saldo), x.Estado }));
    }

    private static string? Opcional(string texto) => texto.Length == 0 ? null : texto;
}

/// <summary>
/// Comercios (RF-16), cobros QR dinámicos (RF-17, RF-20), pago (RF-19), comprobante (RF-21),
/// historial (RF-22) y cobros recibidos (RF-23). El QR se pega como texto (URL o token) y la imagen
/// del cobro se guarda como PNG.
/// </summary>
public class PagoQRVista(PagoQRControlador controlador)
{
    private readonly MensajesVista mensajes = new();

    public void Comercios()
    {
        while (true)
        {
            mensajes.MostrarTitulo("COMERCIOS");
            MostrarComercios(controlador.ListarEstablecimientos());
            mensajes.MostrarMensaje("  1. Registrar comercio   2. Activar   3. Desactivar   0. Volver");
            int opcion = EntradaUtil.LeerEntero("Opcion: ");
            if (opcion == 0)
            {
                return;
            }
            try
            {
                if (opcion == 1)
                {
                    EstablecimientoDto nuevo = controlador.RegistrarEstablecimiento(new EstablecimientoDto
                    {
                        Nombre = EntradaUtil.LeerTextoNoVacio("Nombre                 : "),
                        Ruc = EntradaUtil.LeerTextoNoVacio("RUC (13 digitos, ...001): "),
                        Direccion = EntradaUtil.LeerTextoOpcional("Direccion (opcional)   : "),
                        Correo = EntradaUtil.LeerTextoOpcional("Correo (opcional)      : "),
                        CodigoClienteDueno = EntradaUtil.LeerTextoNoVacio("Cliente dueno (5 dig.) : "),
                        CuentaReceptora = EntradaUtil.LeerTextoNoVacio("Cuenta receptora       : ")
                    });
                    mensajes.MostrarExito($"Comercio {nuevo.Id} registrado ({nuevo.Moneda}).");
                }
                else if (opcion is 2 or 3)
                {
                    EstablecimientoDto e = controlador.CambiarEstado(EntradaUtil.LeerEntero("Id del comercio: "), opcion == 2);
                    mensajes.MostrarExito($"{e.Nombre}: {e.Estado}");
                }
            }
            catch (ErrorServicioModelo ex) when (!ex.RequiereNuevoLogin)
            {
                mensajes.MostrarErrorServicio(ex);
            }
        }
    }

    public void GenerarCobro()
    {
        mensajes.MostrarTitulo("GENERAR COBRO QR");
        List<EstablecimientoDto> comercios = controlador.ListarEstablecimientos();
        if (comercios.Count == 0)
        {
            mensajes.MostrarMensaje("No tiene comercios registrados.");
            return;
        }
        MostrarComercios(comercios);
        long id = EntradaUtil.LeerEntero("Id del comercio      : ");
        decimal importe = EntradaUtil.LeerImporte("Importe              : ");
        string concepto = EntradaUtil.LeerTextoOpcional("Concepto (opcional)  : ");
        int minutos = EntradaUtil.LeerEnteroOpcional("Vigencia en minutos (Enter = 15): ", 15);
        CobroDto cobro = controlador.GenerarCobro(id, importe, concepto.Length == 0 ? null : concepto, minutos);
        mensajes.MostrarExito("Cobro generado: muestre el QR al cliente.");
        MostrarCobro(cobro);
        if (EntradaUtil.LeerConfirmacion("Guardar la imagen del QR como PNG?"))
        {
            GuardarImagenDe(cobro.TokenQR);
        }
    }

    public void GuardarImagen()
    {
        mensajes.MostrarTitulo("GUARDAR IMAGEN DE UN COBRO");
        GuardarImagenDe(EntradaUtil.LeerTextoNoVacio("Token del cobro: "));
    }

    public void CancelarCobro()
    {
        mensajes.MostrarTitulo("CANCELAR COBRO");
        CobroDto cobro = controlador.CancelarCobro(EntradaUtil.LeerTextoNoVacio("Token del cobro: "));
        mensajes.MostrarExito("Cobro " + cobro.Estado + ".");
    }

    /// <summary>
    /// RF-18 y RF-19: se pega el QR, el servidor muestra el comercio y el importe; la clave de
    /// idempotencia se crea al confirmar y se reutiliza si hay que reintentar.
    /// </summary>
    public void Pagar()
    {
        mensajes.MostrarTitulo("PAGAR UN COBRO QR");
        mensajes.MostrarMensaje("Pegue el contenido del QR (la URL .../PagosQR/Resolver/...) o solo su token.");
        CobroDto cobro = controlador.ConsultarCobro(EntradaUtil.LeerTextoNoVacio("QR: "));
        MostrarCobro(cobro);
        if (cobro.Estado != "PENDIENTE")
        {
            mensajes.MostrarError("Este cobro no se puede pagar: esta " + cobro.Estado + ".");
            return;
        }
        List<CuentaDto> activas = (controlador.MisCuentas().Cuentas ?? []).Where(c => c.Estado == "ACTIVO").ToList();
        if (activas.Count == 0)
        {
            mensajes.MostrarError("No tiene cuentas activas para pagar.");
            return;
        }
        mensajes.MostrarMensaje("Sus cuentas activas:");
        foreach (CuentaDto c in activas)
        {
            mensajes.MostrarMensaje($"  {c.Codigo}  {c.Moneda,-8}  saldo {MensajesVista.FormatoImporte(c.Saldo)}");
        }
        string cuenta = EntradaUtil.LeerTextoNoVacio("Cuenta de origen: ");
        string clave = PagoQRControlador.NuevaClaveIdempotencia();
        if (!EntradaUtil.LeerConfirmacion($"Pagar {MensajesVista.FormatoImporte(cobro.Importe)} {cobro.Moneda} a {cobro.NombreEstablecimiento}?"))
        {
            mensajes.MostrarMensaje("Pago cancelado.");
            return;
        }
        while (true)
        {
            try
            {
                MostrarPago(controlador.Pagar(cobro.TokenQR, cuenta, clave), "PAGO REALIZADO");
                return;
            }
            catch (ErrorServicioModelo ex)
            {
                mensajes.MostrarErrorServicio(ex);
                // Sin código = no se supo si llegó al servidor: reintentar con la MISMA clave es seguro
                if (ex.Codigo != null || !EntradaUtil.LeerConfirmacion("Reintentar el mismo pago?"))
                {
                    return;
                }
            }
        }
    }

    public void Historial()
    {
        mensajes.MostrarTitulo("HISTORIAL DE PAGOS");
        TablaPagos(controlador.Historial());
    }

    public void Comprobante()
    {
        mensajes.MostrarTitulo("COMPROBANTE");
        MostrarPago(controlador.ConsultarComprobante(EntradaUtil.LeerTextoNoVacio("Referencia del pago: ")), "COMPROBANTE");
    }

    public void Cobros()
    {
        mensajes.MostrarTitulo("COBROS RECIBIDOS");
        string filtro = EntradaUtil.LeerTextoOpcional("Id del comercio (Enter = todos): ");
        ResumenCobrosDto resumen = controlador.Cobros(long.TryParse(filtro, out long id) ? id : null);
        mensajes.MostrarMensaje($"Pagos recibidos: {resumen.Cantidad}   Total: {MensajesVista.FormatoImporte(resumen.Total)}");
        mensajes.MostrarMensaje("Cobros generados:");
        mensajes.MostrarTabla("{0,-24}  {1,-22}  {2,10}  {3,-10}  {4,-19}", ["Token", "Comercio", "Importe", "Estado", "Vence"],
            resumen.Cobros.Select(c => new object?[] { MensajesVista.Corto(c.TokenQR, 24), MensajesVista.Corto(c.NombreEstablecimiento, 22),
                MensajesVista.FormatoImporte(c.Importe), c.Estado, c.FechaExpiracion }));
        mensajes.MostrarMensaje("Pagos:");
        TablaPagos(resumen.Pagos);
    }

    private void GuardarImagenDe(string tokenQR)
    {
        string ruta = controlador.GuardarImagen(tokenQR, EntradaUtil.LeerTextoOpcional("Carpeta donde guardar (Enter = carpeta actual): "));
        mensajes.MostrarExito("Imagen guardada en " + ruta);
    }

    private void MostrarComercios(List<EstablecimientoDto> comercios) =>
        mensajes.MostrarTabla("{0,3}  {1,-26}  {2,-13}  {3,-6}  {4,-10}  {5,-4}  {6,-9}", ["Id", "Comercio", "RUC", "Dueno", "Cuenta", "Mon.", "Estado"],
            comercios.Select(e => new object?[] { e.Id, MensajesVista.Corto(e.Nombre, 26), e.Ruc, e.CodigoClienteDueno, e.CuentaReceptora, e.Moneda, e.Estado }));

    private void MostrarCobro(CobroDto c)
    {
        mensajes.MostrarRecuadro(
        [
            "Comercio : " + c.NombreEstablecimiento, $"Importe  : {MensajesVista.FormatoImporte(c.Importe)} {c.Moneda}",
            "Concepto : " + (c.Concepto ?? "-"), "Vence    : " + c.FechaExpiracion.Replace('T', ' '), "Estado   : " + c.Estado,
            "Token    : " + c.TokenQR
        ]);
        // Fuera del recuadro, que recorta las líneas largas: la URL se tiene que poder copiar entera
        mensajes.MostrarMensaje("QR: " + c.Contenido);
    }

    private void MostrarPago(PagoDto p, string titulo)
    {
        mensajes.MostrarExito(titulo);
        mensajes.MostrarRecuadro(
        [
            "Referencia : " + p.Referencia, "Fecha      : " + p.FechaPago.Replace('T', ' '), "Pagado por : " + p.Cliente,
            "Comercio   : " + p.NombreEstablecimiento, $"Importe    : {MensajesVista.FormatoImporte(p.Importe)} {p.Moneda}",
            $"Cuentas    : {p.CuentaOrigen} -> {p.CuentaDestino}", "Estado     : " + p.Estado
        ]);
    }

    private void TablaPagos(List<PagoDto> pagos)
    {
        if (pagos.Count == 0)
        {
            mensajes.MostrarMensaje("No hay pagos.");
            return;
        }
        mensajes.MostrarTabla("{0,-19}  {1,-36}  {2,-22}  {3,12}", ["Fecha", "Referencia", "Comercio", "Importe"],
            pagos.Select(p => new object?[] { p.FechaPago.Replace('T', ' '), p.Referencia, MensajesVista.Corto(p.NombreEstablecimiento, 22),
                p.Moneda + " " + MensajesVista.FormatoImporte(p.Importe) }));
    }
}
