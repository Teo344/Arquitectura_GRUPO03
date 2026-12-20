package ec.edu.monster.servicios;

import ec.edu.monster.datos.AsientoDao;
import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.integracion.ClienteFifaRest;
import ec.edu.monster.integracion.DatosFifa;
import ec.edu.monster.modelo.Asiento;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.ItemCarrito;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.vista.AsientoDto;
import ec.edu.monster.vista.CarritoDto;
import ec.edu.monster.vista.LocalidadMapaDto;
import ec.edu.monster.vista.LocalidadVentaDto;
import ec.edu.monster.vista.MapaDto;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.PartidoVentaDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Partidos a la venta, mapa del estadio y carrito: precios y disponibilidad de la Federación,
 * asientos y reservas de TicketPremium.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioCarrito {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

    private final PartidoDao partidoDao = new PartidoDao();
    private final AsientoDao asientoDao = new AsientoDao();
    private final ClienteDao clienteDao = new ClienteDao();
    private final ServicioValidacion validacion = new ServicioValidacion();

    @Inject
    private ClienteFifaRest fifa;

    @Inject
    @ConfigProperty(name = "reserva.minutos", defaultValue = "10")
    int minutosReserva;

    @Inject
    @ConfigProperty(name = "reserva.maximo-asientos", defaultValue = "20")
    int maximoAsientos;

    // ---------------- Partidos a la venta y mapa del estadio ----------------

    /** Partidos disponibles de la Federación (punto 3 del PDF) que tienen asientos en TicketPremium. */
    public List<PartidoVentaDto> partidosEnVenta() {
        List<DatosFifa.Partido> disponibles = fifa.partidos();
        Map<String, Partido> locales = Transaccion.consultar(partidoDao::listar).stream()
                .collect(Collectors.toMap(Partido::codigo, Function.identity()));
        return disponibles.stream().filter(p -> locales.containsKey(p.codigo))
                .map(p -> partidoVenta(p, locales.get(p.codigo))).toList();
    }

    /**
     * El partido con sus localidades (precio y disponibilidad de la Federación, punto 4 del PDF) y,
     * si se pide, el mapa de asientos. El ADMIN ve en cada asiento ocupado la factura, el cliente y
     * el ocupante.
     */
    public MapaDto mapa(String codigo, Sesion sesion, boolean conAsientos) {
        String c = validacion.validarCodigo(codigo, 10);
        Partido partido = Transaccion.consultar(cn -> {
            asientoDao.liberarVencidos(cn, minutosReserva);
            return partidoDao.buscar(cn, c);
        });
        if (partido == null) {
            throw new ExcepcionServicio(CodigoError.PAR_001);
        }
        Map<String, List<Asiento>> asientos = Transaccion.consultar(cn -> asientoDao.dePartido(cn, c)).stream()
                .collect(Collectors.groupingBy(Asiento::localidadCodigo, LinkedHashMap::new, Collectors.toList()));

        MapaDto dto = new MapaDto();
        DatosFifa.Partido partidoFifa = null;
        Map<String, DatosFifa.Localidad> precios = new HashMap<>();
        try {
            partidoFifa = fifa.partido(c);
            fifa.localidades(c).forEach(l -> precios.put(l.codigo, l));
        } catch (ExcepcionServicio e) {
            dto.aviso = avisoSinFifa(e);
        }
        dto.partido = partidoVenta(partidoFifa, partido);
        dto.partido.localidades = new ArrayList<>();
        dto.localidades = conAsientos ? new ArrayList<>() : null;
        asientos.forEach((localidad, lista) -> {
            DatosFifa.Localidad precio = precios.get(lista.get(0).localidadFifa());
            dto.partido.localidades.add(localidadVenta(new LocalidadVentaDto(), lista, precio));
            if (conAsientos) {
                LocalidadMapaDto conMapa = localidadVenta(new LocalidadMapaDto(), lista, precio);
                conMapa.mapa = lista.stream().map(a -> asientoMapa(a, sesion)).toList();
                dto.localidades.add(conMapa);
            }
        });
        return dto;
    }

    private static String avisoSinFifa(ExcepcionServicio e) {
        if (e.es(CodigoError.INT_001)) {
            return "La Federación no respondió: no se muestran precios ni disponibilidad";
        }
        if ("FIFA-001".equals(e.getCodigo())) {
            return "El partido no está registrado en la Federación y no se puede vender";
        }
        throw e;
    }

    private static <T extends LocalidadVentaDto> T localidadVenta(T dto, List<Asiento> asientos, DatosFifa.Localidad precio) {
        Asiento primero = asientos.get(0);
        dto.codigo = primero.localidadCodigo();
        dto.codigoFifa = primero.localidadFifa();
        dto.descripcion = primero.localidad();
        if (precio != null) {
            dto.precio = precio.precio;
            dto.disponibilidad = precio.disponibilidad;
        }
        dto.asientos = asientos.size();
        dto.libres = (int) asientos.stream().filter(a -> Asiento.LIBRE.equals(a.estado())).count();
        return dto;
    }

    private static AsientoDto asientoMapa(Asiento a, Sesion sesion) {
        AsientoDto dto = new AsientoDto();
        dto.codigo = a.codigo();
        dto.fila = a.fila();
        dto.numero = a.numero();
        dto.estado = a.estado();
        if (a.reservadoPor(sesion.cedula())) {
            dto.mio = true;
        }
        if (sesion.esAdmin() && !Asiento.LIBRE.equals(a.estado())) {
            boolean enFactura = a.reservadoPor() != null && a.reservadoPor().startsWith("FAC-");
            dto.factura = a.venta().factura() == null && enFactura ? a.reservadoPor() : a.venta().factura();
            dto.clienteCedula = a.venta().clienteCedula() == null && !enFactura ? a.reservadoPor() : a.venta().clienteCedula();
            dto.cliente = a.venta().cliente();
            dto.ocupanteNombre = a.venta().ocupanteNombre();
            dto.ocupanteCedula = a.venta().ocupanteCedula();
        }
        return dto;
    }

    /** Los equipos y la fecha de la Federación, o los de TicketPremium si no respondió. */
    private static PartidoVentaDto partidoVenta(DatosFifa.Partido f, Partido p) {
        PartidoVentaDto dto = new PartidoVentaDto();
        dto.codigo = p.codigo();
        dto.equipoLocal = f == null ? p.equipoLocal() : f.equipoLocal;
        dto.equipoVisitante = f == null ? p.equipoVisitante() : f.equipoVisitante;
        dto.fechaHora = f == null ? Mapeador.fecha(p.fechaHora()) : f.fechaHora;
        dto.estadioCodigo = p.estadioCodigo();
        dto.estadio = p.estadio();
        dto.ciudad = p.ciudad();
        return dto;
    }

    // ---------------- Carrito ----------------

    public CarritoDto ver(Sesion sesion) {
        List<ItemCarrito> items = conPrecios(Transaccion.ejecutar(cn -> vigentes(cn, sesion)));
        CarritoDto dto = new CarritoDto();
        dto.items = items.stream().map(Mapeador::item).toList();
        dto.cantidad = items.size();
        dto.subtotal = subtotal(items);
        dto.venceEn = Mapeador.fecha(items.stream().map(ItemCarrito::venceEn).filter(Objects::nonNull)
                .min(LocalDateTime::compareTo).orElse(null));
        return dto;
    }

    /** Reserva un asiento LIBRE por reserva.minutos. Si otro lo tomó antes responde ASI-002; si el partido ya empezó, PAR-002. */
    public CarritoDto reservar(String asiento, Sesion sesion) {
        String c = validacion.validarCodigo(asiento, 20);
        Transaccion.ejecutar(cn -> {
            // Desde dos clientes a la vez (web y móvil) tampoco se pasa del máximo
            clienteDao.bloquear(cn, sesion.cedula());
            asientoDao.liberarVencidos(cn, minutosReserva);
            Asiento asientoPedido = asientoDao.buscar(cn, c);
            if (asientoPedido == null) {
                throw new ExcepcionServicio(CodigoError.ASI_001);
            }
            exigirPorJugar(cn, List.of(partidoDao.buscar(cn, asientoPedido.partidoCodigo())));
            if (asientoDao.reservar(cn, c, sesion.cedula())) {
                if (asientoDao.contarReservados(cn, sesion.cedula()) > maximoAsientos) {
                    throw new ExcepcionServicio(CodigoError.CAR_002, List.of("Máximo " + maximoAsientos + " asientos"));
                }
                return null;
            }
            if (!asientoDao.buscar(cn, c).reservadoPor(sesion.cedula())) {
                throw new ExcepcionServicio(CodigoError.ASI_002);
            }
            return null;
        });
        return ver(sesion);
    }

    public CarritoDto quitar(String asiento, Sesion sesion) {
        String c = validacion.validarCodigo(asiento, 20);
        Transaccion.ejecutar(cn -> {
            if (!asientoDao.liberar(cn, c, sesion.cedula())) {
                throw new ExcepcionServicio(asientoDao.buscar(cn, c) == null ? CodigoError.ASI_001 : CodigoError.ASI_003);
            }
            return null;
        });
        return ver(sesion);
    }

    public CarritoDto vaciar(Sesion sesion) {
        Transaccion.ejecutar(cn -> {
            asientoDao.liberarDe(cn, sesion.cedula());
            return null;
        });
        return ver(sesion);
    }

    /** Los asientos del carrito que no han vencido, sin precio. */
    List<ItemCarrito> vigentes(Connection cn, Sesion sesion) throws SQLException {
        asientoDao.liberarVencidos(cn, minutosReserva);
        return asientoDao.reservados(cn, sesion.cedula(), minutosReserva);
    }

    /** Solo se venden partidos que no han empezado, según la hora del servidor de base de datos. */
    void exigirPorJugar(Connection cn, List<Partido> partidos) throws SQLException {
        LocalDateTime ahora = Transaccion.ahora(cn);
        List<String> empezados = partidos.stream().distinct().filter(p -> !p.fechaHora().isAfter(ahora))
                .map(p -> p.equipos() + " fue el " + p.fechaHora().format(FECHA)).toList();
        if (!empezados.isEmpty()) {
            throw new ExcepcionServicio(CodigoError.PAR_002, empezados);
        }
    }

    /** El precio de cada asiento es el de su localidad en la Federación (punto 4 del PDF). */
    List<ItemCarrito> conPrecios(List<ItemCarrito> items) {
        Map<String, BigDecimal> precios = new HashMap<>();
        items.forEach(i -> precios.computeIfAbsent(i.asiento().localidadFifa(), l -> fifa.localidad(l).precio));
        return items.stream().map(i -> i.conPrecio(precios.get(i.asiento().localidadFifa()))).toList();
    }

    static BigDecimal subtotal(List<ItemCarrito> items) {
        return items.stream().map(ItemCarrito::precio).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
