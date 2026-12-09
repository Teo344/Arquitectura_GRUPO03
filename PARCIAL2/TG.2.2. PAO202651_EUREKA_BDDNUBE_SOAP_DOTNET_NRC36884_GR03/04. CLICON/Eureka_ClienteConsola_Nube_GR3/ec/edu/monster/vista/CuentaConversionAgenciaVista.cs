using System.Globalization;
using ec.edu.monster.controlador;
using ec.edu.monster.modelo;
using ec.edu.monster.util;

namespace ec.edu.monster.vista;

/// <summary>Cuentas (RF-03, RF-04, RF-08) y transacciones (RF-05 a RF-07).</summary>
public class CuentaVista(CuentaControlador cuentas, TransaccionControlador transacciones)
{
    private readonly MensajesVista mensajes = new();

    public void ConsultarCuenta()
    {
        mensajes.MostrarTitulo("CONSULTAR CUENTA");
        CuentaDto cuenta = cuentas.ConsultarCuenta(EntradaUtil.LeerTextoNoVacio("Numero de cuenta (8 digitos): "));
        mensajes.MostrarRecuadro(
        [
            "Cuenta           : " + cuenta.Codigo, "Titular          : " + cuenta.Titular,
            "Moneda           : " + cuenta.Moneda, "Saldo            : " + MensajesVista.FormatoImporte(cuenta.Saldo),
            "Estado           : " + cuenta.Estado, "Sucursal         : " + cuenta.Sucursal,
            "Fecha de creacion: " + cuenta.FechaCreacion
        ]);
    }

    public void ConsultarMovimientos()
    {
        mensajes.MostrarTitulo("CONSULTAR MOVIMIENTOS");
        List<MovimientoDto> movimientos = cuentas.ConsultarMovimientos(EntradaUtil.LeerTextoNoVacio("Numero de cuenta (8 digitos): "));
        if (movimientos.Count == 0)
        {
            mensajes.MostrarMensaje("La cuenta no registra movimientos.");
            return;
        }
        mensajes.MostrarTabla("{0,4}  {1,-10}  {2,-22}  {3,-8}  {4,14}  {5,-9}",
            ["N.", "Fecha", "Tipo", "Accion", "Importe", "Cta. ref."],
            movimientos.Select(m => new object?[] { m.Numero, m.Fecha, m.Tipo, m.Accion, MensajesVista.FormatoImporte(m.Importe), m.CuentaReferencia ?? "" }));
        mensajes.MostrarMensaje("Total de movimientos: " + movimientos.Count);
    }

    /// <summary>RF-08 (cliente): sus cuentas y el total por moneda de las activas.</summary>
    public void MisCuentas()
    {
        mensajes.MostrarTitulo("MIS CUENTAS");
        RespuestaDto mias = cuentas.ListarMisCuentas();
        List<CuentaDto> lista = mias.Cuentas ?? [];
        if (lista.Count == 0)
        {
            mensajes.MostrarMensaje("No tiene cuentas registradas.");
            return;
        }
        mensajes.MostrarTabla("{0,-10}  {1,-10}  {2,14}  {3,-10}  {4,-12}", ["Cuenta", "Moneda", "Saldo", "Estado", "Sucursal"],
            lista.Select(c => new object?[] { c.Codigo, c.Moneda, MensajesVista.FormatoImporte(c.Saldo), c.Estado, c.Sucursal }));
        foreach (TotalMonedaDto total in mias.Totales ?? [])
        {
            mensajes.MostrarMensaje($"Total en {total.Moneda} (cuentas activas): {MensajesVista.FormatoImporte(total.Total)}");
        }
    }

    public void Depositar() => Transaccion("DEPOSITO", false, (c, _, i) => transacciones.Depositar(c, i));

    public void Retirar() => Transaccion("RETIRO", false, (c, _, i) => transacciones.Retirar(c, i));

    public void Transferir() => Transaccion("TRANSFERENCIA", true, transacciones.Transferir);

