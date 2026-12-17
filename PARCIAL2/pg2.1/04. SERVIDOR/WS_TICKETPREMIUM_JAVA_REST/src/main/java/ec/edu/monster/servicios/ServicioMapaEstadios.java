package ec.edu.monster.servicios;

import ec.edu.monster.datos.EstadioDao;
import ec.edu.monster.integracion.OsrmClient;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.vista.AlternativaRutaDto;
import ec.edu.monster.vista.EstadioMapaDto;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.RutaEstadioDto;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Mapa de estadios y rutas en auto con OSRM: los estadios con sus coordenadas y aeropuerto de
 * referencia, y las rutas con alternativas, señalando la más rápida y la más corta.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioMapaEstadios {

    private static final Pattern COORDENADA = Pattern.compile("[+-]?([0-9][0-9,]*(\\.[0-9]*)?|\\.[0-9]+)");
    private static final BigDecimal LATITUD_MAXIMA = BigDecimal.valueOf(90);
    private static final BigDecimal LONGITUD_MAXIMA = BigDecimal.valueOf(180);

    private final EstadioDao estadioDao = new EstadioDao();
    private final OsrmClient osrm = new OsrmClient();

    public List<EstadioMapaDto> estadios() {
        return Transaccion.consultar(cn -> {
            var puntos = estadioDao.puntosPartida(cn);
            return estadioDao.listar(cn).stream().filter(Estadio::tieneUbicacion)
                    .map(e -> Mapeador.estadioMapa(e, puntos.get(e.codigo()))).toList();
        });
    }

    public RutaEstadioDto calcularRuta(String codigoEstadio, String latitud, String longitud) {
        BigDecimal lat = coordenada(latitud);
        BigDecimal lon = coordenada(longitud);
        String codigo = codigoEstadio == null ? "" : codigoEstadio.strip().toUpperCase(Locale.ROOT);
        if (codigo.isEmpty() || codigo.length() > 10) {
            throw invalido("Indique un código de estadio válido");
        }
        if (lat.abs().compareTo(LATITUD_MAXIMA) > 0 || lon.abs().compareTo(LONGITUD_MAXIMA) > 0) {
            throw invalido("Las coordenadas de origen están fuera de rango");
        }
        EstadioMapaDto estadio = Transaccion.consultar(cn -> {
            Estadio e = estadioDao.buscar(cn, codigo);
            if (e == null) {
                throw new ExcepcionServicio(CodigoError.REC_001, List.of("El estadio " + codigo + " no existe"));
            }
            if (!e.tieneUbicacion()) {
                throw new ExcepcionServicio(CodigoError.EST_001);
            }
            return Mapeador.estadioMapa(e, estadioDao.puntosPartida(cn).get(e.codigo()));
        });
        RutaEstadioDto ruta = new RutaEstadioDto();
        ruta.estadio = estadio;
        ruta.origenLatitud = lat;
        ruta.origenLongitud = lon;
        ruta.alternativas = osrm.calcular(lat, lon, estadio.latitud, estadio.longitud);
        for (int i = 1; i < ruta.alternativas.size(); i++) {
            AlternativaRutaDto alternativa = ruta.alternativas.get(i);
            if (alternativa.duracionSegundos < ruta.alternativas.get(ruta.indiceMasRapida).duracionSegundos) {
                ruta.indiceMasRapida = i;
            }
            if (alternativa.distanciaMetros < ruta.alternativas.get(ruta.indiceMasCorta).distanciaMetros) {
                ruta.indiceMasCorta = i;
            }
        }
        ruta.proveedor = OsrmClient.PROVEEDOR;
        return ruta;
    }

    private static BigDecimal coordenada(String texto) {
        String limpio = texto == null ? "" : texto.strip();
        if (!COORDENADA.matcher(limpio).matches()) {
            throw invalido("Las coordenadas lat y lon deben ser numéricas (formato decimal con punto)");
        }
        return new BigDecimal(limpio.replace(",", "")).setScale(6, RoundingMode.HALF_UP);
    }

    private static ExcepcionServicio invalido(String detalle) {
        return new ExcepcionServicio(CodigoError.DATA_001, List.of(detalle));
    }
}
