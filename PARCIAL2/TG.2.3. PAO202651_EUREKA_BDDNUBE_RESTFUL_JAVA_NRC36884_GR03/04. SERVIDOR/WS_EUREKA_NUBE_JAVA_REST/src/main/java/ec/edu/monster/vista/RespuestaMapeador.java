package ec.edu.monster.vista;

import ec.edu.monster.modelo.Agencia;
import ec.edu.monster.modelo.CodigoQR;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Establecimiento;
import ec.edu.monster.modelo.Movimiento;
import ec.edu.monster.modelo.Pago;
import ec.edu.monster.modelo.Ruta;
import ec.edu.monster.servicios.ServicioAutenticacion.SesionIniciada;
import ec.edu.monster.servicios.ServicioComercio.EstablecimientoConQR;
import ec.edu.monster.servicios.ServicioConversion.ResultadoConversion;
import ec.edu.monster.servicios.ServicioConversion.SaldosConvertidos;
import ec.edu.monster.servicios.ServicioCuenta.MisCuentas;
import ec.edu.monster.servicios.ServicioPagoQR.ComercioValidado;
import ec.edu.monster.servicios.ServicioPagoQR.ResumenCobros;
import ec.edu.monster.servicios.ServicioTransaccion.ResultadoTransaccion;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Convierte objetos del modelo en {@link RespuestaDto} (sección 4.4 del contrato).
 *
 * @author carlo
 */
@ApplicationScoped
public class RespuestaMapeador {

    public static final String ESTADO_OK = "OK";
    public static final String CODIGO_OK = "OK-000";

    public RespuestaDto deSesion(SesionIniciada iniciada) {
        RespuestaDto respuesta = exito("Sesión iniciada");
        respuesta.token = iniciada.token().token();
        respuesta.expiraEn = iniciada.token().expiraEn().toString();
        respuesta.rol = iniciada.sesion().rol().name();
        respuesta.codigoCliente = iniciada.sesion().codigoCliente();
        respuesta.codigoEmpleado = iniciada.sesion().codigoEmpleado();
        respuesta.nombreEmpleado = iniciada.sesion().nombre();
        respuesta.codigoSucursal = iniciada.sesion().codigoSucursal();
        respuesta.sucursal = iniciada.sesion().sucursal();
        return respuesta;
    }

    public RespuestaDto deCierreSesion() {
        return exito("Sesión cerrada");
    }

    public RespuestaDto deCuenta(Cuenta cuenta) {
        RespuestaDto respuesta = exito("Cuenta consultada");
        respuesta.cuenta = cuentaDto(cuenta);
        return respuesta;
    }

    public RespuestaDto deMovimientos(List<Movimiento> movimientos) {
        RespuestaDto respuesta = exito(movimientos.isEmpty() ? "La cuenta no registra movimientos"
                : "Movimientos consultados");
        respuesta.movimientos = movimientos.stream()
                .map(m -> new MovimientoDto(m.numero(), m.fecha().toString(), m.tipo(), m.accion(),
                        m.importe(), m.cuentaReferencia()))
                .toList();
        return respuesta;
    }

    public RespuestaDto deMisCuentas(MisCuentas misCuentas) {
        RespuestaDto respuesta = exito(misCuentas.cuentas().isEmpty() ? "No tiene cuentas registradas"
                : "Cuentas consultadas");
        respuesta.cuentas = misCuentas.cuentas().stream().map(RespuestaMapeador::cuentaDto).toList();
        respuesta.totales = misCuentas.totales().entrySet().stream().map(e -> {
            TotalMonedaDto total = new TotalMonedaDto();
            total.moneda = e.getKey();
            total.total = e.getValue();
            return total;
        }).toList();
        return respuesta;
    }

    public RespuestaDto deDeposito(ResultadoTransaccion resultado) {
        return deTransaccion("Depósito registrado", resultado);
    }

    public RespuestaDto deRetiro(ResultadoTransaccion resultado) {
        return deTransaccion("Retiro registrado", resultado);
    }

    public RespuestaDto deTransferencia(ResultadoTransaccion resultado) {
        return deTransaccion("Transferencia registrada", resultado);
    }