    private void Transaccion(string titulo, bool conDestino, Func<string, string, decimal, RespuestaDto> ejecutar)
    {
        mensajes.MostrarTitulo(titulo);
        string cuenta = EntradaUtil.LeerTextoNoVacio(conDestino ? "Cuenta de origen : " : "Cuenta           : ");
        string destino = conDestino ? EntradaUtil.LeerTextoNoVacio("Cuenta de destino: ") : "";
        decimal importe = EntradaUtil.LeerImporte("Importe          : ");
        if (!EntradaUtil.LeerConfirmacion($"Confirmar {titulo.ToLowerInvariant()} de {MensajesVista.FormatoImporte(importe)}?"))
        {
            mensajes.MostrarMensaje("Operacion cancelada.");
            return;
        }
        RespuestaDto r = ejecutar(cuenta, destino, importe);
        mensajes.MostrarExito(r.Mensaje ?? "Operacion registrada");
        var lineas = new List<string> { "Nuevo saldo      : " + MensajesVista.FormatoImporte(r.NuevoSaldo), "Movimiento N.    : " + r.NumeroMovimiento };
        if (r.NumeroMovimientoDestino != null)
        {
            lineas.Add("Movimiento destino: " + r.NumeroMovimientoDestino);
        }
        mensajes.MostrarRecuadro(lineas);
    }
}

/// <summary>Conversión de monedas (RF-09) y saldos en otra moneda (RF-10); la tasa la obtiene el servidor.</summary>
public class ConversionVista(ConversionControlador controlador)
{
    private readonly MensajesVista mensajes = new();

    public void Convertir()
    {
        mensajes.MostrarTitulo("CONVERTIR MONEDA (Frankfurter, en el servidor)");
        decimal importe = EntradaUtil.LeerImporte("Importe        : ");
        string origen = EntradaUtil.LeerTextoNoVacio("Moneda origen  (USD, EUR, PEN...): ");
        string destino = EntradaUtil.LeerTextoNoVacio("Moneda destino : ");
        ConversionDto c = controlador.Convertir(importe, origen, destino);
        mensajes.MostrarRecuadro(
        [
            $"{MensajesVista.FormatoImporte(c.Importe)} {c.MonedaOrigen} = {MensajesVista.FormatoImporte(c.ImporteConvertido)} {c.MonedaDestino}",
            "Tasa           : " + c.Tasa.ToString(CultureInfo.InvariantCulture) + " del " + c.FechaTasa,
            "Fuente         : " + c.Proveedor + (c.DesdeCache ? " (en cache)" : "")
        ]);
        if (c.Advertencia != null)
        {
            mensajes.MostrarAdvertencia(c.Advertencia);
        }
    }

    public void SaldosConvertidos()
    {
        mensajes.MostrarTitulo("MIS SALDOS EN OTRA MONEDA");
        RespuestaDto r = controlador.ConvertirSaldos(EntradaUtil.LeerTextoNoVacio("Moneda destino (USD, EUR, PEN...): "));
        mensajes.MostrarTabla("{0,-10}  {1,-6}  {2,14}  {3,14}  {4,10}", ["Cuenta", "Moneda", "Saldo", "Convertido", "Tasa"],
            (r.SaldosConvertidos ?? []).Select(s => new object?[]
            {
                s.Cuenta, s.Moneda, MensajesVista.FormatoImporte(s.Saldo), MensajesVista.FormatoImporte(s.SaldoConvertido),
                s.Tasa?.ToString("0.####", CultureInfo.InvariantCulture) ?? "-"
            }));
        mensajes.MostrarMensaje("Total convertido: " + MensajesVista.FormatoImporte(r.TotalConvertido));
        if (r.Advertencia != null)
        {
            mensajes.MostrarAdvertencia(r.Advertencia);
        }
    }
}

/// <summary>Agencias (RF-11), ruta con pasos (RF-12) y agencia más conveniente (RF-13); OSRM lo llama el servidor.</summary>
public class AgenciaVista(AgenciaControlador controlador)
{
    private readonly MensajesVista mensajes = new();

    public void Agencias()
    {
        mensajes.MostrarTitulo("AGENCIAS EUREKABANK EN QUITO");
        List<AgenciaDto> agencias = controlador.ListarAgencias();
        mensajes.MostrarTabla("{0,-7}  {1,-30}  {2,-36}  {3,-24}", ["Codigo", "Agencia", "Direccion", "Horario"],
            agencias.Select(a => new object?[] { a.Codigo, MensajesVista.Corto(a.Nombre, 30), MensajesVista.Corto(a.Direccion, 36), MensajesVista.Corto(a.Horario, 24) }));
        mensajes.MostrarMensaje("  1. Ruta a una agencia    2. Agencia mas conveniente desde mi ubicacion    0. Volver");
        switch (EntradaUtil.LeerEntero("Opcion: "))
        {
            case 1: Ruta(); break;
            case 2: MasConveniente(); break;
        }
    }

