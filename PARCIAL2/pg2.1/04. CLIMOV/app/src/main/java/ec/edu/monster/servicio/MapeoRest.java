package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuotaModelo;
import ec.edu.monster.modelo.DetalleFacturaModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.PartidoModelo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Convierte los datos JSON del contrato en objetos del modelo.
 *
 * @author Antonio Revilla
 */
final class MapeoRest implements ContratoRest {

    private static final String MONEDA_BASE = "USD";
    /** L-012-3: el último número de la localidad es su lugar alrededor de la cancha. */
    private static final Pattern LOCALIDAD = Pattern.compile("L-[0-9]+-([1-5])");
    private static final List<String> UBICACIONES = List.of("PALCO_NORTE", "PALCO_SUR", "TRIBUNA", "GENERAL_NORTE",
            "GENERAL_SUR");

    private MapeoRest() {
    }

    /** Lugar de cada localidad en el plano; la que no sigue el código L-999-9 va debajo, con su propio código. */
    static Map<String, String> ubicaciones(List<DatosLocalidadVenta> localidades) {
        Map<String, String> ubicaciones = new HashMap<>();
        Set<String> usadas = new HashSet<>();
        if (localidades != null) {
            for (DatosLocalidadVenta l : localidades) {
                Matcher m = LOCALIDAD.matcher(l.codigo);
                String ubicacion = m.matches() ? UBICACIONES.get(Integer.parseInt(m.group(1)) - 1) : l.codigo;
                ubicaciones.put(l.codigo, usadas.add(ubicacion) ? ubicacion : l.codigo);
            }
        }
        return ubicaciones;
    }

    static EstadioModelo aEstadio(DatosEstadio e) {
        DatosPuntoPartida p = e.puntoPartida;
        return new EstadioModelo(e.codigo, e.nombre, e.ciudad, e.capacidadTotal, e.paisCodigo, e.pais, e.latitud,
                e.longitud, p == null ? null : p.nombre, p == null ? null : p.latitud, p == null ? null : p.longitud);
    }

    static PartidoModelo aPartido(DatosPartido p) {
        return new PartidoModelo(p.codigo, p.equipoLocal, p.equipoVisitante, minutos(p.fechaHora),
                p.ciudad == null ? p.estadio : p.estadio + ", " + p.ciudad, p.estadioCodigo, p.estadio, p.ciudad);
    }

    /** 2027-06-11T18:00:00 → 2027-06-11T18:00, como la escriben los formularios. */
    static String minutos(String fecha) {
        return fecha != null && fecha.length() > 16 ? fecha.substring(0, 16) : fecha;
    }

    static ItemCarritoModelo aItem(DatosItem i) {
        AsientoModelo asiento = new AsientoModelo(i.asiento, i.partidoCodigo, null, null, i.localidad, i.fila, i.numero,
                AsientoModelo.RESERVADO, true, null, null, null, null, null);
        return new ItemCarritoModelo(asiento, i.partido, minutos(i.fechaPartido), i.estadio, i.precio, i.venceEn);
    }

    static CuotaModelo aCuota(DatosCuota c) {
        return new CuotaModelo(c.numero, c.valorCuota, c.interesPagado, c.capitalPagado, c.saldo, c.fechaPago, c.pagada,
                c.fechaCancelacion);
    }

    static CreditoModelo aCredito(DatosCredito c) {
        return c == null ? null : new CreditoModelo(c.codigo, c.cedula, c.cliente, c.monto, c.plazoMeses, c.tasaAnual,
                c.cuota, c.fechaAprobacion, c.estado, c.referencia, c.totalIntereses, c.totalPagar, c.cuotasPagadas,
                c.saldoPendiente, convertir(c.cuotas, MapeoRest::aCuota));
    }

    static PagoQRModelo aPagoQR(DatosPagoQR p) {
        return new PagoQRModelo(p.token, p.factura, p.fecha, null, null, p.cuentaOrigen, p.importe, p.saldoCuentaOrigen,
                p.estadoFactura);
    }

    static ConversionModelo aConversion(BigDecimal total, DatosTotalConvertido c) {
        return c == null ? null : new ConversionModelo(total, MONEDA_BASE, c.moneda, c.tasa, c.fecha, c.totales.total,
                c.proveedor, c.aviso);
    }

    static FacturaModelo aFactura(DatosFactura f, PagoQRModelo pago) {
        Integer cuotas = f.plazoMeses != null || f.credito == null ? f.plazoMeses : Integer.valueOf(f.credito.plazoMeses);
        return new FacturaModelo(f.numero, f.fecha, f.clienteCedula, f.cliente, f.formaPago, f.estado, f.subtotal,
                f.descuento, f.iva, f.total, f.vendedorCedula, cuotas,
                convertir(f.detalles, d -> new DetalleFacturaModelo(d.asiento, d.partidoCodigo, d.partido,
                        minutos(d.fechaPartido), d.estadio, d.localidad, d.fila, d.numero, d.precioUnitario,
                        d.ocupanteNombre, d.ocupanteCedula)),
                aCredito(f.credito), f.qr == null ? null : f.qr.token, f.qr == null ? null : f.qr.venceEn, pago,
                aConversion(f.total, f.conversion), f.aviso);
    }

    static List<PagoQRModelo> pagosQR(List<FacturaModelo> facturas) {
        List<PagoQRModelo> pagos = new ArrayList<>();
        for (FacturaModelo f : facturas) {
            if (f.isQr()) {
                pagos.add(new PagoQRModelo(f.getTokenQR(), f.getNumero(), f.getFecha(), f.getCedula(), f.getCliente(),
                        null, f.getTotal(), null, f.getEstado()));
            }
        }
        return pagos;
    }

    static <D, M> List<M> convertir(List<D> datos, Function<D, M> conversion) {
        List<M> modelos = new ArrayList<>();
        if (datos != null) {
            for (D dato : datos) {
                modelos.add(conversion.apply(dato));
            }
        }
        return modelos;
    }
}