    public RespuestaDto deConversion(ResultadoConversion r) {
        RespuestaDto respuesta = exito(r.advertencia() == null ? "Conversión realizada" : r.advertencia());
        ConversionDto dto = new ConversionDto();
        dto.importe = r.importe();
        dto.monedaOrigen = r.origen();
        dto.monedaDestino = r.destino();
        dto.tasa = r.tasa();
        dto.fechaTasa = r.fechaTasa() == null ? null : r.fechaTasa().toString();
        dto.importeConvertido = r.importeConvertido();
        dto.proveedor = r.proveedor();
        dto.desdeCache = r.desdeCache();
        dto.advertencia = r.advertencia();
        respuesta.conversion = dto;
        respuesta.advertencia = r.advertencia();
        return respuesta;
    }

    public RespuestaDto deSaldosConvertidos(SaldosConvertidos s) {
        RespuestaDto respuesta = exito(s.advertencia() == null ? "Saldos convertidos a " + s.monedaDestino()
                : s.advertencia());
        respuesta.saldosConvertidos = s.saldos().stream().map(saldo -> {
            SaldoConvertidoDto dto = new SaldoConvertidoDto();
            dto.cuenta = saldo.cuenta();
            dto.moneda = saldo.moneda();
            dto.saldo = saldo.saldo();
            dto.monedaDestino = saldo.monedaDestino();
            dto.saldoConvertido = saldo.saldoConvertido();
            dto.tasa = saldo.tasa();
            return dto;
        }).toList();
        respuesta.totalConvertido = s.total();
        respuesta.advertencia = s.advertencia();
        return respuesta;
    }

    public RespuestaDto deAgencias(List<Agencia> agencias) {
        RespuestaDto respuesta = exito(agencias.isEmpty() ? "No hay agencias disponibles" : "Agencias consultadas");
        respuesta.agencias = agencias.stream().map(RespuestaMapeador::agenciaDto).toList();
        return respuesta;
    }

    public RespuestaDto deRuta(Ruta ruta) {
        RespuestaDto respuesta = exito("Ruta calculada");
        RutaDto dto = new RutaDto();
        dto.agencia = agenciaDto(ruta.agencia());
        dto.latitudOrigen = ruta.latitudOrigen();
        dto.longitudOrigen = ruta.longitudOrigen();
        dto.proveedor = ruta.proveedor();
        dto.indiceMasRapida = ruta.indiceMasRapida();
        dto.indiceMasCorta = ruta.indiceMasCorta();
        dto.alternativas = ruta.alternativas().stream().map(a -> {
            AlternativaDto alternativa = new AlternativaDto();
            alternativa.distanciaMetros = a.distanciaMetros();
            alternativa.duracionSegundos = a.duracionSegundos();
            alternativa.puntos = a.puntos().stream().map(p -> {
                PuntoDto punto = new PuntoDto();
                punto.latitud = p.latitud();
                punto.longitud = p.longitud();
                return punto;
            }).toList();
            alternativa.pasos = a.pasos().stream().map(p -> {
                PasoDto paso = new PasoDto();
                paso.instruccion = p.instruccion();
                paso.distanciaMetros = p.distanciaMetros();
                return paso;
            }).toList();
            return alternativa;
        }).toList();
        respuesta.ruta = dto;
        return respuesta;
    }

    public RespuestaDto deEstablecimientos(List<EstablecimientoConQR> lista) {
        RespuestaDto respuesta = exito("Establecimientos consultados");
        respuesta.establecimientos = lista.stream().map(e -> {
            EstablecimientoDto dto = establecimientoDto(e.establecimiento());
            dto.codigos = e.codigos().stream().map(RespuestaMapeador::qrDto).toList();
            return dto;
        }).toList();
        return respuesta;
    }

    public RespuestaDto deQR(CodigoQR qr, String mensaje) {
        RespuestaDto respuesta = exito(mensaje);
        respuesta.qr = qrDto(qr);
        return respuesta;
    }

    public RespuestaDto deImagenQR(String base64) {
        RespuestaDto respuesta = exito("Imagen PNG del código QR en base64");
        respuesta.imagenQR = base64;
        return respuesta;
    }

    public RespuestaDto deQRValidado(ComercioValidado validado) {
        RespuestaDto respuesta = exito("Código QR válido");
        respuesta.qr = qrDto(validado.qr());
        respuesta.establecimiento = establecimientoDto(validado.establecimiento());
        return respuesta;
    }

    public RespuestaDto dePago(Pago pago, String mensaje) {
        RespuestaDto respuesta = exito(mensaje);
        respuesta.pago = pagoDto(pago);
        return respuesta;
    }

