package ec.edu.monster.servicio;

import ec.edu.monster.modelo.ClienteModelo;
import ec.edu.monster.modelo.CobrosQRModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.PaisModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.ReporteModelo;
import ec.edu.monster.modelo.ResumenVentaModelo;
import java.math.BigDecimal;
import java.util.List;

/**
 * Recursos del administrador: catálogo, clientes, facturas, ventas y cobros con QR.
 *
 * @author Antonio Revilla
 */
public class AdministracionRestService implements ContratoRest {

    private final ClienteRest cliente;

    public AdministracionRestService() {
        this(new ClienteRest());
    }

    public AdministracionRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public List<PaisModelo> listarPaises(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/paises"), DatosPais[].class),
                p -> new PaisModelo(p.codigo, p.nombre, p.continente));
    }

    public void guardarPais(String token, boolean nuevo, String codigo, String nombre, String continente) {
        cliente.guardar(token, "/paises", nuevo, codigo, ClienteRest.json("codigo", codigo, "nombre", nombre, "continente", continente));
    }

    public List<EstadioModelo> listarEstadios(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/estadios"), DatosEstadio[].class), MapeoRest::aEstadio);
    }

    public void guardarEstadio(String token, boolean nuevo, String codigo, String nombre, String ciudad, Integer capacidad,
            String codPais, BigDecimal latitud, BigDecimal longitud) {
        cliente.guardar(token, "/estadios", nuevo, codigo, ClienteRest.json("codigo", codigo, "nombre", nombre, "ciudad", ciudad,
                "capacidadTotal", capacidad, "paisCodigo", codPais, "latitud", latitud, "longitud", longitud));
    }

    /** codEstadio vacío: todas. */
    public List<LocalidadModelo> listarLocalidadesCatalogo(String token, String codEstadio) {
        String filtro = codEstadio == null || codEstadio.trim().isEmpty() ? "" : "?estadio=" + ClienteRest.cod(codEstadio);
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/localidades" + filtro), DatosLocalidad[].class),
                l -> new LocalidadModelo(l.codigo, l.estadioCodigo, null, null, l.descripcion, l.capacidad, null,
                        l.precioBase));
    }

    public void guardarLocalidad(String token, boolean nuevo, String codigo, String codEstadio, String descripcion,
            Integer capacidad, BigDecimal precioBase) {
        cliente.guardar(token, "/localidades", nuevo, codigo, ClienteRest.json("codigo", codigo, "estadioCodigo", codEstadio,
                "descripcion", descripcion, "capacidad", capacidad, "precioBase", precioBase));
    }

    public List<PartidoModelo> listarPartidosCatalogo(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/partidos"), DatosPartido[].class), MapeoRest::aPartido);
    }

    /** fecha: AAAA-MM-DDTHH:MM. */
    public void guardarPartido(String token, boolean nuevo, String codigo, String equipoLocal, String equipoVisita, String fecha,
            String codEstadio) {
        cliente.guardar(token, "/partidos", nuevo, codigo, ClienteRest.json("codigo", codigo, "equipoLocal", equipoLocal,
                "equipoVisitante", equipoVisita, "fechaHora", fecha, "estadioCodigo", codEstadio));
    }

    public List<ClienteModelo> listarClientes(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/clientes"), DatosCliente[].class), c -> new ClienteModelo(c.cedula, c.nombre,
                c.apellido, c.fechaNacimiento, c.genero, c.telefono, c.email, c.rol, c.estado));
    }

    /** clave: obligatoria al crear; al actualizar, vacía conserva la anterior. */
    public void guardarCliente(String token, boolean nuevo, String cedula, String nombre, String apellido, String fechaNacimiento,
            String genero, String telefono, String email, String rol, String estado, String clave) {
        cliente.guardar(token, "/clientes", nuevo, cedula, ClienteRest.json("cedula", cedula, "nombre", nombre, "apellido", apellido,
                "fechaNacimiento", fechaNacimiento, "genero", genero, "telefono", ClienteRest.vacioANulo(telefono), "email", email,
                "rol", rol, "estado", estado, "clave", ClienteRest.vacioANulo(clave)));
    }

    /** recurso: paises, estadios, localidades, partidos o clientes. */
    public void eliminar(String token, String recurso, String codigo) {
        cliente.solicitar("DELETE", "/" + recurso + "/" + ClienteRest.cod(codigo), token, null);
    }

    /** ADMIN: todas las facturas. */
    public List<FacturaModelo> listarFacturas(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/facturas"), DatosFactura[].class),
                f -> MapeoRest.aFactura(f, null));
    }

    /** Funcionalidad 4: Resumen de Ventas de un Partido. */
    public ReporteModelo resumenVentas(String token, String codigoPartido) {
        DatosReporte r = ClienteRest.leer(cliente.consultar(token, "/reportes/ventas/" + ClienteRest.cod(codigoPartido)), DatosReporte.class);
        return new ReporteModelo(MapeoRest.aPartido(r.partido), MapeoRest.convertir(r.localidades, v -> new ResumenVentaModelo(
                v.descripcion, v.asientos, v.vendidos, v.reservados, v.recaudado)), r.totalVendidos, r.totalRecaudado);
    }

    /** ADMIN: cobros con QR recibidos (dashboard). */
    public CobrosQRModelo cobrosQR(String token) {
        List<PagoQRModelo> pagos = MapeoRest.pagosQR(listarFacturas(token));
        BigDecimal total = pagos.stream().filter(PagoQRModelo::isCompletado).map(PagoQRModelo::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CobrosQRModelo((int) pagos.stream().filter(PagoQRModelo::isCompletado).count(),
                (int) pagos.stream().filter(PagoQRModelo::isPendiente).count(), total, pagos);
    }
}
