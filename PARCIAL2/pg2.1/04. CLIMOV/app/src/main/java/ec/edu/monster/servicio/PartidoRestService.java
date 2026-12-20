package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.PlanoModelo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Recurso /catalogo: partidos disponibles, localidades con precio y plano del estadio.
 *
 * @author Antonio Revilla
 */
public class PartidoRestService implements ContratoRest {

    private final ClienteRest cliente;

    public PartidoRestService() {
        this(new ClienteRest());
    }

    public PartidoRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    /** Funcionalidad 1: partidos disponibles (fecha mayor o igual que hoy). */
    public List<PartidoModelo> listarPartidos(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/catalogo/partidos"), DatosPartido[].class),
                MapeoRest::aPartido);
    }

    /** Funcionalidad 2: localidades con boletos y su precio oficial. */
    public List<LocalidadModelo> listarLocalidades(String token, String codigoPartido) {
        DatosPartido partido = ClienteRest.leer(cliente.consultar(token, "/catalogo/partidos/" + ClienteRest.cod(codigoPartido)), DatosMapa.class).partido;
        Map<String, String> ubicaciones = MapeoRest.ubicaciones(partido.localidades);
        return MapeoRest.convertir(partido.localidades, l -> new LocalidadModelo(l.codigo, partido.estadioCodigo, partido.codigo,
                ubicaciones.get(l.codigo), l.descripcion, l.asientos, l.disponibilidad, l.precio));
    }

    /** Plano del estadio: marca los asientos de mi carrito y, al administrador, quién compró cada uno. */
    public PlanoModelo consultarPlano(String token, String codigoPartido) {
        DatosMapa mapa = ClienteRest.leer(cliente.consultar(token, "/catalogo/partidos/" + ClienteRest.cod(codigoPartido) + "/asientos"), DatosMapa.class);
        Map<String, String> ubicaciones = MapeoRest.ubicaciones(mapa.localidades);
        List<AsientoModelo> asientos = new ArrayList<>();
        if (mapa.localidades != null) {
            for (DatosLocalidadVenta l : mapa.localidades) {
                asientos.addAll(MapeoRest.convertir(l.mapa, a -> new AsientoModelo(a.codigo, mapa.partido.codigo, l.codigo,
                        ubicaciones.get(l.codigo), l.descripcion, a.fila, a.numero, a.estado,
                        Boolean.TRUE.equals(a.mio), a.factura, a.clienteCedula, a.cliente, a.ocupanteNombre,
                        a.ocupanteCedula)));
            }
        }
        return new PlanoModelo(MapeoRest.aPartido(mapa.partido), asientos);
    }
}