    public RespuestaDto deHistorial(List<Pago> pagos) {
        RespuestaDto respuesta = exito(pagos.isEmpty() ? "Todavía no ha pagado con código QR" : "Pagos consultados");
        respuesta.pagos = pagos.stream().map(RespuestaMapeador::pagoDto).toList();
        return respuesta;
    }

    public RespuestaDto deCobros(ResumenCobros resumen) {
        RespuestaDto respuesta = exito(resumen.establecimientos().isEmpty() ? "No tiene establecimientos"
                : "Cobros consultados");
        ResumenCobrosDto dto = new ResumenCobrosDto();
        dto.cantidad = resumen.cantidad();
        dto.total = resumen.total();
        dto.establecimientos = resumen.establecimientos().stream().map(t -> {
            EstablecimientoDto e = establecimientoDto(t.establecimiento());
            e.cobros = t.cantidad();
            e.totalCobrado = t.total();
            return e;
        }).toList();
        dto.pagos = resumen.pagos().stream().map(RespuestaMapeador::pagoDto).toList();
        respuesta.cobros = dto;
        return respuesta;
    }

    private RespuestaDto deTransaccion(String mensaje, ResultadoTransaccion resultado) {
        RespuestaDto respuesta = exito(mensaje);
        respuesta.nuevoSaldo = resultado.nuevoSaldo();
        respuesta.numeroMovimiento = resultado.numeroMovimiento();
        respuesta.numeroMovimientoDestino = resultado.numeroMovimientoDestino();
        return respuesta;
    }

    private static CuentaDto cuentaDto(Cuenta cuenta) {
        return new CuentaDto(cuenta.codigo(), cuenta.titular(), cuenta.moneda(), cuenta.saldo(),
                cuenta.estado(), cuenta.sucursal(), cuenta.fechaCreacion().toString());
    }

    private static AgenciaDto agenciaDto(Agencia a) {
        AgenciaDto dto = new AgenciaDto();
        dto.codigo = a.codigo();
        dto.nombre = a.nombre();
        dto.direccion = a.direccion();
        dto.ciudad = a.ciudad();
        dto.telefono = a.telefono();
        dto.correo = a.correo();
        dto.latitud = a.latitud();
        dto.longitud = a.longitud();
        dto.horario = a.horario();
        dto.servicios = a.servicios();
        return dto;
    }

    private static EstablecimientoDto establecimientoDto(Establecimiento e) {
        EstablecimientoDto dto = new EstablecimientoDto();
        dto.id = e.id();
        dto.nombre = e.nombre();
        dto.ruc = e.ruc();
        dto.direccion = e.direccion();
        dto.telefono = e.telefono();
        dto.correo = e.correo();
        dto.cuentaReceptora = e.cuentaReceptora();
        dto.moneda = e.monedaIso();
        dto.estado = e.estado();
        return dto;
    }

    private static CodigoQRDto qrDto(CodigoQR qr) {
        CodigoQRDto dto = new CodigoQRDto();
        dto.id = qr.id();
        dto.idEstablecimiento = qr.idEstablecimiento();
        dto.token = qr.token();
        dto.contenido = qr.contenido();
        dto.estado = qr.estado();
        dto.fechaCreacion = iso(qr.fechaCreacion());
        dto.fechaExpiracion = iso(qr.fechaExpiracion());
        dto.expirado = qr.expirado();
        return dto;
    }

    private static PagoDto pagoDto(Pago p) {
        PagoDto dto = new PagoDto();
        dto.referencia = p.referencia();
        dto.fechaPago = iso(p.fechaPago());
        dto.codigoCliente = p.codigoCliente();
        dto.cliente = p.nombreCliente();
        dto.cuentaOrigen = p.cuentaOrigen();
        dto.idEstablecimiento = p.idEstablecimiento();
        dto.nombreEstablecimiento = p.establecimiento();
        dto.cuentaDestino = p.cuentaDestino();
        dto.token = p.token();
        dto.importe = p.importe();
        dto.moneda = p.moneda();
        dto.estado = p.estado();
        dto.movDebito = p.movDebito();
        dto.movCredito = p.movCredito();
        return dto;
    }

    private static String iso(LocalDateTime fecha) {
        return fecha == null ? null : fecha.withNano(0).toString();
    }

    private RespuestaDto exito(String mensaje) {
        RespuestaDto respuesta = new RespuestaDto();
        respuesta.estado = ESTADO_OK;
        respuesta.codigo = CODIGO_OK;
        respuesta.mensaje = mensaje;
        return respuesta;
    }
}
