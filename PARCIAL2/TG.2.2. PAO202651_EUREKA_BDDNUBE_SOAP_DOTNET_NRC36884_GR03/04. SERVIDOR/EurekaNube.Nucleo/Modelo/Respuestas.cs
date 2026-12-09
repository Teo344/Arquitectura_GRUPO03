using EurekaNube.Nucleo.Servicios;

namespace EurekaNube.Nucleo.Modelo;

/// <summary>
/// Arma la RespuestaDto de cada operación con su mensaje y solo sus campos. La usan las dos
/// fachadas (SOAP y REST), así ninguna repite lógica.
/// </summary>
public static class Respuestas
{
    public static RespuestaDto DeSesion(SesionIniciada iniciada)
    {
        RespuestaDto r = RespuestaDto.Ok("Sesión iniciada");
        r.Token = iniciada.Token.Token;
        r.ExpiraEn = iniciada.Token.ExpiraEn.ToString("o");
        r.Rol = iniciada.Sesion.Rol.ToString();
        r.CodigoCliente = iniciada.Sesion.CodigoCliente;
        r.CodigoEmpleado = iniciada.Sesion.CodigoEmpleado;
        r.NombreEmpleado = iniciada.Sesion.Nombre;
        r.CodigoSucursal = iniciada.Sesion.CodigoSucursal;
        r.Sucursal = iniciada.Sesion.Sucursal;
        return r;
    }

    public static RespuestaDto DeCierreSesion() => RespuestaDto.Ok("Sesión cerrada");

    public static RespuestaDto DeCuenta(CuentaDto cuenta)
    {
        RespuestaDto r = RespuestaDto.Ok("Cuenta consultada");
        r.Cuenta = cuenta;
        return r;
    }

    public static RespuestaDto DeMovimientos(List<MovimientoDto> movimientos)
    {
        RespuestaDto r = RespuestaDto.Ok(movimientos.Count == 0 ? "La cuenta no registra movimientos" : "Movimientos consultados");
        r.Movimientos = movimientos;
        return r;
    }

    public static RespuestaDto DeMisCuentas(MisCuentas mias)
    {
        RespuestaDto r = RespuestaDto.Ok(mias.Cuentas.Count == 0 ? "No tiene cuentas registradas" : "Cuentas consultadas");
        r.Cuentas = mias.Cuentas;
        r.Totales = mias.Totales;
        return r;
    }

    public static RespuestaDto DeTransaccion(string mensaje, ResultadoTransaccion resultado)
    {
        RespuestaDto r = RespuestaDto.Ok(mensaje);
        r.NuevoSaldo = resultado.NuevoSaldo;
        r.NumeroMovimiento = resultado.NumeroMovimiento;
        r.NumeroMovimientoDestino = resultado.NumeroMovimientoDestino;
        return r;
    }

    public static RespuestaDto DeConversion(ConversionDto conversion)
    {
        RespuestaDto r = RespuestaDto.Ok("Conversión realizada");
        r.Conversion = conversion;
        r.Advertencia = conversion.Advertencia;
        return r;
    }

    public static RespuestaDto DeSaldosConvertidos(SaldosConvertidos saldos)
    {
        RespuestaDto r = RespuestaDto.Ok("Saldos convertidos a " + saldos.MonedaDestino);
        r.SaldosConvertidos = saldos.Saldos;
        r.TotalConvertido = saldos.Total;
        r.Advertencia = saldos.Advertencia;
        return r;
    }

    public static RespuestaDto DeAgencias(List<AgenciaDto> agencias)
    {
        RespuestaDto r = RespuestaDto.Ok(agencias.Count + " agencias disponibles");
        r.Agencias = agencias;
        return r;
    }

    public static RespuestaDto DeRuta(RutaDto ruta)
    {
        RespuestaDto r = RespuestaDto.Ok("Ruta calculada");
        r.Ruta = ruta;
        return r;
    }

    public static RespuestaDto DeMasConveniente(AgenciaMasConveniente resultado)
    {
        RespuestaDto r = RespuestaDto.Ok("Agencia recomendada: " + resultado.Recomendacion.Agencia.Nombre);
        r.Recomendacion = resultado.Recomendacion;
        r.Comparacion = resultado.Comparacion;
        r.Advertencia = resultado.Advertencia;
        return r;
    }

    public static RespuestaDto DeCliente(string mensaje, ClienteDto cliente)
    {
        RespuestaDto r = RespuestaDto.Ok(mensaje);
        r.Cliente = cliente;
        return r;
    }

    public static RespuestaDto DeClientes(List<ClienteDto> clientes)
    {
        RespuestaDto r = RespuestaDto.Ok(clientes.Count + " clientes encontrados");
        r.Clientes = clientes;
        return r;
    }

    public static RespuestaDto DeEstablecimientos(List<EstablecimientoDto> establecimientos)
    {
        RespuestaDto r = RespuestaDto.Ok(establecimientos.Count + " comercios");
        r.Establecimientos = establecimientos;
        return r;
    }

    public static RespuestaDto DeEstablecimiento(string mensaje, EstablecimientoDto establecimiento)
    {
        RespuestaDto r = RespuestaDto.Ok(mensaje);
        r.Establecimiento = establecimiento;
        return r;
    }

    public static RespuestaDto DeCobro(string mensaje, CobroDto cobro)
    {
        RespuestaDto r = RespuestaDto.Ok(mensaje);
        r.Cobro = cobro;
        return r;
    }

    public static RespuestaDto DeImagenCobro(string imagenBase64)
    {
        RespuestaDto r = RespuestaDto.Ok("Imagen del cobro QR (PNG en base64)");
        r.ImagenQR = imagenBase64;
        return r;
    }

    public static RespuestaDto DePago(string mensaje, PagoDto pago)
    {
        RespuestaDto r = RespuestaDto.Ok(mensaje);
        r.Pago = pago;
        return r;
    }

    public static RespuestaDto DeHistorial(List<PagoDto> pagos)
    {
        RespuestaDto r = RespuestaDto.Ok(pagos.Count == 0 ? "No registra pagos" : pagos.Count + " pagos");
        r.Pagos = pagos;
        return r;
    }

    public static RespuestaDto DeCobros(ResumenCobrosDto cobros)
    {
        RespuestaDto r = RespuestaDto.Ok(cobros.Cantidad + " pagos recibidos");
        r.Cobros = cobros;
        return r;
    }
}