    private void Ruta()
    {
        string codigo = EntradaUtil.LeerTextoNoVacio("Codigo de la agencia (por ejemplo AGE001): ");
        (decimal lat, decimal lon) = Origen();
        mensajes.MostrarMensaje("Calculando la ruta en el servidor (OSRM)...");
        RutaDto ruta = controlador.CalcularRuta(codigo, lat, lon);
        mensajes.MostrarRecuadro(["Destino  : " + ruta.Agencia.Nombre, "Direccion: " + ruta.Agencia.Direccion, "Fuente   : " + ruta.Proveedor]);
        mensajes.MostrarTabla("{0,-3}  {1,10}  {2,10}  {3}", ["N.", "Distancia", "Duracion", ""],
            ruta.Alternativas.Select((a, i) => new object?[]
            {
                i + 1, Kilometros(a.DistanciaMetros), Minutos(a.DuracionSegundos),
                (i == ruta.IndiceMasRapida ? "MAS RAPIDA " : "") + (i == ruta.IndiceMasCorta ? "MAS CORTA" : "")
            }));
        int criterio = EntradaUtil.LeerEntero("Criterio: 1. Mas rapida   2. Mas corta  -> ");
        AlternativaDto elegida = ruta.Alternativas[criterio == 2 ? ruta.IndiceMasCorta : ruta.IndiceMasRapida];
        mensajes.MostrarTitulo($"INDICACIONES ({Kilometros(elegida.DistanciaMetros)}, {Minutos(elegida.DuracionSegundos)})");
        int n = 1;
        foreach (PasoDto paso in elegida.Pasos)
        {
            mensajes.MostrarMensaje($"{n++,3}. {paso.Instruccion} ({Metros(paso.DistanciaMetros)})");
        }
    }

    private void MasConveniente()
    {
        (decimal lat, decimal lon) = Origen();
        mensajes.MostrarMensaje("Comparando las agencias en el servidor (OSRM table)...");
        RespuestaDto r = controlador.AgenciaMasConveniente(lat, lon);
        RecomendacionDto rec = r.Recomendacion!;
        mensajes.MostrarRecuadro(
        [
            "Recomendada: " + rec.Agencia.Nombre, "Direccion  : " + rec.Agencia.Direccion,
            $"Distancia  : {Kilometros(rec.DistanciaMetros)}   Tiempo: {Minutos(rec.DuracionSegundos)}",
            "Metodo     : " + (rec.Metodo == "OSRM" ? "OSRM (por calles)" : "Linea recta (OSRM no respondio)")
        ]);
        mensajes.MostrarTabla("{0,-7}  {1,-34}  {2,10}  {3,10}", ["Codigo", "Agencia", "Distancia", "Tiempo"],
            (r.Comparacion ?? []).Select(a => new object?[] { a.Codigo, MensajesVista.Corto(a.Nombre, 34), Kilometros(a.DistanciaMetros), Minutos(a.DuracionSegundos) }));
        if (r.Advertencia != null)
        {
            mensajes.MostrarAdvertencia(r.Advertencia);
        }
    }

    private (decimal, decimal) Origen()
    {
        mensajes.MostrarMensaje("Punto de partida:");
        for (int i = 0; i < AgenciaControlador.PuntosQuito.Count; i++)
        {
            mensajes.MostrarMensaje($"  {i + 1}. {AgenciaControlador.PuntosQuito[i].Nombre}");
        }
        mensajes.MostrarMensaje("  0. Escribir latitud y longitud");
        int opcion = EntradaUtil.LeerEntero("Opcion: ");
        if (opcion >= 1 && opcion <= AgenciaControlador.PuntosQuito.Count)
        {
            PuntoConocido punto = AgenciaControlador.PuntosQuito[opcion - 1];
            return (punto.Latitud, punto.Longitud);
        }
        return (EntradaUtil.LeerImporte("Latitud  (por ejemplo -0.1807) : "), EntradaUtil.LeerImporte("Longitud (por ejemplo -78.4844): "));
    }

    private static string Kilometros(double metros) => (metros / 1000).ToString("0.0", CultureInfo.InvariantCulture) + " km";

    private static string Minutos(double segundos) => Math.Max(1, Math.Round(segundos / 60)).ToString(CultureInfo.InvariantCulture) + " min";

    private static string Metros(double metros) => metros >= 1000 ? Kilometros(metros) : Math.Round(metros).ToString(CultureInfo.InvariantCulture) + " m";
}
