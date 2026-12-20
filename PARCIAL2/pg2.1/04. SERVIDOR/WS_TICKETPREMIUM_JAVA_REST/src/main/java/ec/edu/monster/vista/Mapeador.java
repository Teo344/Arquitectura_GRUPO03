package ec.edu.monster.vista;

import ec.edu.monster.integracion.DatosBanco;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.modelo.DetalleFactura;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.ItemCarrito;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.modelo.PuntoPartida;
import ec.edu.monster.modelo.Totales;
import ec.edu.monster.seguridad.Sesion;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Del modelo a los DTO del JSON. Los registros que ya tienen la forma del JSON (Pais, Localidad,
 * Totales, VentaLocalidad, Conversion) se devuelven tal cual.
 *
 * @author carlo
 */
public final class Mapeador {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private Mapeador() {
    }

    public static String fecha(LocalDateTime fecha) {
        return fecha == null ? null : fecha.format(FECHA_HORA);
    }

    public static SesionDto sesion(Sesion s) {
        SesionDto dto = new SesionDto();
        dto.cedula = s.cedula();
        dto.nombre = s.nombre();
        dto.email = s.email();
        dto.rol = s.rol();
        return dto;
    }

    public static EstadioDto estadio(Estadio e) {
        EstadioDto dto = new EstadioDto();
        dto.codigo = e.codigo();
        dto.nombre = e.nombre();
        dto.ciudad = e.ciudad();
        dto.capacidadTotal = e.capacidadTotal();
        dto.paisCodigo = e.paisCodigo();
        dto.pais = e.pais();
        dto.latitud = e.latitud();
        dto.longitud = e.longitud();
        return dto;
    }

    public static EstadioMapaDto estadioMapa(Estadio e, PuntoPartida punto) {
        EstadioMapaDto dto = new EstadioMapaDto();
        dto.codigo = e.codigo();
        dto.nombre = e.nombre();
        dto.ciudad = e.ciudad();
        dto.capacidadTotal = e.capacidadTotal();
        dto.paisCodigo = e.paisCodigo();
        dto.pais = e.pais();
        dto.latitud = e.latitud();
        dto.longitud = e.longitud();
        if (punto != null) {
            dto.puntoPartida = new PuntoPartidaDto();
            dto.puntoPartida.codigo = punto.codigo();
            dto.puntoPartida.nombre = punto.nombre();
            dto.puntoPartida.latitud = punto.latitud();
            dto.puntoPartida.longitud = punto.longitud();
        }
        return dto;
    }

    public static PartidoDto partido(Partido p) {
        PartidoDto dto = new PartidoDto();
        dto.codigo = p.codigo();
        dto.equipoLocal = p.equipoLocal();
        dto.equipoVisitante = p.equipoVisitante();
        dto.fechaHora = fecha(p.fechaHora());
        dto.estadioCodigo = p.estadioCodigo();
        dto.estadio = p.estadio();
        dto.ciudad = p.ciudad();
        return dto;
    }

    public static ClienteDto cliente(Cliente c) {
        ClienteDto dto = new ClienteDto();
        dto.cedula = c.cedula();
        dto.nombre = c.nombre();
        dto.apellido = c.apellido();
        dto.fechaNacimiento = c.fechaNacimiento().toString();
        dto.genero = c.genero();
        dto.telefono = c.telefono();
        dto.email = c.email();
        dto.rol = c.rol();
        dto.estado = c.estado();
        return dto;
    }

    public static ItemCarritoDto item(ItemCarrito i) {
        ItemCarritoDto dto = new ItemCarritoDto();
        dto.asiento = i.asiento().codigo();
        dto.fila = i.asiento().fila();
        dto.numero = i.asiento().numero();
        dto.localidad = i.asiento().localidad();
        dto.partidoCodigo = i.partido().codigo();
        dto.partido = i.partido().equipos();
        dto.fechaPartido = fecha(i.partido().fechaHora());
        dto.estadio = i.partido().estadio();
        dto.precio = i.precio();
        dto.venceEn = fecha(i.venceEn());
        return dto;
    }

    /** La factura sin su detalle, como en los listados. */
    public static FacturaDto factura(Factura f) {
        FacturaDto dto = new FacturaDto();
        dto.numero = f.numero();
        dto.fecha = fecha(f.fecha());
        dto.clienteCedula = f.clienteCedula();
        dto.cliente = f.cliente();
        dto.formaPago = f.metodoPago();
        dto.estado = f.estado();
        dto.subtotal = f.totales().subtotal();
        dto.descuento = f.totales().descuento();
        dto.iva = f.totales().iva();
        dto.total = f.totales().total();
        dto.vendedorCedula = f.vendedorCedula();
        dto.plazoMeses = f.plazoMeses();
        if (f.tokenQr() != null) {
            dto.qr = qr(f);
        }
        return dto;
    }

    private static QrFacturaDto qr(Factura f) {
        QrFacturaDto dto = new QrFacturaDto();
        dto.token = f.tokenQr();
        dto.imagen = "/api/pagos-qr/" + f.tokenQr() + "/imagen";
        dto.venceEn = fecha(f.venceQr());
        dto.estado = switch (f.estado()) {
            case Factura.PAGADA -> "PAGADO";
            case Factura.ANULADA -> "ANULADO";
            default -> "PENDIENTE";
        };
        return dto;
    }

    public static DetalleDto detalle(DetalleFactura d) {
        DetalleDto dto = new DetalleDto();
        dto.asiento = d.asientoCodigo();
        dto.fila = d.fila();
        dto.numero = d.numero();
        dto.partidoCodigo = d.partidoCodigo();
        dto.partido = d.partido();
        dto.fechaPartido = fecha(d.fechaPartido());
        dto.estadio = d.estadio();
        dto.localidad = d.localidad();
        dto.precioUnitario = d.precioUnitario();
        dto.ocupanteNombre = d.ocupanteNombre();
        dto.ocupanteCedula = d.ocupanteCedula();
        return dto;
    }

    public static CreditoFacturaDto credito(DatosBanco.Credito c) {
        CreditoFacturaDto dto = new CreditoFacturaDto();
        dto.codigo = c.codigo;
        dto.plazoMeses = c.plazoMeses;
        dto.tasaAnual = c.tasaAnual;
        dto.cuota = c.cuota;
        dto.totalIntereses = c.totalIntereses;
        dto.totalPagar = c.totalPagar;
        dto.estado = c.estado;
        dto.cuotas = c.cuotas;
        return dto;
    }

    /** Los totales de la factura convertidos con la misma tasa. */
    public static ConversionDto conversion(Conversion c, Totales totales) {
        ConversionDto dto = new ConversionDto();
        dto.moneda = c.destino();
        dto.tasa = c.tasa();
        dto.fecha = c.fecha();
        dto.proveedor = c.proveedor();
        dto.aviso = c.aviso();
        dto.totales = totales.convertidos(c.tasa());
        return dto;
    }
}
