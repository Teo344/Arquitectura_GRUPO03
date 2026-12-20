package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AlternativaRutaModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.PasoRutaModelo;
import ec.edu.monster.modelo.RutaModelo;
import java.math.BigDecimal;
import java.util.List;

/**
 * Recurso /mapa-estadios: estadios con sus coordenadas y la ruta en auto (OSRM, desde el servidor).
 *
 * @author Antonio Revilla
 */
public class MapaRestService implements ContratoRest {

    private final ClienteRest cliente;

    public MapaRestService() {
        this(new ClienteRest());
    }

    public MapaRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public List<EstadioModelo> listarEstadiosMapa(String token) {
        return MapeoRest.convertir(ClienteRest.lista(cliente.consultar(token, "/mapa-estadios/estadios"), DatosEstadio[].class),
                MapeoRest::aEstadio);
    }

    /** Mejor ruta en auto desde el punto (latitud, longitud) hasta el estadio. */
    public RutaModelo calcularRutaEstadio(String token, String codigoEstadio, BigDecimal latitud, BigDecimal longitud) {
        DatosRuta r = ClienteRest.leer(cliente.consultar(token, "/mapa-estadios/ruta?estadio=" + ClienteRest.cod(codigoEstadio) + "&lat="
                + ClienteRest.cod(latitud.toPlainString()) + "&lon=" + ClienteRest.cod(longitud.toPlainString())), DatosRuta.class);
        return new RutaModelo(MapeoRest.aEstadio(r.estadio), r.origenLatitud, r.origenLongitud, r.proveedor, r.indiceMasRapida,
                r.indiceMasCorta, MapeoRest.convertir(r.alternativas, a -> new AlternativaRutaModelo(a.distanciaMetros,
                        a.duracionSegundos, MapeoRest.convertir(a.puntos, p -> new double[]{p.latitud, p.longitud}),
                        MapeoRest.convertir(a.pasos, p -> new PasoRutaModelo(p.instruccion, p.distanciaMetros)))));
    }
}
