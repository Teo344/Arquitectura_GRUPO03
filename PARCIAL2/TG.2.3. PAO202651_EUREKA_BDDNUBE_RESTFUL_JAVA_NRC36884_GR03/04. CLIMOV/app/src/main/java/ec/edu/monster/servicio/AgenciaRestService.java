package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.AlternativaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.PasoModelo;
import ec.edu.monster.modelo.PuntoModelo;
import ec.edu.monster.modelo.RutaModelo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.JsonObject;
import static ec.edu.monster.servicio.ClienteRest.*;

/**
 * Acceso al servicio REST de agencias (AgenciaWS): RF-11 y RF-12. La ruta la calcula el servidor
 * con OSRM; el celular solo dibuja en el mapa los puntos que devuelve.
 */
public class AgenciaRestService {


    private final ClienteRest cliente;

    public AgenciaRestService() {
        this(new ClienteRest());
    }

    public AgenciaRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public List<AgenciaModelo> listarAgencias(String token) {
        JsonObject respuesta = cliente.solicitar("GET", "/agencias", token, null);
        List<AgenciaModelo> agencias = new ArrayList<>();
        for (JsonObject a : ClienteRest.lista(respuesta, "agencias")) {
            agencias.add(MapeoRest.agencia(a));
        }
        return Collections.unmodifiableList(agencias);
    }

    public RutaModelo calcularRuta(String token, String codigoAgencia, BigDecimal latitud, BigDecimal longitud) {
        JsonObject respuesta = cliente.solicitar("GET", "/agencias/" + cod(codigoAgencia) + "/ruta?lat=" + cod(latitud) + "&lon=" + cod(longitud), token, null);
        JsonObject r = ClienteRest.hijo(respuesta, "ruta");
        if (r == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la ruta.");
        }
        List<AlternativaModelo> alternativas = new ArrayList<>();
        for (JsonObject a : ClienteRest.lista(r, "alternativas")) {
            List<PuntoModelo> puntos = new ArrayList<>();
            for (JsonObject p : ClienteRest.lista(a, "puntos")) {
                puntos.add(new PuntoModelo(ClienteRest.doble(p, "latitud"), ClienteRest.doble(p, "longitud")));
            }
            List<PasoModelo> pasos = new ArrayList<>();
            for (JsonObject p : ClienteRest.lista(a, "pasos")) {
                pasos.add(new PasoModelo(ClienteRest.texto(p, "instruccion"), ClienteRest.doble(p, "distanciaMetros")));
            }
            alternativas.add(new AlternativaModelo(ClienteRest.doble(a, "distanciaMetros"),
                    ClienteRest.doble(a, "duracionSegundos"), Collections.unmodifiableList(puntos),
                    Collections.unmodifiableList(pasos)));
        }
        JsonObject agencia = ClienteRest.hijo(r, "agencia");
        Integer rapida = ClienteRest.entero(r, "indiceMasRapida");
        Integer corta = ClienteRest.entero(r, "indiceMasCorta");
        return new RutaModelo(agencia == null ? null : MapeoRest.agencia(agencia),
                ClienteRest.decimal(r, "latitudOrigen"), ClienteRest.decimal(r, "longitudOrigen"),
                ClienteRest.texto(r, "proveedor"), rapida == null ? 0 : rapida, corta == null ? 0 : corta,
                Collections.unmodifiableList(alternativas));
    }
}
